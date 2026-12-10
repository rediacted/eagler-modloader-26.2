package amethyst;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/**
 * HighSix's original in-game client layer.
 *
 * This class is compiled into the Eaglercraft 26.2 game source by the HighSix
 * build step. It is not a browser overlay or a remote client redirect.
 */
public final class AmethystClient {
    private static final Map<String, Boolean> MODULES = new LinkedHashMap<>();
    private static KeyMapping menuKey;
    private static KeyMapping zoomKey;
    private static boolean zoomApplied;
    private static int previousFov = 70;

    static {
        MODULES.put("fps", true);
        MODULES.put("coordinates", false);
        MODULES.put("keystrokes", true);
        MODULES.put("fullbright", false);
        MODULES.put("zoom", false);
        MODULES.put("toggle_sprint", false);
    }

    private AmethystClient() {
    }

    private static void registerKeys() {
        if (menuKey != null) return;
        KeyMapping.Category category = KeyMapping.Category.eaglerFindOrRegister(
            Identifier.withDefaultNamespace("highsix")
        );
        menuKey = new KeyMapping("key.highsix.menu", 344, category); // Right Shift
        zoomKey = new KeyMapping("key.amethyst.zoom", 67, category);  // C
        System.out.println("[HighSix] Client keys registered (Right Shift: menu, C: zoom).");
    }

    /** Called from Minecraft.handleKeybinds() each client tick. */
    public static void tick(Minecraft minecraft) {
        registerKeys();

        while (menuKey.consumeClick()) {
            Screen current = minecraft.gui.screen();
            if (current instanceof AmethystScreen) {
                minecraft.gui.setScreen(null);
            } else if (current == null && minecraft.player != null) {
                minecraft.gui.setScreen(new AmethystScreen());
            }
        }

        if (minecraft.player != null && isEnabled("toggle_sprint")) {
            minecraft.player.setSprinting(true);
        }

        if (minecraft.player != null && isEnabled("zoom") && zoomKey.isDown()) {
            if (!zoomApplied) {
                previousFov = minecraft.options.fov().get();
                zoomApplied = true;
            }
            minecraft.options.fov().set(30);
        } else if (zoomApplied) {
            minecraft.options.fov().set(previousFov);
            zoomApplied = false;
        }
    }

    public static boolean isEnabled(String id) {
        return Boolean.TRUE.equals(MODULES.get(id));
    }

    public static void toggle(String id) {
        if (!MODULES.containsKey(id)) return;
        MODULES.put(id, !isEnabled(id));
    }

    /** Gamma hook used by LightmapRenderStateExtractor. */
    public static float brightness(float vanillaBrightness) {
        return isEnabled("fullbright") ? 2.5F : vanillaBrightness;
    }

    /** Called from Gui.extractRenderState() while the world HUD is being drawn. */
    public static void renderHud(Minecraft minecraft, GuiGraphicsExtractor graphics) {
        if (minecraft.player == null || minecraft.gui.screen() instanceof AmethystScreen) return;

        int left = 10;
        int top = 10;

        if (isEnabled("fps")) {
            String value = "FPS  " + minecraft.getFps();
            hudBox(graphics, left, top, Math.max(88, minecraft.font.width(value) + 16), 19);
            graphics.text(minecraft.font, value, left + 8, top + 5, 0xFFFFE3E6);
            top += 24;
        }

        if (isEnabled("coordinates")) {
            String value = "XYZ  " + minecraft.player.getBlockX() + " / "
                + minecraft.player.getBlockY() + " / " + minecraft.player.getBlockZ();
            hudBox(graphics, left, top, Math.max(150, minecraft.font.width(value) + 16), 19);
            graphics.text(minecraft.font, value, left + 8, top + 5, 0xFFFFE3E6);
            top += 24;
        }

        if (isEnabled("keystrokes")) {
            int keyTop = top;
            drawKey(graphics, minecraft, "W", minecraft.options.keyUp.isDown(), left + 22, keyTop);
            drawKey(graphics, minecraft, "A", minecraft.options.keyLeft.isDown(), left, keyTop + 22);
            drawKey(graphics, minecraft, "S", minecraft.options.keyDown.isDown(), left + 22, keyTop + 22);
            drawKey(graphics, minecraft, "D", minecraft.options.keyRight.isDown(), left + 44, keyTop + 22);
            drawKey(graphics, minecraft, "J", minecraft.options.keyAttack.isDown(), left, keyTop + 44);
            drawKey(graphics, minecraft, "R", minecraft.options.keyUse.isDown(), left + 44, keyTop + 44);
        }
    }

    private static void hudBox(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xB910080B);
        graphics.fill(x, y, x + 2, y + height, 0xFFE34A5F);
        graphics.outline(x, y, width, height, 0x88A52B3A);
    }

    private static void drawKey(
        GuiGraphicsExtractor graphics,
        Minecraft minecraft,
        String label,
        boolean pressed,
        int x,
        int y
    ) {
        int background = pressed ? 0xFFFF6B7A : 0xB910080B;
        int foreground = pressed ? 0xFF260B10 : 0xFFFFE3E6;
        graphics.fill(x, y, x + 20, y + 19, background);
        graphics.outline(x, y, 20, 19, pressed ? 0xFFEAD7FF : 0x88A52B3A);
        graphics.centeredText(minecraft.font, label, x + 10, y + 5, foreground);
    }
}
