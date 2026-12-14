package com.starfleettech.client;

import com.starfleettech.MachineActionPacket;
import com.starfleettech.ModNetwork;
import com.starfleettech.OpenMachinePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** The screen for the Fabricator, Replicator and Warp Console: a list on the left, details and an action button. */
public class MachineScreen extends Screen {
    private static final int W = 340;
    private static final int H = 214;
    private static final int ROW = 12;
    private static final int LIST_X = 8;
    private static final int LIST_WIDTH = 142;
    private static final int LIST_Y = 30;
    private static int savedScroll;

    private final OpenMachinePacket data;
    private int left;
    private int top;
    private int scroll;

    public MachineScreen(OpenMachinePacket data) {
        super(Component.literal(data.title()));
        this.data = data;
        this.scroll = savedScroll;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;

        Button action = Button.builder(Component.literal(data.actionLabel()), button -> send(data.selected(), true))
                .bounds(left + W - 124, top + H - 26, 116, 18).build();
        action.active = data.actionEnabled();
        addRenderableWidget(action);
        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(left + 8, top + H - 26, 70, 18).build());
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    private int visibleRows() {
        return (H - 66) / ROW;
    }

    private int maxScroll() {
        return Math.max(0, data.entries().size() - visibleRows());
    }

    private void send(int index, boolean act) {
        savedScroll = scroll;
        ModNetwork.CHANNEL.sendToServer(new MachineActionPacket(data.mode(), data.pos(), index, act));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(left, top, left + W, top + H, 0xF00B1118);
        graphics.fill(left + 2, top + 2, left + W - 2, top + H - 2, 0xF0152230);
        graphics.drawString(font, data.title(), left + 10, top + 10, 0xFF55FFFF, false);

        List<String> entries = data.entries();
        int rows = visibleRows();
        for (int i = 0; i < rows && scroll + i < entries.size(); i++) {
            int index = scroll + i;
            String raw = entries.get(index);
            boolean enabled = raw.startsWith("1|");
            String label = font.plainSubstrByWidth(raw.substring(2), LIST_WIDTH - 8);
            int y = top + LIST_Y + i * ROW;
            if (index == data.selected()) {
                graphics.fill(left + LIST_X, y, left + LIST_X + LIST_WIDTH, y + ROW, 0xFF2A4A66);
            }
            int color = index == data.selected() ? 0xFFFFFF55 : (enabled ? 0xFFFFFFFF : 0xFF777777);
            graphics.drawString(font, label, left + LIST_X + 4, y + 2, color, false);
        }
        if (entries.size() > rows) {
            graphics.drawString(font, "scroll: mouse wheel", left + LIST_X, top + LIST_Y + rows * ROW + 4, 0xFF667788, false);
        }

        int y = top + LIST_Y;
        for (String raw : data.details()) {
            int color = 0xFFFFFFFF;
            String text = raw;
            if (raw.startsWith("+ ")) {
                color = 0xFF55FF55;
                text = raw.substring(2);
            } else if (raw.startsWith("- ")) {
                color = 0xFFFF5555;
                text = raw.substring(2);
            }
            for (FormattedCharSequence wrapped : font.split(Component.literal(text), W - 176)) {
                if (y < top + H - 34) {
                    graphics.drawString(font, wrapped, left + 160, y, color, false);
                }
                y += 10;
            }
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double relX = mouseX - left - LIST_X;
        double relY = mouseY - top - LIST_Y;
        if (relX >= 0 && relX < LIST_WIDTH && relY >= 0 && relY < visibleRows() * ROW) {
            int index = scroll + (int) (relY / ROW);
            if (index < data.entries().size()) {
                send(index, false);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scroll -= (int) Math.signum(delta);
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        savedScroll = scroll;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
