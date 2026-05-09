package com.example.fileAnalyzer.analyzer.controller;

import com.example.fileAnalyzer.analyzer.service.ChatService;
import com.example.fileAnalyzer.analyzer.service.DocumentIngestionService;
import com.example.fileAnalyzer.analyzer.store.InMemoryStore;
import com.example.fileAnalyzer.analyzer.store.VectorStoreMemory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class AppController {

    private final DocumentIngestionService ingestionService;
    private final ChatService chatService;
    private final VectorStoreMemory vectorStore;
    private final InMemoryStore store;

    public AppController(DocumentIngestionService ingestionService,
                         ChatService chatService, VectorStoreMemory vectorStore, InMemoryStore store) {
        this.ingestionService = ingestionService;
        this.chatService = chatService;
        this.vectorStore = vectorStore;
        this.store = store;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/upload")
    @ResponseBody
    public String upload(@RequestParam("file") MultipartFile file) throws Exception {

        Resource resource = new InputStreamResource(file.getInputStream());

        ingestionService.processVector(resource);

        return "Uploaded!";
    }

    @PostMapping("/chat")
    @ResponseBody
    public String chat(@RequestBody String question) {
        return chatService.ask(question, true);
    }

    @PostMapping("/clear")
    @ResponseBody
    public String clear() {
        vectorStore.clear(); // Vector Store Memory
        store.clear(); //Normal Store Memory
        return "cleared";
    }
}