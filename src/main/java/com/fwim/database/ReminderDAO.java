package com.fwim.database;

import com.fwim.model.ReminderRule;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReminderDAO {

    public boolean saveOrUpdateRule(ReminderRule rule) {
        String sql = """
            INSERT INTO reminder_rules (target_type, target_value, lead_time_days)
            VALUES (?, ?, ?)
            ON CONFLICT(target_type, target_value)
            DO UPDATE SET lead_time_days = excluded.lead_time_days;
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, rule.getTargetType());
            pstmt.setString(2, rule.getTargetValue());
            pstmt.setInt(3, rule.getLeadTimeDays());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving reminder rule: " + e.getMessage());
            return false;
        }
    }

    public List<ReminderRule> getAllRules() {
        List<ReminderRule> rules = new ArrayList<>();
        String sql = "SELECT * FROM reminder_rules";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                rules.add(new ReminderRule(
                    rs.getInt("id"),
                    rs.getString("target_type"),
                    rs.getString("target_value"),
                    rs.getInt("lead_time_days")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching reminder rules: " + e.getMessage());
        }
        return rules;
    }

    public boolean deleteRule(int id) {
        String sql = "DELETE FROM reminder_rules WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting reminder rule: " + e.getMessage());
            return false;
        }
    }
}
