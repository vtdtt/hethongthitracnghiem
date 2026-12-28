/*
 * Quan ly dang nhap: lich su phien, buoc dang xuat, khoa/mo khoa, dat lai mat khau.
 */
package hethongthitracnghiem;

/**
 *
 * @author nguyenminhquan
 */
public class Form_QuanLyDangNhap extends javax.swing.JPanel {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Form_QuanLyDangNhap.class.getName());

    // Khai bao ngoai khoi //GEN-BEGIN:variables de NetBeans Designer khong xoa khi regenerate
    private javax.swing.table.DefaultTableModel model;
    private javax.swing.JTable tbl_lichSu;

    /**
     * Creates new form Form_QuanLyDangNhap
     */
    public Form_QuanLyDangNhap() {
        initComponents();
        khoiTaoBang();
        taiDanhSach();
    }

    private void khoiTaoBang() {
        tbl_lichSu = new javax.swing.JTable();
        tbl_lichSu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ma phien", "Ma TK", "Ten dang nhap", "Ho ten", "Dang nhap luc", "Dang xuat luc", "Trang thai"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbl_lichSu.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tbl_lichSu);
        if (tbl_lichSu.getColumnModel().getColumnCount() > 0) {
            tbl_lichSu.getColumnModel().getColumn(0).setPreferredWidth(70);
            tbl_lichSu.getColumnModel().getColumn(1).setPreferredWidth(55);
            tbl_lichSu.getColumnModel().getColumn(2).setPreferredWidth(130);
            tbl_lichSu.getColumnModel().getColumn(3).setPreferredWidth(140);
            tbl_lichSu.getColumnModel().getColumn(4).setPreferredWidth(140);
            tbl_lichSu.getColumnModel().getColumn(5).setPreferredWidth(140);
            tbl_lichSu.getColumnModel().getColumn(6).setPreferredWidth(120);
        }
        tbl_lichSu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) capNhatNut();
        });
        model = (javax.swing.table.DefaultTableModel) tbl_lichSu.getModel();
        capNhatNut();
    }

    private String hienThiTrangThai(String trangThai) {
        if ("DangDangNhap".equals(trangThai)) return "Dang dang nhap";
        if ("BiBuocThoat".equals(trangThai)) return "Bi buoc thoat";
        return "Da dang xuat";
    }

    private void taiDanhSach() {
        String sql = "SELECT ls.maPhien, ls.maTaiKhoan, tk.tenDangNhap, tk.hoTen, "
                   + "ls.thoiGianDangNhap, ls.thoiGianDangXuat, ls.trangThai "
                   + "FROM LichSuDangNhap ls JOIN TaiKhoan tk ON ls.maTaiKhoan = tk.maTaiKhoan "
                   + "ORDER BY ls.thoiGianDangNhap DESC, ls.maPhien DESC";
        model.setRowCount(0);
        java.text.SimpleDateFormat fd = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.sql.Timestamp dangXuat = rs.getTimestamp("thoiGianDangXuat");
                model.addRow(new Object[]{
                    rs.getInt("maPhien"),
                    rs.getInt("maTaiKhoan"),
                    rs.getString("tenDangNhap"),
                    rs.getString("hoTen"),
                    fd.format(rs.getTimestamp("thoiGianDangNhap")),
                    dangXuat == null ? "" : fd.format(dangXuat),
                    hienThiTrangThai(rs.getString("trangThai"))
                });
            }
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi tai lich su dang nhap", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
        capNhatNut();
    }

    private int[] layDongDangChon() {
        int row = tbl_lichSu.getSelectedRow();
        if (row < 0) return null;
        int modelRow = tbl_lichSu.convertRowIndexToModel(row);
        return new int[]{
            Integer.parseInt(String.valueOf(model.getValueAt(modelRow, 0))), // maPhien
            Integer.parseInt(String.valueOf(model.getValueAt(modelRow, 1)))  // maTaiKhoan
        };
    }

    private String layTrangThaiDangChon() {
        int row = tbl_lichSu.getSelectedRow();
        if (row < 0) return "";
        return String.valueOf(model.getValueAt(tbl_lichSu.convertRowIndexToModel(row), 6));
    }

    private void capNhatNut() {
        boolean coChon = tbl_lichSu.getSelectedRow() >= 0;
        btn_buocDangXuat.setEnabled(coChon && "Dang dang nhap".equals(layTrangThaiDangChon()));
        btn_khoaMo.setEnabled(coChon);
        btn_datLaiMK.setEnabled(coChon);
    }

    private int soAdminHoatDong(java.sql.Connection ketNoi) throws java.sql.SQLException {
        try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(
                "SELECT COUNT(*) FROM TaiKhoan WHERE vaiTro = 'Admin' AND trangThai = 1");
             java.sql.ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void veFormDangNhap() {
        tienich.PhienDangNhap.dangXuat();
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        javax.swing.JFrame f = new javax.swing.JFrame("Dang nhap");
        f.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        f.setContentPane(new Form_Form_());
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        if (w != null) w.dispose();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btn_lamMoi = new javax.swing.JButton();
        btn_buocDangXuat = new javax.swing.JButton();
        btn_khoaMo = new javax.swing.JButton();
        btn_datLaiMK = new javax.swing.JButton();
        btn_dangXuat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();

        jLabel1.setFont(new java.awt.Font("Liberation Sans", 1, 24)); // NOI18N
        jLabel1.setText("QUAN LY DANG NHAP");

        jLabel2.setFont(new java.awt.Font("Liberation Sans", 1, 12)); // NOI18N
        jLabel2.setText("Xem phien dang nhap, buoc dang xuat, khoa tai khoan hoac dat lai mat khau");

        btn_lamMoi.setText("Lam moi");
        btn_lamMoi.addActionListener(this::btn_lamMoiActionPerformed);

        btn_buocDangXuat.setText("Buoc dang xuat");
        btn_buocDangXuat.addActionListener(this::btn_buocDangXuatActionPerformed);

        btn_khoaMo.setText("Khoa / Mo khoa TK");
        btn_khoaMo.addActionListener(this::btn_khoaMoActionPerformed);

        btn_datLaiMK.setText("Dat lai mat khau");
        btn_datLaiMK.addActionListener(this::btn_datLaiMKActionPerformed);

        btn_dangXuat.setText("Dang xuat");
        btn_dangXuat.addActionListener(this::btn_dangXuatActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btn_lamMoi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_buocDangXuat)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_khoaMo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_datLaiMK)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btn_dangXuat))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 760, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_lamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_buocDangXuat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_khoaMo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_datLaiMK, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_dangXuat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btn_lamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_lamMoiActionPerformed
        taiDanhSach();
    }//GEN-LAST:event_btn_lamMoiActionPerformed

    private void btn_buocDangXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_buocDangXuatActionPerformed
        int[] chon = layDongDangChon();
        if (chon == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long chon mot phien dang dang nhap.");
            return;
        }
        int maPhien = chon[0];
        if (javax.swing.JOptionPane.showConfirmDialog(this,
                "Buoc ket thuc phien dang nhap ma " + maPhien + "?",
                "Xac nhan", javax.swing.JOptionPane.YES_NO_OPTION) != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        tienich.LichSuDangNhap.ghiDangXuat(maPhien, "BiBuocThoat");
        javax.swing.JOptionPane.showMessageDialog(this, "Da buoc dang xuat phien " + maPhien + ".");
        taiDanhSach();
        if (maPhien == tienich.PhienDangNhap.getMaPhien()) {
            veFormDangNhap();
        }
    }//GEN-LAST:event_btn_buocDangXuatActionPerformed

    private void btn_khoaMoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_khoaMoActionPerformed
        int[] chon = layDongDangChon();
        if (chon == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long chon mot dong.");
            return;
        }
        int maTaiKhoan = chon[1];
        if (maTaiKhoan == tienich.PhienDangNhap.getMaTaiKhoan()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Khong the khoa chinh tai khoan dang dang nhap.");
            return;
        }
        String sqlThongTin = "SELECT tenDangNhap, vaiTro, trangThai FROM TaiKhoan WHERE maTaiKhoan = ?";
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(sqlThongTin)) {
            ps.setInt(1, maTaiKhoan);
            String tenDN;
            String vaiTro;
            boolean dangHoatDong;
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return;
                tenDN = rs.getString("tenDangNhap");
                vaiTro = rs.getString("vaiTro");
                dangHoatDong = rs.getBoolean("trangThai");
            }
            if (dangHoatDong && "Admin".equalsIgnoreCase(vaiTro) && soAdminHoatDong(ketNoi) <= 1) {
                javax.swing.JOptionPane.showMessageDialog(this, "Phai giu lai it nhat 1 Admin dang hoat dong.");
                return;
            }
            String thongBao = dangHoatDong
                    ? "Khoa tai khoan '" + tenDN + "' va ket thuc cac phien dang nhap?"
                    : "Mo khoa tai khoan '" + tenDN + "'?";
            if (javax.swing.JOptionPane.showConfirmDialog(this, thongBao, "Xac nhan",
                    javax.swing.JOptionPane.YES_NO_OPTION) != javax.swing.JOptionPane.YES_OPTION) {
                return;
            }
            try (java.sql.PreparedStatement capNhat = ketNoi.prepareStatement(
                    "UPDATE TaiKhoan SET trangThai = ? WHERE maTaiKhoan = ?")) {
                capNhat.setInt(1, dangHoatDong ? 0 : 1);
                capNhat.setInt(2, maTaiKhoan);
                capNhat.executeUpdate();
            }
            if (dangHoatDong) {
                tienich.LichSuDangNhap.buocThoatTaiKhoan(maTaiKhoan);
            }
            javax.swing.JOptionPane.showMessageDialog(this, dangHoatDong ? "Da khoa tai khoan." : "Da mo khoa tai khoan.");
            taiDanhSach();
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi khoa/mo khoa tai khoan", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
    }//GEN-LAST:event_btn_khoaMoActionPerformed

    private void btn_datLaiMKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_datLaiMKActionPerformed
        int[] chon = layDongDangChon();
        if (chon == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long chon mot dong.");
            return;
        }
        int maTaiKhoan = chon[1];
        javax.swing.JPasswordField mkMoi = new javax.swing.JPasswordField();
        javax.swing.JPasswordField xacNhan = new javax.swing.JPasswordField();
        if (javax.swing.JOptionPane.showConfirmDialog(this,
                new Object[]{"Mat khau moi (it nhat 6 ky tu):", mkMoi, "Xac nhan mat khau moi:", xacNhan},
                "Dat lai mat khau", javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE) != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }
        String matKhau = new String(mkMoi.getPassword()).trim();
        if (matKhau.length() < 6) {
            javax.swing.JOptionPane.showMessageDialog(this, "Mat khau phai co it nhat 6 ky tu.");
            return;
        }
        if (!matKhau.equals(new String(xacNhan.getPassword()).trim())) {
            javax.swing.JOptionPane.showMessageDialog(this, "Mat khau xac nhan khong khop.");
            return;
        }
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(
                     "UPDATE TaiKhoan SET matKhau = ? WHERE maTaiKhoan = ?")) {
            ps.setString(1, matKhau);
            ps.setInt(2, maTaiKhoan);
            ps.executeUpdate();
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi dat lai mat khau", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
            return;
        }
        tienich.LichSuDangNhap.buocThoatTaiKhoan(maTaiKhoan);
        javax.swing.JOptionPane.showMessageDialog(this, "Da dat lai mat khau va ket thuc cac phien cu.");
        taiDanhSach();
        if (maTaiKhoan == tienich.PhienDangNhap.getMaTaiKhoan()) {
            veFormDangNhap();
        }
    }//GEN-LAST:event_btn_datLaiMKActionPerformed

    private void btn_dangXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_dangXuatActionPerformed
        veFormDangNhap();
    }//GEN-LAST:event_btn_dangXuatActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_buocDangXuat;
    private javax.swing.JButton btn_dangXuat;
    private javax.swing.JButton btn_datLaiMK;
    private javax.swing.JButton btn_khoaMo;
    private javax.swing.JButton btn_lamMoi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
