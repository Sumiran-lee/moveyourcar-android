package com.moveyourcar.app;

public class Chat {

    private String id;
    private String text;
    private String name;
    private String photoUrl;
    private String imageUrl;
    private String Uid;

    public Chat () {}

    public String getId() { return id; }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getUid() { return Uid; }

    public void setUid(String uid) { Uid = uid; }
}
