package com.example.demo.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class PlaidApiClient {
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.parse("application/json");
    private static final String BASE_URL = "https://sandbox.plaid.com";

    public JsonObject sendPostRequest(String endpoint, JsonObject body) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("Plaid-Version", "2020-09-14") // REQUIRED
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                // Throw with Plaid's error body included
                throw new IOException("Plaid API error " + response.code() + ": " + responseBody);
            }

            return JsonParser.parseString(responseBody).getAsJsonObject();
        }
    }
}
