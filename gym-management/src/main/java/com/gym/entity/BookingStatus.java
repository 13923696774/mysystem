package com.gym.entity;

/**
 * 预约状态枚举类
 */
public enum BookingStatus {
    BOOKED("booked", "已预约"),
    CHECKED_IN("checked_in", "已签到"),
    CANCELLED("cancelled", "已取消"),
    NO_SHOW("no_show", "未到场");
    
    private final String value;
    private final String label;
    
    BookingStatus(String value, String label) {
        this.value = value;
        this.label = label;
    }
    
    public String getValue() {
        return value;
    }
    
    public String getLabel() {
        return label;
    }
    
    /**
     * 根据值获取枚举
     */
    public static BookingStatus fromValue(String value) {
        for (BookingStatus status : BookingStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的预约状态: " + value);
    }
}