package com.example.attendance.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.attendance.R
import com.example.attendance.data.AppDbHelper
import com.example.attendance.data.UserDao

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        val db = AppDbHelper(this)
        val dao = UserDao(db)
        val etAccount = findViewById<EditText>(R.id.etAccount)
        val etName = findViewById<EditText>(R.id.etName)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirm)
        val tvError = findViewById<TextView>(R.id.tvError)
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val account = etAccount.text.toString().trim()
            val name = etName.text.toString().trim()
            val pwd = etPassword.text.toString().trim()
            val confirm = etConfirm.text.toString().trim()
            tvError.text = ""
            when {
                account.isEmpty() || name.isEmpty() || pwd.isEmpty() -> tvError.text = "请完整填写注册信息"
                pwd != confirm -> tvError.text = "两次输入的密码不一致"
                dao.accountExists(account) -> tvError.text = "账号已存在"
                else -> {
                    if (dao.register(account, pwd, name)) {
                        Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show()
                        finish()
                    } else tvError.text = "注册失败，请重试"
                }
            }
        }
    }
}
