package com.salesagent.controller;

import com.salesagent.dto.ChatRequest;
import com.salesagent.dto.ChatResponse;
import com.salesagent.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @Value("${app.ai.mode:demo}")
    private String aiMode;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request) {
        String answer = agentService.askQuestion(request.getQuestion());

        ChatResponse response = new ChatResponse();

        response.setAnswer(answer);
        response.setMode(aiMode);

        System.out.println("Final Answer: " + response.getAnswer());
        System.out.println("Final Mode: " + response.getMode());

        return ResponseEntity.ok(response);

//        String answer = agentService.askQuestion(request.getQuestion());
//
//        ChatResponse response = new ChatResponse(answer, aiMode);
//
//        return ResponseEntity.ok(response);

//        String answer = agentService.askQuestion(
//                request.getQuestion()
//        );
//
//        ChatResponse response = new ChatResponse(
//                answer,
//                aiMode
//        );
//
//        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok(
                "Sales Operations AI Agent is running"
        );
    }

}
