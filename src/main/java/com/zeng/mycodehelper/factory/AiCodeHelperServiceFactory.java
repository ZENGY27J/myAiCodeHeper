package com.zeng.mycodehelper.factory;

import com.zeng.mycodehelper.guardrail.SafeInputGuardrail;
import com.zeng.mycodehelper.service.AiCodeHelperService;
import com.zeng.mycodehelper.tools.InterviewQuestionTool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiCodeHelperServiceFactory {

//    @Resource
    private final ChatModel myQwenChatModel;

    private final StreamingChatModel qwenStreamingChatModel;

    private final ContentRetriever contentRetriever;

    public AiCodeHelperServiceFactory(@Qualifier("myQwenChatModel") ChatModel myQwenChatModel,
                                      @Qualifier("qwenStreamingChatModel") StreamingChatModel qwenStreamingChatModel,
                                      @Qualifier("contentRetriever") ContentRetriever contentRetriever) {
        this.myQwenChatModel = myQwenChatModel;
        this.qwenStreamingChatModel = qwenStreamingChatModel;
        this.contentRetriever = contentRetriever;
    }


    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        // 会话记忆
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);

        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class)
                .inputGuardrails(new SafeInputGuardrail())
                .chatMemory(chatMemory)
                .chatMemoryProvider(memoryId ->
                        MessageWindowChatMemory.withMaxMessages(10))//每个会话独立存储
                .chatModel(myQwenChatModel)
                .streamingChatModel(qwenStreamingChatModel)
                .contentRetriever(contentRetriever)
//                .tools(new InterviewQuestionTool())
                .build();
        return aiCodeHelperService;
    }
}
