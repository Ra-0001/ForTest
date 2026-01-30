package controllers;

import models.Car;
import models.Rental;
import models.User;
import repositories.CarRepository;
import repositories.RentalRepository;
import repositories.UserRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class RentalService {

    private final CarRepository carRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public RentalService(CarRepository carRepo,
                         RentalRepository rentalRepo,
                         UserRepository userRepo) {
        this.carRepository = carRepo;
        this.rentalRepository = rentalRepo;
        this.userRepository = userRepo;
    }

    public String rentCar(int carId, String userPhone, LocalDateTime plannedReturn) {
        Car car = carRepository.findById(carId);
        if (car == null) return "Car #" + carId + " not found.";

        if (rentalRepository.findActiveRentalByCarId(carId) != null) {
            return "Car #" + carId + " is already rented.";
        }

        User user = userRepository.findByPhone(userPhone);
        if (user == null) {
            return "No user found with phone: " + userPhone + ". Please register first.";
        }

        if (plannedReturn != null && plannedReturn.isBefore(LocalDateTime.now())) {
            return "Planned return date cannot be in the past.";
        }

        Rental rental = new Rental(carId, user.getId(), LocalDateTime.now(), plannedReturn);
        rentalRepository.createRental(rental);

        return String.format("Success! Car #%d rented to %s (phone: %s). Rental ID: %d",
                carId, user.getName(), userPhone, rental.getId());
    }

    public String returnCar(int carId) {
        Rental active = rentalRepository.findActiveRentalByCarId(carId);
        if (active == null) {
            return "No active rental found for car #" + carId + ".";
        }

        LocalDateTime now = LocalDateTime.now();
        long days = ChronoUnit.DAYS.between(active.getRentStart(), now) + 1;
        if (days < 1) days = 1;

        Car car = carRepository.findById(carId);
        double price = car.getPricePerDay() * days;

        rentalRepository.updateRentalReturn(active.getId(), now, price);

        Rental updatedRental = rentalRepository.findActiveRentalByCarId(carId);
        if (updatedRental == null) {
            updatedRental = active;
            updatedRental.setActualReturn(now);
            updatedRental.setTotalPrice(price);
        }

        return String.format(
                "\n" +
                               "RETURN RECEIPT\n" +
                        "Rental ID:          %d\n" +
                        "Car ID:             %d\n" +
                        "Rented from:        %s\n" +
                        "Returned at:        %s\n" +
                        "Days rented:        %d\n" +
                        "Price per day:      %.2f $\n" +
                        "TOTAL TO PAY:       %.2f $\n" +
                        "════════════════════════════════════════════\n",
                active.getId(),
                carId,
                active.getRentStart(),
                updatedRental.getActualReturn(),
                days,
                car.getPricePerDay(),
                updatedRental.getTotalPrice()
        );
    }

    public boolean isCarAvailable(int carId) {
        return rentalRepository.findActiveRentalByCarId(carId) == null;
    }
}