package com.example.demo.controller;

import com.example.demo.client.OpenAiClient;
import com.example.demo.dto.transaction.TransactionPromptDTO;
import com.example.demo.entity.TransactionEntity;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.service.UserContextService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/gpt")
public class OpenAiController {
    private final OpenAiClient openAiClient;
    private final TransactionRepository transactionRepository;
    private final UserContextService userContextService;

    @Autowired
    public OpenAiController(OpenAiClient openAiClient, TransactionRepository transactionRepository, UserContextService userContextService) {
        this.openAiClient = openAiClient;
        this.transactionRepository = transactionRepository;
        this.userContextService = userContextService;
    }

    @GetMapping("/hello")
    public Map<String, Object> helloWorldChat() throws IOException {
        JsonObject response = openAiClient.chatWithGpt("Say hello to the world in a fun way.");
        String reply = response.getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message").get("content").getAsString();

        return Map.of("response", reply);
    }

    @PostMapping("/transactions/uncategorized")
    public List<TransactionPromptDTO> getUncategorizedTransactions(Authentication authentication, @RequestParam(defaultValue = "5") int limit) {
        UUID userId = userContextService.getCurrentUserId(authentication);
        List<TransactionEntity> rawTransactions = transactionRepository.findUntaggedByUserId(userId, PageRequest.of(0, limit));

        List<TransactionPromptDTO> transformed = new ArrayList<>();
        for (int i = 0; i < rawTransactions.size(); i++) {
            TransactionEntity t = rawTransactions.get(i);
            transformed.add(new TransactionPromptDTO(String.valueOf(i + 1), t.getTxnDate(), t.getName(), t.getAmount(), t.getMerchant(), t.getCategory()));
        }

        return transformed;
    }

    @PostMapping("/transactions/categorizeInput")
    public List<Map<String, Object>> categorizeTransactionsInput(@RequestBody List<TransactionPromptDTO> transactions) throws IOException {
        String prompt = loadPrompt("prompt");
        String transactionJson = new Gson().toJson(transactions);

        String fullPrompt = prompt + "\n" + transactionJson;

        JsonObject response = openAiClient.chatWithGpt(fullPrompt);
        String reply = response.getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message").get("content").getAsString().replaceAll("```json", "").replaceAll("```", "").trim();

        return new Gson().fromJson(reply, List.class);
    }

    @PostMapping("/transactions/categorize")
    @Transactional
    public List<Map<String, Object>> categorizeTransactions(Authentication authentication, @RequestParam(defaultValue = "5") int limit) throws IOException {
        UUID userId = userContextService.getCurrentUserId(authentication);
        List<TransactionEntity> raw = transactionRepository.findUntaggedByUserId(userId, PageRequest.of(0, limit));

        Map<String, UUID> shortIdToUuid = new HashMap<>();

        List<TransactionPromptDTO> promptItems = new ArrayList<>();
        for (int i = 0; i < raw.size(); i++) {
            TransactionEntity t = raw.get(i);
            String shortId = String.valueOf(i + 1);
            shortIdToUuid.put(shortId, t.getId());

            promptItems.add(new TransactionPromptDTO(shortId, t.getTxnDate(), t.getName(), t.getAmount(), t.getMerchant(), t.getCategory()));
        }

        String prompt = loadPrompt("prompt");
        String transactionJson = new Gson().toJson(promptItems);
        String fullPrompt = prompt + "\n" + transactionJson;

        JsonObject response = openAiClient.chatWithGpt(fullPrompt);
        String reply = response.getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message").get("content").getAsString().replaceAll("```json", "").replaceAll("```", "").trim();

        List<Map<String, Object>> result = new Gson().fromJson(reply, List.class);
        List<Map<String, Object>> finalResult = new ArrayList<>();

        for (Map<String, Object> obj : result) {
            String shortId = (String) obj.get("id");
            String aiCat = (String) obj.get("ai_category");
            UUID realId = shortIdToUuid.get(shortId);
            if (realId != null && aiCat != null) {
                transactionRepository.updateAiCategory(realId, aiCat);
                Map<String, Object> newObj = new LinkedHashMap<>();
                newObj.put("id", realId.toString());
                newObj.put("ai_category", aiCat);
                finalResult.add(newObj);
            }
        }

        return finalResult;
    }

    public static String loadPrompt(String fileName) throws IOException {
        var resource = new ClassPathResource("OpenAi/" + fileName);
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }
}
