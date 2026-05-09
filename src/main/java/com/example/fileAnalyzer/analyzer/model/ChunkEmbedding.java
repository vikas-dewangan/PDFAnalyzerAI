package com.example.fileAnalyzer.analyzer.model;

public class ChunkEmbedding {

    private final String text;
    private final float[] embedding;

    public ChunkEmbedding(String text, float[] embedding) {
        this.text = text;
        this.embedding = embedding;
    }

    public String getText() {
        return text;
    }

    public float[] getEmbedding() {
        return embedding;
    }
}