package com.fwim.controller;

import com.fwim.database.FoodItemDAO;
import com.fwim.database.ReminderDAO;
import com.fwim.model.ExpirationStatus;
import com.fwim.model.FoodItem;
import com.fwim.model.ReminderRule;
import com.fwim.util.DateAlertCalculator;
import com.fwim.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class DashboardController {

    private final FoodItemDAO foodDAO = new FoodItemDAO();
    private final ReminderDAO reminderDAO = new ReminderDAO();

    private final BorderPane rootLayout = new BorderPane();
    private final TreeView<String> categoryTree = new TreeView<>();
    private final TableView<FoodItem> itemTable = new TableView<>();
    private final ComboBox<String> colorFilterBox = new ComboBox<>();
    private final Label headerLabel = new Label("All Products");
    private final Label alertBanner = new Label();

    private List<FoodItem> allItems = new ArrayList<>();
    private List<ReminderRule> activeRules = new ArrayList<>();
    private Integer selectedYear = null;
    private String selectedCategory = null;

    private static final List<String> DEFAULT_CATEGORIES = List.of(
        "Fruits & Vegetables", "Dairy & Eggs", "Meat & Seafood",
        "Canned Goods", "Grains & Bakery", "Frozen Foods",
        "Beverages", "Condiments & Spices", "Other"
    );

    public DashboardController() {
        setupSidebar();
        setupCenterView();
        refreshAllData();
    }

    public Parent getView() {
        return rootLayout;
    }

    private void setupSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(18));
        sidebar.setPrefWidth(270);
        sidebar.setStyle("-fx-background-color: #f4f6f8; -fx-border-color: #dce1e7; -fx-border-width: 0 1 0 0;");

        Label appTitle = new Label("FWIM");
        appTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1b5e20;");

        Label subtitle = new Label("Food Waste Inventory Manager");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #546e7a;");

        Button addBtn = new Button("+ Add Product");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 12;");
        addBtn.setOnAction(e -> showAddEditDialog(null));

        Button reminderBtn = new Button("Personalized Reminders");
        reminderBtn.setMaxWidth(Double.MAX_VALUE);
        reminderBtn.setStyle("-fx-background-color: #1565c0; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 12;");
        reminderBtn.setOnAction(e -> showReminderDialog());

        Button allBtn = new Button("View All Products");
        allBtn.setMaxWidth(Double.MAX_VALUE);
        allBtn.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cfd8dc; -fx-font-weight: bold; -fx-padding: 7 12;");
        allBtn.setOnAction(e -> resetTreeSelection());

        Label navLabel = new Label("Expiration Year Mind-Map");
        navLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #37474f; -fx-padding: 6 0 0 0;");

        categoryTree.setShowRoot(false);
        VBox.setVgrow(categoryTree, Priority.ALWAYS);
        categoryTree.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                newVal.setExpanded(true);
                handleTreeSelection(newVal);
            }
        });

        sidebar.getChildren().addAll(appTitle, subtitle, addBtn, reminderBtn, allBtn, navLabel, categoryTree);
        rootLayout.setLeft(sidebar);
    }

    private void setupCenterView() {
        VBox centerBox = new VBox(12);
        centerBox.setPadding(new Insets(18));
        centerBox.setStyle("-fx-background-color: #ffffff;");

        alertBanner.setMaxWidth(Double.MAX_VALUE);
        alertBanner.setPadding(new Insets(10, 14, 10, 14));
        alertBanner.setStyle("-fx-background-color: #fff3e0; -fx-border-color: #ffb74d; -fx-border-radius: 4; -fx-background-radius: 4; -fx-font-weight: bold;");

        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #263238;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label filterLbl = new Label("Filter by Color:");
        filterLbl.setStyle("-fx-font-weight: bold;");

        colorFilterBox.getItems().addAll(
            "All Colors", "Green (Fresh)", "Yellow (2-3 Weeks)", "Red (1 Week Left)", "Grey (Expired)"
        );
        colorFilterBox.setValue("All Colors");
        colorFilterBox.setOnAction(e -> applyFiltersAndPopulateTable());

        Button editBtn = new Button("Edit");
        editBtn.setStyle("-fx-padding: 6 14;");
        editBtn.setOnAction(e -> editSelectedItem());

        Button deleteSelectedBtn = new Button("Delete Selected");
        deleteSelectedBtn.setStyle("-fx-background-color: #b71c1c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12;");
        deleteSelectedBtn.setOnAction(e -> deleteSelectedItems());

        Button deleteAllBtn = new Button("Delete All");
        deleteAllBtn.setStyle("-fx-background-color: #424242; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12;");
        deleteAllBtn.setOnAction(e -> deleteAllItems());

        topBar.getChildren().addAll(headerLabel, spacer, filterLbl, colorFilterBox, editBtn, deleteSelectedBtn, deleteAllBtn);

        configureTableColumns();
        VBox.setVgrow(itemTable, Priority.ALWAYS);

        centerBox.getChildren().addAll(alertBanner, topBar, itemTable);
        rootLayout.setCenter(centerBox);
    }
        private void configureTableColumns() {
        TableColumn<FoodItem, String> statusCol = new TableColumn<>("Urgency Status");
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(
            DateAlertCalculator.calculateStatus(cell.getValue(), activeRules).getLabel()
        ));
        statusCol.setPrefWidth(185);

        TableColumn<FoodItem, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(170);

        TableColumn<FoodItem, String> catCol = new TableColumn<>("Food Type");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setPrefWidth(150);

        TableColumn<FoodItem, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(60);

        TableColumn<FoodItem, LocalDate> expCol = new TableColumn<>("Expiration Date");
        expCol.setCellValueFactory(new PropertyValueFactory<>("expirationDate"));
        expCol.setPrefWidth(120);

        TableColumn<FoodItem, String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("notes"));
        notesCol.setPrefWidth(200);

        itemTable.getColumns().add(statusCol);
        itemTable.getColumns().add(nameCol);
        itemTable.getColumns().add(catCol);
        itemTable.getColumns().add(qtyCol);
        itemTable.getColumns().add(expCol);
        itemTable.getColumns().add(notesCol);
        itemTable.setPlaceholder(new Label("No groceries match the current filter. Click '+ Add Product' to begin."));

        // Enable multi-select (Ctrl+Click or Shift+Click)
        itemTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        itemTable.setRowFactory(tv -> {
            TableRow<FoodItem> row = new TableRow<>() {
                @Override
                protected void updateItem(FoodItem item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setStyle("");
                    } else {
                        ExpirationStatus status = DateAlertCalculator.calculateStatus(item, activeRules);
                        String borderStyle = isSelected() ? "-fx-border-color: #00e5ff; -fx-border-width: 2;" : "";
                        setStyle("-fx-background-color: " + status.getBgColorHex() + "; -fx-text-background-color: " + status.getTextColorHex() + "; -fx-font-weight: bold; " + borderStyle);
                    }
                }
            };
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showAddEditDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void refreshAllData() {
        allItems = foodDAO.getAllFoodItems();
        activeRules = reminderDAO.getAllRules();
        updateAlertBanner();
        buildCategoryTree();
        applyFiltersAndPopulateTable();
    }

    private void updateAlertBanner() {
        long redCount = allItems.stream()
            .filter(i -> DateAlertCalculator.calculateStatus(i, activeRules) == ExpirationStatus.RED)
            .count();
        long yellowCount = allItems.stream()
            .filter(i -> DateAlertCalculator.calculateStatus(i, activeRules) == ExpirationStatus.YELLOW)
            .count();
        long greyCount = allItems.stream()
            .filter(i -> DateAlertCalculator.calculateStatus(i, activeRules) == ExpirationStatus.GREY)
            .count();

        alertBanner.setText(String.format(
            "Inventory Summary:  %d Urgent (Red)   |   %d Approaching (Yellow)   |   %d Expired (Grey)",
            redCount, yellowCount, greyCount
        ));
    }

    private void buildCategoryTree() {
        TreeItem<String> invisibleRoot = new TreeItem<>("Root");
        int currentYear = LocalDate.now().getYear();
        Set<Integer> years = new TreeSet<>(List.of(currentYear, currentYear + 1, currentYear + 2));
        for (FoodItem item : allItems) {
            years.add(item.getExpirationYear());
        }

        for (Integer year : years) {
            List<FoodItem> yearItems = allItems.stream()
                .filter(i -> i.getExpirationYear() == year)
                .collect(Collectors.toList());

            TreeItem<String> yearNode = new TreeItem<>(year + " (" + yearItems.size() + " items)");
            Map<String, Long> categoryCounts = yearItems.stream()
                .collect(Collectors.groupingBy(FoodItem::getCategory, TreeMap::new, Collectors.counting()));

            for (Map.Entry<String, Long> entry : categoryCounts.entrySet()) {
                yearNode.getChildren().add(new TreeItem<>(entry.getKey() + " (" + entry.getValue() + ")"));
            }
            invisibleRoot.getChildren().add(yearNode);
        }
        categoryTree.setRoot(invisibleRoot);
    }

    private void resetTreeSelection() {
        selectedYear = null;
        selectedCategory = null;
        headerLabel.setText("All Products");
        categoryTree.getSelectionModel().clearSelection();
        applyFiltersAndPopulateTable();
    }

    private void handleTreeSelection(TreeItem<String> node) {
        if (node.getParent() == null) return;
        String cleanText = node.getValue().replaceAll("\\s*\\(\\d+.*\\)$", "");

        if (node.getParent() == categoryTree.getRoot()) {
            selectedYear = Integer.parseInt(cleanText);
            selectedCategory = null;
            headerLabel.setText("Expiration Year: " + selectedYear);
        } else {
            String parentYearText = node.getParent().getValue().replaceAll("\\s*\\(\\d+.*\\)$", "");
            selectedYear = Integer.parseInt(parentYearText);
            selectedCategory = cleanText;
            headerLabel.setText(selectedYear + "  >  " + selectedCategory);
        }
        applyFiltersAndPopulateTable();
    }

    private void applyFiltersAndPopulateTable() {
        String colorChoice = colorFilterBox.getValue();
        List<FoodItem> filtered = allItems.stream()
            .filter(item -> selectedYear == null || item.getExpirationYear() == selectedYear)
            .filter(item -> selectedCategory == null || item.getCategory().equalsIgnoreCase(selectedCategory))
            .filter(item -> {
                if (colorChoice == null || colorChoice.equals("All Colors")) return true;
                ExpirationStatus status = DateAlertCalculator.calculateStatus(item, activeRules);
                return (colorChoice.startsWith("Green") && status == ExpirationStatus.GREEN)
                    || (colorChoice.startsWith("Yellow") && status == ExpirationStatus.YELLOW)
                    || (colorChoice.startsWith("Red") && status == ExpirationStatus.RED)
                    || (colorChoice.startsWith("Grey") && status == ExpirationStatus.GREY);
            })
            .collect(Collectors.toList());

        itemTable.setItems(FXCollections.observableArrayList(filtered));
    }
        private void editSelectedItem() {
        FoodItem selected = itemTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            ValidationUtil.showError("No Product Selected", "Please select a product from the table first.");
        } else {
            showAddEditDialog(selected);
        }
    }

    private void showAddEditDialog(FoodItem existing) {
        Dialog<FoodItem> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Grocery Product" : "Edit Grocery Product");

        ButtonType saveBtnType = new ButtonType("Save Product", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(existing != null ? existing.getName() : "");
        nameField.setPromptText("e.g., Organic Milk");

        ComboBox<String> categoryBox = new ComboBox<>(FXCollections.observableArrayList(DEFAULT_CATEGORIES));
        categoryBox.setEditable(true);
        categoryBox.setValue(existing != null ? existing.getCategory() : DEFAULT_CATEGORIES.get(0));

        Spinner<Integer> qtySpinner = new Spinner<>(1, 999, existing != null ? existing.getQuantity() : 1);
        qtySpinner.setEditable(true);

        DatePicker expPicker = new DatePicker(existing != null ? existing.getExpirationDate() : LocalDate.now().plusDays(14));

        TextArea notesArea = new TextArea(existing != null ? existing.getNotes() : "");
        notesArea.setPromptText("Optional storage location or brand notes...");
        notesArea.setPrefRowCount(3);
        notesArea.setPrefWidth(260);

        grid.addRow(0, new Label("Product Name:*"), nameField);
        grid.addRow(1, new Label("Food Type:*"), categoryBox);
        grid.addRow(2, new Label("Quantity:*"), qtySpinner);
        grid.addRow(3, new Label("Expiration Date:*"), expPicker);
        grid.addRow(4, new Label("Optional Notes:"), notesArea);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                String chosenCategory = categoryBox.getEditor().getText().trim();
                String error = ValidationUtil.validateFoodItem(
                    nameField.getText(), chosenCategory, qtySpinner.getValue(), expPicker.getValue()
                );
                if (error != null) {
                    ValidationUtil.showError("Validation Error", error);
                    return null;
                }
                if (existing == null) {
                    return new FoodItem(
                        nameField.getText().trim(), chosenCategory,
                        qtySpinner.getValue(), expPicker.getValue(), notesArea.getText().trim()
                    );
                } else {
                    existing.setName(nameField.getText().trim());
                    existing.setCategory(chosenCategory);
                    existing.setQuantity(qtySpinner.getValue());
                    existing.setExpirationDate(expPicker.getValue());
                    existing.setNotes(notesArea.getText().trim());
                    return existing;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(item -> {
            boolean success = (existing == null) ? foodDAO.addFoodItem(item) : foodDAO.updateFoodItem(item);
            if (success) {
                refreshAllData();
            } else {
                ValidationUtil.showError("Database Error", "Failed to save product to SQLite.");
            }
        });
    }

    private void deleteSelectedItems() {
        List<FoodItem> selectedItems = new ArrayList<>(itemTable.getSelectionModel().getSelectedItems());
        if (selectedItems.isEmpty()) {
            ValidationUtil.showError("No Products Selected", "Hold Ctrl or Shift and click one or more products to delete.");
            return;
        }
        String message = selectedItems.size() == 1
            ? "Are you sure you want to delete '" + selectedItems.get(0).getName() + "'?"
            : "Are you sure you want to delete these " + selectedItems.size() + " selected products?";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Deletion");
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES) {
                List<Integer> ids = selectedItems.stream().map(FoodItem::getId).collect(Collectors.toList());
                if (foodDAO.deleteMultipleFoodItems(ids)) {
                    refreshAllData();
                } else {
                    ValidationUtil.showError("Database Error", "Failed to delete selected items.");
                }
            }
        });
    }

    private void deleteAllItems() {
        if (allItems.isEmpty()) {
            ValidationUtil.showInfo("Inventory Empty", "There are no products in your inventory to delete.");
            return;
        }
        Alert confirm = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Are you sure you want to delete ALL " + allItems.size() + " products from your inventory? This cannot be undone.",
            ButtonType.YES, ButtonType.NO
        );
        confirm.setTitle("Confirm Delete All");
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES && foodDAO.deleteAllFoodItems()) {
                refreshAllData();
            }
        });
    }

    private void showReminderDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Personalized Reminder Settings");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox container = new VBox(14);
        container.setPadding(new Insets(18));
        container.setPrefWidth(460);

        Label infoLbl = new Label("Customize lead-time alerts (in weeks or months) for specific food types or urgency colors:");
        infoLbl.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("CATEGORY", "COLOR"));
        typeBox.setValue("CATEGORY");

        ComboBox<String> valueBox = new ComboBox<>(FXCollections.observableArrayList(DEFAULT_CATEGORIES));
        valueBox.setValue(DEFAULT_CATEGORIES.get(0));

        typeBox.setOnAction(e -> {
            if ("COLOR".equals(typeBox.getValue())) {
                valueBox.setItems(FXCollections.observableArrayList("YELLOW", "RED"));
                valueBox.setValue("YELLOW");
            } else {
                valueBox.setItems(FXCollections.observableArrayList(DEFAULT_CATEGORIES));
                valueBox.setValue(DEFAULT_CATEGORIES.get(0));
            }
        });

        Spinner<Integer> amountSpinner = new Spinner<>(1, 52, 4);
        ComboBox<String> unitBox = new ComboBox<>(FXCollections.observableArrayList("Weeks", "Months"));
        unitBox.setValue("Weeks");

        Button saveRuleBtn = new Button("Save Custom Reminder");
        saveRuleBtn.setStyle("-fx-background-color: #1565c0; -fx-text-fill: white; -fx-font-weight: bold;");

        form.addRow(0, new Label("Rule Target Type:"), typeBox);
        form.addRow(1, new Label("Category / Color:"), valueBox);
        form.addRow(2, new Label("Alert Lead Time:"), new HBox(8, amountSpinner, unitBox));
        form.add(saveRuleBtn, 1, 3);

        Label activeLbl = new Label("Active Custom Reminders:");
        activeLbl.setStyle("-fx-font-weight: bold;");

        ListView<String> rulesListView = new ListView<>();
        rulesListView.setPrefHeight(130);

        Runnable reloadRulesList = () -> {
            activeRules = reminderDAO.getAllRules();
            List<String> display = activeRules.stream()
                .map(r -> String.format("[%s] %s  ->  Alert %d days before expiration",
                    r.getTargetType(), r.getTargetValue(), r.getLeadTimeDays()))
                .collect(Collectors.toList());
            rulesListView.setItems(FXCollections.observableArrayList(display));
        };
        reloadRulesList.run();

        saveRuleBtn.setOnAction(e -> {
            int days = "Months".equals(unitBox.getValue())
                ? amountSpinner.getValue() * 30
                : amountSpinner.getValue() * 7;
            ReminderRule rule = new ReminderRule(typeBox.getValue(), valueBox.getValue(), days);
            if (reminderDAO.saveOrUpdateRule(rule)) {
                reloadRulesList.run();
                refreshAllData();
            }
        });

        Button removeRuleBtn = new Button("Remove Selected Rule");
        removeRuleBtn.setOnAction(e -> {
            int idx = rulesListView.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < activeRules.size()) {
                reminderDAO.deleteRule(activeRules.get(idx).getId());
                reloadRulesList.run();
                refreshAllData();
            }
        });

        container.getChildren().addAll(infoLbl, form, new Separator(), activeLbl, rulesListView, removeRuleBtn);
        dialog.getDialogPane().setContent(container);
        dialog.showAndWait();
    }
}
