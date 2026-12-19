package com.wadsiajdioas.healthmate.model;

/** 一条健康记录：类型（步数/饮水/睡眠/体重）、数值、备注、时间戳。 */
public class HealthRecord {
    public static final String TYPE_STEPS = "steps";
    public static final String TYPE_WATER = "water";
    public static final String TYPE_SLEEP = "sleep";
    public static final String TYPE_WEIGHT = "weight";

    private long id;
    private String type;
    private float value;
    private String note;
    private long timestamp;

    public HealthRecord() {}

    public HealthRecord(String type, float value, String note, long timestamp) {
        this.type = type;
        this.value = value;
        this.note = note;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public float getValue() { return value; }
    public void setValue(float value) { this.value = value; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
