# Personal Reflection

**Student Name:** Brandon Lee Cheng Yi  
**Student ID:** 23091754  

## Application of Object-Oriented Programming (OOP)
When designing the Food Pantry Inventory & Demand application, my primary focus is to embed robust Object-Oriented Programming (OOP) principles directly into the domain logic to ensure its scalability and maintainability. To satisfy the inheritance and subtype polymorphism requirements, I also applied the sealed trait Identifiable in Models.scala. By designing both PantryItem and FamilyRequest to extend this trait and explicitly override the displayText method, I created a strict contract that makes sure all data entities share a common identity structure. 

To demonstrate parametric polymorphism, I abstracted the database layer by creating the BaseDAO[T <: Identifiable] generic trait. This allowed me to define standard operations such as getAll() and delete() at once, and then reuse them across the InventoryDAO and RequestDAO implementations. Last but not least, I used encapsulation in the Inventory domain class by declaring the internal list of items as private val items: List[T]. It helps to avoid external UI components simply modifying the data and makes sure all interactions run in controlled, safe methods.

## Problems Encountered and Resolved
A main challenge during development is ensuring the application would not face any crashes when the user inputs incorrectly, which is strictly required for robustness. At the beginning, when a user typed letters into numeric fields, such as the Quantity box, the standard .toInt method would throw a NumberFormatException and crash the entire ScalaFX window instantly. Besides, writing Java-style try/catch blocks for every single input field made the codebase messy and long.

To solve this, I utilised Scala's functional exception handling, which is scala.util.Try. I wrapped all risky parsing operations, such as Try(quantityField.text.value.toInt).toOption, this helps to attempt the conversion and returns None safely if it fails instead of crashing the program. Not only that, I can intercept invalid inputs and trigger a friendly ScalaFX alert popup to make a warning to the user when they enter an invalid number. This method ensures the application runs smoothly but also perfectly satisfies the invalid input handling and  Option/Try wrapping safely.

## Strengths and Weaknesses
The core strength of my application lies in the DRY (Don't Repeat Yourself) principle and Domain-Driven Design. By introducing the DbHelper object, I centralised the repetitive scalikejdbc,  it helps to clean up the DAO classes efficiently. 

However, a critical evaluation of my architecture noticed that MainApp.scala is the weakest point of the design. MainApp.scala violates the single responsibility principle because it initialises the database, configures the main layout, and manually wires together all four distinct UI screens, which are Inventory, Family Requests, Distribution and Dashboard. 

If I have another week to refine this project, I would like to implement the Model-View-Controller (MVC) architectural pattern into this project, in which I will extract the logic for each of the four tabs into their own dedicated classes. For example, split the inventory part to InventoryView.scala and InventoryController.scala, this will separate the UI logic from the main application runner, making the codebase easier to navigate, test, and scale.
