// 用户登录入参
package com.canteen.dto;

/**
 * 用户登录入参DTO
 */
public class UserLoginDTO {
    private String phone;    // 手机号
    private String password; // 明文密码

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
}