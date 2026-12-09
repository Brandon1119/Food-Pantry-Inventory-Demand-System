package foodpantry.db

import scalikejdbc._
import foodpantry.domain.Identifiable

trait BaseDAO[T <: Identifiable]:
  def getAll(): List[T]
  def delete(id: String): Unit

object DbHelper:
  def executeUpdate(query: scalikejdbc.SQL[Nothing, scalikejdbc.NoExtractor]): Unit =
    DB.localTx { implicit session =>
      query.update.apply()
    }
