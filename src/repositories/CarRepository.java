package repositories;

import models.Car;
import java.util.List;

public interface CarRepository {
    void addCar(Car car);
    Car findById(int id);
    List<Car> getAllCars();
    void updateCar(Car car);
    void deleteCar(int id);
}