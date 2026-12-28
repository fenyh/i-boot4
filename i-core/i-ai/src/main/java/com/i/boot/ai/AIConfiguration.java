package com.i.boot.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.model.openai.autoconfigure.OpenAiChatAutoConfiguration;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @author : hui
 * date : 2026/2/14 20:59
 * description :
 */
@Configuration
@Import({OpenAiChatAutoConfiguration.class})
@Slf4j
public class AIConfiguration {


    @Bean(name = "openAiChatClient")
    @ConditionalOnProperty(name = "i.ai.client", havingValue = "openAi", matchIfMissing = true)
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.builder(openAiChatModel).build();
    }

}
