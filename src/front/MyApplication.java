package front;

import controllers.RentalService;
import models.Car;
import models.User;
import models.Rental;
import repositories.CarRepository;
import repositories.RentalRepository;
import repositories.UserRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class MyApplication {

    private final CarRepository carRepository;
    private final RentalService rentalService;
    private final UserRepository userRepository;
    private final RentalRepository rentalRepository;

    private final Scanner scanner = new Scanner(System.in);

    public MyApplication(CarRepository carRepo, RentalService rentalService, UserRepository userRepo, RentalRepository rentalRepo) {
        this.carRepository = carRepo;
        this.rentalService = rentalService;
        this.userRepository = userRepo;
        this.rentalRepository = rentalRepo;

    }

    public void run() {
        while (true) {
            printMenu();
            String input = scanner.nextLine().trim();

            try {
                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 1 -> listAllCars();
                    case 2 -> addCar();
                    case 3 -> rentCar();
                    case 4 -> returnCar();
                    case 5 -> listUsers();
                    case 6 -> registerUser();
                    case 7 -> viewRentalDetails();
                    case 8 -> updateCar();
                    case 9 -> deleteCar();
                    case 0 -> {
                        System.out.println("Goodbye!");
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Car Rental System ===");
        System.out.println("1. List all cars");
        System.out.println("2. Add new car");
        System.out.println("3. Rent a car");
        System.out.println("4. Return a car");
        System.out.println("5. List all users");
        System.out.println("6. Register new user");
        System.out.println("7. View rental details");
        System.out.println("8. Update car");
        System.out.println("9. Delete car");
        System.out.println("0. Exit");
        System.out.print("Choose option: ");
    }

    private void listAllCars() {
        var cars = carRepository.getAllCars();
        if (cars.isEmpty()) {
            System.out.println("No cars found.");
            return;
        }

        System.out.println("\nAvailable cars:");
        System.out.println("---------------------------------------------------------------");
        System.out.printf("%-4s | %-15s | %-15s | %-12s | %-10s%n",
                "ID", "Brand", "Model", "Price/day", "Status");
        System.out.println("---------------------------------------------------------------");

        for (Car car : cars) {
            boolean available = rentalService.isCarAvailable(car.getId());
            String status = available ? "AVAILABLE" : "RENTED";
            System.out.printf("%-4d | %-15s | %-15s | $%-10.2f | %-10s%n",
                    car.getId(),
                    car.getBrand(),
                    car.getModel(),
                    car.getPricePerDay(),
                    status);
        }
        System.out.println("---------------------------------------------------------------");
    }

    private void addCar() {
        System.out.print("Brand: ");
        String brand = scanner.nextLine().trim();

        System.out.print("Model: ");
        String model = scanner.nextLine().trim();

        System.out.print("Price per day: ");
        String priceStr = scanner.nextLine().trim();
        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            System.out.println("Invalid price.");
            return;
        }

        Car car = new Car(brand, model, price);
        carRepository.addCar(car);
        System.out.println("Car added successfully. ID = " + car.getId());
    }

    private void updateCar() {
        System.out.print("Enter car ID to update: ");
        int id = readInt();

        Car car = carRepository.findById(id);
        if (car == null) {
            System.out.println("Car #" + id + " not found.");
            return;
        }

        System.out.println("Current car: " + car);

        System.out.print("New brand (Enter to keep): ");
        String brand = scanner.nextLine().trim();
        if (!brand.isBlank()) car.setBrand(brand);

        System.out.print("New model (Enter to keep): ");
        String model = scanner.nextLine().trim();
        if (!model.isBlank()) car.setModel(model);

        System.out.print("New price per day (Enter to keep): ");
        String priceStr = scanner.nextLine().trim();
        if (!priceStr.isBlank()) {
            try {
                double price = Double.parseDouble(priceStr);
                if (price > 0) car.setPricePerDay(price);
                else System.out.println("Price must be positive — keeping old value.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number — keeping old price.");
            }
        }

        carRepository.updateCar(car);
        System.out.println("Car updated successfully.");
    }

    private void deleteCar() {
        System.out.print("Enter car ID to delete: ");
        int id = readInt();

        Car car = carRepository.findById(id);
        if (car == null) {
            System.out.println("Car #" + id + " not found.");
            return;
        }

        System.out.print("Are you sure you want to delete " + car + "? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes") && !confirm.equals("y")) {
            System.out.println("Delete cancelled.");
            return;
        }

        carRepository.deleteCar(id);
        System.out.println("Car #" + id + " deleted successfully.");
    }

    private void rentCar() {
        System.out.print("Car ID: ");
        int carId = readInt();

        if (!rentalService.isCarAvailable(carId)) {
            System.out.println("Sorry, car #" + carId + " is currently rented.");
            return;
        }

        Car car = carRepository.findById(carId);
        if (car == null) {
            System.out.println("Car #" + carId + " not found.");
            return;
        }
        System.out.println("Selected car: " + car);

        System.out.print("User phone: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Planned return (yyyy-MM-dd HH:mm) or press Enter to skip: ");
        String dateStr = scanner.nextLine().trim();

        LocalDateTime planned = null;
        if (!dateStr.isBlank()) {
            try {
                planned = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Renting without planned return date.");
            }
        }

        String result = rentalService.rentCar(carId, phone, planned);
        System.out.println(result);
    }

    private void returnCar() {
        System.out.print("Car ID: ");
        int carId = readInt();

        String result = rentalService.returnCar(carId);
        System.out.println(result);
    }

    private void listUsers() {
        var users = userRepository.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users registered yet.");
            return;
        }
        users.forEach(System.out::println);
    }

    private void registerUser() {
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Email (optional): ");
        String email = scanner.nextLine().trim();
        if (email.isBlank()) email = null;

        User user = new User(name, phone, email);
        userRepository.addUser(user);

        System.out.println("User registered successfully. ID = " + user.getId());
    }

    private void viewRentalDetails() {
        System.out.print("Enter rental ID: ");
        int rentalId = readInt();

        Rental rental = rentalRepository.findById(rentalId);

        if (rental == null) {
            System.out.println("Rental #" + rentalId + " not found.");
            return;
        }

        Car car = carRepository.findById(rental.getCarId());
        User user = userRepository.findById(rental.getUserId());

        String carInfo = (car != null)
                ? car.getBrand() + " " + car.getModel() + " ($" + car.getPricePerDay() + "/day)"
                : "Car #" + rental.getCarId() + " (deleted)";

        String userInfo = (user != null)
                ? user.getName() + " (" + user.getPhone() + ")"
                : "User #" + rental.getUserId() + " (deleted)";

        System.out.println("\nRental #" + rental.getId());
        System.out.println("───────────────────────────────────────────────");
        System.out.println("Car:            " + carInfo);
        System.out.println("Renter:         " + userInfo);
        System.out.println("Started:        " + rental.getRentStart());
        System.out.println("Planned return: " + (rental.getPlannedReturn() != null ? rental.getPlannedReturn() : "Not set"));
        System.out.println("Actual return:  " + (rental.getActualReturn() != null ? rental.getActualReturn() : "Still rented"));
        System.out.println("Total price:    " + (rental.getTotalPrice() != null ? String.format("%.2f $", rental.getTotalPrice()) : "Not returned yet"));
        System.out.println("Status:         " + (rental.isActive() ? "ACTIVE" : "COMPLETED"));
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a number: ");
            }
        }
    }
}