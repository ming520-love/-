package com.example.attendance.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.attendance.R
import com.example.attendance.data.AppDbHelper
import com.example.attendance.data.UserDao

class LoginActivity : AppCompatActivity() {
    private lateinit var db: AppDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        db = AppDbHelper(this)
        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        val session = EncryptedSharedPreferences.create(
            this, "session", masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        if (session.getLong("user_id", -1L) != -1L) {
            startActivity(Intent(this, MainActivity::class.java)); finish(); return
        }
        val etAccount = findViewById<EditText>(R.id.etAccount)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val account = etAccount.text.toString().trim()
            val pwd = etPassword.text.toString().trim()
            if (account.isEmpty() || pwd.isEmpty()) {
                Toast.makeText(this, "账号和密码不能为空", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val user = UserDao(db).login(account, pwd)
            if (user == null) {
                Toast.makeText(this, "账号或密码错误", Toast.LENGTH_SHORT).show()
            } else {
                session.edit().putLong("user_id", user.id)
                    .putString("user_name", user.name)
                    .putString("user_account", user.account).apply()
                startActivity(Intent(this, MainActivity::class.java)); finish()
            }
        }
        findViewById<TextView>(R.id.tvRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
