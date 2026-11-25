package ch.massimo.ragassistant.service;

import ch.massimo.ragassistant.model.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Chat service logic
 */
@Service
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * Answer a question
     * @param question : (String) question asked by the user
     * @return : (ChatResponse) chat response based on the question
     */
    public ChatResponse answer(String question) {
        long time = System.currentTimeMillis();

        String answer = chatClient.prompt()
                .user(question)
                .call()
                .content();

        log.info("Answer took " + (System.currentTimeMillis() - time) + "ms");

        return new ChatResponse(
                answer,
                List.of()
        );
    }
}
