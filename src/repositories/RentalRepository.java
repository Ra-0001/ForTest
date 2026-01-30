package repositories;

import models.Rental;
import java.time.LocalDateTime;

public interface RentalRepository {
    void createRental(Rental rental);
    Rental findActiveRentalByCarId(int carId);
    void updateRentalReturn(int rentalId, LocalDateTime returnTime, double totalPrice);
    Rental findById(int rentalId);
}