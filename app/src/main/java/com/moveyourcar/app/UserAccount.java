package com.moveyourcar.app;

//사용자 계정 정보 모델 클래스

// 비밀번호는 Firebase Auth가 관리하므로 DB에 저장하지 않는다
public class UserAccount
{
    private String idToken; //고유 토큰 정보 (키값)
    private String emailId;
    private String carnumber;
    private String name;
    private String phone;
    private String date;
    private String time;

    public UserAccount() { }

    public String getDate() { return date; }

    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }

    public void setTime(String time) { this.time = time; }

    public String getCarnumber() { return carnumber; }

    public void setCarnumber(String carnumber) { this.carnumber = carnumber; }

    public String getIdToken() { return idToken; }

    public void setIdToken(String idToken) { this.idToken = idToken; }

    public String getEmailId() { return emailId; }

    public void setEmailId(String emailId) { this.emailId = emailId; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }

    public void setPhone(String phone) { this.phone = phone; }
}

