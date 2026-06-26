package com.example.listasmart.data

object DatabaseContract {

    const val DATABASE_NAME: String = "lista_smart.db"

    const val DATABASE_VERSION: Int = 6

    object Users {
        const val TABLE_NAME: String = "users"
        const val COLUMN_ID: String = "_id"

        const val COLUMN_NAME: String = "name"

        const val COLUMN_EMAIL: String = "email"

        const val COLUMN_PASSWORD_HASH: String = "password_hash"
        const val COLUMN_CREATED_AT: String = "created_at"
    }

    object ShoppingLists {
        const val TABLE_NAME: String = "shopping_lists"
        const val COLUMN_ID: String = "_id"
        const val COLUMN_NAME: String = "name"
        const val COLUMN_CREATED_AT: String = "created_at"
        const val COLUMN_UPDATED_AT: String = "updated_at"
    }

    object ListItems {
        const val TABLE_NAME: String = "list_items"
        const val COLUMN_ID: String = "_id"

        const val COLUMN_LIST_ID: String = "list_id"
        const val COLUMN_NAME: String = "name"
        const val COLUMN_QUANTITY: String = "quantity"
        const val COLUMN_UNIT_PRICE_CENTS: String = "unit_price_cents"
        const val COLUMN_SUPERMARKET: String = "supermarket"
        const val COLUMN_FAVORITE: String = "favorite"
        const val COLUMN_PURCHASED: String = "purchased"
    }

    object Products {
        const val TABLE_NAME: String = "products"
        const val COLUMN_ID: String = "_id"
        const val COLUMN_NAME: String = "name"

        const val COLUMN_NAME_NORMALIZED: String = "name_normalized"
        const val COLUMN_CATEGORY: String = "category"

        const val COLUMN_BRAND: String = "brand"
        const val COLUMN_BARCODE: String = "barcode"

        const val COLUMN_FAVORITE: String = "favorite"
        const val COLUMN_CREATED_AT: String = "created_at"
    }

    object Markets {
        const val TABLE_NAME: String = "markets"
        const val COLUMN_ID: String = "_id"
        const val COLUMN_NAME: String = "name"

        const val COLUMN_NAME_NORMALIZED: String = "name_normalized"
        const val COLUMN_CREATED_AT: String = "created_at"
    }

    object PriceRecords {
        const val TABLE_NAME: String = "price_records"
        const val COLUMN_ID: String = "_id"

        const val COLUMN_PRODUCT_ID: String = "product_id"

        const val COLUMN_MARKET_ID: String = "market_id"
        const val COLUMN_PRICE_CENTS: String = "price_cents"
        const val COLUMN_RECORDED_AT: String = "recorded_at"
    }

    val SQL_CREATE_USERS: String =
        "CREATE TABLE ${Users.TABLE_NAME} (" +
            "${Users.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "${Users.COLUMN_NAME} TEXT NOT NULL DEFAULT '', " +
            "${Users.COLUMN_EMAIL} TEXT NOT NULL UNIQUE, " +
            "${Users.COLUMN_PASSWORD_HASH} TEXT NOT NULL, " +
            "${Users.COLUMN_CREATED_AT} INTEGER NOT NULL DEFAULT 0" +
            ")"

    val SQL_MIGRATE_USERS_ADD_NAME: String =
        "ALTER TABLE ${Users.TABLE_NAME} ADD COLUMN ${Users.COLUMN_NAME} TEXT NOT NULL DEFAULT ''"

    val SQL_CREATE_SHOPPING_LISTS: String =
        "CREATE TABLE ${ShoppingLists.TABLE_NAME} (" +
            "${ShoppingLists.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "${ShoppingLists.COLUMN_NAME} TEXT NOT NULL, " +
            "${ShoppingLists.COLUMN_CREATED_AT} INTEGER NOT NULL DEFAULT 0, " +
            "${ShoppingLists.COLUMN_UPDATED_AT} INTEGER NOT NULL DEFAULT 0" +
            ")"

