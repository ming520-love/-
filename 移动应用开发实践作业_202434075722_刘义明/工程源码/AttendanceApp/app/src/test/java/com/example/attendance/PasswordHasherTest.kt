package com.example.attendance

import com.example.attendance.data.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun samePasswordWithDifferentSalt_producesDifferentHash() {
        val h1 = PasswordHasher.hash("123456", PasswordHasher.newSalt())
        val h2 = PasswordHasher.hash("123456", PasswordHasher.newSalt())
        assertNotEquals(h1, h2)
    }

    @Test
    fun verify_correctPassword_returnsTrue() {
        val salt = PasswordHasher.newSalt()
        val stored = PasswordHasher.hash("123456", salt)
        assertTrue(PasswordHasher.verify("123456", salt, stored))
        assertFalse(PasswordHasher.verify("wrong", salt, stored))
    }
}
