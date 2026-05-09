package com.example.fileAnalyzer.analyzer.service;

import com.example.fileAnalyzer.analyzer.model.ChunkEmbedding;
import com.example.fileAnalyzer.analyzer.store.InMemoryStore;
import com.example.fileAnalyzer.analyzer.store.VectorStoreMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatModel chatModel;
    private final InMemoryStore store;
    private final EmbeddingModel embeddingModel;
    private final VectorStoreMemory vectorStore;

    public ChatService(ChatModel chatModel, InMemoryStore store, EmbeddingModel embeddingModel,
                       VectorStoreMemory vectorStore) {
        this.chatModel = chatModel;
        this.store = store;
        this.embeddingModel = embeddingModel;
        this.vectorStore = vectorStore;
    }

    public String ask(String question, Boolean isVectorCall) {
        String context;
        if(isVectorCall){
            float[] queryEmbedding = embeddingModel.embed(question);

            List<ChunkEmbedding> topChunks = vectorStore.getAll().stream()
                    .sorted((a, b) -> Double.compare(
                            cosine(b.getEmbedding(), queryEmbedding),
                            cosine(a.getEmbedding(), queryEmbedding)
                    ))
                    .limit(3)
                    .toList();

            context = topChunks.stream()
                    .map(ChunkEmbedding::getText)
                    .reduce("", (a, b) -> a + "\n\n" + b);
        }else{
            context = store.getAll().stream()
                    .map(Document::getText)
                    .limit(5)
                    .reduce("", (a, b) -> a + "\n\n" + b);

        }


        String prompt = """
                Answer only using the context below:

                %s

                Question:
                %s
                """.formatted(context, question);

        return chatModel.call(prompt);
    }

    private double cosine(float[] a, float[] b) {
        double dot = 0, normA = 0, normB = 0;

        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}