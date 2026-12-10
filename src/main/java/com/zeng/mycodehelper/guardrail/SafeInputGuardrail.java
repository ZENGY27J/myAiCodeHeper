package com.zeng.mycodehelper.guardrail;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;

import java.util.Set;

public class SafeInputGuardrail implements InputGuardrail {

    private static final Set<String> sensitiveWords = Set.of("kill","evil");


    // 检查输入是否有违禁词
    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        // 获取输入,转换为小写,排除大小写敏感
        String inputText = userMessage.singleText().toLowerCase();
        String[] words = inputText.split("\\W+");
        for (String word : words) {
            if (sensitiveWords.contains(word)) {
                return fatal("输入包含敏感词");
            }
        }
        return success();
    }
}
