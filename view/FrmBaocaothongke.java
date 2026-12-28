/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.sql.DriverManager;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 *
 * @author THANH CONG
 */
public class FrmBaocaothongke extends javax.swing.JFrame {
    Connection conn;
    private String dongcsv(String value) {
    return "\"" + value.replace("\"", "\"\"") + "\"";
}
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmBaocaothongke.class.getName());
    public void ketnoi() {
    try {
        conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/Hethongthitracnghiem",
            "root", ""
        );
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
private void capnhatthongke() {
    int tong = tblketqua.getRowCount();
    int dat = 0;
    int kodat = 0;
    double tongdiem = 0;
    for (int i = 0; i < tong; i++) {
        double diem = Double.parseDouble(
                tblketqua.getValueAt(i, 6).toString());
        tongdiem += diem;
        if (diem >= 5) {
            dat++;
        } else {
            kodat++;
        }
    }
    double trungbinh = 0;
    if (tong > 0) {
        trungbinh = tongdiem / tong;
    }
    lblsotong.setText(String.valueOf(tong));
    lbldiemtb.setText(String.format("%.2f", trungbinh));
    lblsodat.setText(String.valueOf(dat));
    lblsokodat.setText(String.valueOf(kodat));
    lblTongDong.setText("Hiển thị " + tong + " bản ghi");
}
public void loadketqua() {
    DefaultTableModel model =
        (DefaultTableModel) tblketqua.getModel();
    model.setRowCount(0);
    String sql = "SELECT tk.tenDangNhap,ct.maCaThi, ct.tenCaThi, "
            + "dt.tenDe, dt.maDeThi, mh.tenMon, bt.diem "
            + "FROM BaiThi bt "
            + "JOIN TaiKhoan tk ON bt.maTaiKhoan = tk.maTaiKhoan "
            + "JOIN DeThi dt ON bt.maDeThi = dt.maDeThi "
            + "JOIN MonHoc mh ON dt.maMon = mh.maMon "
            + "LEFT JOIN CaThi ct ON bt.maCaThi = ct.maCaThi "
            + "WHERE bt.diem IS NOT NULL "
            + "ORDER BY bt.maBaiThi DESC";
    try {
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("tenDangNhap"),
                rs.getObject("maCaThi"),
                rs.getString("tenCaThi"),
                rs.getString("tenDe"),
                rs.getInt("maDeThi"),
                rs.getString("tenMon"),
                rs.getDouble("diem")
            });
        }
        rs.close();
        ps.close();
        capnhatthongke();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
public void loadmonhoc() {
    try {
        cbomamon.removeAllItems();
        cbomamon.addItem("tất cả");
        String sql = "SELECT tenMon FROM MonHoc";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            cbomamon.addItem(rs.getString("tenMon"));
        }
        rs.close();
        ps.close();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
public void loaddethi() {
    try {
        cbomadethi.removeAllItems();
        cbomadethi.addItem("tất cả");

        String sql = "SELECT maDeThi FROM DeThi";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            cbomadethi.addItem(rs.getString("maDeThi"));
        }

        rs.close();
        ps.close();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
public void loadcathi() {
    try {
        cbomacathi.removeAllItems();
        cbomacathi.addItem("tất cả");
        String sql = "SELECT * FROM CaThi";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            cbomacathi.addItem(rs.getString("maCaThi"));
        }
        rs.close();
        ps.close();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}

private void dinhDangGiaoDien() {
    getContentPane().setBackground(new Color(241, 245, 249));
    setMinimumSize(new Dimension(980, 620));

    dinhDangTheThongKe(jPanel5, new Color(37, 99, 235));
    dinhDangTheThongKe(jPanel10, new Color(124, 58, 237));
    dinhDangTheThongKe(jPanel13, new Color(5, 150, 105));
    dinhDangTheThongKe(jPanel11, new Color(220, 38, 38));

    dinhDangNut3D(btntimkiem);
    dinhDangNut3D(btnlammoi);
    dinhDangNut3D(btnxuatexcel);

    dinhDangOnhap(txtmataikhoan);
    dinhDangOnhap(txttendangnhap);

    sepFilter.setForeground(new Color(226, 232, 240));
    sepFilterBtn.setForeground(new Color(226, 232, 240));
    sepTable.setForeground(new Color(226, 232, 240));

    jScrollPane1.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
    jScrollPane1.getViewport().setBackground(Color.WHITE);

    tuyChinhBangKetQua();
    pack();
    setLocationRelativeTo(null);
}

private void dinhDangTheThongKe(JPanel panel, Color accent) {
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(4, 0, 0, 0, accent),
        BorderFactory.createMatteBorder(0, 1, 1, 1, new Color(203, 213, 225))
    ));
}

