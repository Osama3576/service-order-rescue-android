package com.osama.serviceorderrescue.model;

import java.io.Serializable;

public class WorkOrder implements Serializable {
    private String id;
    private String title;
    private String client;
    private String location;
    private String scheduledDate;
    private String scheduledTime;
    private String duration;
    private String priority;
    private String status;
    private String serviceType;
    private String notes;
    private String assignedTo;
    private double price;
    private String accent;

    public WorkOrder() {
    }

    public WorkOrder(String id, String title, String client, String location, String scheduledDate,
                     String scheduledTime, String duration, String priority, String status,
                     String serviceType, String notes, String assignedTo, double price, String accent) {
        this.id = id;
        this.title = title;
        this.client = client;
        this.location = location;
        this.scheduledDate = scheduledDate;
        this.scheduledTime = scheduledTime;
        this.duration = duration;
        this.priority = priority;
        this.status = status;
        this.serviceType = serviceType;
        this.notes = notes;
        this.assignedTo = assignedTo;
        this.price = price;
        this.accent = accent;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }
    public String getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(String scheduledTime) { this.scheduledTime = scheduledTime; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getAccent() { return accent; }
    public void setAccent(String accent) { this.accent = accent; }
}
