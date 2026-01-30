package implications;

import models.Rental;
import repositories.RentalRepository;

import java.sql.*;
import java.time.LocalDateTime;

public class RentalRepositoryImplication implements RentalRepository {

    private final Connection conn;

    public RentalRepositoryImplication(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void createRental(Rental rental) {
        String sql = "INSERT INTO rentals (car_id, user_id, rent_start, planned_return) " +
                "VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rental.getCarId());
            ps.setInt(2, rental.getUserId());
            ps.setObject(3, rental.getRentStart());
            ps.setObject(4, rental.getPlannedReturn());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rental.setId(rs.getInt("id"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create rental", e);
        }
    }

    @Override
    public Rental findActiveRentalByCarId(int carId) {
        String sql = "SELECT * FROM rentals WHERE car_id = ? AND actual_return IS NULL LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Safe way to read nullable Double / decimal
                    double price = rs.getDouble("total_price");
                    Double totalPrice = rs.wasNull() ? null : price;

                    return new Rental(
                            rs.getInt("id"),
                            rs.getInt("car_id"),
                            rs.getInt("user_id"),
                            rs.getTimestamp("rent_start") != null ?
                                    rs.getTimestamp("rent_start").toLocalDateTime() : null,
                            rs.getTimestamp("planned_return") != null ?
                                    rs.getTimestamp("planned_return").toLocalDateTime() : null,
                            rs.getTimestamp("actual_return") != null ?
                                    rs.getTimestamp("actual_return").toLocalDateTime() : null,
                            totalPrice
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find active rental", e);
        }
        return null;
    }

    @Override
    public Rental findById(int rentalId) {
        String sql = "SELECT * FROM rentals WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rentalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double price = rs.getDouble("total_price");
                    Double totalPrice = rs.wasNull() ? null : price;

                    return new Rental(
                            rs.getInt("id"),
                            rs.getInt("car_id"),
                            rs.getInt("user_id"),
                            rs.getTimestamp("rent_start") != null ? rs.getTimestamp("rent_start").toLocalDateTime() : null,
                            rs.getTimestamp("planned_return") != null ? rs.getTimestamp("planned_return").toLocalDateTime() : null,
                            rs.getTimestamp("actual_return") != null ? rs.getTimestamp("actual_return").toLocalDateTime() : null,
                            totalPrice
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find rental by ID", e);
        }
        return null;
    }



    @Override
    public void updateRentalReturn(int rentalId, LocalDateTime returnTime, double totalPrice) {
        String sql = "UPDATE rentals SET actual_return = ?, total_price = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, returnTime);
            ps.setDouble(2, totalPrice);
            ps.setInt(3, rentalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update rental return", e);
        }
    }
}