package xox.labvorty.ultra_secret_settings.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderStack;
import xox.labvorty.vortylib.data.post.PostProcessingManager;

import java.util.function.IntConsumer;

abstract class ShaderMenuScreen extends Screen {
    protected static final int ROW_HEIGHT = 24;
    protected final Screen parent;
    protected int listWidth;
    protected int listX;
    protected int listTop;
    protected int footerY;
    protected int rows;
    protected int page;
    private boolean saveFailed;

    protected ShaderMenuScreen(Component title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    protected void layout(int top, int rowHeight) {
        listWidth = Math.min(width - 16, 500);
        listX = (width - listWidth) / 2;
        listTop = top;
        footerY = height - 29;
        rows = Math.max(1, (footerY - 26 - listTop) / rowHeight);
    }

    protected Button button(String text, int x, int y, int buttonWidth, Runnable action) {
        Button button = Button.builder(Component.literal(text), pressed -> action.run())
                .bounds(x, y, buttonWidth, 20)
                .build();

        return addRenderableWidget(button);
    }

    protected void pager(int count, IntConsumer changed) {
        int pages = Math.max(1, (count + rows - 1) / rows);
        page = Math.clamp(page, 0, pages - 1);
        int x = width / 2 - 60;
        int y = footerY - 24;
        button("<", x, y, 22, () -> changed.accept(page - 1)).active = page > 0;
        button((page + 1) + " / " + pages, x + 26, y, 68, () -> {}).active = false;
        button(">", x + 98, y, 22, () -> changed.accept(page + 1)).active = page + 1 < pages;
    }

    protected void clampPage(int count) {
        page = Math.clamp(page, 0, Math.max(0, (count - 1) / rows));
    }

    protected void refresh() {
        setFocused(null);
        clearWidgets();
        init();
    }

    protected void drawClipped(GuiGraphics graphics, String text, int x, int y, int maxWidth, int color) {
        String visible = font.plainSubstrByWidth(text, Math.max(1, maxWidth));

        if (!visible.equals(text)) {
            visible = font.plainSubstrByWidth(text, Math.max(1, maxWidth - 10)) + "...";
        }

        graphics.drawString(font, visible, x, y, color, true);
    }

    protected void setTooltip(Button button, String details) {
        button.setTooltip(Tooltip.create(Component.literal(details)));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {

    }

    protected void drawFrame(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft.level == null) {
            super.renderBackground(graphics, mouseX, mouseY, partialTick);
        }

        graphics.fill(listX - 3, listTop - 3, listX + listWidth + 3, footerY - 28, 0x90101010);
        graphics.drawCenteredString(font, title, width / 2, 8, 0xFFFFFF);

        if (saveFailed) {
            graphics.drawCenteredString(font, Component.literal("Could not save; press Done again to close"), width / 2, 20, 0xFF7777);
        } else if (!PostProcessingManager.isEnabled()) {
            graphics.drawCenteredString(font, Component.literal("Effects disabled in VortyLib"), width / 2, 20, 0xFFAA55);
        } else if (minecraft.level == null) {
            graphics.drawCenteredString(font, Component.literal("Enter a world to preview"), width / 2, 20, 0xFFAA55);
        }
    }

    @Override
    public void onClose() {
        if (!ShaderStack.save() && !saveFailed) {
            saveFailed = true;

            return;
        }

        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        ShaderStack.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
