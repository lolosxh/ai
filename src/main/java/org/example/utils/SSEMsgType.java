package org.example.utils;
// 消息类型枚举
public enum SSEMsgType {
    MESSAGE("message","单次发送的普通信息"),
    ADD("add","消息追加，用于流式stream推送"),
    FINISH("finish","结束，用于结束"),
    DONE("done","完成，用于结束");
    public final String type;
    public final String value;
    SSEMsgType(String type, String value) {
        this.type = type;
        this.value = value;
    }
}
