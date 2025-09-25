package org.example.controller;

import lombok.extern.slf4j.Slf4j;

import org.example.utils.SSEMsgType;
import org.example.utils.SSEservice;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@RestController
@RequestMapping("sse")
public class SSEController {
    /**
     * 创建sse连接
     *
     * @param userId
     * @return
     */
    @GetMapping(path = "/connect", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})// 指定返回的媒体类型为SSE
    public SseEmitter connect(@RequestParam String userId) {
        return SSEservice.connect(userId);
    }
/**
     * 发送单条消息
     *
     * @param userId
     * @param message
     * @return
     */
    @GetMapping( "/send")
    public Object send(@RequestParam String userId, @RequestParam String message) {//使用@RequestParam要注意参数名是要保持一致的，否则会找不到参数
        SSEservice.sendMessage(userId, message, SSEMsgType.MESSAGE);
        return "success";
    }
    /**
     * 发送所有用户消息
     *
     *
     * @param message
     * @return
     */
    @GetMapping( "/sendAll")
    public Object sendAll(@RequestParam String message) {
        SSEservice.sendMessageToAllUser(message);
        return "success";
    }
    /**
     * 停止sse连接
     *
     * @param userId
     * @return
     */
    @GetMapping( "/stop")
    public Object stop(@RequestParam String userId) {
        SSEservice.stopServers(userId);
        return "success";
    }
    /**
     * 模拟流式传输
     *
     * @param userId
     * @param message
     * @return
     */
    @GetMapping("/sendMessageAdd")
    public Object sendMessageAdd(@RequestParam String userId, @RequestParam String message) throws Exception{
        for (int i=0;i<10;i++){
            Thread.sleep(200);
            SSEservice.sendMessage(userId, message+"--"+i, SSEMsgType.ADD);
        }
        SSEservice.sendMessage(userId, message, SSEMsgType.ADD);
        return "success";
    }
    /**
     * 获取当前sse连接数
     *
     * @return
     */
    @GetMapping("onlineCount")
    public Object onlineCount() {
        return SSEservice.getOnlineCount();
    }
}
