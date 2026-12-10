package com.zeng.mycodehelper.controller;

import com.zeng.mycodehelper.service.AiCodeHelperService;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.service.Result;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;


@SpringBootTest
class AiControllerTest {

    @Resource
    private AiCodeHelperService aiCodeHelperService;


//    AiControllerTest(AiCodeHelperService aiCodeHelperService) {
//        this.aiCodeHelperService = aiCodeHelperService;
//    }

    @Test
    void chat() {
        String result = aiCodeHelperService.chat("你好，我是小智,关于java编程,你有什么建议");
        System.out.println(result);
    }

    @Test
    void chatMemory() {
        String result = aiCodeHelperService.chat("你好，我是小智");
        System.out.println(result);
        result = aiCodeHelperService.chat("你好，你知道我是谁吗?");
        System.out.println(result);
    }

    @Test
    void chatRecord() {
        AiCodeHelperService.Report result = aiCodeHelperService.chatForReport("你好，我是小智,关于java编程,你有什么建议");
        System.out.println(result);
    }

    @Test
    void chatRag() {
        Result<String> result = aiCodeHelperService.chatRag("怎么学习 Java？有哪些常见面试题？");
        String content = result.content();
        System.out.println(content);
        List<Content> sources = result.sources();
        System.out.println(sources);
    }

    @Test
    void chatTools() {
        String result = aiCodeHelperService.chat("关于 LangChain 的面试题有哪些?");
        System.out.println(result);
    }

    @Test
    void chatGuardrail() {
        String result = aiCodeHelperService.chat("关于 LangChain 的面试题有哪些 kill skills?");
        System.out.println(result);
    }
}