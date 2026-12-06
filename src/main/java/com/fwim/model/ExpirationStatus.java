package com.fwim.model;

public enum ExpirationStatus {
    GREEN("Fresh", "#ffffff", "#43a047"),
    YELLOW("Expiring Soon (2-3 Weeks)", "#1a1a1a", "#fbc02d"),
    RED("Urgent (1 Week Left)", "#ffffff", "#e53935"),
    GREY("Expired", "#ffffff", "#757575");

    private final String label;
    private final String textColorHex;
    private final String bgColorHex;

    ExpirationStatus(String label, String textColorHex, String bgColorHex) {
        this.label = label;
        this.textColorHex = textColorHex;
        this.bgColorHex = bgColorHex;
    }

    public String getLabel() {
        return label;
    }

    public String getTextColorHex() {
        return textColorHex;
    }

    public String getBgColorHex() {
        return bgColorHex;
    }

    @Override
    public String toString() {
        return label;
    }
}
