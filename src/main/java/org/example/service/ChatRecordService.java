package org.example.service;

import org.example.bean.ChatRecord;
import org.example.utils.ChatTyoeEnum;

public interface ChatRecordService  {
    public void saveChatRecord(String userId, String message, ChatTyoeEnum chatTyoeEnum);

}
