// 用户注册入参
package com.canteen.dto;

/**
 * 用户注册入参DTO
 */
public class UserRegisterDTO {
    private String phone;    // 手机号
    private String password; // 密码
    private String username;     // 用户名
    private Integer userType; // 用户类型（1-学生，2-商家）
    private String studentId; // 学号（学生专用）
    private String merchantId; // 商家ID（商家专用）

    // Getters and Setters
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }
}
