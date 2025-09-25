package org.example.controller;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.bean.ChatBean;
import org.example.service.Ollamaservice;
import org.example.utils.SSEMsgType;
import org.example.utils.SSEservice;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.StreamingChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.view.ContentNegotiatingViewResolver;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@RestController
@RequestMapping("ollama")
public class ollamacontroller {
    @Autowired
    private OllamaChatClient client;
    @Autowired
    private ContentNegotiatingViewResolver contentNegotiatingViewResolver;
    @Resource//@Autowired
    private Ollamaservice service;//传入服务类


    //同步输出，当前页面会卡住，直到所有输出输出完才返回给页面
    @GetMapping("/ai/chat")
    public Object ai(@RequestParam String message) {
        return client.call(message);
    }

    //流式输出
    @GetMapping("/ai/stream1")
    public Flux<ChatResponse> steam(@RequestParam String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        Flux<ChatResponse> responseFlux = client.stream(prompt);
        return responseFlux;
    }


/**
 * 处理AI流式响应的接口方法
 * @param message 用户输入的消息内容
 * @return 包含AI响应内容的字符串列表
 */
//stram流只实现了服务端，浏览器无法接收，sse没有完成。
    @GetMapping("/ai/stream2")
    public List<String> steam2 (@RequestParam String message){
        // 创建用户消息提示对象
        Prompt prompt =new Prompt(new UserMessage(message));
        // 发起流式请求获取响应
        Flux<ChatResponse> responseFlux =client.stream(prompt);
        // 处理流式响应数据，提取内容并收集为列表
        List <String> list = responseFlux.toStream().map(
                     chatResponse -> {
                         String content =chatResponse.getResult().getOutput().getContent();
                         System.out.println(content);
                         return content;
                     }).collect(Collectors.toList());

        return list;
    }
    @GetMapping("/ai/chatv2")
    public Object aiv2(@RequestParam String message) {
        return service.ai( message);
    }

    //流式输出
    @GetMapping("/ai/stream1v2")
    public Flux<ChatResponse> steamv2(@RequestParam String message) {
        return service.steam( message);
    }


    /**
     * 处理AI流式响应的接口方法
     * @param message 用户输入的消息内容
     * @return 包含AI响应内容的字符串列表
     */
//stram流只实现了服务端，浏览器无法接收，sse没有完成。
    @GetMapping("/ai/stream2v2")
    public List<String> steam2v2 (@RequestParam String message){

        return service.steam2( message);
    }

    @PostMapping ("/ai/docter/stream")
    public Void DocterStream (@RequestBody ChatBean chatBean){
        log.info("开始处理");
        String message = chatBean.getMessage();
        log.info("用户输入：{}", message);
        String userId = chatBean.getCurrentUserName();


        service.DocterStream(userId, message);
        return null;
    }

    @PostMapping(value = "/ai/docter/stream1", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter DocterStream1(@RequestBody ChatBean chatBean) {
        log.info("开始处理");
        String message = chatBean.getMessage();
        String userId = chatBean.getCurrentUserName();

        // 创建 emitter（超时时间设置为 0，表示不过期）
        SseEmitter emitter = SSEservice.connect(userId);

        // 保存连接（SSEservice 里维护 Map<String, SseEmitter>）


        // 调用 service 开始推送
        service.DocterStream1(userId, message);

        return emitter;
    }


}
//http://127.0.0.1:8080/ollama/ai/chat?message=%E5%93%88%E5%93%88
//http://127.0.0.1:8080/ollama/ai/stream1?message=%E5%93%88%E5%93%88