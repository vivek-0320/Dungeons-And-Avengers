package com.avengers.command.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Ingests a document resource and tags every chunk with the provided metadata string.
     */
    public void ingest(Resource resource, String tag) {
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> documents = reader.read();

        // Split the document into manageable chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(500)
                .withMinChunkSizeChars(50)
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(1000)
                .withKeepSeparator(true)
                .build();

        List<Document> chunks = splitter.apply(documents);

        // Inject computed tag dynamically into metadata map of every single chunk
        chunks.forEach(chunk -> chunk.getMetadata().put("type", tag));

        // Embed and Save to PGVector
        vectorStore.add(chunks);
    }
}
