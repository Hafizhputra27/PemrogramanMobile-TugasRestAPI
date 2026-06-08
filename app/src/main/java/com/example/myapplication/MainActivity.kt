package com.example.myapplication

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        executor.execute {
            val listBarang = fetchBarangFromApi()

            handler.post {
                val adapter = BarangAdapter(listBarang)
                recyclerView.adapter = adapter
            }
        }
    }

    private fun fetchBarangFromApi(): List<Barang> {
        val API_URL = "http://10.0.2.2:8000/barang.php"

        return try {
            val url = URL(API_URL)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val jsonString = connection.inputStream.bufferedReader().use { it.readText() }

            val gson = Gson()
            val responseType = object : TypeToken<ApiResponse>() {}.type
            val apiResponse = gson.fromJson<ApiResponse>(jsonString, responseType)

            apiResponse.data

        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
