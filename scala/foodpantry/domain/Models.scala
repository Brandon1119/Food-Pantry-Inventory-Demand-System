package foodpantry.domain

import java.time.LocalDate
import scala.util.Try

sealed trait Identifiable:
  def id: String
  def displayText: String

object DomainHelpers:
  def parseDate(dateStr: String): Option[LocalDate] =
    Try(LocalDate.parse(dateStr)).toOption

case class PantryItem(
  id: String, 
  name: String, 
  quantity: Int, 
  category: String
) extends Identifiable:
  override def displayText: String = s"$name ($category)"

class Inventory[T <: Identifiable](private val items: List[T]):
  def addItem(item: T): Inventory[T] = new Inventory(item :: items)
  def getItems: List[T] = items

case class FamilyRequest(
  requestId: String, 
  familyName: String, 
  householdSize: Int,
  itemName: String,
  category: String,
  quantity: Int,
  isFulfilled: Boolean = false
) extends Identifiable:
  override def id: String = requestId
  override def displayText: String = s"Request from $familyName for $itemName"

  def fulfill: FamilyRequest = this.copy(isFulfilled = true)

case class Allocation(
  id: String,
  recipientFamily: String,
  allocatedItemName: String,
  category: String,
  quantity: Int,
  requestId: String,
  pantryItemId: String
)

case class DistributionPlan(
  planId: String, 
  date: LocalDate, 
  allocations: Map[String, List[PantryItem]]
)
