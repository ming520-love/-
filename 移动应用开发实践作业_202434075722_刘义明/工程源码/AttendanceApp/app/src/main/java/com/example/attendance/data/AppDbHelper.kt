package com.example.attendance.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDbHelper(context: Context) :
    SQLiteOpenHelper(context, "attendance.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE user(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            account TEXT UNIQUE NOT NULL,
            salt TEXT NOT NULL,
            password_hash TEXT NOT NULL,
            name TEXT NOT NULL)""")
        db.execSQL("""CREATE TABLE schedule(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL REFERENCES user(id) ON DELETE CASCADE,
            course_name TEXT NOT NULL, teacher TEXT, location TEXT,
            weekday INTEGER NOT NULL CHECK(weekday BETWEEN 1 AND 7),
            start_section INTEGER NOT NULL, end_section INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE checkin(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL REFERENCES user(id) ON DELETE CASCADE,
            schedule_id INTEGER NOT NULL REFERENCES schedule(id) ON DELETE CASCADE,
            check_date TEXT NOT NULL, check_time INTEGER NOT NULL,
            status TEXT NOT NULL CHECK(status IN ('NORMAL','LATE','ABSENT')),
            UNIQUE(user_id, schedule_id, check_date))""")
        db.execSQL("CREATE INDEX idx_checkin_user_date ON checkin(user_id, check_date)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS checkin")
        db.execSQL("DROP TABLE IF EXISTS schedule")
        db.execSQL("DROP TABLE IF EXISTS user")
        onCreate(db)
    }
}
