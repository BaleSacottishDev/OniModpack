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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * The army screen (kingdoms.37). Tab 1: one card per Recruits group with its uniform as seven slots; click a slot to
 * pick from what the supply depots hold, right-click to clear, "Issue" dresses the group. Tab 2: the soldier roster;
 * click soldiers to pick them, then click a group on the right to move them there.
 */
public final class MilitaryScreen extends Screen {
    private static final int WOOD = 0xFF3B2414, WOOD_LIGHT = 0xFF6B4526, WOOD_EDGE = 0xFF24150B;
    private static final int PAPER = 0xFFEADBB8, PAPER_DARK = 0xFFD9C59A, PAPER_EDGE = 0xFFB59B6A, PAPER_HOVER = 0xFFE3D2AA;
    private static final int INK = 0xFF2A1C10, INK_SOFT = 0xFF5A4630, INK_OFF = 0xFF7A6448, CREAM = 0xFFF5EBD3, RED = 0xFFC0301E;
    private static final int CARD_H = 44, ROW = 14, SROW = 22, SLOT = 18;
    private static final String[] SLOT_KEYS = {"main", "off", "head", "chest", "legs", "feet", "ammo"};
    private static final ResourceLocation[] EMPTY_ICONS = {
            ResourceLocation.withDefaultNamespace("item/empty_slot_sword"), InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD,
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS, null};

    private MilitaryView view;
    private int tab, x0, y0, w, h, scroll, groupScroll;
    private final Set<UUID> picked = new HashSet<>();
    private EditBox search, name;
    private String searchText = "", nameText = "";
    /** Open picker: group and slot (slot -1 = copy-from list), or null. */
    private UUID pickGroup;
    private int pickSlot;

    private record Hot(int x, int y, int w, int h, Runnable left, Runnable right) {}

    private final List<Hot> hots = new ArrayList<>();
    private final List<Hot> overlayHots = new ArrayList<>();
    private ItemStack tooltip = ItemStack.EMPTY;
    private Component tooltipText;

    private MilitaryScreen(MilitaryView v) {
        super(v.title());
        this.view = v;
    }

