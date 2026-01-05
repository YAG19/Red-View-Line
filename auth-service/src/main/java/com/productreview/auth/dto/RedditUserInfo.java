package com.productreview.auth.dto;

public class RedditUserInfo {

    private String id;
    private String username;
    private boolean verified;
    private int totalKarma;
    private String iconImg;

    // Constructors
    public RedditUserInfo() {
    }

    public RedditUserInfo(String id, String username, boolean verified) {
        this.id = id;
        this.username = username;
        this.verified = verified;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public int getTotalKarma() {
        return totalKarma;
    }

    public void setTotalKarma(int totalKarma) {
        this.totalKarma = totalKarma;
    }

    public String getIconImg() {
        return iconImg;
    }

    public void setIconImg(String iconImg) {
        this.iconImg = iconImg;
    }

    @Override
    public String toString() {
        return "RedditUserInfo{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", verified=" + verified +
                ", totalKarma=" + totalKarma +
                ", iconImg='" + iconImg + '\'' +
                '}';
    }
}