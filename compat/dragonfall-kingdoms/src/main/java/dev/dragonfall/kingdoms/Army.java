package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import dev.dragonfall.kingdoms.net.MilitaryAction;
import dev.dragonfall.kingdoms.net.MilitaryView;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The army (kingdoms.36): named uniform templates per family, one per Recruits group, issued from the supply depots
 * of the family's towns. Issuing swaps each soldier's gear for the uniform whatever it held: the new piece comes out
 * of a depot (never made from nothing) and the old one goes back in.
 */
public final class Army {
    public static final int MAIN = 0, OFF = 1, HEAD = 2, CHEST = 3, LEGS = 4, FEET = 5, AMMO = 6, SLOTS = 7;
    private static final EquipmentSlot[] EQUIP = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD,
            EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public static final int MAX_UNIFORMS = 64, MAX_AMMO = 256, MAX_SOLDIERS_SHOWN = 1000;
    /** Last order's result per family, shown at the bottom of the screen (not saved). */
    private static final Map<UUID, List<Component>> REPORT = new HashMap<>();
    /** Recruits group -> slots short at its last issue (bit per slot, not saved). */
    private static final Map<UUID, Integer> SHORT = new HashMap<>();

    public static final class Uniform {
        public String id;
        public String name;
        public final ItemStack[] items = new ItemStack[SLOTS];

        Uniform(String id, String name) {
            this.id = id;
            this.name = name;
            java.util.Arrays.fill(items, ItemStack.EMPTY);
        }

        CompoundTag save(HolderLookup.Provider reg) {
            CompoundTag t = new CompoundTag();
            t.putString("id", id);
            t.putString("name", name);
            ListTag l = new ListTag();
            for (ItemStack s : items) l.add(s.saveOptional(reg));
            t.put("items", l);
            return t;
        }

        static Uniform load(CompoundTag t, HolderLookup.Provider reg) {
            Uniform u = new Uniform(t.getString("id"), t.getString("name"));
            ListTag l = t.getList("items", Tag.TAG_COMPOUND);
            for (int i = 0; i < SLOTS && i < l.size(); i++) u.items[i] = ItemStack.parseOptional(reg, l.getCompound(i));
            return u;
        }
    }

    public static List<Component> lastReport(UUID fam) {
        return REPORT.getOrDefault(fam, List.of());
    }

    private static MutableComponent t(String key, Object... args) {
        return Component.translatable("army.dragonfall_kingdoms." + key, args);
    }

    // ------------------------------------------------------------------ view

    public static void open(ServerPlayer p) {
        if (!p.connection.hasChannel(MilitaryView.TYPE)) {
            p.sendSystemMessage(Component.translatable("manage.dragonfall_kingdoms.needs_client").withStyle(ChatFormatting.RED));
            return;
        }
        PacketDistributor.sendToPlayer(p, view(p));
    }

