import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {
        try {
            System.out.println("Trying to connect...");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/eventdb",
                "root",
                "root"
            );

            System.out.println("Connected to DB ✅");
            return con;

        } catch (Exception e) {
            System.out.println("Connection Failed ❌");
            e.printStackTrace();
            return null;
        }
    }
}