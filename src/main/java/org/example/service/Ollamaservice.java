package org.example.service;

import org.springframework.ai.chat.ChatResponse;
import reactor.core.publisher.Flux;

import java.util.List;

public interface  Ollamaservice {
    public Object ai (String message);

    public Flux<ChatResponse> steam (String message);

    public List<String> steam2 (String message);

    public Void DocterStream (String userId, String message);

    public Void DocterStream1 (String userId, String message);
}
