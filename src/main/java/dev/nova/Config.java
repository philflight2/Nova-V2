package dev.nova;

import com.google.gson.*;
import dev.nova.module.*;
import dev.nova.module.Module;
import dev.nova.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.MODULES) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled && !(m instanceof Freecam) && !(m instanceof AutoRTP));
            o.addProperty("key", m.key);
            for (Setting<?> s : m.settings) o.add(s.name, s.save());
            root.add(m.name, o);
        }
        try { Files.writeString(FILE, GSON.toJson(root)); } catch (Exception ignored) {}
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : ModuleManager.MODULES) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("key")) m.key = o.get("key").getAsInt();
                for (Setting<?> s : m.settings) if (o.has(s.name)) try { s.load(o.get(s.name)); } catch (Exception ignored) {}
                if (o.has("enabled") && o.get("enabled").getAsBoolean()) m.enabled = true;
            }
        } catch (Exception ignored) {}
    }
}
