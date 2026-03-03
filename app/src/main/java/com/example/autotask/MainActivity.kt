package com.example.autotask

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val roleSelector = findViewById<AutoCompleteTextView>(R.id.roleSelector)
        val editUsername = findViewById<TextInputEditText>(R.id.editUsername)
        val editEmail = findViewById<TextInputEditText>(R.id.editEmail)
        val editPassword = findViewById<TextInputEditText>(R.id.editPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoToRegister = findViewById<TextView>(R.id.btnGoToRegister)


        val roles = arrayOf("Usuario", "Administrador")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        roleSelector.setAdapter(adapter)


        roleSelector.setOnItemClickListener { parent, _, position, _ ->
            val selected = parent.getItemAtPosition(position).toString()
            if (selected == "Administrador") {
                btnLogin.setBackgroundColor(Color.parseColor("#E53935"))
            } else {
                btnLogin.setBackgroundColor(Color.parseColor("#3F51B5"))
            }
        }


        btnLogin.setOnClickListener {
            val user = editUsername.text.toString().trim()
            val email = editEmail.text.toString().trim()
            val pass = editPassword.text.toString().trim()
            val roleSelected = roleSelector.text.toString()

            when {
                user.isEmpty() || email.isEmpty() || pass.isEmpty() -> {
                    Toast.makeText(this, "⚠️ Completa todos los campos", Toast.LENGTH_SHORT).show()
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    Toast.makeText(this, "📧 El correo no es válido", Toast.LENGTH_SHORT).show()
                }
                pass.length < 4 -> {
                    Toast.makeText(this, "🔒 Contraseña demasiado corta", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Toast.makeText(this, "¡Bienvenido $user ($roleSelected)!", Toast.LENGTH_LONG).show()

                    val intent = Intent(this, UserDashboardActivity::class.java)
                    intent.putExtra("USER_NAME", user)
                    startActivity(intent)
                }
            }
        }

        btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
