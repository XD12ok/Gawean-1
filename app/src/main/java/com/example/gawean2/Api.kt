package com.example.gawean2

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Api {
    private const val BASE_URL = "http://10.0.2.2:5000/api"

    fun postRequest(endpoint: String, jsonObject: JSONObject): String {
        val url = URL("$BASE_URL/$endpoint")
        val connection = url.openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")

            val outputStream = connection.outputStream
            outputStream.write(jsonObject.toString().toByteArray())
            outputStream.flush()
            outputStream.close()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader().use { it?.readText() } ?: "Error: ${connection.responseCode}, message: ${connection.responseMessage}"
            }

        } catch (e: Exception) {
            e.printStackTrace()
            "Error: ${e.message}, code: ${connection.responseCode}"
        }
    }

    fun getRequest(endpoint: String): String {
        val url = URL("$BASE_URL/$endpoint")
        val connection = url.openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.setRequestProperty("Content-Type", "application/json")

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader().use { it?.readText() } ?: "Error: ${connection.responseCode}, message: ${connection.responseMessage}"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Error: ${e.message}, code: ${connection.responseCode}"
        }
    }
    fun testes(url: String, email: String, pass: String): String {
        val json = JSONObject().apply {
            put("email", email)
            put("password", pass)
        }
        return postRequest(url, json)
    }


}