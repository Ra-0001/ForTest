package repositories;

import models.User;
import java.util.List;

public interface UserRepository {
    User findById(int id);
    User findByPhone(String phone);
    List<User> getAllUsers();
    void addUser(User user);
}