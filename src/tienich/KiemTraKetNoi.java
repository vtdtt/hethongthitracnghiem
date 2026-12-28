/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tienich;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
/**
 *
 * @author nguyenminhquan
 */
public class KiemTraKetNoi {
    public static void main(String[] args){
        
        String truyVan = "Select database() as db_name, count(*) As so_mon From MonHoc";
        try(Connection ketNoi = KetNoiDB.getKetNoi();
            PreparedStatement ps = ketNoi.prepareStatement(truyVan);
            ResultSet rs = ps.executeQuery()){
            if(rs.next()){
                System.out.println("Ket noi thanh cong");
                System.out.println("Database: " + rs.getString("db_name"));
                System.out.println("So mon hoc hien tai: " + rs.getInt("so_mon"));
            }
        }catch(SQLException e){
            System.err.print("Loi ket noi");
            e.printStackTrace();
        }
    }
}
