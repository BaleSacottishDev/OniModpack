package dev.dragonfall.kingdoms.client;

import dev.dragonfall.kingdoms.net.BoardAction;
import dev.dragonfall.kingdoms.net.BoardView;
import dev.dragonfall.kingdoms.net.ManageAction;
import dev.dragonfall.kingdoms.net.ManageView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * The kingdom notice board: a wooden frame with pinned parchment. Tabs across the top (town, taxes, notices,
 * diplomacy, army, news), a list of notices on the left when a tab has several, the selected notice in the middle,
 * what it costs or pays on the right, and its buttons at the bottom. Keys: 1-6 tabs, up/down notices, Enter = button.
 */
public final class BoardScreen extends Screen {
    private static final int W = 340, H = 214;
    // palette: dark wood frame, parchment, ink
    private static final int WOOD = 0xFF3B2414, WOOD_LIGHT = 0xFF5C3A20, WOOD_EDGE = 0xFF24150B;
    private static final int PAPER = 0xFFEADBB8, PAPER_DARK = 0xFFD9C59A, PAPER_EDGE = 0xFFB59B6A;
    private static final int INK = 0xFF3A2A1A, INK_SOFT = 0xFF6E5638, INK_OFF = 0xFFA08C6C, CREAM = 0xFFF5EBD3, PIN = 0xFFB32424;

    private BoardView view;
    private int tab, entry;
    private int x0, y0;
    /** Management screen: the towns down the left (null on a notice board). */
    private ManageView manage;
    private int town;
    private static final int TOWN_W = 104;

    private BoardScreen(BoardView v) {
        super(v.title());
        this.view = v;
    }