private void dinhDangOnhap(JTextField field) {
    field.setBackground(Color.WHITE);
    field.setForeground(new Color(15, 23, 42));
    field.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
        BorderFactory.createEmptyBorder(4, 8, 4, 8)
    ));
}

private void dinhDangNut3D(JButton btn) {
    final Color topNormal = new Color(248, 250, 252);
    final Color botNormal = new Color(214, 222, 232);
    final Color topHover = new Color(255, 255, 255);
    final Color botHover = new Color(198, 209, 222);
    final Color topPress = new Color(198, 209, 222);
    final Color botPress = new Color(226, 232, 240);

    final Border normalBorder = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(148, 163, 184), 1),
        BorderFactory.createCompoundBorder(
            BorderFactory.createBevelBorder(BevelBorder.RAISED, Color.WHITE, new Color(148, 163, 184)),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        )
    );
    final Border pressedBorder = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(100, 116, 139), 1),
        BorderFactory.createCompoundBorder(
            BorderFactory.createBevelBorder(BevelBorder.LOWERED, new Color(148, 163, 184), new Color(248, 250, 252)),
            BorderFactory.createEmptyBorder(5, 13, 3, 11)
        )
    );

    btn.setUI(new BasicButtonUI() {
        @Override
        public void paint(Graphics g, JComponent c) {
            JButton b = (JButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean pressed = b.getModel().isPressed();
            boolean rollover = b.getModel().isRollover();
            Color top = pressed ? topPress : (rollover ? topHover : topNormal);
            Color bot = pressed ? botPress : (rollover ? botHover : botNormal);
            g2.setPaint(new GradientPaint(0, 0, top, 0, c.getHeight(), bot));
            g2.fillRect(0, 0, c.getWidth(), c.getHeight());
            g2.dispose();
            super.paint(g, c);
        }
    });
    btn.setOpaque(false);
    btn.setContentAreaFilled(false);
    btn.setBackground(new Color(226, 232, 240));
    btn.setForeground(new Color(30, 41, 59));
    btn.setFocusPainted(false);
    btn.setRolloverEnabled(true);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setBorder(normalBorder);
    btn.addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
            btn.setBorder(pressedBorder);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            btn.setBorder(normalBorder);
        }
    });
}

