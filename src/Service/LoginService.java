/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.Login;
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
public class LoginService {

    static String connectionUrl = "jdbc:sqlserver://LAPTOP-72OHVR0C:1433;databaseName=QLBH;user=sa;password=123;trustServerCertificate=true";
    static String checkQuery = "select * from ACCOUNT where (email = ? or phone_number = ?) and mat_khau = ?";

    public static boolean checkLogin(String input, String password) {
        try ( Connection con = DriverManager.getConnection(connectionUrl);  PreparedStatement stm = con.prepareStatement(checkQuery)) {
            stm.setString(1, input);
            stm.setString(2, input);
            stm.setString(3, password);
            ResultSet rs = stm.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
