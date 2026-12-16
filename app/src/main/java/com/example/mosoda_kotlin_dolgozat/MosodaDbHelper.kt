package com.example.mosoda_kotlin_dolgozat

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.mutableStateOf
import java.time.LocalDateTime

class MosodaDbHelper (context: Context) :
    SQLiteOpenHelper(context, "laundry.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
            """
                CREATE TABLE laundry(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                costumer STRING,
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
            put("costumer", mosas.costumer)
            put("startTime", mosas.startTime.toString())
            put("finishTime", mosas.finishTime?.toString())
            put("fee", mosas.fee)
        }
        writableDatabase.insert("laundry", null, values)
    }
    fun finishMosas(id:Int, finishTime: LocalDateTime, fee:Int) {
        val values = ContentValues().apply {
            put("finishTime", finishTime.toString())
            put("fee", fee)
        }
        writableDatabase.update("laundry", values, "id = ?", arrayOf(id.toString()))
    }
    fun getActiveMosasok() : List<Mosas> {
        val mosasok = mutableListOf<Mosas>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM laundry WHERE finishTime IS NULL",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                mosasok.add(readLaundry(it))
            }
        }
        return mosasok
    }
    fun getElozmenyekMosasok (): List<Mosas> {
        val mosasok = mutableListOf<Mosas>()

        val cursor = readableDatabase.rawQuery("SELECT * FROM laundry WHERE finishTime IS NOT NULL ORDER BY finishTime desc", null)
        cursor.use {
            while (it.moveToNext()) {
                mosasok.add(readLaundry(it))
            }
        }
        return mosasok
    }
    fun readLaundry(cursor: Cursor) : Mosas {
        return Mosas(
            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
            costumer = cursor.getString(cursor.getColumnIndexOrThrow("costumer")),
            weight = cursor.getInt(cursor.getColumnIndexOrThrow("weight")),
            startTime = LocalDateTime.parse(cursor.getString(cursor.getColumnIndexOrThrow("startTime"))),
            finishTime = if (cursor.isNull(cursor.getColumnIndexOrThrow("finishTime"))) null else LocalDateTime.parse(cursor.getString(cursor.getColumnIndexOrThrow("finishTime"))),
            fee = if (cursor.isNull(cursor.getColumnIndexOrThrow("fee"))) null else cursor.getInt(cursor.getColumnIndexOrThrow("fee"))
        )
    }
    }
