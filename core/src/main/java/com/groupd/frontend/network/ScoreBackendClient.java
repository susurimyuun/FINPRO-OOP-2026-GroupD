package com.groupd.frontend.network;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.groupd.frontend.config.GameConfig;

import java.util.List;

/**
 * Asynchronous REST client connecting the LibGDX frontend directly to the
 * KLIWON Spring Boot Scoring Backend ({@code /api/health} and {@code /api/scores/*})
 * backed by PostgreSQL (NeonDB / Railway) with graceful offline fallback.
 *
 * <p>All HTTP requests run off the render thread via LibGDX {@link Net}, and all
 * listener callbacks are marshaled back onto the main render thread via
 * {@code Gdx.app.postRunnable(...)}.
 */
public class ScoreBackendClient {
    private static final int REQUEST_TIMEOUT_MS = 10000;
    private static final String USER_AGENT = "KLIWON-Client/1.0";

    private final String baseUrl;
    private final String scoresEndpoint;
    private String authToken;

    public interface Callback {
        void onSuccess(String responseBody);
        void onFailure(String reason);
    }

    public interface HealthCallback {
        void onResult(boolean healthy);
    }

    public interface ScoreEntryCallback {
        void onSuccess(ScoreEntry entry);
        void onFailure(String reason);
    }

    public interface LeaderboardCallback {
        void onSuccess(List<ScoreEntry> entries);
        void onFailure(String reason);
    }

    public ScoreBackendClient() {
        this(resolveDefaultBackendUrl());
    }

    private static String resolveDefaultBackendUrl() {
        try {
            String prop = System.getProperty("kliwon.backend.url");
            if (prop != null && !prop.trim().isEmpty()) {
                return prop;
            }
        } catch (Throwable ignored) {
            // Browser / sandboxed environments may disallow System.getProperty
        }
        return GameConfig.DEFAULT_BACKEND_URL;
    }

