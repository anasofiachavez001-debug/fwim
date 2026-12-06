package com.fwim.model;

public class ReminderRule {
    private int id;
    private String targetType;   // "CATEGORY" or "COLOR"
    private String targetValue;  // e.g., "Dairy" or "YELLOW"
    private int leadTimeDays;    // e.g., 30 days (1 month)

    public ReminderRule(String targetType, String targetValue, int leadTimeDays) {
        this.targetType = targetType;
        this.targetValue = targetValue;
        this.leadTimeDays = leadTimeDays;
    }

    public ReminderRule(int id, String targetType, String targetValue, int leadTimeDays) {
        this(targetType, targetValue, leadTimeDays);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    public String getTargetValue() { return targetValue; }
    public void setTargetValue(String targetValue) { this.targetValue = targetValue; }

    public int getLeadTimeDays() { return leadTimeDays; }
    public void setLeadTimeDays(int leadTimeDays) { this.leadTimeDays = leadTimeDays; }
}
