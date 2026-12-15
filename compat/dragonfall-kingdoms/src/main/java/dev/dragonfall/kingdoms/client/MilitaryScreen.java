package dev.dragonfall.kingdoms.client;

import dev.dragonfall.kingdoms.net.MilitaryAction;
import dev.dragonfall.kingdoms.net.MilitaryView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * The army screen (kingdoms.36), same wood-and-parchment look as the notice board. Three tabs: groups (pick each
 * group's uniform, issue uniforms), soldiers (every loaded soldier, select and move into a group) and uniforms
 * (named templates: weapon, offhand, four armour pieces and ammo, picked from what the depots hold).
 */
public final class MilitaryScreen extends Screen {
    private static final int W = 400, H = 236;
    private static final int WOOD = 0xFF3B2414, WOOD_LIGHT = 0xFF5C3A20, WOOD_EDGE = 0xFF24150B;
    private static final int PAPER = 0xFFEADBB8, PAPER_DARK = 0xFFD9C59A, PAPER_EDGE = 0xFFB59B6A;
    private static final int INK = 0xFF3A2A1A, INK_SOFT = 0xFF6E5638, INK_OFF = 0xFFA08C6C, CREAM = 0xFFF5EBD3, ACCENT = 0xFF8C2A1A;
    private static final int ROW = 12, BODY_Y = 46, BODY_H = 150;
    private static final String[] SLOT_KEYS = {"main", "off", "head", "chest", "legs", "feet", "ammo"};

    private MilitaryView view;
    private int tab, x0, y0, scroll;
    private UUID group;
    private String uniform = "";
    private int targetGroup = -1;
    private final Set<UUID> picked = new HashSet<>();
    private EditBox search, name;
    private String searchText = "", nameText = "";

    private record Hot(int x, int y, int w, int h, Runnable run) {}

    private final List<Hot> hots = new ArrayList<>();

    private MilitaryScreen(MilitaryView v) {
        super(v.title());
        this.view = v;
    }

    public static void show(MilitaryView v) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof MilitaryScreen open) {
            open.view = v;
            open.rebuild();
            return;
        }
        mc.setScreen(new MilitaryScreen(v));
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("army.dragonfall_kingdoms." + key, args);
    }

    private void send(String op, String a, String b) {
        PacketDistributor.sendToServer(MilitaryAction.of(op, a, b));
    }

    @Override
    protected void init() {
        x0 = (width - W) / 2;
        y0 = (height - H) / 2;
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        if (view.groups().stream().noneMatch(g -> g.id().equals(group))) group = view.groups().isEmpty() ? null : view.groups().get(0).id();
        if (view.uniforms().stream().noneMatch(u -> u.id().equals(uniform))) uniform = view.uniforms().isEmpty() ? "" : view.uniforms().get(0).id();
        if (targetGroup >= view.groups().size()) targetGroup = -1;
        search = new EditBox(font, x0 + 10, y0 + BODY_Y + 3, tab == 2 ? 120 : 160, 12, t("search"));
        search.setValue(searchText);
        search.setResponder(s -> {
            searchText = s;
            scroll = 0;
        });
        search.setHint(t("search"));
        if (tab != 2) addRenderableWidget(search);
        int nx = tab == 2 ? x0 + 150 : x0 + 190;
        name = new EditBox(font, nx, tab == 2 ? y0 + BODY_Y + 3 : y0 + H - 36, tab == 2 ? 140 : 110, 12, t("name"));
        name.setMaxLength(32);
        name.setValue(nameText);
        name.setResponder(s -> nameText = s);
        name.setHint(t(tab == 2 ? "uniform_name" : "new_group"));
        if (tab != 0) addRenderableWidget(name);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        hots.clear();
        int x = x0, y = y0;
        g.fill(x - 4, y - 4, x + W + 4, y + H + 4, WOOD_EDGE);
        g.fill(x - 3, y - 3, x + W + 3, y + H + 3, WOOD);
        g.fill(x + 6, y + 4, x + W - 6, y + 20, WOOD_LIGHT);
        g.drawCenteredString(font, view.title(), x + W / 2, y + 8, CREAM);
        String[] tabs = {"tab_groups", "tab_soldiers", "tab_uniforms"};
        int tw = (W - 16) / 3;
        for (int i = 0; i < 3; i++) {
            int tx = x + 8 + i * tw;
            final int ti = i;
            button(g, mx, my, tx, y + 24, tw - 4, 16, t(tabs[i]), true, i == tab, () -> {
                tab = ti;
                scroll = 0;
                rebuild();
            });
        }
        g.fill(x + 7, y + BODY_Y - 1, x + W - 7, y + BODY_Y + BODY_H + 1, PAPER_EDGE);
        g.fill(x + 8, y + BODY_Y, x + W - 8, y + BODY_Y + BODY_H, PAPER);
        switch (tab) {
            case 0 -> drawGroups(g, mx, my);
            case 1 -> drawSoldiers(g, mx, my);
            default -> drawUniforms(g, mx, my);
        }
        // last order's result
        int ry = y + BODY_Y + BODY_H + 4;
        for (int i = 0; i < Math.min(3, view.report().size()); i++) {
            clip(g, view.report().get(i), x + 8, ry + i * 10, tab == 0 ? W - 16 : 176, CREAM);
        }
        super.render(g, mx, my, pt);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        renderTransparentBackground(g);
    }

    private String uniformName(String id) {
        for (MilitaryView.Uniform u : view.uniforms()) if (u.id().equals(id)) return u.name();
        return "";
    }

    private boolean match(String... parts) {
        String q = searchText.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return true;
        for (String p : parts) if (p != null && p.toLowerCase(Locale.ROOT).contains(q)) return true;
        return false;
    }

    private void drawGroups(GuiGraphics g, int mx, int my) {
        int lx = x0 + 10, ly = y0 + BODY_Y + 18, lw = 170, rows = (BODY_H - 22) / ROW;
        List<MilitaryView.Group> shown = new ArrayList<>();
        for (MilitaryView.Group gr : view.groups())
            if (match(gr.name(), gr.owner(), uniformName(gr.uniform()), gr.station().getString())) shown.add(gr);
        if (view.groups().isEmpty()) clip(g, t("no_groups"), lx, ly + 2, lw, INK_OFF);
        scroll = Math.max(0, Math.min(scroll, shown.size() - rows));
        for (int i = 0; i < rows && i + scroll < shown.size(); i++) {
            MilitaryView.Group gr = shown.get(i + scroll);
            int ry = ly + i * ROW;
            boolean sel = gr.id().equals(group);
            boolean hover = in(mx, my, lx, ry, lw, ROW);
            if (sel || hover) g.fill(lx, ry, lx + lw, ry + ROW, sel ? PAPER_DARK : 0xFFE3D2AA);
            clip(g, Component.literal(gr.name()), lx + 2, ry + 2, 96, sel ? INK : INK_SOFT);
            String un = uniformName(gr.uniform());
            clip(g, Component.literal(un.isEmpty() ? "-" : un), lx + 100, ry + 2, 50, INK_OFF);
            g.drawString(font, String.valueOf(gr.members()), lx + lw - 16, ry + 2, INK_SOFT, false);
            hots.add(new Hot(lx, ry, lw, ROW, () -> group = gr.id()));
        }
        g.fill(x0 + 186, y0 + BODY_Y + 4, x0 + 187, y0 + BODY_Y + BODY_H - 4, PAPER_EDGE);
        MilitaryView.Group gr = view.groups().stream().filter(o -> o.id().equals(group)).findFirst().orElse(null);
        int dx = x0 + 194, dy = y0 + BODY_Y + 6, dw = W - 210;
        if (gr != null) {
            g.drawString(font, gr.name(), dx, dy, INK, false);
            clip(g, t("group_owner", gr.owner()), dx, dy + 11, dw, INK_OFF);
            clip(g, t("group_count", gr.members(), gr.loaded()), dx, dy + 22, dw, INK_SOFT);
            List<net.minecraft.util.FormattedCharSequence> st = font.split(t("group_station", gr.station()), dw);
            for (int i = 0; i < Math.min(3, st.size()); i++) g.drawString(font, st.get(i), dx, dy + 33 + i * 10, INK_SOFT, false);
            int uy = dy + 66;
            g.drawString(font, t("group_uniform"), dx, uy, INK, false);
            int idx = -1;
            for (int i = 0; i < view.uniforms().size(); i++) if (view.uniforms().get(i).id().equals(gr.uniform())) idx = i;
            final int cur = idx;
            int n = view.uniforms().size();
            button(g, mx, my, dx, uy + 11, 14, 14, Component.literal("<"), n > 0, false, () ->
                    send("grp_uniform", gr.id().toString(), cur - 1 < 0 ? "" : view.uniforms().get(cur - 1).id()));
            String un = uniformName(gr.uniform());
            g.fill(dx + 16, uy + 11, dx + dw - 16, uy + 25, PAPER_DARK);
            clip(g, un.isEmpty() ? t("uniform_none") : Component.literal(un), dx + 19, uy + 14, dw - 38, INK);
            button(g, mx, my, dx + dw - 14, uy + 11, 14, 14, Component.literal(">"), n > 0, false, () ->
                    send("grp_uniform", gr.id().toString(), cur + 1 >= n ? "" : view.uniforms().get(cur + 1).id()));
            if (cur >= 0) {
                List<ItemStack> items = view.uniforms().get(cur).items();
                for (int i = 0; i < items.size(); i++) icon(g, mx, my, items.get(i), dx + i * 18, uy + 28);
            }
            button(g, mx, my, dx, y0 + BODY_Y + BODY_H - 22, (dw - 4) / 2, 16, t("issue_group"), !gr.uniform().isEmpty(), false,
                    () -> send("issue", gr.id().toString(), ""));
        }
        int dwh = (dw - 4) / 2;
        button(g, mx, my, dx + dwh + 4, y0 + BODY_Y + BODY_H - 22, dwh, 16, t("issue_all"), true, false, () -> send("issue", "*", ""));
        if (view.uniforms().isEmpty()) clip(g, t("hint_make_uniform"), dx, y0 + BODY_Y + BODY_H - 34, dw, INK_OFF);
    }

    private void drawSoldiers(GuiGraphics g, int mx, int my) {
        int lx = x0 + 10, ly = y0 + BODY_Y + 18, lw = W - 20, rows = (BODY_H - 22) / ROW;
        List<MilitaryView.Soldier> shown = new ArrayList<>();
        for (MilitaryView.Soldier s : view.soldiers())
            if (match(s.name().getString(), s.type(), groupName(s.group()), s.station().getString())) shown.add(s);
        g.drawString(font, t("soldier_count", shown.size(), view.soldiers().size(), picked.size()), x0 + 176, y0 + BODY_Y + 5, INK_OFF, false);
        if (view.soldiers().isEmpty()) clip(g, t("no_soldiers"), lx, ly + 2, lw, INK_OFF);
        scroll = Math.max(0, Math.min(scroll, shown.size() - rows));
        for (int i = 0; i < rows && i + scroll < shown.size(); i++) {
            MilitaryView.Soldier s = shown.get(i + scroll);
            int ry = ly + i * ROW;
            boolean sel = picked.contains(s.id());
            if (sel || in(mx, my, lx, ry, lw, ROW)) g.fill(lx, ry, lx + lw, ry + ROW, sel ? PAPER_DARK : 0xFFE3D2AA);
            g.fill(lx + 1, ry + 2, lx + 9, ry + 10, PAPER_EDGE);
            g.fill(lx + 2, ry + 3, lx + 8, ry + 9, sel ? ACCENT : PAPER);
            g.pose().pushPose();
            g.pose().translate(lx + 11, ry - 1, 0);
            g.pose().scale(0.75f, 0.75f, 1);
            g.renderItem(s.main(), 0, 0);
            g.pose().popPose();
            clip(g, s.name(), lx + 26, ry + 2, 84, INK);
            clip(g, Component.literal(s.type()), lx + 112, ry + 2, 54, INK_SOFT);
            clip(g, Component.literal(groupName(s.group())), lx + 168, ry + 2, 70, INK_SOFT);
            clip(g, s.station(), lx + 240, ry + 2, 100, INK_OFF);
            g.drawString(font, Math.round(s.hp()) + "/" + Math.round(s.maxHp()), lx + lw - 34, ry + 2, s.hp() < s.maxHp() / 2 ? ACCENT : INK_SOFT, false);
            hots.add(new Hot(lx, ry, lw, ROW, () -> {
                if (!picked.remove(s.id())) picked.add(s.id());
            }));
        }
        // bottom bar: select, move to group, new group
        int by = y0 + H - 36;
        button(g, mx, my, x0 + 8, y0 + H - 18, 84, 14, t("select_shown"), !shown.isEmpty(), false, () -> shown.forEach(s -> picked.add(s.id())));
        button(g, mx, my, x0 + 96, y0 + H - 18, 50, 14, t("select_none"), !picked.isEmpty(), false, picked::clear);
        int n = view.groups().size();
        button(g, mx, my, x0 + 190, by + 18, 14, 14, Component.literal("<"), n > 0, false, () -> targetGroup = targetGroup <= 0 ? n - 1 : targetGroup - 1);
        g.fill(x0 + 206, by + 18, x0 + 290, by + 32, PAPER_DARK);
        clip(g, targetGroup < 0 || targetGroup >= n ? t("pick_group") : Component.literal(view.groups().get(targetGroup).name()), x0 + 209, by + 21, 78, INK);
        button(g, mx, my, x0 + 292, by + 18, 14, 14, Component.literal(">"), n > 0, false, () -> targetGroup = targetGroup + 1 >= n ? 0 : targetGroup + 1);
        button(g, mx, my, x0 + 310, by + 18, 82, 14, t("move"), !picked.isEmpty() && targetGroup >= 0 && targetGroup < n, false, () -> {
            PacketDistributor.sendToServer(new MilitaryAction("move", view.groups().get(targetGroup).id().toString(), "", new ArrayList<>(picked)));
            picked.clear();
        });
        button(g, mx, my, x0 + 304, by, 88, 14, t("move_new"), !picked.isEmpty() && !nameText.isBlank(), false, () -> {
            PacketDistributor.sendToServer(new MilitaryAction("move_new", nameText.trim(), "", new ArrayList<>(picked)));
            picked.clear();
            nameText = "";
            name.setValue("");
        });
    }

    private String groupName(UUID id) {
        if (id == null || id.equals(MilitaryView.NONE)) return "-";
        for (MilitaryView.Group gr : view.groups()) if (gr.id().equals(id)) return gr.name();
        return "?";
    }

    private void drawUniforms(GuiGraphics g, int mx, int my) {
        int lx = x0 + 10, ly = y0 + BODY_Y + 4, lw = 126, rows = (BODY_H - 26) / ROW;
        List<MilitaryView.Uniform> us = view.uniforms();
        scroll = Math.max(0, Math.min(scroll, us.size() - rows));
        for (int i = 0; i < rows && i + scroll < us.size(); i++) {
            MilitaryView.Uniform u = us.get(i + scroll);
            int ry = ly + i * ROW;
            boolean sel = u.id().equals(uniform);
            if (sel || in(mx, my, lx, ry, lw, ROW)) g.fill(lx, ry, lx + lw, ry + ROW, sel ? PAPER_DARK : 0xFFE3D2AA);
            clip(g, Component.literal(u.name()), lx + 2, ry + 2, lw - 4, sel ? INK : INK_SOFT);
            hots.add(new Hot(lx, ry, lw, ROW, () -> {
                uniform = u.id();
                nameText = u.name();
                name.setValue(u.name());
            }));
        }
        button(g, mx, my, lx, y0 + BODY_Y + BODY_H - 20, lw, 16, t("uniform_new"), us.size() < 64, false, () -> send("tpl_new", "", ""));
        g.fill(x0 + 142, y0 + BODY_Y + 4, x0 + 143, y0 + BODY_Y + BODY_H - 4, PAPER_EDGE);
        MilitaryView.Uniform u = us.stream().filter(o -> o.id().equals(uniform)).findFirst().orElse(null);
        int dx = x0 + 150, dy = y0 + BODY_Y + 20;
        if (u == null) {
            clip(g, t("hint_make_uniform"), dx, dy + 4, W - 170, INK_OFF);
            return;
        }
        button(g, mx, my, dx + 144, y0 + BODY_Y + 2, 52, 14, t("rename"), !nameText.isBlank() && !nameText.equals(u.name()), false,
                () -> send("tpl_rename", u.id(), nameText.trim()));
        button(g, mx, my, dx + 200, y0 + BODY_Y + 2, 36, 14, t("delete"), true, false, () -> send("tpl_delete", u.id(), ""));
        for (int s = 0; s < MilitaryView.SLOTS; s++) {
            int ry = dy + s * 17;
            g.drawString(font, t("slot_" + SLOT_KEYS[s]), dx, ry + 4, INK_SOFT, false);
            ItemStack cur = s < u.items().size() ? u.items().get(s) : ItemStack.EMPTY;
            List<ItemStack> cands = s < view.candidates().size() ? view.candidates().get(s) : List.of();
            int idx = -1;
            for (int i = 0; i < cands.size(); i++) if (ItemStack.isSameItem(cands.get(i), cur)) idx = i;
            final int ci = idx, slot = s;
            button(g, mx, my, dx + 56, ry, 14, 14, Component.literal("<"), !cands.isEmpty(), false, () -> setSlot(u, slot, cands, ci - 1));
            g.fill(dx + 72, ry - 1, dx + 88, ry + 15, PAPER_DARK);
            icon(g, mx, my, cur, dx + 72, ry - 1);
            button(g, mx, my, dx + 90, ry, 14, 14, Component.literal(">"), !cands.isEmpty(), false, () -> setSlot(u, slot, cands, ci + 1));
            clip(g, cur.isEmpty() ? t("slot_any") : cur.getHoverName(), dx + 108, ry + 4, s == MilitaryView.SLOTS - 1 ? 68 : 128, cur.isEmpty() ? INK_OFF : INK);
            if (s == MilitaryView.SLOTS - 1 && !cur.isEmpty()) {
                button(g, mx, my, dx + 180, ry, 26, 14, Component.literal("-16"), true, false, () -> send("tpl_ammo", u.id(), "-16"));
                button(g, mx, my, dx + 208, ry, 26, 14, Component.literal("+16"), true, false, () -> send("tpl_ammo", u.id(), "16"));
            }
        }
        button(g, mx, my, dx, y0 + BODY_Y + BODY_H - 20, 120, 16, t("copy_gear"), true, false, () -> send("tpl_copy", u.id(), ""));
        if (view.candidates().stream().allMatch(List::isEmpty)) clip(g, t("hint_depot"), dx + 124, y0 + BODY_Y + BODY_H - 16, W - 290, INK_OFF);
    }

    /** Next/previous candidate for a slot; stepping past either end clears it. */
    private void setSlot(MilitaryView.Uniform u, int slot, List<ItemStack> cands, int i) {
        if (cands.isEmpty()) return;
        String id = i < 0 || i >= cands.size() ? "" : BuiltInRegistries.ITEM.getKey(cands.get(i).getItem()).toString();
        if (i < -1) id = BuiltInRegistries.ITEM.getKey(cands.get(cands.size() - 1).getItem()).toString();
        send("tpl_set", u.id(), slot + "=" + id);
    }

    // ---------------------------------------------------------------- helpers

    private void icon(GuiGraphics g, int mx, int my, ItemStack st, int x, int y) {
        if (st.isEmpty()) return;
        g.renderItem(st, x, y);
        g.renderItemDecorations(font, st, x, y);
        if (in(mx, my, x, y, 16, 16)) g.renderTooltip(font, st, mx, my);
    }

    private void button(GuiGraphics g, int mx, int my, int bx, int by, int w, int h, Component label, boolean on, boolean sel, Runnable run) {
        boolean hover = on && in(mx, my, bx, by, w, h);
        g.fill(bx, by, bx + w, by + h, WOOD_EDGE);
        g.fill(bx + 1, by + 1, bx + w - 1, by + h - 1, sel ? ACCENT : !on ? 0xFF7A6A55 : hover ? WOOD_LIGHT : WOOD);
        int tw = font.width(label);
        if (tw > w - 4) clip(g, label, bx + 2, by + (h - 8) / 2, w - 4, on ? CREAM : 0xFFB8A888);
        else g.drawString(font, label, bx + (w - tw) / 2, by + (h - 8) / 2, on ? CREAM : 0xFFB8A888, false);
        if (on) hots.add(new Hot(bx, by, w, h, run));
    }

    private void clip(GuiGraphics g, Component c, int x, int y, int w, int color) {
        if (font.width(c) <= w) {
            g.drawString(font, c, x, y, color, false);
            return;
        }
        String s = font.plainSubstrByWidth(c.getString(), w - font.width("..")) + "..";
        g.drawString(font, s, x, y, color, false);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (super.mouseClicked(mx, my, b)) return true;
        if (b != 0) return false;
        for (int i = hots.size() - 1; i >= 0; i--) {
            Hot h = hots.get(i);
            if (in(mx, my, h.x, h.y, h.w, h.h)) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                h.run.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, scroll - (int) Math.signum(sy) * 3);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if ((search.isFocused() || name.isFocused()) && key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            return super.keyPressed(key, scan, mods) || true;
        }
        if (ClientSetup.ARMY_KEY.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
