package ch.massimo.ragassistant.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RetrievalService {
    private final SimpleVectorStore vectorStore;

    public RetrievalService(SimpleVectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * @param question : (String) the user's question
     * @param topK : (int) maximum number of passages to return
     * @return : (List<Document>) the closest passages, best first
     */
    public List<Document> search(String question, int topK) {
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(topK)
                        .similarityThreshold(.5)
                        .build()
        );
    }
}
