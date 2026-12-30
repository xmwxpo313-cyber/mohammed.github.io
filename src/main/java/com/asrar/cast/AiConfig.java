package com.asrar.cast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("asrar_cast.json");
    private static volatile AiConfig active = new AiConfig();

    public boolean enabled = false;
    public String endpointUrl = "https://generativelanguage.googleapis.com/v1beta/interactions";
    public String apiKey = "";
    public String model = "gemini-3.8-flash";
    public int timeoutSeconds = 30;

    public static synchronized AiConfig load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.notExists(FILE)) {
                active = new AiConfig();
                save();
                return active;
            }
            AiConfig loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), AiConfig.class);
            active = loaded == null ? new AiConfig() : loaded;
            if (active.endpointUrl == null || !active.endpointUrl.contains("generativelanguage.googleapis.com/v1beta/interactions")) {
                active.endpointUrl = "https://generativelanguage.googleapis.com/v1beta/interactions";
            }
            if (active.model == null || active.model.isBlank()) {
                active.model = "gemini-3.8-flash";
            }
        } catch (Exception error) {
            active = new AiConfig();
            AsrarCastMod.LOGGER.error("Could not load Gemini settings; offline brain remains active.", error);
        }
        return active;
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(active), StandardCharsets.UTF_8);
        } catch (IOException error) {
            AsrarCastMod.LOGGER.error("Could not save Gemini settings.", error);
        }
    }

    public static AiConfig get() { return active; }
    public static synchronized AiConfig reload() { return load(); }

    public boolean isReady() {
        return enabled
                && endpointUrl != null
                && endpointUrl.startsWith("https://")
                && apiKey != null && !apiKey.isBlank()
                && model != null && !model.isBlank();
    }

    public String status() {
        if (!enabled) return "Gemini معطّل — يعمل الذكاء المحلي";
        if (apiKey == null || apiKey.isBlank()) return "Gemini مفعّل لكن مفتاح API غير موجود في config/asrar_cast.json";
        if (model == null || model.isBlank()) return "ينقص اسم نموذج Gemini";
        return "Gemini جاهز عند طلب الحوار — النموذج: " + model;
    }
}
