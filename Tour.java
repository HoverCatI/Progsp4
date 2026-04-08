package org.example;
import java.io.Serializable;

public abstract class Tour implements Serializable {
    private String name;
    private String route;
    private double price;
    private int duration;

    public Tour(String name, String route, double price, int duration) {
        this.name = name;
        this.route = route;
        this.price = price;
        this.duration = duration;
    }

    public String getName() { return name; }
    public String getRoute() { return route; }
    public double getPrice() { return price; }
    public int getDuration() { return duration; }

    public void setName(String name) { this.name = name; }
    public void setRoute(String route) { this.route = route; }
    public void setPrice(double price) { this.price = price; }
    public void setDuration(int duration) { this.duration = duration; }

    public abstract String getType();

    @Override
    public String toString() {
        return String.format("%s | %s | %.2f | %d days | %s",
                name, route, price, duration, getType());
    }
}