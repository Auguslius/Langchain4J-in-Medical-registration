package org.lyxtest.langchainforjava.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryChatAssistantConfig {
    //消息窗口记忆
    @Bean
    public ChatMemory chatMemory(){
        return MessageWindowChatMemory.withMaxMessages(10);
    }
    //时间窗口记忆
    // @Bean
    // public ChatMemory chatMemory() {
    //     return TimeWindowChatMemory.withMaxDuration(Duration.ofMinutes(5));
    // }
    //全量记忆
    //     @Bean
    // public ChatMemory chatMemory() {
    //     return new SimpleChatMemory();
    // }
}
