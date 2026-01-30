package implications;

import models.Car;
import repositories.CarRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarRepositoryImplication implements CarRepository {

    private final Connection conn;

    public CarRepositoryImplication(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void addCar(Car car) {
        String sql = "INSERT INTO cars (brand, model, price_per_day) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, car.getBrand());
            ps.setString(2, car.getModel());
            ps.setDouble(3, car.getPricePerDay());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) car.setId(rs.getInt("id"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add car", e);
        }
    }

    @Override
    public Car findById(int id) {
        String sql = "SELECT * FROM cars WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Car(
                            rs.getInt("id"),
                            rs.getString("brand"),
                            rs.getString("model"),
                            rs.getDouble("price_per_day")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find car", e);
        }
        return null;
    }

    @Override
    public List<Car> getAllCars() {
        List<Car> cars = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM cars ORDER BY id")) {
            while (rs.next()) {
                cars.add(new Car(
                        rs.getInt("id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getDouble("price_per_day")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get cars", e);
        }
        return cars;
    }

    @Override
    public void updateCar(Car car) {
        String sql = "UPDATE cars SET brand=?, model=?, price_per_day=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, car.getBrand());
            ps.setString(2, car.getModel());
            ps.setDouble(3, car.getPricePerDay());
            ps.setInt(4, car.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update car", e);
        }
    }

    @Override
    public void deleteCar(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM cars WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete car", e);
        }
    }
}