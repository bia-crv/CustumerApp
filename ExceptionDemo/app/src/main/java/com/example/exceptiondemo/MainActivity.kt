package com.example.exceptiondemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.exceptiondemo.ui.theme.ExceptionDemoTheme
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isLightOn = true

        try {
            check(!isLightOn) { "The light must be off" }

        } catch (e: IllegalStateException) {
            Log.e("ExceptionDemo", e.message ?: "Unknown error")
        }
            val number = -5


            try {
                require(number >= 0) { "Number must not be negative" }
            } catch (e: IllegalArgumentException) {
                Log.e("ExceptionDemo", e.message ?: "Unknown error")
            }


            val word = "programming"

        // Checks if the light is off and catches IllegalStateException if it is on.
            try {
                if (word.length > 10) {
                    throw DetailedWordTooLongException("Word exceeds 10 characters")                }
            } catch (e: WordTooLongException) {
                Log.e("ExceptionDemo", e.message ?: "Unknown error")
            }





        enableEdgeToEdge()

        setContent {
            ExceptionDemoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

    }
} //


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ExceptionDemoTheme {
        Greeting("Android")
    }
}