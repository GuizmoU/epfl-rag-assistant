package ch.massimo.ragassistant.controller;

import ch.massimo.ragassistant.model.ChatResponse;
import ch.massimo.ragassistant.model.Source;
import ch.massimo.ragassistant.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ChatController.class)
class ChatControllerTest {
    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    void validQuestionReturnsValidAnswer() {
        // program the mock
        when(chatService.answer("test question ?")).thenReturn(
                new ChatResponse(
                        "test answer",
                        List.of(new Source("fake-doc.pdf", 2))
                )
        );

        // send request
        MvcTestResult result = mvc.post().uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"question": "test question ?"}
                        """)
                .exchange();

        // check response
        assertThat(result).hasStatusOk();
    }

    @Test
    void emptyQuestionIsRejected() {
        MvcTestResult result = mvc.post().uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"question": ""}
                        """)
                .exchange();

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        verify(chatService, never()).answer(any());
    }
}