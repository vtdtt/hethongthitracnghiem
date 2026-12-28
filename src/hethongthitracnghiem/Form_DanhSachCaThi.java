/*
 * Danh sach ca thi: xem ca thi, nhap ma vao thi.
 */
package hethongthitracnghiem;

/**
 *
 * @author nguyenminhquan
 */
public class Form_DanhSachCaThi extends javax.swing.JPanel {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Form_DanhSachCaThi.class.getName());
                                                                  
    private javax.swing.table.DefaultTableModel model;
    private javax.swing.JTable tbl_caThi;

    /**
     * Creates new form Form_DanhSachCaThi
     */
    public Form_DanhSachCaThi() {
        initComponents();
        khoiTaoBang();
        taiDanhSach();

    }

    /** Tao JTable va gan vao jScrollPane1 (ngoai initComponents). */
    private void khoiTaoBang() {
        tbl_caThi = new javax.swing.JTable();
        tbl_caThi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ma ca", "Ten ca thi", "Mon thi", "Ten de", "Ma vao thi", "Bat dau", "Ket thuc", "Trang thai"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbl_caThi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tbl_caThi);
        if (tbl_caThi.getColumnModel().getColumnCount() > 0) {
            tbl_caThi.getColumnModel().getColumn(0).setPreferredWidth(50);
            tbl_caThi.getColumnModel().getColumn(1).setPreferredWidth(150);
            tbl_caThi.getColumnModel().getColumn(2).setPreferredWidth(130);
            tbl_caThi.getColumnModel().getColumn(3).setPreferredWidth(150);
            tbl_caThi.getColumnModel().getColumn(4).setPreferredWidth(100);
            tbl_caThi.getColumnModel().getColumn(5).setPreferredWidth(140);
            tbl_caThi.getColumnModel().getColumn(6).setPreferredWidth(140);
            tbl_caThi.getColumnModel().getColumn(7).setPreferredWidth(90);
        }
        tbl_caThi.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    btn_lamBaiThiActionPerformed(null);
                }
            }
        });
        model = (javax.swing.table.DefaultTableModel) tbl_caThi.getModel();
    }

    private String tinhTrangThai(java.sql.Timestamp batDau, java.sql.Timestamp ketThuc, String trangThaiDB) {
        if ("ChuaMo".equals(trangThaiDB)) {
            return "Chua mo";
        }
        if (!"DangMo".equals(trangThaiDB)) {
            return "Da dong";
        }
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        if (now.isBefore(batDau.toLocalDateTime())) {
            return "Chua mo";
        }
        if (now.isAfter(ketThuc.toLocalDateTime())) {
            return "Da dong";
        }
        return "Dang mo";
    }

    private void taiDanhSach() {
        String sql = "SELECT ct.maCaThi, ct.tenCaThi, mh.tenMon, dt.tenDe, ct.maVaoThi, "
                   + "ct.thoiGianBatDau, ct.thoiGianKetThuc, ct.trangThai "
                   + "FROM CaThi ct JOIN DeThi dt ON ct.maDeThi = dt.maDeThi "
                   + "LEFT JOIN MonHoc mh ON dt.maMon = mh.maMon "
                   + "ORDER BY FIELD(ct.trangThai, 'DangMo', 'ChuaMo', 'DaDong'), ct.thoiGianBatDau, ct.maCaThi";
        model.setRowCount(0);
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            java.text.SimpleDateFormat fd = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
            while (rs.next()) {
                java.sql.Timestamp batDau = rs.getTimestamp("thoiGianBatDau");
                java.sql.Timestamp ketThuc = rs.getTimestamp("thoiGianKetThuc");
                model.addRow(new Object[]{
                    rs.getInt("maCaThi"),
                    rs.getString("tenCaThi"),
                    rs.getString("tenMon"),
                    rs.getString("tenDe"),
                    rs.getString("maVaoThi"),
                    fd.format(batDau),
                    fd.format(ketThuc),
                    tinhTrangThai(batDau, ketThuc, rs.getString("trangThai"))
                });
            }
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi tai danh sach ca thi", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
    }

    private int layMaCaThiDangChon() {
        int row = tbl_caThi.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Integer.parseInt(String.valueOf(model.getValueAt(tbl_caThi.convertRowIndexToModel(row), 0)));
    }

    /** Kiem tra ma vao thi va mo form lam bai. */
    private void vaoThiTheoMa(String maVaoThi) {
        if (!tienich.PhienDangNhap.daDangNhap()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long dang nhap truoc khi vao thi.");
            return;
        }
        if (maVaoThi.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long nhap ma vao thi.");
            tbx_maVaoThi.requestFocus();
            return;
        }
        String sql = "SELECT maCaThi, tenCaThi, thoiGianBatDau, thoiGianKetThuc, trangThai "
                   + "FROM CaThi WHERE maVaoThi = ?";
        try (java.sql.Connection ketNoi = tienich.KetNoiDB.getKetNoi();
             java.sql.PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setString(1, maVaoThi);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Ma vao thi khong ton tai.");
                    return;
                }
                int maCaThi = rs.getInt("maCaThi");
                String trangThai = tinhTrangThai(rs.getTimestamp("thoiGianBatDau"),
                                                 rs.getTimestamp("thoiGianKetThuc"),
                                                 rs.getString("trangThai"));
                if (!"Dang mo".equals(trangThai)) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Ca thi nay " + trangThai.toLowerCase() + ", chua the vao thi.");
                    return;
                }
                moFormThi(maCaThi);
            }
        } catch (java.sql.SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Loi kiem tra ma vao thi", ex);
            javax.swing.JOptionPane.showMessageDialog(this, "Loi CSDL: " + ex.getMessage());
        }
    }

    private void moFormThi(int maCaThi) {
        if (tienich.PhienDangNhap.laAdmin()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Tai khoan Admin khong the lam bai thi. Vui long dang nhap bang tai khoan Thi sinh.");
            return;
        }
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        javax.swing.JFrame f = new javax.swing.JFrame("Lam bai thi");
        f.setDefaultCloseOperation(javax.swing.JFrame.DO_NOTHING_ON_CLOSE);
        f.setContentPane(new Form_LamBaiThi(maCaThi));
        f.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                ((Form_LamBaiThi) f.getContentPane()).dong();
                f.dispose();
            }
        });
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        if (w != null) w.dispose();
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
        tbx_maVaoThi = new javax.swing.JTextField();
        btn_vaoTheoMa = new javax.swing.JButton();
        btn_lamBaiThi = new javax.swing.JButton();
        btn_lamMoi = new javax.swing.JButton();
        btn_dangXuat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();

        jLabel1.setFont(new java.awt.Font("Liberation Sans", 1, 24)); // NOI18N
        jLabel1.setText("DANH SACH CA THI");

        jLabel2.setFont(new java.awt.Font("Liberation Sans", 1, 12)); // NOI18N
        jLabel2.setText("Chon ca thi hoac nhap ma vao thi de lam bai");

        jLabel3.setText("Ma vao thi");

        btn_vaoTheoMa.setText("Vao theo ma");
        btn_vaoTheoMa.addActionListener(this::btn_vaoTheoMaActionPerformed);

        btn_lamBaiThi.setText("Lam bai thi");
        btn_lamBaiThi.addActionListener(this::btn_lamBaiThiActionPerformed);

        btn_lamMoi.setText("Lam moi");
        btn_lamMoi.addActionListener(this::btn_lamMoiActionPerformed);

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
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tbx_maVaoThi, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_vaoTheoMa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_lamBaiThi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btn_lamMoi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_dangXuat))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 700, Short.MAX_VALUE))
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
                    .addComponent(jLabel3)
                    .addComponent(tbx_maVaoThi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_vaoTheoMa, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_lamBaiThi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_lamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_dangXuat, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btn_vaoTheoMaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_vaoTheoMaActionPerformed
        vaoThiTheoMa(tbx_maVaoThi.getText().trim());
    }//GEN-LAST:event_btn_vaoTheoMaActionPerformed

    private void btn_lamBaiThiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_lamBaiThiActionPerformed
        int maCaThi = layMaCaThiDangChon();
        if (maCaThi < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui long chon mot ca thi trong bang.");
            return;
        }
        int row = tbl_caThi.getSelectedRow();
        String trangThai = String.valueOf(model.getValueAt(tbl_caThi.convertRowIndexToModel(row), 7));
        if (!"Dang mo".equals(trangThai)) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ca thi nay " + trangThai.toLowerCase() + ", khong the vao thi.");
            return;
        }
        moFormThi(maCaThi);
    }//GEN-LAST:event_btn_lamBaiThiActionPerformed

    private void btn_lamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_lamMoiActionPerformed
        tbx_maVaoThi.setText("");
        tbl_caThi.clearSelection();
        taiDanhSach();
    }//GEN-LAST:event_btn_lamMoiActionPerformed

    private void btn_dangXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_dangXuatActionPerformed
        veFormDangNhap();
    }//GEN-LAST:event_btn_dangXuatActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_dangXuat;
    private javax.swing.JButton btn_lamBaiThi;
    private javax.swing.JButton btn_lamMoi;
    private javax.swing.JButton btn_vaoTheoMa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField tbx_maVaoThi;
    // End of variables declaration//GEN-END:variables
}
