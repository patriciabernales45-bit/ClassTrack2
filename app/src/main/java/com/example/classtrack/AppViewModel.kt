package com.example.classtrack

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.google.gson.JsonObject

data class ClassTrackSettings(
    val sounds: Boolean = true,
    val haptics: Boolean = true,
    val remind: Boolean = true,
    val noteRemind: Boolean = true,
    val dnd: Boolean = false,
    val dark: Boolean = false,
    val font: Int = 1,
    val lang: String = "en"
)

/**
 * The "brain" shared by all screens. It talks to the server (Api) and keeps the lists that the screens show.
 * When a list changes, every screen that shows it updates by itself.
 */
class AppViewModel(app: Application) : AndroidViewModel(app) {
    var settings by mutableStateOf(ClassTrackSettings())
        private set

    fun updateSettings(newSettings: ClassTrackSettings) {
        settings = newSettings
    }
    val prefs = Prefs(app)
    var user by mutableStateOf(User())
    val classes = mutableStateListOf<ClassItem>()      // active schedule
    val history = mutableStateListOf<ClassItem>()      // classes whose "Valid Until" passed
    val pinned = mutableStateListOf<NoteItem>()        // pinned notes for Home
    var avatarVersion by mutableIntStateOf(0)          // changes when the profile picture changes
    var notesVersion by mutableIntStateOf(0)           // changes when a note changes (so lists reload)
    var serverError by mutableStateOf<String?>(null)   // text shown on Home when the server cannot be reached

    val loggedIn get() = prefs.userId > 0
    private val ctx get() = getApplication<Application>()

    init { Api.userId = prefs.userId; Api.token = prefs.token }

    // ================= ACCOUNT =================
    suspend fun login(email: String, pass: String): String? =
        finishAuth(Api.call("auth", "login", mapOf("email" to email, "password" to pass)))

    suspend fun register(name: String, email: String, pass: String): String? =
        finishAuth(Api.call("auth", "register", mapOf("name" to name, "email" to email, "password" to pass)))

    private suspend fun finishAuth(r: JsonObject): String? {
        if (!r.ok()) return r.err()
        prefs.userId = r.get("user_id").asInt; prefs.token = r.get("token").asString
        Api.userId = prefs.userId; Api.token = prefs.token
        user = User(prefs.userId, r.get("name").asString, r.get("email").asString)
        refresh()
        return null
    }

    fun logout() {
        classes.forEach { ReminderScheduler.cancelClass(ctx, it.id) }
        prefs.clear(); Api.userId = 0; Api.token = ""
        classes.clear(); history.clear(); pinned.clear(); user = User()
    }

    suspend fun updateUser(name: String, email: String, pass: String): String? {
        val r = Api.call("auth", "update_user", mapOf("name" to name, "email" to email, "password" to pass))
        if (!r.ok()) return r.err()
        refresh(); return null
    }

    suspend fun deleteAccount(): String? {
        val uid = prefs.userId
        val r = Api.call("auth", "delete_user")
        if (!r.ok()) return r.err()
        Util.avatarFile(ctx, uid).delete()
        logout()
        return null
    }

    // ================= LOADING (called often, so the app stays real-time) =================
    suspend fun refresh() {
        if (Api.userId == 0) return
        val u = Api.call("auth", "get_user")
        if (u.ok()) { val o = u.getAsJsonObject("user"); user = User(o.get("id").asInt, o.get("name").asString, o.get("email").asString) }

        val c = Api.call("classes", "list", mapOf("archived" to 0))     // the server also moves expired classes to History
        serverError = if (c.ok()) null else c.err()
        if (c.ok()) {
            val fresh = c.list<ClassItem>("classes")
            val gone = classes.map { it.id } - fresh.map { it.id }.toSet()
            gone.forEach { ReminderScheduler.cancelClass(ctx, it) }     // stop reminders of classes now in History
            classes.clear(); classes.addAll(fresh)
            ReminderScheduler.scheduleAll(ctx, fresh)
        }
        val h = Api.call("classes", "list", mapOf("archived" to 1))
        if (h.ok()) { history.clear(); history.addAll(h.list<ClassItem>("classes")) }
        refreshPinned()
    }

    private suspend fun refreshPinned() {
        val p = Api.call("notes", "pinned")
        if (p.ok()) { pinned.clear(); pinned.addAll(p.list<NoteItem>("notes")) }
        notesVersion++
    }

    // ================= CLASSES =================
    /** id = 0 -> new class. Returns null when saved, or the error text. */
    suspend fun saveClass(c: ClassItem): String? {
        val r = Api.call("classes", "save", mapOf(
            "id" to c.id, "subject" to c.subject, "days" to c.days, "start_min" to c.startMin, "end_min" to c.endMin,
            "room" to c.room, "instructor" to c.instructor, "section" to c.section, "year" to c.year, "sem" to c.sem,
            "code" to c.code, "from_date" to c.from, "until_date" to c.until, "lead_sec" to c.leadSec, "remind" to c.remind))
        if (!r.ok()) return r.err()
        refresh(); return null
    }

    suspend fun deleteClass(id: Int): String? {
        val r = Api.call("classes", "delete", mapOf("id" to id))
        if (!r.ok()) return r.err()
        ReminderScheduler.cancelClass(ctx, id)
        refresh(); return null
    }

    suspend fun deleteHistory(ids: List<Int>) { Api.call("classes", "history_delete", mapOf("ids" to ids)); refresh() }

    // ================= NOTES =================
    suspend fun notes(classId: Int): List<NoteItem> {
        val r = Api.call("notes", "list", mapOf("class_id" to classId))
        return if (r.ok()) r.list("notes") else emptyList()
    }

    suspend fun saveNote(n: NoteItem): String? {
        val r = Api.call("notes", "save", mapOf("id" to n.id, "class_id" to n.classId, "text" to n.text,
            "pinned" to n.pinned, "remind_at" to n.remindAt, "lead_sec" to n.leadSec))
        if (!r.ok()) return r.err()
        val saved = n.copy(id = r.get("id").asInt)
        ReminderScheduler.scheduleNote(ctx, saved, classes.find { it.id == n.classId }?.subject ?: "")
        refreshPinned(); return null
    }

    suspend fun deleteNote(id: Int) { ReminderScheduler.cancelNote(ctx, id); Api.call("notes", "delete", mapOf("id" to id)); refreshPinned() }

    suspend fun setPinned(id: Int, pinned: Boolean) { Api.call("notes", "pin", mapOf("id" to id, "pinned" to if (pinned) 1 else 0)); refreshPinned() }
}