    /** Opens the management screen, or refreshes it in place keeping the town, tab and notice. */
    public static void showManage(ManageView m) {
        Minecraft mc = Minecraft.getInstance();
        BoardScreen open = mc.screen instanceof BoardScreen b && b.manage != null ? b : null;
        String townKey = open == null ? "" : open.manage.towns().get(open.town).key();
        String tk = open == null || open.current() == null ? "" : open.current().key();
        String ek = open == null || open.currentEntry() == null ? "" : open.currentEntry().key();
        BoardScreen sc = open != null ? open : new BoardScreen(m.towns().get(0).view());
        sc.manage = m;
        sc.town = 0;
        for (int i = 0; i < m.towns().size(); i++) if (m.towns().get(i).key().equals(townKey)) sc.town = i;
        sc.view = m.towns().get(sc.town).view();
        sc.tab = 0;
        sc.entry = 0;
        for (int i = 0; i < sc.view.tabs().size(); i++) if (sc.view.tabs().get(i).key().equals(tk)) sc.tab = i;
        BoardView.Tab t = sc.current();
        if (t != null) for (int i = 0; i < t.entries().size(); i++) if (t.entries().get(i).key().equals(ek)) sc.entry = i;
        if (open == null) mc.setScreen(sc);
        else sc.init(mc, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
    }

    private void pickTown(int i) {
        if (manage == null || i < 0 || i >= manage.towns().size() || i == town) return;
        town = i;
        view = manage.towns().get(i).view();
        tab = 0;
        entry = 0;
        click();
    }

    /** Opens the screen, or refreshes it in place after a button (keeping the selection). */
    public static void show(BoardView v) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof BoardScreen open && open.manage == null && open.view.pos().equals(v.pos())) {
            String tk = open.current() == null ? "" : open.current().key();
            String ek = open.currentEntry() == null ? "" : open.currentEntry().key();
            open.view = v;
            open.tab = 0;
            open.entry = 0;
            for (int i = 0; i < v.tabs().size(); i++) if (v.tabs().get(i).key().equals(tk)) open.tab = i;
            BoardView.Tab t = open.current();
            if (t != null) for (int i = 0; i < t.entries().size(); i++) if (t.entries().get(i).key().equals(ek)) open.entry = i;
            return;
        }
        mc.setScreen(new BoardScreen(v));
    }

    private BoardView.Tab current() {
        return tab < view.tabs().size() ? view.tabs().get(tab) : null;
    }

    private BoardView.Entry currentEntry() {
        BoardView.Tab t = current();
        return t == null || entry >= t.entries().size() ? null : t.entries().get(entry);
    }

    @Override
    protected void init() {
        int left = manage == null ? 0 : TOWN_W + 8;
        x0 = (width - W - left) / 2 + left;
        y0 = (height - H) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int accent() {
        return 0xFF000000 | view.color();
    }

    // ---------------------------------------------------------------- layout

    private int tabW() {
        return (W - 16) / Math.max(1, view.tabs().size());
    }

    private boolean hasList() {
        BoardView.Tab t = current();
        return t != null && t.entries().size() > 1;
    }

    private static final int TAB_Y = 30, BODY_Y = 62, BODY_H = 118, BTN_Y = 186, LIST_W = 92, SIDE_W = 104;

    // ---------------------------------------------------------------- drawing

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        Font f = font;
        int x = x0, y = y0;
        // frame
        g.fill(x - 4, y - 4, x + W + 4, y + H + 4, WOOD_EDGE);
        g.fill(x - 3, y - 3, x + W + 3, y + H + 3, WOOD);
        for (int i = 0; i < W + 6; i += 12) g.fill(x - 3 + i, y - 3, x - 2 + i, y + H + 3, WOOD_LIGHT & 0x40FFFFFF);
        if (manage != null) drawTowns(g, mx, my);
        // title plank
        g.fill(x + 6, y + 4, x + W - 6, y + 26, WOOD_LIGHT);
        g.fill(x + 6, y + 25, x + W - 6, y + 26, accent());
        g.drawCenteredString(f, view.title(), x + W / 2, y + 7, CREAM);
        g.drawCenteredString(f, view.header(), x + W / 2, y + 16, 0xFFE0C9A0);

        // tabs: little pinned cards
        List<BoardView.Tab> tabs = view.tabs();
        int tw = tabW();
        for (int i = 0; i < tabs.size(); i++) {
            BoardView.Tab t = tabs.get(i);
            int tx = x + 8 + i * tw, ty = y + TAB_Y;
            boolean sel = i == tab, hover = in(mx, my, tx, ty, tw - 4, 28);
            int top = sel ? ty - 2 : ty;
            g.fill(tx, top, tx + tw - 4, ty + 28, PAPER_EDGE);
            g.fill(tx + 1, top + 1, tx + tw - 5, ty + 27, sel ? PAPER : hover ? 0xFFE3D2AA : PAPER_DARK);
            if (sel) g.fill(tx + 1, top + 1, tx + tw - 5, top + 3, accent());
            g.fill(tx + tw / 2 - 3, top - 1, tx + tw / 2 - 1, top + 1, PIN);
            g.renderItem(t.icon(), tx + 3, ty + 6);
            drawClipped(g, t.title(), tx + 21, ty + 6, tw - 28, sel ? INK : INK_SOFT);
            drawClipped(g, t.tag(), tx + 21, ty + 16, tw - 28, INK_OFF);
            if (i < 9) g.drawString(f, String.valueOf(i + 1), tx + tw - 11, ty + 18, INK_OFF, false);
        }

        // body sheet
        int bx = x + 8, by = y + BODY_Y, bw = W - 16;
        g.fill(bx - 1, by - 1, bx + bw + 1, by + BODY_H + 1, PAPER_EDGE);
        g.fill(bx, by, bx + bw, by + BODY_H, PAPER);
        g.fill(bx + 3, by - 3, bx + 6, by, PIN);
        g.fill(bx + bw - 6, by - 3, bx + bw - 3, by, PIN);

        BoardView.Tab t = current();
        BoardView.Entry e = currentEntry();
        int dx = bx + 6;
        if (hasList() && t != null) {
            for (int i = 0; i < t.entries().size(); i++) {
                BoardView.Entry it = t.entries().get(i);
                int ry = by + 4 + i * 14;
                if (ry + 13 > by + BODY_H) break;
                boolean sel = i == entry, hover = in(mx, my, bx + 3, ry, LIST_W, 13);
                if (sel || hover) g.fill(bx + 3, ry, bx + 3 + LIST_W, ry + 13, sel ? PAPER_DARK : 0xFFE3D2AA);
                if (sel) g.fill(bx + 3, ry, bx + 5, ry + 13, accent());
                drawClipped(g, it.title(), bx + 8, ry + 3, LIST_W - 8, sel ? INK : INK_SOFT);
            }
            g.fill(bx + LIST_W + 6, by + 4, bx + LIST_W + 7, by + BODY_H - 4, PAPER_EDGE);
            dx = bx + LIST_W + 12;
        }
        int sideX = bx + bw - SIDE_W;
        if (e != null) {
            int detailW = sideX - dx - 8;
            g.drawString(f, e.title(), dx, by + 5, INK, false);
            g.drawString(f, e.tag(), dx, by + 15, INK_OFF, false);
            g.fill(dx, by + 25, dx + detailW, by + 26, PAPER_EDGE);
            int ly = by + 30;
            for (Component c : e.lines()) {
                if (c.getString().isEmpty()) continue;
                for (FormattedCharSequence s : f.split(c, detailW)) {
                    if (ly > by + BODY_H - 10) break;
                    g.drawString(f, s, dx, ly, INK_SOFT, false);
                    ly += 10;
                }
                ly += 2;
            }
            // side column: cost / reward
            g.fill(sideX - 4, by + 4, sideX - 3, by + BODY_H - 4, PAPER_EDGE);
            if (!e.sideTitle().getString().isEmpty() || !e.sideItems().isEmpty()) {
                g.drawString(f, e.sideTitle(), sideX, by + 5, accentInk(), false);
                int sy = by + 18;
                for (int i = 0; i < e.sideItems().size(); i++) {
                    ItemStack st = e.sideItems().get(i);
                    g.fill(sideX, sy, sideX + SIDE_W - 6, sy + 20, PAPER_DARK);
                    g.renderItem(st, sideX + 2, sy + 2);
                    g.renderItemDecorations(f, st, sideX + 2, sy + 2);
                    if (i < e.sideLabels().size()) {
                        List<FormattedCharSequence> lab = f.split(e.sideLabels().get(i), SIDE_W - 28);
                        for (int k = 0; k < Math.min(2, lab.size()); k++) g.drawString(f, lab.get(k), sideX + 21, sy + (lab.size() > 1 ? 2 : 6) + k * 9, INK, false);
                    }
                    if (in(mx, my, sideX, sy, SIDE_W - 6, 20) && !st.isEmpty()) g.renderTooltip(f, st, mx, my);
                    sy += 23;
                    if (sy > by + BODY_H - 20) break;
                }
            }
        }

        // buttons
        if (e != null) {
            button(g, mx, my, x + 8, y + BTN_Y, 120, e.primary(), e.primaryOn(), true);
            if (!e.secondary().getString().isEmpty()) button(g, mx, my, x + 134, y + BTN_Y, 96, e.secondary(), e.secondaryOn(), false);
        }
        g.drawString(f, Component.translatable("board.dragonfall_kingdoms.keys"), x + 236, y + BTN_Y + 6, 0xFFBFA27A, false);
    }

    private void drawTowns(GuiGraphics g, int mx, int my) {
        int lx = x0 - TOWN_W - 8, ly = y0;
        g.fill(lx - 4, ly - 4, lx + TOWN_W + 2, ly + H + 4, WOOD_EDGE);
        g.fill(lx - 3, ly - 3, lx + TOWN_W + 1, ly + H + 3, WOOD);
        g.fill(lx + 2, ly + 4, lx + TOWN_W - 4, ly + 26, WOOD_LIGHT);
        drawClipped(g, manage.title(), lx + 5, ly + 11, TOWN_W - 12, CREAM);
        List<ManageView.Town> ts = manage.towns();
        for (int i = 0; i < ts.size(); i++) {
            ManageView.Town t = ts.get(i);
            int ty = ly + 30 + i * 24;
            if (ty + 22 > ly + H) break;
            boolean sel = i == town, hover = in(mx, my, lx + 2, ty, TOWN_W - 6, 22);
            g.fill(lx + 2, ty, lx + TOWN_W - 4, ty + 22, PAPER_EDGE);
            g.fill(lx + 3, ty + 1, lx + TOWN_W - 5, ty + 21, sel ? PAPER : hover ? 0xFFE3D2AA : PAPER_DARK);
            g.fill(lx + 3, ty + 1, lx + 5, ty + 21, 0xFF000000 | t.view().color());
            drawClipped(g, t.name(), lx + 8, ty + 3, TOWN_W - 16, sel ? INK : INK_SOFT);
            drawClipped(g, t.tag(), lx + 8, ty + 12, TOWN_W - 16, INK_OFF);
        }
    }

    private int accentInk() {
        int c = view.color();
        int r = (c >> 16) & 255, gr = (c >> 8) & 255, b = c & 255;
        // darken light colours so they read on parchment
        double l = (0.3 * r + 0.59 * gr + 0.11 * b) / 255.0;
        if (l > 0.55) {
            r = (int) (r * 0.55);
            gr = (int) (gr * 0.55);
            b = (int) (b * 0.55);
        }
        return 0xFF000000 | (r << 16) | (gr << 8) | b;
    }

    private void button(GuiGraphics g, int mx, int my, int bx, int by, int w, Component label, boolean on, boolean main) {
        if (label.getString().isEmpty()) return;
        boolean hover = on && in(mx, my, bx, by, w, 20);
        int base = !on ? 0xFF6B5A48 : main ? (hover ? 0xFFA33A2A : 0xFF8A2E20) : (hover ? 0xFF8C6A44 : 0xFF74552F);
        g.fill(bx, by, bx + w, by + 20, WOOD_EDGE);
        g.fill(bx + 1, by + 1, bx + w - 1, by + 19, base);
        g.fill(bx + 1, by + 1, bx + w - 1, by + 2, 0x30FFFFFF);
        g.drawCenteredString(font, label, bx + w / 2, by + 6, on ? CREAM : 0xFFB0A090);
    }

    private void drawClipped(GuiGraphics g, Component c, int x, int y, int w, int color) {
        String s = c.getString();
        if (font.width(s) > w) s = font.plainSubstrByWidth(s, Math.max(0, w - font.width("…"))) + "…";
        g.drawString(font, s, x, y, color, false);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x90000000);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b != 0) return super.mouseClicked(mx, my, b);
        if (manage != null) {
            int lx = x0 - TOWN_W - 8;
            for (int i = 0; i < manage.towns().size(); i++) {
                if (in(mx, my, lx + 2, y0 + 30 + i * 24, TOWN_W - 6, 22)) {
                    pickTown(i);
                    return true;
                }
            }
        }
        int tw = tabW();
        for (int i = 0; i < view.tabs().size(); i++) {
            if (in(mx, my, x0 + 8 + i * tw, y0 + TAB_Y - 2, tw - 4, 30)) {
                select(i);
                return true;
            }
        }
        BoardView.Tab t = current();
        if (hasList() && t != null) {
            for (int i = 0; i < t.entries().size(); i++) {
                if (in(mx, my, x0 + 11, y0 + BODY_Y + 4 + i * 14, LIST_W, 13)) {
                    entry = i;
                    click();
                    return true;
                }
            }
        }
        BoardView.Entry e = currentEntry();
        if (e != null) {
            if (e.primaryOn() && in(mx, my, x0 + 8, y0 + BTN_Y, 120, 20)) return press(0);
            if (e.secondaryOn() && in(mx, my, x0 + 134, y0 + BTN_Y, 96, 20)) return press(1);
        }
        return super.mouseClicked(mx, my, b);
    }

    private void select(int i) {
        if (i < 0 || i >= view.tabs().size()) return;
        tab = i;
        entry = 0;
        click();
    }

    private void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    private boolean press(int button) {
        BoardView.Tab t = current();
        BoardView.Entry e = currentEntry();
        if (t == null || e == null) return false;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        if (manage != null) PacketDistributor.sendToServer(new ManageAction(manage.towns().get(town).key(), t.key(), e.key(), button));
        else PacketDistributor.sendToServer(new BoardAction(view.pos(), t.key(), e.key(), button));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_9) {
            select(key - GLFW.GLFW_KEY_1);
            return true;
        }
        BoardView.Tab t = current();
        if (t != null && (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_UP)) {
            int n = t.entries().size();
            if (n > 0) entry = (entry + (key == GLFW.GLFW_KEY_DOWN ? 1 : n - 1)) % n;
            return true;
        }
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
            int n = view.tabs().size();
            if (n > 0) select((tab + (key == GLFW.GLFW_KEY_RIGHT ? 1 : n - 1)) % n);
            return true;
        }
        if (manage != null && (key == GLFW.GLFW_KEY_PAGE_DOWN || key == GLFW.GLFW_KEY_PAGE_UP)) {
            int n = manage.towns().size();
            pickTown((town + (key == GLFW.GLFW_KEY_PAGE_DOWN ? 1 : n - 1)) % n);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            BoardView.Entry e = currentEntry();
            if (e != null && e.primaryOn()) press(0);
            return true;
        }
        if (Minecraft.getInstance().options.keyInventory.matches(key, scan) || (manage != null && ClientSetup.MANAGE_KEY.matches(key, scan))) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
