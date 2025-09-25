package org.example.bean;

import lombok.Data;
import lombok.ToString;
//创建持久层对象，数据库表所对应的,也就是实体类。
@Data//获取setter和getter方法
@ToString//获取toString方法相当于输出字段
public class ChatRecord {
    private String id;
    private String content;
    private String chatType;
    private String chatTime;
    private String familyMember;
}
