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
                startTime DATE NOT NULL,
                finishTime DATE,
                fee INTEGER
                )
            """.trimIndent()
            )
        }
        override fun onUpgrade(db: SQLiteDatabase, oV:Int, nV:Int) {
            db.execSQL("DROP TABLE IF EXISTS laundry")
            onCreate(db)
        }
    fun addMosas(mosas: Mosas) {
        val values = android.content.ContentValues().apply {
            put("weight", mosas.weight)
            put("startTime", mosas.startTime.toString())
            put("finishTime", mosas.finishTime?.toString())
            put("fee", mosas.fee)
        }
        writableDatabase.insert("laundry", null, values)
    }
    }