    public static MilitaryView view(ServerPlayer p) {
        KingdomsData data = KingdomsData.get(p.server);
        UUID fam = Family.id(data, p);
        List<Uniform> mine = data.uniforms.getOrDefault(fam, List.of());
        List<MilitaryView.Uniform> us = new ArrayList<>();
        for (Uniform u : mine) us.add(new MilitaryView.Uniform(u.id, u.name, List.of(u.items)));

        // loaded soldiers of the family, by group
        List<MilitaryView.Soldier> soldiers = new ArrayList<>();
        Map<UUID, Integer> loaded = new HashMap<>();
        Map<UUID, Map<String, Integer>> stations = new HashMap<>();
        for (ServerLevel level : p.server.getAllLevels()) {
            Compat.forEachOwnedRecruit(level, o -> fam.equals(Family.id(data, o)), si -> {
                Mob m = si.mob();
                UUID g = si.group() == null ? MilitaryView.NONE : si.group();
                loaded.merge(g, 1, Integer::sum);
                Station st = station(p, level, m);
                stations.computeIfAbsent(g, k -> new LinkedHashMap<>()).merge(st.key, 1, Integer::sum);
                if (soldiers.size() < MAX_SOLDIERS_SHOWN)
                    soldiers.add(new MilitaryView.Soldier(m.getUUID(), m.getName(), si.type(), g, st.label, m.getHealth(), m.getMaxHealth(), m.getMainHandItem().copyWithCount(1)));
            });
        }
        List<MilitaryView.Group> groups = new ArrayList<>();
        for (Compat.GroupInfo g : Compat.groups(o -> fam.equals(Family.id(data, o)))) {
            Map<String, Integer> st = stations.getOrDefault(g.id(), Map.of());
            MutableComponent where = Component.empty();
            int n = 0;
            for (Map.Entry<String, Integer> e : st.entrySet()) {
                if (n++ > 0) where.append(", ");
                where.append(stationName(p, e.getKey())).append(" " + e.getValue());
            }
            if (st.isEmpty()) where = t("station_unloaded");
            Uniform gu = find(mine, data.groupUniform.getOrDefault(g.id(), ""));
            List<ItemStack> items = new ArrayList<>();
            for (int s = 0; s < SLOTS; s++) items.add(gu == null ? ItemStack.EMPTY : gu.items[s]);
            groups.add(new MilitaryView.Group(g.id(), g.name(), g.ownerName() == null ? "" : g.ownerName(), g.members(),
                    loaded.getOrDefault(g.id(), 0), data.groupUniform.getOrDefault(g.id(), ""), where, items, SHORT.getOrDefault(g.id(), 0)));
        }
        groups.sort((a, b) -> a.name().compareToIgnoreCase(b.name()));

        List<List<ItemStack>> cands = candidates(p.server, data, fam, mine);
        Map<Item, Integer> have = stock(data, fam);
        List<List<Integer>> counts = new ArrayList<>();
        for (List<ItemStack> l : cands) {
            List<Integer> c = new ArrayList<>();
            for (ItemStack st : l) c.add(have.getOrDefault(st.getItem(), 0));
            counts.add(c);
        }
        return new MilitaryView(t("title", Family.label(p.server, data, fam)), us, groups, soldiers, cands, counts, REPORT.getOrDefault(fam, List.of()));
    }

    private record Station(String key, Component label) {}

    private static Station station(ServerPlayer p, ServerLevel level, Mob m) {
        Kingdoms.Hit hit = level == p.server.overworld() ? Kingdoms.at(p.server, level, m.blockPosition()) : null;
        if (hit != null && hit.zone() != Kingdoms.Zone.BUFFER) return new Station("k:" + hit.def().id(), t("station_town", hit.def().name()));
        return new Station("out", t("station_out", m.getBlockX(), m.getBlockZ()));
    }

    private static Component stationName(ServerPlayer p, String key) {
        if (key.startsWith("k:")) {
            KingdomDef def = KingdomDefs.get(key.substring(2));
            if (def != null) return def.name();
        }
        return t("station_out_short");
    }

