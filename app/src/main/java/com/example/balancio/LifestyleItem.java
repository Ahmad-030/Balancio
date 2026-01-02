package com.balancio.lifestyle.models;

public class LifestyleItem {
    private String type;
    private String name;
    private String details;

    public LifestyleItem(String type, String name, String details) {
        this.type = type;
        this.name = name;
        this.details = details;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}