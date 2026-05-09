package com.example.fileAnalyzer.analyzer.store;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class InMemoryStore {

    private final List<Document> documents = new ArrayList<>();

    public void addAll(List<Document> docs) {
        documents.addAll(docs);
    }

    public List<Document> getAll() {
        return documents;
    }

    public void clear() {
        documents.clear();
    }
}