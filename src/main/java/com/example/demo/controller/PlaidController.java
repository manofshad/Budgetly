package com.example.demo.controller;

import com.example.demo.client.PlaidApiClient;
import com.google.gson.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/plaid")
public class PlaidController {
    private final Gson gson = new Gson();
    private final PlaidApiClient plaidApiClient;

    @Autowired
    public PlaidController(PlaidApiClient plaidApiClient) {
        this.plaidApiClient = plaidApiClient;
    }

    @PostMapping("/create-link-token")
    public Map<String, Object> createLinkToken(@RequestBody Map<String, String> body) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("client_name", "My Finance App");
        requestBody.addProperty("language", "en");

        JsonObject user = new JsonObject();
        user.addProperty("client_user_id", "unique-user-id");
        requestBody.add("user", user);
        requestBody.add("products", gson.toJsonTree(new String[]{"transactions"}));
        requestBody.add("country_codes", gson.toJsonTree(new String[]{"US"}));

        JsonObject response = plaidApiClient.sendPostRequest("/link/token/create", requestBody);
        return new Gson().fromJson(response, Map.class);
    }

    @PostMapping("/exchange-public-token")
    public Map<String, Object> exchangePublicToken(@RequestBody Map<String, String> body) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("public_token", body.get("public_token"));

        JsonObject response = plaidApiClient.sendPostRequest("/item/public_token/exchange", requestBody);
        return new Gson().fromJson(response, Map.class);
    }

    @PostMapping("/accounts/balance")
    public Map<String, Object> getAccountBalance(@RequestBody Map<String, String> body) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("access_token", body.get("access_token"));

        JsonObject response = plaidApiClient.sendPostRequest("/accounts/balance/get", requestBody);
        return new Gson().fromJson(response, Map.class);
    }

    @PostMapping("/accounts/transaction")
    public Map<String, Object> getAccountTransaction(@RequestBody Map<String, String> body) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("access_token", body.get("access_token"));

        JsonObject response = plaidApiClient.sendPostRequest("/transactions/sync", requestBody);
        return new Gson().fromJson(response, Map.class);
    }
}
