package implications;

import models.User;
import repositories.UserRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepositoryImplication implements UserRepository {

    private final Connection conn;

    public UserRepositoryImplication(Connection conn) {
        this.conn = conn;
    }

    @Override
    public User findById(int id) {
        return findOne("SELECT * FROM users WHERE id = ?", id);
    }

    @Override
    public User findByPhone(String phone) {
        return findOne("SELECT * FROM users WHERE phone = ?", phone);
    }

    private User findOne(String sql, Object param) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param instanceof Integer) ps.setInt(1, (Integer) param);
            else ps.setString(1, (String) param);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("User query failed", e);
        }
        return null;
    }

    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users ORDER BY id")) {
            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get users", e);
        }
        return users;
    }

    @Override
    public void addUser(User user) {
        String sql = "INSERT INTO users (name, phone, email) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getEmail());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) user.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add user", e);
        }
    }
}