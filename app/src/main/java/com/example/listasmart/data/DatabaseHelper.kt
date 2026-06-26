package com.example.listasmart.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DatabaseContract.DATABASE_NAME,
    null,
    DatabaseContract.DATABASE_VERSION,
) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        DatabaseSchema.create(AndroidDatabase(db))
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        val database = AndroidDatabase(db)
        if (oldVersion < 3) {
            DatabaseSchema.drop(database)
            DatabaseSchema.create(database)
            return
        }
        if (oldVersion < 4) {
            database.execSQL(DatabaseContract.SQL_MIGRATE_USERS_ADD_NAME)
        }
        if (oldVersion < 5) {
            database.execSQL(DatabaseContract.SQL_MIGRATE_PRODUCTS_ADD_BRAND)
        }
        if (oldVersion < 6) {
            database.execSQL(DatabaseContract.SQL_MIGRATE_PRODUCTS_ADD_FAVORITE)
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        if (!db.isReadOnly) {
            DatabaseSeeder.seedIfEmpty(AndroidDatabase(db))
        }
    }
}