    public ScoreBackendClient(String baseUrl) {
        String raw = (baseUrl == null || baseUrl.trim().isEmpty())
                ? GameConfig.DEFAULT_BACKEND_URL
                : baseUrl.trim();
        this.baseUrl = raw.endsWith("/") ? raw.substring(0, raw.length() - 1) : raw;
        this.scoresEndpoint = this.baseUrl + "/api/scores";
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getScoresEndpoint() {
        return scoresEndpoint;
    }

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public boolean isAuthenticated() {
        return authToken != null && !authToken.isEmpty();
    }

    /** Checks {@code GET /api/health} to verify whether the Spring Boot backend is online. */
    public void checkHealthAsync(final HealthCallback callback) {
        if (Gdx.net == null) {
            if (callback != null) {
                postToMainThread(new Runnable() {
                    @Override
                    public void run() {
                        callback.onResult(false);
                    }
                });
            }
            return;
        }
        Net.HttpRequest request = createRequest(Net.HttpMethods.GET, baseUrl + "/api/health");
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                final boolean healthy = httpResponse.getStatus().getStatusCode() == 200;
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onResult(healthy);
                        }
                    });
                }
            }

            @Override
            public void failed(Throwable t) {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onResult(false);
                        }
                    });
                }
            }

            @Override
            public void cancelled() {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onResult(false);
                        }
                    });
                }
            }
        });
    }

    /**
     * Submits a completed score to {@code POST /api/scores} using the exact
     * Spring Boot payload schema {@code {"playerName": "...", "point": 1200}}.
     */
    public void submitScoreAsync(String username, int score, int stageReached, final Callback callback) {
        submitScoreAsync(username, score, callback);
    }

    /**
     * Persists a score to PostgreSQL via {@code POST /api/scores} with JSON body
     * {@code {"playerName": "...", "point": <score>}}.
     */
    public void submitScoreAsync(String playerName, int point, final Callback callback) {
        if (Gdx.net == null) {
            notifyFailure(callback, "Offline mode");
            return;
        }

        Net.HttpRequest request = createRequest(Net.HttpMethods.POST, scoresEndpoint);
        request.setHeader("Content-Type", "application/json");
        request.setContent(ScoreJsonCodec.toCreateRequestJson(playerName, point));

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                final int status = httpResponse.getStatus().getStatusCode();
                final String body = httpResponse.getResultAsString();
                if (status >= 200 && status < 300) {
                    if (callback != null) {
                        postToMainThread(new Runnable() {
                            @Override
                            public void run() {
                                callback.onSuccess(body);
                            }
                        });
                    }
                } else {
                    notifyFailure(callback, "HTTP " + status);
                }
            }

            @Override
            public void failed(Throwable t) {
                notifyFailure(callback, t != null && t.getMessage() != null ? t.getMessage() : "Connection failed");
            }

            @Override
            public void cancelled() {
                notifyFailure(callback, "Cancelled");
            }
        });
    }

    /** Fetches the #1 highest score record via {@code GET /api/scores/highest}. */
    public void fetchHighestScoreAsync(final ScoreEntryCallback callback) {
        if (Gdx.net == null) {
            if (callback != null) {
                postToMainThread(new Runnable() {
                    @Override
                    public void run() {
                        callback.onFailure("Offline mode");
                    }
                });
            }
            return;
        }

        Net.HttpRequest request = createRequest(Net.HttpMethods.GET, scoresEndpoint + "/highest");
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                final int status = httpResponse.getStatus().getStatusCode();
                if (status == 200) {
                    final ScoreEntry parsed = ScoreJsonCodec.fromJsonObject(httpResponse.getResultAsString());
                    if (callback != null) {
                        postToMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (parsed != null) {
                                    callback.onSuccess(parsed);
                                } else {
                                    callback.onFailure("Invalid JSON");
                                }
                            }
                        });
                    }
                } else if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onFailure("HTTP " + status);
                        }
                    });
                }
            }

            @Override
            public void failed(final Throwable t) {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onFailure(t != null && t.getMessage() != null ? t.getMessage() : "Connection failed");
                        }
                    });
                }
            }

            @Override
            public void cancelled() {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onFailure("Cancelled");
                        }
                    });
                }
            }
        });
    }

    /** Fetches top {@code limit} scores via {@code GET /api/scores/leaderboard?limit=N}. */
    public void fetchLeaderboardAsync(int limit, final LeaderboardCallback callback) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        fetchScoreListAsync(scoresEndpoint + "/leaderboard?limit=" + safeLimit, callback);
    }

    /** Fetches scores ordered newest first via {@code GET /api/scores/recent}. */
    public void fetchRecentScoresAsync(final LeaderboardCallback callback) {
        fetchScoreListAsync(scoresEndpoint + "/recent", callback);
    }

    /** Fetches scores strictly greater than {@code minValue} via {@code GET /api/scores/above/{minValue}}. */
    public void fetchScoresAboveAsync(int minValue, final LeaderboardCallback callback) {
        fetchScoreListAsync(scoresEndpoint + "/above/" + Math.max(0, minValue), callback);
    }

    /** Deletes a score by UUID via {@code DELETE /api/scores/{scoreId}}. */
    public void deleteScoreAsync(String scoreId, final HealthCallback callback) {
        if (scoreId == null || scoreId.trim().isEmpty() || Gdx.net == null) {
            if (callback != null) {
                postToMainThread(new Runnable() {
                    @Override
                    public void run() {
                        callback.onResult(false);
                    }
                });
            }
            return;
        }
        Net.HttpRequest request = createRequest(Net.HttpMethods.DELETE, scoresEndpoint + "/" + scoreId.trim());
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                final boolean ok = httpResponse.getStatus().getStatusCode() == 200;
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onResult(ok);
                        }
                    });
                }
            }

            @Override
            public void failed(Throwable t) {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onResult(false);
                        }
                    });
                }
            }

            @Override
            public void cancelled() {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onResult(false);
                        }
                    });
                }
            }
        });
    }

    private void fetchScoreListAsync(String url, final LeaderboardCallback callback) {
        if (Gdx.net == null) {
            if (callback != null) {
                postToMainThread(new Runnable() {
                    @Override
                    public void run() {
                        callback.onFailure("Offline mode");
                    }
                });
            }
            return;
        }

        Net.HttpRequest request = createRequest(Net.HttpMethods.GET, url);
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                final int status = httpResponse.getStatus().getStatusCode();
                if (status >= 200 && status < 300) {
                    final List<ScoreEntry> entries = ScoreJsonCodec.fromJsonArray(httpResponse.getResultAsString());
                    if (callback != null) {
                        postToMainThread(new Runnable() {
                            @Override
                            public void run() {
                                callback.onSuccess(entries);
                            }
                        });
                    }
                } else if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onFailure("HTTP " + status);
                        }
                    });
                }
            }

            @Override
            public void failed(final Throwable t) {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onFailure(t != null && t.getMessage() != null ? t.getMessage() : "Connection failed");
                        }
                    });
                }
            }

            @Override
            public void cancelled() {
                if (callback != null) {
                    postToMainThread(new Runnable() {
                        @Override
                        public void run() {
                            callback.onFailure("Cancelled");
                        }
                    });
                }
            }
        });
    }

    private Net.HttpRequest createRequest(String method, String url) {
        Net.HttpRequest request = new Net.HttpRequest(method);
        request.setUrl(url);
        request.setTimeOut(REQUEST_TIMEOUT_MS);
        request.setHeader("Accept", "application/json");
        if (Gdx.app == null || Gdx.app.getType() != Application.ApplicationType.WebGL) {
            request.setHeader("User-Agent", USER_AGENT);
        }
        if (isAuthenticated()) {
            request.setHeader("Authorization", "Bearer " + authToken);
        }
        return request;
    }

    private void notifyFailure(final Callback callback, final String reason) {
        if (callback != null) {
            postToMainThread(new Runnable() {
                @Override
                public void run() {
                    callback.onFailure(reason);
                }
            });
        }
    }

    private void postToMainThread(Runnable action) {
        if (Gdx.app != null) {
            Gdx.app.postRunnable(action);
        } else {
            action.run();
        }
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
                        sb.append("\\u00");
                        String hex = Integer.toHexString(c);
                        if (hex.length() < 2) {
                            sb.append('0');
                        }
                        sb.append(hex);
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }
}