    /** For each slot: the different items the family's depots hold that fit it, plus what the uniforms already use. */
    private static List<List<ItemStack>> candidates(net.minecraft.server.MinecraftServer server, KingdomsData data, UUID fam, List<Uniform> mine) {
        List<Map<Item, ItemStack>> found = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) found.add(new LinkedHashMap<>());
        for (SupplyDepotBlockEntity be : depotsOf(data, fam, null)) {
            Container c = be.container();
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack st = c.getItem(i);
                if (st.isEmpty()) continue;
                for (int s = 0; s < SLOTS; s++) if (fits(st, s)) found.get(s).putIfAbsent(st.getItem(), st.copyWithCount(1));
            }
        }
        for (Uniform u : mine) for (int s = 0; s < SLOTS; s++) if (!u.items[s].isEmpty()) found.get(s).putIfAbsent(u.items[s].getItem(), u.items[s].copyWithCount(1));
        List<List<ItemStack>> out = new ArrayList<>();
        for (Map<Item, ItemStack> m : found) {
            List<ItemStack> l = new ArrayList<>(m.values());
            if (l.size() > 64) l = l.subList(0, 64);
            out.add(l);
        }
        return out;
    }

    /** How many of each item the family's loaded depots hold. */
    private static Map<Item, Integer> stock(KingdomsData data, UUID fam) {
        Map<Item, Integer> m = new HashMap<>();
        for (SupplyDepotBlockEntity be : depotsOf(data, fam, null)) {
            Container c = be.container();
            for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) m.merge(c.getItem(i).getItem(), c.getItem(i).getCount(), Integer::sum);
        }
        return m;
    }

    /** The group's own uniform, made on first edit (copying the one it wore, if any, so shared ones are left alone). */
    private static Uniform groupOwn(KingdomsData data, List<Uniform> mine, UUID g, String name) {
        String id = "g:" + g;
        Uniform u = find(mine, id);
        if (u == null) {
            u = new Uniform(id, name);
            Uniform was = find(mine, data.groupUniform.getOrDefault(g, ""));
            if (was != null) for (int s = 0; s < SLOTS; s++) u.items[s] = was.items[s].copy();
            mine.add(u);
        }
        data.groupUniform.put(g, id);
        data.setDirty();
        return u;
    }

    private static String groupName(KingdomsData data, UUID fam, UUID g) {
        for (Compat.GroupInfo gi : Compat.groups(o -> fam.equals(Family.id(data, o)))) if (gi.id().equals(g)) return gi.name();
        return null;
    }

    private static void setSlot(Uniform u, String spec) {
        String[] kv = spec.split("=", 2);
        if (kv.length != 2) return;
        int slot;
        try {
            slot = Integer.parseInt(kv[0]);
        } catch (NumberFormatException e) {
            return;
        }
        if (slot < 0 || slot >= SLOTS) return;
        if (kv[1].isEmpty()) {
            u.items[slot] = ItemStack.EMPTY;
            return;
        }
        ResourceLocation rl = ResourceLocation.tryParse(kv[1]);
        Item it = rl == null ? Items.AIR : BuiltInRegistries.ITEM.get(rl);
        if (it == Items.AIR) return;
        ItemStack st = new ItemStack(it, slot == AMMO ? (u.items[AMMO].isEmpty() ? 64 : u.items[AMMO].getCount()) : 1);
        if (fits(st, slot)) u.items[slot] = st;
    }

    static boolean fits(ItemStack st, int slot) {
        if (st.isEmpty()) return false;
        EquipmentSlot eq = st.getItem() instanceof Equipable e ? e.getEquipmentSlot() : null;
        return switch (slot) {
            case MAIN -> eq == null && st.getMaxStackSize() == 1 && SupplyDepotBlockEntity.nutrition(st) == 0;
            case OFF -> eq == EquipmentSlot.OFFHAND || (eq == null && st.getMaxStackSize() == 1 && SupplyDepotBlockEntity.nutrition(st) == 0);
            case HEAD -> eq == EquipmentSlot.HEAD;
            case CHEST -> eq == EquipmentSlot.CHEST;
            case LEGS -> eq == EquipmentSlot.LEGS;
            case FEET -> eq == EquipmentSlot.FEET;
            case AMMO -> isAmmo(st);
            default -> false;
        };
    }

    private static boolean isAmmo(ItemStack st) {
        if (st.getItem() instanceof ArrowItem) return true;
        String path = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
        return st.getMaxStackSize() > 1 && (path.contains("bolt") || path.contains("cartridge") || path.contains("bullet") || path.contains("ammo"));
    }

    /** Loaded depots in the land of towns the family rules; only those of one town when town is given. */
    private static List<SupplyDepotBlockEntity> depotsOf(KingdomsData data, UUID fam, KingdomsData.State town) {
        List<SupplyDepotBlockEntity> out = new ArrayList<>();
        for (SupplyDepotBlockEntity be : SupplyDepotBlockEntity.LOADED) {
            if (be.isRemoved()) continue;
            KingdomsData.State s = be.town();
            if (s == null || !fam.equals(s.ruler)) continue;
            if (town != null && s != town) continue;
            out.add(be);
        }
        return out;
    }

    // ---------------------------------------------------------------- actions

    public static void act(ServerPlayer p, MilitaryAction a) {
        try {
            run(p, a);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: army order {} failed: {}", a.op(), ex.toString());
        }
        open(p);
    }

    /** Runs an order without resending the screen (also used by the admin test command). */
    public static void run(ServerPlayer p, MilitaryAction a) {
        KingdomsData data = KingdomsData.get(p.server);
        UUID fam = Family.id(data, p);
        List<Uniform> mine = data.uniforms.computeIfAbsent(fam, k -> new ArrayList<>());
        switch (a.op()) {
            case "open" -> {
            }
            case "tpl_new" -> {
                if (mine.size() >= MAX_UNIFORMS) return;
                String id = UUID.randomUUID().toString().substring(0, 8);
                mine.add(new Uniform(id, clean(a.a().isBlank() ? "Uniform " + (mine.size() + 1) : a.a())));
                data.setDirty();
            }
            case "tpl_rename" -> {
                Uniform u = find(mine, a.a());
                if (u != null && !a.b().isBlank()) {
                    u.name = clean(a.b());
                    data.setDirty();
                }
            }
            case "tpl_delete" -> {
                Uniform u = find(mine, a.a());
                if (u != null) {
                    mine.remove(u);
                    data.groupUniform.values().removeIf(v -> v.equals(u.id));
                    data.setDirty();
                }
            }
            case "tpl_set" -> {
                Uniform u = find(mine, a.a());
                String[] kv = a.b().split("=", 2);
                if (u == null || kv.length != 2) return;
                int slot = Integer.parseInt(kv[0]);
                if (slot < 0 || slot >= SLOTS) return;
                if (kv[1].isEmpty()) {
                    u.items[slot] = ItemStack.EMPTY;
                } else {
                    ResourceLocation rl = ResourceLocation.tryParse(kv[1]);
                    Item it = rl == null ? Items.AIR : BuiltInRegistries.ITEM.get(rl);
                    if (it == Items.AIR) return;
                    ItemStack st = new ItemStack(it, slot == AMMO ? Math.max(1, u.items[AMMO].isEmpty() ? 64 : u.items[AMMO].getCount()) : 1);
                    if (!fits(st, slot)) return;
                    u.items[slot] = st;
                }
                data.setDirty();
            }
            case "tpl_ammo" -> {
                Uniform u = find(mine, a.a());
                if (u == null || u.items[AMMO].isEmpty()) return;
                int n = u.items[AMMO].getCount() + Integer.parseInt(a.b());
                u.items[AMMO].setCount(Math.max(1, Math.min(MAX_AMMO, n)));
                data.setDirty();
            }
            case "tpl_copy" -> {
                Uniform u = find(mine, a.a());
                if (u == null) return;
                for (int s = 0; s < EQUIP.length; s++) {
                    ItemStack st = p.getItemBySlot(EQUIP[s]);
                    u.items[s] = st.isEmpty() ? ItemStack.EMPTY : st.copyWithCount(1);
                }
                data.setDirty();
            }
            case "grp_uniform" -> {
                UUID g = uuid(a.a());
                if (g == null || !ownsGroup(data, fam, g)) return;
                if (a.b().isEmpty() || find(mine, a.b()) == null) data.groupUniform.remove(g);
                else data.groupUniform.put(g, a.b());
                data.setDirty();
            }
            case "grp_set", "grp_ammo", "grp_gear", "grp_copy" -> {
                UUID g = uuid(a.a());
                String gname = g == null ? null : groupName(data, fam, g);
                if (gname == null) return;
                Uniform u = groupOwn(data, mine, g, gname);
                switch (a.op()) {
                    case "grp_set" -> setSlot(u, a.b());
                    case "grp_ammo" -> {
                        if (!u.items[AMMO].isEmpty()) u.items[AMMO].setCount(Math.max(1, Math.min(MAX_AMMO, u.items[AMMO].getCount() + Integer.parseInt(a.b()))));
                    }
                    case "grp_gear" -> {
                        for (int s = 0; s < EQUIP.length; s++) {
                            ItemStack st = p.getItemBySlot(EQUIP[s]);
                            u.items[s] = st.isEmpty() ? ItemStack.EMPTY : st.copyWithCount(1);
                        }
                    }
                    default -> {
                        Uniform from = find(mine, data.groupUniform.getOrDefault(uuid(a.b()), ""));
                        if (from != null && from != u) for (int s = 0; s < SLOTS; s++) u.items[s] = from.items[s].copy();
                    }
                }
                SHORT.remove(g);
                data.setDirty();
            }
            case "issue" -> REPORT.put(fam, issue(p, data, fam, mine, a.a().equals("*") ? null : uuid(a.a())));
            case "move", "move_new" -> move(p, data, fam, a);
            default -> {
            }
        }
    }

    private static String clean(String s) {
        s = s.replaceAll("[\\p{Cntrl}]", "").trim();
        return s.length() > 32 ? s.substring(0, 32) : s;
    }

    private static Uniform find(List<Uniform> l, String id) {
        for (Uniform u : l) if (u.id.equals(id)) return u;
        return null;
    }

    private static UUID uuid(String s) {
        try {
            return UUID.fromString(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean ownsGroup(KingdomsData data, UUID fam, UUID g) {
        for (Compat.GroupInfo gi : Compat.groups(o -> fam.equals(Family.id(data, o)))) if (gi.id().equals(g)) return true;
        return false;
    }

    private static void move(ServerPlayer p, KingdomsData data, UUID fam, MilitaryAction a) {
        java.util.Set<UUID> want = new java.util.HashSet<>(a.ids());
        if (want.isEmpty()) return;
        UUID target;
        if (a.op().equals("move_new")) {
            String name = clean(a.a());
            if (name.isEmpty()) return;
            target = Compat.createGroup(p.serverLevel(), p, name);
        } else {
            target = uuid(a.a());
            if (target != null && !ownsGroup(data, fam, target)) target = null;
        }
        if (target == null) return;
        int moved = 0;
        for (ServerLevel level : p.server.getAllLevels()) {
            List<Mob> mobs = new ArrayList<>();
            Compat.forEachOwnedRecruit(level, o -> fam.equals(Family.id(data, o)), si -> {
                if (want.contains(si.mob().getUUID())) mobs.add(si.mob());
            });
            if (mobs.isEmpty()) continue;
            Compat.moveToGroup(level, p, mobs, target);
            moved += mobs.size();
        }
        REPORT.put(fam, List.of(t("moved", moved)));
    }

    // ------------------------------------------------------------------ issue

    private static List<Component> issue(ServerPlayer p, KingdomsData data, UUID fam, List<Uniform> mine, UUID onlyGroup) {
        Map<UUID, Uniform> byGroup = new HashMap<>();
        for (Map.Entry<UUID, String> e : data.groupUniform.entrySet()) {
            if (onlyGroup != null && !onlyGroup.equals(e.getKey())) continue;
            Uniform u = find(mine, e.getValue());
            if (u != null) byGroup.put(e.getKey(), u);
        }
        if (byGroup.isEmpty()) return List.of(t("no_uniform").withStyle(ChatFormatting.RED));
        for (UUID g : byGroup.keySet()) SHORT.remove(g);
        int[] dressed = {0}, noDepot = {0}, seen = {0};
        Map<Item, Integer> missing = new LinkedHashMap<>();
        for (ServerLevel level : p.server.getAllLevels()) {
            List<Compat.SoldierInfo> list = new ArrayList<>();
            Compat.forEachOwnedRecruit(level, o -> fam.equals(Family.id(data, o)), list::add);
            for (Compat.SoldierInfo si : list) {
                Uniform u = si.group() == null ? null : byGroup.get(si.group());
                if (u == null) continue;
                seen[0]++;
                Kingdoms.Hit hit = level == p.server.overworld() ? Kingdoms.at(p.server, level, si.mob().blockPosition()) : null;
                if (hit == null || hit.zone() == Kingdoms.Zone.BUFFER || !fam.equals(hit.state().ruler)) {
                    noDepot[0]++;
                    continue;
                }
                List<SupplyDepotBlockEntity> depots = depotsOf(data, fam, hit.state());
                if (depots.isEmpty()) {
                    noDepot[0]++;
                    continue;
                }
                int[] mask = {0};
                if (dress(si.mob(), u, depots, missing, mask)) dressed[0]++;
                SHORT.merge(si.group(), mask[0], (x, y) -> x | y);
            }
        }
        List<Component> out = new ArrayList<>();
        out.add(t("issued", dressed[0], seen[0]).withStyle(ChatFormatting.DARK_GREEN));
        if (noDepot[0] > 0) out.add(t("no_depot", noDepot[0]).withStyle(ChatFormatting.GOLD));
        if (!missing.isEmpty()) {
            MutableComponent m = t("missing");
            int n = 0;
            for (Map.Entry<Item, Integer> e : missing.entrySet()) {
                if (n++ >= 8) {
                    m.append(" ...");
                    break;
                }
                m.append(n == 1 ? " " : ", ").append(new ItemStack(e.getKey()).getHoverName()).append(" x" + e.getValue());
            }
            out.add(m.withStyle(ChatFormatting.RED));
        }
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: uniforms issued to {} of {} soldiers ({} away from a depot, {} kinds short)", dressed[0], seen[0], noDepot[0], missing.size());
        return out;
    }

    /** Puts one soldier in its uniform. Returns true when it now wears all of it. */
    private static boolean dress(Mob m, Uniform u, List<SupplyDepotBlockEntity> depots, Map<Item, Integer> missing, int[] mask) {
        boolean full = true;
        for (int s = 0; s < EQUIP.length; s++) {
            ItemStack want = u.items[s];
            if (want.isEmpty()) continue;
            ItemStack cur = Compat.soldierGear(m, EQUIP[s]);
            if (ItemStack.isSameItem(cur, want)) continue;
            ItemStack got = take(depots, want.getItem(), 1);
            if (got.isEmpty()) {
                missing.merge(want.getItem(), 1, Integer::sum);
                mask[0] |= 1 << s;
                full = false;
                continue;
            }
            ItemStack old = Compat.equipSoldier(m, EQUIP[s], got);
            if (!old.isEmpty()) giveBack(m, depots, old);
        }
        ItemStack ammo = u.items[AMMO];
        if (!ammo.isEmpty()) {
            int[] first = {0};
            Container inv = Compat.soldierStorage(m, first);
            if (inv != null) {
                int have = 0;
                for (int i = first[0]; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(ammo.getItem())) have += inv.getItem(i).getCount();
                int need = ammo.getCount() - have;
                if (need > 0) {
                    ItemStack got = take(depots, ammo.getItem(), need);
                    if (got.getCount() < need) {
                        missing.merge(ammo.getItem(), need - got.getCount(), Integer::sum);
                        mask[0] |= 1 << AMMO;
                        full = false;
                    }
                    if (!got.isEmpty()) {
                        ItemStack left = insert(inv, first[0], got);
                        if (!left.isEmpty()) giveBack(m, depots, left);
                    }
                }
            }
        }
        return full;
    }

    private static ItemStack take(List<SupplyDepotBlockEntity> depots, Item item, int count) {
        ItemStack out = ItemStack.EMPTY;
        for (SupplyDepotBlockEntity be : depots) {
            Container c = be.container();
            for (int i = 0; i < c.getContainerSize() && out.getCount() < count; i++) {
                ItemStack st = c.getItem(i);
                if (!st.is(item)) continue;
                if (!out.isEmpty() && !ItemStack.isSameItemSameComponents(out, st)) continue;
                int n = Math.min(count - out.getCount(), st.getCount());
                if (out.isEmpty()) out = st.copyWithCount(n);
                else out.grow(n);
                st.shrink(n);
                c.setChanged();
            }
            if (out.getCount() >= count) break;
        }
        return out;
    }

    private static void giveBack(Mob m, List<SupplyDepotBlockEntity> depots, ItemStack st) {
        for (SupplyDepotBlockEntity be : depots) {
            st = insert(be.container(), 0, st);
            if (st.isEmpty()) return;
        }
        m.spawnAtLocation(st); // depots full: drop it rather than lose it
    }

    /** Puts a stack into a container from slot first on; returns what did not fit. */
    private static ItemStack insert(Container c, int first, ItemStack st) {
        st = st.copy();
        for (int i = first; i < c.getContainerSize() && !st.isEmpty(); i++) {
            ItemStack in = c.getItem(i);
            if (!in.isEmpty() && ItemStack.isSameItemSameComponents(in, st) && in.getCount() < in.getMaxStackSize()) {
                int n = Math.min(st.getCount(), in.getMaxStackSize() - in.getCount());
                in.grow(n);
                st.shrink(n);
            }
        }
        for (int i = first; i < c.getContainerSize() && !st.isEmpty(); i++) {
            if (c.getItem(i).isEmpty()) {
                c.setItem(i, st.copy());
                st = ItemStack.EMPTY;
            }
        }
        c.setChanged();
        return st;
    }

    private Army() {}
}
