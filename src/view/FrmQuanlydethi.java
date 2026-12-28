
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
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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
public class FrmQuanlydethi extends javax.swing.JFrame {
    Connection conn;
    DefaultTableModel model;
    ArrayList<String> dsMaMon = new ArrayList<>();
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmQuanlydethi.class.getName());
    private void ketnoi() {
     try {
        String url = "jdbc:mysql://localhost:3306/Hethongthitracnghiem";
        conn = DriverManager.getConnection(url, "root", "");
        System.out.println("Ket noi MySQL thanh cong!");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Loi ket noi: " + e.getMessage());
    }
}
    private void taobang() {
    String[] cot = {
        "Mã đề thi",
        "Tên môn",
        "Tên đề thi",
        "Số câu",
        "Thời gian thi",
        "Số lần thi",
        "Ngày tạo"
    };
    model = new DefaultTableModel(cot, 0);
    tbldethi.setModel(model);
}
  private void loadmonhoc() {
    try {
        String sql = "SELECT maMon, tenMon FROM MonHoc";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);
        cbomonhoc.removeAllItems();
        dsMaMon.clear();
        while (rs.next()) {
            dsMaMon.add(rs.getString("maMon"));
            cbomonhoc.addItem(rs.getString("tenMon"));
        }
        rs.close();
        st.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Loi tai mon hoc: " + e.getMessage());
    }
}
    private void loaddethi() {
    try {
        String sql = "SELECT d.maDeThi, m.tenMon, d.tenDe, "
                   + "d.soLuongCau, d.thoiGianPhut, "
                   + "d.soLanDuocThi, d.ngayTao "
                   + "FROM DeThi d "
                   + "JOIN MonHoc m ON d.maMon = m.maMon";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);
        model.setRowCount(0);
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("maDeThi"),
                rs.getString("tenMon"),
                rs.getString("tenDe"),
                rs.getInt("soLuongCau"),
                rs.getInt("thoiGianPhut"),
                rs.getInt("soLanDuocThi"),
                rs.getTimestamp("ngayTao")
            });
        }
        rs.close();
        st.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Loi tai de thi: " + e.getMessage());
    }
}

    private void dinhDangGiaoDien() {
        getContentPane().setBackground(new Color(241, 245, 249));
        setMinimumSize(new Dimension(1020, 620));

        dinhDangOnhap(txtmadethi, new Color(248, 250, 252));
        dinhDangOnhap(txttendethi, Color.WHITE);
        dinhDangOnhap(txtsoluongcau, Color.WHITE);
        dinhDangOnhap(txtthoigianthi, Color.WHITE);
        dinhDangOnhap(txtsolanthi, Color.WHITE);
        dinhDangOnhap(txttimmadethi, Color.WHITE);
        dinhDangOnhap(txttimtendethi, Color.WHITE);

        dinhDangNut3D(btnthem);
        dinhDangNut3D(btnsua);
        dinhDangNut3D(btnxoa);
        dinhDangNut3D(btntimkiem);
        dinhDangNut3D(btnlammoi);

        sepForm.setForeground(new Color(226, 232, 240));
        sepAction.setForeground(new Color(226, 232, 240));
        sepList.setForeground(new Color(226, 232, 240));

        jScrollPane1.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        jScrollPane1.getViewport().setBackground(Color.WHITE);

        tuyChinhBang();
        pack();
        setLocationRelativeTo(null);
    }

    private void dinhDangOnhap(JTextField field, Color bg) {
        field.setBackground(bg);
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

    private void tuyChinhBang() {
        tbldethi.setRowHeight(30);
        tbldethi.setShowVerticalLines(false);
        tbldethi.setGridColor(new Color(226, 232, 240));
        tbldethi.setSelectionBackground(new Color(219, 234, 254));
        tbldethi.setSelectionForeground(new Color(15, 23, 42));
        tbldethi.setFillsViewportHeight(true);

        JTableHeader header = tbldethi.getTableHeader();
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
                lbl.setHorizontalAlignment(column == 0 || column == 3 || column == 4 || column == 5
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
                }
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                lbl.setHorizontalAlignment(column == 0 || column == 3 || column == 4 || column == 5
                        ? SwingConstants.CENTER : SwingConstants.LEFT);
                ((JComponent) lbl).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        };
        for (int c = 0; c < tbldethi.getColumnCount(); c++) {
            tbldethi.getColumnModel().getColumn(c).setCellRenderer(cellRenderer);
        }

        int[] widths = {75, 125, 175, 65, 95, 75, 140};
        for (int i = 0; i < widths.length && i < tbldethi.getColumnCount(); i++) {
            tbldethi.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
    /**
     * Creates new form FrmQuanlydethi
     */
    public FrmQuanlydethi() {
        initComponents();
        txtmadethi.setEditable(false);
        dinhDangGiaoDien();
        ketnoi();
        taobang();
        tuyChinhBang();
        loadmonhoc();
        loaddethi();
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblSubTitle = new javax.swing.JLabel();
        pnlThongTin = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        sepForm = new javax.swing.JSeparator();
        jLabel3 = new javax.swing.JLabel();
        txtmadethi = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cbomonhoc = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txttendethi = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtsoluongcau = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtthoigianthi = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtsolanthi = new javax.swing.JTextField();
        sepAction = new javax.swing.JSeparator();
        btnthem = new javax.swing.JButton();
        btnsua = new javax.swing.JButton();
        btnxoa = new javax.swing.JButton();
        pnlTimKiem = new javax.swing.JPanel();
        lblTimKiemTitle = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txttimmadethi = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txttimtendethi = new javax.swing.JTextField();
        btntimkiem = new javax.swing.JButton();
        btnlammoi = new javax.swing.JButton();
        pnlDanhSach = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lblHint = new javax.swing.JLabel();
        sepList = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbldethi = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý đề thi");
        setBackground(new java.awt.Color(241, 245, 249));

        pnlHeader.setBackground(new java.awt.Color(30, 58, 138));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("QUẢN LÝ ĐỀ THI");

        lblSubTitle.setForeground(new java.awt.Color(219, 234, 254));
        lblSubTitle.setText("Thêm mới, cập nhật, xóa và tra cứu thông tin đề thi trắc nghiệm");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(lblSubTitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addGap(3, 3, 3)
                .addComponent(lblSubTitle)
                .addGap(14, 14, 14))
        );

        pnlThongTin.setBackground(new java.awt.Color(255, 255, 255));
        pnlThongTin.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(30, 58, 138));
        jLabel2.setText("THÔNG TIN ĐỀ THI");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 65, 85));
        jLabel3.setText("Mã đề thi (tự động):");

        txtmadethi.setBackground(new java.awt.Color(248, 250, 252));
        txtmadethi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 65, 85));
        jLabel4.setText("Tên môn học:");

        cbomonhoc.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(51, 65, 85));
        jLabel5.setText("Tên đề thi:");

        txttendethi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(51, 65, 85));
        jLabel6.setText("Số lượng câu:");

        txtsoluongcau.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(51, 65, 85));
        jLabel7.setText("Thời gian (phút):");

        txtthoigianthi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(51, 65, 85));
        jLabel9.setText("Số lần được thi:");

        txtsolanthi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnthem.setBackground(new java.awt.Color(226, 232, 240));
        btnthem.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnthem.setForeground(new java.awt.Color(30, 41, 59));
        btnthem.setText("Lưu");
        btnthem.addActionListener(this::btnthemActionPerformed);

        btnsua.setBackground(new java.awt.Color(226, 232, 240));
        btnsua.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnsua.setForeground(new java.awt.Color(30, 41, 59));
        btnsua.setText("Sửa");
        btnsua.addActionListener(this::btnsuaActionPerformed);

        btnxoa.setBackground(new java.awt.Color(226, 232, 240));
        btnxoa.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnxoa.setForeground(new java.awt.Color(30, 41, 59));
        btnxoa.setText("Xóa");
        btnxoa.addActionListener(this::btnxoaActionPerformed);

        javax.swing.GroupLayout pnlThongTinLayout = new javax.swing.GroupLayout(pnlThongTin);
        pnlThongTin.setLayout(pnlThongTinLayout);
        pnlThongTinLayout.setHorizontalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sepForm)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtmadethi)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbomonhoc, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txttendethi)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 136, Short.MAX_VALUE)
                            .addComponent(txtsoluongcau))
                        .addGap(12, 12, 12)
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 142, Short.MAX_VALUE)
                            .addComponent(txtthoigianthi)))
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtsolanthi)
                    .addComponent(sepAction)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addComponent(btnthem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnsua, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnxoa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(18, 18, 18))
        );
        pnlThongTinLayout.setVerticalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel2)
                .addGap(8, 8, 8)
                .addComponent(sepForm, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(jLabel3)
                .addGap(4, 4, 4)
                .addComponent(txtmadethi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(jLabel4)
                .addGap(4, 4, 4)
                .addComponent(cbomonhoc, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(jLabel5)
                .addGap(4, 4, 4)
                .addComponent(txttendethi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7))
                .addGap(4, 4, 4)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtsoluongcau, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtthoigianthi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(jLabel9)
                .addGap(4, 4, 4)
                .addComponent(txtsolanthi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addComponent(sepAction, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnthem, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnsua, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnxoa, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(74, Short.MAX_VALUE))
        );

        pnlTimKiem.setBackground(new java.awt.Color(255, 255, 255));
        pnlTimKiem.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        lblTimKiemTitle.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTimKiemTitle.setForeground(new java.awt.Color(30, 58, 138));
        lblTimKiemTitle.setText("TÌM KIẾM ĐỀ THI");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(51, 65, 85));
        jLabel11.setText("Mã đề thi:");

        txttimmadethi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(51, 65, 85));
        jLabel12.setText("Tên đề thi:");

        txttimtendethi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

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

        javax.swing.GroupLayout pnlTimKiemLayout = new javax.swing.GroupLayout(pnlTimKiem);
        pnlTimKiem.setLayout(pnlTimKiemLayout);
        pnlTimKiemLayout.setHorizontalGroup(
            pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTimKiemLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTimKiemTitle)
                    .addGroup(pnlTimKiemLayout.createSequentialGroup()
                        .addComponent(jLabel11)
                        .addGap(8, 8, 8)
                        .addComponent(txttimmadethi, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(jLabel12)
                        .addGap(8, 8, 8)
                        .addComponent(txttimtendethi, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(btntimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnlammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18))
        );
        pnlTimKiemLayout.setVerticalGroup(
            pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTimKiemLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTimKiemTitle)
                .addGap(8, 8, 8)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txttimmadethi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(txttimtendethi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btntimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnlammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        pnlDanhSach.setBackground(new java.awt.Color(255, 255, 255));
        pnlDanhSach.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(30, 58, 138));
        jLabel10.setText("DANH SÁCH ĐỀ THI");

        lblHint.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHint.setForeground(new java.awt.Color(100, 116, 139));
        lblHint.setText("Nhấp chọn một dòng để hiển thị hoặc chỉnh sửa thông tin đề thi");

        tbldethi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tbldethi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã đề thi", "Tên môn", "Tên đề thi", "Số câu", "Thời gian thi", "Số lần thi", "Ngày tạo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbldethi.setRowHeight(30);
        tbldethi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbldethiMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tbldethi);

        javax.swing.GroupLayout pnlDanhSachLayout = new javax.swing.GroupLayout(pnlDanhSach);
        pnlDanhSach.setLayout(pnlDanhSachLayout);
        pnlDanhSachLayout.setHorizontalGroup(
            pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhSachLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(lblHint)
                    .addComponent(sepList)
                    .addComponent(jScrollPane1))
                .addGap(18, 18, 18))
        );
        pnlDanhSachLayout.setVerticalGroup(
            pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhSachLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel10)
                .addGap(2, 2, 2)
                .addComponent(lblHint)
                .addGap(8, 8, 8)
                .addComponent(sepList, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(pnlThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTimKiem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlDanhSach, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlThongTin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(pnlDanhSach, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void tbldethiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbldethiMouseClicked
        // TODO add your handling code here:
        int row = tbldethi.getSelectedRow();

    if (row >= 0) {
    txtmadethi.setText(model.getValueAt(row, 0).toString());
    cbomonhoc.setSelectedItem(model.getValueAt(row, 1).toString());
    txttendethi.setText(model.getValueAt(row, 2).toString());
    txtsoluongcau.setText(model.getValueAt(row, 3).toString());
    txtthoigianthi.setText(model.getValueAt(row, 4).toString());
    txtsolanthi.setText(model.getValueAt(row, 5).toString());
    }
    }//GEN-LAST:event_tbldethiMouseClicked

    private void btnthemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnthemActionPerformed
try {
    if (txttendethi.getText().trim().isEmpty()
            || txtsoluongcau.getText().trim().isEmpty()
            || txtthoigianthi.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui long nhap day du thong tin!");
        return;
    }
    int vitri = cbomonhoc.getSelectedIndex();
    if (vitri < 0) {
        JOptionPane.showMessageDialog(this, "Vui long chon mon hoc!");
        return;
    }
    String mamon = dsMaMon.get(vitri);
    String tende = txttendethi.getText().trim();
    int soluongcau = Integer.parseInt(txtsoluongcau.getText().trim());
    int thoigian = Integer.parseInt(txtthoigianthi.getText().trim());
    int solanthi = 1;
    if (!txtsolanthi.getText().trim().isEmpty()) {
        solanthi = Integer.parseInt(txtsolanthi.getText().trim());
    }
    String sql = "INSERT INTO DeThi (maMon, tenDe, thoiGianPhut, soLuongCau, soLanDuocThi) "
               + "VALUES (?, ?, ?, ?, ?)";
    PreparedStatement ps = conn.prepareStatement(sql);
    ps.setString(1, mamon);
    ps.setString(2, tende);
    ps.setInt(3, thoigian);
    ps.setInt(4, soluongcau);
    ps.setInt(5, solanthi);
    ps.executeUpdate();
    ps.close();
    JOptionPane.showMessageDialog(this, "Them de thi thanh cong!");
    // Tai lai bang
    loaddethi();
} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(this, "So cau, thoi gian va so lan thi phai la so nguyen!");
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Loi them de thi: " + e.getMessage());
}        // TODO add your handling code here:
    }//GEN-LAST:event_btnthemActionPerformed

    private void btnxoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnxoaActionPerformed
