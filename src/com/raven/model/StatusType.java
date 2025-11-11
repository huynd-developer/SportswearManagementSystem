package com.raven.model;

public enum StatusType {
    PENDING("ACTIVE"),
    APPROVED("INACTIVE"),
    REJECT("BANNED"),
    LOCKED("Còn Hàng"),
    DELETED("Hết Hàng");

    private final String label;

    StatusType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StatusType fromString(String text) {
        for (StatusType status : StatusType.values()) {
            if (status.label.equalsIgnoreCase(text) || status.name().equalsIgnoreCase(text)) {
                return status;
            }
        }
        return null; // Trả về null để xử lý ngoại lệ ở nơi gọi
    }

    @Override
    public String toString() {
        return label;
    }
}

