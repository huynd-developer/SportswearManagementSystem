/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.SanPham;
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
public class SanPhamService {

    static String connectionUrl = "jdbc:sqlserver://LAPTOP-72OHVR0C:1433;databaseName=QLBH;user=sa;password=123;trustServerCertificate=true";
    static String getAllQuery = "select ma,ten,code,hang,gia,size,so_luong,tinh_trang,avatar_url from SANPHAM";
    static String insertQuery = "INSERT INTO SANPHAM(ma, ten, code, hang, gia, size, so_luong, tinh_trang, avatar_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    static String updateQuery = "update SANPHAM set ten = ?,code = ?,hang = ?,gia = ?, size = ?,so_luong = ?,tinh_trang = ?,avatar_url = ? where ma = ?";
    static String checkCodeQuery = "select * from SANPHAM where code = ? and ma <> ?";
    static String checkMaQuery = "select * from SANPHAM where ma = ?";
    static String deleteQuery = "delete from SANPHAM where ma = ?";
    static String searchQuery = "SELECT ma, ten, code, hang, gia, size, so_luong, tinh_trang, avatar_url FROM SANPHAM WHERE ten LIKE ?";

    public static ArrayList<SanPham> getALLSP() {
        ArrayList<SanPham> sanPhams = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(getAllQuery)) {
            ResultSet rs = stm.executeQuery();
            while (rs.next()) {
                SanPham sp = new SanPham();
                sp.setMa(rs.getString("ma"));
                sp.setTen(rs.getString("ten"));
                sp.setCode(rs.getString("code"));
                sp.setThuongHieu(rs.getString("hang"));
                sp.setGia(rs.getInt("gia"));
                sp.setSize(rs.getString("size"));
                sp.setSoLuong(rs.getInt("so_luong"));
                sp.setTrangThai(rs.getInt("tinh_trang") == 1 ? "Còn hàng" : "Hết hàng");
                sp.setAnh(rs.getString("avatar_url"));
                sanPhams.add(sp);
            }
            return sanPhams;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean insert(String ma, String ten, String code, String hang, int gia, String size, int soLuong, String tinhTrang, String anh) {
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(insertQuery)) {
            stm.setString(1, ma);
            stm.setString(2, ten);
            stm.setString(3, code);
            stm.setString(4, hang);
            stm.setInt(5, gia);
            stm.setString(6, size);
            stm.setInt(7, soLuong);
            stm.setInt(8, tinhTrang.equalsIgnoreCase("Còn hàng") ? 1 : 0);
            stm.setString(9, anh);
            return stm.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static ArrayList<SanPham> searchByName(String name) {
        ArrayList<SanPham> sanPhams = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(searchQuery)) {
            stm.setString(1, "%" + name + "%");
            ResultSet rs = stm.executeQuery();
            while (rs.next()) {
                SanPham sp = new SanPham();
                sp.setMa(rs.getString("ma"));
                sp.setTen(rs.getString("ten"));
                sp.setCode(rs.getString("code"));
                sp.setThuongHieu(rs.getString("hang"));
                sp.setGia(rs.getInt("gia"));
                sp.setSize(rs.getString("size"));
                sp.setSoLuong(rs.getInt("so_luong"));
                sp.setTrangThai(rs.getInt("tinh_trang") == 1 ? "Còn hàng" : "Hết hàng");
                sp.setAnh(rs.getString("avatar_url"));
                sanPhams.add(sp);
            }
            return sanPhams;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean update(String ten, String code, String hang, int gia, String size, int soLuong, String tinhTrang, String avatar, String ma) {
        ArrayList<SanPham> sanPhams = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(updateQuery)) {
            stm.setString(1, ten);
            stm.setString(2, code);
            stm.setString(3, hang);
            stm.setInt(4, gia);
            stm.setString(5, size);
            stm.setInt(6, soLuong);
            stm.setInt(7, tinhTrang.equalsIgnoreCase("Còn hàng") ? 1 : 0);
            stm.setString(8, avatar);
            stm.setString(9, ma);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean delete(String ma) {
        ArrayList<SanPham> sanPhams = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(deleteQuery)) {
            stm.setString(1, ma);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean checkCode(String code,String ma) {
        ArrayList<SanPham> sanPhams = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkCodeQuery)) {
            stm.setString(1, code);
            stm.setString(2, ma);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean checkMa(String ma) {
        ArrayList<SanPham> sanPhams = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkMaQuery)) {
            stm.setString(1, ma);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
