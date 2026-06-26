package com.example.listasmart.data

internal data class StoredUser(
    val id: Long,
    val name: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Long,
)

internal object UserDao {

    private val T = DatabaseContract.Users

    fun insert(
        db: Database,
        name: String,
        email: String,
        passwordHash: String,
        createdAt: Long,
    ): Long =
        db.insert(
            "INSERT INTO ${T.TABLE_NAME} " +
                "(${T.COLUMN_NAME}, ${T.COLUMN_EMAIL}, ${T.COLUMN_PASSWORD_HASH}, " +
                "${T.COLUMN_CREATED_AT}) " +
                "VALUES (?, ?, ?, ?)",
            arrayOf(name, email, passwordHash, createdAt),
        )

    fun findByEmail(db: Database, email: String): StoredUser? =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_EMAIL} = ?",
            arrayOf(email),
            ::map,
        ).firstOrNull()

    fun findById(db: Database, id: Long): StoredUser? =
        db.query(
            "SELECT * FROM ${T.TABLE_NAME} WHERE ${T.COLUMN_ID} = ?",
            arrayOf(id.toString()),
            ::map,
        ).firstOrNull()

    private fun map(row: Row): StoredUser =
        StoredUser(
            id = row.getLong(T.COLUMN_ID),
            name = row.getString(T.COLUMN_NAME).orEmpty(),
            email = row.getString(T.COLUMN_EMAIL).orEmpty(),
            passwordHash = row.getString(T.COLUMN_PASSWORD_HASH).orEmpty(),
            createdAt = row.getLong(T.COLUMN_CREATED_AT),
        )
}
