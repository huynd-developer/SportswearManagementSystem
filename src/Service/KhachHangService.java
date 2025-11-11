/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.KhachHang;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author huy
 */
public class KhachHangService {

    static String connectionUrl = "jdbc:sqlserver://LAPTOP-72OHVR0C:1433;databaseName=QLBH;user=sa;password=123;trustServerCertificate=true";
    static String getAllQuery = "select makh,ten,email,so_dien_thoai,dia_chi,trang_thai,gioi_tinh,avatar_url from KHACHHANG";
    static String insertQuery = "INSERT INTO KHACHHANG (makh, ten, email, so_dien_thoai, dia_chi, trang_thai, gioi_tinh, avatar_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    static String updateQuery = "update KHACHHANG set ten = ?, email = ?,so_dien_thoai = ?,dia_chi = ?,trang_thai =?,gioi_tinh = ?,avatar_url = ? where makh = ?";
    static String checkEmailQuery = "select * from KHACHHANG where email = ? and makh <> ?";
    static String checkMaQuery = "select * from KHACHHANG where makh = ?";
    static String deleteQuery = "delete from KHACHHANG where makh = ?";

    public static ArrayList<KhachHang> getALLKH() {
        ArrayList<KhachHang> khachhangs = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(getAllQuery)) {
            ResultSet rs = stm.executeQuery();
            while (rs.next()) {
                KhachHang kh = new KhachHang();
                kh.setId(rs.getString("makh"));
                kh.setTen(rs.getString("ten"));
                kh.setEmail(rs.getString("email"));
                kh.setSdt(rs.getString("so_dien_thoai"));
                kh.setDiaChi(rs.getString("dia_chi"));
                kh.setTrangThai(rs.getString("trang_thai"));
                kh.setAnh(rs.getString("avatar_url"));
                boolean gioiTinh = rs.getBoolean("gioi_tinh");
                kh.setGioiTinh(gioiTinh ? "Nam" : "Nữ");
                khachhangs.add(kh);
            }
            return khachhangs;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean insertKH(String maKH, String ten, String email, String sdt, String diaChi, String trangThai, String gioiTinh, String anh) {
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(insertQuery)) {
            stm.setString(1, maKH);
            stm.setString(2, ten);
            stm.setString(3, email);
            stm.setString(4, sdt);
            stm.setString(5, diaChi);
            stm.setString(6, trangThai);
            stm.setBoolean(7, gioiTinh.equalsIgnoreCase("Nam"));
            stm.setString(8, anh);
            int row = stm.executeUpdate();
            return row > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean updateKH(String ten, String email, String sdt, String diaChi, String trangThai, String gioiTinh, String anh, String ma) {
        ArrayList<KhachHang> khachhangs = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(updateQuery)) {
            stm.setString(1, ten);
            stm.setString(2, email);
            stm.setString(3, sdt);
            stm.setString(4, diaChi);
            stm.setString(5, trangThai);
            stm.setBoolean(6, gioiTinh.equalsIgnoreCase("Nam"));
            stm.setString(7, anh);
            stm.setString(8, ma);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public static boolean delete(String ma) {
        ArrayList<KhachHang> khachhangs = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(deleteQuery)) {
            stm.setString(1, ma);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean checkEmail(String email, String maKH) {
        ArrayList<KhachHang> khachhangs = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkEmailQuery)) {
            stm.setString(1, email);
            stm.setString(2, maKH);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean checkMa(String maKH) {
        ArrayList<KhachHang> khachhangs = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkMaQuery)) {
            stm.setString(1, maKH);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
