/*
 * Luu thong tin tai khoan dang dang nhap va kiem tra phan quyen.
 */
package tienich;

public class PhienDangNhap {
    private static int maTaiKhoan = 0;
    private static String tenDangNhap = null;
    private static String hoTen = null;
    private static String vaiTro = null;
    private static int maPhien = 0;

    public static void dangNhap(int maTK, String tenDN, String ten, String vt) {
        dangNhap(maTK, tenDN, ten, vt, 0);
    }

    public static void dangNhap(int maTK, String tenDN, String ten, String vt, int phien) {
        maTaiKhoan = maTK;
        tenDangNhap = tenDN;
        hoTen = ten;
        vaiTro = vt;
        maPhien = phien;
    }

    public static void dangXuat() {
        LichSuDangNhap.ghiDangXuat(maPhien, "DaDangXuat");
        maTaiKhoan = 0;
        tenDangNhap = null;
        hoTen = null;
        vaiTro = null;
        maPhien = 0;
    }

    public static boolean daDangNhap() {
        return tenDangNhap != null;
    }

    /** Phien con hop le (chua bi buoc thoat va tai khoan chua bi khoa). */
    public static boolean conDangNhap() {
        return daDangNhap() && LichSuDangNhap.dangHoatDong(maPhien);
    }

    public static boolean laAdmin() {
        return "Admin".equalsIgnoreCase(vaiTro);
    }

    public static int getMaTaiKhoan() {
        return maTaiKhoan;
    }

    public static String getTenDangNhap() {
        return tenDangNhap;
    }

    public static String getHoTen() {
        return hoTen;
    }

    public static String getVaiTro() {
        return vaiTro;
    }

    public static int getMaPhien() {
        return maPhien;
    }
}
