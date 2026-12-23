package snow.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Skins loaded from config/snowclient-skins, shown only on your own screen. */
public final class Skins {
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("snowclient-skins");
    private static final Identifier ID = Identifier.fromNamespaceAndPath("snowclient", "custom_skin");

    private static String loaded = "";
    private static boolean ok;

    private Skins() {}

    public static List<String> list() {
        try (Stream<Path> files = Files.list(Files.createDirectories(DIR))) {
            return files.map(p -> p.getFileName().toString())
                    .filter(n -> n.toLowerCase().endsWith(".png"))
                    .sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    public static String selected() { return Config.text("skin.file"); }
    public static boolean slim() { return Config.text("skin.slim").equals("true"); }
    public static void toggleSlim() { Config.set("skin.slim", Boolean.toString(!slim())); }

    public static void select(String file) {
        loaded = "";
        Config.set("skin.file", file);
    }

    public static void openFolder() {
        list();
        Util.getPlatform().openPath(DIR);
    }

    /** Returns the chosen skin, or the real one if none is chosen or it cannot be read. */
    public static PlayerSkin apply(PlayerSkin real) {
        String file = selected();
        if (file.isEmpty()) return real;
        if (!file.equals(loaded)) {
            loaded = file;
            ok = load(file);
        }
        if (!ok) return real;
        return PlayerSkin.insecure(new ClientAsset.ResourceTexture(ID, ID), real.cape(), real.elytra(),
                slim() ? PlayerModelType.SLIM : PlayerModelType.WIDE);
    }

    private static boolean load(String file) {
        try (InputStream in = Files.newInputStream(DIR.resolve(file))) {
            NativeImage image = NativeImage.read(in);
            if (image.getWidth() != 64 || image.getHeight() != 64) {
                image.close();
                return false;
            }
            Minecraft.getInstance().getTextureManager()
                    .register(ID, new DynamicTexture(() -> "Snow Client skin", image));
            return true;
        } catch (IOException e) {
            System.err.println("[Snow Client] Could not load skin " + file + ": " + e);
            return false;
        }
    }
}
