/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import DAO.ConnectionDB;
import com.raven.model.StatusType;
import com.raven.swing.ScrollBar;
import java.awt.Color;
import java.awt.Image;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author trung
 */
public class Tab7 extends javax.swing.JFrame {

    String pathImage = null, nameImage = null;
    int index = 1;
    DefaultTableModel tblModel;
    ConnectionDB connectionDB = new ConnectionDB();

    /**
     * Creates new form Tab1
     */
    public Tab7() {
        initComponents();
        setLocationRelativeTo(null);
        fillTableKhuyenMai();
        spTable.setVerticalScrollBar(new ScrollBar());
        spTable.getVerticalScrollBar().setBackground(Color.WHITE);
        spTable.getViewport().setBackground(Color.WHITE);
        spTable1.setVerticalScrollBar(new ScrollBar());
        spTable1.getVerticalScrollBar().setBackground(Color.WHITE);
        spTable1.getViewport().setBackground(Color.WHITE);
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        spTable.setCorner(JScrollPane.UPPER_RIGHT_CORNER, p);
        spTable1.setCorner(JScrollPane.UPPER_RIGHT_CORNER, p);
    }

    private void fillTableSanPham() {
        tblModel = (DefaultTableModel) tableSanPham.getModel();
        tblModel.setRowCount(0); // Xoá dữ liệu cũ

        String sql = "SELECT ma, ten, code, hang, gia, size, so_luong, tinh_trang FROM SANPHAM";

        try (Connection con = connectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String ma = rs.getString("ma");
                String ten = rs.getString("ten");
                String code = rs.getString("code");
                String hang = rs.getString("hang");
                double gia = rs.getDouble("gia");
                String size = rs.getString("size");
                int soLuong = rs.getInt("so_luong");
                boolean tinhTrang = rs.getBoolean("tinh_trang");

                // Hiển thị trạng thái dễ hiểu hơn
                String trangThai = tinhTrang ? "Còn hàng" : "Hết hàng";

                tblModel.addRow(new Object[]{ma, ten, code, hang, gia, size, soLuong, trangThai});
            }

            tableSanPham.setModel(tblModel); // Cập nhật bảng

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu sản phẩm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillTableKhuyenMai() {
        DefaultTableModel tblModel = (DefaultTableModel) tableKhuyenMai.getModel();
        tblModel.setRowCount(0);

        String sql = "SELECT km.ma_khuyen_mai, km.ten, km.ngay_bat_dau, km.ngay_ket_thuc, "
                + "sp.ten AS ten_san_pham, km.giam_gia, km.trang_thai "
                + "FROM KHUYENMAI km "
                + "JOIN KHUYENMAI_SANPHAM kmsp ON km.ma_khuyen_mai = kmsp.ma_khuyen_mai "
                + "JOIN SANPHAM sp ON kmsp.san_pham_ma = sp.ma";

        try (Connection con = connectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String maKM = rs.getString("ma_khuyen_mai");
                String tenKM = rs.getString("ten");
                Date ngayBD = rs.getDate("ngay_bat_dau");
                Date ngayKT = rs.getDate("ngay_ket_thuc");
                String tenSP = rs.getString("ten_san_pham");
                float giamGia = rs.getFloat("giam_gia");
                boolean trangThai = rs.getBoolean("trang_thai");

                tblModel.addRow(new Object[]{
                    maKM,
                    tenKM,
                    ngayBD,
                    ngayKT,
                    tenSP,
                    giamGia + "%",
                    trangThai ? "Đang áp dụng" : "Ngừng áp dụng"
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi load khuyến mãi!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selectSanPham() {
        int index = tableSanPham.getSelectedRow();

        if (index >= 0) {
            // Lấy thông tin sản phẩm
            String maSP = tableSanPham.getValueAt(index, 0).toString();
            String tenSP = tableSanPham.getValueAt(index, 1).toString();
            double giaSP = Double.parseDouble(tableSanPham.getValueAt(index, 4).toString());

            // Chuyển sang tab khuyến mãi
            jTabbedPane1.setSelectedIndex(2);

            // Gán dữ liệu sang tab Update Promotion
            txtSanPhamKM.setText(tenSP);
            txtMaSP_KhuyenMai.setText(maSP);
            txtGiaGoc.setText(String.valueOf(giaSP));

            // Reset form khuyến mãi
            txtMaKhuyenMai.setText("");
            txtTenKhuyenMai.setText("");
            txtGiamGia.setText("");

            // Nếu date là JTextField
            dateNgayBD.setText("dd-MM-yyyy");
            dateNgayKT.setText("dd-MM-yyyy");

            rdoDangHoatDong.setSelected(true);
        }
    }

    private void saveKhuyenMai() {
        String maKM = txtMaKhuyenMai.getText().trim();
        String tenKM = txtTenKhuyenMai.getText().trim();
        String maSP = txtMaSP_KhuyenMai.getText().trim();
        String giamGiaStr = txtGiamGia.getText().trim();
        String ngayBD = dateNgayBD.getText().trim(); // dd-MM-yyyy
        String ngayKT = dateNgayKT.getText().trim(); // dd-MM-yyyy
        boolean dangHoatDong = rdoDangHoatDong.isSelected();

        if (maKM.isEmpty() || tenKM.isEmpty() || giamGiaStr.isEmpty()
                || ngayBD.isEmpty() || ngayKT.isEmpty() || maSP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        try {
            float giamGia = Float.parseFloat(giamGiaStr);
            if (giamGia < 0 || giamGia > 100) {
                JOptionPane.showMessageDialog(this, "Giảm giá phải từ 0 đến 100%");
                return;
            }

            // Định dạng ngày
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            sdf.setLenient(false);
            java.util.Date utilNgayBD = sdf.parse(ngayBD);
            java.util.Date utilNgayKT = sdf.parse(ngayKT);

            if (utilNgayBD.after(utilNgayKT)) {
                JOptionPane.showMessageDialog(this, "Ngày bắt đầu phải trước ngày kết thúc!");
                return;
            }

            java.sql.Date sqlNgayBD = new java.sql.Date(utilNgayBD.getTime());
            java.sql.Date sqlNgayKT = new java.sql.Date(utilNgayKT.getTime());

            try (Connection con = connectionDB.getConnection()) {
                con.setAutoCommit(false);

                // Kiểm tra mã khuyến mãi đã tồn tại chưa
                String checkMa = "SELECT COUNT(*) FROM KHUYENMAI WHERE ma_khuyen_mai = ?";
                try (PreparedStatement ps = con.prepareStatement(checkMa)) {
                    ps.setString(1, maKM);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "Mã khuyến mãi đã tồn tại!");
                        con.rollback();
                        return;
                    }
                }

                // Kiểm tra sản phẩm đã có khuyến mãi chưa
                String checkSP = "SELECT COUNT(*) FROM KHUYENMAI_SANPHAM WHERE san_pham_ma = ?";
                try (PreparedStatement ps = con.prepareStatement(checkSP)) {
                    ps.setString(1, maSP);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "Sản phẩm này đã có khuyến mãi!");
                        con.rollback();
                        return;
                    }
                }

                // Insert khuyến mãi
                String insertKM = "INSERT INTO KHUYENMAI (ma_khuyen_mai, ten, ngay_bat_dau, ngay_ket_thuc, giam_gia, trang_thai) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(insertKM)) {
                    ps.setString(1, maKM);
                    ps.setString(2, tenKM);
                    ps.setDate(3, sqlNgayBD);
                    ps.setDate(4, sqlNgayKT);
                    ps.setFloat(5, giamGia);
                    ps.setBoolean(6, dangHoatDong);
                    ps.executeUpdate();
                }

                // Liên kết sản phẩm với khuyến mãi
                String insertSP = "INSERT INTO KHUYENMAI_SANPHAM (ma_khuyen_mai, san_pham_ma) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(insertSP)) {
                    ps.setString(1, maKM);
                    ps.setString(2, maSP);
                    ps.executeUpdate();
                }

                // Cập nhật giá nếu đang hoạt động
                if (dangHoatDong) {
                    String updateGia = "UPDATE SANPHAM SET gia = ROUND(gia * (1 - ? / 100.0), 0) WHERE ma = ?";
                    try (PreparedStatement ps = con.prepareStatement(updateGia)) {
                        ps.setFloat(1, giamGia);
                        ps.setString(2, maSP);
                        ps.executeUpdate();
                    }
                }

                con.commit();
                JOptionPane.showMessageDialog(this, "Thêm khuyến mãi thành công!");
                fillTableKhuyenMai();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi lưu khuyến mãi!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Định dạng dữ liệu không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selectedKhuyenMai() {
        int row = tableKhuyenMai.getSelectedRow();
        if (row >= 0) {
            // Chuyển sang tab Update Promotion
            jTabbedPane1.setSelectedIndex(3);

            // Lấy dữ liệu từ bảng
            String maKM = tableKhuyenMai.getValueAt(row, 0).toString();
            String tenKM = tableKhuyenMai.getValueAt(row, 1).toString();
            String ngayBD = tableKhuyenMai.getValueAt(row, 2).toString(); // dd-MM-yyyy
            String ngayKT = tableKhuyenMai.getValueAt(row, 3).toString();
            String tenSP = tableKhuyenMai.getValueAt(row, 4).toString();
            String giamGiaStr = tableKhuyenMai.getValueAt(row, 5).toString(); // vd: "15.0%"
            String trangThai = tableKhuyenMai.getValueAt(row, 6).toString();

            // Gán cơ bản
            txtMaKhuyenMai1.setText(maKM);
            txtTenKhuyenMai1.setText(tenKM);
            dateNgayBD1.setText(ngayBD);
            dateNgayKT1.setText(ngayKT);
            txtSanPhamKM1.setText(tenSP);
            txtGiamGia1.setText(giamGiaStr.replace("%", ""));

            if (trangThai.equalsIgnoreCase("Đang áp dụng")) {
                rdoDangHoatDong1.setSelected(true);
            } else {
                rdoNgungHoatDong1.setSelected(true);
            }

            // ======= Truy vấn mã sản phẩm & giá gốc =======
            String sql = "SELECT sp.ma, sp.gia "
                    + "FROM SANPHAM sp "
                    + "JOIN KHUYENMAI_SANPHAM kmsp ON sp.ma = kmsp.san_pham_ma "
                    + "WHERE kmsp.ma_khuyen_mai = ?";

            try (Connection con = connectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, maKM);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String maSP = rs.getString("ma");
                        double giaGoc = rs.getDouble("gia");

                        txtMaSP_KhuyenMai1.setText(maSP);
                        txtGiaGoc1.setText(String.valueOf(giaGoc));
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi load mã sản phẩm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateKhuyenMai1() {
        String maKM = txtMaKhuyenMai1.getText().trim();
        String tenKM = txtTenKhuyenMai1.getText().trim();
        String ngayBD = dateNgayBD1.getText().trim();
        String ngayKT = dateNgayKT1.getText().trim();
        String maSP = txtMaSP_KhuyenMai1.getText().trim();
        String tenSP = txtSanPhamKM1.getText().trim();
        String giamGiaStr = txtGiamGia1.getText().trim();
        String giaGocStr = txtGiaGoc1.getText().trim();
        boolean dangHoatDong = rdoDangHoatDong1.isSelected();

        if (maKM.isEmpty() || tenKM.isEmpty() || ngayBD.isEmpty() || ngayKT.isEmpty()
                || giamGiaStr.isEmpty() || maSP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!");
            return;
        }

        try {
            float giamGia = Float.parseFloat(giamGiaStr);
            double giaGoc = Double.parseDouble(giaGocStr);

            try (Connection con = connectionDB.getConnection()) {
                con.setAutoCommit(false);

                // 1. Cập nhật bảng KHUYENMAI
                String sqlUpdateKM = "UPDATE KHUYENMAI SET ten = ?, ngay_bat_dau = ?, ngay_ket_thuc = ?, giam_gia = ?, trang_thai = ? WHERE ma_khuyen_mai = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlUpdateKM)) {
                    ps.setString(1, tenKM);
                    ps.setString(2, ngayBD);
                    ps.setString(3, ngayKT);
                    ps.setFloat(4, giamGia);
                    ps.setBoolean(5, dangHoatDong);
                    ps.setString(6, maKM);
                    ps.executeUpdate();
                }

                if (dangHoatDong) {
                    // 2.1 Đảm bảo đã có liên kết trong KHUYENMAI_SANPHAM
                    String sqlCheck = "SELECT COUNT(*) FROM KHUYENMAI_SANPHAM WHERE ma_khuyen_mai = ? AND san_pham_ma = ?";
                    try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                        psCheck.setString(1, maKM);
                        psCheck.setString(2, maSP);
                        try (ResultSet rs = psCheck.executeQuery()) {
                            if (rs.next() && rs.getInt(1) == 0) {
                                String sqlInsertKMSP = "INSERT INTO KHUYENMAI_SANPHAM (ma_khuyen_mai, san_pham_ma) VALUES (?, ?)";
                                try (PreparedStatement psInsert = con.prepareStatement(sqlInsertKMSP)) {
                                    psInsert.setString(1, maKM);
                                    psInsert.setString(2, maSP);
                                    psInsert.executeUpdate();
                                }
                            }
                        }
                    }

                    // 2.2 Cập nhật giá sản phẩm theo khuyến mãi
                    double giaSauGiam = giaGoc * (1 - giamGia / 100);
                    String sqlUpdateGia = "UPDATE SANPHAM SET gia = ? WHERE ma = ?";
                    try (PreparedStatement ps = con.prepareStatement(sqlUpdateGia)) {
                        ps.setDouble(1, giaSauGiam);
                        ps.setString(2, maSP);
                        ps.executeUpdate();
                    }

                } else {
                    // Ngừng áp dụng → Xóa khuyến mãi SP và trả giá về giá gốc
                    String sqlDeleteKMSP = "DELETE FROM KHUYENMAI_SANPHAM WHERE ma_khuyen_mai = ? AND san_pham_ma = ?";
                    try (PreparedStatement ps = con.prepareStatement(sqlDeleteKMSP)) {
                        ps.setString(1, maKM);
                        ps.setString(2, maSP);
                        ps.executeUpdate();
                    }

                    String sqlRestoreGia = "UPDATE SANPHAM SET gia = ? WHERE ma = ?";
                    try (PreparedStatement ps = con.prepareStatement(sqlRestoreGia)) {
                        ps.setDouble(1, giaGoc);
                        ps.setString(2, maSP);
                        ps.executeUpdate();
                    }
                }

                con.commit();
                JOptionPane.showMessageDialog(this, "Cập nhật khuyến mãi thành công!");
                fillTableKhuyenMai();

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật khuyến mãi!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giảm giá hoặc giá gốc không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteKhuyenMai() {
        String maKM = txtMaKhuyenMai1.getText().trim();
        String maSP = txtMaSP_KhuyenMai1.getText().trim();
        String giaGocStr = txtGiaGoc1.getText().trim();

        if (maKM.isEmpty() || maSP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khuyến mãi để xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa khuyến mãi này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            double giaGoc = Double.parseDouble(giaGocStr);

            try (Connection con = connectionDB.getConnection()) {
                con.setAutoCommit(false);

                String sqlDeleteKM = "DELETE FROM KHUYENMAI WHERE ma_khuyen_mai = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlDeleteKM)) {
                    ps.setString(1, maKM);
                    ps.executeUpdate();
                }

                String sqlRestoreGia = "UPDATE SANPHAM SET gia = ? WHERE ma = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlRestoreGia)) {
                    ps.setDouble(1, giaGoc);
                    ps.setString(2, maSP);
                    ps.executeUpdate();
                }

                con.commit();
                JOptionPane.showMessageDialog(this, "Xóa khuyến mãi thành công!");
                fillTableKhuyenMai();

                txtMaKhuyenMai1.setText("");
                txtTenKhuyenMai1.setText("");
                dateNgayBD1.setText("");
                dateNgayKT1.setText("");
                txtGiamGia1.setText("");
                txtMaSP_KhuyenMai1.setText("");
                txtSanPhamKM1.setText("");
                txtGiaGoc1.setText("");

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa khuyến mãi!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá gốc không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel49 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        myPanel1 = new Test.MyPanel();
        jLabel15 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel14 = new javax.swing.JPanel();
        panelBorder1 = new com.raven.swing.PanelBorder();
        jLabel33 = new javax.swing.JLabel();
        spTable = new javax.swing.JScrollPane();
        tableKhuyenMai = new com.raven.swing.Table();
        myPanelPush7 = new Test.MyPanelPush();
        jLabel36 = new javax.swing.JLabel();
        myPanelPush5 = new Test.MyPanelPush();
        jLabel24 = new javax.swing.JLabel();
        myPanel4 = new Test.MyPanel();
        jLabel38 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jPanel15 = new javax.swing.JPanel();
        panelBorder7 = new com.raven.swing.PanelBorder();
        jLabel85 = new javax.swing.JLabel();
        spTable1 = new javax.swing.JScrollPane();
        tableSanPham = new com.raven.swing.Table();
        jLabel18 = new javax.swing.JLabel();
        myPanel5 = new Test.MyPanel();
        jLabel39 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jPanel16 = new javax.swing.JPanel();
        btnSave1 = new Test.MyPanelPush1();
        jLabel70 = new javax.swing.JLabel();
        btnCancel = new Test.MyPanelPush1();
        jLabel69 = new javax.swing.JLabel();
        jLabel63 = new javax.swing.JLabel();
        myPanel18 = new Test.MyPanel();
        dateNgayBD = new javax.swing.JTextField();
        myPanel6 = new Test.MyPanel();
        txtSanPhamKM = new javax.swing.JTextField();
        myPanel13 = new Test.MyPanel();
        txtGiaGoc = new javax.swing.JTextField();
        jLabel57 = new javax.swing.JLabel();
        jLabel64 = new javax.swing.JLabel();
        myPanel12 = new Test.MyPanel();
        txtMaSP_KhuyenMai = new javax.swing.JTextField();
        jLabel58 = new javax.swing.JLabel();
        myPanel14 = new Test.MyPanel();
        dateNgayKT = new javax.swing.JTextField();
        jLabel42 = new javax.swing.JLabel();
        jLabel61 = new javax.swing.JLabel();
        jLabel66 = new javax.swing.JLabel();
        myPanel19 = new Test.MyPanel();
        txtGiamGia = new javax.swing.JTextField();
        jLabel67 = new javax.swing.JLabel();
        myPanel20 = new Test.MyPanel();
        txtMaKhuyenMai = new javax.swing.JTextField();
        jLabel68 = new javax.swing.JLabel();
        myPanel21 = new Test.MyPanel();
        txtTenKhuyenMai = new javax.swing.JTextField();
        jLabel65 = new javax.swing.JLabel();
        rdoDangHoatDong = new javax.swing.JRadioButton();
        rdoNgungHoatDong = new javax.swing.JRadioButton();
        jPanel17 = new javax.swing.JPanel();
        btnCancel1 = new Test.MyPanelPush1();
        jLabel72 = new javax.swing.JLabel();
        jLabel73 = new javax.swing.JLabel();
        myPanel22 = new Test.MyPanel();
        dateNgayBD1 = new javax.swing.JTextField();
        myPanel7 = new Test.MyPanel();
        txtSanPhamKM1 = new javax.swing.JTextField();
        myPanel15 = new Test.MyPanel();
        txtGiaGoc1 = new javax.swing.JTextField();
        jLabel59 = new javax.swing.JLabel();
        jLabel74 = new javax.swing.JLabel();
        myPanel16 = new Test.MyPanel();
        txtMaSP_KhuyenMai1 = new javax.swing.JTextField();
        jLabel60 = new javax.swing.JLabel();
        myPanel17 = new Test.MyPanel();
        dateNgayKT1 = new javax.swing.JTextField();
        jLabel43 = new javax.swing.JLabel();
        jLabel75 = new javax.swing.JLabel();
        jLabel62 = new javax.swing.JLabel();
        rdoDangHoatDong1 = new javax.swing.JRadioButton();
        rdoNgungHoatDong1 = new javax.swing.JRadioButton();
        jLabel76 = new javax.swing.JLabel();
        myPanel23 = new Test.MyPanel();
        txtGiamGia1 = new javax.swing.JTextField();
        jLabel77 = new javax.swing.JLabel();
        myPanel24 = new Test.MyPanel();
        txtMaKhuyenMai1 = new javax.swing.JTextField();
        jLabel78 = new javax.swing.JLabel();
        myPanel25 = new Test.MyPanel();
        txtTenKhuyenMai1 = new javax.swing.JTextField();
        btnSave3 = new Test.MyPanelPush1();
        jLabel79 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/1.png"))); // NOI18N
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 60, 56));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel4MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel4MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel4MousePressed(evt);
            }
        });
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(153, 153, 153));
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-product-15.png"))); // NOI18N
        jLabel5.setText("  Sản phẩm");
        jPanel4.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 170, 210, 40));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel5MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel5MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel5MousePressed(evt);
            }
        });
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(153, 153, 153));
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-employee-17.png"))); // NOI18N
        jLabel6.setText("  Nhân viên");
        jPanel5.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 220, 210, 40));

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel6MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel6MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel6MousePressed(evt);
            }
        });
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(153, 153, 153));
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-bill-15.png"))); // NOI18N
        jLabel7.setText("  Hóa đơn");
        jPanel6.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 270, 210, 40));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel7MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel7MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel7MousePressed(evt);
            }
        });
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(153, 153, 153));
        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-customer-15.png"))); // NOI18N
        jLabel8.setText("  Khách hàng");
        jPanel7.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 320, 210, 40));

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel8MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel8MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel8MousePressed(evt);
            }
        });
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(153, 153, 153));
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-time-machine-15.png"))); // NOI18N
        jLabel9.setText("  Lịch sử");
        jPanel8.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 370, 210, 40));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel9MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel9MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel9MousePressed(evt);
            }
        });
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel10.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(153, 153, 153));
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-promotion-15.png"))); // NOI18N
        jLabel10.setText("  Khuyến mãi");
        jPanel9.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 420, 210, 40));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel10MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel10MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel10MousePressed(evt);
            }
        });
        jPanel10.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel49.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel49.setForeground(new java.awt.Color(153, 153, 153));
        jLabel49.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-reset-15.png"))); // NOI18N
        jLabel49.setText("  Đổi mật khẩu");
        jPanel10.add(jLabel49, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 470, 210, 40));

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel11MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel11MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel11MousePressed(evt);
            }
        });
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel12.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(153, 153, 153));
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-log-out-15 (1).png"))); // NOI18N
        jLabel12.setText("  Đăng xuất");
        jPanel11.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 520, 210, 40));

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel12MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel12MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel12MousePressed(evt);
            }
        });
        jPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel13.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(153, 153, 153));
        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-setting-15.png"))); // NOI18N
        jLabel13.setText("  Cài đặt");
        jPanel12.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 570, 210, 40));

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel13MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel13MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel13MousePressed(evt);
            }
        });
        jPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel14.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(153, 153, 153));
        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-print-15.png"))); // NOI18N
        jLabel14.setText("  Thoát");
        jPanel13.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 620, 210, 40));

        myPanel1.setRadius(8);
        myPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-search-15.png"))); // NOI18N
        myPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, -1, 20));

        jTextField1.setBorder(null);
        myPanel1.add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 3, 120, 24));

        jPanel3.add(myPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, 160, 30));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-menu-18.png"))); // NOI18N
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 20, -1, -1));

        jLabel16.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(153, 153, 153));
        jLabel16.setText("Mâm 1");
        jPanel3.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 15, -1, 30));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel2MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jPanel2MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel2MousePressed(evt);
            }
        });
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(153, 153, 153));
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-statistics-15.png"))); // NOI18N
        jLabel3.setText("  Thống kê");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, -1, 40));

        jPanel3.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 210, 40));

        jLabel40.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(153, 153, 153));
        jLabel40.setText("Mâm 1");
        jPanel3.add(jLabel40, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 15, -1, 30));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 680));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelBorder1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel33.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(127, 127, 127));
        jLabel33.setText("Khuyến mãi");

        spTable.setBorder(null);

        tableKhuyenMai.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã khuyến mãi", "Tên khuyến mãi", "Ngày bắt đầu", "Ngày kết thúc", "Tên sản phẩm", "Giảm giá", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableKhuyenMai.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableKhuyenMaiMouseClicked(evt);
            }
        });
        spTable.setViewportView(tableKhuyenMai);

        javax.swing.GroupLayout panelBorder1Layout = new javax.swing.GroupLayout(panelBorder1);
        panelBorder1.setLayout(panelBorder1Layout);
        panelBorder1Layout.setHorizontalGroup(
            panelBorder1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBorder1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(spTable, javax.swing.GroupLayout.PREFERRED_SIZE, 905, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel33))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelBorder1Layout.setVerticalGroup(
            panelBorder1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel33)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 514, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel14.add(panelBorder1, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 105, -1, 570));

        myPanelPush7.setRadius(10);
        myPanelPush7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                myPanelPush7MouseClicked(evt);
            }
        });
        myPanelPush7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel36.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-filter-15.png"))); // NOI18N
        myPanelPush7.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 7, -1, 20));

        jPanel14.add(myPanelPush7, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 50, 30, 32));

        myPanelPush5.setRadius(10);
        myPanelPush5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                myPanelPush5MouseClicked(evt);
            }
        });
        myPanelPush5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel24.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(204, 204, 204));
        jLabel24.setText("Create Promotion");
        myPanelPush5.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 7, -1, -1));

        jPanel14.add(myPanelPush5, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 50, 130, 32));

        myPanel4.setRadius(8);
        myPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel38.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-search-15.png"))); // NOI18N
        myPanel4.add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, -1, 20));

        jTextField4.setBorder(null);
        myPanel4.add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 3, 180, 23));

        jPanel14.add(myPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 240, 30));

        jTabbedPane1.addTab("tab1", jPanel14);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelBorder7.setBackground(new java.awt.Color(255, 255, 255));

        jLabel85.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        jLabel85.setForeground(new java.awt.Color(127, 127, 127));
        jLabel85.setText("Sản phẩm");

        spTable1.setBorder(null);

        tableSanPham.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tên", "Code", "Thương hiệu", "Giá", "Size", "Số lượng", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableSanPham.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableSanPhamMouseClicked(evt);
            }
        });
        spTable1.setViewportView(tableSanPham);

        javax.swing.GroupLayout panelBorder7Layout = new javax.swing.GroupLayout(panelBorder7);
        panelBorder7.setLayout(panelBorder7Layout);
        panelBorder7Layout.setHorizontalGroup(
            panelBorder7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder7Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelBorder7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(spTable1, javax.swing.GroupLayout.PREFERRED_SIZE, 874, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel85))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        panelBorder7Layout.setVerticalGroup(
            panelBorder7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel85)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(spTable1, javax.swing.GroupLayout.PREFERRED_SIZE, 512, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(51, Short.MAX_VALUE))
        );

        jPanel15.add(panelBorder7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, -1, -1));

        jLabel18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-prev-40.png"))); // NOI18N
        jLabel18.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel18MouseClicked(evt);
            }
        });
        jPanel15.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 40, -1, -1));

        myPanel5.setRadius(8);
        myPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel39.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-search-15.png"))); // NOI18N
        myPanel5.add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, -1, 20));

        jTextField5.setBorder(null);
        myPanel5.add(jTextField5, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 3, 180, 23));

        jPanel15.add(myPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 240, 30));

        jTabbedPane1.addTab("tab2", jPanel15);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnSave1.setBackgroundColor(new java.awt.Color(102, 102, 255));
        btnSave1.setRadius(8);
        btnSave1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSave1MouseClicked(evt);
            }
        });

        jLabel70.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel70.setForeground(new java.awt.Color(255, 255, 255));
        jLabel70.setText("Save");
        jLabel70.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel70MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout btnSave1Layout = new javax.swing.GroupLayout(btnSave1);
        btnSave1.setLayout(btnSave1Layout);
        btnSave1Layout.setHorizontalGroup(
            btnSave1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, btnSave1Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(jLabel70)
                .addGap(23, 23, 23))
        );
        btnSave1Layout.setVerticalGroup(
            btnSave1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel70, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        jPanel16.add(btnSave1, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 590, -1, -1));

        btnCancel.setBackgroundColor(new java.awt.Color(153, 153, 153));
        btnCancel.setRadius(8);
        btnCancel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCancelMouseClicked(evt);
            }
        });

        jLabel69.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel69.setText("Cancel");

        javax.swing.GroupLayout btnCancelLayout = new javax.swing.GroupLayout(btnCancel);
        btnCancel.setLayout(btnCancelLayout);
        btnCancelLayout.setHorizontalGroup(
            btnCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, btnCancelLayout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(jLabel69)
                .addGap(23, 23, 23))
        );
        btnCancelLayout.setVerticalGroup(
            btnCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel69, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        jPanel16.add(btnCancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 590, -1, -1));

        jLabel63.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel63.setText("Ngày bắt đầu");
        jPanel16.add(jLabel63, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 170, -1, 20));

        myPanel18.setRadius(8);
        myPanel18.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dateNgayBD.setBorder(null);
        myPanel18.add(dateNgayBD, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel16.add(myPanel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 200, 390, 32));

        myPanel6.setRadius(8);
        myPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtSanPhamKM.setBorder(null);
        myPanel6.add(txtSanPhamKM, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        jPanel16.add(myPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 200, 390, 32));

        myPanel13.setRadius(8);
        myPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtGiaGoc.setBorder(null);
        myPanel13.add(txtGiaGoc, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel16.add(myPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 340, 390, 32));

        jLabel57.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel57.setText("Tên sản phẩm");
        jPanel16.add(jLabel57, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 170, -1, -1));

        jLabel64.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel64.setText("Ngày kết thúc");
        jPanel16.add(jLabel64, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 240, -1, 20));

        myPanel12.setRadius(8);
        myPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtMaSP_KhuyenMai.setBorder(null);
        myPanel12.add(txtMaSP_KhuyenMai, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel16.add(myPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 270, 390, 32));

        jLabel58.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel58.setText("Mã sản phẩm khuyến mãi");
        jPanel16.add(jLabel58, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 240, 140, 20));

        myPanel14.setRadius(8);
        myPanel14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dateNgayKT.setBorder(null);
        myPanel14.add(dateNgayKT, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        jPanel16.add(myPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 270, 390, 32));

        jLabel42.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabel42.setText("Update promotion");
        jPanel16.add(jLabel42, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, -1, -1));

        jLabel61.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel61.setText("Giá gốc");
        jPanel16.add(jLabel61, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 315, -1, 20));

        jLabel66.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel66.setText("Mức giảm giá (%)");
        jPanel16.add(jLabel66, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 390, -1, 20));

        myPanel19.setRadius(8);
        myPanel19.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtGiamGia.setBorder(null);
        myPanel19.add(txtGiamGia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel16.add(myPanel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 420, 390, 32));

        jLabel67.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel67.setText("Mã khuyến mãi");
        jPanel16.add(jLabel67, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 460, -1, 20));

        myPanel20.setRadius(8);
        myPanel20.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtMaKhuyenMai.setBorder(null);
        myPanel20.add(txtMaKhuyenMai, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel16.add(myPanel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 490, 390, 32));

        jLabel68.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel68.setText("Tên khuyến mãi");
        jPanel16.add(jLabel68, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 315, -1, 20));

        myPanel21.setRadius(8);
        myPanel21.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTenKhuyenMai.setBorder(null);
        myPanel21.add(txtTenKhuyenMai, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel16.add(myPanel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 340, 390, 32));

        jLabel65.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel65.setText("Trạng thái");
        jPanel16.add(jLabel65, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 390, 80, 20));

        buttonGroup2.add(rdoDangHoatDong);
        rdoDangHoatDong.setText("Đang hoạt động");
        jPanel16.add(rdoDangHoatDong, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 420, -1, -1));

        buttonGroup2.add(rdoNgungHoatDong);
        rdoNgungHoatDong.setText("Ngưng hoạt động");
        jPanel16.add(rdoNgungHoatDong, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 420, -1, -1));

        jTabbedPane1.addTab("tab3", jPanel16);

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCancel1.setBackgroundColor(new java.awt.Color(153, 153, 153));
        btnCancel1.setRadius(8);
        btnCancel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCancel1MouseClicked(evt);
            }
        });

        jLabel72.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel72.setForeground(new java.awt.Color(255, 255, 255));
        jLabel72.setText("Cancel");
        jLabel72.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel72MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout btnCancel1Layout = new javax.swing.GroupLayout(btnCancel1);
        btnCancel1.setLayout(btnCancel1Layout);
        btnCancel1Layout.setHorizontalGroup(
            btnCancel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, btnCancel1Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(jLabel72)
                .addGap(23, 23, 23))
        );
        btnCancel1Layout.setVerticalGroup(
            btnCancel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel72, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        jPanel17.add(btnCancel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 590, -1, -1));

        jLabel73.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel73.setText("Ngày bắt đầu");
        jPanel17.add(jLabel73, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 170, -1, 20));

        myPanel22.setRadius(8);
        myPanel22.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dateNgayBD1.setBorder(null);
        myPanel22.add(dateNgayBD1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel17.add(myPanel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 200, 390, 32));

        myPanel7.setRadius(8);
        myPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtSanPhamKM1.setBorder(null);
        myPanel7.add(txtSanPhamKM1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        jPanel17.add(myPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 200, 390, 32));

        myPanel15.setRadius(8);
        myPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtGiaGoc1.setBorder(null);
        myPanel15.add(txtGiaGoc1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel17.add(myPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 340, 390, 32));

        jLabel59.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel59.setText("Tên sản phẩm");
        jPanel17.add(jLabel59, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 170, -1, -1));

        jLabel74.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel74.setText("Ngày kết thúc");
        jPanel17.add(jLabel74, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 240, -1, 20));

        myPanel16.setRadius(8);
        myPanel16.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtMaSP_KhuyenMai1.setBorder(null);
        myPanel16.add(txtMaSP_KhuyenMai1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel17.add(myPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 270, 390, 32));

        jLabel60.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel60.setText("Mã sản phẩm khuyến mãi");
        jPanel17.add(jLabel60, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 240, 140, 20));

        myPanel17.setRadius(8);
        myPanel17.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dateNgayKT1.setBorder(null);
        myPanel17.add(dateNgayKT1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        jPanel17.add(myPanel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 270, 390, 32));

        jLabel43.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabel43.setText("Update promotion");
        jPanel17.add(jLabel43, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, -1, -1));

        jLabel75.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel75.setText("Trạng thái");
        jPanel17.add(jLabel75, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 390, 80, 20));

        jLabel62.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel62.setText("Giá gốc");
        jPanel17.add(jLabel62, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 315, -1, 20));

        buttonGroup1.add(rdoDangHoatDong1);
        rdoDangHoatDong1.setText("Đang hoạt động");
        jPanel17.add(rdoDangHoatDong1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 420, -1, -1));

        buttonGroup1.add(rdoNgungHoatDong1);
        rdoNgungHoatDong1.setText("Ngưng hoạt động");
        rdoNgungHoatDong1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoNgungHoatDong1ActionPerformed(evt);
            }
        });
        jPanel17.add(rdoNgungHoatDong1, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 420, -1, -1));

        jLabel76.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel76.setText("Mức giảm giá (%)");
        jPanel17.add(jLabel76, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 390, -1, 20));

        myPanel23.setRadius(8);
        myPanel23.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtGiamGia1.setBorder(null);
        myPanel23.add(txtGiamGia1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel17.add(myPanel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 420, 390, 32));

        jLabel77.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel77.setText("Mã khuyến mãi");
        jPanel17.add(jLabel77, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 460, -1, 20));

        myPanel24.setRadius(8);
        myPanel24.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtMaKhuyenMai1.setBorder(null);
        myPanel24.add(txtMaKhuyenMai1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel17.add(myPanel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 490, 390, 32));

        jLabel78.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel78.setText("Tên khuyến mãi");
        jPanel17.add(jLabel78, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 315, -1, 20));

        myPanel25.setRadius(8);
        myPanel25.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTenKhuyenMai1.setBorder(null);
        myPanel25.add(txtTenKhuyenMai1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        jPanel17.add(myPanel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 340, 390, 32));

        btnSave3.setBackgroundColor(new java.awt.Color(102, 102, 255));
        btnSave3.setRadius(8);
        btnSave3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSave3MouseClicked(evt);
            }
        });

        jLabel79.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel79.setForeground(new java.awt.Color(255, 255, 255));
        jLabel79.setText("Save");
        jLabel79.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel79MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout btnSave3Layout = new javax.swing.GroupLayout(btnSave3);
        btnSave3.setLayout(btnSave3Layout);
        btnSave3Layout.setHorizontalGroup(
            btnSave3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, btnSave3Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(jLabel79)
                .addGap(23, 23, 23))
        );
        btnSave3Layout.setVerticalGroup(
            btnSave3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel79, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        jPanel17.add(btnSave3, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 590, -1, -1));

        jTabbedPane1.addTab("tab4", jPanel17);

        jPanel1.add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -40, 950, 720));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 0, 950, 680));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jPanel4MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel4MouseEntered
        jPanel4.setBackground(new Color(204, 204, 204));
        jLabel5.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel4MouseEntered

    private void jPanel4MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel4MouseExited
        jPanel4.setBackground(Color.white);
        jLabel5.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel4MouseExited

    private void jPanel4MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel4MousePressed
        Tab2 tab2 = new Tab2();
        tab2.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel4MousePressed

    private void jPanel5MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseEntered
        jPanel5.setBackground(new Color(204, 204, 204));
        jLabel6.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel5MouseEntered

    private void jPanel5MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseExited
        jPanel5.setBackground(Color.white);
        jLabel6.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel5MouseExited

    private void jPanel5MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MousePressed
        Tab3 tab3 = new Tab3();
        tab3.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel5MousePressed

    private void jPanel6MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MouseEntered
        jPanel6.setBackground(new Color(204, 204, 204));
        jLabel7.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel6MouseEntered

    private void jPanel6MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MouseExited
        jPanel6.setBackground(Color.white);
        jLabel7.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel6MouseExited

    private void jPanel6MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MousePressed

    }//GEN-LAST:event_jPanel6MousePressed

    private void jPanel7MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel7MouseEntered
        jPanel7.setBackground(new Color(204, 204, 204));
        jLabel8.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel7MouseEntered

    private void jPanel7MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel7MouseExited
        jPanel7.setBackground(Color.white);
        jLabel8.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel7MouseExited

    private void jPanel7MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel7MousePressed

    }//GEN-LAST:event_jPanel7MousePressed

    private void jPanel8MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel8MouseEntered
        jPanel8.setBackground(new Color(204, 204, 204));
        jLabel9.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel8MouseEntered

    private void jPanel8MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel8MouseExited
        jPanel8.setBackground(Color.white);
        jLabel9.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel8MouseExited

    private void jPanel8MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel8MousePressed

    }//GEN-LAST:event_jPanel8MousePressed

    private void jPanel9MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MouseEntered
        jPanel9.setBackground(new Color(204, 204, 204));
        jLabel10.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel9MouseEntered

    private void jPanel9MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MouseExited
        jPanel9.setBackground(Color.white);
        jLabel10.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel9MouseExited

    private void jPanel9MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MousePressed

    }//GEN-LAST:event_jPanel9MousePressed

    private void jPanel10MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel10MouseEntered
        jPanel10.setBackground(new Color(204, 204, 204));
        jLabel49.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel10MouseEntered

    private void jPanel10MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel10MouseExited
        jPanel10.setBackground(Color.white);
        jLabel49.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel10MouseExited

    private void jPanel10MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel10MousePressed

    }//GEN-LAST:event_jPanel10MousePressed

    private void jPanel11MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel11MouseEntered
        jPanel11.setBackground(new Color(204, 204, 204));
        jLabel12.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel11MouseEntered

    private void jPanel11MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel11MouseExited
        jPanel11.setBackground(Color.white);
        jLabel12.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel11MouseExited

    private void jPanel11MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel11MousePressed

    }//GEN-LAST:event_jPanel11MousePressed

    private void jPanel12MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel12MouseEntered
        jPanel12.setBackground(new Color(204, 204, 204));
        jLabel13.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel12MouseEntered

    private void jPanel12MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel12MouseExited
        jPanel12.setBackground(Color.white);
        jLabel13.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel12MouseExited

    private void jPanel12MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel12MousePressed

    }//GEN-LAST:event_jPanel12MousePressed

    private void jPanel13MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel13MouseEntered
        jPanel13.setBackground(new Color(204, 204, 204));
        jLabel14.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel13MouseEntered

    private void jPanel13MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel13MouseExited
        jPanel13.setBackground(Color.white);
        jLabel14.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel13MouseExited

    private void jPanel13MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel13MousePressed

    }//GEN-LAST:event_jPanel13MousePressed

    private void jPanel2MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel2MouseEntered
        jPanel2.setBackground(new Color(204, 204, 204));
        jLabel3.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel2MouseEntered

    private void jPanel2MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel2MouseExited
        jPanel2.setBackground(Color.white);
        jLabel3.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel2MouseExited

    private void jPanel2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel2MousePressed

    }//GEN-LAST:event_jPanel2MousePressed

    private void tableKhuyenMaiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableKhuyenMaiMouseClicked
        selectedKhuyenMai();
    }//GEN-LAST:event_tableKhuyenMaiMouseClicked

    private void tableSanPhamMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableSanPhamMouseClicked
        selectSanPham();
    }//GEN-LAST:event_tableSanPhamMouseClicked

    private void myPanelPush5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush5MouseClicked
        jTabbedPane1.setSelectedIndex(1);
        fillTableSanPham();
    }//GEN-LAST:event_myPanelPush5MouseClicked

    private void jLabel18MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel18MouseClicked
        jTabbedPane1.setSelectedIndex(0);
        fillTableKhuyenMai();
    }//GEN-LAST:event_jLabel18MouseClicked

    private void btnSave1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSave1MouseClicked
        saveKhuyenMai();
        jTabbedPane1.setSelectedIndex(1);
        fillTableKhuyenMai();
    }//GEN-LAST:event_btnSave1MouseClicked

    private void btnCancelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelMouseClicked
        jTabbedPane1.setSelectedIndex(1);
        fillTableKhuyenMai();
    }//GEN-LAST:event_btnCancelMouseClicked

    private void myPanelPush7MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush7MouseClicked

    }//GEN-LAST:event_myPanelPush7MouseClicked

    private void btnCancel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancel1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCancel1MouseClicked

    private void jLabel72MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel72MouseClicked
        jTabbedPane1.setSelectedIndex(0);
    }//GEN-LAST:event_jLabel72MouseClicked

    private void btnSave3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSave3MouseClicked
        updateKhuyenMai1();
        jTabbedPane1.setSelectedIndex(0);
        fillTableKhuyenMai();
    }//GEN-LAST:event_btnSave3MouseClicked

    private void jLabel70MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel70MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jLabel70MouseClicked

    private void rdoNgungHoatDong1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoNgungHoatDong1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdoNgungHoatDong1ActionPerformed

    private void jLabel79MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel79MouseClicked
        
    }//GEN-LAST:event_jLabel79MouseClicked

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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Tab7.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Tab7.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Tab7.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Tab7.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Tab7().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Test.MyPanelPush1 btnCancel;
    private Test.MyPanelPush1 btnCancel1;
    private Test.MyPanelPush1 btnSave1;
    private Test.MyPanelPush1 btnSave3;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JTextField dateNgayBD;
    private javax.swing.JTextField dateNgayBD1;
    private javax.swing.JTextField dateNgayKT;
    private javax.swing.JTextField dateNgayKT1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel58;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel63;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel85;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private Test.MyPanel myPanel1;
    private Test.MyPanel myPanel12;
    private Test.MyPanel myPanel13;
    private Test.MyPanel myPanel14;
    private Test.MyPanel myPanel15;
    private Test.MyPanel myPanel16;
    private Test.MyPanel myPanel17;
    private Test.MyPanel myPanel18;
    private Test.MyPanel myPanel19;
    private Test.MyPanel myPanel20;
    private Test.MyPanel myPanel21;
    private Test.MyPanel myPanel22;
    private Test.MyPanel myPanel23;
    private Test.MyPanel myPanel24;
    private Test.MyPanel myPanel25;
    private Test.MyPanel myPanel4;
    private Test.MyPanel myPanel5;
    private Test.MyPanel myPanel6;
    private Test.MyPanel myPanel7;
    private Test.MyPanelPush myPanelPush5;
    private Test.MyPanelPush myPanelPush7;
    private com.raven.swing.PanelBorder panelBorder1;
    private com.raven.swing.PanelBorder panelBorder7;
    private javax.swing.JRadioButton rdoDangHoatDong;
    private javax.swing.JRadioButton rdoDangHoatDong1;
    private javax.swing.JRadioButton rdoNgungHoatDong;
    private javax.swing.JRadioButton rdoNgungHoatDong1;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JScrollPane spTable1;
    private com.raven.swing.Table tableKhuyenMai;
    private com.raven.swing.Table tableSanPham;
    private javax.swing.JTextField txtGiaGoc;
    private javax.swing.JTextField txtGiaGoc1;
    private javax.swing.JTextField txtGiamGia;
    private javax.swing.JTextField txtGiamGia1;
    private javax.swing.JTextField txtMaKhuyenMai;
    private javax.swing.JTextField txtMaKhuyenMai1;
    private javax.swing.JTextField txtMaSP_KhuyenMai;
    private javax.swing.JTextField txtMaSP_KhuyenMai1;
    private javax.swing.JTextField txtSanPhamKM;
    private javax.swing.JTextField txtSanPhamKM1;
    private javax.swing.JTextField txtTenKhuyenMai;
    private javax.swing.JTextField txtTenKhuyenMai1;
    // End of variables declaration//GEN-END:variables
}