    val SQL_CREATE_LIST_ITEMS: String =
        "CREATE TABLE ${ListItems.TABLE_NAME} (" +
            "${ListItems.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "${ListItems.COLUMN_LIST_ID} INTEGER NOT NULL, " +
            "${ListItems.COLUMN_NAME} TEXT NOT NULL, " +
            "${ListItems.COLUMN_QUANTITY} INTEGER NOT NULL DEFAULT 1, " +
            "${ListItems.COLUMN_UNIT_PRICE_CENTS} INTEGER NOT NULL DEFAULT 0, " +
            "${ListItems.COLUMN_SUPERMARKET} TEXT, " +
            "${ListItems.COLUMN_FAVORITE} INTEGER NOT NULL DEFAULT 0, " +
            "${ListItems.COLUMN_PURCHASED} INTEGER NOT NULL DEFAULT 0, " +
            "FOREIGN KEY(${ListItems.COLUMN_LIST_ID}) REFERENCES " +
            "${ShoppingLists.TABLE_NAME}(${ShoppingLists.COLUMN_ID}) ON DELETE CASCADE" +
            ")"

    val SQL_CREATE_PRODUCTS: String =
        "CREATE TABLE ${Products.TABLE_NAME} (" +
            "${Products.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "${Products.COLUMN_NAME} TEXT NOT NULL, " +
            "${Products.COLUMN_NAME_NORMALIZED} TEXT NOT NULL UNIQUE, " +
            "${Products.COLUMN_CATEGORY} TEXT, " +
            "${Products.COLUMN_BRAND} TEXT, " +
            "${Products.COLUMN_BARCODE} TEXT, " +
            "${Products.COLUMN_FAVORITE} INTEGER NOT NULL DEFAULT 0, " +
            "${Products.COLUMN_CREATED_AT} INTEGER NOT NULL DEFAULT 0" +
            ")"

    val SQL_MIGRATE_PRODUCTS_ADD_BRAND: String =
        "ALTER TABLE ${Products.TABLE_NAME} ADD COLUMN ${Products.COLUMN_BRAND} TEXT"

    val SQL_MIGRATE_PRODUCTS_ADD_FAVORITE: String =
        "ALTER TABLE ${Products.TABLE_NAME} ADD COLUMN " +
            "${Products.COLUMN_FAVORITE} INTEGER NOT NULL DEFAULT 0"

    val SQL_CREATE_MARKETS: String =
        "CREATE TABLE ${Markets.TABLE_NAME} (" +
            "${Markets.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "${Markets.COLUMN_NAME} TEXT NOT NULL, " +
            "${Markets.COLUMN_NAME_NORMALIZED} TEXT NOT NULL UNIQUE, " +
            "${Markets.COLUMN_CREATED_AT} INTEGER NOT NULL DEFAULT 0" +
            ")"

    val SQL_CREATE_PRICE_RECORDS: String =
        "CREATE TABLE ${PriceRecords.TABLE_NAME} (" +
            "${PriceRecords.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "${PriceRecords.COLUMN_PRODUCT_ID} INTEGER NOT NULL, " +
            "${PriceRecords.COLUMN_MARKET_ID} INTEGER NOT NULL, " +
            "${PriceRecords.COLUMN_PRICE_CENTS} INTEGER NOT NULL, " +
            "${PriceRecords.COLUMN_RECORDED_AT} INTEGER NOT NULL DEFAULT 0, " +
            "FOREIGN KEY(${PriceRecords.COLUMN_PRODUCT_ID}) REFERENCES " +
            "${Products.TABLE_NAME}(${Products.COLUMN_ID}) ON DELETE CASCADE, " +
            "FOREIGN KEY(${PriceRecords.COLUMN_MARKET_ID}) REFERENCES " +
            "${Markets.TABLE_NAME}(${Markets.COLUMN_ID}) ON DELETE CASCADE" +
            ")"

    val SQL_DROP_LIST_ITEMS: String = "DROP TABLE IF EXISTS ${ListItems.TABLE_NAME}"
    val SQL_DROP_SHOPPING_LISTS: String = "DROP TABLE IF EXISTS ${ShoppingLists.TABLE_NAME}"
    val SQL_DROP_USERS: String = "DROP TABLE IF EXISTS ${Users.TABLE_NAME}"
    val SQL_DROP_PRICE_RECORDS: String = "DROP TABLE IF EXISTS ${PriceRecords.TABLE_NAME}"
    val SQL_DROP_PRODUCTS: String = "DROP TABLE IF EXISTS ${Products.TABLE_NAME}"
    val SQL_DROP_MARKETS: String = "DROP TABLE IF EXISTS ${Markets.TABLE_NAME}"
}
