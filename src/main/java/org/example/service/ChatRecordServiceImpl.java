package org.example.service;

import jakarta.annotation.Resource;
import org.example.bean.ChatRecord;
import org.example.mapper.ChatRecordMapper;
import org.example.utils.ChatTyoeEnum;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ChatRecordServiceImpl implements ChatRecordService {
    @Resource
    private ChatRecordMapper chatRecordMapper;

    @Override
    public void saveChatRecord(String userId, String message, ChatTyoeEnum chatTyoeEnum) {
        ChatRecord chatRecord  = new ChatRecord();
        chatRecord.setFamilyMember(userId);
        chatRecord.setContent(message);
        chatRecord.setChatType(chatTyoeEnum.type);
        chatRecord.setChatTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        chatRecordMapper.insert(chatRecord);

    }
}
