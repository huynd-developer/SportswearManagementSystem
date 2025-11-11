/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Test;

import DAO.ConnectionDB;
import com.raven.model.Model_Card;
import com.raven.model.StatusType;
import com.raven.swing.ScrollBar;
import java.awt.Color;
import java.awt.Image;
import java.io.File;
import java.math.BigDecimal;
import java.sql.*;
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
public class test_3 extends javax.swing.JFrame {

    String pathImage = null, nameImage = null;
    int index = 1;
    DefaultTableModel tblModel;
    ConnectionDB connectionDB = new ConnectionDB();

    /**
     * Creates new form test_1
     */
    public test_3() {
        initComponents();
        setLocationRelativeTo(null);
        fillTableSanPham();
        spTable.setVerticalScrollBar(new ScrollBar());
        spTable.getVerticalScrollBar().setBackground(Color.WHITE);
        spTable.getViewport().setBackground(Color.WHITE);
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        spTable.setCorner(JScrollPane.UPPER_RIGHT_CORNER, p);

    }

    public void addPhoto() {
        JFileChooser photodialog = new JFileChooser();

        photodialog.setCurrentDirectory(new File("D:\\Ảnh"));
        FileNameExtensionFilter extPhoto = new FileNameExtensionFilter("Images", "jpg", "jpeg", "png");
        photodialog.setFileFilter(extPhoto);

        if (photodialog.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = photodialog.getSelectedFile();
            pathImage = selectedFile.getAbsolutePath();
            nameImage = selectedFile.getName();

            if (checkPhotoFile(selectedFile)) {
                ImageIcon img = new ImageIcon(selectedFile.getAbsolutePath());

                int labelWidth = lblHinh.getWidth();
                int labelHeight = lblHinh.getHeight();
                Image scaledImg = img.getImage().getScaledInstance(labelWidth, labelHeight, Image.SCALE_SMOOTH);
                ImageIcon imgIcon = new ImageIcon(scaledImg);

                lblHinh.setText(null);
                lblHinh.setIcon(imgIcon);
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn file ảnh (jpg, jpeg, png)");
                addPhoto();
            }
        }
    }

    public boolean checkPhotoFile(File file) {
        String path = file.getName().toLowerCase();
        return path.endsWith("jpg") || path.endsWith("jpeg") || path.endsWith("png");
    }

