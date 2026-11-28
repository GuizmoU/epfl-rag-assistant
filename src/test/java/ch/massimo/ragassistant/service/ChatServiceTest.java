package ch.massimo.ragassistant.service;

import ch.massimo.ragassistant.model.ChatResponse;
import ch.massimo.ragassistant.model.Source;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class ChatServiceTest {

    private final ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    private final ChatClient.Builder builder = mock(ChatClient.Builder.class, RETURNS_DEEP_STUBS);
    private final RetrievalService retrievalService = mock(RetrievalService.class);
    private final Resource prompt = new ByteArrayResource("prompt".getBytes());

    private ChatService createService() {
        when(builder.defaultSystem(any(Resource.class)).build()).thenReturn(chatClient);
        return new ChatService(builder, retrievalService, prompt, prompt);
    }

    @Test
    void noRelevantPassageMeansNoLlmCall() {
        when(retrievalService.search(any(), anyInt())).thenReturn(List.of());
        ChatService service = createService();

        ChatResponse response = service.answer("What is the capital of France?");

        assertThat(response.answer()).isEqualTo(ChatService.NO_ANSWER);
        assertThat(response.sources()).isEmpty();
        verify(chatClient, never()).prompt();
    }

    @Test
    void answerContainsLlmTextAndDistinctSources() {
        Document chunk1 = Document.builder().text("Art. 23 ...").metadata("file_name", "ordonnance.pdf").metadata("page_number", 7).build();
        Document chunk2 = Document.builder().text("... suite").metadata("file_name", "ordonnance.pdf").metadata("page_number", 7).build();
        when(retrievalService.search(any(), anyInt())).thenReturn(List.of(chunk1, chunk2));
        when(chatClient.prompt().user(any(java.util.function.Consumer.class)).call().content()).thenReturn("Only once [1].");
        ChatService service = createService();

        ChatResponse response = service.answer("How many times can I retake an exam?");

        assertThat(response.answer()).isEqualTo("Only once [1].");
        assertThat(response.sources()).containsExactly(new Source("ordonnance.pdf", 7));
    }
}