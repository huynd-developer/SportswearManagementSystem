/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import static Service.LoginService.checkQuery;
import static Service.LoginService.connectionUrl;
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
public class SignUpService {

    static String connectionUrl = "jdbc:sqlserver://LAPTOP-72OHVR0C:1433;databaseName=QLBH;user=sa;password=123;trustServerCertificate=true";
    static String checkQuery = "select * from ACCOUNT where email = ?";
    static String sql = "INSERT INTO ACCOUNT (manv, ten, email, mat_khau, vai_tro, phone_number, trang_thai) VALUES (?, ?, ?, ?, ?, ?, ?)";
    static String insertQuery = "INSERT INTO ACCOUNT (manv, ten, email, mat_khau, vai_tro, phone_number, trang_thai) VALUES (?, ?, ?, ?, ?, ?, ?)";

    public static boolean checkLogin(String email) {
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkQuery)) {
            stm.setString(1, email);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean signUp(String ten, String email, String matKhau, String phoneNumber) {
        String manv = "NV" + (int) (Math.random() * 10000);
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(insertQuery)) {
            stm.setString(1, manv);
            stm.setString(2, ten);
            stm.setString(3, email);
            stm.setString(4, matKhau);
            stm.setString(5, "user");  
            stm.setString(6, phoneNumber);
            stm.setString(7, "active");
            int row = stm.executeUpdate();
            return row > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
