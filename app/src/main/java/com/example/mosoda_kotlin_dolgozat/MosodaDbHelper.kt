package com.example.mosoda_kotlin_dolgozat

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MosodaDbHelper (context: Context) :
    SQLiteOpenHelper(context, "laundry.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
            """
                CREATE TABLE laundry(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                weight INTEGER NOT NULL,
                startTime INTEGER NOT NULL,
                finishTime INTEGER,
                fee INTEGER
                )
            """.trimIndent()
            )
        }
        override fun onUpgrade(db: SQLiteDatabase, oV:Int, nV:Int) {
            db.execSQL("DROP TABLE IF EXISTS laundry")
            onCreate(db)
        }
    }