try {
    int row = tbldethi.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Vui long chon de thi can xoa!");
        return;
    }
    int madethi = Integer.parseInt(model.getValueAt(row, 0).toString());
    int chon = JOptionPane.showConfirmDialog(
            this,
            "Ban co chac chan muon xoa de thi nay?",
            "Xac nhan xoa",
            JOptionPane.YES_NO_OPTION
    );
    if (chon == JOptionPane.YES_OPTION) {
        String sql = "DELETE FROM DeThi WHERE maDeThi = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, madethi);
        ps.executeUpdate();
        ps.close();
        JOptionPane.showMessageDialog(this, "Xoa de thi thanh cong!");
        loaddethi();
    }
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Loi xoa de thi: " + e.getMessage());
}        // TODO add your handling code here:
    }//GEN-LAST:event_btnxoaActionPerformed

    private void btnsuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnsuaActionPerformed
try {
    if (txtmadethi.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui long chon de thi can sua!");
        return;
    }
    if (txttendethi.getText().trim().isEmpty()
            || txtsoluongcau.getText().trim().isEmpty()
            || txtthoigianthi.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui long nhap day du thong tin!");
        return;
    }
    int madethi = Integer.parseInt(txtmadethi.getText().trim());
    int vitri = cbomonhoc.getSelectedIndex();
    if (vitri < 0) {
        JOptionPane.showMessageDialog(this, "Vui long chon mon hoc!");
        return;
    }
    String mamon = dsMaMon.get(vitri);
    String tende = txttendethi.getText().trim();
    int soluongcau = Integer.parseInt(txtsoluongcau.getText().trim());
    int thoigian = Integer.parseInt(txtthoigianthi.getText().trim());
    int solanthi = 1;
    if (!txtsolanthi.getText().trim().isEmpty()) {
        solanthi = Integer.parseInt(txtsolanthi.getText().trim());
    }
    String sql = "UPDATE DeThi SET maMon = ?, tenDe = ?, "
               + "thoiGianPhut = ?, soLuongCau = ?, soLanDuocThi = ? "
               + "WHERE maDeThi = ?";
    PreparedStatement ps = conn.prepareStatement(sql);
    ps.setString(1, mamon);
    ps.setString(2, tende);
    ps.setInt(3, thoigian);
    ps.setInt(4, soluongcau);
    ps.setInt(5, solanthi);
    ps.setInt(6, madethi);
    ps.executeUpdate();
    ps.close();
    JOptionPane.showMessageDialog(this, "Cap nhat de thi thanh cong!");
    loaddethi();
} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(this, "Cac truong so phai la so nguyen!");
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Loi sua de thi: " + e.getMessage());
}        // TODO add your handling code here:
    }//GEN-LAST:event_btnsuaActionPerformed

    private void btnlammoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnlammoiActionPerformed
        txtmadethi.setText("");
        if (cbomonhoc.getItemCount() > 0) {
            cbomonhoc.setSelectedIndex(0);
        }
        txttendethi.setText("");
        txtsoluongcau.setText("");
        txtthoigianthi.setText("");
        txtsolanthi.setText("");
        txttimmadethi.setText("");
        txttimtendethi.setText("");
        tbldethi.clearSelection();
        if (conn != null) {
            loaddethi();
        }
    }//GEN-LAST:event_btnlammoiActionPerformed

    private void btntimkiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntimkiemActionPerformed
