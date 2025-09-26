package com.example.uts;

public class Driver {
    private int id;
    private String name;
    private String vehicle;
    private String phone;
    private String status;
    private float rating; // 0.0 - 5.0

    public Driver() {}

    public Driver(String name, String vehicle, String phone, String status) {
        this.name = name;
        this.vehicle = vehicle;
        this.phone = phone;
        this.status = status;
        this.rating = 0f;
    }

    public Driver(String name, String vehicle, String phone, String status, float rating) {
        this.name = name;
        this.vehicle = vehicle;
        this.phone = phone;
        this.status = status;
        this.rating = rating;
    }

    // getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
}
