package com.groupd.frontend.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.groupd.frontend.config.GameConfig;

import java.util.List;
import java.util.function.Consumer;

/**
 * Asynchronous REST client that connects the LibGDX frontend directly to the Spring Boot
 * Scoring Backend ({@code /api/health} and {@code /api/scores/*}) — the exact same endpoints
 * tested via Postman.
 *
 * <p>All HTTP calls execute off the render thread using LibGDX's {@link Net} API, and successful
 * responses are marshaled back onto the main thread via {@code Gdx.app.postRunnable(...)}.
 */
public class BackendScoreClient {

    private final String baseUrl;
    private final String scoresEndpoint;

    public BackendScoreClient() {
        this(GameConfig.BACKEND_BASE_URL);
    }

    public BackendScoreClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.scoresEndpoint = this.baseUrl + "/api/scores";
    }

    /** Checks {@code GET /api/health} to verify whether the Spring Boot backend is online. */
    public void checkHealthAsync(Consumer<Boolean> onResult) {
        if (Gdx.net == null || onResult == null) {
            return;
        }
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(baseUrl + "/api/health");
        request.setHeader("Accept", "application/json");
        request.setHeader("User-Agent", "KLIWON-Client/1.0");
        request.setTimeOut(10000);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                boolean healthy = httpResponse.getStatus().getStatusCode() == 200;
                postToMainThread(() -> onResult.accept(healthy));
            }

            @Override
            public void failed(Throwable t) {
                postToMainThread(() -> onResult.accept(false));
            }

            @Override
            public void cancelled() {
                postToMainThread(() -> onResult.accept(false));
            }
        });
    }

    /**
     * Persists a new score to PostgreSQL via {@code POST /api/scores}.
     * Request JSON: {@code {"playerName": "...", "point": 1200}}.
     */
    public void submitScoreAsync(ScoreEntry entry, Consumer<ScoreEntry> onCreated) {
        if (entry == null || Gdx.net == null) {
            return;
        }

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(scoresEndpoint);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Accept", "application/json");
        request.setHeader("User-Agent", "KLIWON-Client/1.0");
        request.setTimeOut(10000);
        request.setContent(ScoreJsonCodec.toCreateRequestJson(entry));

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int status = httpResponse.getStatus().getStatusCode();
                if (status >= 200 && status < 300 && onCreated != null) {
                    ScoreEntry parsed = ScoreJsonCodec.fromJsonObject(httpResponse.getResultAsString());
                    if (parsed != null) {
                        postToMainThread(() -> onCreated.accept(parsed));
                    }
                }
            }

            @Override
            public void failed(Throwable t) {
                // Backend offline or unreachable: keep game responsive without crashing
            }

            @Override
            public void cancelled() {
            }
        });
    }

    /** Fetches the #1 highest score record via {@code GET /api/scores/highest}. */
    public void fetchHighestScoreAsync(Consumer<ScoreEntry> onHighestLoaded) {
        if (Gdx.net == null || onHighestLoaded == null) {
            return;
        }

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(scoresEndpoint + "/highest");
        request.setHeader("Accept", "application/json");
        request.setHeader("User-Agent", "KLIWON-Client/1.0");
        request.setTimeOut(10000);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                if (httpResponse.getStatus().getStatusCode() == 200) {
                    ScoreEntry parsed = ScoreJsonCodec.fromJsonObject(httpResponse.getResultAsString());
                    if (parsed != null) {
                        postToMainThread(() -> onHighestLoaded.accept(parsed));
                    }
                }
            }

            @Override
            public void failed(Throwable t) {
            }

            @Override
            public void cancelled() {
            }
        });
    }

    /** Fetches the top {@code limit} highest scores via {@code GET /api/scores/leaderboard?limit=N}. */
    public void fetchLeaderboardAsync(int limit, Consumer<List<ScoreEntry>> onLeaderboardLoaded) {
        int safeLimit = Math.max(1, limit);
        fetchScoreListAsync(scoresEndpoint + "/leaderboard?limit=" + safeLimit, onLeaderboardLoaded);
    }

    /** Fetches scores ordered newest first via {@code GET /api/scores/recent}. */
    public void fetchRecentScoresAsync(Consumer<List<ScoreEntry>> onRecentLoaded) {
        fetchScoreListAsync(scoresEndpoint + "/recent", onRecentLoaded);
    }

    /** Fetches scores strictly greater than {@code minValue} via {@code GET /api/scores/above/{minValue}}. */
    public void fetchScoresAboveAsync(int minValue, Consumer<List<ScoreEntry>> onFilteredLoaded) {
        fetchScoreListAsync(scoresEndpoint + "/above/" + Math.max(0, minValue), onFilteredLoaded);
    }

    /** Deletes a score by UUID via {@code DELETE /api/scores/{scoreId}}. */
    public void deleteScoreAsync(String scoreId, Consumer<Boolean> onDeleted) {
        if (scoreId == null || scoreId.trim().isEmpty() || Gdx.net == null) {
            return;
        }

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.DELETE);
        request.setUrl(scoresEndpoint + "/" + scoreId.trim());
        request.setHeader("Accept", "application/json");
        request.setHeader("User-Agent", "KLIWON-Client/1.0");
        request.setTimeOut(10000);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                boolean deleted = httpResponse.getStatus().getStatusCode() == 200;
                if (onDeleted != null) {
                    postToMainThread(() -> onDeleted.accept(deleted));
                }
            }

            @Override
            public void failed(Throwable t) {
                if (onDeleted != null) {
                    postToMainThread(() -> onDeleted.accept(false));
                }
            }

            @Override
            public void cancelled() {
                if (onDeleted != null) {
                    postToMainThread(() -> onDeleted.accept(false));
                }
            }
        });
    }

    private void fetchScoreListAsync(String url, Consumer<List<ScoreEntry>> onLoaded) {
        if (Gdx.net == null || onLoaded == null) {
            return;
        }

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(url);
        request.setHeader("Accept", "application/json");
        request.setHeader("User-Agent", "KLIWON-Client/1.0");
        request.setTimeOut(10000);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int status = httpResponse.getStatus().getStatusCode();
                if (status >= 200 && status < 300) {
                    List<ScoreEntry> entries = ScoreJsonCodec.fromJsonArray(httpResponse.getResultAsString());
                    postToMainThread(() -> onLoaded.accept(entries));
                }
            }

            @Override
            public void failed(Throwable t) {
            }

            @Override
            public void cancelled() {
            }
        });
    }

    private void postToMainThread(Runnable action) {
        if (Gdx.app != null) {
            Gdx.app.postRunnable(action);
        } else {
            action.run();
        }
    }
}
