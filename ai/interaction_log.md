# Template 2 — AI Interaction Log

Log every significant AI prompt that influenced your code or your write-up. Each row is one prompt. 
Requirement: Minimum 10 entries.

| # | Prompt you sent | AI tool | AI response — short summary | What YOU changed (paraphrase / fix / accept verbatim) | Module / file |

| 1 | 
make sure all the code is written in ScalaFx code. Structure a Scala 3 sbt project that uses ScalaFX for behaviour, for the tab layouts, and DerbyDB (via ScalikeJDBC) for persistence.
| Gemini |
| use scalikejdbc with Derby for persistence, and will build the 4 required screens using a pure ScalaFX TabPane.|
| Accept the codes given.|
| MainApp.scala|

| 2 | 
require at least 4 distinct screens and working navigation, application should be divided into four core tabs.

Tab 1: Inventory Management
Purpose: Allows the pantry coordinator to log new food donations and track what is currently in stock, paying special attention to expiring items.

Key Functions:

Add new  to the inventory.

Update quantities or remove spoiled items.

View a real-time list of all available stock.

ScalaFX Controls to Use:

TextField: For entering the item name and quantity.

ComboBox: A dropdown menu to select the food category (e.g., Canned Goods, Fresh Produce, Dairy).

TableView: Bound to an ObservableBuffer[InventoryItem] to display the current stock in a clean grid.

Button: "Add to Stock" and "Delete Item" buttons (using the onAction = handle { ... } syntax).

Tab 2: Family & Demand Requests
Purpose: Logs the families seeking aid and their specific food requests.

Key Functions:

Register a new family (ID, Name, Family Size).

Create a new FamilyRequest specifying which items and quantities they need.

Display a list of all pending requests that have not yet been fulfilled.

ScalaFX Controls to Use:

TextField: For inputting family details.

Spinner or TextField: To input the family size (so you know how much food they require).

ListView: To show a scrollable list of pending FamilyRequest objects.

Label: To display error messages if a user tries to submit an invalid form.

Tab 3: Distribution Planner
Purpose: The core intelligence of your application. This tab matches the available inventory to the pending family requests while attempting to minimize food waste.

Key Functions:

Algorithmically suggest which items to give to which family.

Approve and fulfill a request, which automatically deducts the quantities from the InventoryList.

ScalaFX Controls to Use:

ListView (Left side): Select a pending family request.

TableView (Right side): Shows the system's suggested allocation of food.

Button: A prominent "Fulfill Request" button that executes the transaction and updates the reactive properties.

Tab 4: Dashboard & Reports (Waste Minimization)
Purpose: Provides a high-level overview of the pantry's health and impact, directly tying into the "No Poverty" SDG goal.

Key Functions:

Display total families fed this week.

Show a critical alert list for food items expiring within the next 48 hours.

ScalaFX Controls to Use:

Label (styled with large fonts): To show big metric numbers (e.g., "50 Families Fed").

ListView: Highlighted in red to show items about to expire.

To set up the navigation, use a BorderPane as main layout. You would place a vertical VBox on the left side containing four navigation buttons and swap out the center pane whenever a button is clicked.
| Gemini |
| Create code for the tab and create InventoryDAO.scala and 
RequestDAO.scala|
| Accept the codes given. Start to implement and modify the functions.|
| InventoryDAO.scala
RequestDAO.scala
MainApp.scala|


| 3 | 
Write a DAO object in Scala that uses ScalikeJDBC to insert and retrieve FamilyRequests.
| Gemini |
| Insert and select methods. |
| Fixed incorrect mapping for Map parameter.|
| RequestDAO.scala |

| 4 | 
Build a sidebar navigation UI in ScalaFX using BorderPane
| Gemini |
| Suggested a VBox on the left of a BorderPane and updating the center content on click.|
| Renamed buttons, added custom colors, and linked to my custom View methods.|
| MainApp.scala |

| 5 | 
In models.scala, define the "blueprints" for the objects your app works with, like the physical food items and the family requests.
| Gemini |
| AI- generated codes. |
| Accept the changes.|
| Models.scala|

| 6 | 
Why still appear java style code? Refine it with using scala 3 code, a proper scalafx to write the code.
| Gemini |
| Starts to analyse and make the changes on those code using javafx  |
| Asked again.|
| Models.scala |

| 7 | 
When I run sbt in sbt shell, it appears errors, how to solve it?
| Gemini |
| Solve the errors with adding few information of code|
| Accept the code.|
| build.sbt |

| 8 | 
in the application, it should have a file button and help button at the top left side of the app,

inside file button should contains close application option, when click the close button, it will auto close the application.

inside about button it should contain about function, when click about, it will appear the information of the application, such as app name, app version, app author name. 

add these button for this application
| Gemini |
| Menu bar is added.|
| Accept the changes, and perform some modification such as name, app information.|
| MainApp.scala |

| 9 | 
In family request tab, missing status column, add it
| Gemini |
| Adding status column| 
|Accept the changes.|
|Models.scala
RequestDAO.scala
MainApp.scala|

| 10 | 
in family request tab, it should add a function that quantity of item that they want to request, and display quantity requested item in the table. In the edit selected button, it should also have a function that can edit quantity requested item 
| Gemini |
| Adding quantity requested item function, display in the table as well.  |
| Accept the changes.|
| Models.scala
Database.scala
RequestDAO.scala
MainApp.scala |

| 11 | 
for distribution planner tab, it should have:
a generate plan button that can generate daily allocation plan 
a confirm & dispatch button, when click this button, it will fulfill all the request within in this plan, and it will turn the request status from pending to fullfiled, and state out the item, and quatity item that will be dispatch for each request family
| Gemini |
| Confirm & Dispatch" Logic:
Iterate through the generated Allocation list.
Decrement the allocated quantities from the corresponding PantryItems in the database using InventoryDAO.updateQuantity.
Mark the corresponding FamilyRequests as fulfilled in the database using RequestDAO.markFulfilled.
Update the UI state (inventoryData and requestsData) to reflect the changes.
Clear the current plan and show a success popup. | 
| Accept the changes. Rename variables.|
| Models.scala
MainApp.scala |

| 12 | 
when I add the same inventory item, by increasing the quantity of the items, it should not create a new row for that items, it should sync the quantity of that item only.
| Gemini |
| The system automatically adds the new quantity to the existing item's quantity in the database and updates the table directly, keeping everything in a single row.|
|Accept the changes; refine the syntax|
| MainApp.scala |

| 13 | 
for family request tab and distribution tab, it should state out the item name and the quantity for that item in table, and it will auto sync the data when it dispatched or have any changes.
| Gemini |
| Add an "Item Name" column.
Keep the "Category" column.
The table will dynamically update if a fulfilled request has its item's inventory status change (auto-sync).| 
|Accept the changes.|
|Models.scala
RequestDAO.scala
MainApp.scala|

| 14 | 
at dashboard tab, create 2 table at below empty space.
1. add a table named with header Daily Dispatched Items, to display daily dispatch item list, which contains item name,  total quantity of that item dispatched, number of family received that item.

2. add one more table named with header Total Item Requested (Pending), to display current request item list, which contains item name, total quantity of that item requested, number of family requested for that item.

all the data in this 2 table will be always sync with the data at family request tab, distribution tab
| Gemini |
| Table Generated| 
|Accept the changes.|
|MainApp.scala|

| 15 | 
draft a basic README for my sbt project
| Gemini |
| Generated standard sbt instructions.| 
|Modified to include my specific run instructions and my own summary of the app features.|
|README.md|