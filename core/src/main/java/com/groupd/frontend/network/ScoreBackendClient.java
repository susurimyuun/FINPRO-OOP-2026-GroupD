package com.groupd.frontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.groupd.frontend.config.GameConfig;

/**
 * Asynchronous HTTP client ready to connect to the Spring Boot backend
 * (authentication and score storage) with graceful offline fallback.
 */
public class ScoreBackendClient {
    private final String baseUrl;
    private String authToken;

    public interface Callback {
        void onSuccess(String responseBody);
        void onFailure(String reason);
    }

    public ScoreBackendClient() {
        this(System.getProperty("kliwon.backend.url", GameConfig.DEFAULT_BACKEND_URL));
    }

    public ScoreBackendClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public boolean isAuthenticated() {
        return authToken != null && !authToken.isEmpty();
    }

    public void submitScoreAsync(String username, int score, int stageReached, final Callback callback) {
        if (Gdx.net == null) {
            if (callback != null) {
                callback.onFailure("Offline mode (Gdx.net unavailable)");
            }
            return;
        }

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(baseUrl + "/api/scores");
        request.setTimeOut(3000);
        request.setHeader("Content-Type", "application/json");
        if (isAuthenticated()) {
            request.setHeader("Authorization", "Bearer " + authToken);
        }

        String safeUser = escapeJsonString(username == null ? "guest" : username);
        String jsonBody = "{\"username\":\"" + safeUser + "\",\"score\":" + score
            + ",\"stageReached\":" + stageReached + "}";
        request.setContent(jsonBody);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int status = httpResponse.getStatus().getStatusCode();
                String body = httpResponse.getResultAsString();
                if (status >= 200 && status < 300) {
                    if (callback != null) callback.onSuccess(body);
                } else {
                    if (callback != null) callback.onFailure("HTTP " + status);
                }
            }

            @Override
            public void failed(Throwable t) {
                if (callback != null) {
                    callback.onFailure(t != null ? t.getMessage() : "Connection failed");
                }
            }

            @Override
            public void cancelled() {
                if (callback != null) {
                    callback.onFailure("Cancelled");
                }
            }
        });
    }

    public static String escapeJsonString(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length() + 8);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '"':
                    sb.append("\\\"");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }
}
