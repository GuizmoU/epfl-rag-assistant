package ch.massimo.ragassistant.service;

import ch.massimo.ragassistant.model.ChatResponse;
import ch.massimo.ragassistant.model.Source;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Chat service logic
 */
@Service
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private final ChatClient chatClient;
    private final RetrievalService retrievalService;
    private final Resource ragPrompt;

    private static final int TOP_K = 5;
    static final String NO_ANSWER =
            "I couldn't find this information in the EPFL documents I have access to. "
            + "Please check the official texts or contact the Academic Service (SAC).";

    public ChatService(
            ChatClient.Builder chatClientBuilder,
            RetrievalService retrievalService,
            @Value("classpath:prompts/system.st")Resource systemPrompt,
            @Value("classpath:prompts/rag.st")Resource ragPrompt
    ) {
        this.chatClient = chatClientBuilder.defaultSystem(systemPrompt).build();
        this.retrievalService = retrievalService;
        this.ragPrompt = ragPrompt;
    }

    /**
     * Answer a question
     * @param question : (String) question asked by the user
     * @return : (ChatResponse) chat response based on the question
     */
    public ChatResponse answer(String question) {
        long time = System.currentTimeMillis();

        // RETRIEVE
        List<Document> passages = retrievalService.search(question, TOP_K);
        if (passages.isEmpty()) {
            log.info("No relevant passage for: {}", question);
            return new ChatResponse(NO_ANSWER, List.of());
        }

        // AUGMENTS (put the passages into the prompt)
        String context = formatPassages(passages);

        // GENERATE
        String answer = chatClient.prompt()
                .user(u -> u.text(ragPrompt)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();

        List<Source> sources = passages
                .stream()
                .map(doc -> new Source(
                        (String) doc.getMetadata().get("file_name"),
                        (Integer) doc.getMetadata().get("page_number")
                ))
                .distinct()
                .toList();

        log.info("Answer took " + (System.currentTimeMillis() - time) + "ms");

        return new ChatResponse(
                answer,
                sources
        );
    }

    /**
     * Formats the passages as a numbered list the LLM can cite: [1], [2], ...
     */
    private String formatPassages(List<Document> passages) {
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < passages.size(); i++) {
            Document doc = passages.get(i);
            context.append("[").append(i + 1).append("] (")
                    .append(doc.getMetadata().get("file_name"))
                    .append(", page ").append(doc.getMetadata().get("page_number"))
                    .append(")\n")
                    .append(doc.getText())
                    .append("\n\n");
        }
        return context.toString();
    }
}
