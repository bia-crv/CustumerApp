package com.example.custumerapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

class MainActivity : AppCompatActivity() {

    // Connection to the Firestore database
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Keeps the layout clear of the phone's status and navigation bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        // Link each view in the XML layout to a variable
        val etName = findViewById<EditText>(R.id.etName)
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val etBalance = findViewById<EditText>(R.id.etBalance)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnTotal = findViewById<Button>(R.id.btnTotal)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)

        // Open the weather screen
        findViewById<Button>(R.id.btnWeather).setOnClickListener {
            startActivity(Intent(this, WeatherActivity::class.java))
        }

        // ===== SAVE BUTTON =====
        btnSave.setOnClickListener {
            // Read the user input and remove extra spaces
            val name = etName.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val balanceText = etBalance.text.toString().trim()

            // Validation: name cannot be empty
            if (name.isEmpty()) {
                etName.error = "Enter a name"
                return@setOnClickListener
            }
            // Validation: location cannot be empty
            if (location.isEmpty()) {
                etLocation.error = "Enter a location"
                return@setOnClickListener
            }
            // Validation: balance must be a number greater than 0
            if (!BalanceValidator.isValidBalance(balanceText)) {
                etBalance.error = "Balance must be a number greater than 0"
                return@setOnClickListener
            }

            // Build the customer using the same field names as in Firestore
            val customer = hashMapOf(
                "NAME" to name,
                "LOCATION" to location,
                "BALANCE" to balanceText.toDouble()
            )

            // Find the highest numeric ID on the server and use the next one
            db.collection("customers").get(Source.SERVER)
                .addOnSuccessListener { result ->
                    val maxId = result.documents.mapNotNull { it.id.toIntOrNull() }.maxOrNull() ?: 0
                    val nextId = (maxId + 1).toString()

                    // Save the customer using that ID
                    db.collection("customers").document(nextId).set(customer)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Customer $nextId saved", Toast.LENGTH_SHORT).show()
                            etName.text.clear()
                            etLocation.text.clear()
                            etBalance.text.clear()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "No connection: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        // ===== TOTAL BALANCE BUTTON =====
        btnTotal.setOnClickListener {
            // Get all customers from the server
            db.collection("customers").get(Source.SERVER)
                .addOnSuccessListener { result ->
                    var total = 0.0
                    // Go through each customer and add its BALANCE
                    for (doc in result) {
                        val value = doc.get("BALANCE")
                        total += when (value) {
                            is Number -> value.toDouble()
                            is String -> value.toDoubleOrNull() ?: 0.0
                            else -> 0.0
                        }
                    }
                    // Show the total on screen with 2 decimal places
                    tvTotal.text = "Total Balance: %.2f".format(total)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "No connection: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}