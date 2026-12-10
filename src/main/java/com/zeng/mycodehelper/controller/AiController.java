package com.zeng.mycodehelper.controller;

import com.zeng.mycodehelper.service.AiCodeHelper;
import com.zeng.mycodehelper.service.AiCodeHelperService;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 1. AI对话 chatModel ✅
 * 2. 多模态 ✅
 * 3. 系统提示词 SystemMessage ✅
 * 4. AI Service ✅
 * 5. 会话记忆 chatMemory ✅
 * 6. 结构化输出 ✅
 * 7. RAG 知识库 ✅
 * 8. 工具调用 Tool Calling ✅
 * 9. MCP 协议 ✅
 * 10. Guardrail ✅
 * 11. 可观测性 ✅
 * 12. SSE流式输出 ✅
 */


@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiCodeHelperService aiCodeHelperService;
    private final AiCodeHelper aiCodeHelper;

    public AiController(AiCodeHelperService aiCodeHelperService, AiCodeHelper aiCodeHelper) {
        this.aiCodeHelperService = aiCodeHelperService;
        this.aiCodeHelper = aiCodeHelper;
    }


    @GetMapping("/chat")
    public Flux<ServerSentEvent<String>> chat(int memoryId, String message) {
        return aiCodeHelperService.chatStream(memoryId, message)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

//    @GetMapping("/chatWithMessage")
//    public String chatWithMessage(String message, String path) {
//        UserMessage userMessage = UserMessage.from(
//                TextContent.from(message),
//                ImageContent.from(path)
//        );
//        return aiCodeHelper.chatWithMessage(userMessage);
//    }
}
