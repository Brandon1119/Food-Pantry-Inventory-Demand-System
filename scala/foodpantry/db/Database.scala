package foodpantry.db

import scalikejdbc._
import scala.util.Try

object Database:
  def init(): Unit =
    ConnectionPool.singleton("jdbc:derby:pantry_v6.db;create=true", "", "")

    DB.autoCommit { implicit session =>
      Try:
        sql"""
          CREATE TABLE pantry_items (
            id VARCHAR(255) PRIMARY KEY,
            name VARCHAR(255) NOT NULL,
            quantity INT NOT NULL,
            category VARCHAR(255) NOT NULL
          )
        """.execute.apply()
      
      Try:
        sql"""
          CREATE TABLE family_requests (
            request_id VARCHAR(255) PRIMARY KEY,
            family_name VARCHAR(255) NOT NULL,
            household_size INT NOT NULL,
            item_name VARCHAR(255) NOT NULL,
            category VARCHAR(255) NOT NULL,
            quantity INT NOT NULL,
            is_fulfilled BOOLEAN NOT NULL
          )
        """.execute.apply()
    }
    
    seedData()

  private def seedData(): Unit =
    DB.localTx { implicit session =>
      val count = sql"SELECT COUNT(1) FROM pantry_items".map(_.int(1)).single.apply().getOrElse(0)
      if count == 0 then
        sql"INSERT INTO pantry_items (id, name, quantity, category) VALUES ('item-1', 'Canned Beans', 50, 'Canned')".update.apply()
        sql"INSERT INTO pantry_items (id, name, quantity, category) VALUES ('item-2', 'Fresh Milk', 20, 'Dairy')".update.apply()
        sql"INSERT INTO pantry_items (id, name, quantity, category) VALUES ('item-3', 'Bread', 15, 'Grains')".update.apply()
        sql"INSERT INTO pantry_items (id, name, quantity, category) VALUES ('item-4', 'Rice (5kg)', 10, 'Grains')".update.apply()
        
        sql"INSERT INTO family_requests (request_id, family_name, household_size, item_name, category, quantity, is_fulfilled) VALUES ('req-1', 'Smith Family', 4, 'Canned Beans', 'Canned', 5, false)".update.apply()
        sql"INSERT INTO family_requests (request_id, family_name, household_size, item_name, category, quantity, is_fulfilled) VALUES ('req-2', 'Al-Fayed Family', 6, 'Bread', 'Grains', 10, false)".update.apply()
        sql"INSERT INTO family_requests (request_id, family_name, household_size, item_name, category, quantity, is_fulfilled) VALUES ('req-3', 'Chen Family', 3, 'Fresh Milk', 'Dairy', 2, false)".update.apply()
        sql"INSERT INTO family_requests (request_id, family_name, household_size, item_name, category, quantity, is_fulfilled) VALUES ('req-4', 'Davis Family', 2, 'Canned Beans', 'Canned', 4, true)".update.apply()
    }
