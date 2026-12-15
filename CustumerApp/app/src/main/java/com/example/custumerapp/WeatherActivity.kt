package com.example.custumerapp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class WeatherActivity : AppCompatActivity() {

    // Open-Meteo API: current temperature in Dublin (no key needed)
    private val apiUrl =
        "https://api.open-meteo.com/v1/forecast?latitude=53.35&longitude=-6.26&current=temperature_2m"

    // Latest temperature read from the API
    private var currentTemp: Double? = null

    // Collection that stores the captured values
    private val capturedValues = mutableListOf<Double>()

    // Used to repeat the API call every 10 seconds
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            loadTemperature()
            handler.postDelayed(this, 10_000)
        }
    }

    private lateinit var tvLive: TextView
    private lateinit var tvCount: TextView
    private lateinit var tvAverage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather)

        // Go back to the main screen
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }


        tvLive = findViewById(R.id.tvLive)
        tvCount = findViewById(R.id.tvCount)
        tvAverage = findViewById(R.id.tvAverage)
        val btnCapture = findViewById<Button>(R.id.btnCapture)



        // Capture the current temperature, add it to the list and show the average
        btnCapture.setOnClickListener {
            val temp = currentTemp
            if (temp == null) {
                Toast.makeText(this, "No temperature yet", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            capturedValues.add(temp)
            tvCount.text = "Captured values: ${capturedValues.size}"
            tvAverage.text = "Average: %.2f °C".format(capturedValues.average())
            Toast.makeText(this, "Captured %.1f °C".format(temp), Toast.LENGTH_SHORT).show()
        }
    }

    // Start the real-time updates when the screen is visible
    override fun onResume() {
        super.onResume()
        handler.post(refreshTask)
    }

    // Stop the updates when the screen is closed
    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(refreshTask)
    }

    // Calls the API in a background thread (Android does not allow network on the main thread)
    private fun loadTemperature() {
        Thread {
            try {
                val connection = URL(apiUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 5000  // wait at most 5 seconds to connect
                connection.readTimeout = 5000     // wait at most 5 seconds for the answer
                val response = connection.inputStream.bufferedReader().readText()
                connection.disconnect()

                val temp = JSONObject(response)
                    .getJSONObject("current")
                    .getDouble("temperature_2m")

                // Go back to the main thread to update the screen
                runOnUiThread {
                    currentTemp = temp
                    tvLive.text = "Dublin: %.1f °C".format(temp)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    tvLive.text = "Error: ${e.message}"
                }
            }
        }.start()
    }
}