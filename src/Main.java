import db.Database;
import controllers.RentalService;
import front.MyApplication;
import implications.CarRepositoryImplication;
import implications.RentalRepositoryImplication;
import implications.UserRepositoryImplication;
import repositories.*;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        Connection conn = null;
        try {
            conn = Database.getConnection();
            System.out.println("Connected to database.");

            CarRepository carRepo    = new CarRepositoryImplication(conn);
            UserRepository userRepo  = new UserRepositoryImplication(conn);
            RentalRepository rentalRepo = new RentalRepositoryImplication(conn);

            RentalService service = new RentalService(carRepo, rentalRepo, userRepo);

            MyApplication app = new MyApplication(carRepo, service, userRepo, rentalRepo);
            app.run();

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            Database.closeConnection();
        }
    }
}