private void tuyChinhBangKetQua() {
    tblketqua.setRowHeight(30);
    tblketqua.setShowVerticalLines(false);
    tblketqua.setGridColor(new Color(226, 232, 240));
    tblketqua.setSelectionBackground(new Color(219, 234, 254));
    tblketqua.setSelectionForeground(new Color(15, 23, 42));
    tblketqua.setFillsViewportHeight(true);

    JTableHeader header = tblketqua.getTableHeader();
    header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
    header.setBackground(new Color(203, 213, 225));
    header.setReorderingAllowed(false);
    header.setDefaultRenderer(new DefaultTableCellRenderer() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(241, 245, 249), 0, getHeight(), new Color(203, 213, 225)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setOpaque(false);
            lbl.setForeground(new Color(30, 41, 59));
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setHorizontalAlignment(column == 1 || column == 4 || column == 6
                    ? SwingConstants.CENTER : SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED, Color.WHITE, new Color(148, 163, 184)),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)
            ));
            return lbl;
        }
    });

    DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                lbl.setForeground(new Color(30, 41, 59));
                if (column == 6 && value != null) {
                    try {
                        double diem = Double.parseDouble(value.toString());
                        lbl.setForeground(diem >= 5 ? new Color(5, 150, 105) : new Color(220, 38, 38));
                        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    } catch (NumberFormatException ignored) {
                        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    }
                } else {
                    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }
            }
            lbl.setHorizontalAlignment(column == 1 || column == 4 || column == 6
                    ? SwingConstants.CENTER : SwingConstants.LEFT);
            ((JComponent) lbl).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return lbl;
        }
    };
    for (int c = 0; c < tblketqua.getColumnCount(); c++) {
        tblketqua.getColumnModel().getColumn(c).setCellRenderer(cellRenderer);
    }

    int[] widths = {130, 75, 100, 165, 75, 120, 65};
    for (int i = 0; i < widths.length && i < tblketqua.getColumnCount(); i++) {
        tblketqua.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }
}
    /**
     * Creates new form FrmBaocaothongke
     */
        public FrmBaocaothongke() {
        initComponents();
        dinhDangGiaoDien();
        ketnoi();
        if (conn != null) {
        loadketqua();
        loadmonhoc(); 
        loadcathi();
        loaddethi();
      }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblSubTitle = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblsotong = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lbldiemtb = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        lblsodat = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lblsokodat = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        sepFilter = new javax.swing.JSeparator();
        jLabel9 = new javax.swing.JLabel();
        cbomamon = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        cbomadethi = new javax.swing.JComboBox<>();
        jLabel15 = new javax.swing.JLabel();
        cbomacathi = new javax.swing.JComboBox<>();
        jLabel16 = new javax.swing.JLabel();
        txtmataikhoan = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        txttendangnhap = new javax.swing.JTextField();
        sepFilterBtn = new javax.swing.JSeparator();
        btntimkiem = new javax.swing.JButton();
        btnlammoi = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        lblTongDong = new javax.swing.JLabel();
        sepTable = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblketqua = new javax.swing.JTable();
        btnxuatexcel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Báo cáo thống kê kết quả");
        setBackground(new java.awt.Color(241, 245, 249));

        jPanel1.setBackground(new java.awt.Color(30, 58, 138));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("BÁO CÁO THỐNG KÊ KẾT QUẢ");

        lblSubTitle.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSubTitle.setForeground(new java.awt.Color(219, 234, 254));
        lblSubTitle.setText("Theo dõi điểm thi, tỷ lệ đạt / không đạt và xuất báo cáo kết quả");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(lblSubTitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addGap(3, 3, 3)
                .addComponent(lblSubTitle)
                .addGap(14, 14, 14))
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(100, 116, 139));
        jLabel2.setText("TỔNG BÀI THI");

        lblsotong.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblsotong.setForeground(new java.awt.Color(37, 99, 235));
        lblsotong.setText("0");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)
                    .addComponent(lblsotong, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel2)
                .addGap(4, 4, 4)
                .addComponent(lblsotong, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(100, 116, 139));
        jLabel8.setText("ĐIỂM TRUNG BÌNH");

        lbldiemtb.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lbldiemtb.setForeground(new java.awt.Color(124, 58, 237));
        lbldiemtb.setText("0");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)
                    .addComponent(lbldiemtb, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel8)
                .addGap(4, 4, 4)
                .addComponent(lbldiemtb, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(100, 116, 139));
        jLabel14.setText("ĐẠT (ĐIỂM ≥ 5)");

        lblsodat.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblsodat.setForeground(new java.awt.Color(5, 150, 105));
        lblsodat.setText("0");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)
                    .addComponent(lblsodat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel14)
                .addGap(4, 4, 4)
                .addComponent(lblsodat, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(100, 116, 139));
        jLabel10.setText("KHÔNG ĐẠT (< 5)");

        lblsokodat.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblsokodat.setForeground(new java.awt.Color(220, 38, 38));
        lblsokodat.setText("0");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)
                    .addComponent(lblsokodat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel10)
                .addGap(4, 4, 4)
                .addComponent(lblsokodat, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(30, 58, 138));
        jLabel3.setText("BỘ LỌC TÌM KIẾM");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(51, 65, 85));
        jLabel9.setText("Môn học:");

        cbomamon.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cbomamon.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "tất cả" }));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(51, 65, 85));
        jLabel11.setText("Mã đề thi:");

        cbomadethi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cbomadethi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "tất cả" }));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(51, 65, 85));
        jLabel15.setText("Mã ca thi:");

        cbomacathi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cbomacathi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "tất cả" }));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(51, 65, 85));
        jLabel16.setText("Mã tài khoản:");

        txtmataikhoan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(51, 65, 85));
        jLabel17.setText("Tên đăng nhập:");

        txttendangnhap.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btntimkiem.setBackground(new java.awt.Color(226, 232, 240));
        btntimkiem.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btntimkiem.setForeground(new java.awt.Color(30, 41, 59));
        btntimkiem.setText("Tìm kiếm");
        btntimkiem.addActionListener(this::btntimkiemActionPerformed);

        btnlammoi.setBackground(new java.awt.Color(226, 232, 240));
        btnlammoi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnlammoi.setForeground(new java.awt.Color(30, 41, 59));
        btnlammoi.setText("Làm mới");
        btnlammoi.addActionListener(this::btnlammoiActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sepFilter)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbomamon, 0, 226, Short.MAX_VALUE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbomadethi, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbomacathi, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtmataikhoan)
                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txttendangnhap)
                    .addComponent(sepFilterBtn)
                    .addComponent(btntimkiem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnlammoi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel3)
                .addGap(8, 8, 8)
                .addComponent(sepFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel9)
                .addGap(4, 4, 4)
                .addComponent(cbomamon, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel11)
                .addGap(4, 4, 4)
                .addComponent(cbomadethi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel15)
                .addGap(4, 4, 4)
                .addComponent(cbomacathi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel16)
                .addGap(4, 4, 4)
                .addComponent(txtmataikhoan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel17)
                .addGap(4, 4, 4)
                .addComponent(txttendangnhap, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sepFilterBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(btntimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnlammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(30, 58, 138));
        jLabel18.setText("DANH SÁCH KẾT QUẢ");

        lblTongDong.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblTongDong.setForeground(new java.awt.Color(100, 116, 139));
        lblTongDong.setText("Hiển thị 0 bản ghi");

        tblketqua.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblketqua.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tên đăng nhập", "Mã ca thi", "Ca thi", "Tên đề thi", "Mã đề thi", "Tên môn", "Điểm"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblketqua.setRowHeight(30);
        jScrollPane1.setViewportView(tblketqua);

        btnxuatexcel.setBackground(new java.awt.Color(226, 232, 240));
        btnxuatexcel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnxuatexcel.setForeground(new java.awt.Color(30, 41, 59));
        btnxuatexcel.setText("Xuất Excel");
        btnxuatexcel.addActionListener(this::btnxuatexcelActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel18)
                            .addComponent(lblTongDong))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnxuatexcel, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(sepTable)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 720, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addGap(1, 1, 1)
                        .addComponent(lblTongDong))
                    .addComponent(btnxuatexcel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(sepTable, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 390, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btntimkiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntimkiemActionPerformed
 if (conn == null) {
        return;
    }
    String sql = "SELECT tk.tenDangNhap, ct.maCaThi, ct.tenCaThi, "
            + "dt.tenDe, dt.maDeThi, mh.tenMon, bt.diem "
            + "FROM BaiThi bt "
            + "JOIN TaiKhoan tk ON bt.maTaiKhoan = tk.maTaiKhoan "
            + "JOIN DeThi dt ON bt.maDeThi = dt.maDeThi "
            + "JOIN MonHoc mh ON dt.maMon = mh.maMon "
            + "LEFT JOIN CaThi ct ON bt.maCaThi = ct.maCaThi "
            + "WHERE bt.diem IS NOT NULL "
            + "AND CAST(tk.maTaiKhoan AS CHAR) LIKE ? "
            + "AND tk.tenDangNhap LIKE ? ";
    if (cbomamon.getSelectedIndex() > 0) {
        sql += "AND mh.tenMon = ? ";
    }
    if (cbomadethi.getSelectedIndex() > 0) {
        sql += "AND dt.maDeThi = ? ";
    }
    if (cbomacathi.getSelectedIndex() > 0) {
        sql += "AND ct.maCaThi = ? ";
    }
    sql += "ORDER BY bt.maBaiThi DESC";
    DefaultTableModel model = (DefaultTableModel) tblketqua.getModel();
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        int i = 1;
        ps.setString(i++, "%" + txtmataikhoan.getText().trim() + "%");
        ps.setString(i++, "%" + txttendangnhap.getText().trim() + "%");
        if (cbomamon.getSelectedIndex() > 0) {
            ps.setString(i++, cbomamon.getSelectedItem().toString());
        }
        if (cbomadethi.getSelectedIndex() > 0) {
            ps.setString(i++, cbomadethi.getSelectedItem().toString());
        }
        if (cbomacathi.getSelectedIndex() > 0) {
            ps.setString(i++, cbomacathi.getSelectedItem().toString());
        }
        try (ResultSet rs = ps.executeQuery()) {
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("tenDangNhap"),
                    rs.getObject("maCaThi"),
                    rs.getString("tenCaThi"),
                    rs.getString("tenDe"),
                    rs.getInt("maDeThi"),
                    rs.getString("tenMon"),
                    rs.getDouble("diem")
                });
            }
        }
        capnhatthongke();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
       // TODO add your handling code here:
    }//GEN-LAST:event_btntimkiemActionPerformed

    private void btnlammoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnlammoiActionPerformed
  cbomamon.setSelectedIndex(0);
    cbomadethi.setSelectedIndex(0);
    cbomacathi.setSelectedIndex(0);
    txtmataikhoan.setText("");
    txttendangnhap.setText("");
    if (conn != null) {
        loadketqua();
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnlammoiActionPerformed

    private void btnxuatexcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnxuatexcelActionPerformed
if (tblketqua.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "không có dữ liệu để xuất");
        return;
    }
    javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
    chooser.setSelectedFile(new java.io.File("baocao.csv"));
    if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
        return;
    }
    String path = chooser.getSelectedFile().getAbsolutePath();
    if (!path.toLowerCase().endsWith(".csv")) {
        path += ".csv";
    }
    try (java.io.BufferedWriter out = java.nio.file.Files.newBufferedWriter(
            java.nio.file.Paths.get(path),
            java.nio.charset.StandardCharsets.UTF_8)) {
        out.write("\uFEFF");
        for (int c = 0; c < tblketqua.getColumnCount(); c++) {
            if (c > 0) out.write(";");
            out.write(dongcsv(tblketqua.getColumnName(c)));
        }
        out.newLine();
        for (int r = 0; r < tblketqua.getRowCount(); r++) {
            for (int c = 0; c < tblketqua.getColumnCount(); c++) {
                if (c > 0) out.write(";");
                Object value = tblketqua.getValueAt(r, c);
                out.write(dongcsv(value == null ? "" : value.toString()));
            }
            out.newLine();
        }
        JOptionPane.showMessageDialog(this, "xuất file thành công!");
    } catch (java.io.IOException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnxuatexcelActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmBaocaothongke().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnlammoi;
    private javax.swing.JButton btntimkiem;
    private javax.swing.JButton btnxuatexcel;
    private javax.swing.JComboBox<String> cbomacathi;
    private javax.swing.JComboBox<String> cbomadethi;
    private javax.swing.JComboBox<String> cbomamon;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSubTitle;
    private javax.swing.JLabel lblTongDong;
    private javax.swing.JLabel lbldiemtb;
    private javax.swing.JLabel lblsodat;
    private javax.swing.JLabel lblsokodat;
    private javax.swing.JLabel lblsotong;
    private javax.swing.JSeparator sepFilter;
    private javax.swing.JSeparator sepFilterBtn;
    private javax.swing.JSeparator sepTable;
    private javax.swing.JTable tblketqua;
    private javax.swing.JTextField txtmataikhoan;
    private javax.swing.JTextField txttendangnhap;
    // End of variables declaration//GEN-END:variables
}
