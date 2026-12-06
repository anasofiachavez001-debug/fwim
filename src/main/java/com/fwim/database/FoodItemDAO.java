package com.fwim.database;

import com.fwim.model.FoodItem;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FoodItemDAO {

    // CREATE
    public boolean addFoodItem(FoodItem item) {
        String sql = "INSERT INTO food_items (name, category, quantity, expiration_date, notes) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getCategory());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setString(4, item.getExpirationDate().toString());
            pstmt.setString(5, item.getNotes());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding food item: " + e.getMessage());
            return false;
        }
    }

    // READ ALL
    public List<FoodItem> getAllFoodItems() {
        List<FoodItem> items = new ArrayList<>();
        String sql = "SELECT * FROM food_items ORDER BY expiration_date ASC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new FoodItem(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getInt("quantity"),
                    LocalDate.parse(rs.getString("expiration_date")),
                    rs.getString("notes")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching food items: " + e.getMessage());
        }
        return items;
    }

    // UPDATE
    public boolean updateFoodItem(FoodItem item) {
        String sql = "UPDATE food_items SET name = ?, category = ?, quantity = ?, expiration_date = ?, notes = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getCategory());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setString(4, item.getExpirationDate().toString());
            pstmt.setString(5, item.getNotes());
            pstmt.setInt(6, item.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating food item: " + e.getMessage());
            return false;
        }
    }

    // DELETE SINGLE ITEM
    public boolean deleteFoodItem(int id) {
        String sql = "DELETE FROM food_items WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting food item: " + e.getMessage());
            return false;
        }
    }

    // DELETE MULTIPLE SELECTED ITEMS
    public boolean deleteMultipleFoodItems(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return false;
        String sql = "DELETE FROM food_items WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (Integer id : ids) {
                pstmt.setInt(1, id);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error deleting multiple food items: " + e.getMessage());
            return false;
        }
    }

    // DELETE ALL ITEMS
    public boolean deleteAllFoodItems() {
        String sql = "DELETE FROM food_items";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            return true;
        } catch (SQLException e) {
            System.err.println("Error deleting all food items: " + e.getMessage());
            return false;
        }
    }
}
