package models;

import java.time.LocalDateTime;

public class Rental {

    private int id;
    private int carId;
    private int userId;
    private LocalDateTime rentStart;
    private LocalDateTime plannedReturn;
    private LocalDateTime actualReturn;
    private Double totalPrice;

    public Rental(int carId, int userId, LocalDateTime rentStart, LocalDateTime plannedReturn) {
        this.carId = carId;
        this.userId = userId;
        this.rentStart = rentStart;
        this.plannedReturn = plannedReturn;
    }

    public Rental(
            int id,
            int carId,
            int userId,
            LocalDateTime rentStart,
            LocalDateTime plannedReturn,
            LocalDateTime actualReturn,
            Double totalPrice) {
        this.id = id;
        this.carId = carId;
        this.userId = userId;
        this.rentStart = rentStart;
        this.plannedReturn = plannedReturn;
        this.actualReturn = actualReturn;
        this.totalPrice = totalPrice;
    }

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }
    public int getCarId()            { return carId; }
    public int getUserId()           { return userId; }
    public LocalDateTime getRentStart()   { return rentStart; }
    public LocalDateTime getPlannedReturn() { return plannedReturn; }
    public LocalDateTime getActualReturn()  { return actualReturn; }
    public Double getTotalPrice()    { return totalPrice; }

    public void setActualReturn(LocalDateTime time) { this.actualReturn = time; }
    public void setTotalPrice(Double price)         { this.totalPrice = price; }

    public boolean isActive() {
        return actualReturn == null;
    }

    @Override
    public String toString() {
        return String.format("Rental #%d | Car #%d | User #%d | Start: %s | Planned: %s | Active: %b | Price: %s",
                id, carId, userId, rentStart, plannedReturn, isActive(),
                totalPrice != null ? String.format("%.2f", totalPrice) : "-");
    }
}