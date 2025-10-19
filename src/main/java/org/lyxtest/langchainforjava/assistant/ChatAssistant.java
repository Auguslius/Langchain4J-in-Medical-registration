package org.lyxtest.langchainforjava.assistant;


import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

@AiService(
    wiringMode = EXPLICIT,
    chatModel = "openAiChatModel", // 这里指定chatModel
    chatMemoryProvider = "chatMemoryProvider",
    tools = "appointmentTools",
    contentRetriever = "contentRetriever" //配置向量存储
)
public interface ChatAssistant {
    /**
     * 分离聊天记录
     * @param memoryId 聊天id
     * @param message 用户消息
     * @return
     */

    @SystemMessage(fromResource = "prompt.txt")
    String chat(@MemoryId Long memoryId, @UserMessage String message);

//    @SystemMessage(fromResource = "system-prompt-template.txt")
//    String chat2(
//            @MemoryId int memoryId,
//            @UserMessage String Message,
//            @V("messageId") int messageId,
//            @V("age") int age);
}