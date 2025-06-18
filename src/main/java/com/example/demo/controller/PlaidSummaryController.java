package com.example.demo.controller;

import com.example.demo.client.PlaidApiClient;
import com.example.demo.dto.TransactionSummary;
import com.google.gson.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/plaid")
public class PlaidSummaryController {
    private final PlaidApiClient plaidApiClient;

    @Autowired
    public PlaidSummaryController(PlaidApiClient plaidApiClient) {
        this.plaidApiClient = plaidApiClient;
    }

//    @PostMapping("/accounts/balance/summary")
//    public String
// TODO: Make sendPostRequest return Json, refactor rest of code. Add /accounts/balance/summary


    @PostMapping("/accounts/transaction/summary")
    public Map<String, List<TransactionSummary>> getAccountTransaction(
            @RequestBody Map<String, String> body,
            @RequestParam(value = "limit", required = false, defaultValue = "1000") int limit
    ) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("access_token", body.get("access_token"));

        String fullResponse = plaidApiClient.sendPostRequest("/transactions/sync", requestBody);

        JsonArray transactions = JsonParser.parseString(fullResponse)
                .getAsJsonObject()
                .getAsJsonArray("added");

        List<TransactionSummary> summaryList = StreamSupport
                .stream(transactions.spliterator(), false)
                .limit(limit)
                .map(JsonElement::getAsJsonObject)
                .map(transaction -> {
                    String date = transaction.get("date").getAsString();
                    String name = transaction.get("name").getAsString();
                    double amount = transaction.get("amount").getAsDouble();

                    String merchant = (transaction.has("merchant_name") && !transaction.get("merchant_name").isJsonNull())
                            ? transaction.get("merchant_name").getAsString()
                            : "";

                    String category = (transaction.has("personal_finance_category") && transaction.get("personal_finance_category").isJsonObject())
                            ? transaction.getAsJsonObject("personal_finance_category").get("primary").getAsString()
                            : "";

                    return new TransactionSummary(date, name, amount, merchant, category);
                })
                .toList();

        return Map.of("summary", summaryList);
    }
}
