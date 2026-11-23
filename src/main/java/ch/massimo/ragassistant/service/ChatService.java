package ch.massimo.ragassistant.service;

import ch.massimo.ragassistant.model.ChatResponse;
import ch.massimo.ragassistant.model.Source;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Chat service logic
 */
@Service
public class ChatService {
    /**
     * Answer a question
     * @param question : (String) question asked by the user
     * @return : (ChatResponse) chat response based on the question
     */
    public ChatResponse answer(String question) {
        // temporary fake answer
        return new ChatResponse(
                "can't answer yet",
                List.of(new Source("fake-doc.pdf", 2))
        );
    }
}
