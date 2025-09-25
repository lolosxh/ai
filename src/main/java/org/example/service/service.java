package org.example.service;

import lombok.extern.slf4j.Slf4j;
import org.example.utils.ChatTyoeEnum;
import org.example.utils.SSEMsgType;
import org.example.utils.SSEservice;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;
@Slf4j//日志
@Service// 服务类
public class service implements Ollamaservice{
    @Autowired
    private OllamaChatClient client;
    @Autowired
    private ChatRecordService chatRecordService;
    @Override
    public Object ai(String message) {
        return client.call(message);
    }

    @Override
    public Flux<ChatResponse> steam(String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        Flux<ChatResponse> responseFlux = client.stream(prompt);
        return responseFlux;
    }

    @Override
    public List<String> steam2(String message) {
        // 创建用户消息提示对象
        Prompt prompt =new Prompt(new UserMessage(message));
        // 发起流式请求获取响应
        Flux<ChatResponse> responseFlux =client.stream(prompt);
        // 处理流式响应数据，提取内容并收集为列表
        List <String> list = responseFlux.toStream().map(
                chatResponse -> {
                    String content =chatResponse.getResult().getOutput().getContent();
                    log.info(content);
                    return content;
                }).collect(Collectors.toList());

        return list;
    }

    @Override
    public Void DocterStream (String userId, String message) {
        // 创建用户消息提示对象
        Prompt prompt =new Prompt(new UserMessage(message));
        // 发起流式请求获取响应
        Flux<ChatResponse> responseFlux =client.stream(prompt);
        // 处理流式响应数据，提取内容并收集为列表
        List <String> list = responseFlux.toStream().map(
                chatResponse -> {
                    String content =chatResponse.getResult().getOutput().getContent();
                    SSEservice.sendMessage(userId, content, SSEMsgType.ADD);


                    log.info(content);
                    return content;
                }).collect(Collectors.toList());

                SSEservice.sendMessage(userId, "done", SSEMsgType.DONE);
        return null;
    }
    @Override
    public Void DocterStream1(String userId, String message) {
        //保存用户发送的记录到数据库
        chatRecordService.saveChatRecord(userId, message, ChatTyoeEnum.UESR);
        Prompt prompt = new Prompt(new UserMessage(message));
        // 用于累积 AI 回复的内容
        StringBuilder aiReplyBuilder = new StringBuilder();
        Flux<ChatResponse> responseFlux = client.stream(prompt);
        responseFlux.subscribe(
                chatResponse -> {
                    // 遍历本次返回的所有结果
                    chatResponse.getResults().forEach(result -> {
                        // 取出模型生成的增量内容
                        String delta = result.getOutput().getContent();
                        if (delta != null && !delta.isEmpty()) {
                            // 逐字推送给前端（真正的流式效果）
                            for (char c : delta.toCharArray()) {
                                SSEservice.sendMessage(userId, String.valueOf(c), SSEMsgType.ADD);
                            }
                            // 累积到 AI 回复字符串
                            aiReplyBuilder.append(delta);
                        }
                    });
                },
                error -> {
                    // 出错时推送错误信息并关闭 SSE
                    SSEservice.sendMessage(userId, "error: " + error.getMessage(), SSEMsgType.DONE);
                    SSEservice.stopServers(userId);
                },
                () -> {
                    // 完成时推送 done
                    SSEservice.sendMessage(userId, "done", SSEMsgType.DONE);
//                    SSEservice.stopServers(userId);
                    // 2. 保存 AI 回复（只存文字内容）
                    String aiReply = aiReplyBuilder.toString().trim();
                    if (!aiReply.isEmpty()) {
                        chatRecordService.saveChatRecord(userId, aiReply, ChatTyoeEnum.BOT);
                    }
                }

        );


        return null;
    }


}
