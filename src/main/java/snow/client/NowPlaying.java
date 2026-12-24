package snow.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

/** Remembers the last song or music disc that started. */
public final class NowPlaying {
    private static SoundInstance song;
    private static String title = "";

    private NowPlaying() {}

    public static void register() {
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> mc.getSoundManager().addListener(
                (sound, events, range) -> {
                    if (sound.getSource() != SoundSource.MUSIC && sound.getSource() != SoundSource.RECORDS) return;
                    if (sound.getSound() == null) return;
                    String path = sound.getSound().getLocation().getPath();
                    // Note blocks also use the records volume, so only take real tracks.
                    if (!path.startsWith("music/") && !path.startsWith("records/")) return;
                    song = sound;
                    title = pretty(path.substring(path.lastIndexOf('/') + 1));
                }));
    }

    /** The song's name, or an empty string when nothing is playing. */
    public static String title() {
        if (song == null || !Minecraft.getInstance().getSoundManager().isActive(song)) return "";
        return title;
    }

    private static String pretty(String file) {
        StringBuilder out = new StringBuilder();
        for (String word : file.split("_")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }
}
