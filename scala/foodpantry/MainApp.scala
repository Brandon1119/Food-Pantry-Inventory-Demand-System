package foodpantry

import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.{Button, ComboBox, Label, TableColumn, TableView, TextField, Alert, MenuBar, Menu, MenuItem}
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.layout.{BorderPane, GridPane, HBox, VBox}
import scalafx.geometry.Insets
import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.StringProperty
import foodpantry.db.{Database, InventoryDAO, RequestDAO}
import foodpantry.domain.{PantryItem, FamilyRequest}
import java.util.UUID

object MainApp extends JFXApp3:

  val inventoryData: ObservableBuffer[PantryItem] = ObservableBuffer[PantryItem]()
  val requestsData: ObservableBuffer[FamilyRequest] = ObservableBuffer[FamilyRequest]()

  override def start(): Unit =
    Database.init()
    loadData()

    stage = new JFXApp3.PrimaryStage:
      title = "Food Pantry Inventory & Demand"
      width = 900
      height = 650

      scene = new Scene:
        // ai-assisted: #2
        // why: AI suggested BorderPane for standard sidebar navigation layout, saving me time on manual VBox placement.
        root = new BorderPane:
          val btnStyle = "-fx-text-fill: white; -fx-font-size: 14px; -fx-background-color: transparent; -fx-cursor: hand;"
          
          val btnInventory = new Button("1. Inventory"):
            style = btnStyle
          val btnRequests = new Button("2. Family Requests"):
            style = btnStyle
          val btnDist = new Button("3. Distribution"):
            style = btnStyle
          val btnDash = new Button("4. Dashboard"):
            style = btnStyle

          val navBox = new VBox:
            padding = Insets(20)
            spacing = 15
            style = "-fx-background-color: #2c3e50;"
            children = Seq(
              new Label("Navigation"):
                style = "-fx-text-fill: #ecf0f1; -fx-font-size: 18px; -fx-font-weight: bold;"
              , btnInventory, btnRequests, btnDist, btnDash
            )
          
          left = navBox
          center = createInventoryView()

          val menuBar = new MenuBar:
            menus = Seq(
              new Menu("File"):
                items = Seq(
                  new MenuItem("Close"):
                    onAction = handle:
                      sys.exit(0)
                )
              ,
              new Menu("Help"):
                items = Seq(
                  new MenuItem("About"):
                    onAction = handle:
                      new Alert(AlertType.Information):
                        title = "About"
                        headerText = "Food Pantry Inventory & Demand"
                        contentText = "App Name: Food Pantry Inventory & Demand\nVersion: 1.0\nStudent Name / Author: Brandon Lee Cheng Yi\nCopyright: © 2026 Brandon Lee Cheng Yi. All Rights Reserved."
                      .showAndWait()
                )
            )
          top = menuBar

          Seq(btnInventory, btnRequests, btnDist, btnDash).foreach: btn =>
            btn.onAction = handle:
              center = btn.text.value match
                case "1. Inventory" => createInventoryView()
                case "2. Family Requests" => createRequestsView()
                case "3. Distribution" => createDistributionView()
                case "4. Dashboard" => createDashboardView()
                case _ => createInventoryView()

  def loadData(): Unit =
    inventoryData.clear()
    inventoryData.addAll(InventoryDAO.getAll())
    
    requestsData.clear()
    requestsData.addAll(RequestDAO.getAll())

  def createInventoryView(): VBox =
    val headerTitle = new Label("Inventory Management"):
      style = "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1a237e;"
    val headerSub = new Label("Manage available food items."):
      style = "-fx-text-fill: #546e7a;"

    val searchField = new TextField:
      promptText = "Search items by name..."
      prefWidth = 300
    val categoryFilter = new ComboBox[String](Seq("All Categories", "Vegetables", "Grains", "Dairy", "Canned", "Meat", "Other")):
      value = "All Categories"
    
    val filteredData = new ObservableBuffer[PantryItem]()
    
    def applyFilters(): Unit =
      val text = searchField.text.value.toLowerCase
      val categoryValue = categoryFilter.value.value
      val result = inventoryData.filter: item =>
        val matchesName = text.isEmpty || item.name.toLowerCase.contains(text)
        val matchesCategory = categoryValue == null || categoryValue == "All Categories" || item.category == categoryValue
        matchesName && matchesCategory
      filteredData.clear()
      filteredData.addAll(result)
    
    applyFilters()
    inventoryData.onChange((_, _) => applyFilters())

    searchField.text.onChange((_, _, _) => applyFilters())
    categoryFilter.selectionModel.value.selectedItemProperty().onChange((_, _, _) => applyFilters())

    val resetBtn = new Button("Reset"):
      onAction = handle:
        searchField.clear()
        categoryFilter.value = "All Categories"

    val filterBox = new HBox:
      spacing = 15
      alignment = scalafx.geometry.Pos.CenterLeft
      padding = Insets(10)
      style = "-fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-background-radius: 5; -fx-background-color: #fafafa;"
      children = Seq(searchField, categoryFilter, resetBtn)

    val table = new TableView[PantryItem](filteredData):
      columns ++= Seq(
        new TableColumn[PantryItem, String]:
          text = "Name"
          cellValueFactory = cell => StringProperty(cell.value.name)
          prefWidth = 200
        ,
        new TableColumn[PantryItem, String]:
          text = "Quantity"
          cellValueFactory = cell => StringProperty(cell.value.quantity.toString)
          prefWidth = 100
        ,
        new TableColumn[PantryItem, String]:
          text = "Category"
          cellValueFactory = cell => StringProperty(cell.value.category)
          prefWidth = 120
      )
      prefHeight = 300

    val deleteBtn = new Button("Delete Selected"):
      style = "-fx-text-fill: #c62828; -fx-border-color: #c62828; -fx-border-radius: 4; -fx-background-color: #ffebee;"
    
    deleteBtn.onAction = handle:
      val selected = table.selectionModel.value.getSelectedItem
      if selected != null then
        InventoryDAO.delete(selected.id)
        inventoryData -= selected
      else
        new Alert(AlertType.Warning, "Please select an item to delete.").showAndWait()

    val actionBox = new HBox:
      spacing = 10
      alignment = scalafx.geometry.Pos.CenterRight
      children = Seq(new Label("Manage selected item"):
        style = "-fx-text-fill: #757575;"
      , deleteBtn)

    val nameField = new TextField:
      promptText = "Item Name"
    val qtyField = new TextField:
      promptText = "Quantity"
    val categoryCombo = new ComboBox[String](Seq("Vegetables", "Grains", "Dairy", "Canned", "Meat", "Other")):
      promptText = "Select Category"
    val addBtn = new Button("Add to Stock"):
      style = "-fx-background-color: #1a237e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"
      defaultButton = true

    addBtn.onAction = handle:
      import scala.util.Try
      val nameOpt = Option(nameField.text.value).filter(_.nonEmpty)
      val qtyOpt = Try(qtyField.text.value.toInt).toOption.filter(_ > 0)
      val catOpt = Option(categoryCombo.value.value).filter(_.nonEmpty)
      
      (nameOpt, qtyOpt, catOpt) match
        case (Some(name), Some(qty), Some(categoryValue)) =>
          val existingOpt = inventoryData.find(item => item.name.equalsIgnoreCase(name) && item.category == categoryValue)
          
          existingOpt match
            case Some(existing) =>
              val newQty = existing.quantity + qty
              InventoryDAO.updateQuantity(existing.id, newQty)
              val index = inventoryData.indexOf(existing)
              if index >= 0 then
                inventoryData(index) = existing.copy(quantity = newQty)
            case None =>
              val item = PantryItem(UUID.randomUUID().toString, name, qty, categoryValue)
              InventoryDAO.add(item)
              inventoryData += item
          
          nameField.clear()
          qtyField.clear()
          categoryCombo.selectionModel.value.clearSelection()
        case _ =>
          new Alert(AlertType.Error, "Please ensure all fields are correctly filled. Quantity must be positive, and Category must be selected.").showAndWait()

    val addForm = new GridPane:
      hgap = 15; vgap = 10
      padding = Insets(15)
      style = "-fx-background-color: #fff8e1; -fx-border-color: #ffc107; -fx-border-radius: 8; -fx-background-radius: 8;"
      
      add(new Label("\uD83D\uDCE6 Add Inventory Item"):
        style = "-fx-font-weight: bold; -fx-text-fill: #1a237e;"
      , 0, 0, 4, 1)
      add(new Label("Name:"), 0, 1); add(nameField, 1, 1)
      add(new Label("Quantity:"), 2, 1); add(qtyField, 3, 1)
      add(new Label("Category:"), 0, 2); add(categoryCombo, 1, 2)
      add(addBtn, 0, 3, 2, 1)

    new VBox:
      padding = Insets(20)
      spacing = 15
      style = "-fx-background-color: white;"
      children = Seq(headerTitle, headerSub, filterBox, table, actionBox, addForm)

  def createRequestsView(): VBox =
    val headerTitle = new Label("Family Request Log"):
      style = "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1a237e;"
    val headerSub = new Label("Log and manage recipient family request."):
      style = "-fx-text-fill: #546e7a;"

    val searchField = new TextField:
      promptText = "Search requests by family name..."
      prefWidth = 300
    val categoryFilter = new ComboBox[String](Seq("All Categories", "Vegetables", "Grains", "Dairy", "Canned", "Meat", "Other")):
      value = "All Categories"
    
    val filteredData = new ObservableBuffer[FamilyRequest]()
    filteredData.addAll(requestsData)

    def applyFilters(): Unit =
      val text = searchField.text.value.toLowerCase
      val categoryValue = categoryFilter.value.value
      val result = requestsData.filter: request =>
        (text.isEmpty || request.familyName.toLowerCase.contains(text)) &&
        (categoryValue == null || categoryValue == "All Categories" || request.category == categoryValue)
      filteredData.clear()
      filteredData.addAll(result)

    searchField.text.onChange((_, _, _) => applyFilters())
    categoryFilter.selectionModel.value.selectedItemProperty().onChange((_, _, _) => applyFilters())

    val resetBtn = new Button("Reset"):
      onAction = handle:
        searchField.clear()
        categoryFilter.value = "All Categories"

    val filterBox = new HBox:
      spacing = 15
      alignment = scalafx.geometry.Pos.CenterLeft
      padding = Insets(10)
      style = "-fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-background-radius: 5; -fx-background-color: #fafafa;"
      children = Seq(searchField, categoryFilter, resetBtn)

    val table = new TableView[FamilyRequest](filteredData):
      columns ++= Seq(
        new TableColumn[FamilyRequest, String]:
          text = "Request ID"
          cellValueFactory = cell => StringProperty(cell.value.requestId)
          prefWidth = 100
        ,
        new TableColumn[FamilyRequest, String]:
          text = "Family Name"
          cellValueFactory = cell => StringProperty(cell.value.familyName)
          prefWidth = 200
        ,
        new TableColumn[FamilyRequest, String]:
          text = "Household Size"
          cellValueFactory = cell => StringProperty(cell.value.householdSize.toString)
          prefWidth = 120
        ,
        new TableColumn[FamilyRequest, String]:
          text = "Item Name"
          cellValueFactory = cell => StringProperty(cell.value.itemName)
          prefWidth = 150
        ,
        new TableColumn[FamilyRequest, String]:
          text = "Category"
          cellValueFactory = cell => StringProperty(cell.value.category)
          prefWidth = 100
        ,
        new TableColumn[FamilyRequest, String]:
          text = "Quantity"
          cellValueFactory = cell => StringProperty(cell.value.quantity.toString)
          prefWidth = 100
        ,
        new TableColumn[FamilyRequest, String]:
          text = "Status"
          cellValueFactory = cell => StringProperty(if (cell.value.isFulfilled) "Fulfilled" else "Pending")
          cellFactory = (col: TableColumn[FamilyRequest, String]) =>
            new scalafx.scene.control.TableCell[FamilyRequest, String]:
              item.onChange((_, _, newValue) =>
                text = ""
                if newValue != null then
                  val badge = new Label(newValue):
                    style = if newValue == "Pending" then 
                      "-fx-background-color: #ffe0b2; -fx-text-fill: #e65100; -fx-padding: 3 10; -fx-background-radius: 12; -fx-font-weight: bold;"
                    else 
                      "-fx-background-color: #c8e6c9; -fx-text-fill: #2e7d32; -fx-padding: 3 10; -fx-background-radius: 12; -fx-font-weight: bold;"
                  graphic = badge
                else
                  graphic = null
              )
          prefWidth = 100
      )
      prefHeight = 300

    val editBtn = new Button("Edit Selected"):
      style = "-fx-text-fill: #1565c0; -fx-border-color: #1565c0; -fx-border-radius: 4; -fx-background-color: white;"
    val deleteBtn = new Button("Delete Selected"):
      style = "-fx-text-fill: #c62828; -fx-border-color: #c62828; -fx-border-radius: 4; -fx-background-color: #ffebee;"

    editBtn.onAction = handle:
      val selected = table.selectionModel.value.getSelectedItem
      if selected != null then
        val dialog = new scalafx.scene.control.Dialog[FamilyRequest]():
          initOwner(table.scene().window())
          title = "Edit Family Request"
          headerText = "Update the details of the family request"
        
        val buttonTypeOk = new scalafx.scene.control.ButtonType("Save", scalafx.scene.control.ButtonBar.ButtonData.OKDone)
        dialog.dialogPane().buttonTypes = Seq(buttonTypeOk, scalafx.scene.control.ButtonType.Cancel)
        
        val nameField = new TextField:
          text = selected.familyName
        val sizeField = new TextField:
          text = selected.householdSize.toString
        
        val itemNames = inventoryData.map(_.name).distinct.toSeq
        val itemCombo = new ComboBox[String](itemNames):
          value = selected.itemName
        val catLabel = new Label(selected.category):
          style = "-fx-text-fill: #555; -fx-padding: 5;"
        
        itemCombo.selectionModel.value.selectedItemProperty().onChange: (_, _, newValue) =>
          if newValue != null then
            val itemOpt = inventoryData.find(_.name == newValue)
            itemOpt.foreach(item => catLabel.text = item.category)
        
        val qtyField = new TextField:
          text = selected.quantity.toString
        val statusCombo = new ComboBox[String](Seq("Pending", "Fulfilled")):
          value = if selected.isFulfilled then "Fulfilled" else "Pending"
        
        val grid = new GridPane:
          hgap = 10
          vgap = 10
          padding = Insets(20, 50, 10, 10)
          add(new Label("Family Name:"), 0, 0)
          add(nameField, 1, 0)
          add(new Label("Household Size:"), 0, 1)
          add(sizeField, 1, 1)
          add(new Label("Item Name:"), 0, 2)
          add(itemCombo, 1, 2)
          add(new Label("Category:"), 2, 2)
          add(catLabel, 3, 2)
          add(new Label("Quantity:"), 0, 3)
          add(qtyField, 1, 3)
          add(new Label("Status:"), 0, 4)
          add(statusCombo, 1, 4)
        dialog.dialogPane().content = grid
        
        dialog.resultConverter = dialogButton =>
          if dialogButton == buttonTypeOk then
            import scala.util.Try
            val newSize = Try(sizeField.text.value.toInt).getOrElse(selected.householdSize)
            val newQty = Try(qtyField.text.value.toInt).getOrElse(selected.quantity)
            val newStatus = statusCombo.value.value == "Fulfilled"
            val newItemName = itemCombo.value.value
            val newCategory = catLabel.text.value
            selected.copy(familyName = nameField.text.value, householdSize = newSize, itemName = newItemName, category = newCategory, quantity = newQty, isFulfilled = newStatus)
          else null
        
        val result = dialog.showAndWait()
        result match
          case Some(updatedReq: FamilyRequest) =>
            RequestDAO.update(updatedReq)
            val index = requestsData.indexWhere(_.requestId == selected.requestId)
            if index >= 0 then requestsData(index) = updatedReq
            applyFilters()
          case _ =>
      else
        new Alert(AlertType.Warning, "Please select a request to edit.").showAndWait()
    
    deleteBtn.onAction = handle:
      val selected = table.selectionModel.value.getSelectedItem
      if selected != null then
        RequestDAO.delete(selected.requestId)
        requestsData -= selected
        applyFilters()
      else
        new Alert(AlertType.Warning, "Please select a request to delete.").showAndWait()

    val actionBox = new HBox:
      spacing = 10
      alignment = scalafx.geometry.Pos.CenterRight
      children = Seq(new Label("Manage selected request"):
        style = "-fx-text-fill: #757575;"
      , editBtn, deleteBtn)

    val familyNameField = new TextField:
      promptText = "Family Name"
    val familySizeField = new TextField:
      promptText = "Size (e.g. 4)"
    
    val addItemCombo = new ComboBox[String]():
      promptText = "Select Item"
    val addCatLabel = new Label("Category"):
      style = "-fx-text-fill: #999; -fx-padding: 5;"
    
    def refreshItemCombo(): Unit =
      val items = inventoryData.map(_.name).distinct.toSeq
      addItemCombo.items.value.clear()
      addItemCombo.items.value.addAll(items: _*)
    refreshItemCombo()
    inventoryData.onChange((_, _) => refreshItemCombo())
    
    addItemCombo.selectionModel.value.selectedItemProperty().onChange: (_, _, newValue) =>
      if newValue != null then
        val itemOpt = inventoryData.find(_.name == newValue)
        itemOpt.foreach(item => addCatLabel.text = item.category)
      else
        addCatLabel.text = "Category"

    val familyQtyField = new TextField:
      promptText = "Quantity (e.g. 5)"
    val addBtn = new Button("Add Request"):
      style = "-fx-background-color: #1a237e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"
      defaultButton = true
    val errorLabel = new Label:
      style = "-fx-text-fill: red;"

    addBtn.onAction = handle:
      import scala.util.Try
      val nameOpt = Option(familyNameField.text.value).filter(_.nonEmpty)
      val sizeOpt = Try(familySizeField.text.value.toInt).toOption.filter(_ > 0)
      val itemOpt = Option(addItemCombo.value.value)
      val catOpt = Option(addCatLabel.text.value).filter(_ != "Category")
      val qtyOpt = Try(familyQtyField.text.value.toInt).toOption.filter(_ > 0)

      (nameOpt, sizeOpt, itemOpt, catOpt, qtyOpt) match
        case (Some(name), Some(size), Some(itemName), Some(categoryValue), Some(qty)) =>
          val req = FamilyRequest(s"req-${UUID.randomUUID().toString.take(6)}", name, size, itemName, categoryValue, qty, isFulfilled = false)
          RequestDAO.add(req)
          requestsData += req
          applyFilters()
          
          familyNameField.clear()
          familySizeField.clear()
          familyQtyField.clear()
          addItemCombo.selectionModel.value.clearSelection()
          errorLabel.text = ""
        case _ =>
          errorLabel.text = "Please fill all fields correctly. Select an item."

    val addForm = new GridPane:
      hgap = 15; vgap = 10
      padding = Insets(15)
      style = "-fx-background-color: #e8eaf6; -fx-border-color: #3f51b5; -fx-border-radius: 8; -fx-background-radius: 8;"
      
      add(new Label("📝 New Request"):
        style = "-fx-font-weight: bold; -fx-text-fill: #1a237e;"
      , 0, 0, 4, 1)
      add(new Label("Family Name:"), 0, 1); add(familyNameField, 1, 1)
      add(new Label("Size:"), 2, 1); add(familySizeField, 3, 1)
      add(new Label("Item:"), 0, 2); add(addItemCombo, 1, 2)
      add(addCatLabel, 2, 2)
      add(new Label("Quantity:"), 0, 3); add(familyQtyField, 1, 3)
      add(addBtn, 0, 4, 2, 1)
      add(errorLabel, 2, 4, 2, 1)

    new VBox:
      padding = Insets(20)
      spacing = 15
      style = "-fx-background-color: white;"
      children = Seq(headerTitle, headerSub, filterBox, table, actionBox, addForm)

  def createDistributionView(): VBox =
    import foodpantry.domain.Allocation
    val headerTitle = new Label("Daily Distribution Planner"):
      style = "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1a237e;"
    val headerSub = new Label("Generate daily allocation plan, confirm dispatch."):
      style = "-fx-text-fill: #546e7a;"

    val allocationsData = new ObservableBuffer[Allocation]()

    val table = new TableView[Allocation](allocationsData):
      columns ++= Seq(
        new TableColumn[Allocation, String]:
          text = "ID"
          cellValueFactory = cell => StringProperty(cell.value.id)
          prefWidth = 100
        ,
        new TableColumn[Allocation, String]:
          text = "Recipient Family"
          cellValueFactory = cell => StringProperty(cell.value.recipientFamily)
          prefWidth = 200
        ,
        new TableColumn[Allocation, String]:
          text = "Allocated Item"
          cellValueFactory = cell => StringProperty(cell.value.allocatedItemName)
          prefWidth = 200
        ,
        new TableColumn[Allocation, String]:
          text = "Category"
          cellValueFactory = cell => StringProperty(cell.value.category)
          prefWidth = 120
        ,
        new TableColumn[Allocation, String]:
          text = "Quantity"
          cellValueFactory = cell => StringProperty(cell.value.quantity.toString)
          prefWidth = 100
      )
      prefHeight = 300

    val tableBox = new VBox:
      spacing = 10
      padding = Insets(10)
      style = "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-color: #fafafa;"
      children = Seq(
        new Label("Today's Allocation Plan"):
          style = "-fx-font-weight: bold; -fx-text-fill: #1565c0; -fx-font-size: 14px;"
        , table
      )

    val consoleLabel = new Label("No active plan. Click 'Generate Plan' to generate daily allocation plan."):
      style = "-fx-text-fill: #546e7a; -fx-padding: 10; -fx-background-color: #e3f2fd; -fx-background-radius: 4;"
      maxWidth = Double.MaxValue
    
    val generateBtn = new Button("Generate Plan"):
      style = "-fx-background-color: #1565c0; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;"
    val confirmBtn = new Button("Confirm & Dispatch"):
      style = "-fx-background-color: #66bb6a; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 180;"
      disable = true

    generateBtn.onAction = handle:
      allocationsData.clear()
      
      val initialInventoryState = inventoryData.map(item => item.id -> item.quantity).toMap
      
      case class GenerationState(
        availableInventory: Map[String, Int],
        allocations: List[Allocation],
        allocCount: Int
      )

      val finalState = requestsData.filterNot(_.isFulfilled).foldLeft(GenerationState(initialInventoryState, List.empty, 1)): (state, request) =>
        val possibleItems = inventoryData.filter(item => item.name.equalsIgnoreCase(request.itemName) && item.category == request.category && state.availableInventory(item.id) > 0)
        
        val (_, updatedState) = possibleItems.foldLeft((request.quantity, state)): (acc, item) =>
          val (qtyNeeded, currentState) = acc
          if qtyNeeded > 0 then
            val avail = currentState.availableInventory(item.id)
            val toAllocate = math.min(avail, qtyNeeded)
            
            if toAllocate > 0 then
              val newAlloc = Allocation(
                id = f"ALLOC-${currentState.allocCount}%03d",
                recipientFamily = request.familyName,
                allocatedItemName = item.name,
                category = item.category,
                quantity = toAllocate,
                requestId = request.requestId,
                pantryItemId = item.id
              )
              
              val newAvail = currentState.availableInventory.updated(item.id, avail - toAllocate)
              val newState = GenerationState(newAvail, currentState.allocations :+ newAlloc, currentState.allocCount + 1)
              (qtyNeeded - toAllocate, newState)
            else acc
          else acc
          
        updatedState
      
      allocationsData.addAll(finalState.allocations: _*)
      
      if allocationsData.isEmpty then
        consoleLabel.text = "No allocations could be made. Either no pending requests or insufficient inventory."
        confirmBtn.disable = true
      else
        consoleLabel.text = s"Successfully generated ${allocationsData.size} allocations. Please confirm to dispatch."
        confirmBtn.disable = false

    // ai-assisted: #3
    // why: I needed an efficient way to iterate and fulfill requests without complex nested loops.
    confirmBtn.onAction = handle:
      val selectedItems = table.selectionModel.value.getSelectedItems.toList
      if selectedItems.nonEmpty then
        selectedItems.foreach: alloc =>
          val itemOpt = inventoryData.find(_.id == alloc.pantryItemId)
          itemOpt.foreach: item =>
            val newQty = item.quantity - alloc.quantity
            InventoryDAO.updateQuantity(item.id, newQty)
            
            val index = inventoryData.indexOf(item)
            if index >= 0 then inventoryData(index) = item.copy(quantity = newQty)
          
          RequestDAO.markFulfilled(alloc.requestId)
          
          val reqOpt = requestsData.find(_.requestId == alloc.requestId)
          reqOpt.foreach: req =>
            val index = requestsData.indexOf(req)
            if index >= 0 then requestsData(index) = req.copy(isFulfilled = true)
          
          allocationsData -= alloc
        
        if allocationsData.isEmpty then
          consoleLabel.text = "Plan fully dispatched! All allocations processed."
          confirmBtn.disable = true
        else
          consoleLabel.text = s"${allocationsData.size} allocations remaining. Please select and confirm to dispatch."
        new Alert(AlertType.Information, s"Successfully dispatched ${selectedItems.size} allocation(s).").showAndWait()
      else
        new Alert(AlertType.Warning, "Please select at least one allocation to dispatch.").showAndWait()

    val consoleBtnBox = new HBox:
      spacing = 15
      children = Seq(generateBtn, confirmBtn)

    val consoleBox = new VBox:
      spacing = 15
      padding = Insets(20)
      style = "-fx-background-color: #e1f5fe; -fx-border-color: #b3e5fc; -fx-border-radius: 8; -fx-background-radius: 8;"
      children = Seq(
        new Label("⚙ Planner Console"):
          style = "-fx-font-weight: bold; -fx-text-fill: #0277bd;"
        , consoleLabel, consoleBtnBox
      )

    new VBox:
      padding = Insets(20)
      spacing = 15
      style = "-fx-background-color: white;"
      children = Seq(headerTitle, headerSub, tableBox, consoleBox)

  // --- TAB 4: DASHBOARD ---
  def createDashboardView(): VBox =
    val headerTitle = new Label("Dashboard"):
      style = "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1a237e;"
    val headerSub = new Label("System Overview."):
      style = "-fx-text-fill: #546e7a;"

    val statCard = new VBox:
      padding = Insets(20)
      alignment = scalafx.geometry.Pos.Center
      style = "-fx-background-color: #e8f5e9; -fx-border-color: #a5d6a7; -fx-border-radius: 8; -fx-background-radius: 8;"
      children = Seq(
        new Label("Families Fed"):
          style = "-fx-font-size: 16px; -fx-text-fill: #2e7d32;"
      )
    
    val familiesFedLabel = new Label("0"):
      style = "-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: #1b5e20;"
    statCard.children.add(familiesFedLabel)

    case class ItemSummary(itemName: String, totalQuantity: Int, familyCount: Int)
    
    val dispatchedData = new ObservableBuffer[ItemSummary]()
    val requestedData = new ObservableBuffer[ItemSummary]()

    val dispatchedTable = new TableView[ItemSummary](dispatchedData):
      columns ++= Seq(
        new TableColumn[ItemSummary, String]:
          text = "Item Name"
          cellValueFactory = cell => StringProperty(cell.value.itemName)
          prefWidth = 250
        ,
        new TableColumn[ItemSummary, String]:
          text = "Total Quantity Dispatched"
          cellValueFactory = cell => StringProperty(cell.value.totalQuantity.toString)
          prefWidth = 200
        ,
        new TableColumn[ItemSummary, String]:
          text = "Number of Families"
          cellValueFactory = cell => StringProperty(cell.value.familyCount.toString)
          prefWidth = 200
      )
      prefHeight = 200

    val requestedTable = new TableView[ItemSummary](requestedData):
      columns ++= Seq(
        new TableColumn[ItemSummary, String]:
          text = "Item Name"
          cellValueFactory = cell => StringProperty(cell.value.itemName)
          prefWidth = 250
        ,
        new TableColumn[ItemSummary, String]:
          text = "Total Quantity Requested"
          cellValueFactory = cell => StringProperty(cell.value.totalQuantity.toString)
          prefWidth = 200
        ,
        new TableColumn[ItemSummary, String]:
          text = "Number of Families"
          cellValueFactory = cell => StringProperty(cell.value.familyCount.toString)
          prefWidth = 200
      )
      prefHeight = 200

    val tablesBox = new VBox:
      spacing = 10
      children = Seq(
        new Label("Daily Dispatched Items"):
          style = "-fx-font-weight: bold; -fx-text-fill: #1565c0; -fx-font-size: 16px;"
        , dispatchedTable,
        new Label("Total Item Requested (Pending)"):
          style = "-fx-font-weight: bold; -fx-text-fill: #1565c0; -fx-font-size: 16px;"
        , requestedTable
      )

    def updateTotal(): Unit =
      val totalFamilies = requestsData.count(_.isFulfilled)
      familiesFedLabel.text = totalFamilies.toString

      val dispatched = requestsData.filter(_.isFulfilled).groupBy(_.itemName).map: (name, reqList) =>
        ItemSummary(name, reqList.map(_.quantity).sum, reqList.size)
      .toSeq
      dispatchedData.clear()
      dispatchedData.addAll(dispatched: _*)

      val requested = requestsData.filterNot(_.isFulfilled).groupBy(_.itemName).map: (name, reqList) =>
        ItemSummary(name, reqList.map(_.quantity).sum, reqList.size)
      .toSeq
      requestedData.clear()
      requestedData.addAll(requested: _*)
    
    updateTotal()
    requestsData.onChange((_, _) => updateTotal())
    
    new VBox:
      padding = Insets(20)
      spacing = 15
      style = "-fx-background-color: white;"
      children = Seq(
        headerTitle, headerSub, 
        statCard,
        tablesBox
      )
