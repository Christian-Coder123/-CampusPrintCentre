package rw.ac.rp.campusprintcentre;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public final class ApiClient {
    private static final String TAG = "CPC-API";
    public static final String BASE_URL = ApiConfig.BASE_URL;
    public static final Gson GSON = new Gson();
    public static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS).build();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ApiClient() { }

    public interface ResultCallback { void onResult(Result result); }
    public static final class Result {
        public final int code;
        public final JsonObject json;
        public final String message;
        public final Exception error;
        Result(int code, JsonObject json, String message, Exception error) {
            this.code = code; this.json = json; this.message = message; this.error = error;
        }
        public boolean success() { return error == null && code >= 200 && code < 300 && json != null && json.has("success") && json.get("success").getAsBoolean(); }
    }

    public static String token(Context c) { return c.getSharedPreferences("session", 0).getString("token", ""); }
    public static String role(Context c) { return c.getSharedPreferences("session", 0).getString("role", ""); }
    public static String fullName(Context c) { return c.getSharedPreferences("session", 0).getString("full_name", ""); }
    public static void saveSession(Context c, String token, JsonObject user) {
        c.getSharedPreferences("session", 0).edit().putString("token", token)
                .putString("role", user.get("role").getAsString())
                .putString("full_name", user.get("full_name").getAsString())
                .putString("username", user.get("username").getAsString()).apply();
    }
    public static void clearSession(Context c) { c.getSharedPreferences("session", 0).edit().clear().apply(); }

    public static Request.Builder request(Context c, String path) {
        Request.Builder builder = new Request.Builder().url(BASE_URL + path);
        String value = token(c);
        if (!value.isEmpty()) builder.header("Authorization", "Bearer " + value).header("X-Auth-Token", value);
        return builder;
    }
    public static RequestBody jsonBody(JsonObject value) {
        return RequestBody.create(GSON.toJson(value), MediaType.get("application/json; charset=utf-8"));
    }
    public static void send(Request request, ResultCallback callback) {
        HTTP.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Network request failed: " + call.request().url().encodedPath(), e);
                MAIN.post(() -> callback.onResult(new Result(0, null, null, e)));
            }
            @Override public void onResponse(Call call, Response response) {
                try (Response closeable = response) {
                    String raw = closeable.body() == null ? "" : closeable.body().string();
                    JsonObject object = null;
                    try { object = JsonParser.parseString(raw).getAsJsonObject(); } catch (Exception ignored) { }
                    final int code = closeable.code();
                    final JsonObject parsed = object;
                    final String message = parsed != null && parsed.has("message") && !parsed.get("message").isJsonNull() ? parsed.get("message").getAsString() : null;
                    if (code < 200 || code >= 300) Log.w(TAG, "HTTP " + code + " from " + closeable.request().url().encodedPath() + (message == null ? "" : ": " + message));
                    else Log.d(TAG, "HTTP " + code + " from " + closeable.request().url().encodedPath());
                    MAIN.post(() -> callback.onResult(new Result(code, parsed, message, null)));
                } catch (Exception e) {
                    Log.e(TAG, "Could not read API response", e);
                    MAIN.post(() -> callback.onResult(new Result(0, null, null, e)));
                }
            }
        });
    }
    public static String errorMessage(Context c, Result r) {
        if (r.error instanceof SocketTimeoutException) return c.getString(R.string.timeout_error);
        if (r.error != null || r.code == 0) {
            String details = r.error != null && r.error.getMessage() != null ? "\n(" + r.error.getMessage() + ")" : "";
            return c.getString(R.string.network_error) + details;
        }
        if (r.message != null && !r.message.trim().isEmpty()) return r.message;
        if (r.code == 403) return c.getString(R.string.permission_denied);
        return c.getString(R.string.server_error) + " (HTTP " + r.code + ")";
    }
    public static void expire(Activity activity) {
        clearSession(activity);
        Intent intent = new Intent(activity, LoginActivity.class).putExtra("session_expired", true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