    public static void show(MilitaryView v) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof MilitaryScreen open) {
            open.view = v;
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
        w = Math.min(width - 16, 440);
        h = Math.min(height - 16, 260);
        x0 = (width - w) / 2;
        y0 = (height - h) / 2;
        clearWidgets();
        search = new EditBox(font, x0 + 10, y0 + 46, 150, 14, t("search"));
        search.setValue(searchText);
        search.setHint(t("search"));
        search.setResponder(s -> {
            searchText = s;
            scroll = 0;
        });
        addRenderableWidget(search);
        name = new EditBox(font, x0 + w - 150, y0 + h - 22, 86, 14, t("new_group"));
        name.setMaxLength(32);
        name.setValue(nameText);
        name.setHint(t("new_group"));
        name.setResponder(s -> nameText = s);
        name.visible = tab == 1;
        addRenderableWidget(name);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // the vanilla dim layer is drawn first, under the frame (drawing it after made the whole screen look faded)
    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderTransparentBackground(g);
        hots.clear();
        overlayHots.clear();
        tooltip = ItemStack.EMPTY;
        tooltipText = null;
        boolean overlay = pickGroup != null;
        int imx = overlay ? -1 : mx, imy = overlay ? -1 : my;

        g.fill(x0 - 4, y0 - 4, x0 + w + 4, y0 + h + 4, WOOD_EDGE);
        g.fill(x0 - 3, y0 - 3, x0 + w + 3, y0 + h + 3, WOOD);
        g.drawCenteredString(font, view.title(), x0 + w / 2, y0 + 7, CREAM);
        int tw = 120;
        button(g, imx, imy, x0 + w / 2 - tw - 2, y0 + 22, tw, 16, t("tab_groups"), true, tab == 0, () -> setTab(0));
        button(g, imx, imy, x0 + w / 2 + 2, y0 + 22, tw, 16, t("tab_soldiers"), true, tab == 1, () -> setTab(1));

        int by = y0 + 64, bh = h - 64 - 44;
        g.fill(x0 + 7, by - 1, x0 + w - 7, by + bh + 1, PAPER_EDGE);
        g.fill(x0 + 8, by, x0 + w - 8, by + bh, PAPER);
        if (tab == 0) drawArmy(g, imx, imy, by, bh);
        else drawSoldiers(g, imx, imy, by, bh);

        // last order's result on a parchment strip
        int ry = y0 + h - 40;
        List<Component> rep = view.report();
        if (!rep.isEmpty()) {
            int rw = tab == 1 ? w - 176 : w - 16;
            g.fill(x0 + 8, ry, x0 + 8 + rw, ry + 20, PAPER_DARK);
            for (int i = 0; i < Math.min(2, rep.size()); i++) clip(g, rep.get(i), x0 + 11, ry + 1 + i * 10, rw - 6, INK);
        }
        super.render(g, mx, my, pt);
        if (overlay) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            drawPicker(g, mx, my);
            g.pose().popPose();
        }
        if (!tooltip.isEmpty()) g.renderTooltip(font, tooltip, mx, my);
        else if (tooltipText != null) g.renderTooltip(font, font.split(tooltipText, 200), mx, my);
    }

    private void setTab(int i) {
        tab = i;
        scroll = 0;
        pickGroup = null;
        init();
    }

    private boolean match(String... parts) {
        String q = searchText.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return true;
        for (String p : parts) if (p != null && p.toLowerCase(Locale.ROOT).contains(q)) return true;
        return false;
    }

    private void drawArmy(GuiGraphics g, int mx, int my, int by, int bh) {
        button(g, mx, my, x0 + w - 128, y0 + 45, 118, 16, t("issue_all"), !view.groups().isEmpty(), false, () -> send("issue", "*", ""));
        String hint = t("army_hint").getString();
        int hintW = w - 128 - 168 - 6;
        if (font.width(hint) > hintW) {
            g.drawString(font, font.plainSubstrByWidth(hint, hintW - font.width("...")) + "...", x0 + 168, y0 + 50, 0xFFE0C9A0, false);
            if (mx >= x0 + 168 && mx < x0 + 168 + hintW && my >= y0 + 46 && my < y0 + 60)
                tooltipText = t("army_hint");
        } else g.drawString(font, hint, x0 + 168, y0 + 50, 0xFFE0C9A0, false);
        List<MilitaryView.Group> shown = new ArrayList<>();
        for (MilitaryView.Group gr : view.groups()) if (match(gr.name(), gr.owner(), gr.station().getString())) shown.add(gr);
        if (view.groups().isEmpty()) {
            int ly = by + 8;
            for (var line : font.split(t("no_groups"), w - 40)) {
                g.drawString(font, line, x0 + 16, ly, INK_SOFT, false);
                ly += 10;
            }
            return;
        }
        int rows = Math.max(1, bh / CARD_H);
        scroll = Math.max(0, Math.min(scroll, shown.size() - rows));
        for (int i = 0; i < rows && i + scroll < shown.size(); i++) card(g, mx, my, shown.get(i + scroll), x0 + 10, by + 2 + i * CARD_H, w - 20);
        scrollbar(g, by, bh, shown.size(), rows, scroll);
    }

    private void card(GuiGraphics g, int mx, int my, MilitaryView.Group gr, int x, int y, int cw) {
        g.fill(x, y, x + cw, y + CARD_H - 3, PAPER_DARK);
        g.fill(x, y + CARD_H - 4, x + cw, y + CARD_H - 3, PAPER_EDGE);
        g.drawString(font, gr.name(), x + 4, y + 4, INK, false);
        int nameW = font.width(gr.name());
        clip(g, Component.literal(" · ").append(t("group_count", gr.members(), gr.loaded())).append(" · ").append(gr.station()),
                x + 4 + nameW, y + 4, cw - nameW - 12, INK_SOFT);
        int sy = y + 16;
        for (int s = 0; s < MilitaryView.SLOTS; s++) {
            ItemStack st = s < gr.items().size() ? gr.items().get(s) : ItemStack.EMPTY;
            boolean shortHere = (gr.shortMask() & (1 << s)) != 0;
            int sx = x + 4 + s * (SLOT + 2);
            slotBox(g, mx, my, sx, sy, st, s, shortHere);
            final int slot = s;
            hots.add(new Hot(sx, sy, SLOT, SLOT, () -> {
                pickGroup = gr.id();
                pickSlot = slot;
            }, () -> send("grp_set", gr.id().toString(), slot + "=")));
            if (in(mx, my, sx, sy, SLOT, SLOT)) {
                if (!st.isEmpty()) tooltip = st;
                else tooltipText = t("slot_tip", t("slot_" + SLOT_KEYS[s]));
                if (s == MilitaryView.SLOTS - 1 && !st.isEmpty()) {
                    tooltip = ItemStack.EMPTY;
                    tooltipText = t("ammo_tip", st.getHoverName(), st.getCount());
                }
            }
        }
        int bx = x + 4 + MilitaryView.SLOTS * (SLOT + 2) + 6;
        boolean any = gr.items().stream().anyMatch(st -> !st.isEmpty());
        int bw = Math.max(60, (x + cw - 4 - bx - 8) / 3);
        button(g, mx, my, bx, sy + 1, bw, 16, t("issue"), any, false, () -> send("issue", gr.id().toString(), ""));
        button(g, mx, my, bx + bw + 4, sy + 1, bw, 16, t("copy_from"), view.groups().size() > 1, false, () -> {
            pickGroup = gr.id();
            pickSlot = -1;
        });
        button(g, mx, my, bx + 2 * (bw + 4), sy + 1, bw, 16, t("copy_gear"), true, false, () -> send("grp_gear", gr.id().toString(), ""));
    }

    private void slotBox(GuiGraphics g, int mx, int my, int sx, int sy, ItemStack st, int s, boolean shortHere) {
        boolean hover = in(mx, my, sx, sy, SLOT, SLOT);
        g.fill(sx, sy, sx + SLOT, sy + SLOT, shortHere ? RED : 0xFF8B7355);
        g.fill(sx + 1, sy + 1, sx + SLOT - 1, sy + SLOT - 1, hover ? 0xFFF3E6C8 : 0xFFC6B28A);
        if (!st.isEmpty()) {
            g.renderItem(st, sx + 1, sy + 1);
            g.renderItemDecorations(font, st, sx + 1, sy + 1);
        } else if (EMPTY_ICONS[s] != null) {
            g.setColor(1f, 1f, 1f, 0.45f);
            g.blit(sx + 1, sy + 1, 0, 16, 16, minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(EMPTY_ICONS[s]));
            g.setColor(1f, 1f, 1f, 1f);
        } else {
            g.drawCenteredString(font, "➶", sx + SLOT / 2, sy + 5, 0xFF8B7355);
        }
    }

    private void drawPicker(GuiGraphics g, int mx, int my) {
        MilitaryView.Group gr = view.groups().stream().filter(o -> o.id().equals(pickGroup)).findFirst().orElse(null);
        if (gr == null) {
            pickGroup = null;
            return;
        }
        g.fill(0, 0, width, height, 0x88000000);
        int pw = 9 * (SLOT + 2) + 20, ph;
        List<ItemStack> cands = List.of();
        List<Integer> counts = List.of();
        List<MilitaryView.Group> others = new ArrayList<>();
        if (pickSlot >= 0) {
            cands = pickSlot < view.candidates().size() ? view.candidates().get(pickSlot) : List.of();
            counts = pickSlot < view.stock().size() ? view.stock().get(pickSlot) : List.of();
            ph = 58 + Math.max(1, (cands.size() + 8) / 9) * (SLOT + 2) + 24;
        } else {
            for (MilitaryView.Group o : view.groups()) if (!o.id().equals(gr.id()) && o.items().stream().anyMatch(st -> !st.isEmpty())) others.add(o);
            pw = 260;
            ph = 46 + Math.max(1, Math.min(8, others.size())) * 22 + 10;
        }
        int px = (width - pw) / 2, py = (height - ph) / 2;
        g.fill(px - 3, py - 3, px + pw + 3, py + ph + 3, WOOD_EDGE);
        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, WOOD);
        g.fill(px + 4, py + 22, px + pw - 4, py + ph - 4, PAPER);
        Component title = pickSlot >= 0 ? t("pick_title", t("slot_" + SLOT_KEYS[pickSlot]), gr.name()) : t("copy_title", gr.name());
        clip(g, title, px + 6, py + 7, pw - 28, CREAM);
        overlayButton(g, mx, my, px + pw - 18, py + 4, 14, 14, Component.literal("x"), () -> pickGroup = null);
        if (pickSlot >= 0) {
            int gy = py + 28;
            if (cands.isEmpty()) {
                int ly = gy + 2;
                for (var line : font.split(t("pick_empty"), pw - 16)) {
                    g.drawString(font, line, px + 8, ly, INK_SOFT, false);
                    ly += 10;
                }
            }
            for (int i = 0; i < cands.size(); i++) {
                ItemStack st = cands.get(i);
                int n = i < counts.size() ? counts.get(i) : 0;
                int sx = px + 10 + (i % 9) * (SLOT + 2), sy = gy + (i / 9) * (SLOT + 2);
                boolean hover = in(mx, my, sx, sy, SLOT, SLOT);
                g.fill(sx, sy, sx + SLOT, sy + SLOT, 0xFF8B7355);
                g.fill(sx + 1, sy + 1, sx + SLOT - 1, sy + SLOT - 1, hover ? 0xFFF3E6C8 : 0xFFC6B28A);
                g.renderItem(st, sx + 1, sy + 1);
                String c = n > 999 ? "999+" : String.valueOf(n);
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.drawString(font, c, sx + SLOT - font.width(c), sy + SLOT - 8, n > 0 ? 0xFFFFFFFF : 0xFFFF6060, true);
                g.pose().popPose();
                if (hover) tooltip = st;
                final String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
                final int slot = pickSlot;
                final UUID gid = gr.id();
                overlayHots.add(new Hot(sx, sy, SLOT, SLOT, () -> {
                    send("grp_set", gid.toString(), slot + "=" + id);
                    pickGroup = null;
                }, null));
            }
            int bottom = py + ph - 24;
            overlayButton(g, mx, my, px + 8, bottom, pw - 16, 16, t("slot_clear"), () -> {
                send("grp_set", gr.id().toString(), pickSlot + "=");
                pickGroup = null;
            });
            if (pickSlot == MilitaryView.SLOTS - 1) {
                ItemStack cur = pickSlot < gr.items().size() ? gr.items().get(pickSlot) : ItemStack.EMPTY;
                if (!cur.isEmpty()) {
                    overlayButton(g, mx, my, px + 8, bottom - 20, 40, 16, Component.literal("-16"), () -> send("grp_ammo", gr.id().toString(), "-16"));
                    g.drawCenteredString(font, t("ammo_count", cur.getCount()), px + pw / 2, bottom - 16, INK);
                    overlayButton(g, mx, my, px + pw - 48, bottom - 20, 40, 16, Component.literal("+16"), () -> send("grp_ammo", gr.id().toString(), "16"));
                }
            }
        } else {
            if (others.isEmpty()) g.drawString(font, t("copy_none"), px + 8, py + 30, INK_SOFT, false);
            for (int i = 0; i < Math.min(8, others.size()); i++) {
                MilitaryView.Group o = others.get(i);
                int ry = py + 26 + i * 22;
                boolean hover = in(mx, my, px + 6, ry, pw - 12, 20);
                g.fill(px + 6, ry, px + pw - 6, ry + 20, hover ? PAPER_HOVER : PAPER_DARK);
                clip(g, Component.literal(o.name()), px + 10, ry + 6, 90, INK);
                for (int s = 0; s < o.items().size(); s++) if (!o.items().get(s).isEmpty()) g.renderItem(o.items().get(s), px + 104 + s * 18, ry + 2);
                overlayHots.add(new Hot(px + 6, ry, pw - 12, 20, () -> {
                    send("grp_copy", gr.id().toString(), o.id().toString());
                    pickGroup = null;
                }, null));
            }
        }
    }

    private void drawSoldiers(GuiGraphics g, int mx, int my, int by, int bh) {
        int listW = w - 176;
        List<MilitaryView.Soldier> shown = new ArrayList<>();
        for (MilitaryView.Soldier s : view.soldiers())
            if (match(s.name().getString(), s.type(), groupName(s.group()), s.station().getString())) shown.add(s);
        g.drawString(font, t("soldier_count", shown.size(), view.soldiers().size(), picked.size()), x0 + 168, y0 + 50, 0xFFE0C9A0, false);
        int lx = x0 + 10;
        if (view.soldiers().isEmpty()) clip(g, t("no_soldiers"), lx + 4, by + 6, listW - 8, INK_SOFT);
        int rows = Math.max(1, (bh - 4) / SROW);
        scroll = Math.max(0, Math.min(scroll, shown.size() - rows));
        for (int i = 0; i < rows && i + scroll < shown.size(); i++) {
            MilitaryView.Soldier s = shown.get(i + scroll);
            int ry = by + 2 + i * SROW;
            boolean sel = picked.contains(s.id());
            if (sel || in(mx, my, lx, ry, listW, SROW)) g.fill(lx, ry, lx + listW, ry + SROW, sel ? PAPER_DARK : PAPER_HOVER);
            g.fill(lx + 2, ry + 7, lx + 10, ry + 15, 0xFF8B7355);
            g.fill(lx + 3, ry + 8, lx + 9, ry + 14, sel ? RED : PAPER);
            g.renderItem(s.main(), lx + 13, ry + 3);
            String hp = Math.round(s.hp()) + "/" + Math.round(s.maxHp());
            int hpW = font.width(hp);
            // line 1: name and health, line 2: group and where the soldier is stationed
            clip(g, s.name(), lx + 32, ry + 2, listW - 40 - hpW, INK);
            g.drawString(font, hp, lx + listW - 4 - hpW, ry + 2, s.hp() < s.maxHp() / 2 ? RED : INK_SOFT, false);
            clip(g, Component.literal(groupName(s.group()) + " · ").append(s.station()), lx + 32, ry + 12, listW - 36, INK_OFF);
            hots.add(new Hot(lx, ry, listW, SROW, () -> {
                if (!picked.remove(s.id())) picked.add(s.id());
            }, null));
        }
        scrollbar(g, by, bh, shown.size(), rows, scroll);
        button(g, mx, my, x0 + 8, y0 + h - 18, 100, 14, t("select_shown"), !shown.isEmpty(), false, () -> shown.forEach(s -> picked.add(s.id())));
        button(g, mx, my, x0 + 112, y0 + h - 18, 60, 14, t("select_none"), !picked.isEmpty(), false, picked::clear);

        // right column: click a group to move the picked soldiers there
        int cx = x0 + w - 160, cw = 150;
        g.fill(cx - 4, by, cx - 3, by + bh, PAPER_EDGE);
        clip(g, picked.isEmpty() ? t("move_hint") : t("move_to", picked.size()), cx, by + 4, cw, picked.isEmpty() ? INK_OFF : INK);
        int grows = Math.max(1, (bh - 18) / ROW);
        groupScroll = Math.max(0, Math.min(groupScroll, view.groups().size() - grows));
        for (int i = 0; i < grows && i + groupScroll < view.groups().size(); i++) {
            MilitaryView.Group gr = view.groups().get(i + groupScroll);
            int ry = by + 16 + i * ROW;
            boolean on = !picked.isEmpty();
            boolean hover = on && in(mx, my, cx, ry, cw, ROW - 1);
            g.fill(cx, ry, cx + cw, ry + ROW - 1, hover ? WOOD_LIGHT : on ? PAPER_DARK : PAPER);
            clip(g, Component.literal(gr.name()), cx + 4, ry + 3, cw - 30, hover ? CREAM : on ? INK : INK_OFF);
            g.drawString(font, String.valueOf(gr.members()), cx + cw - 20, ry + 3, hover ? CREAM : INK_OFF, false);
            if (on) hots.add(new Hot(cx, ry, cw, ROW - 1, () -> {
                PacketDistributor.sendToServer(new MilitaryAction("move", gr.id().toString(), "", new ArrayList<>(picked)));
                picked.clear();
            }, null));
        }
        button(g, mx, my, x0 + w - 60, y0 + h - 22, 52, 14, t("new_group_btn"), !picked.isEmpty() && !nameText.isBlank(), false, () -> {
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

    // ---------------------------------------------------------------- helpers

    private void scrollbar(GuiGraphics g, int by, int bh, int total, int rows, int at) {
        if (total <= rows) return;
        int sx = x0 + (tab == 1 ? w - 170 : w - 12);
        int th = Math.max(10, bh * rows / total), ty = by + (bh - th) * at / Math.max(1, total - rows);
        g.fill(sx, by + 2, sx + 2, by + bh - 2, PAPER_EDGE);
        g.fill(sx, ty, sx + 2, ty + th, INK_OFF);
    }

    private void button(GuiGraphics g, int mx, int my, int bx, int by, int bw, int bh, Component label, boolean on, boolean sel, Runnable run) {
        drawButton(g, mx, my, bx, by, bw, bh, label, on, sel);
        if (on) hots.add(new Hot(bx, by, bw, bh, run, null));
    }

    private void overlayButton(GuiGraphics g, int mx, int my, int bx, int by, int bw, int bh, Component label, Runnable run) {
        drawButton(g, mx, my, bx, by, bw, bh, label, true, false);
        overlayHots.add(new Hot(bx, by, bw, bh, run, null));
    }

    private void drawButton(GuiGraphics g, int mx, int my, int bx, int by, int bw, int bh, Component label, boolean on, boolean sel) {
        boolean hover = on && in(mx, my, bx, by, bw, bh);
        g.fill(bx, by, bx + bw, by + bh, WOOD_EDGE);
        g.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, sel ? 0xFF8C2A1A : !on ? 0xFF5E5040 : hover ? WOOD_LIGHT : 0xFF4E321B);
        int color = on || sel ? CREAM : 0xFFA89880;
        int lw = font.width(label);
        if (lw > bw - 4) clip(g, label, bx + 2, by + (bh - 8) / 2, bw - 4, color);
        else g.drawString(font, label, bx + (bw - lw) / 2, by + (bh - 8) / 2, color, false);
    }

    private void clip(GuiGraphics g, Component c, int x, int y, int cw, int color) {
        if (cw <= 0) return;
        if (font.width(c) <= cw) {
            g.drawString(font, c, x, y, color, false);
            return;
        }
        g.drawString(font, font.plainSubstrByWidth(c.getString(), cw - font.width("..")) + "..", x, y, color, false);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (pickGroup != null) {
            for (int i = overlayHots.size() - 1; i >= 0; i--) {
                Hot hh = overlayHots.get(i);
                if (b == 0 && in(mx, my, hh.x, hh.y, hh.w, hh.h)) {
                    click();
                    hh.left.run();
                    return true;
                }
            }
            pickGroup = null; // a click outside closes the picker
            return true;
        }
        if (super.mouseClicked(mx, my, b)) return true;
        for (int i = hots.size() - 1; i >= 0; i--) {
            Hot hh = hots.get(i);
            if (!in(mx, my, hh.x, hh.y, hh.w, hh.h)) continue;
            Runnable r = b == 0 ? hh.left : b == 1 ? hh.right : null;
            if (r == null) return false;
            click();
            r.run();
            return true;
        }
        return false;
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (pickGroup != null) return true;
        int d = (int) Math.signum(sy);
        if (tab == 1 && mx >= x0 + w - 164) groupScroll = Math.max(0, groupScroll - d);
        else scroll = Math.max(0, scroll - d);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE && pickGroup != null) {
            pickGroup = null;
            return true;
        }
        if ((search.isFocused() || name.isFocused()) && key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            super.keyPressed(key, scan, mods);
            return true;
        }
        if (ClientSetup.ARMY_KEY.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
