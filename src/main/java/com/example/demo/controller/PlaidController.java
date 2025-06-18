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
    public String createLinkToken(@RequestBody Map<String, String> body) throws IOException {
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

        return plaidApiClient.sendPostRequest("/link/token/create", requestBody);
    }

    @PostMapping("/exchange-public-token")
    public String exchangePublicToken(@RequestBody Map<String, String> body) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("public_token", body.get("public_token"));

        return plaidApiClient.sendPostRequest("/item/public_token/exchange", requestBody);
    }

    @PostMapping("/accounts/balance")
    public String getAccountBalance(@RequestBody Map<String, String> body) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("access_token", body.get("access_token"));

        return plaidApiClient.sendPostRequest("/accounts/balance/get", requestBody);
    }

    @PostMapping("/accounts/transaction")
    public String getAccountTransaction(@RequestBody Map<String, String> body) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("client_id", body.get("client_id"));
        requestBody.addProperty("secret", body.get("secret"));
        requestBody.addProperty("access_token", body.get("access_token"));

        return plaidApiClient.sendPostRequest("/transactions/sync", requestBody);
    }
}
