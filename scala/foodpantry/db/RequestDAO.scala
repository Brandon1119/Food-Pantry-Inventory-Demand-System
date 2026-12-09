package foodpantry.db

import scalikejdbc._
import foodpantry.domain.FamilyRequest

// ai-assisted: #1
// why: Needed assistance writing ScalikeJDBC queries with correct parameter mapping for the DAO pattern.
object RequestDAO extends BaseDAO[FamilyRequest]:

  override def getAll(): List[FamilyRequest] = DB.readOnly { implicit session =>
    sql"SELECT request_id, family_name, household_size, item_name, category, quantity, is_fulfilled FROM family_requests"
      .map { resultSet =>
        FamilyRequest(
          requestId = resultSet.string("request_id"),
          familyName = resultSet.string("family_name"),
          householdSize = resultSet.int("household_size"),
          itemName = resultSet.string("item_name"),
          category = resultSet.string("category"),
          quantity = resultSet.int("quantity"),
          isFulfilled = resultSet.boolean("is_fulfilled")
        )
      }.list.apply()
  }

  def add(request: FamilyRequest): Unit =
    DbHelper.executeUpdate:
      sql"""
        INSERT INTO family_requests (request_id, family_name, household_size, item_name, category, quantity, is_fulfilled)
        VALUES (${request.requestId}, ${request.familyName}, ${request.householdSize}, ${request.itemName}, ${request.category}, ${request.quantity}, ${request.isFulfilled})
      """

  override def delete(id: String): Unit =
    DbHelper.executeUpdate:
      sql"DELETE FROM family_requests WHERE request_id = ${id}"

  def update(request: FamilyRequest): Unit =
    DbHelper.executeUpdate:
      sql"""
        UPDATE family_requests 
        SET family_name = ${request.familyName}, 
            household_size = ${request.householdSize}, 
            item_name = ${request.itemName},
            category = ${request.category},
            quantity = ${request.quantity},
            is_fulfilled = ${request.isFulfilled}
        WHERE request_id = ${request.requestId}
      """

  def markFulfilled(id: String): Unit =
    DbHelper.executeUpdate:
      sql"UPDATE family_requests SET is_fulfilled = true WHERE request_id = ${id}"
