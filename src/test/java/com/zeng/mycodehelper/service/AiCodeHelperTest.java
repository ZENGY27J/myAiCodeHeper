package com.zeng.mycodehelper.service;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiCodeHelperTest {

    @Resource
    private AiCodeHelper aiCodeHelper;

//    private final AiCodeHelper aiCodeHelper;

//    AiCodeHelperTest(AiCodeHelper aiCodeHelper) {
//        this.aiCodeHelper = aiCodeHelper;
//    }

    @Test
    void chat() {
        aiCodeHelper.chat("你好，我是小智");
    }

    @Test
    void chatWithMessage() {
        UserMessage userMessage = UserMessage.from(
                TextContent.from("描述一下图片"),
                ImageContent.from("file:///C:/Users/94505/Pictures/Saved%20Pictures/3.jpg")
        );
        aiCodeHelper.chatWithMessage(userMessage);
    }
}