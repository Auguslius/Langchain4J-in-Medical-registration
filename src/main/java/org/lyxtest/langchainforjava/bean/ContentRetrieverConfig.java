package org.lyxtest.langchainforjava.bean;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.FileSystems;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.logging.Logger;

@Configuration
public class ContentRetrieverConfig {

    private static final Logger logger = Logger.getLogger(ContentRetrieverConfig.class.getName());

    // Externalize directory path and file type for flexibility
    @Value("${document.directory.path}")
    private String documentDirectoryPath;

    @Value("${document.file.type}")
    private String documentFileType;

    @Bean
    public ContentRetriever contentRetriever() {
        // Load documents using the externalized parameters
        List<Document> documents = loadDocumentsFromDirectory(documentDirectoryPath, documentFileType);

        // Initialize the embedding store and ingest documents
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // Ingest documents into the embedding store
        EmbeddingStoreIngestor.ingest(documents, embeddingStore);

        // Create the content retriever from the embedding store
        return EmbeddingStoreContentRetriever.from(embeddingStore);
    }

    // Helper method to load documents from the given directory
    private List<Document> loadDocumentsFromDirectory(String directoryPath, String fileType) {
        try {
            PathMatcher pathMatcher = FileSystems.getDefault().getPathMatcher("glob:*." + fileType);
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(directoryPath, pathMatcher, new TextDocumentParser());

            // Logging document information for debugging
            documents.forEach(document -> {
                logger.info("==================================");
                logger.info("Metadata: " + document.metadata());
                logger.info("Text: " + document.text());
            });

            return documents;
        } catch (Exception e) {
            logger.severe("Error loading documents from directory: " + e.getMessage());
            throw new RuntimeException("Failed to load documents", e);
        }
    }
}
