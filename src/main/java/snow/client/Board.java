package snow.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.Comparator;
import java.util.List;

/** Draws the sidebar scoreboard in your menu colors, where and how big you like. */
public final class Board {
    private Board() {}

    public static void draw(GuiGraphics g, Objective objective) {
        Font font = Minecraft.getInstance().font;
        Scoreboard board = objective.getScoreboard();
        boolean numbers = !Config.on("Hide board numbers");

        List<PlayerScoreEntry> rows = board.listPlayerScores(objective).stream()
                .filter(e -> !e.isHidden())
                .sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed()
                        .thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER))
                .limit(15)
                .toList();

        Component title = objective.getDisplayName();
        int width = font.width(title);
        for (PlayerScoreEntry row : rows) {
            int extra = numbers ? font.width(" " + row.value()) + 4 : 0;
            width = Math.max(width, font.width(name(board, row)) + extra);
        }
        width += 8;
        int height = 13 + rows.size() * 10;

        float size = Config.number("boardSize", 100) / 100f;
        // 0 is the left or top edge of the screen, 100 is the right or bottom edge.
        float x = (g.guiWidth() - width * size) * Config.number("boardX", 100) / 100f;
        float y = (g.guiHeight() - height * size) * Config.number("boardY", 50) / 100f;

        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(size, size);
        g.fill(0, 0, width, height, Theme.back());
        g.fill(0, 0, width, 1, Theme.accent());
        g.drawString(font, title, (width - font.width(title)) / 2, 3, Theme.accent(), false);
        int line = 13;
        for (PlayerScoreEntry row : rows) {
            g.drawString(font, name(board, row), 4, line, Theme.text(), false);
            if (numbers) {
                String value = Integer.toString(row.value());
                g.drawString(font, value, width - 4 - font.width(value), line, Theme.accent(), false);
            }
            line += 10;
        }
        g.pose().popMatrix();
    }

    private static Component name(Scoreboard board, PlayerScoreEntry row) {
        return PlayerTeam.formatNameForTeam(board.getPlayersTeam(row.owner()), row.ownerName());
    }
}
