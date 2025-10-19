package org.lyxtest.langchainforjava;

import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.FileSystems;
import java.nio.file.PathMatcher;
import java.util.List;

@SpringBootTest
public class DocumentSplitter {

    @Test
    public void splitDocument() {

        PathMatcher pathMatcher = FileSystems.getDefault().getPathMatcher("glob:*.txt");
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("G:/medical_knowledge",pathMatcher, new TextDocumentParser());
        for (Document document : documents) {
            System.out.println("==================================");
            System.out.println(document.metadata());
            System.out.println(document.text());
        }

        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        DocumentByParagraphSplitter documentSplitter = new DocumentByParagraphSplitter(300, 30);

        EmbeddingStoreIngestor
                .builder()
                .embeddingStore(embeddingStore)
                .documentSplitter(documentSplitter)
                .build()
                .ingest(documents);
    }

//    @Test
//    public void testTokenCount() {
//        String text = "这是一个示例文本，用于测试 token 长度的计算。";
//        UserMessage userMessage = UserMessage.userMessage(text);
//        //计算 token 长度
//        //QwenTokenizer tokenizer = new QwenTokenizer(System.getenv("DASH_SCOPE_API_KEY"),"qwen-max");
//        QwenTokenizer tokenizer = new QwenTokenizer();
//        int count = tokenizer.estimateTokenCountInMessage(userMessage);
//        System.out.println("token长度：" + count);
//    }
}
