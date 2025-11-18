package com.example.evaniauts.model;

public class CartItem {
    private int id;
    private String name;
    private double price;
    private int quantity;
    private String image_url;

    public CartItem(int id, String name, double price, int quantity, String image_url) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.image_url = image_url;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImage_url() { return image_url; }
}
