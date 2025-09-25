package org.example.utils;

public enum ChatTyoeEnum {
    UESR("user","用户发的内容"),
    BOT("bot","bot的回复内容");
    public final String type;
    public final String value;
    ChatTyoeEnum(String type, String value) {
        this.type = type;
        this.value = value;
    }
}
