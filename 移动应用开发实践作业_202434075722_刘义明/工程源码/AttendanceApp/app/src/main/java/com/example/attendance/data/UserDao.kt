package com.example.attendance.data

import android.content.ContentValues

class UserDao(private val helper: AppDbHelper) {

    fun register(account: String, password: String, name: String): Boolean {
        val salt = PasswordHasher.newSalt()
        val values = ContentValues().apply {
            put("account", account)
            put("salt", salt)
            put("password_hash", PasswordHasher.hash(password, salt))
            put("name", name)
        }
        return helper.writableDatabase.insert("user", null, values) != -1L
    }

    fun login(account: String, password: String): User? {
        helper.readableDatabase.query(
            "user",
            arrayOf("id", "account", "name", "salt", "password_hash"),
            "account=?", arrayOf(account), null, null, null
        ).use { c ->
            if (c.moveToFirst()) {
                val salt = c.getString(3)
                if (PasswordHasher.verify(password, salt, c.getString(4))) {
                    return User(c.getLong(0), c.getString(1), c.getString(2))
                }
            }
        }
        return null
    }

    fun accountExists(account: String): Boolean {
        helper.readableDatabase.rawQuery(
            "SELECT 1 FROM user WHERE account=? LIMIT 1", arrayOf(account)
        ).use { c -> return c.moveToFirst() }
    }
}
