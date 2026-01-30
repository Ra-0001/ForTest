package models;

public class Car {
    private int id;
    private String brand;
    private String model;
    private double pricePerDay;

    public Car(int id, String brand, String model, double pricePerDay) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.pricePerDay = pricePerDay;
    }

    public Car(String brand, String model, double pricePerDay) {
        this(0, brand, model, pricePerDay);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand;}

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double price) { this.pricePerDay = price; }


    @Override
    public String toString() {
        return String.format("%3d | %-15s | %-15s | %8.2f $/day", id, brand, model, pricePerDay);
    }
}