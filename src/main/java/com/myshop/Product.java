package com.myshop;

public class Product {
    private int id;
    private String name;
    private double price;

    // CONSTRUCTOR 1 (For reading from the database - uses all three fields)
    public Product(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // CONSTRUCTOR 2 (For creating a new product for insertion - uses only name and price)
    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}