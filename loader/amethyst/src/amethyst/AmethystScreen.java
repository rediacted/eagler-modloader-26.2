package amethyst;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** AMETHYST's original in-game ClickGUI for Eaglercraft 26.2. */
public final class AmethystScreen extends Screen {
    private static final String[] CATEGORIES = {
        "Combat", "Visual", "Movement", "Player", "HUD", "Misc"
    };

    private static final Module[] MODULES = {
        new Module("auto_crystal", "Auto Crystal", "In development — not enabled in this build.", "Combat", false),
        new Module("auto_totem", "Auto Totem", "In development — not enabled in this build.", "Combat", false),

        new Module("fullbright", "Fullbright", "Boost the game's lightmap brightness.", "Visual", true),
        new Module("zoom", "Zoom", "Hold C while enabled to zoom in.", "Visual", true),

        new Module("toggle_sprint", "Toggle Sprint", "Keep sprint enabled while you play.", "Movement", true),

        new Module("fps", "FPS Counter", "Show the live frame rate on your HUD.", "HUD", true),
        new Module("coordinates", "Coordinates", "Show your live XYZ position.", "HUD", true),
        new Module("keystrokes", "Keystrokes", "Show live WASD and mouse-button inputs.", "HUD", true),

        new Module("inventory_manager", "Inventory Manager", "In development.", "Player", false),
        new Module("click_gui", "Click GUI", "Open this menu with Right Shift.", "Misc", true)
    };

    private String activeCategory = "Visual";

    public AmethystScreen() {
        super(Component.literal("AMETHYST Client"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(
        final GuiGraphicsExtractor graphics,
        final int mouseX,
        final int mouseY,
        final float partialTick
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.fill(0, 0, this.width, this.height, 0xA6000000);

        int panelWidth = Math.min(690, this.width - 24);
        int panelHeight = Math.min(390, this.height - 24);
        int panelX = (this.width - panelWidth) / 2;
        int panelY = (this.height - panelHeight) / 2;

        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF20E0B16);
        graphics.outline(panelX, panelY, panelWidth, panelHeight, 0xFF8A5DB7);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 3, 0xFFB98BEE);

        graphics.text(this.font, "AMETHYST", panelX + 20, panelY + 16, 0xFFF1E5FF);
        graphics.text(this.font, "EAGLERCRAFT 26.2  /  CLIENT BUILD", panelX + 132, panelY + 18, 0xFF9F8DAD);
        graphics.text(this.font, "RIGHT SHIFT", panelX + panelWidth - 92, panelY + 18, 0xFFBE9CEB);

        int tabY = panelY + 44;
        int tabStart = panelX + 16;
        int tabWidth = Math.min(94, (panelWidth - 32) / CATEGORIES.length);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int x = tabStart + i * tabWidth;
            boolean selected = CATEGORIES[i].equals(activeCategory);
            int color = selected ? 0xFF69448E : 0xFF191421;
            graphics.fill(x, tabY, x + tabWidth - 5, tabY + 25, color);
            if (selected) {
                graphics.fill(x, tabY + 23, x + tabWidth - 5, tabY + 25, 0xFFD5B2FF);
            }
            graphics.text(this.font, CATEGORIES[i], x + 8, tabY + 8, selected ? 0xFFFFFFFF : 0xFFB9AEC8);
        }

        graphics.fill(panelX + 16, panelY + 78, panelX + panelWidth - 16, panelY + 79, 0xFF30253D);
        graphics.text(this.font, activeCategory.toUpperCase(), panelX + 20, panelY + 91, 0xFFB991E7);

        List<Module> visible = visibleModules();
        if (visible.isEmpty()) {
            graphics.text(this.font, "No modules in this category yet.", panelX + 22, panelY + 128, 0xFFAAA0B7);
        } else {
            int gap = 12;
            int startX = panelX + 16;
            int startY = panelY + 113;
            int cardWidth = (panelWidth - 32 - gap) / 2;
            int cardHeight = 58;

            for (int i = 0; i < visible.size(); i++) {
                Module module = visible.get(i);
                int column = i % 2;
                int row = i / 2;
                int x = startX + column * (cardWidth + gap);
                int y = startY + row * 68;
                boolean enabled = module.ready && AmethystClient.isEnabled(module.id);
                int fill = enabled ? 0xFF21182D : 0xFF15121D;
                int edge = enabled ? 0xFF9F71CF : 0xFF393043;

                graphics.fill(x, y, x + cardWidth, y + cardHeight, fill);
                graphics.outline(x, y, cardWidth, cardHeight, edge);
                graphics.text(this.font, module.name, x + 12, y + 10, 0xFFF0E7F8);
                graphics.text(this.font, module.description, x + 12, y + 30, 0xFFAA9FB7);

                String status = module.ready ? (enabled ? "ON" : "OFF") : "WIP";
                int statusColor = !module.ready ? 0xFF9A8BA5 : (enabled ? 0xFFD8BCFF : 0xFF94899E);
                graphics.text(this.font, status, x + cardWidth - 34, y + 10, statusColor);
            }
        }

        int footerY = panelY + panelHeight - 22;
        graphics.text(this.font, "AMETHYST  /  ORIGINAL CLIENT MODULES", panelX + 18, footerY, 0xFF887B98);
        graphics.text(this.font, "Click a card to toggle", panelX + panelWidth - 145, footerY, 0xFFAFA2BF);
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        int panelWidth = Math.min(690, this.width - 24);
        int panelHeight = Math.min(390, this.height - 24);
        int panelX = (this.width - panelWidth) / 2;
        int panelY = (this.height - panelHeight) / 2;
        int mouseX = (int)event.x();
        int mouseY = (int)event.y();

        int tabY = panelY + 44;
        int tabStart = panelX + 16;
        int tabWidth = Math.min(94, (panelWidth - 32) / CATEGORIES.length);
        if (mouseY >= tabY && mouseY <= tabY + 25) {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int x = tabStart + i * tabWidth;
                if (mouseX >= x && mouseX <= x + tabWidth - 5) {
                    activeCategory = CATEGORIES[i];
                    return true;
                }
            }
        }

        List<Module> visible = visibleModules();
        int gap = 12;
        int startX = panelX + 16;
        int startY = panelY + 113;
        int cardWidth = (panelWidth - 32 - gap) / 2;
        int cardHeight = 58;
        for (int i = 0; i < visible.size(); i++) {
            int column = i % 2;
            int row = i / 2;
            int x = startX + column * (cardWidth + gap);
            int y = startY + row * 68;
            if (mouseX >= x && mouseX <= x + cardWidth && mouseY >= y && mouseY <= y + cardHeight) {
                Module module = visible.get(i);
                if (module.ready) {
                    AmethystClient.toggle(module.id);
                }
                return true;
            }
        }

        return mouseX >= panelX && mouseX <= panelX + panelWidth
            && mouseY >= panelY && mouseY <= panelY + panelHeight;
    }

    private List<Module> visibleModules() {
        List<Module> result = new ArrayList<>();
        for (Module module : MODULES) {
            if (module.category.equals(activeCategory)) result.add(module);
        }
        return result;
    }

    private static final class Module {
        final String id;
        final String name;
        final String description;
        final String category;
        final boolean ready;

        Module(String id, String name, String description, String category, boolean ready) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
            this.ready = ready;
        }
    }
}
