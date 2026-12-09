package foodpantry.db

import scalikejdbc._
import foodpantry.domain.PantryItem

object InventoryDAO extends BaseDAO[PantryItem]:

  override def getAll(): List[PantryItem] = DB.readOnly { implicit session =>
    sql"SELECT id, name, quantity, category FROM pantry_items"
      .map { resultSet =>
        val itemId = resultSet.string("id")
        val itemName = resultSet.string("name")
        val qty = resultSet.int("quantity")
        val category = resultSet.string("category")
        PantryItem(itemId, itemName, qty, category)
      }.list.apply()
  }

  def add(item: PantryItem): Unit =
    DbHelper.executeUpdate:
      sql"""
        INSERT INTO pantry_items (id, name, quantity, category)
        VALUES (${item.id}, ${item.name}, ${item.quantity}, ${item.category})
      """

  override def delete(id: String): Unit =
    DbHelper.executeUpdate:
      sql"DELETE FROM pantry_items WHERE id = ${id}"

  def updateQuantity(id: String, newQty: Int): Unit =
    DbHelper.executeUpdate:
      sql"UPDATE pantry_items SET quantity = ${newQty} WHERE id = ${id}"
