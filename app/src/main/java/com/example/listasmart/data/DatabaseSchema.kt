package com.example.listasmart.data

object DatabaseSchema {

    fun create(db: Database) {
        db.execSQL(DatabaseContract.SQL_CREATE_USERS)
        db.execSQL(DatabaseContract.SQL_CREATE_SHOPPING_LISTS)
        db.execSQL(DatabaseContract.SQL_CREATE_LIST_ITEMS)
        db.execSQL(DatabaseContract.SQL_CREATE_PRODUCTS)
        db.execSQL(DatabaseContract.SQL_CREATE_MARKETS)
        db.execSQL(DatabaseContract.SQL_CREATE_PRICE_RECORDS)
    }

    fun drop(db: Database) {
        db.execSQL(DatabaseContract.SQL_DROP_PRICE_RECORDS)
        db.execSQL(DatabaseContract.SQL_DROP_PRODUCTS)
        db.execSQL(DatabaseContract.SQL_DROP_MARKETS)
        db.execSQL(DatabaseContract.SQL_DROP_LIST_ITEMS)
        db.execSQL(DatabaseContract.SQL_DROP_SHOPPING_LISTS)
        db.execSQL(DatabaseContract.SQL_DROP_USERS)
    }
}
