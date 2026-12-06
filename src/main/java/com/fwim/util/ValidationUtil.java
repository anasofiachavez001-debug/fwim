package com.fwim.util;

import javafx.scene.control.Alert;
import java.time.LocalDate;

public class ValidationUtil {

    public static String validateFoodItem(String name, String category, Integer quantity, LocalDate expDate) {
        if (name == null || name.trim().isEmpty()) {
            return "Product name cannot be empty.";
        }
        if (category == null || category.trim().isEmpty()) {
            return "Please select a food category.";
        }
        if (quantity == null || quantity <= 0) {
            return "Quantity must be greater than 0.";
        }
        if (expDate == null) {
            return "Please select a valid expiration date.";
        }
        return null; // Valid!
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
