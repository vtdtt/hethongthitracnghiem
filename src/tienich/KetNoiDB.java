/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tienich;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author nguyenminhquan
 */
public class KetNoiDB {
    private static final String _maKetNoi = "jdbc:mysql://localhost:3306/Hethongthitracnghiem?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8";
    private static final String _tenNguoiDung="root";
    private static final String _matKhau ="";
    static{
        try{
        Class.forName("com.mysql.cj.jdbc.Driver"); //ep nap driver mySql Connector/J
    
        }
    catch(ClassNotFoundException e){
        throw new ExceptionInInitializerError("Khong tim thay ma ket noi"); // tha ma loi
        }
    }
    public static Connection getKetNoi() throws SQLException { // SQLException hien thi thong bao hoac ghi log
        return DriverManager.getConnection(_maKetNoi,_tenNguoiDung,_matKhau);
    }
}
