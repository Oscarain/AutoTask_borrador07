package com.example.autotask

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val regRoleSelector = findViewById<AutoCompleteTextView>(R.id.regRoleSelector)
        val regFullName = findViewById<TextInputEditText>(R.id.regFullName)
        val regUsername = findViewById<TextInputEditText>(R.id.regUsername)
        val regEmail = findViewById<TextInputEditText>(R.id.regEmail)
        val regPassword = findViewById<TextInputEditText>(R.id.regPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnBackToLogin = findViewById<TextView>(R.id.btnBackToLogin)


        val roles = arrayOf("Administrador", "Usuario")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        regRoleSelector.setAdapter(adapter)


        btnRegister.setOnClickListener {
            val role = regRoleSelector.text.toString()
            val fullName = regFullName.text.toString().trim()
            val user = regUsername.text.toString().trim()
            val email = regEmail.text.toString().trim()
            val pass = regPassword.text.toString().trim()

            when {
                role.isEmpty() -> {
                    Toast.makeText(this, "Por favor seleccione un tipo de usuario", Toast.LENGTH_SHORT).show()
                }
                fullName.isEmpty() -> {
                    regFullName.error = "Ingrese su nombre completo"
                }
                user.isEmpty() -> {
                    regUsername.error = "Ingrese su usuario"
                }
                email.isEmpty() -> {
                    regEmail.error = "Ingrese su correo"
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    regEmail.error = "Formato de correo inválido"
                }
                pass.isEmpty() -> {
                    regPassword.error = "Ingrese su contraseña"
                }
                pass.length < 6 -> {
                    regPassword.error = "La contraseña debe tener al menos 6 caracteres"
                }
                else -> {

                    Toast.makeText(this, "Cuenta creada con éxito para $user", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }


        btnBackToLogin.setOnClickListener {
            finish()
        }
    }
}
