package ch.massimo.ragassistant.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service
public class IngestionService {
    private static final Logger logger = LoggerFactory.getLogger(IngestionService.class);

    private final SimpleVectorStore vectorStore;
    private final Path documentsPath;
    private final File vectorStoreFile;
    private final TokenTextSplitter splitter = TokenTextSplitter
            .builder()
            .withChunkSize(400)
            .build();

    public IngestionService(
            SimpleVectorStore vectorStore,
            @Value("${rag.documents-path}") String documentsPath,
            @Value("${rag.vector-store-path}") String vectorStorePath
    ) {
        this.vectorStore = vectorStore;
        this.documentsPath = Path.of(documentsPath);
        this.vectorStoreFile = new File(vectorStorePath);
    }

    /**
     * Runs once the application has started:
     * loads the saved vectors if they exist, otherwise ingests the PDFs.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void init() throws IOException {
        if (vectorStoreFile.exists()) {
            vectorStore.load(vectorStoreFile);
            logger.info("Loaded vector store from {}", vectorStoreFile);
            return;
        }
        if (!Files.isDirectory(documentsPath)) {
            logger.warn("No documents folder at {}: nothing to ingest", documentsPath);
            return;
        }
        ingest();
    }

    public void ingest() throws IOException {
        logger.info("Ingesting files");
        long start = System.currentTimeMillis();
        List<Document> chunks = new ArrayList<>();

        try (Stream<Path> files = Files.list(documentsPath)) {
            for (Path pdf : files.filter(p -> p.toString().endsWith(".pdf")).toList()) {
                List<Document> pages = new PagePdfDocumentReader(new FileSystemResource(pdf)).get();
                // clean up pages (replace more than one space with just one space)
                List<Document> cleanPages = pages
                        .stream()
                        .map(page -> new Document(
                                page.getText().replaceAll("\\s+",
                                " ").trim(),
                                page.getMetadata()
                        ))
                        .toList();


                List<Document> pdfChunks = splitter.apply(cleanPages);
                logger.info("{}: {} pages -> {} chunks", pdf.getFileName(), pages.size(), pdfChunks.size());
                chunks.addAll(pdfChunks);
            }
        }

        vectorStore.add(chunks);
        vectorStore.save(vectorStoreFile);
        logger.info("Ingested {} chunks in {} ms", chunks.size(), System.currentTimeMillis() - start);
    }
}
