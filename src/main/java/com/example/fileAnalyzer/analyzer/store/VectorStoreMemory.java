package com.example.fileAnalyzer.analyzer.store;

import com.example.fileAnalyzer.analyzer.model.ChunkEmbedding;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VectorStoreMemory {

    private final List<ChunkEmbedding> store = new ArrayList<>();

    public void addAll(List<ChunkEmbedding> data) {
        store.addAll(data);
    }

    public List<ChunkEmbedding> getAll() {
        return store;
    }

    public void clear() {
        store.clear();
    }
}