try {
    String madethi = txttimmadethi.getText().trim();
    String tende = txttimtendethi.getText().trim();
    String sql = "SELECT d.maDeThi, m.tenMon, d.tenDe, "
               + "d.soLuongCau, d.thoiGianPhut, "
               + "d.soLanDuocThi, d.ngayTao "
               + "FROM DeThi d "
               + "JOIN MonHoc m ON d.maMon = m.maMon "
               + "WHERE 1 = 1";
    if (!madethi.isEmpty()) {
        sql += " AND d.maDeThi = ?";
    }
    if (!tende.isEmpty()) {
        sql += " AND d.tenDe LIKE ?";
    }
    PreparedStatement ps = conn.prepareStatement(sql);
    int i = 1;
    if (!madethi.isEmpty()) {
        ps.setInt(i, Integer.parseInt(madethi));
        i++;
    }
    if (!tende.isEmpty()) {
        ps.setString(i, "%" + tende + "%");
    }
    ResultSet rs = ps.executeQuery();
    model.setRowCount(0);
    while (rs.next()) {
        model.addRow(new Object[]{
            rs.getInt("maDeThi"),
            rs.getString("tenMon"),
            rs.getString("tenDe"),
            rs.getInt("soLuongCau"),
            rs.getInt("thoiGianPhut"),
            rs.getInt("soLanDuocThi"),
            rs.getTimestamp("ngayTao")
        });
    }
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Khong tim thay de thi!");
    }
    rs.close();
    ps.close();
} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(this, "Ma de thi phai la so nguyen!");
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Loi tim kiem: " + e.getMessage());
}        // TODO add your handling code here:
    }//GEN-LAST:event_btntimkiemActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmQuanlydethi().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnlammoi;
    private javax.swing.JButton btnsua;
    private javax.swing.JButton btnthem;
    private javax.swing.JButton btntimkiem;
    private javax.swing.JButton btnxoa;
    private javax.swing.JComboBox<String> cbomonhoc;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblSubTitle;
    private javax.swing.JLabel lblTimKiemTitle;
    private javax.swing.JPanel pnlDanhSach;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JPanel pnlTimKiem;
    private javax.swing.JSeparator sepAction;
    private javax.swing.JSeparator sepForm;
    private javax.swing.JSeparator sepList;
    private javax.swing.JTable tbldethi;
    private javax.swing.JTextField txtmadethi;
    private javax.swing.JTextField txtsolanthi;
    private javax.swing.JTextField txtsoluongcau;
    private javax.swing.JTextField txttendethi;
    private javax.swing.JTextField txtthoigianthi;
    private javax.swing.JTextField txttimmadethi;
    private javax.swing.JTextField txttimtendethi;
    // End of variables declaration//GEN-END:variables
}
