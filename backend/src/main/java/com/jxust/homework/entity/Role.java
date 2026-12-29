package com.jxust.homework.entity;

public enum Role {
    ADMIN("管理员"),
    TEACHER("教师"),
    STUDENT("学生");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
