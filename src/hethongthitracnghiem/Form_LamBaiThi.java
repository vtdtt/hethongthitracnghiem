/*
 * Lam bai thi: hien cau hoi, chon dap an, dem nguoc, nop bai va cham diem.
 */
package hethongthitracnghiem;

/**
 *
 * @author nguyenminhquan
 */
public class Form_LamBaiThi extends javax.swing.JPanel {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Form_LamBaiThi.class.getName());

    /** Du lieu mot cau hoi. */
    private static class CauHoi {
        int maCauHoi;
        String noiDung, dapAnA, dapAnB, dapAnC, dapAnD, dapAnDung;
    }

    // Khai bao ngoai khoi //GEN-BEGIN:variables de NetBeans Designer khong xoa khi regenerate
    private int maCaThi, maDeThi, maBaiThi, cauHienTai;
    private double diemToiDa;
    private java.util.List<CauHoi> dsCauHoi = new java.util.ArrayList<>();
    private String[] dapAnChon;
    private java.time.LocalDateTime hanNop;
    private javax.swing.Timer demNguoc;
    private boolean daNop;
    private javax.swing.ButtonGroup nhomDapAn;
    private javax.swing.JTextArea txa_noiDung;

    /** Constructor khong tham so cho NetBeans Designer. */
    public Form_LamBaiThi() {
        this(0);
    }

    /**
     * Creates new form Form_LamBaiThi
     * @param maCaThi ma ca thi can lam; 0 = che do thiet ke
     */
    public Form_LamBaiThi(int maCaThi) {
        initComponents();
        khoiTaoNoiDung();
        if (maCaThi > 0) {
            batDauThi(maCaThi);
        }
    }

    /** Tao vung hien thi noi dung cau hoi (ngoai initComponents). */
    private void khoiTaoNoiDung() {
        pnl_noiDung.setLayout(new java.awt.BorderLayout());
        txa_noiDung = new javax.swing.JTextArea();
        txa_noiDung.setEditable(false);
        txa_noiDung.setLineWrap(true);
        txa_noiDung.setWrapStyleWord(true);
        txa_noiDung.setFont(new java.awt.Font("Liberation Sans", 0, 14));
        txa_noiDung.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        txa_noiDung.setBackground(new java.awt.Color(255, 255, 255));
        pnl_noiDung.add(new javax.swing.JScrollPane(txa_noiDung), java.awt.BorderLayout.CENTER);

        nhomDapAn = new javax.swing.ButtonGroup();
        nhomDapAn.add(rdo_A);
        nhomDapAn.add(rdo_B);
        nhomDapAn.add(rdo_C);
        nhomDapAn.add(rdo_D);

        java.awt.event.ActionListener luuDapAn = e -> {
            if (dsCauHoi.isEmpty() || cauHienTai < 0 || cauHienTai >= dsCauHoi.size()) {
                return;
            }
            if (rdo_A.isSelected()) dapAnChon[cauHienTai] = "A";
            else if (rdo_B.isSelected()) dapAnChon[cauHienTai] = "B";
            else if (rdo_C.isSelected()) dapAnChon[cauHienTai] = "C";
            else if (rdo_D.isSelected()) dapAnChon[cauHienTai] = "D";
        };
        rdo_A.addActionListener(luuDapAn);
        rdo_B.addActionListener(luuDapAn);
        rdo_C.addActionListener(luuDapAn);
        rdo_D.addActionListener(luuDapAn);
    }

    private void batDauThi(int maCa) {
        this.maCaThi = maCa;
        if (!tienich.PhienDangNhap.daDangNhap() || tienich.PhienDangNhap.laAdmin()) {
            thongBaoVaDong("Chi tai khoan Thi sinh duoc lam bai thi.");
            return;
        }

        String sqlCa = "SELECT ct.tenCaThi, ct.thoiGianBatDau, ct.thoiGianKetThuc, ct.trangThai, "
                     + "dt.maDeThi, dt.tenDe, dt.thoiGianPhut, dt.diemToiDa, "
                     + "(NOW() BETWEEN ct.thoiGianBatDau AND ct.thoiGianKetThuc) AS trongKhungGio "
                     + "FROM CaThi ct JOIN DeThi dt ON ct.maDeThi = dt.maDeThi "
                     + "WHERE ct.maCaThi = ?";
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(sqlCa)) {
            ps.setInt(1, maCa);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    thongBaoVaDong("Khong tim thay ca thi.");
                    return;
                }
                if (!"DangMo".equals(rs.getString("trangThai")) || !rs.getBoolean("trongKhungGio")) {
                    thongBaoVaDong("Ca thi chua mo hoac da ket thuc.");
                    return;
                }
                maDeThi = rs.getInt("maDeThi");
                diemToiDa = rs.getBigDecimal("diemToiDa").doubleValue();
                lbl_thongTin.setText(rs.getString("tenCaThi") + " - " + rs.getString("tenDe")
                        + " (" + rs.getInt("thoiGianPhut") + " phut, " + diemToiDa + " diem)");

                // Kiem tra da thi ca nay chua
                String sqlDaThi = "SELECT maBaiThi FROM BaiThi WHERE maTaiKhoan = ? AND maDeThi = ? "
                                + "AND thoiGianBatDau >= ? AND thoiGianBatDau <= ? AND trangThai <> 'Huy'";
                try (java.sql.PreparedStatement ps2 = ketNoi.prepareStatement(sqlDaThi)) {
                    ps2.setInt(1, tienich.PhienDangNhap.getMaTaiKhoan());
                    ps2.setInt(2, maDeThi);
                    ps2.setTimestamp(3, rs.getTimestamp("thoiGianBatDau"));
                    ps2.setTimestamp(4, rs.getTimestamp("thoiGianKetThuc"));
                    try (java.sql.ResultSet rs2 = ps2.executeQuery()) {
                        if (rs2.next()) {
                            thongBaoVaDong("Ban da lam bai thi trong ca nay roi.");
                            return;
                        }
                    }
                }

                // Tao bai thi dang lam
                String sqlThem = "INSERT INTO BaiThi (maTaiKhoan, maDeThi, thoiGianBatDau, trangThai) "
                               + "VALUES (?, ?, NOW(), 'DangLam')";
                try (java.sql.PreparedStatement ps3 = ketNoi.prepareStatement(sqlThem,
                        java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    ps3.setInt(1, tienich.PhienDangNhap.getMaTaiKhoan());
                    ps3.setInt(2, maDeThi);
                    ps3.executeUpdate();
                    try (java.sql.ResultSet khoa = ps3.getGeneratedKeys()) {
                        if (khoa.next()) {
                            maBaiThi = khoa.getInt(1);
                        }
                    }
                }

                // Han nop = som nhat giua ket thuc ca thi va thoiGianPhut cua de
                java.sql.Timestamp batDauBai;
                try (java.sql.PreparedStatement ps4 = ketNoi.prepareStatement(
                        "SELECT thoiGianBatDau FROM BaiThi WHERE maBaiThi = ?")) {
                    ps4.setInt(1, maBaiThi);
                    try (java.sql.ResultSet rs4 = ps4.executeQuery()) {
                        rs4.next();
                        batDauBai = rs4.getTimestamp("thoiGianBatDau");
                    }
                }
                hanNop = rs.getTimestamp("thoiGianKetThuc").toLocalDateTime();
                java.time.LocalDateTime hanTheoPhut = batDauBai.toLocalDateTime().plusMinutes(rs.getInt("thoiGianPhut"));
                if (hanTheoPhut.isBefore(hanNop)) {
                    hanNop = hanTheoPhut;
                }
            }

            // Tai cau hoi cua de thi
            String sqlCau = "SELECT ch.maCauHoi, ch.noiDung, ch.dapAnA, ch.dapAnB, ch.dapAnC, ch.dapAnD, ch.dapAnDung "
                          + "FROM ChiTietDeThi ct JOIN CauHoi ch ON ct.maCauHoi = ch.maCauHoi "
                          + "WHERE ct.maDeThi = ? ORDER BY ch.maCauHoi";
            try (java.sql.PreparedStatement psCau = ketNoi.prepareStatement(sqlCau)) {
                psCau.setInt(1, maDeThi);
                try (java.sql.ResultSet rs = psCau.executeQuery()) {
                    while (rs.next()) {
                        CauHoi ch = new CauHoi();
                        ch.maCauHoi = rs.getInt("maCauHoi");
                        ch.noiDung = rs.getString("noiDung");
                        ch.dapAnA = rs.getString("dapAnA");
                        ch.dapAnB = rs.getString("dapAnB");
                        ch.dapAnC = rs.getString("dapAnC");
                        ch.dapAnD = rs.getString("dapAnD");
                        ch.dapAnDung = rs.getString("dapAnDung").trim().toUpperCase();
                        dsCauHoi.add(ch);
                    }
                }
            }
            if (dsCauHoi.isEmpty()) {
                huyBaiDangLam();
                thongBaoVaDong("De thi chua co cau hoi.");
                return;
            }
            dapAnChon = new String[dsCauHoi.size()];
            cauHienTai = 0;
            hienCau(0);

            demNguoc = new javax.swing.Timer(1000, e -> capNhatDongHo());
            demNguoc.start();
            capNhatDongHo();
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi bat dau lam bai", ex);
            thongBaoVaDong("Loi CSDL: " + ex.getMessage());
        }
    }

    private void hienCau(int index) {
        cauHienTai = index;
        CauHoi ch = dsCauHoi.get(index);
        lbl_cau.setText("Cau " + (index + 1) + " / " + dsCauHoi.size());
        txa_noiDung.setText(ch.noiDung);
        rdo_A.setText("A. " + ch.dapAnA);
        rdo_B.setText("B. " + ch.dapAnB);
        rdo_C.setText("C. " + ch.dapAnC);
        rdo_D.setText("D. " + ch.dapAnD);
        nhomDapAn.clearSelection();
        String daChon = dapAnChon[index];
        if ("A".equals(daChon)) rdo_A.setSelected(true);
        else if ("B".equals(daChon)) rdo_B.setSelected(true);
        else if ("C".equals(daChon)) rdo_C.setSelected(true);
        else if ("D".equals(daChon)) rdo_D.setSelected(true);
        btn_truoc.setEnabled(index > 0 && !daNop);
        btn_sau.setEnabled(index < dsCauHoi.size() - 1 && !daNop);
        btn_nopBai.setEnabled(!daNop);
    }

    private void capNhatDongHo() {
        if (hanNop == null) {
            return;
        }
        if (tienich.PhienDangNhap.daDangNhap() && !tienich.PhienDangNhap.conDangNhap()) {
            demNguoc.stop();
            huyBaiDangLam();
            javax.swing.SwingUtilities.invokeLater(() -> {
                javax.swing.JOptionPane.showMessageDialog(this, "Phien dang nhap da ket thuc.");
                dongCuaSo();
            });
            return;
        }
        long giay = java.time.Duration.between(java.time.LocalDateTime.now(), hanNop).getSeconds();
        if (giay <= 0) {
            lbl_thoiGian.setText("00:00:00");
            nopBai(true);
            return;
        }
        lbl_thoiGian.setText(String.format("%02d:%02d:%02d", giay / 3600, (giay % 3600) / 60, giay % 60));
    }

    private void nopBai(boolean hetGio) {
        if (daNop || maBaiThi <= 0 || dsCauHoi.isEmpty()) {
            return;
        }
        daNop = true;
        if (demNguoc != null) demNguoc.stop();
        btn_truoc.setEnabled(false);
        btn_sau.setEnabled(false);
        btn_nopBai.setEnabled(false);
        rdo_A.setEnabled(false);
        rdo_B.setEnabled(false);
        rdo_C.setEnabled(false);
        rdo_D.setEnabled(false);

        int soDung = 0;
        for (int i = 0; i < dsCauHoi.size(); i++) {
            if (dsCauHoi.get(i).dapAnDung.equals(dapAnChon[i])) {
                soDung++;
            }
        }
        double diem = Math.round((soDung * diemToiDa / dsCauHoi.size()) * 100.0) / 100.0;

        String sqlChiTiet = "INSERT INTO ChiTietBaiThi (maBaiThi, maCauHoi, dapAnChon, laDung) VALUES (?, ?, ?, ?)";
        String sqlCapNhat = "UPDATE BaiThi SET thoiGianNop = NOW(), diem = ?, trangThai = 'DaNop' WHERE maBaiThi = ?";
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(sqlChiTiet)) {
                    for (int i = 0; i < dsCauHoi.size(); i++) {
                        ps.setInt(1, maBaiThi);
                        ps.setInt(2, dsCauHoi.get(i).maCauHoi);
                        if (dapAnChon[i] == null) {
                            ps.setNull(3, java.sql.Types.CHAR);
                            ps.setNull(4, java.sql.Types.TINYINT);
                        } else {
                            ps.setString(3, dapAnChon[i]);
                            ps.setInt(4, dsCauHoi.get(i).dapAnDung.equals(dapAnChon[i]) ? 1 : 0);
                        }
                        ps.executeUpdate();
                    }
                }
                try (java.sql.PreparedStatement ps = ketNoi.prepareStatement(sqlCapNhat)) {
                    ps.setBigDecimal(1, java.math.BigDecimal.valueOf(diem));
                    ps.setInt(2, maBaiThi);
                    ps.executeUpdate();
                }
                ketNoi.commit();
                javax.swing.JOptionPane.showMessageDialog(this,
                        (hetGio ? "Het gio thi, da tu dong nop bai.\n" : "Da nop bai thanh cong.\n")
                        + "So cau dung: " + soDung + " / " + dsCauHoi.size()
                        + "\nDiem: " + diem + " / " + diemToiDa,
                        "Ket qua thi", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } catch (java.sql.SQLException ex) {
                ketNoi.rollback();
                throw ex;
            } finally {
                ketNoi.setAutoCommit(true);
            }
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi nop bai", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL khi nop bai: " + ex.getMessage());
        }
        dongCuaSo();
    }

    private void huyBaiDangLam() {
        if (maBaiThi <= 0 || daNop) {
            return;
        }
        daNop = true;
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(
                     "UPDATE BaiThi SET trangThai = 'Huy' WHERE maBaiThi = ? AND trangThai = 'DangLam'")) {
            ps.setInt(1, maBaiThi);
            ps.executeUpdate();
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.WARNING, "Loi huy bai thi", ex);
        }
    }

    private void thongBaoVaDong(String thongBao) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JOptionPane.showMessageDialog(this, thongBao);
            dongCuaSo();
        });
    }

    private void dongCuaSo() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w != null) w.dispose();
    }

    /** Goi khi dong cua so thi (huy bai neu chua nop). */
    public void dong() {
        if (demNguoc != null) demNguoc.stop();
        huyBaiDangLam();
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
        lbl_thongTin = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lbl_thoiGian = new javax.swing.JLabel();
        lbl_cau = new javax.swing.JLabel();
        pnl_noiDung = new javax.swing.JPanel();
        rdo_A = new javax.swing.JRadioButton();
        rdo_B = new javax.swing.JRadioButton();
        rdo_C = new javax.swing.JRadioButton();
        rdo_D = new javax.swing.JRadioButton();
        btn_truoc = new javax.swing.JButton();
        btn_sau = new javax.swing.JButton();
        btn_nopBai = new javax.swing.JButton();
        btn_thoat = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Liberation Sans", 1, 24)); // NOI18N
        jLabel1.setText("LAM BAI THI");

        lbl_thongTin.setFont(new java.awt.Font("Liberation Sans", 1, 12)); // NOI18N
        lbl_thongTin.setText("Thong tin ca thi");

        jLabel3.setText("Thoi gian con lai");

        lbl_thoiGian.setFont(new java.awt.Font("Liberation Sans", 1, 16)); // NOI18N
        lbl_thoiGian.setText("--:--:--");

        lbl_cau.setFont(new java.awt.Font("Liberation Sans", 1, 14)); // NOI18N
        lbl_cau.setText("Cau 1 / 1");

        pnl_noiDung.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 180, 180)));

        javax.swing.GroupLayout pnl_noiDungLayout = new javax.swing.GroupLayout(pnl_noiDung);
        pnl_noiDung.setLayout(pnl_noiDungLayout);
        pnl_noiDungLayout.setHorizontalGroup(
            pnl_noiDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnl_noiDungLayout.setVerticalGroup(
            pnl_noiDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 120, Short.MAX_VALUE)
        );

        rdo_A.setText("A.");
        rdo_B.setText("B.");
        rdo_C.setText("C.");
        rdo_D.setText("D.");

        btn_truoc.setText("Cau truoc");
        btn_truoc.addActionListener(this::btn_truocActionPerformed);

        btn_sau.setText("Cau sau");
        btn_sau.addActionListener(this::btn_sauActionPerformed);

        btn_nopBai.setText("Nop bai");
        btn_nopBai.addActionListener(this::btn_nopBaiActionPerformed);

        btn_thoat.setText("Thoat");
        btn_thoat.addActionListener(this::btn_thoatActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(lbl_thongTin)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbl_thoiGian)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lbl_cau))
                    .addComponent(pnl_noiDung, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rdo_A)
                    .addComponent(rdo_B)
                    .addComponent(rdo_C)
                    .addComponent(rdo_D)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btn_truoc)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_sau)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btn_nopBai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_thoat)))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbl_thongTin)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(lbl_thoiGian)
                    .addComponent(lbl_cau))
                .addGap(14, 14, 14)
                .addComponent(pnl_noiDung, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(rdo_A)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rdo_B)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rdo_C)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rdo_D)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_truoc, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_sau, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_nopBai, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_thoat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btn_truocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_truocActionPerformed
        if (cauHienTai > 0) {
            hienCau(cauHienTai - 1);
        }
    }//GEN-LAST:event_btn_truocActionPerformed

    private void btn_sauActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_sauActionPerformed
        if (cauHienTai < dsCauHoi.size() - 1) {
            hienCau(cauHienTai + 1);
        }
    }//GEN-LAST:event_btn_sauActionPerformed

    private void btn_nopBaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_nopBaiActionPerformed
        int chuaTraLoi = 0;
        for (String d : dapAnChon) {
            if (d == null) chuaTraLoi++;
        }
        String msg = chuaTraLoi > 0
                ? "Ban con " + chuaTraLoi + " cau chua chon dap an. Van muon nop bai?"
                : "Ban co chac muon nop bai?";
        if (javax.swing.JOptionPane.showConfirmDialog(this, msg, "Xac nhan nop bai",
                javax.swing.JOptionPane.YES_NO_OPTION) == javax.swing.JOptionPane.YES_OPTION) {
            nopBai(false);
        }
    }//GEN-LAST:event_btn_nopBaiActionPerformed

    private void btn_thoatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_thoatActionPerformed
        if (javax.swing.JOptionPane.showConfirmDialog(this,
                "Thoat se huy bai dang lam. Ban co chac?", "Xac nhan thoat",
                javax.swing.JOptionPane.YES_NO_OPTION) == javax.swing.JOptionPane.YES_OPTION) {
            dong();
            dongCuaSo();
        }
    }//GEN-LAST:event_btn_thoatActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_nopBai;
    private javax.swing.JButton btn_sau;
    private javax.swing.JButton btn_thoat;
    private javax.swing.JButton btn_truoc;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel lbl_cau;
    private javax.swing.JLabel lbl_thoiGian;
    private javax.swing.JLabel lbl_thongTin;
    private javax.swing.JPanel pnl_noiDung;
    private javax.swing.JRadioButton rdo_A;
    private javax.swing.JRadioButton rdo_B;
    private javax.swing.JRadioButton rdo_C;
    private javax.swing.JRadioButton rdo_D;
    // End of variables declaration//GEN-END:variables
}
