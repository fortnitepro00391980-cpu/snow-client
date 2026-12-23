package snow.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Saves switches and settings to config/snowclient.properties. */
public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("snowclient.properties");
    private static final Properties DATA = new Properties();

    private Config() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader in = Files.newBufferedReader(FILE)) {
            DATA.load(in);
        } catch (IOException e) {
            System.err.println("[Snow Client] Could not load settings: " + e);
        }
    }

    private static void save() {
        try (Writer out = Files.newBufferedWriter(FILE)) {
            DATA.store(out, "Snow Client");
        } catch (IOException e) {
            System.err.println("[Snow Client] Could not save settings: " + e);
        }
    }

    public static boolean on(String module) {
        return Boolean.parseBoolean(DATA.getProperty("module." + module, "false"));
    }

    public static void toggle(String module) {
        DATA.setProperty("module." + module, Boolean.toString(!on(module)));
        save();
    }

    public static int get(String key, int max) {
        try {
            int value = Integer.parseInt(DATA.getProperty(key, "0"));
            return value >= 0 && value < max ? value : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static int number(String key, int fallback) {
        try {
            return Integer.parseInt(DATA.getProperty(key, Integer.toString(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void next(String key, int max) {
        DATA.setProperty(key, Integer.toString((get(key, max) + 1) % max));
        save();
    }

    public static String text(String key) {
        return DATA.getProperty(key, "");
    }

    public static void set(String key, String value) {
        DATA.setProperty(key, value);
        save();
    }

    public static void reset() {
        DATA.stringPropertyNames().stream()
                .filter(k -> !k.startsWith("module.") && !k.startsWith("skin.") && !k.startsWith("user.")
                        && !k.startsWith("hud.") && !k.startsWith("saved."))
                .forEach(DATA::remove);
        save();
    }
}
