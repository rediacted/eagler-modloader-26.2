package amethyst;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Compatibility entry point used by the HighSix build-time source hooks.
 *
 * The original client implementation lives in AmethystClient. Keeping this
 * facade avoids duplicate game logic while matching the names expected by
 * the patched Minecraft, GUI, and lightmap sources.
 */
public final class HighSixClient {
    private HighSixClient() {
    }

    public static void tick(Minecraft minecraft) {
        AmethystClient.tick(minecraft);
    }

    public static float brightness(float vanillaBrightness) {
        return AmethystClient.brightness(vanillaBrightness);
    }

    public static void renderHud(Minecraft minecraft, GuiGraphicsExtractor graphics) {
        AmethystClient.renderHud(minecraft, graphics);
    }
}
