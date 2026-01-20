package com.example.mediatest.ui.model;

public class LoginRequest {

    private String password;
    private String loginType;
    private String phoneNum;

    public LoginRequest(String password, String loginType, String phoneNum) {
        this.password = password;
        this.loginType = loginType;
        this.phoneNum = phoneNum;
    }

    public String getPassword() {
        return password;
    }

    public String getLoginType() {
        return loginType;
    }

    public String getPhoneNum() {
        return phoneNum;
    }
}
