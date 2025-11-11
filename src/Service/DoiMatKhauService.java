/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.DoiMatKhau;
import java.util.ArrayList;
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
public class DoiMatKhauService {

    static String connectionUrl = "jdbc:sqlserver://LAPTOP-72OHVR0C:1433;databaseName=QLBH;user=sa;password=123;trustServerCertificate=true";
    static String checkSua = "select * from ACCOUNT where email = ? and phone_number = ? and mat_khau = ?";
    static String updateQuery = "update ACCOUNT set mat_khau = ? where email = ? and phone_number = ?";
    public static boolean checkEmail(String email,String sdt,String mk){
        ArrayList<DoiMatKhau> doimk = new ArrayList<>();
        try(Connection con = DriverManager.getConnection(connectionUrl);PreparedStatement stm = con.prepareStatement(checkSua)) {
            stm.setString(1, email);
            stm.setString(2, sdt);
            stm.setString(3, mk);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public static boolean updateMK(String mk,String email,String sdt){
        ArrayList<DoiMatKhau> doimk = new ArrayList<>();
        try(Connection con = DriverManager.getConnection(connectionUrl);PreparedStatement stm = con.prepareStatement(updateQuery)) {
            stm.setString(1, mk);
            stm.setString(2, email);
            stm.setString(3, sdt);
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
