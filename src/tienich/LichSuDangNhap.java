/*
 * Ghi nhan va quan ly phien dang nhap trong CSDL.
 */
package tienich;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LichSuDangNhap {

    /** Tao mot phien dang nhap moi, tra ve maPhien (> 0 neu thanh cong). */
    public static int ghiDangNhap(int maTaiKhoan) {
        String sql = "INSERT INTO LichSuDangNhap (maTaiKhoan, trangThai) VALUES (?, 'DangDangNhap')";
        try (Connection ketNoi = KetNoiDB.getKetNoi();
             PreparedStatement ps = ketNoi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, maTaiKhoan);
            ps.executeUpdate();
            int maPhien = 0;
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                if (khoa.next()) {
                    maPhien = khoa.getInt(1);
                }
            }
            final int phienCanDong = maPhien;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> ghiDangXuat(phienCanDong, "DaDangXuat")));
            return maPhien;
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(LichSuDangNhap.class.getName())
                    .log(java.util.logging.Level.WARNING, "Khong ghi duoc lich su dang nhap", ex);
            return 0;
        }
    }

    /** Dong phien dang nhap: trangThai = 'DaDangXuat' hoac 'BiBuocThoat'. */
    public static void ghiDangXuat(int maPhien, String trangThai) {
        if (maPhien <= 0) {
            return;
        }
        String sql = "UPDATE LichSuDangNhap SET thoiGianDangXuat = NOW(), trangThai = ? "
                   + "WHERE maPhien = ? AND trangThai = 'DangDangNhap'";
        try (Connection ketNoi = KetNoiDB.getKetNoi();
             PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, maPhien);
            ps.executeUpdate();
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(LichSuDangNhap.class.getName())
                    .log(java.util.logging.Level.WARNING, "Khong cap nhat duoc phien dang nhap", ex);
        }
    }

    /** Kiem tra phien con hoat dong va tai khoan chua bi khoa. */
    public static boolean dangHoatDong(int maPhien) {
        if (maPhien <= 0) {
            return false;
        }
        String sql = "SELECT 1 FROM LichSuDangNhap ls JOIN TaiKhoan tk ON ls.maTaiKhoan = tk.maTaiKhoan "
                   + "WHERE ls.maPhien = ? AND ls.trangThai = 'DangDangNhap' AND tk.trangThai = 1";
        try (Connection ketNoi = KetNoiDB.getKetNoi();
             PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maPhien);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(LichSuDangNhap.class.getName())
                    .log(java.util.logging.Level.WARNING, "Khong kiem tra duoc phien dang nhap", ex);
            return false;
        }
    }

    /** Buoc thoat tat ca phien dang dang nhap cua mot tai khoan. */
    public static int buocThoatTaiKhoan(int maTaiKhoan) {
        String sql = "UPDATE LichSuDangNhap SET thoiGianDangXuat = NOW(), trangThai = 'BiBuocThoat' "
                   + "WHERE maTaiKhoan = ? AND trangThai = 'DangDangNhap'";
        try (Connection ketNoi = KetNoiDB.getKetNoi();
             PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, maTaiKhoan);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(LichSuDangNhap.class.getName())
                    .log(java.util.logging.Level.WARNING, "Khong buoc thoat duoc phien", ex);
            return 0;
        }
    }
}
