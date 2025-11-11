/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.NhanVien;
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
public class NhanVienService {

    static String connectionUrl = "jdbc:sqlserver://LAPTOP-72OHVR0C:1433;databaseName=QLBH;user=sa;password=123;trustServerCertificate=true";
    static String getAllQuery = "select manv, ten,email,mat_khau,vai_tro,phone_number,address,trang_thai,avatar_url from ACCOUNT";
    static String insertQuery = "INSERT INTO ACCOUNT (manv, ten, email, mat_khau, vai_tro, phone_number, address, trang_thai, avatar_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    static String updateQuery = "update ACCOUNT set ten = ?,email = ?,mat_khau = ?,vai_tro = ?,phone_number = ?,address = ?,trang_thai = ?,avatar_url = ? where manv = ?";
    static String deleteQuery = "delete from ACCOUNT where manv = ?";
    static String checkEmailQuery = "select * from ACCOUNT where email = ? and manv <> ?";
    static String checkMaQuery = "select * from ACCOUNT where manv = ?";
    static String searchByNameQuery = "select manv, ten, email, mat_khau, vai_tro, phone_number, address, trang_thai, avatar_url from ACCOUNT where ten like ?";

    public static ArrayList<NhanVien> getALLNV() {
        ArrayList<NhanVien> nhanViens = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(getAllQuery)) {
            ResultSet rs = stm.executeQuery();
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setId(rs.getString("manv"));
                nv.setTen(rs.getString("ten"));
                nv.setEmail(rs.getString("email"));
                nv.setMatKhau(rs.getString("mat_khau"));
                nv.setVaiTro(rs.getString("vai_tro"));
                nv.setSdt(rs.getString("phone_number"));
                nv.setDiaChi(rs.getString("address"));
                nv.setTrangThai(rs.getString("trang_thai"));
                nv.setAnh(rs.getString("avatar_url"));
                nhanViens.add(nv);
            }
            return nhanViens;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static ArrayList<NhanVien> searchByName(String name) {
        ArrayList<NhanVien> nhanViens = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(searchByNameQuery)) {
            stm.setString(1, "%" + name + "%");
            ResultSet rs = stm.executeQuery();
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setId(rs.getString("manv"));
                nv.setTen(rs.getString("ten"));
                nv.setEmail(rs.getString("email"));
                nv.setMatKhau(rs.getString("mat_khau"));
                nv.setVaiTro(rs.getString("vai_tro"));
                nv.setSdt(rs.getString("phone_number"));
                nv.setDiaChi(rs.getString("address"));
                nv.setTrangThai(rs.getString("trang_thai"));
                nv.setAnh(rs.getString("avatar_url"));
                nhanViens.add(nv);
            }
            return nhanViens;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean addNV(String ma,String ten,String email,String mk,String vaiTro,String sdt,String diaChi,String trangThai,String anh) {
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(insertQuery)) {
            stm.setString(1, ma);
            stm.setString(2, ten);
            stm.setString(3, email);
            stm.setString(4, mk);
            stm.setString(5, vaiTro);
            stm.setString(6, sdt);
            stm.setString(7, diaChi);
            stm.setString(8, trangThai);
            stm.setString(9, anh);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean updateNV(String ten, String email, String mk, String vaiTro, String sdt, String diaChi, String trangThai, String anh, String ma) {
        ArrayList<NhanVien> nhanViens = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(updateQuery)) {
            stm.setString(1, ten);
            stm.setString(2, email);
            stm.setString(3, mk);
            stm.setString(4, vaiTro);
            stm.setString(5, sdt);
            stm.setString(6, diaChi);
            stm.setString(7, trangThai);
            stm.setString(8, anh);
            stm.setString(9, ma);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean checkEmail(String email, String ma) {
        ArrayList<NhanVien> nhanViens = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkEmailQuery)) {
            stm.setString(1, email);
            stm.setString(2, ma);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean checkMa(String ma) {
        ArrayList<NhanVien> nhanViens = new ArrayList<>();
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkMaQuery)) {
            stm.setString(1, ma);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean deleteNV(String ma) {
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(deleteQuery)) {
            stm.setString(1, ma);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
