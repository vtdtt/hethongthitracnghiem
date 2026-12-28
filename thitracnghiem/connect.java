/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thitracnghiem;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author 5520
 */
public class connect {
    public static Connection getConnection() {

        Connection conn = null;

        try {

            String url = "jdbc:mysql://localhost:3306/Hethongthitracnghiem";

            String user = "root";
            String password = "";

            conn = DriverManager.getConnection(url, user, password);

            System.out.println("Ket noi database thanh cong!");

        } catch (SQLException e) {

            System.out.println("Loi ket noi: " + e.getMessage());

        }
        return conn;
    }
    public static void main(String[] args) {

        Connection conn = getConnection();

        if (conn != null) {

            System.out.println("Da ket noi thanh cong!");

        } else {

            System.out.println("Ket noi that bai!");
        }
    }
}
