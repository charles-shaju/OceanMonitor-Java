/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBConnection {
    
    // Change these to match your database setup!
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XEPDB1"; 
    private static final String USER = "mca"; 
    private static final String PASSWORD = "mca";

    /* * If using Oracle, your URL would look more like this:
     * private static final String URL = "jdbc:oracle:thin:@localhost:1521:xe";
     */

    public static Connection connect() {
        Connection conn = null;
        try {
            // 1. Load the Driver (Optional in newer JDBC versions, but good practice)
            Class.forName("oracle.jdbc.OracleDriver");
            
            // 2. Establish Connection
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            
       } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Oracle Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            // This will print the actual Oracle error message (e.g., ORA-01017: invalid username/password)
            JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage());
            e.printStackTrace();
        }
        return conn;
    }
    public static void main(String[] args) {
    Connection testConn = connect();
    if (testConn != null) {
        System.out.println("Success! Connected to the database.");
    } else {
        System.out.println("Failed to connect.");
    }
}
}

