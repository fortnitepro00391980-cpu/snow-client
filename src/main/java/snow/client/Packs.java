package snow.client;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.PackRepository;

/** The six color PvP packs built into the mod. One can be on at a time. */
public final class Packs {
    public static final String[] IDS = {"red", "blue", "green", "purple", "pink", "ice"};
    public static final String[] NAMES = {"Red", "Blue", "Green", "Purple", "Pink", "Ice"};

    private Packs() {}

    public static void register() {
        var mod = FabricLoader.getInstance().getModContainer("snowclient").orElseThrow();
        for (int i = 0; i < IDS.length; i++) {
            ResourceManagerHelper.registerBuiltinResourcePack(
                    Identifier.fromNamespaceAndPath("snowclient", IDS[i]), mod,
                    Component.literal("Snow PvP " + NAMES[i]), ResourcePackActivationType.NORMAL);
        }
    }

    public static boolean on(String id) {
        return Minecraft.getInstance().getResourcePackRepository().getSelectedIds().contains("snowclient:" + id);
    }

    /** Turns one pack on and the others off. An empty id turns them all off. */
    public static void select(String id) {
        Minecraft mc = Minecraft.getInstance();
        PackRepository packs = mc.getResourcePackRepository();
        for (String other : IDS) packs.removePack("snowclient:" + other);
        if (!id.isEmpty()) packs.addPack("snowclient:" + id);
        mc.options.updateResourcePacks(packs);
    }
}
