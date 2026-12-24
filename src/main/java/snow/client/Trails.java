package snow.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Particles left behind you while you move. Only you can see them. */
public final class Trails {
    public static final String[] NAMES = {"Off", "Snow", "Hearts", "Flames", "Soul fire",
            "Cherry", "Sparkle", "Menu color", "Rainbow"};
    private static int ticks;

    private Trails() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Trails::tick);
    }

    private static void tick(Minecraft mc) {
        int pick = Config.get("trail", NAMES.length);
        if (pick == 0 || mc.player == null || mc.level == null || mc.isPaused()) return;
        if (mc.player.isInvisible() || mc.player.isSpectator()) return;
        double movedX = mc.player.getX() - mc.player.xo;
        double movedY = mc.player.getY() - mc.player.yo;
        double movedZ = mc.player.getZ() - mc.player.zo;
        if (movedX * movedX + movedY * movedY + movedZ * movedZ < 0.001) return;
        if (++ticks % 2 != 0) return;

        ParticleOptions particle = switch (pick) {
            case 1 -> ParticleTypes.SNOWFLAKE;
            case 2 -> ParticleTypes.HEART;
            case 3 -> ParticleTypes.FLAME;
            case 4 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 5 -> ParticleTypes.CHERRY_LEAVES;
            case 6 -> ParticleTypes.END_ROD;
            case 7 -> new DustParticleOptions(Theme.accent() & 0xFFFFFF, 1.2f);
            default -> new DustParticleOptions(
                    java.awt.Color.HSBtoRGB((ticks % 60) / 60f, 0.8f, 1f) & 0xFFFFFF, 1.2f);
        };
        double spreadX = (Math.random() - 0.5) * 0.4;
        double spreadZ = (Math.random() - 0.5) * 0.4;
        mc.level.addParticle(particle, mc.player.getX() + spreadX, mc.player.getY() + 0.15,
                mc.player.getZ() + spreadZ, 0, 0, 0);
    }
}
