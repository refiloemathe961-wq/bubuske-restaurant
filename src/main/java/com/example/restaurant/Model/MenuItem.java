package com.example.restaurant.Model;

public class MenuItem {

    private final String category;
    private final String name;
    private final double price;

    public MenuItem(String category, String name, double price) {
        this.category = category;
        this.name     = name;
        this.price    = price;
    }

    public String getCategory() { return category; }
    public String getName()     { return name;     }
    public double getPrice()    { return price;    }
}
