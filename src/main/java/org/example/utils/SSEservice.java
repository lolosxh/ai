package org.example.utils;                      // 包名：工具/基础设施类通常放在 utils

import lombok.extern.slf4j.Slf4j;               // Lombok 的日志注解，自动生成 log 变量
import org.springframework.beans.factory.annotation.Autowired; // 未使用：可删除
import org.springframework.stereotype.Service;  // 未使用：可删除（若做成 Spring Bean，需要 @Service）
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter; // Spring MVC 的 SSE 对象

import java.util.Map;                           // Map 接口
import java.util.concurrent.ConcurrentHashMap;  // 并发安全的 Map 实现（适合多线程环境）
import java.util.concurrent.atomic.AtomicInteger; // 原子整型，线程安全计数器
import java.util.function.Consumer;             // 函数式接口：接收一个参数无返回值（用于 onError 回调）

@Slf4j                                          // 生成：private static final Logger log = ...
public class SSEservice {                       // 类名：建议改为 SSEService（驼峰+Service 约定）
    private static Map<String, SseEmitter> sseClients = new ConcurrentHashMap<>(); // 全局连接池：userId -> SseEmitter
    private static AtomicInteger onlineCount = new AtomicInteger(0);               // 在线连接数（线程安全）

    public static SseEmitter connect(String userId){   // 建立 SSE 连接，返回给控制器写回给浏览器
        // 创建一个sseEmitter,设置超时时间为0永不过期，默认30秒。超时未完成任务抛出异常
        SseEmitter sseEmitter = new SseEmitter(0L);    // 0L 表示不在服务器端超时（注意网关/浏览器仍可能断开）
        sseEmitter.onCompletion(completionCallback(userId)); // 连接正常结束回调：清理资源
        sseEmitter.onError(errorCallback(userId));     // 连接异常回调：清理资源
        sseEmitter.onTimeout(timeoutCallback(userId)); // 连接超时回调：清理资源（0L 通常不会触发）
        sseClients.put(userId, sseEmitter);            // 保存到连接池
        onlineCount.getAndIncrement();                 // 在线数 +1（原子操作）
        log.info("sse连接成功，用户id为：{}", userId);     // 打日志
        return sseEmitter;                             // 返回给 Controller：直接作为响应体（text/event-stream）
    }
    /**
     * 发送sse单条消息
     * @param userId
     * @param message
     * @param type
     */
    public static void sendMessage(String userId, String message, SSEMsgType type){ // 单播：发给某个用户
        SseEmitter sseEmitter = sseClients.get(userId); // 从连接池取出该用户的 SseEmitter
        if(sseEmitter != null){
            try {
                SseEmitter.SseEventBuilder event = SseEmitter.event() // 构建一个 SSE 事件
                        .id(userId)                                   // 事件 ID（通常建议用递增ID而不是 userId）
                        .data(message)                                // 事件数据（默认文本/可序列化对象）
                        .name(type.type);                             // 事件名称（客户端可按 name 过滤）
                sseEmitter.send(event);                               // 发送事件到浏览器
            } catch (Exception e) {
                log.error("sse发送消息失败，用户id为：{}", userId); // 出错打印日志（建议把异常对象也打出来）
                removeConnection(userId);                            // 发送失败通常表示连接已断，移除连接池并计数 -1
            }
        }
    }
    /**
     * 向所有用户发送SSE消息
     * @param message 要发送的消息内容
     */
    public static void sendMessageToAllUser(String message){         // 广播：给所有在线用户发
        // 遍历所有SSE连接客户端
        for (Map.Entry<String, SseEmitter> entry : sseClients.entrySet()) {// entrySet 遍历 key/value
            String key = entry.getKey();                             // 当前用户 ID
//            SseEmitter value = entry.getValue();                   // 注释掉的局部变量（无用）
            if(key.equals(key)){                                     // 恒等为 true 的条件：无意义（应该删除）
                try {
                    // 发送SSE事件消息
                    entry.getValue().send(
                            SseEmitter.event()
                                    .id(key)                         // 事件 ID（同上：更推荐使用递增ID）
                                    .data(message)                   // 事件数据
                                    .name(SSEMsgType.MESSAGE.type)   // 事件名称固定为 MESSAGE
                    );
                }catch (Exception e){
                    log.error("sse发送消息失败，用户id为：{}", key);   // 某个用户发送失败
                    removeConnection(key);                           // 清理该连接
                }
            }
        }
    }

    /**
     * 停止sse服务
     * @param UserId
     */
    public static void  stopServers(String UserId){                  // 命名建议：stopServer / disconnect（单数），参数名用 userId
        SseEmitter sseEmitter =sseClients.get(UserId);              // 从连接池取
        if(sseEmitter != null){
            // 关闭sse连接complete表示完成，不再接收数据，断开链接
            sseEmitter.complete();                                  // 主动关闭（会触发 onCompletion 回调）
            removeConnection(UserId);                               // 再做一次兜底清理（与 onCompletion 类似）
            log.info("sse连接关闭成功，用户id为：{}", UserId);
        }else {
            log.info("sse连接不存在，用户id为：{}", UserId);         // 没这个用户的连接
        }
    }
    /**
     * sse连接完成后回调
     * @param userid
     * @return
     */
    private static Runnable completionCallback(String userid){       // 提供给 onCompletion 的 Runnable
        return () -> {
            log.info("sse连接完成并关闭，用户id为：{}", userid);       // 正常完成
            removeConnection(userid);                                // 清理连接池 + 计数 -1
        };
    }
    /**
     * sse连接异常回调
     * @param userid
     * @return
     */
    private static Consumer<Throwable> errorCallback(String userid){ // 提供给 onError 的 Consumer<Throwable>
        return Throwable -> {                                        // 这里把形参命名为 Throwable（大写）容易与类名混淆
            log.info("sse连接发生异常，用户id为：{}", userid);          // 建议把异常对象也打印出来便于排查
            removeConnection(userid);                                // 清理
        };
    }

    /**
     * sse连接超时回调
     * @param userid
     * @return
     */
    private static Runnable timeoutCallback(String userid){          // 提供给 onTimeout 的 Runnable
        return () -> {
            log.info("sse连接超时，用户id为：{}", userid);              // 超时（0L 基本不会在服务端触发）
            removeConnection(userid);                                // 清理
        };
    }
    private static void removeConnection(String userid){             // 公共清理逻辑：移除连接并在线数 -1
        if(sseClients.containsKey(userid)){                          // 先判断是否存在（避免重复 -1）
            sseClients.remove(userid);                               // 从连接池移除
            log.info("sse连接已移除，用户id为：{}", userid);
            onlineCount.getAndDecrement();                           // 在线数 -1（原子操作）
        }
    }
    /**
     * 获取当前sse连接数
     * @return
     */
    public static int getOnlineCount(){                              // 在线数查询
        return onlineCount.intValue();                               // 返回 int
    }
}
