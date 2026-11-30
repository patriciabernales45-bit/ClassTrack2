package com.example.classtrack

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * ===== IMPORTANT: change this to your server address =====
 *  - Android EMULATOR on the same computer as XAMPP:  http://10.0.2.2/classtrack_api/
 *  - REAL PHONE (same Wi-Fi as your computer):         http://YOUR-PC-IP/classtrack_api/   (example: http://192.168.1.5/classtrack_api/)
 */
object Config {
    // Android Emulator
    const val EMULATOR_URL =
        "http://10.0.2.2/classtrack_api/"

    // Physical Android Phone
    const val PHONE_URL =
        "http://10.38.61.55/classtrack_api/"

    // Select which device you are testing
    const val BASE_URL = EMULATOR_URL
}

private val gson = Gson()

/** Sends one request to a PHP file and returns the JSON answer. */
object Api {
    private val client = OkHttpClient()
    var userId = 0          // who is logged in
    var token = ""          // the "key" the server gave us at login


    suspend fun call(
        file: String,
        action: String,
        params: Map<String, Any?> = emptyMap()
    ): JsonObject = withContext(Dispatchers.IO) {
        try {
            val body = HashMap<String, Any?>(params)
            body["action"] = action
            body["user_id"] = userId
            body["token"] = token

            val req = Request.Builder()
                .url(Config.BASE_URL + file + ".php")
                .post(
                    gson.toJson(body).toRequestBody(
                        "application/json".toMediaType()
                    )
                )
                .build()

            client.newCall(req).execute().use { response ->

                val responseText = response.body?.string().orEmpty()

                val parsed = try {
                    JsonParser.parseString(responseText)
                } catch (e: Exception) {
                    return@use JsonObject().apply {
                        addProperty("ok", false)
                        addProperty(
                            "error",
                            "Invalid PHP response (HTTP ${response.code}): " +
                                    responseText.take(500)
                        )
                    }
                }

                if (!parsed.isJsonObject) {
                    return@use JsonObject().apply {
                        addProperty("ok", false)
                        addProperty("error", "Server did not return a JSON object")
                    }
                }

                val result = parsed.asJsonObject

                if (!response.isSuccessful) {
                    result.addProperty(
                        "error",
                        "HTTP ${response.code}: " +
                                (result.get("error")?.asString ?: responseText.take(300))
                    )
                    result.addProperty("ok", false)
                }

                result
            }

        } catch (e: Exception) {
            JsonObject().apply {
                addProperty("ok", false)
                addProperty(
                    "error",
                    "Connection/API error: ${e.javaClass.simpleName}: ${e.message}"
                )
            }
        }
    }


    fun JsonObject.ok() = has("ok") && get("ok").asBoolean
    fun JsonObject.err() = if (has("error")) get("error").asString else "Something went wrong"

    /** Turns a JSON array of the answer into a Kotlin list, e.g. json.list<ClassItem>("classes") */
    inline fun <reified T> JsonObject.list(key: String): List<T> =
        if (has(key)) Gson().fromJson(
            getAsJsonArray(key),
            TypeToken.getParameterized(List::class.java, T::class.java).type
        )
        else emptyList()
}

fun JsonObject.ok(): Boolean =
    has("ok") && get("ok").asBoolean

fun JsonObject.err(): String =
    if (has("error")) get("error").asString
    else "Something went wrong"

inline fun <reified T> JsonObject.list(key: String): List<T> =
    if (has(key)) {
        Gson().fromJson(
            getAsJsonArray(key),
            TypeToken.getParameterized(
                List::class.java,
                T::class.java
            ).type
        )
    } else {
        emptyList()
    }

