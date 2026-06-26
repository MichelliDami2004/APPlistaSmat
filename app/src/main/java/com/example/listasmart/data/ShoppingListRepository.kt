package com.example.listasmart.data

import android.content.Context
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ShoppingList
import com.example.listasmart.model.ShoppingListWithItems

interface ShoppingListRepository {

    fun getAllLists(): List<ShoppingList>

    fun getListWithItems(listId: Long): ShoppingListWithItems?

    fun createList(name: String): Long

    fun updateListName(listId: Long, name: String): Boolean

    fun deleteList(listId: Long): Boolean

    fun addItem(item: ListItem): Long

    fun updateItem(item: ListItem): Boolean

    fun deleteItem(itemId: Long): Boolean
}

class SqliteShoppingListRepository(
    private val database: Database,
    private val clock: () -> Long = System::currentTimeMillis,
) : ShoppingListRepository {

    override fun getAllLists(): List<ShoppingList> =
        ShoppingListDao.selectAll(database)

    override fun getListWithItems(listId: Long): ShoppingListWithItems? {
        val list = ShoppingListDao.selectById(database, listId) ?: return null
        val items = ListItemDao.selectByList(database, listId)
        return ShoppingListWithItems(
            shoppingList = list,
            items = items,
            totalEstimatedCents = ListItemDao.totalEstimatedCents(database, listId),
        )
    }

    override fun createList(name: String): Long {
        val now = clock()
        return ShoppingListDao.insert(database, name = name, createdAt = now, updatedAt = now)
    }

    override fun updateListName(listId: Long, name: String): Boolean =
        ShoppingListDao.updateName(database, listId, name, updatedAt = clock()) > 0

    override fun deleteList(listId: Long): Boolean =
        ShoppingListDao.delete(database, listId) > 0

    override fun addItem(item: ListItem): Long =
        ListItemDao.insert(database, item)

    override fun updateItem(item: ListItem): Boolean =
        ListItemDao.update(database, item) > 0

    override fun deleteItem(itemId: Long): Boolean =
        ListItemDao.delete(database, itemId) > 0

    companion object {
        fun create(context: Context): SqliteShoppingListRepository =
            SqliteShoppingListRepository(
                AndroidDatabase(DatabaseHelper(context.applicationContext).writableDatabase),
            )
    }
}
