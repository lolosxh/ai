package org.example.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor//获取有参构造方法
@NoArgsConstructor//获取无参构造方法
public class ChatBean {
    private String currentUserName;
    private String message;
}
