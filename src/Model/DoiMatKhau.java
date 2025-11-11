/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author huy
 */
public class DoiMatKhau {
    String email;
    String sdt;
    String mkCu;
    String mkMoi;
    String nhapLai;

    public DoiMatKhau() {
    }

    public DoiMatKhau(String email, String sdt, String mkCu, String mkMoi, String nhapLai) {
        this.email = email;
        this.sdt = sdt;
        this.mkCu = mkCu;
        this.mkMoi = mkMoi;
        this.nhapLai = nhapLai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getMkCu() {
        return mkCu;
    }

    public void setMkCu(String mkCu) {
        this.mkCu = mkCu;
    }

    public String getMkMoi() {
        return mkMoi;
    }

    public void setMkMoi(String mkMoi) {
        this.mkMoi = mkMoi;
    }

    public String getNhapLai() {
        return nhapLai;
    }

    public void setNhapLai(String nhapLai) {
        this.nhapLai = nhapLai;
    }
    
}
