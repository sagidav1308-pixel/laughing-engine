package com.starfleettech.client;

import com.starfleettech.AssistantBrain;
import com.starfleettech.Lore;
import com.starfleettech.Missions;
import com.starfleettech.WarpDestinations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** The PDA: missions, ship checklist, scan database, planet notes and the ship computer. */
public class PdaScreen extends Screen {
    private static final int W = 360;
    private static final int H = 224;
    private static final int LINE_HEIGHT = 10;
    private static final String[] TAB_NAMES = {"Missions", "Ship", "Database", "Planets", "Computer"};
    private static final int TAB_COMPUTER = 4;

    private record Row(FormattedCharSequence text, int color) {}

    private final Set<String> completed;
    private final Set<String> scans;
    private final String dimension;
    private final List<String> chat = new ArrayList<>();

    private int tab = 0;
    private int scroll = 0;
    private int left;
    private int top;
    private EditBox input;
    private List<Row> rows = new ArrayList<>();

    public PdaScreen(List<String> completed, List<String> scans, String dimension) {
        super(Component.literal("PDA"));
        this.completed = new HashSet<>(completed);
        this.scans = new HashSet<>(scans);
        this.dimension = dimension;
        chat.add("Computer: Ship computer online. Ask me anything, or say 'what next'.");
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;

        int buttonWidth = (W - 12) / TAB_NAMES.length;
        for (int i = 0; i < TAB_NAMES.length; i++) {
            final int index = i;
            addRenderableWidget(Button.builder(Component.literal(TAB_NAMES[i]), button -> setTab(index))
                    .bounds(left + 6 + i * buttonWidth, top + 6, buttonWidth - 2, 18)
                    .build());
        }

        input = new EditBox(font, left + 8, top + H - 24, W - 16, 16, Component.literal("Ask the computer"));
        input.setMaxLength(100);
        addRenderableWidget(input);

        setTab(tab);
    }

    private void setTab(int newTab) {
        tab = newTab;
        scroll = 0;
        input.visible = (tab == TAB_COMPUTER);
        input.setEditable(tab == TAB_COMPUTER);
        if (tab == TAB_COMPUTER) {
            setFocused(input);
            input.setFocused(true);
        } else {
            input.setFocused(false);
        }
        rebuild();
        if (tab == TAB_COMPUTER) {
            scroll = maxScroll();
        }
    }

    private int visibleLines() {
        int areaHeight = H - 34 - (tab == TAB_COMPUTER ? 34 : 10);
        return areaHeight / LINE_HEIGHT;
    }

    private int maxScroll() {
        return Math.max(0, rows.size() - visibleLines());
    }

    private void add(List<Row> out, String text, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), W - 28)) {
            out.add(new Row(line, color));
        }
    }

    private void rebuild() {
        List<Row> out = new ArrayList<>();
        switch (tab) {
            case 0 -> buildMissions(out);
            case 1 -> buildShip(out);
            case 2 -> buildDatabase(out);
            case 3 -> buildPlanets(out);
            default -> {
                for (String line : chat) {
                    add(out, line, line.startsWith("You:") ? 0xFFFFFF55 : 0xFF88DDFF);
                }
            }
        }
        rows = out;
    }

    private void buildMissions(List<Row> out) {
        Missions.Mission next = Missions.nextOpen(completed);
        add(out, "Completed: " + completed.size() + " / " + Missions.ALL.size(), 0xFFAAAAAA);
        if (next != null) {
            add(out, "NEXT OBJECTIVE: " + next.title(), 0xFF55FFFF);
            add(out, next.text(), 0xFFFFFFFF);
        } else {
            add(out, "All missions complete.", 0xFFFFD700);
        }
        out.add(new Row(FormattedCharSequence.EMPTY, 0));
        int currentChapter = -1;
        for (Missions.Mission mission : Missions.ALL) {
            if (mission.chapter() != currentChapter) {
                currentChapter = mission.chapter();
                add(out, Missions.CHAPTERS[currentChapter], 0xFFFFAA00);
            }
            boolean done = completed.contains(mission.id());
            add(out, (done ? "[x] " : "[ ] ") + mission.title(), done ? 0xFF55FF55 : 0xFFBBBBBB);
        }
    }

    private void buildShip(List<Row> out) {
        Minecraft mc = Minecraft.getInstance();
        add(out, "Dimension: " + dimension, 0xFFFFFFFF);
        if (mc.player != null) {
            BlockPos pos = mc.player.blockPosition();
            add(out, "Position: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ(), 0xFFFFFFFF);
        }
        out.add(new Row(FormattedCharSequence.EMPTY, 0));
        add(out, "Drive checklist (parts you have built):", 0xFFFFAA00);
        add(out, check("warp_core", "Warp Core"), colorFor("warp_core"));
        add(out, check("impulse_engine", "Impulse Engine"), colorFor("impulse_engine"));
        add(out, check("helm_console", "Helm Console"), colorFor("helm_console"));
        add(out, check("warp_console", "Warp Console"), colorFor("warp_console"));
        add(out, check("pilot_station", "Ship Helm (Eureka)"), colorFor("pilot_station"));
        add(out, check("drive_check", "Warp drive verified READY"), colorFor("drive_check"));
        out.add(new Row(FormattedCharSequence.EMPTY, 0));
        add(out, "Right-click a Helm Console on your ship for live position, speed and drive status.", 0xFFAAAAAA);
    }

    private String check(String missionId, String label) {
        return (completed.contains(missionId) ? "[x] " : "[ ] ") + label;
    }

    private int colorFor(String missionId) {
        return completed.contains(missionId) ? 0xFF55FF55 : 0xFFBBBBBB;
    }

    private void buildDatabase(List<Row> out) {
        if (scans.isEmpty()) {
            add(out, "No scans yet. Use your Tricorder on blocks and creatures.", 0xFFBBBBBB);
            return;
        }
        add(out, "Scanned: " + scans.size(), 0xFFAAAAAA);
        for (String id : new TreeSet<>(scans)) {
            add(out, id, 0xFF55FFFF);
            add(out, "  " + Lore.scanInfo(id), 0xFFDDDDDD);
        }
    }

    private void buildPlanets(List<Row> out) {
        for (WarpDestinations.Destination destination : WarpDestinations.LIST) {
            String id = destination.dimension().toString();
            add(out, destination.name() + (id.equals(dimension) ? "  (you are here)" : ""), 0xFFFFAA00);
            add(out, "  " + Lore.planetInfo(id), 0xFFDDDDDD);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(left, top, left + W, top + H, 0xF00B1118);
        graphics.fill(left + 2, top + 2, left + W - 2, top + H - 2, 0xF0152230);

        int areaTop = top + 32;
        int visible = visibleLines();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        for (int i = 0; i < visible && i + scroll < rows.size(); i++) {
            Row row = rows.get(i + scroll);
            graphics.drawString(font, row.text(), left + 10, areaTop + i * LINE_HEIGHT, row.color(), false);
        }
        if (rows.size() > visible) {
            graphics.drawString(font, "scroll: mouse wheel", left + W - 100, top + H - (tab == TAB_COMPUTER ? 38 : 12),
                    0xFF667788, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scroll -= (int) Math.signum(delta) * 3;
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (tab == TAB_COMPUTER && (keyCode == 257 || keyCode == 335) && input.isFocused()) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void submit() {
        String question = input.getValue().trim();
        if (question.isEmpty()) {
            return;
        }
        chat.add("You: " + question);
        chat.add("Computer: " + AssistantBrain.answer(question, completed, scans));
        input.setValue("");
        rebuild();
        scroll = maxScroll();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
