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
public class Frmnganhangcauhoi extends javax.swing.JFrame {
    Connection conn;
DefaultTableModel modelDeThi;
DefaultTableModel modelCauHoi;
ArrayList<String> dsMaMon = new ArrayList<>();
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Frmnganhangcauhoi.class.getName());

    /**
     * Creates new form Frmnganhangcauhoi
     */
    private void ketnoi() {
    try {
        String url = "jdbc:mysql://localhost:3306/Hethongthitracnghiem";
        String user = "root";
        String password = "";
        conn = DriverManager.getConnection(url, user, password);
        System.out.println("Ket noi database thanh cong!");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Loi ket noi database: " + e.getMessage());
    }
}
    private void taobang() {
    modelDeThi = new DefaultTableModel() {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};
    modelDeThi.addColumn("Mã đề thi");
    modelDeThi.addColumn("Tên đề thi");
    modelDeThi.addColumn("Mã môn");
    modelDeThi.addColumn("Tên môn");
    tbldethi.setModel(modelDeThi);
    modelCauHoi = new DefaultTableModel() {
        @Override
        public Class getColumnClass(int columnIndex) {
            if (columnIndex == 0) {
                return Boolean.class;
            }
            return String.class;
        }
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 0;
        }
    };
    modelCauHoi.addColumn("Chọn");
    modelCauHoi.addColumn("Mã câu hỏi");
    modelCauHoi.addColumn("Mã môn");
    modelCauHoi.addColumn("Nội dung câu hỏi");
    tblcauhoi.setModel(modelCauHoi);
}
    private void loadmonhoc() {
        try {
            String sql = "SELECT maMon, tenMon FROM MonHoc";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            cbomonhoc.removeAllItems();
            dsMaMon.clear();
            while (rs.next()) {
                String mamon = rs.getString("maMon");
                String tenmon = rs.getString("tenMon");
                dsMaMon.add(mamon);
                cbomonhoc.addItem(mamon + " - " + tenmon);
            }
            rs.close();
            st.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Loi tai mon hoc: " + e.getMessage());
        }
    }
    private void loaddethi() {
    try {
        String sql = "SELECT d.maDeThi, d.tenDe, d.maMon, m.tenMon "
                   + "FROM DeThi d "
                   + "JOIN MonHoc m ON d.maMon = m.maMon";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);
        modelDeThi.setRowCount(0);
        while (rs.next()) {
            modelDeThi.addRow(new Object[]{
                rs.getInt("maDeThi"),
                rs.getString("tenDe"),
                rs.getString("maMon"),
                rs.getString("tenMon")
            });
        }
        rs.close();
        st.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Loi tai danh sach de thi: " + e.getMessage());
    }
}
  private void loadcauhoi() {
    try {
        if (tblcauhoi.isEditing()) {
            tblcauhoi.getCellEditor().cancelCellEditing();
        }
        modelCauHoi.setRowCount(0);
        int row = tbldethi.getSelectedRow();
        if (row < 0 || madethidangchon == -1) {
            return;
        }
        String mamon = modelDeThi.getValueAt(row, 2).toString();
        String sql = "SELECT c.maCauHoi, c.maMon, c.noiDung, "
                + "CASE WHEN ct.maCauHoi IS NOT NULL "
                + "THEN TRUE ELSE FALSE END AS daChon "
                + "FROM CauHoi c "
                + "LEFT JOIN ChiTietDeThi ct "
                + "ON c.maCauHoi = ct.maCauHoi "
                + "AND ct.maDeThi = ? "
                + "WHERE c.maMon = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, madethidangchon);
        ps.setString(2, mamon);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            modelCauHoi.addRow(new Object[]{
                rs.getBoolean("daChon"),
                rs.getInt("maCauHoi"),
                rs.getString("maMon"),
                rs.getString("noiDung")
            });
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "loi tai cau hoi: " + e.getMessage());
    }
}
    private void locdethi() {
    try {
        if (tblcauhoi.isEditing()) {
    tblcauhoi.getCellEditor().cancelCellEditing();
}
        int vitri = cbomonhoc.getSelectedIndex();
        if (vitri < 0) {
            return;
        }
        String mamon = dsMaMon.get(vitri);
            madethidangchon = -1;
            modelCauHoi.setRowCount(0);
        String sql = "SELECT d.maDeThi, d.tenDe, d.maMon, m.tenMon "
                   + "FROM DeThi d "
                   + "JOIN MonHoc m ON d.maMon = m.maMon "
                   + "WHERE d.maMon = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, mamon);
        ResultSet rs = ps.executeQuery();
        modelDeThi.setRowCount(0);
        while (rs.next()) {
            modelDeThi.addRow(new Object[]{
                rs.getInt("maDeThi"),
                rs.getString("tenDe"),
                rs.getString("maMon"),
                rs.getString("tenMon")
            });
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Loi loc de thi: " + e.getMessage());
    }
}

    private void dinhDangGiaoDien() {
        getContentPane().setBackground(new Color(241, 245, 249));
        setMinimumSize(new Dimension(1020, 600));

        dinhDangNut3D(btnlammoi);
        dinhDangNut3D(btnthem);

        sepDeThi.setForeground(new Color(226, 232, 240));
        sepCauHoi.setForeground(new Color(226, 232, 240));

        jScrollPane1.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        jScrollPane1.getViewport().setBackground(Color.WHITE);
        jScrollPane2.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        jScrollPane2.getViewport().setBackground(Color.WHITE);

        tuyChinhBang();
        pack();
        setLocationRelativeTo(null);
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
        tuyChinhStyleBang(tbldethi, new int[]{0, 2}, new int[]{75, 175, 80, 120}, false);
        tuyChinhStyleBang(tblcauhoi, new int[]{1, 2}, new int[]{52, 82, 78, 300}, true);
    }

    private void tuyChinhStyleBang(JTable table, int[] centerCols, int[] widths, boolean keepCheckboxFirstCol) {
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(new Color(15, 23, 42));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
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
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(false);
                lbl.setForeground(new Color(30, 41, 59));
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                boolean isCenter = (keepCheckboxFirstCol && column == 0) || laCotCanGiua(centerCols, column);
                lbl.setHorizontalAlignment(isCenter ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createBevelBorder(BevelBorder.RAISED, Color.WHITE, new Color(148, 163, 184)),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    lbl.setForeground(new Color(30, 41, 59));
                }
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                lbl.setHorizontalAlignment(laCotCanGiua(centerCols, column)
                        ? SwingConstants.CENTER : SwingConstants.LEFT);
                ((JComponent) lbl).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        };

        int startCol = keepCheckboxFirstCol ? 1 : 0;
        for (int c = startCol; c < table.getColumnCount(); c++) {
            table.getColumnModel().getColumn(c).setCellRenderer(cellRenderer);
        }
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private boolean laCotCanGiua(int[] arr, int value) {
        for (int item : arr) {
            if (item == value) {
                return true;
            }
        }
        return false;
    }

    int madethidangchon = -1;
    
    public Frmnganhangcauhoi() {
        initComponents();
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
        pnlToolbar = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbomonhoc = new javax.swing.JComboBox<>();
        btnlammoi = new javax.swing.JButton();
        btnthem = new javax.swing.JButton();
        pnlDeThi = new javax.swing.JPanel();
        lblDeThiTitle = new javax.swing.JLabel();
        lblDeThiHint = new javax.swing.JLabel();
        sepDeThi = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbldethi = new javax.swing.JTable();
        pnlCauHoi = new javax.swing.JPanel();
        lblCauHoiTitle = new javax.swing.JLabel();
        lblCauHoiHint = new javax.swing.JLabel();
        sepCauHoi = new javax.swing.JSeparator();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblcauhoi = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Ngân hàng câu hỏi");
        setBackground(new java.awt.Color(241, 245, 249));

        pnlHeader.setBackground(new java.awt.Color(30, 58, 138));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("NGÂN HÀNG CÂU HỎI");

        lblSubTitle.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSubTitle.setForeground(new java.awt.Color(219, 234, 254));
        lblSubTitle.setText("Lọc đề thi theo môn học và tích chọn câu hỏi để gán vào đề thi");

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

        pnlToolbar.setBackground(new java.awt.Color(255, 255, 255));
        pnlToolbar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 65, 85));
        jLabel2.setText("Môn học:");

        cbomonhoc.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cbomonhoc.addActionListener(this::cbomonhocActionPerformed);

        btnlammoi.setBackground(new java.awt.Color(226, 232, 240));
        btnlammoi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnlammoi.setForeground(new java.awt.Color(30, 41, 59));
        btnlammoi.setText("Làm mới");
        btnlammoi.addActionListener(this::btnlammoiActionPerformed);

        btnthem.setBackground(new java.awt.Color(226, 232, 240));
        btnthem.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnthem.setForeground(new java.awt.Color(30, 41, 59));
        btnthem.setText("Lưu câu hỏi vào đề");
        btnthem.addActionListener(this::btnthemActionPerformed);

        javax.swing.GroupLayout pnlToolbarLayout = new javax.swing.GroupLayout(pnlToolbar);
        pnlToolbar.setLayout(pnlToolbarLayout);
        pnlToolbarLayout.setHorizontalGroup(
            pnlToolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlToolbarLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(10, 10, 10)
                .addComponent(cbomonhoc, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnlammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnthem, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
        pnlToolbarLayout.setVerticalGroup(
            pnlToolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlToolbarLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlToolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cbomonhoc, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnlammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnthem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        pnlDeThi.setBackground(new java.awt.Color(255, 255, 255));
        pnlDeThi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        lblDeThiTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDeThiTitle.setForeground(new java.awt.Color(30, 58, 138));
        lblDeThiTitle.setText("1. DANH SÁCH ĐỀ THI");

        lblDeThiHint.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblDeThiHint.setForeground(new java.awt.Color(100, 116, 139));
        lblDeThiHint.setText("Nhấp chọn một đề thi để xem danh sách câu hỏi tương ứng");

        tbldethi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tbldethi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã đề thi", "Tên đề thi", "Mã môn", "Tên môn"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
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

        javax.swing.GroupLayout pnlDeThiLayout = new javax.swing.GroupLayout(pnlDeThi);
        pnlDeThi.setLayout(pnlDeThiLayout);
        pnlDeThiLayout.setHorizontalGroup(
            pnlDeThiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDeThiLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlDeThiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDeThiTitle)
                    .addComponent(lblDeThiHint)
                    .addComponent(sepDeThi)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 448, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlDeThiLayout.setVerticalGroup(
            pnlDeThiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDeThiLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblDeThiTitle)
                .addGap(2, 2, 2)
                .addComponent(lblDeThiHint)
                .addGap(8, 8, 8)
                .addComponent(sepDeThi, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pnlCauHoi.setBackground(new java.awt.Color(255, 255, 255));
        pnlCauHoi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));

        lblCauHoiTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCauHoiTitle.setForeground(new java.awt.Color(30, 58, 138));
        lblCauHoiTitle.setText("2. DANH SÁCH CÂU HỎI THEO MÔN");

        lblCauHoiHint.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblCauHoiHint.setForeground(new java.awt.Color(100, 116, 139));
        lblCauHoiHint.setText("Tích chọn câu hỏi rồi nhấn \"Lưu câu hỏi vào đề\" để cập nhật");

        tblcauhoi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblcauhoi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Chọn", "Mã câu hỏi", "Mã môn", "Nội dung câu hỏi"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                true, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblcauhoi.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        tblcauhoi.setRowHeight(30);
        jScrollPane2.setViewportView(tblcauhoi);

        javax.swing.GroupLayout pnlCauHoiLayout = new javax.swing.GroupLayout(pnlCauHoi);
        pnlCauHoi.setLayout(pnlCauHoiLayout);
        pnlCauHoiLayout.setHorizontalGroup(
            pnlCauHoiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCauHoiLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlCauHoiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCauHoiTitle)
                    .addComponent(lblCauHoiHint)
                    .addComponent(sepCauHoi)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 524, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlCauHoiLayout.setVerticalGroup(
            pnlCauHoiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCauHoiLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblCauHoiTitle)
                .addGap(2, 2, 2)
                .addComponent(lblCauHoiHint)
                .addGap(8, 8, 8)
                .addComponent(sepCauHoi, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlToolbar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlDeThi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(pnlCauHoi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(pnlToolbar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlDeThi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCauHoi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void cbomonhocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbomonhocActionPerformed
        locdethi();        // TODO add your handling code here:
    }//GEN-LAST:event_cbomonhocActionPerformed

    private void tbldethiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbldethiMouseClicked
   int row = tbldethi.getSelectedRow();
    if (row < 0) {
        return;
    }
    madethidangchon = Integer.parseInt(
            modelDeThi.getValueAt(row, 0).toString());
    loadcauhoi(); // TODO add your handling code here:
    }//GEN-LAST:event_tbldethiMouseClicked

    private void btnthemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnthemActionPerformed

if (madethidangchon == -1) {
    JOptionPane.showMessageDialog(this,
            "Vui long chon de thi truoc!");
    return;
}
if (tblcauhoi.isEditing()) {
    tblcauhoi.getCellEditor().stopCellEditing();
}
try {
    String sql = "SELECT soLuongCau FROM DeThi WHERE maDeThi = ?";
    PreparedStatement ps = conn.prepareStatement(sql);
    ps.setInt(1, madethidangchon);
    ResultSet rs = ps.executeQuery();
    if (!rs.next()) {
        JOptionPane.showMessageDialog(this, "Khong tim thay de thi!");
        rs.close();
        ps.close();
        return;
    }
    int soLuongToiDa = rs.getInt("soLuongCau");
    rs.close();
    ps.close();
    int soLuongDaChon = 0;
    for (int i = 0; i < modelCauHoi.getRowCount(); i++) {
        Boolean chon = (Boolean) modelCauHoi.getValueAt(i, 0);
        if (Boolean.TRUE.equals(chon)) {
            soLuongDaChon++;
        }
    }
    if (soLuongDaChon > soLuongToiDa) {
        JOptionPane.showMessageDialog(this,
                "De thi chi duoc toi da " + soLuongToiDa
                + " cau hoi!\nBan dang chon " + soLuongDaChon + " cau.");
        return;
    }
    conn.setAutoCommit(false);
    String sqlThem = "INSERT IGNORE INTO ChiTietDeThi "
                   + "(maDeThi, maCauHoi) VALUES (?, ?)";
    String sqlXoa = "DELETE FROM ChiTietDeThi "
                  + "WHERE maDeThi = ? AND maCauHoi = ?";
    PreparedStatement psThem = conn.prepareStatement(sqlThem);
    PreparedStatement psXoa = conn.prepareStatement(sqlXoa);
    for (int i = 0; i < modelCauHoi.getRowCount(); i++) {
        int maCauHoi = Integer.parseInt(
                modelCauHoi.getValueAt(i, 1).toString());
        Boolean chon = (Boolean) modelCauHoi.getValueAt(i, 0);
        if (Boolean.TRUE.equals(chon)) {
            psThem.setInt(1, madethidangchon);
            psThem.setInt(2, maCauHoi);
            psThem.executeUpdate();
        } else {
            psXoa.setInt(1, madethidangchon);
            psXoa.setInt(2, maCauHoi);
            psXoa.executeUpdate();
        }
    }
    conn.commit();
    psThem.close();
    psXoa.close();
    conn.setAutoCommit(true);
    JOptionPane.showMessageDialog(this,
            "Cap nhat cau hoi vao de thi thanh cong!");
    loadcauhoi();
} catch (Exception e) {
    try {
        conn.rollback();
        conn.setAutoCommit(true);
    } catch (Exception ex) {
        ex.printStackTrace();
    }
    JOptionPane.showMessageDialog(this,
            "Loi cap nhat cau hoi: " + e.getMessage());
}
        // TODO add your handling code here:
    }//GEN-LAST:event_btnthemActionPerformed

    private void btnlammoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnlammoiActionPerformed
if (tblcauhoi.isEditing()) {
        tblcauhoi.getCellEditor().cancelCellEditing();
    }
    int maDeCu = madethidangchon;
    cbomonhoc.setSelectedIndex(-1);
    madethidangchon = -1;
    modelCauHoi.setRowCount(0);
    loaddethi();
    for (int i = 0; i < modelDeThi.getRowCount(); i++) {
        int maDe = Integer.parseInt(
                modelDeThi.getValueAt(i, 0).toString());
        if (maDe == maDeCu) {
            tbldethi.setRowSelectionInterval(i, i);
            madethidangchon = maDe;
            loadcauhoi();
            break;
        }
    }// TODO add your handling code here:
    }//GEN-LAST:event_btnlammoiActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Frmnganhangcauhoi().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnlammoi;
    private javax.swing.JButton btnthem;
    private javax.swing.JComboBox<String> cbomonhoc;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblCauHoiHint;
    private javax.swing.JLabel lblCauHoiTitle;
    private javax.swing.JLabel lblDeThiHint;
    private javax.swing.JLabel lblDeThiTitle;
    private javax.swing.JLabel lblSubTitle;
    private javax.swing.JPanel pnlCauHoi;
    private javax.swing.JPanel pnlDeThi;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JSeparator sepCauHoi;
    private javax.swing.JSeparator sepDeThi;
    private javax.swing.JTable tblcauhoi;
    private javax.swing.JTable tbldethi;
    // End of variables declaration//GEN-END:variables
}
