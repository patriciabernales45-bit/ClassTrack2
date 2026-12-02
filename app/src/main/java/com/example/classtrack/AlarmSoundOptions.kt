
package com.example.classtrack

import android.content.Context
import androidx.core.content.edit

object AlarmSoundOptions {

    private const val PREFS = "classtrack_settings"
    private const val SOUND_KEY = "selected_alarm_sound"

    data class Sound(
        val id: String,
        val name: String,
        val resourceId: Int
    )

    val sounds = listOf(
        Sound(
            "graduation",
            "Graduation Song 🎓",
            R.raw.graduation_song
        )
    )

    fun getSelectedSound(context: Context): String {
        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getString(SOUND_KEY, "graduation") ?: "graduation"
    }

    fun saveSelectedSound(
        context: Context,
        soundId: String
    ) {
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit {
            putString(SOUND_KEY, soundId)
        }
    }

    fun getSoundResource(context: Context): Int {
        val selected = getSelectedSound(context)

        return sounds.firstOrNull {
            it.id == selected
        }?.resourceId ?: R.raw.graduation_song
    }
}
