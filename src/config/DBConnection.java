
package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/Hethongthitracnghiem";
        String user = "root";
        String password = "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.println("Ket noi MySQL thanh cong!");

            conn.close();

        } catch (Exception e) {
            System.out.println("Loi ket noi: " + e.getMessage());
        }
    }
}
