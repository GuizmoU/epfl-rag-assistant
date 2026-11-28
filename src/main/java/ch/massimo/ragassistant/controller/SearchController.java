package ch.massimo.ragassistant.controller;

import ch.massimo.ragassistant.model.SearchResult;
import ch.massimo.ragassistant.service.RetrievalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SearchController {
    private final RetrievalService retrievalService;

    public SearchController(RetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    @GetMapping("/search")
    public List<SearchResult> search(
            @RequestParam("q") String question,
            @RequestParam(defaultValue = "5") int k
    ) {
        return retrievalService.search(question, k)
                .stream()
                .map(doc -> new SearchResult(
                        (String) doc.getMetadata().get("file_name"),
                        (Integer) doc.getMetadata().get("page_number"),
                        doc.getScore(),
                        doc.getText()
                )).toList();
    }
}
