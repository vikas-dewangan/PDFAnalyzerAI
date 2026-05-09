package com.example.fileAnalyzer.analyzer.service;

import com.example.fileAnalyzer.analyzer.model.ChunkEmbedding;
import com.example.fileAnalyzer.analyzer.store.InMemoryStore;
import com.example.fileAnalyzer.analyzer.store.VectorStoreMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class DocumentIngestionService {

    private final InMemoryStore store;
    private final EmbeddingModel embeddingModel;
    private final VectorStoreMemory vectorStore;

    public DocumentIngestionService(InMemoryStore store, EmbeddingModel embeddingModel,
                                    VectorStoreMemory vectorStore) {
        this.store = store;
        this.embeddingModel = embeddingModel;
        this.vectorStore = vectorStore;
    }


    // PDF → chunking → stuffing text into prompt
    public void processChunk(Resource resource) {

        TikaDocumentReader reader = new TikaDocumentReader(resource);

        TextSplitter splitter = new TokenTextSplitter();

        List<Document> docs = splitter.split(reader.read());

        store.addAll(docs);
    }

    // PDF → chunks → embeddings (vectors) → similarity search → best chunks → LLM
    public void processVector(Resource resource) {

        TikaDocumentReader reader = new TikaDocumentReader(resource);

        TextSplitter splitter = new TokenTextSplitter();

        List<Document> docs = splitter.split(reader.read());

        List<ChunkEmbedding> data = docs.stream()
                .map(doc -> {
                    float[] embedding =
                            embeddingModel.embed(Objects.requireNonNull(doc.getText()));

                    return new ChunkEmbedding(doc.getText(), embedding);
                })
                .toList();

        vectorStore.addAll(data);
    }
}
