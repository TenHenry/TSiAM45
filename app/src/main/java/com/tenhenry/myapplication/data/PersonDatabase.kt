package com.tenhenry.myapplication.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class PersonDatabase(context: Context) : SQLiteOpenHelper(context, "people.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE people (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                phone TEXT NOT NULL,
                email TEXT NOT NULL,
                address TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun getAll(): List<Person> =
        readableDatabase.query("people", COLUMNS, null, null, null, null, null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Person(
                            id = cursor.getLong(0),
                            firstName = cursor.getString(1),
                            lastName = cursor.getString(2),
                            birthDate = cursor.getString(3),
                            phone = cursor.getString(4),
                            email = cursor.getString(5),
                            address = cursor.getString(6)
                        )
                    )
                }
            }
        }

    fun insert(person: Person) {
        writableDatabase.insertOrThrow("people", null, person.toValues())
    }

    fun update(person: Person) {
        writableDatabase.update("people", person.toValues(), "id = ?", arrayOf(person.id.toString()))
    }

    fun delete(id: Long) {
        writableDatabase.delete("people", "id = ?", arrayOf(id.toString()))
    }

    private fun Person.toValues() = ContentValues().apply {
        put("first_name", firstName)
        put("last_name", lastName)
        put("birth_date", birthDate)
        put("phone", phone)
        put("email", email)
        put("address", address)
    }

    private companion object {
        val COLUMNS =
            arrayOf("id", "first_name", "last_name", "birth_date", "phone", "email", "address")
    }
}
