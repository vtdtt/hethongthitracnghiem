/*
 * Quan ly tai khoan: them / sua / xoa / phan quyen (chi Admin).
 */
package hethongthitracnghiem;

/**
 *
 * @author nguyenminhquan
 */
public class Form_QuanLyTaiKhoan extends javax.swing.JPanel {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Form_QuanLyTaiKhoan.class.getName());

    private javax.swing.table.DefaultTableModel model;
    // Khai bao ngoai khoi                                                                    
    private javax.swing.JTable tbl_taiKhoan;

    /**
     * Creates new form Form_QuanLyTaiKhoan
     */
    public Form_QuanLyTaiKhoan() {
        initComponents();
        khoiTaoBang();

        model = (javax.swing.table.DefaultTableModel) tbl_taiKhoan.getModel();
        cbo_vaiTro.setSelectedItem("Thi sinh");
        cbo_trangThai.setSelectedItem("Hoat dong");

        tbl_taiKhoan.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int ma = layMaDangChon();
            if (ma < 0) {
                lamMoi();
                return;
            }
            int row = tbl_taiKhoan.getSelectedRow();
            tbx_tenDangNhap.setText(String.valueOf(model.getValueAt(row, 1)));
            tbx_matKhau.setText(""); // de trong = giu mat khau cu khi sua
            tbx_hoTen.setText(String.valueOf(model.getValueAt(row, 2)));
            cbo_vaiTro.setSelectedItem(String.valueOf(model.getValueAt(row, 3)));
            cbo_trangThai.setSelectedItem("Hoat dong".equals(model.getValueAt(row, 4)) ? "Hoat dong" : "Bi khoa");
        });

        taiDanhSach();
        capNhatQuyen();
    }

    /** Tao JTable va gan vao jScrollPane1 (ngoai initComponents de Designer khong xoa). */
    private void khoiTaoBang() {
        tbl_taiKhoan = new javax.swing.JTable();
        tbl_taiKhoan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ma", "Ten dang nhap", "Ho ten", "Vai tro", "Trang thai"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbl_taiKhoan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tbl_taiKhoan);
        if (tbl_taiKhoan.getColumnModel().getColumnCount() > 0) {
            tbl_taiKhoan.getColumnModel().getColumn(0).setPreferredWidth(50);
            tbl_taiKhoan.getColumnModel().getColumn(1).setPreferredWidth(140);
            tbl_taiKhoan.getColumnModel().getColumn(2).setPreferredWidth(150);
            tbl_taiKhoan.getColumnModel().getColumn(3).setPreferredWidth(90);
            tbl_taiKhoan.getColumnModel().getColumn(4).setPreferredWidth(100);
        }
    }

    /** Vo hieu hoa cac nut thay doi neu nguoi dung khong phai Admin. */
    private void capNhatQuyen() {
        if (!tienich.PhienDangNhap.laAdmin()) {
            btn_them.setEnabled(false);
            btn_sua.setEnabled(false);
            btn_xoa.setEnabled(false);
            javax.swing.SwingUtilities.invokeLater(() ->
                    javax.swing.JOptionPane.showMessageDialog(this,
                            "Ban khong co quyen quan ly tai khoan (chi danh cho Admin).",
                            "Phan quyen", javax.swing.JOptionPane.WARNING_MESSAGE));
        }
    }

    private boolean yeuCauAdmin() {
        if (tienich.PhienDangNhap.laAdmin()) {
            return true;
        }
        javax.swing.JOptionPane.showMessageDialog(this, "Ban khong co quyen thuc hien chuc nang nay.");
        return false;
    }

    private void taiDanhSach() {
        String sql = "SELECT maTaiKhoan, tenDangNhap, hoTen, vaiTro, trangThai "
                   + "FROM TaiKhoan ORDER BY maTaiKhoan";
        model.setRowCount(0);
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("maTaiKhoan"),
                    rs.getString("tenDangNhap"),
                    rs.getString("hoTen"),
                    rs.getString("vaiTro"),
                    rs.getBoolean("trangThai") ? "Hoat dong" : "Bi khoa"
                });
            }
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi tai danh sach tai khoan", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
    }

    private int layMaDangChon() {
        int row = tbl_taiKhoan.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Integer.parseInt(String.valueOf(model.getValueAt(tbl_taiKhoan.convertRowIndexToModel(row), 0)));
    }

    private boolean kiemTraDuLieu(boolean batBuocMatKhau) {
        String tenDangNhap = tbx_tenDangNhap.getText().trim();
        String hoTen = tbx_hoTen.getText().trim();
        String matKhau = new String(tbx_matKhau.getPassword()).trim();

        if (tenDangNhap.isEmpty() || hoTen.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long nhap ten dang nhap va ho ten.");
            return false;
        }
        if (tenDangNhap.contains(" ")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ten dang nhap khong duoc chua khoang trang.");
            return false;
        }
        if (batBuocMatKhau && matKhau.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long nhap mat khau.");
            return false;
        }
        if (!matKhau.isEmpty() && matKhau.length() < 6) {
            javax.swing.JOptionPane.showMessageDialog(this, "Mat khau phai co it nhat 6 ky tu.");
            return false;
        }
        return true;
    }

    private boolean trungTenDangNhap(java.sql.Connection ketNoi, String tenDangNhap, int maLoaiTru) throws java.sql.SQLException {
        String sql = "SELECT maTaiKhoan FROM TaiKhoan WHERE tenDangNhap = ? AND maTaiKhoan <> ?";
        try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setInt(2, maLoaiTru);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int soAdminHoatDong(java.sql.Connection ketNoi) throws java.sql.SQLException {
        try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(
                "SELECT COUNT(*) FROM TaiKhoan WHERE vaiTro = 'Admin' AND trangThai = 1");
             java.sql.ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void lamMoi() {
        tbx_tenDangNhap.setText("");
        tbx_matKhau.setText("");
        tbx_hoTen.setText("");
        cbo_vaiTro.setSelectedItem("Thi sinh");
        cbo_trangThai.setSelectedItem("Hoat dong");
        tbl_taiKhoan.clearSelection();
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
        jLabel3 = new javax.swing.JLabel();
        tbx_tenDangNhap = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        tbx_matKhau = new javax.swing.JPasswordField();
        jLabel5 = new javax.swing.JLabel();
        tbx_hoTen = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cbo_vaiTro = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cbo_trangThai = new javax.swing.JComboBox<>();
        btn_them = new javax.swing.JButton();
        btn_sua = new javax.swing.JButton();
        btn_xoa = new javax.swing.JButton();
        btn_lamMoi = new javax.swing.JButton();
        btn_xemCaThi = new javax.swing.JButton();
        btn_dangXuat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();

        jLabel1.setFont(new java.awt.Font("Liberation Sans", 1, 24)); // NOI18N
        jLabel1.setText("QUAN LY TAI KHOAN");

        jLabel2.setFont(new java.awt.Font("Liberation Sans", 1, 12)); // NOI18N
        jLabel2.setText("Them / Sua / Xoa / Phan quyen tai khoan");

        jLabel3.setText("Ten Dang Nhap");

        jLabel4.setText("Mat Khau (de trong neu giu cu)");

        jLabel5.setText("Ho Ten");

        jLabel6.setText("Vai Tro");

        cbo_vaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Admin", "Thi sinh" }));

        jLabel7.setText("Trang Thai");

        cbo_trangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hoat dong", "Bi khoa" }));

        btn_them.setText("Them");
        btn_them.addActionListener(this::btn_themActionPerformed);

        btn_sua.setText("Sua");
        btn_sua.addActionListener(this::btn_suaActionPerformed);

        btn_xoa.setText("Xoa");
        btn_xoa.addActionListener(this::btn_xoaActionPerformed);

        btn_lamMoi.setText("Lam moi");
        btn_lamMoi.addActionListener(this::btn_lamMoiActionPerformed);

        btn_xemCaThi.setText("Xem ca thi");
        btn_xemCaThi.addActionListener(this::btn_xemCaThiActionPerformed);

        btn_dangXuat.setText("Dang xuat");
        btn_dangXuat.addActionListener(this::btn_dangXuatActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(36, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jScrollPane1)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(btn_them, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_sua, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_xoa, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_lamMoi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_xemCaThi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_dangXuat))
                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tbx_tenDangNhap)
                            .addComponent(tbx_matKhau)
                            .addComponent(tbx_hoTen)
                            .addComponent(cbo_vaiTro, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cbo_trangThai, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(36, 36, 36))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(tbx_tenDangNhap, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(tbx_matKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(tbx_hoTen, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cbo_vaiTro, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cbo_trangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(43, 43, 43)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_them, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_sua, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_xoa, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_lamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_xemCaThi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_dangXuat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btn_themActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_themActionPerformed
        if (!yeuCauAdmin() || !kiemTraDuLieu(true)) {
            return;
        }

        String tenDangNhap = tbx_tenDangNhap.getText().trim();
        String matKhau = new String(tbx_matKhau.getPassword()).trim();
        String hoTen = tbx_hoTen.getText().trim();
        String vaiTro = String.valueOf(cbo_vaiTro.getSelectedItem());
        int trangThai = "Hoat dong".equals(cbo_trangThai.getSelectedItem()) ? 1 : 0;

        String sql = "INSERT INTO TaiKhoan (tenDangNhap, matKhau, hoTen, vaiTro, trangThai) VALUES (?, ?, ?, ?, ?)";
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi()) {
            if (trungTenDangNhap(ketNoi, tenDangNhap, 0)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ten dang nhap da ton tai.");
                tbx_tenDangNhap.requestFocus();
                return;
            }
            try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(sql)) {
                ps.setString(1, tenDangNhap);
                ps.setString(2, matKhau);
                ps.setString(3, hoTen);
                ps.setString(4, vaiTro);
                ps.setInt(5, trangThai);
                ps.executeUpdate();
            }
            javax.swing.JOptionPane.showMessageDialog(this, "Them tai khoan thanh cong.");
            lamMoi();
            taiDanhSach();
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi them tai khoan", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
    }//GEN-LAST:event_btn_themActionPerformed

    private void btn_suaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_suaActionPerformed
        if (!yeuCauAdmin() || !kiemTraDuLieu(false)) {
            return;
        }
        int maTaiKhoan = layMaDangChon();
        if (maTaiKhoan < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long chon mot tai khoan trong bang.");
            return;
        }

        String tenDangNhap = tbx_tenDangNhap.getText().trim();
        String matKhau = new String(tbx_matKhau.getPassword()).trim();
        String hoTen = tbx_hoTen.getText().trim();
        String vaiTro = String.valueOf(cbo_vaiTro.getSelectedItem());
        int trangThai = "Hoat dong".equals(cbo_trangThai.getSelectedItem()) ? 1 : 0;

        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi()) {
            if (trungTenDangNhap(ketNoi, tenDangNhap, maTaiKhoan)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ten dang nhap da duoc su dung.");
                return;
            }

            // Khong cho tu ha quyen / tu khoa chinh minh, hoac xoa Admin cuoi cung
            if (maTaiKhoan == tienich.PhienDangNhap.getMaTaiKhoan()
                    && (!"Admin".equals(vaiTro) || trangThai == 0)) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Khong the tu ha quyen hoac khoa chinh tai khoan dang dang nhap.");
                return;
            }
            String sqlVaiTroCu = "SELECT vaiTro, trangThai FROM TaiKhoan WHERE maTaiKhoan = ?";
            String vaiTroCu = null;
            boolean trangThaiCu = true;
            try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(sqlVaiTroCu)) {
                ps.setInt(1, maTaiKhoan);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        vaiTroCu = rs.getString("vaiTro");
                        trangThaiCu = rs.getBoolean("trangThai");
                    }
                }
            }
            if ("Admin".equalsIgnoreCase(vaiTroCu)
                    && (!"Admin".equals(vaiTro) || trangThai == 0)
                    && soAdminHoatDong(ketNoi) <= 1) {
                javax.swing.JOptionPane.showMessageDialog(this, "Phai giu lai it nhat 1 Admin dang hoat dong.");
                return;
            }

            String sql;
            if (matKhau.isEmpty()) {
                sql = "UPDATE TaiKhoan SET tenDangNhap = ?, hoTen = ?, vaiTro = ?, trangThai = ? WHERE maTaiKhoan = ?";
            } else {
                sql = "UPDATE TaiKhoan SET tenDangNhap = ?, matKhau = ?, hoTen = ?, vaiTro = ?, trangThai = ? WHERE maTaiKhoan = ?";
            }
            try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(sql)) {
                int i = 1;
                ps.setString(i++, tenDangNhap);
                if (!matKhau.isEmpty()) {
                    ps.setString(i++, matKhau);
                }
                ps.setString(i++, hoTen);
                ps.setString(i++, vaiTro);
                ps.setInt(i++, trangThai);
                ps.setInt(i, maTaiKhoan);
                ps.executeUpdate();
            }
            javax.swing.JOptionPane.showMessageDialog(this, "Cap nhat tai khoan thanh cong.");
            lamMoi();
            taiDanhSach();
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi sua tai khoan", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
    }//GEN-LAST:event_btn_suaActionPerformed

    private void btn_xoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_xoaActionPerformed
        if (!yeuCauAdmin()) {
            return;
        }
        int maTaiKhoan = layMaDangChon();
        if (maTaiKhoan < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long chon mot tai khoan trong bang.");
            return;
        }
        if (maTaiKhoan == tienich.PhienDangNhap.getMaTaiKhoan()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Khong the xoa chinh tai khoan dang dang nhap.");
            return;
        }

        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi()) {
            String sqlThongTin = "SELECT tenDangNhap, vaiTro, trangThai FROM TaiKhoan WHERE maTaiKhoan = ?";
            String tenDN = "";
            String vaiTro = "";
            boolean trangThai = true;
            try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(sqlThongTin)) {
                ps.setInt(1, maTaiKhoan);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tenDN = rs.getString("tenDangNhap");
                        vaiTro = rs.getString("vaiTro");
                        trangThai = rs.getBoolean("trangThai");
                    }
                }
            }
            if ("Admin".equalsIgnoreCase(vaiTro) && trangThai && soAdminHoatDong(ketNoi) <= 1) {
                javax.swing.JOptionPane.showMessageDialog(this, "Phai giu lai it nhat 1 Admin dang hoat dong.");
                return;
            }

            int xacNhan = javax.swing.JOptionPane.showConfirmDialog(this,
                    "Ban co chac muon xoa tai khoan '" + tenDN + "'?", "Xac nhan xoa",
                    javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE);
            if (xacNhan != javax.swing.JOptionPane.YES_OPTION) {
                return;
            }

            try (java.sql.PreparedStatement ps = ketNoi.prepareStatement("DELETE FROM TaiKhoan WHERE maTaiKhoan = ?")) {
                ps.setInt(1, maTaiKhoan);
                ps.executeUpdate();
                javax.swing.JOptionPane.showMessageDialog(this, "Xoa tai khoan thanh cong.");
            } catch (java.sql.SQLException ex) {
                // MySQL 1451: khong the xoa do con khoa ngoai (BaiThi / CaThi...)
                if (ex.getErrorCode() == 1451) {
                    int chon = javax.swing.JOptionPane.showConfirmDialog(this,
                            "Tai khoan nay da co du lieu lien quan (bai thi), khong the xoa.\n"
                            + "Ban co muon KHOA tai khoan (trangThai = 0) thay the khong?",
                            "Khong the xoa", javax.swing.JOptionPane.YES_NO_OPTION);
                    if (chon == javax.swing.JOptionPane.YES_OPTION) {
                        try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(
                                "UPDATE TaiKhoan SET trangThai = 0 WHERE maTaiKhoan = ?")) {
                            ps.setInt(1, maTaiKhoan);
                            ps.executeUpdate();
                            javax.swing.JOptionPane.showMessageDialog(this, "Da khoa tai khoan.");
                        }
                    }
                } else {
                    throw ex;
                }
            }
            lamMoi();
            taiDanhSach();
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi xoa tai khoan", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
    }//GEN-LAST:event_btn_xoaActionPerformed

    private void btn_lamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_lamMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btn_lamMoiActionPerformed

    private void btn_dangXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_dangXuatActionPerformed
        veFormDangNhap();
    }//GEN-LAST:event_btn_dangXuatActionPerformed

    private void btn_xemCaThiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_xemCaThiActionPerformed
        javax.swing.JFrame f = new javax.swing.JFrame("Danh sach ca thi");
        f.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        f.setContentPane(new Form_DanhSachCaThi());
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }//GEN-LAST:event_btn_xemCaThiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_dangXuat;
    private javax.swing.JButton btn_lamMoi;
    private javax.swing.JButton btn_sua;
    private javax.swing.JButton btn_them;
    private javax.swing.JButton btn_xemCaThi;
    private javax.swing.JButton btn_xoa;
    private javax.swing.JComboBox<String> cbo_trangThai;
    private javax.swing.JComboBox<String> cbo_vaiTro;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField tbx_hoTen;
    private javax.swing.JPasswordField tbx_matKhau;
    private javax.swing.JTextField tbx_tenDangNhap;
    // End of variables declaration//GEN-END:variables
}