   private void fillTableSanPham() {
    // Gán model nếu chưa có
    if (!(table.getModel() instanceof DefaultTableModel)) {
        table.setModel(new DefaultTableModel(
            new Object[]{"ID", "Tên", "Code", "Hãng", "Giá", "Size", "Số lượng", "Tình trạng"}, 0
        ));
    }

    DefaultTableModel tblModel = (DefaultTableModel) table.getModel();
    tblModel.setRowCount(0); // Xóa dữ liệu cũ

    String sql = "SELECT ID, ten, code, hang, gia, size, so_luong, tinh_trang FROM SANPHAM";

    try (Connection con = connectionDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            int id = rs.getInt("ID");
            String ten = rs.getString("ten");
            String code = rs.getString("code");
            String hang = rs.getString("hang");
            double gia = rs.getDouble("gia");
            String size = rs.getString("size");
            int soLuong = rs.getInt("so_luong");
            String statusStr = rs.getString("tinh_trang");

            // Kiểm tra dữ liệu
            System.out.println(">>> Đọc SP: " + ten + " | Tình trạng: " + statusStr);

            // Nếu bạn đang render StatusType như cũ:
            StatusType status = StatusType.fromString(statusStr);
            if (status == null) {
                status = StatusType.PENDING;
            }

            tblModel.addRow(new Object[]{id, ten, code, hang, gia, size, soLuong, status});
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu sản phẩm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

    private void fillTableTab3() {
        tblModel = (DefaultTableModel) table.getModel();
        tblModel.setRowCount(0);  // Xóa dữ liệu cũ

        String sql = "SELECT ID, ten, email, mat_khau, vai_tro, phone_number, address, status FROM ACCOUNT";

        try (Connection con = connectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            int rowCount = 0; // Đếm số dòng thêm vào bảng

            while (rs.next()) {
                int id = rs.getInt("ID");
                String name = rs.getString("ten");
                String email = rs.getString("email");
                String matkhau = rs.getString("mat_khau");
                String role = rs.getString("vai_tro");
                String phone = rs.getString("phone_number");
                String address = rs.getString("address");
                String statusStr = rs.getString("status");

                StatusType status = StatusType.fromString(statusStr);
                if (status == null) {
                    status = StatusType.PENDING; // hoặc default enum bạn muốn
                }
                tblModel.addRow(new Object[]{id, name, email, matkhau, role, phone, address, status});

                rowCount++;
            }
            table.setModel(tblModel); // Đảm bảo bảng cập nhật

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDetailTab3() {
        int selectedRow = table.getSelectedRow(); // Lấy chỉ số dòng được chọn

        if (selectedRow != -1) { // Kiểm tra xem có dòng nào được chọn không
            int selectedID = (int) tblModel.getValueAt(selectedRow, 0); // Lấy ID từ cột đầu tiên

            try {
                Connection con = connectionDB.getConnection();
                String sql = "SELECT * FROM ACCOUNT WHERE ID = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, selectedID);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    txtTen.setText(rs.getString("ten"));
                    txtEmail.setText(rs.getString("email"));
                    txtMatKhau.setText(rs.getString("mat_khau"));
                    txtVaiTro.setText(rs.getString("vai_tro"));
                    txtSoDT.setText(rs.getString("phone_number"));
                    txtDiaChi.setText(rs.getString("address"));
                    // Xử lý avatar
                    lblHinh.setText(null);
                    String avatarPath = rs.getString("avatar_url");
                    if (avatarPath != null && !avatarPath.isEmpty()) {
                        lblHinh.setIcon(new ImageIcon(new ImageIcon(avatarPath)
                                .getImage().getScaledInstance(lblHinh.getWidth(), lblHinh.getHeight(), 0)));
                    } else {
                        lblHinh.setIcon(null);
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDetailTab3_1() {
        int selectedRow = table.getSelectedRow(); // Lấy chỉ số dòng được chọn

        if (selectedRow != -1) { // Kiểm tra xem có dòng nào được chọn không
            int selectedID = (int) tblModel.getValueAt(selectedRow, 0); // Lấy ID từ cột đầu tiên

            try {
                Connection con = connectionDB.getConnection();
                String sql = "SELECT * FROM ACCOUNT WHERE ID = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, selectedID);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Hiển thị thông tin chi tiết
                    txtID1.setText(String.valueOf(rs.getInt("ID")));
                    txtTen1.setText(rs.getString("ten"));
                    txtEmail1.setText(rs.getString("email"));
                    txtMatKhau1.setText(rs.getString("mat_khau"));
                    txtVaiTro1.setText(rs.getString("vai_tro"));
                    txtSoDT1.setText(rs.getString("phone_number"));
                    txtDiaChi1.setText(rs.getString("address"));

                    // Hiển thị status
                    String statusStr = rs.getString("status");
                    StatusType status = StatusType.fromString(statusStr);
                    txtTrangThai1.setText(status.toString());

                    // Lấy ảnh từ database
                    byte[] imageBytes = rs.getBytes("avatar_url"); // Cột "avatar" chứa dữ liệu ảnh dạng BLOB
                    if (imageBytes != null) {
                        ImageIcon icon = new ImageIcon(imageBytes);
                        Image img = icon.getImage().getScaledInstance(lblHinh.getWidth(), lblHinh.getHeight(), Image.SCALE_SMOOTH);
                        lblHinh.setIcon(new ImageIcon(img));
                    } else {
                        lblHinh.setIcon(null); // Nếu không có ảnh, hiển thị trống
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDetailTab3_2() {
        int selectedRow = table.getSelectedRow(); // Lấy chỉ số dòng được chọn

        if (selectedRow != -1) { // Kiểm tra xem có dòng nào được chọn không
            int selectedID = (int) tblModel.getValueAt(selectedRow, 0); // Lấy ID từ cột đầu tiên

            try {
                Connection con = connectionDB.getConnection();
                String sql = "SELECT * FROM ACCOUNT WHERE ID = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, selectedID);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Hiển thị thông tin chi tiết vào các trường text
                    txtTEN.setText(rs.getString("ten"));
                    txtEMAIL.setText(rs.getString("email"));
                    txtMATKHAU.setText(rs.getString("mat_khau"));
                    txtVAITRO.setText(rs.getString("vai_tro"));
                    txtSODT.setText(rs.getString("phone_number"));
                    txtDIACHI.setText(rs.getString("address"));
                    txtANH.setText((rs.getString("avatar_url")));

                    // Xóa avatar (không hiển thị hình ảnh nữa)
                    lblHinh.setText(""); // Đảm bảo không hiển thị ảnh
                    lblHinh.setIcon(null); // Xóa icon
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void selectTab3() {

        int index = table.getSelectedRow();

        if (index >= 0) {
            showDetailTab3();
            showDetailTab3_1();
            showDetailTab3_2();
            jTabbedPane2.setSelectedIndex(11);
        }
    }

    private void updateAccount() {
        try {
            // Lấy ID từ ô nhập (giả sử có ô txtID)
            int id = Integer.parseInt(txtID1.getText());

            // Lấy dữ liệu từ các ô nhập trên giao diện
            String ten = txtTEN.getText().trim();
            String email = txtEMAIL.getText().trim();
            String matKhau = new String(txtMATKHAU.getPassword()).trim();
            String nhapLaiMK = new String(txtNhapLaiMatKhau1.getPassword()).trim();
            String vaiTro = txtVAITRO.getText().trim();
            String sdt = txtSODT.getText().trim();
            String diaChi = txtDIACHI.getText().trim();
            String ghiChu = txtGHICHU.getText().trim(); // Lấy ghi chú
            String avatar = pathImage != null ? pathImage : ""; // Nếu có chọn ảnh mới

            // Kiểm tra dữ liệu hợp lệ
            if (ten.isEmpty() || email.isEmpty() || matKhau.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin bắt buộc!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Kiểm tra email có hợp lệ không
            if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
                JOptionPane.showMessageDialog(this, "Email không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Kiểm tra số điện thoại chỉ chứa số
            if (!sdt.matches("\\d{10,11}")) {
                JOptionPane.showMessageDialog(this, "Số điện thoại không hợp lệ (chỉ chứa 10-11 chữ số)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Kiểm tra mật khẩu nhập lại có khớp không
            if (!matKhau.equals(nhapLaiMK)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Câu lệnh UPDATE SQL
            String sql = "UPDATE ACCOUNT SET ten=?, email=?, mat_khau=?, vai_tro=?, phone_number=?, address=?, avatar_url=?, ghichu=? WHERE ID=?";

            // Kết nối CSDL và thực thi câu lệnh
            Connection con = connectionDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, ten);
            ps.setString(2, email);
            ps.setString(3, matKhau);
            ps.setString(4, vaiTro);
            ps.setString(5, sdt);
            ps.setString(6, diaChi);
            ps.setString(7, avatar);  // Ảnh đại diện
            ps.setString(8, ghiChu);  // Ghi chú
            ps.setInt(9, id); // ID của tài khoản

            int result = ps.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                fillTableTab3(); // Load lại dữ liệu vào bảng
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy ID để cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

            // Đóng kết nối
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
        jPanel26 = new javax.swing.JPanel();
        jTabbedPane2 = new javax.swing.JTabbedPane();
        jPanel15 = new javax.swing.JPanel();
        myPanelPush19 = new Test.MyPanelPush1();
        jLabel68 = new javax.swing.JLabel();
        jLabel74 = new javax.swing.JLabel();
        jLabel75 = new javax.swing.JLabel();
        jLabel76 = new javax.swing.JLabel();
        myPanelPush111 = new Test.MyPanelPush1();
        jLabel77 = new javax.swing.JLabel();
        myPanelPush20 = new Test.MyPanelPush1();
        jLabel78 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        jLabel81 = new javax.swing.JLabel();
        myPanelPush112 = new Test.MyPanelPush1();
        jLabel83 = new javax.swing.JLabel();
        myPanelPush24 = new Test.MyPanelPush1();
        jLabel94 = new javax.swing.JLabel();
        jLabel95 = new javax.swing.JLabel();
        jLabel96 = new javax.swing.JLabel();
        jLabel97 = new javax.swing.JLabel();
        myPanelPush115 = new Test.MyPanelPush1();
        jLabel98 = new javax.swing.JLabel();
        myPanelPush25 = new Test.MyPanelPush1();
        jLabel99 = new javax.swing.JLabel();
        jLabel100 = new javax.swing.JLabel();
        jLabel101 = new javax.swing.JLabel();
        jLabel102 = new javax.swing.JLabel();
        myPanelPush116 = new Test.MyPanelPush1();
        jLabel103 = new javax.swing.JLabel();
        panelBorder5 = new com.raven.swing.PanelBorder();
        jLabel104 = new javax.swing.JLabel();
        spTable4 = new javax.swing.JScrollPane();
        table3 = new com.raven.swing.Table();
        jPanel16 = new javax.swing.JPanel();
        myPanelPush5 = new Test.MyPanelPush();
        jLabel24 = new javax.swing.JLabel();
        myPanelPush6 = new Test.MyPanelPush();
        myPanelPush12 = new Test.MyPanelPush1();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        myPanelPush7 = new Test.MyPanelPush();
        jLabel36 = new javax.swing.JLabel();
        myPanel3 = new Test.MyPanel();
        jLabel37 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel38 = new javax.swing.JLabel();
        myPanelPush8 = new Test.MyPanelPush();
        panelBorder7 = new com.raven.swing.PanelBorder();
        jLabel85 = new javax.swing.JLabel();
        spTable6 = new javax.swing.JScrollPane();
        tableSanPham = new com.raven.swing.Table();
        jPanel17 = new javax.swing.JPanel();
        panelBorder1 = new com.raven.swing.PanelBorder();
        jLabel33 = new javax.swing.JLabel();
        spTable = new javax.swing.JScrollPane();
        table = new com.raven.swing.Table();
        myPanelPush2 = new Test.MyPanelPush();
        myPanelPush11 = new Test.MyPanelPush1();
        jLabel19 = new javax.swing.JLabel();
        myPanel2 = new Test.MyPanel();
        jLabel17 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        myPanelPush1 = new Test.MyPanelPush();
        jLabel4 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        myPanelPush3 = new Test.MyPanelPush();
        jLabel22 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        myPanelPush4 = new Test.MyPanelPush();
        jPanel18 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        jPanel23 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        jPanel24 = new javax.swing.JPanel();
        jLabel31 = new javax.swing.JLabel();
        tab11 = new javax.swing.JPanel();
        jLabel32 = new javax.swing.JLabel();
        HienThiThongTin = new javax.swing.JPanel();
        myPanelPush9 = new Test.MyPanelPush();
        myPanelPush14 = new Test.MyPanelPush1();
        jLabel51 = new javax.swing.JLabel();
        jLabel52 = new javax.swing.JLabel();
        jLabel56 = new javax.swing.JLabel();
        myPanelPush23 = new Test.MyPanelPush();
        jLabel47 = new javax.swing.JLabel();
        txtSoDT = new javax.swing.JLabel();
        jLabel48 = new javax.swing.JLabel();
        txtTen2 = new javax.swing.JLabel();
        txtTen = new javax.swing.JLabel();
        panelBorder3 = new com.raven.swing.PanelBorder();
        jLabel55 = new javax.swing.JLabel();
        spTable2 = new javax.swing.JScrollPane();
        tblNhanVien = new com.raven.swing.Table();
        txtID1 = new javax.swing.JLabel();
        txtMatKhau1 = new javax.swing.JLabel();
        txtTen1 = new javax.swing.JLabel();
        txtVaiTro1 = new javax.swing.JLabel();
        txtEmail1 = new javax.swing.JLabel();
        txtSoDT1 = new javax.swing.JLabel();
        txtTrangThai1 = new javax.swing.JLabel();
        txtDiaChi1 = new javax.swing.JLabel();
        jLabel50 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JLabel();
        txtVaiTro = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JLabel();
        jLabel43 = new javax.swing.JLabel();
        lblHinh = new javax.swing.JLabel();
        jLabel44 = new javax.swing.JLabel();
        myPanelPush13 = new Test.MyPanelPush1();
        jLabel59 = new javax.swing.JLabel();
        jLabel45 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        ChinhSuaThongTin = new javax.swing.JPanel();
        jLabel63 = new javax.swing.JLabel();
        myPanel18 = new Test.MyPanel();
        txtNhapLaiMatKhau1 = new javax.swing.JPasswordField();
        myPanel16 = new Test.MyPanel();
        txtDIACHI = new javax.swing.JTextField();
        btnSave1 = new Test.MyPanelPush1();
        jLabel70 = new javax.swing.JLabel();
        jLabel62 = new javax.swing.JLabel();
        myPanel11 = new Test.MyPanel();
        myPanelPush110 = new Test.MyPanelPush1();
        txtANH = new javax.swing.JTextField();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel67 = new javax.swing.JLabel();
        myPanelPush31 = new Test.MyPanelPush1();
        jLabel82 = new javax.swing.JLabel();
        myPanel4 = new Test.MyPanel();
        txtTEN = new javax.swing.JTextField();
        myPanel13 = new Test.MyPanel();
        txtMATKHAU = new javax.swing.JPasswordField();
        jLabel57 = new javax.swing.JLabel();
        jLabel64 = new javax.swing.JLabel();
        myPanel12 = new Test.MyPanel();
        txtEMAIL = new javax.swing.JTextField();
        jLabel54 = new javax.swing.JLabel();
        jLabel66 = new javax.swing.JLabel();
        myPanel17 = new Test.MyPanel();
        txtGHICHU = new javax.swing.JTextField();
        btnCancel = new Test.MyPanelPush1();
        jLabel69 = new javax.swing.JLabel();
        jLabel58 = new javax.swing.JLabel();
        myPanel14 = new Test.MyPanel();
        txtVAITRO = new javax.swing.JTextField();
        jLabel42 = new javax.swing.JLabel();
        jLabel65 = new javax.swing.JLabel();
        jLabel61 = new javax.swing.JLabel();
        myPanel15 = new Test.MyPanel();
        txtSODT = new javax.swing.JTextField();
        jPanel29 = new javax.swing.JPanel();
        myPanelPush10 = new Test.MyPanelPush();
        myPanelPush15 = new Test.MyPanelPush1();
        jLabel23 = new javax.swing.JLabel();
        jLabel53 = new javax.swing.JLabel();
        myPanelPush16 = new Test.MyPanelPush();
        jLabel60 = new javax.swing.JLabel();
        myPanel5 = new Test.MyPanel();
        jLabel71 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jLabel72 = new javax.swing.JLabel();
        myPanelPush17 = new Test.MyPanelPush();
        panelBorder4 = new com.raven.swing.PanelBorder();
        jLabel73 = new javax.swing.JLabel();
        spTable3 = new javax.swing.JScrollPane();
        table2 = new com.raven.swing.Table();
        myPanelPush18 = new Test.MyPanelPush();
        jLabel11 = new javax.swing.JLabel();
        jPanel30 = new javax.swing.JPanel();
        jPanel31 = new javax.swing.JPanel();
        jPanel32 = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        jPanel34 = new javax.swing.JPanel();
        jPanel35 = new javax.swing.JPanel();
        jPanel36 = new javax.swing.JPanel();
        jPanel37 = new javax.swing.JPanel();
        jPanel38 = new javax.swing.JPanel();
        jPanel39 = new javax.swing.JPanel();
        jPanel40 = new javax.swing.JPanel();
        jPanel41 = new javax.swing.JPanel();
        jPanel42 = new javax.swing.JPanel();
        jPanel43 = new javax.swing.JPanel();
        jPanel44 = new javax.swing.JPanel();
        jPanel45 = new javax.swing.JPanel();
        jPanel46 = new javax.swing.JPanel();
        jPanel47 = new javax.swing.JPanel();
        jPanel48 = new javax.swing.JPanel();
        jPanel49 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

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

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 680));

        jPanel26.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        myPanelPush19.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush19.setRadius(38);
        myPanelPush19.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                myPanelPush19MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                myPanelPush19MouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                myPanelPush19MousePressed(evt);
            }
        });
        myPanelPush19.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel68.setFont(new java.awt.Font("Tahoma", 0, 48)); // NOI18N
        jLabel68.setText("400");
        myPanelPush19.add(jLabel68, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 54, -1, 50));

        jLabel74.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel74.setText("Payout .");
        myPanelPush19.add(jLabel74, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 108, -1, 30));

        jLabel75.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel75.setText("Available to payout");
        myPanelPush19.add(jLabel75, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 10, -1, 30));

        jLabel76.setForeground(new java.awt.Color(102, 102, 102));
        jLabel76.setText("$6.1k will available soon");
        myPanelPush19.add(jLabel76, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 115, -1, -1));

        myPanelPush111.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush111.setRadius(100);
        myPanelPush111.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel77.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-arrow-14.png"))); // NOI18N
        myPanelPush111.add(jLabel77, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 8, -1, -1));

        myPanelPush19.add(myPanelPush111, new org.netbeans.lib.awtextra.AbsoluteConstraints(248, 12, 30, 30));

        jPanel15.add(myPanelPush19, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 290, 140));

        myPanelPush20.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush20.setRadius(38);
        myPanelPush20.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                myPanelPush20MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                myPanelPush20MouseExited(evt);
            }
        });
        myPanelPush20.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel78.setFont(new java.awt.Font("Tahoma", 0, 48)); // NOI18N
        jLabel78.setText("400");
        myPanelPush20.add(jLabel78, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 54, -1, 50));

        jLabel79.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel79.setText("Payout .");
        myPanelPush20.add(jLabel79, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 108, -1, 30));

        jLabel80.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel80.setText("Available to payout");
        myPanelPush20.add(jLabel80, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 10, -1, 30));

        jLabel81.setForeground(new java.awt.Color(102, 102, 102));
        jLabel81.setText("$6.1k will available soon");
        myPanelPush20.add(jLabel81, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 115, -1, -1));

        myPanelPush112.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush112.setRadius(100);
        myPanelPush112.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel83.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-arrow-14.png"))); // NOI18N
        myPanelPush112.add(jLabel83, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 8, -1, -1));

        myPanelPush20.add(myPanelPush112, new org.netbeans.lib.awtextra.AbsoluteConstraints(248, 12, 30, 30));

        jPanel15.add(myPanelPush20, new org.netbeans.lib.awtextra.AbsoluteConstraints(332, 80, 290, 140));

        myPanelPush24.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush24.setRadius(38);
        myPanelPush24.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                myPanelPush24MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                myPanelPush24MouseExited(evt);
            }
        });
        myPanelPush24.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel94.setFont(new java.awt.Font("Tahoma", 0, 48)); // NOI18N
        jLabel94.setText("400");
        myPanelPush24.add(jLabel94, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 54, -1, 50));

        jLabel95.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel95.setText("Payout .");
        myPanelPush24.add(jLabel95, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 108, -1, 30));

        jLabel96.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel96.setText("Available to payout");
        myPanelPush24.add(jLabel96, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 10, -1, 30));

        jLabel97.setForeground(new java.awt.Color(102, 102, 102));
        jLabel97.setText("$6.1k will available soon");
        myPanelPush24.add(jLabel97, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 115, -1, -1));

        myPanelPush115.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush115.setRadius(100);
        myPanelPush115.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel98.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-arrow-14.png"))); // NOI18N
        myPanelPush115.add(jLabel98, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 8, -1, -1));

        myPanelPush24.add(myPanelPush115, new org.netbeans.lib.awtextra.AbsoluteConstraints(248, 12, 30, 30));

        myPanelPush25.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush25.setRadius(38);
        myPanelPush25.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel99.setFont(new java.awt.Font("Tahoma", 0, 48)); // NOI18N
        jLabel99.setText("400");
        myPanelPush25.add(jLabel99, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 60, -1, 50));

        jLabel100.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel100.setText("Payout .");
        myPanelPush25.add(jLabel100, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 115, -1, 30));

        jLabel101.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel101.setText("Available to payout");
        myPanelPush25.add(jLabel101, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 13, -1, 30));

        jLabel102.setForeground(new java.awt.Color(102, 102, 102));
        jLabel102.setText("$6.1k will available soon");
        myPanelPush25.add(jLabel102, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 122, -1, -1));

        myPanelPush116.setBorderColor(new java.awt.Color(0, 0, 0));
        myPanelPush116.setRadius(100);
        myPanelPush116.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel103.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-arrow-14.png"))); // NOI18N
        myPanelPush116.add(jLabel103, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 8, -1, -1));

        myPanelPush25.add(myPanelPush116, new org.netbeans.lib.awtextra.AbsoluteConstraints(264, 12, 30, 30));

        myPanelPush24.add(myPanelPush25, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 10, 310, 154));

        jPanel15.add(myPanelPush24, new org.netbeans.lib.awtextra.AbsoluteConstraints(644, 80, 290, 140));

        panelBorder5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel104.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        jLabel104.setForeground(new java.awt.Color(127, 127, 127));
        jLabel104.setText("Thống kê");

        spTable4.setBorder(null);

        table3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tên", "Email", "Mật khẩu", "Vai trò", "Số điện thoại", "Địa chỉ", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                table3MouseClicked(evt);
            }
        });
        spTable4.setViewportView(table3);

        javax.swing.GroupLayout panelBorder5Layout = new javax.swing.GroupLayout(panelBorder5);
        panelBorder5.setLayout(panelBorder5Layout);
        panelBorder5Layout.setHorizontalGroup(
            panelBorder5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBorder5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelBorder5Layout.createSequentialGroup()
                        .addComponent(jLabel104)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(spTable4, javax.swing.GroupLayout.DEFAULT_SIZE, 908, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelBorder5Layout.setVerticalGroup(
            panelBorder5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel104)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(spTable4, javax.swing.GroupLayout.DEFAULT_SIZE, 414, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel15.add(panelBorder5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 240, 920, 470));

        jTabbedPane2.addTab("tab1", jPanel15);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));

        myPanelPush5.setRadius(10);
        myPanelPush5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel24.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(204, 204, 204));
        jLabel24.setText("Create Product");
        myPanelPush5.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 7, -1, -1));

        myPanelPush6.setRadius(10);
        myPanelPush6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        myPanelPush12.setRadius(5);
        myPanelPush12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel34.setForeground(new java.awt.Color(102, 102, 255));
        jLabel34.setText("+");
        myPanelPush12.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(3, 1, 10, 10));

        myPanelPush6.add(myPanelPush12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 11, 15, 14));

        jLabel35.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(153, 153, 153));
        jLabel35.setText("Mâm 1");

        myPanelPush7.setRadius(10);
        myPanelPush7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel36.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-filter-15.png"))); // NOI18N
        myPanelPush7.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 7, -1, 20));

        myPanel3.setRadius(8);
        myPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel37.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-search-15.png"))); // NOI18N
        myPanel3.add(jLabel37, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, -1, 20));

        jTextField3.setBorder(null);
        myPanel3.add(jTextField3, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 3, 180, 23));

        jLabel38.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N
        jLabel38.setText("Sản phẩm");

        javax.swing.GroupLayout myPanelPush8Layout = new javax.swing.GroupLayout(myPanelPush8);
        myPanelPush8.setLayout(myPanelPush8Layout);
        myPanelPush8Layout.setHorizontalGroup(
            myPanelPush8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );
        myPanelPush8Layout.setVerticalGroup(
            myPanelPush8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        panelBorder7.setBackground(new java.awt.Color(255, 255, 255));

        jLabel85.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        jLabel85.setForeground(new java.awt.Color(127, 127, 127));
        jLabel85.setText("Sản phẩm");

        spTable6.setBorder(null);

        tableSanPham.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tên", "Code", "Thương hiệu", "Giá", "Size", "Số lượng", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spTable6.setViewportView(tableSanPham);

        javax.swing.GroupLayout panelBorder7Layout = new javax.swing.GroupLayout(panelBorder7);
        panelBorder7.setLayout(panelBorder7Layout);
        panelBorder7Layout.setHorizontalGroup(
            panelBorder7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder7Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelBorder7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelBorder7Layout.createSequentialGroup()
                        .addComponent(jLabel85)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(spTable6, javax.swing.GroupLayout.DEFAULT_SIZE, 884, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelBorder7Layout.setVerticalGroup(
            panelBorder7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel85)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(spTable6, javax.swing.GroupLayout.DEFAULT_SIZE, 484, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelBorder7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addComponent(myPanelPush6, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel38)
                            .addComponent(myPanelPush8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(760, 760, 760)
                        .addComponent(jLabel35))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addComponent(myPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(500, 500, 500)
                        .addComponent(myPanelPush7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(myPanelPush5, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                .addContainerGap(47, Short.MAX_VALUE)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(myPanelPush6, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel16Layout.createSequentialGroup()
                                .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(myPanelPush8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(35, 35, 35)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(myPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(myPanelPush7, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(myPanelPush5, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(panelBorder7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
        );

        jTabbedPane2.addTab("tab2", jPanel16);

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));

        panelBorder1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel33.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(127, 127, 127));
        jLabel33.setText("Nhân viên");

        spTable.setBorder(null);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tên", "Email", "Mật khẩu", "Vai trò", "Số điện thoại", "Địa chỉ", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        spTable.setViewportView(table);

        javax.swing.GroupLayout panelBorder1Layout = new javax.swing.GroupLayout(panelBorder1);
        panelBorder1.setLayout(panelBorder1Layout);
        panelBorder1Layout.setHorizontalGroup(
            panelBorder1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBorder1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelBorder1Layout.createSequentialGroup()
                        .addComponent(jLabel33)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 884, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelBorder1Layout.setVerticalGroup(
            panelBorder1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel33)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 484, Short.MAX_VALUE)
                .addContainerGap())
        );

        myPanelPush2.setRadius(10);
        myPanelPush2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        myPanelPush11.setRadius(5);
        myPanelPush11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel19.setForeground(new java.awt.Color(102, 102, 255));
        jLabel19.setText("+");
        myPanelPush11.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(3, 1, 10, 10));

        myPanelPush2.add(myPanelPush11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 11, 15, 14));

        myPanel2.setRadius(8);
        myPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-search-15.png"))); // NOI18N
        myPanel2.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, -1, 20));

        jTextField2.setBorder(null);
        myPanel2.add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 3, 180, 23));

        myPanelPush1.setRadius(10);
        myPanelPush1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(204, 204, 204));
        jLabel4.setText("Create Employee");
        myPanelPush1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 7, -1, -1));

        jLabel20.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(153, 153, 153));
        jLabel20.setText("Mâm 1");

        myPanelPush3.setRadius(10);
        myPanelPush3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel22.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-filter-15.png"))); // NOI18N
        myPanelPush3.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 7, -1, 20));

        jLabel21.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N
        jLabel21.setText("Nhân viên");

        javax.swing.GroupLayout myPanelPush4Layout = new javax.swing.GroupLayout(myPanelPush4);
        myPanelPush4.setLayout(myPanelPush4Layout);
        myPanelPush4Layout.setHorizontalGroup(
            myPanelPush4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );
        myPanelPush4Layout.setVerticalGroup(
            myPanelPush4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel17Layout.createSequentialGroup()
                        .addComponent(myPanelPush2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(myPanelPush4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel21))
                        .addGap(760, 760, 760)
                        .addComponent(jLabel20))
                    .addGroup(jPanel17Layout.createSequentialGroup()
                        .addComponent(myPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(500, 500, 500)
                        .addComponent(myPanelPush3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(myPanelPush1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panelBorder1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel17Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(myPanelPush2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel17Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel17Layout.createSequentialGroup()
                                .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(myPanelPush4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(35, 35, 35)
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(myPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(myPanelPush3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(myPanelPush1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelBorder1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        jTabbedPane2.addTab("tab3", jPanel17);

        jLabel25.setText("tab4");

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel25)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab4", jPanel18);

        jLabel26.setText("tab5");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel26)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab5", jPanel19);

        jLabel27.setText("tab6");

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel27)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab6", jPanel20);

        jLabel28.setText("tab7");

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel28)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab7", jPanel21);

        jLabel29.setText("tab8");

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel29)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab8", jPanel22);

        jLabel30.setText("tab9");

        javax.swing.GroupLayout jPanel23Layout = new javax.swing.GroupLayout(jPanel23);
        jPanel23.setLayout(jPanel23Layout);
        jPanel23Layout.setHorizontalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        jPanel23Layout.setVerticalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel30)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab9", jPanel23);

        jLabel31.setText("tab10");

        javax.swing.GroupLayout jPanel24Layout = new javax.swing.GroupLayout(jPanel24);
        jPanel24.setLayout(jPanel24Layout);
        jPanel24Layout.setHorizontalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel24Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        jPanel24Layout.setVerticalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel24Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel31)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab10", jPanel24);

        jLabel32.setText("tab11");

        javax.swing.GroupLayout tab11Layout = new javax.swing.GroupLayout(tab11);
        tab11.setLayout(tab11Layout);
        tab11Layout.setHorizontalGroup(
            tab11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tab11Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(790, Short.MAX_VALUE))
        );
        tab11Layout.setVerticalGroup(
            tab11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tab11Layout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(jLabel32)
                .addContainerGap(626, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("tab11", tab11);

        HienThiThongTin.setBackground(new java.awt.Color(255, 255, 255));

        myPanelPush9.setRadius(10);
        myPanelPush9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        myPanelPush14.setRadius(5);
        myPanelPush14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel51.setForeground(new java.awt.Color(102, 102, 255));
        jLabel51.setText("+");
        myPanelPush14.add(jLabel51, new org.netbeans.lib.awtextra.AbsoluteConstraints(3, 1, 10, 10));

        myPanelPush9.add(myPanelPush14, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 11, 15, 14));

        jLabel52.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel52.setForeground(new java.awt.Color(153, 153, 153));
        jLabel52.setText("Mâm 1");

        jLabel56.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N
        jLabel56.setText("Nhân viên");

        javax.swing.GroupLayout myPanelPush23Layout = new javax.swing.GroupLayout(myPanelPush23);
        myPanelPush23.setLayout(myPanelPush23Layout);
        myPanelPush23Layout.setHorizontalGroup(
            myPanelPush23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );
        myPanelPush23Layout.setVerticalGroup(
            myPanelPush23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        jLabel47.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(153, 153, 153));
        jLabel47.setText("Số điện thoại");

        txtSoDT.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtSoDT.setForeground(new java.awt.Color(153, 153, 153));
        txtSoDT.setEnabled(false);

        jLabel48.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel48.setForeground(new java.awt.Color(153, 153, 153));
        jLabel48.setText("Địa chỉ");

        txtTen2.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtTen2.setForeground(new java.awt.Color(153, 153, 153));
        txtTen2.setEnabled(false);

        txtTen.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtTen.setForeground(new java.awt.Color(153, 153, 153));

        panelBorder3.setBackground(new java.awt.Color(255, 255, 255));
        panelBorder3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel55.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        jLabel55.setForeground(new java.awt.Color(127, 127, 127));
        jLabel55.setText("Nhân viên");
        panelBorder3.add(jLabel55, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        spTable2.setBorder(null);

        tblNhanVien.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tên", "Email", "Mật khẩu", "Vai trò", "Số điện thoại", "Địa chỉ", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblNhanVien.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblNhanVienMouseClicked(evt);
            }
        });
        spTable2.setViewportView(tblNhanVien);

        panelBorder3.add(spTable2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 54, 857, 36));

        txtID1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtID1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtID1, new org.netbeans.lib.awtextra.AbsoluteConstraints(29, 108, 24, 30));

        txtMatKhau1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtMatKhau1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtMatKhau1, new org.netbeans.lib.awtextra.AbsoluteConstraints(349, 108, 100, 30));

        txtTen1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtTen1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtTen1, new org.netbeans.lib.awtextra.AbsoluteConstraints(105, 108, 100, 30));

        txtVaiTro1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtVaiTro1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtVaiTro1, new org.netbeans.lib.awtextra.AbsoluteConstraints(461, 108, 100, 30));

        txtEmail1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtEmail1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtEmail1, new org.netbeans.lib.awtextra.AbsoluteConstraints(211, 108, 120, 30));

        txtSoDT1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtSoDT1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtSoDT1, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 110, 100, 30));

        txtTrangThai1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtTrangThai1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtTrangThai1, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 110, 100, 30));

        txtDiaChi1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtDiaChi1.setForeground(new java.awt.Color(153, 153, 153));
        panelBorder3.add(txtDiaChi1, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 110, 100, 30));

        jLabel50.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-setting-15.png"))); // NOI18N
        jLabel50.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel50MouseClicked(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jLabel50MousePressed(evt);
            }
        });
        panelBorder3.add(jLabel50, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 20, -1, -1));

        txtEmail.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtEmail.setForeground(new java.awt.Color(153, 153, 153));
        txtEmail.setEnabled(false);

        txtMatKhau.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtMatKhau.setForeground(new java.awt.Color(153, 153, 153));
        txtMatKhau.setEnabled(false);

        txtVaiTro.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtVaiTro.setForeground(new java.awt.Color(153, 153, 153));
        txtVaiTro.setEnabled(false);

        jLabel41.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabel41.setText("Employee Detail");

        txtDiaChi.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txtDiaChi.setForeground(new java.awt.Color(102, 102, 255));

        jLabel43.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(153, 153, 153));
        jLabel43.setText("Họ và tên");

        lblHinh.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel44.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(153, 153, 153));
        jLabel44.setText("Email");

        myPanelPush13.setBorderColor(new java.awt.Color(102, 102, 255));
        myPanelPush13.setRadius(8);
        myPanelPush13.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                myPanelPush13MouseClicked(evt);
            }
        });
        myPanelPush13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel59.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel59.setForeground(new java.awt.Color(102, 102, 255));
        jLabel59.setText("Back");
        myPanelPush13.add(jLabel59, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 4, -1, 20));

        jLabel45.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(153, 153, 153));
        jLabel45.setText("Mật khẩu");

        jLabel46.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(153, 153, 153));
        jLabel46.setText("Vai trò");

        javax.swing.GroupLayout HienThiThongTinLayout = new javax.swing.GroupLayout(HienThiThongTin);
        HienThiThongTin.setLayout(HienThiThongTinLayout);
        HienThiThongTinLayout.setHorizontalGroup(
            HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HienThiThongTinLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(HienThiThongTinLayout.createSequentialGroup()
                            .addGap(820, 820, 820)
                            .addComponent(myPanelPush13, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(HienThiThongTinLayout.createSequentialGroup()
                            .addGap(10, 10, 10)
                            .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel41)
                                .addGroup(HienThiThongTinLayout.createSequentialGroup()
                                    .addGap(40, 40, 40)
                                    .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel43)
                                        .addComponent(jLabel44)
                                        .addComponent(jLabel45)
                                        .addComponent(jLabel46)
                                        .addComponent(jLabel47)
                                        .addComponent(jLabel48))))
                            .addGap(149, 149, 149)
                            .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtTen, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtTen2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtVaiTro, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtSoDT, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(130, 130, 130)
                            .addComponent(lblHinh, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(panelBorder3, javax.swing.GroupLayout.PREFERRED_SIZE, 900, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(HienThiThongTinLayout.createSequentialGroup()
                        .addComponent(myPanelPush9, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(myPanelPush23, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel56))
                        .addGap(760, 760, 760)
                        .addComponent(jLabel52)))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        HienThiThongTinLayout.setVerticalGroup(
            HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, HienThiThongTinLayout.createSequentialGroup()
                .addContainerGap(47, Short.MAX_VALUE)
                .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(myPanelPush9, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(HienThiThongTinLayout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(HienThiThongTinLayout.createSequentialGroup()
                                .addComponent(jLabel56, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(myPanelPush23, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel52, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(HienThiThongTinLayout.createSequentialGroup()
                        .addGap(78, 78, 78)
                        .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(HienThiThongTinLayout.createSequentialGroup()
                                .addComponent(jLabel41)
                                .addGap(21, 21, 21)
                                .addComponent(jLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(jLabel46, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(jLabel47, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(jLabel48, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(HienThiThongTinLayout.createSequentialGroup()
                                .addGap(50, 50, 50)
                                .addGroup(HienThiThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtTen, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTen2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(10, 10, 10)
                                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txtVaiTro, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txtSoDT, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(70, 70, 70)
                        .addComponent(panelBorder3, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(HienThiThongTinLayout.createSequentialGroup()
                        .addGap(13, 13, 13)
                        .addComponent(myPanelPush13, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(49, 49, 49)
                        .addComponent(lblHinh, javax.swing.GroupLayout.PREFERRED_SIZE, 306, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(55, 55, 55))
        );

        jTabbedPane2.addTab("tab13", HienThiThongTin);

        ChinhSuaThongTin.setBackground(new java.awt.Color(255, 255, 255));
        ChinhSuaThongTin.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel63.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel63.setText("Nhập lại mật khẩu");
        ChinhSuaThongTin.add(jLabel63, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 370, -1, 20));

        myPanel18.setRadius(8);
        myPanel18.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtNhapLaiMatKhau1.setBorder(null);
        myPanel18.add(txtNhapLaiMatKhau1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        ChinhSuaThongTin.add(myPanel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 400, 390, 32));

        myPanel16.setRadius(8);
        myPanel16.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtDIACHI.setBorder(null);
        myPanel16.add(txtDIACHI, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        ChinhSuaThongTin.add(myPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 332, 390, 32));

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

        ChinhSuaThongTin.add(btnSave1, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 640, 70, 30));

        jLabel62.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel62.setText("Ghi chú");
        ChinhSuaThongTin.add(jLabel62, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 440, -1, 20));

        myPanel11.setRadius(8);
        myPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        javax.swing.GroupLayout myPanelPush110Layout = new javax.swing.GroupLayout(myPanelPush110);
        myPanelPush110.setLayout(myPanelPush110Layout);
        myPanelPush110Layout.setHorizontalGroup(
            myPanelPush110Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        myPanelPush110Layout.setVerticalGroup(
            myPanelPush110Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        myPanel11.add(myPanelPush110, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 510, -1, -1));

        txtANH.setBorder(null);
        txtANH.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtANHActionPerformed(evt);
            }
        });
        myPanel11.add(txtANH, new org.netbeans.lib.awtextra.AbsoluteConstraints(85, 5, 300, 22));

        jSeparator1.setForeground(new java.awt.Color(102, 102, 102));
        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);
        myPanel11.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 0, 30, 40));

        jLabel67.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel67.setForeground(new java.awt.Color(153, 153, 153));
        jLabel67.setText("Browse...");
        jLabel67.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel67MouseClicked(evt);
            }
        });
        myPanel11.add(jLabel67, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 60, 30));

        ChinhSuaThongTin.add(myPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 400, 390, 32));

        myPanelPush31.setBorderColor(new java.awt.Color(102, 102, 255));
        myPanelPush31.setRadius(8);
        myPanelPush31.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                myPanelPush31MouseClicked(evt);
            }
        });
        myPanelPush31.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel82.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel82.setForeground(new java.awt.Color(102, 102, 255));
        jLabel82.setText("Back");
        myPanelPush31.add(jLabel82, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 4, -1, 20));

        ChinhSuaThongTin.add(myPanelPush31, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 100, 80, 30));

        myPanel4.setRadius(8);
        myPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTEN.setBorder(null);
        myPanel4.add(txtTEN, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        ChinhSuaThongTin.add(myPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 200, 390, 32));

        myPanel13.setRadius(8);
        myPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtMATKHAU.setBorder(null);
        myPanel13.add(txtMATKHAU, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        ChinhSuaThongTin.add(myPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 332, 390, 32));

        jLabel57.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel57.setText("Họ và tên");
        ChinhSuaThongTin.add(jLabel57, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 173, -1, -1));

        jLabel64.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel64.setText("Vai trò");
        ChinhSuaThongTin.add(jLabel64, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 173, -1, 20));

        myPanel12.setRadius(8);
        myPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtEMAIL.setBorder(null);
        myPanel12.add(txtEMAIL, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 370, 22));

        ChinhSuaThongTin.add(myPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 263, 390, 32));

        jLabel54.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel54.setText("Ảnh");
        ChinhSuaThongTin.add(jLabel54, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 380, 60, 20));

        jLabel66.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel66.setText("Địa chỉ");
        ChinhSuaThongTin.add(jLabel66, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 305, 50, 20));

        myPanel17.setRadius(8);
        myPanel17.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtGHICHU.setBorder(null);
        myPanel17.add(txtGHICHU, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 190));

        ChinhSuaThongTin.add(myPanel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 465, 390, 200));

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

        ChinhSuaThongTin.add(btnCancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 640, -1, -1));

        jLabel58.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel58.setText("Email");
        ChinhSuaThongTin.add(jLabel58, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 235, -1, 20));

        myPanel14.setRadius(8);
        myPanel14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtVAITRO.setBorder(null);
        myPanel14.add(txtVAITRO, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        ChinhSuaThongTin.add(myPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 200, 390, 32));

        jLabel42.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabel42.setText("Update information");
        ChinhSuaThongTin.add(jLabel42, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, -1, -1));

        jLabel65.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel65.setText("Số điện thoại");
        ChinhSuaThongTin.add(jLabel65, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 235, 80, 20));

        jLabel61.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel61.setText("Mật khẩu");
        ChinhSuaThongTin.add(jLabel61, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 305, -1, 20));

        myPanel15.setRadius(8);
        myPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtSODT.setBorder(null);
        myPanel15.add(txtSODT, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 360, 22));

        ChinhSuaThongTin.add(myPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 263, 390, 32));

        jTabbedPane2.addTab("tab14", ChinhSuaThongTin);

        myPanelPush10.setRadius(10);
        myPanelPush10.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        myPanelPush15.setRadius(5);
        myPanelPush15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel23.setForeground(new java.awt.Color(102, 102, 255));
        jLabel23.setText("+");
        myPanelPush15.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(3, 1, 10, 10));

        myPanelPush10.add(myPanelPush15, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 11, 15, 14));

        jLabel53.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel53.setForeground(new java.awt.Color(153, 153, 153));
        jLabel53.setText("Mâm 1");

        myPanelPush16.setRadius(10);
        myPanelPush16.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel60.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-filter-15.png"))); // NOI18N
        myPanelPush16.add(jLabel60, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 7, -1, 20));

        myPanel5.setRadius(8);
        myPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel71.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/icons8-search-15.png"))); // NOI18N
        myPanel5.add(jLabel71, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, -1, 20));

        jTextField4.setBorder(null);
        myPanel5.add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 3, 180, 23));

        jLabel72.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N
        jLabel72.setText("Sản phẩm");

        javax.swing.GroupLayout myPanelPush17Layout = new javax.swing.GroupLayout(myPanelPush17);
        myPanelPush17.setLayout(myPanelPush17Layout);
        myPanelPush17Layout.setHorizontalGroup(
            myPanelPush17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );
        myPanelPush17Layout.setVerticalGroup(
            myPanelPush17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        panelBorder4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel73.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        jLabel73.setForeground(new java.awt.Color(127, 127, 127));
        jLabel73.setText("Sản phẩm");

        spTable3.setBorder(null);

        table2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tên", "Code", "Hãng", "Giá", "Đơn vị", "Số lượng", "Tình trạng"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                table2MouseClicked(evt);
            }
        });
        spTable3.setViewportView(table2);

        javax.swing.GroupLayout panelBorder4Layout = new javax.swing.GroupLayout(panelBorder4);
        panelBorder4.setLayout(panelBorder4Layout);
        panelBorder4Layout.setHorizontalGroup(
            panelBorder4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder4Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelBorder4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelBorder4Layout.createSequentialGroup()
                        .addComponent(jLabel73)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(spTable3, javax.swing.GroupLayout.DEFAULT_SIZE, 884, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelBorder4Layout.setVerticalGroup(
            panelBorder4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBorder4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel73)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(spTable3, javax.swing.GroupLayout.DEFAULT_SIZE, 484, Short.MAX_VALUE)
                .addContainerGap())
        );

        myPanelPush18.setRadius(10);
        myPanelPush18.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel11.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(204, 204, 204));
        jLabel11.setText("Create Product");
        myPanelPush18.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(23, 7, -1, -1));

        javax.swing.GroupLayout jPanel29Layout = new javax.swing.GroupLayout(jPanel29);
        jPanel29.setLayout(jPanel29Layout);
        jPanel29Layout.setHorizontalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel29Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel29Layout.createSequentialGroup()
                        .addComponent(myPanelPush10, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(myPanelPush17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel72))
                        .addGap(760, 760, 760)
                        .addComponent(jLabel53))
                    .addGroup(jPanel29Layout.createSequentialGroup()
                        .addComponent(myPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(500, 500, 500)
                        .addComponent(myPanelPush16, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(myPanelPush18, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panelBorder4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel29Layout.setVerticalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel29Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(myPanelPush10, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel29Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel29Layout.createSequentialGroup()
                                .addComponent(jLabel72, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(myPanelPush17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel53, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(35, 35, 35)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(myPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(myPanelPush16, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(myPanelPush18, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelBorder4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        jTabbedPane2.addTab("tab15", jPanel29);

        javax.swing.GroupLayout jPanel30Layout = new javax.swing.GroupLayout(jPanel30);
        jPanel30.setLayout(jPanel30Layout);
        jPanel30Layout.setHorizontalGroup(
            jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel30Layout.setVerticalGroup(
            jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab16", jPanel30);

        javax.swing.GroupLayout jPanel31Layout = new javax.swing.GroupLayout(jPanel31);
        jPanel31.setLayout(jPanel31Layout);
        jPanel31Layout.setHorizontalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel31Layout.setVerticalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab17", jPanel31);

        javax.swing.GroupLayout jPanel32Layout = new javax.swing.GroupLayout(jPanel32);
        jPanel32.setLayout(jPanel32Layout);
        jPanel32Layout.setHorizontalGroup(
            jPanel32Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel32Layout.setVerticalGroup(
            jPanel32Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab18", jPanel32);

        javax.swing.GroupLayout jPanel33Layout = new javax.swing.GroupLayout(jPanel33);
        jPanel33.setLayout(jPanel33Layout);
        jPanel33Layout.setHorizontalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel33Layout.setVerticalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab19", jPanel33);

        javax.swing.GroupLayout jPanel34Layout = new javax.swing.GroupLayout(jPanel34);
        jPanel34.setLayout(jPanel34Layout);
        jPanel34Layout.setHorizontalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel34Layout.setVerticalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab20", jPanel34);

        javax.swing.GroupLayout jPanel35Layout = new javax.swing.GroupLayout(jPanel35);
        jPanel35.setLayout(jPanel35Layout);
        jPanel35Layout.setHorizontalGroup(
            jPanel35Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel35Layout.setVerticalGroup(
            jPanel35Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab21", jPanel35);

        javax.swing.GroupLayout jPanel36Layout = new javax.swing.GroupLayout(jPanel36);
        jPanel36.setLayout(jPanel36Layout);
        jPanel36Layout.setHorizontalGroup(
            jPanel36Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel36Layout.setVerticalGroup(
            jPanel36Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab22", jPanel36);

        javax.swing.GroupLayout jPanel37Layout = new javax.swing.GroupLayout(jPanel37);
        jPanel37.setLayout(jPanel37Layout);
        jPanel37Layout.setHorizontalGroup(
            jPanel37Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel37Layout.setVerticalGroup(
            jPanel37Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab23", jPanel37);

        javax.swing.GroupLayout jPanel38Layout = new javax.swing.GroupLayout(jPanel38);
        jPanel38.setLayout(jPanel38Layout);
        jPanel38Layout.setHorizontalGroup(
            jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel38Layout.setVerticalGroup(
            jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab24", jPanel38);

        javax.swing.GroupLayout jPanel39Layout = new javax.swing.GroupLayout(jPanel39);
        jPanel39.setLayout(jPanel39Layout);
        jPanel39Layout.setHorizontalGroup(
            jPanel39Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel39Layout.setVerticalGroup(
            jPanel39Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab25", jPanel39);

        javax.swing.GroupLayout jPanel40Layout = new javax.swing.GroupLayout(jPanel40);
        jPanel40.setLayout(jPanel40Layout);
        jPanel40Layout.setHorizontalGroup(
            jPanel40Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel40Layout.setVerticalGroup(
            jPanel40Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab26", jPanel40);

        javax.swing.GroupLayout jPanel41Layout = new javax.swing.GroupLayout(jPanel41);
        jPanel41.setLayout(jPanel41Layout);
        jPanel41Layout.setHorizontalGroup(
            jPanel41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel41Layout.setVerticalGroup(
            jPanel41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab27", jPanel41);

        javax.swing.GroupLayout jPanel42Layout = new javax.swing.GroupLayout(jPanel42);
        jPanel42.setLayout(jPanel42Layout);
        jPanel42Layout.setHorizontalGroup(
            jPanel42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel42Layout.setVerticalGroup(
            jPanel42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab28", jPanel42);

        javax.swing.GroupLayout jPanel43Layout = new javax.swing.GroupLayout(jPanel43);
        jPanel43.setLayout(jPanel43Layout);
        jPanel43Layout.setHorizontalGroup(
            jPanel43Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel43Layout.setVerticalGroup(
            jPanel43Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab29", jPanel43);

        javax.swing.GroupLayout jPanel44Layout = new javax.swing.GroupLayout(jPanel44);
        jPanel44.setLayout(jPanel44Layout);
        jPanel44Layout.setHorizontalGroup(
            jPanel44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel44Layout.setVerticalGroup(
            jPanel44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab30", jPanel44);

        javax.swing.GroupLayout jPanel45Layout = new javax.swing.GroupLayout(jPanel45);
        jPanel45.setLayout(jPanel45Layout);
        jPanel45Layout.setHorizontalGroup(
            jPanel45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel45Layout.setVerticalGroup(
            jPanel45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab31", jPanel45);

        javax.swing.GroupLayout jPanel46Layout = new javax.swing.GroupLayout(jPanel46);
        jPanel46.setLayout(jPanel46Layout);
        jPanel46Layout.setHorizontalGroup(
            jPanel46Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel46Layout.setVerticalGroup(
            jPanel46Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab32", jPanel46);

        javax.swing.GroupLayout jPanel47Layout = new javax.swing.GroupLayout(jPanel47);
        jPanel47.setLayout(jPanel47Layout);
        jPanel47Layout.setHorizontalGroup(
            jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel47Layout.setVerticalGroup(
            jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab33", jPanel47);

        javax.swing.GroupLayout jPanel48Layout = new javax.swing.GroupLayout(jPanel48);
        jPanel48.setLayout(jPanel48Layout);
        jPanel48Layout.setHorizontalGroup(
            jPanel48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel48Layout.setVerticalGroup(
            jPanel48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab34", jPanel48);

        javax.swing.GroupLayout jPanel49Layout = new javax.swing.GroupLayout(jPanel49);
        jPanel49.setLayout(jPanel49Layout);
        jPanel49Layout.setHorizontalGroup(
            jPanel49Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        jPanel49Layout.setVerticalGroup(
            jPanel49Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 715, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("tab35", jPanel49);

        jPanel26.add(jTabbedPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -100, 950, 780));

        jPanel1.add(jPanel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 0, 950, 680));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1160, 680));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened

    }//GEN-LAST:event_formWindowOpened

    private void jPanel5MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MousePressed
        jTabbedPane2.setSelectedIndex(2);
        fillTableTab3();
    }//GEN-LAST:event_jPanel5MousePressed

    private void jPanel4MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel4MousePressed
        jTabbedPane2.setSelectedIndex(1);
        fillTableSanPham();
    }//GEN-LAST:event_jPanel4MousePressed

    private void jPanel2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel2MousePressed
        jTabbedPane2.setSelectedIndex(0);
    }//GEN-LAST:event_jPanel2MousePressed

    private void jPanel6MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MousePressed
        jTabbedPane2.setSelectedIndex(3);
    }//GEN-LAST:event_jPanel6MousePressed

    private void jPanel7MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel7MousePressed
        jTabbedPane2.setSelectedIndex(4);
    }//GEN-LAST:event_jPanel7MousePressed

    private void jPanel8MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel8MousePressed
        jTabbedPane2.setSelectedIndex(5);
    }//GEN-LAST:event_jPanel8MousePressed

    private void jPanel9MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MousePressed
        jTabbedPane2.setSelectedIndex(6);
    }//GEN-LAST:event_jPanel9MousePressed

    private void jPanel10MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel10MousePressed
        jTabbedPane2.setSelectedIndex(7);
    }//GEN-LAST:event_jPanel10MousePressed

    private void jPanel11MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel11MousePressed
        jTabbedPane2.setSelectedIndex(8);
    }//GEN-LAST:event_jPanel11MousePressed

    private void jPanel12MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel12MousePressed
        jTabbedPane2.setSelectedIndex(9);
    }//GEN-LAST:event_jPanel12MousePressed

    private void jPanel13MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel13MousePressed
        jTabbedPane2.setSelectedIndex(10);
    }//GEN-LAST:event_jPanel13MousePressed

    private void jPanel2MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel2MouseEntered
        jPanel2.setBackground(new Color(204, 204, 204));
        jLabel3.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel2MouseEntered

    private void jPanel2MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel2MouseExited
        jPanel2.setBackground(Color.white);
        jLabel3.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel2MouseExited

    private void jPanel4MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel4MouseExited
        jPanel4.setBackground(Color.white);
        jLabel5.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel4MouseExited

    private void jPanel4MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel4MouseEntered
        jPanel4.setBackground(new Color(204, 204, 204));
        jLabel5.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel4MouseEntered

    private void jPanel5MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseEntered
        jPanel5.setBackground(new Color(204, 204, 204));
        jLabel6.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel5MouseEntered

    private void jPanel5MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseExited
        jPanel5.setBackground(Color.white);
        jLabel6.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel5MouseExited

    private void jPanel6MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MouseEntered
        jPanel6.setBackground(new Color(204, 204, 204));
        jLabel7.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel6MouseEntered

    private void jPanel6MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MouseExited
        jPanel6.setBackground(Color.white);
        jLabel7.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel6MouseExited

    private void jPanel7MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel7MouseEntered
        jPanel7.setBackground(new Color(204, 204, 204));
        jLabel8.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel7MouseEntered

    private void jPanel7MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel7MouseExited
        jPanel7.setBackground(Color.white);
        jLabel8.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel7MouseExited

    private void jPanel8MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel8MouseEntered
        jPanel8.setBackground(new Color(204, 204, 204));
        jLabel9.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel8MouseEntered

    private void jPanel8MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel8MouseExited
        jPanel8.setBackground(Color.white);
        jLabel9.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel8MouseExited

    private void jPanel9MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MouseEntered
        jPanel9.setBackground(new Color(204, 204, 204));
        jLabel10.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel9MouseEntered

    private void jPanel9MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MouseExited
        jPanel9.setBackground(Color.white);
        jLabel10.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel9MouseExited

    private void jPanel10MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel10MouseEntered
        jPanel10.setBackground(new Color(204, 204, 204));
        jLabel49.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel10MouseEntered

    private void jPanel10MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel10MouseExited
        jPanel10.setBackground(Color.white);
        jLabel49.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel10MouseExited

    private void jPanel11MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel11MouseEntered
        jPanel11.setBackground(new Color(204, 204, 204));
        jLabel12.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel11MouseEntered

    private void jPanel11MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel11MouseExited
        jPanel11.setBackground(Color.white);
        jLabel12.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel11MouseExited

    private void jPanel12MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel12MouseEntered
        jPanel12.setBackground(new Color(204, 204, 204));
        jLabel13.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel12MouseEntered

    private void jPanel12MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel12MouseExited
        jPanel12.setBackground(Color.white);
        jLabel13.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel12MouseExited

    private void jPanel13MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel13MouseEntered
        jPanel13.setBackground(new Color(204, 204, 204));
        jLabel14.setForeground(Color.BLACK);
    }//GEN-LAST:event_jPanel13MouseEntered

    private void jPanel13MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel13MouseExited
        jPanel13.setBackground(Color.white);
        jLabel14.setForeground(new Color(153, 153, 153));
    }//GEN-LAST:event_jPanel13MouseExited

    private void tblNhanVienMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblNhanVienMouseClicked

    }//GEN-LAST:event_tblNhanVienMouseClicked

    private void jLabel50MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel50MouseClicked

    }//GEN-LAST:event_jLabel50MouseClicked

    private void myPanelPush13MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush13MouseClicked
        jTabbedPane2.setSelectedIndex(2);
        fillTableTab3();
    }//GEN-LAST:event_myPanelPush13MouseClicked

    private void jLabel50MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel50MousePressed
        jTabbedPane2.setSelectedIndex(12);
    }//GEN-LAST:event_jLabel50MousePressed

    private void myPanelPush31MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush31MouseClicked
        jTabbedPane2.setSelectedIndex(11);
        fillTableTab3();
    }//GEN-LAST:event_myPanelPush31MouseClicked

    private void txtANHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtANHActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtANHActionPerformed

    private void btnSave1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSave1MouseClicked
        updateAccount();
        jTabbedPane2.setSelectedIndex(11);
    }//GEN-LAST:event_btnSave1MouseClicked

    private void jLabel67MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel67MouseClicked
        addPhoto();
    }//GEN-LAST:event_jLabel67MouseClicked

    private void btnCancelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelMouseClicked
        jTabbedPane2.setSelectedIndex(11);
    }//GEN-LAST:event_btnCancelMouseClicked

    private void table2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_table2MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_table2MouseClicked

    private void table3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_table3MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_table3MouseClicked

    private void myPanelPush19MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush19MousePressed

    }//GEN-LAST:event_myPanelPush19MousePressed

    private void myPanelPush19MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush19MouseExited
        myPanelPush19.setBackgroundColor(Color.white);
        jLabel74.setForeground(Color.black);
        jLabel75.setForeground(Color.black);
        jLabel68.setForeground(Color.black);
    }//GEN-LAST:event_myPanelPush19MouseExited

    private void myPanelPush19MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush19MouseEntered
        myPanelPush19.setBackgroundColor(Color.black);
        jLabel74.setForeground(Color.white);
        jLabel75.setForeground(Color.white);
        jLabel68.setForeground(Color.white);
    }//GEN-LAST:event_myPanelPush19MouseEntered

    private void myPanelPush20MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush20MouseEntered
        myPanelPush20.setBackgroundColor(Color.black);
        jLabel78.setForeground(Color.white);
        jLabel79.setForeground(Color.white);
        jLabel80.setForeground(Color.white);
    }//GEN-LAST:event_myPanelPush20MouseEntered

    private void myPanelPush20MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush20MouseExited
        myPanelPush20.setBackgroundColor(Color.white);
        jLabel78.setForeground(Color.black);
        jLabel79.setForeground(Color.black);
        jLabel80.setForeground(Color.black);
    }//GEN-LAST:event_myPanelPush20MouseExited

    private void myPanelPush24MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush24MouseEntered
        myPanelPush24.setBackgroundColor(Color.black);
        jLabel94.setForeground(Color.white);
        jLabel95.setForeground(Color.white);
        jLabel96.setForeground(Color.white);
    }//GEN-LAST:event_myPanelPush24MouseEntered

    private void myPanelPush24MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_myPanelPush24MouseExited
        myPanelPush24.setBackgroundColor(Color.white);
        jLabel94.setForeground(Color.black);
        jLabel95.setForeground(Color.black);
        jLabel96.setForeground(Color.black);
    }//GEN-LAST:event_myPanelPush24MouseExited

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        selectTab3();
    }//GEN-LAST:event_tableMouseClicked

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
            java.util.logging.Logger.getLogger(test_3.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(test_3.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(test_3.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(test_3.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new test_3().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel ChinhSuaThongTin;
    private javax.swing.JPanel HienThiThongTin;
    private Test.MyPanelPush1 btnCancel;
    private Test.MyPanelPush1 btnSave1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel100;
    private javax.swing.JLabel jLabel101;
    private javax.swing.JLabel jLabel102;
    private javax.swing.JLabel jLabel103;
    private javax.swing.JLabel jLabel104;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel56;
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
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel85;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel94;
    private javax.swing.JLabel jLabel95;
    private javax.swing.JLabel jLabel96;
    private javax.swing.JLabel jLabel97;
    private javax.swing.JLabel jLabel98;
    private javax.swing.JLabel jLabel99;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel35;
    private javax.swing.JPanel jPanel36;
    private javax.swing.JPanel jPanel37;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JPanel jPanel39;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel40;
    private javax.swing.JPanel jPanel41;
    private javax.swing.JPanel jPanel42;
    private javax.swing.JPanel jPanel43;
    private javax.swing.JPanel jPanel44;
    private javax.swing.JPanel jPanel45;
    private javax.swing.JPanel jPanel46;
    private javax.swing.JPanel jPanel47;
    private javax.swing.JPanel jPanel48;
    private javax.swing.JPanel jPanel49;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JLabel lblHinh;
    private Test.MyPanel myPanel1;
    private Test.MyPanel myPanel11;
    private Test.MyPanel myPanel12;
    private Test.MyPanel myPanel13;
    private Test.MyPanel myPanel14;
    private Test.MyPanel myPanel15;
    private Test.MyPanel myPanel16;
    private Test.MyPanel myPanel17;
    private Test.MyPanel myPanel18;
    private Test.MyPanel myPanel2;
    private Test.MyPanel myPanel3;
    private Test.MyPanel myPanel4;
    private Test.MyPanel myPanel5;
    private Test.MyPanelPush myPanelPush1;
    private Test.MyPanelPush myPanelPush10;
    private Test.MyPanelPush1 myPanelPush11;
    private Test.MyPanelPush1 myPanelPush110;
    private Test.MyPanelPush1 myPanelPush111;
    private Test.MyPanelPush1 myPanelPush112;
    private Test.MyPanelPush1 myPanelPush115;
    private Test.MyPanelPush1 myPanelPush116;
    private Test.MyPanelPush1 myPanelPush12;
    private Test.MyPanelPush1 myPanelPush13;
    private Test.MyPanelPush1 myPanelPush14;
    private Test.MyPanelPush1 myPanelPush15;
    private Test.MyPanelPush myPanelPush16;
    private Test.MyPanelPush myPanelPush17;
    private Test.MyPanelPush myPanelPush18;
    private Test.MyPanelPush1 myPanelPush19;
    private Test.MyPanelPush myPanelPush2;
    private Test.MyPanelPush1 myPanelPush20;
    private Test.MyPanelPush myPanelPush23;
    private Test.MyPanelPush1 myPanelPush24;
    private Test.MyPanelPush1 myPanelPush25;
    private Test.MyPanelPush myPanelPush3;
    private Test.MyPanelPush1 myPanelPush31;
    private Test.MyPanelPush myPanelPush4;
    private Test.MyPanelPush myPanelPush5;
    private Test.MyPanelPush myPanelPush6;
    private Test.MyPanelPush myPanelPush7;
    private Test.MyPanelPush myPanelPush8;
    private Test.MyPanelPush myPanelPush9;
    private com.raven.swing.PanelBorder panelBorder1;
    private com.raven.swing.PanelBorder panelBorder3;
    private com.raven.swing.PanelBorder panelBorder4;
    private com.raven.swing.PanelBorder panelBorder5;
    private com.raven.swing.PanelBorder panelBorder7;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JScrollPane spTable2;
    private javax.swing.JScrollPane spTable3;
    private javax.swing.JScrollPane spTable4;
    private javax.swing.JScrollPane spTable6;
    private javax.swing.JPanel tab11;
    private com.raven.swing.Table table;
    private com.raven.swing.Table table2;
    private com.raven.swing.Table table3;
    private com.raven.swing.Table tableSanPham;
    private com.raven.swing.Table tblNhanVien;
    private javax.swing.JTextField txtANH;
    private javax.swing.JTextField txtDIACHI;
    private javax.swing.JLabel txtDiaChi;
    private javax.swing.JLabel txtDiaChi1;
    private javax.swing.JTextField txtEMAIL;
    private javax.swing.JLabel txtEmail;
    private javax.swing.JLabel txtEmail1;
    private javax.swing.JTextField txtGHICHU;
    private javax.swing.JLabel txtID1;
    private javax.swing.JPasswordField txtMATKHAU;
    private javax.swing.JLabel txtMatKhau;
    private javax.swing.JLabel txtMatKhau1;
    private javax.swing.JPasswordField txtNhapLaiMatKhau1;
    private javax.swing.JTextField txtSODT;
    private javax.swing.JLabel txtSoDT;
    private javax.swing.JLabel txtSoDT1;
    private javax.swing.JTextField txtTEN;
    private javax.swing.JLabel txtTen;
    private javax.swing.JLabel txtTen1;
    private javax.swing.JLabel txtTen2;
    private javax.swing.JLabel txtTrangThai1;
    private javax.swing.JTextField txtVAITRO;
    private javax.swing.JLabel txtVaiTro;
    private javax.swing.JLabel txtVaiTro1;
    // End of variables declaration//GEN-END:variables
}
