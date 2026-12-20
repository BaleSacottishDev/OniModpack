package dev.dragonfall.kingdoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * A kingdom's townsperson. Looks like a MineColonies citizen (texture chosen on spawn), walks around
 * the town and, when its role is merchant, trades for Numismatics coins at prices set by the player's status.
 */
public class KingdomNpc extends PathfinderMob implements Merchant {
    public static final int ROLE_TOWNSFOLK = 0;
    public static final int ROLE_MERCHANT = 1;

    private static final EntityDataAccessor<String> KINGDOM = SynchedEntityData.defineId(KingdomNpc.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SKIN = SynchedEntityData.defineId(KingdomNpc.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ROLE = SynchedEntityData.defineId(KingdomNpc.class, EntityDataSerializers.INT);

    /** Coin items and their value in spurs, largest first. */
    static final String[][] COINS = {
            {"numismatics:sun", "4096"}, {"numismatics:crown", "512"}, {"numismatics:cog", "64"},
            {"numismatics:sprocket", "16"}, {"numismatics:bevel", "8"}, {"numismatics:spur", "1"}};

    private Player tradingPlayer;
    /** The trading player's XP and level with this NPC (set when the shop opens). */
    private int tradeXp, tradeLevel = 1;
    private MerchantOffers offers = new MerchantOffers();
    /** The kingdom trade behind each offer (same order) and the price it was offered at. */
    private final java.util.List<Shops.ShopTrade> offerTrades = new java.util.ArrayList<>();
    private final java.util.List<Integer> offerPrices = new java.util.ArrayList<>();

    public KingdomNpc(EntityType<? extends KingdomNpc> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        if (getNavigation() instanceof GroundPathNavigation nav) nav.setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(KINGDOM, "");
        b.define(SKIN, "medieval/citizenmale1_a");
        b.define(ROLE, ROLE_TOWNSFOLK);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.4));
        goalSelector.addGoal(2, new OpenDoorGoal(this, true));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public void setup(KingdomDef def, int role, String skin, BlockPos home, int homeRadius) {
        entityData.set(KINGDOM, def.id());
        entityData.set(ROLE, role);
        entityData.set(SKIN, skin);
        restrictTo(home, homeRadius);
    }

    public String kingdom() { return entityData.get(KINGDOM); }
    public String skin() { return entityData.get(SKIN); }
    public void setSkin(String skin) { entityData.set(SKIN, skin); }
    public int role() { return entityData.get(ROLE); }
    public boolean female() { return skin().contains("female"); }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putString("Kingdom", kingdom());
        t.putString("Skin", skin());
        t.putInt("Role", role());
        if (hasRestriction()) {
            t.putLong("Home", getRestrictCenter().asLong());
            t.putInt("HomeRadius", (int) getRestrictRadius());
            t.putBoolean("GroundHome", true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(KINGDOM, t.getString("Kingdom"));
        if (t.contains("Skin")) entityData.set(SKIN, t.getString("Skin"));
        entityData.set(ROLE, t.getInt("Role"));
        if (t.contains("Home")) {
            int r = t.getInt("HomeRadius");
            BlockPos h = BlockPos.of(t.getLong("Home"));
            if (t.getInt("Role") != ROLE_TOWNSFOLK) {
                r = Math.min(r, 12); // merchants from older versions wandered the whole core
                // before kingdoms.62 a role NPC's home was its building's blueprint origin, often inside or above the
                // building: walking back to it failed and the NPC jerked back and forth. Home becomes where it stands.
                if (!t.getBoolean("GroundHome")) h = blockPosition();
            }
            restrictTo(h, r);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer sp) || hand != InteractionHand.MAIN_HAND) return InteractionResult.sidedSuccess(level().isClientSide);
        KingdomDef def = KingdomDefs.get(kingdom());
        if (def == null) return InteractionResult.PASS;
        KingdomsData data = KingdomsData.get(sp.server);
        Status st = Reputation.status(data, sp, def);
        if (st == Status.ENEMY) {
            sp.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.npc_refuses", def.name()));
            return InteractionResult.CONSUME;
        }
        TownRole tr = TownRole.of(role());
        if (tr == TownRole.LORD || tr == TownRole.CAPTAIN || tr == TownRole.SMITH && sp.isShiftKeyDown()) {
            NpcViews.open(sp, this, def);
            return InteractionResult.CONSUME;
        }
        if (tr.trades) {
            openShop(sp);
            return InteractionResult.CONSUME;
        }
        sp.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.npc_greeting", def.name(), st.label()));
        Reputation.joinHint(data, sp, def);
        return InteractionResult.CONSUME;
    }

    /** Opens this NPC's trading screen (the lord opens it from its own screen). */
    public void openShop(ServerPlayer sp) {
        if (tradingPlayer != null) return;
        KingdomDef def = KingdomDefs.get(kingdom());
        if (def == null) return;
        KingdomsData data = KingdomsData.get(sp.server);
        Status st = Reputation.status(data, sp, def);
        if (st == Status.ENEMY) return;
        TownRole tr = TownRole.of(role());
        KingdomsData.State ts = data.state(def.id());
        tradeXp = TradeLevels.xp(ts, sp.getUUID(), tr);
        tradeLevel = TradeLevels.level(tradeXp);
        offers = buildOffers(sp, data, def, st, tr);
        if (offers.isEmpty()) {
            sp.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.npc_nothing", getDisplayName()));
            return;
        }
        if (sp.containerMenu != sp.inventoryMenu) sp.closeContainer();
        setTradingPlayer(sp);
        int pct = (int) Math.round(st.priceFactor * 100);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} trades with {} {} as {} (prices {}%)", sp.getGameProfile().getName(), def.id(), tr.key, st, pct);
        if (tr == TownRole.SMITH) sp.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.smith_enchant_hint"), true);
        Component title = Component.translatable("gui.dragonfall_kingdoms.merchant_title", getDisplayName(), st.label(), pct);
        // our menu makes change from bigger coins; the client still sees the vanilla merchant screen
        java.util.OptionalInt id = sp.openMenu(new net.minecraft.world.SimpleMenuProvider((i, inv, p) -> new TownMerchantMenu(i, inv, this), title));
        if (id.isPresent()) sp.sendMerchantOffers(id.getAsInt(), getOffers(), tradeLevel, tradeXp, showProgressBar(), canRestock());
    }

    private MerchantOffers buildOffers(ServerPlayer sp, KingdomsData data, KingdomDef def, Status st, TownRole role) {
        MerchantOffers out = new MerchantOffers();
        offerTrades.clear();
        offerPrices.clear();
        KingdomsData.State s = data.state(def.id());
        if (!s.ecoReady) Economy.init(s, def);
        if (level().getServer() != null) Economy.seasonPrice = Seasons.foodPrice(Seasons.current(level().getServer()));
        for (Shops.ShopTrade sh : Shops.tradesFor(def, role)) {
            try {
                if (sh.level() > tradeLevel || !Shops.allowed(data, sp, def, st, sh) || !Shops.rolled(def, s, sh)) continue;
                ItemStack goods = Shops.stack(sp.server, sp, def, s, sh);
                if (goods == null) continue;
                KingdomDef.Trade t = sh.base();
                if (t.buy()) {
                    int price = TradeLevels.buyPrice(Economy.buyPrice(s, t, st), tradeLevel);
                    ItemCost[] cost = coinsCost(price);
                    if (cost == null) continue;
                    // out of stock (or the day's rare piece already sold): shown but locked
                    boolean ok = Economy.available(s, t, price) && !Shops.sold(s, sh);
                    int max = sh.isRare() ? 1 : Integer.MAX_VALUE;
                    MerchantOffer o = new MerchantOffer(cost[0], Optional.ofNullable(cost[1]), goods, 0, max, TradeLevels.gain(price), 0.0F);
                    if (!ok) o.setToOutOfStock();
                    out.add(o);
                    offerTrades.add(sh);
                    offerPrices.add(price);
                } else {
                    // the kingdom buys from the player: citizens get the full price, others less; it needs coins in its treasury
                    int price = TradeLevels.sellPrice(Economy.sellPrice(s, t, st), tradeLevel);
                    ItemStack pay = coinsResult(price);
                    if (pay == null) continue;
                    MerchantOffer o = new MerchantOffer(new ItemCost(goods.getItem(), goods.getCount()), Optional.empty(), pay, 0, Integer.MAX_VALUE, TradeLevels.gain(price), 0.0F);
                    if (!Economy.available(s, t, price)) o.setToOutOfStock();
                    out.add(o);
                    offerTrades.add(sh);
                    offerPrices.add(coinValue(pay)); // what is actually paid (coins round down)
                }
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: shop line {} failed: {}", sh.key(), ex.toString());
            }
        }
        return out;
    }

    private static int coinValue(ItemStack st) {
        for (String[] c : COINS) {
            Item it = coin(c[0]);
            if (it != null && st.is(it)) return Integer.parseInt(c[1]) * st.getCount();
        }
        return 0;
    }

    static Item coin(String id) {
        return BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.ResourceLocation.parse(id)).orElse(null);
    }

    /** Up to two coin stacks that cover the price (rounded up to the second coin). */
    static ItemCost[] coinsCost(int price) {
        if (coin(COINS[5][0]) == null) {
            return new ItemCost[] {new ItemCost(Items.EMERALD, Math.min(64, Math.max(1, price / 8))), null};
        }
        for (int i = 0; i < COINS.length; i++) {
            int v = Integer.parseInt(COINS[i][1]);
            if (price < v && i < COINS.length - 1) continue;
            int n = Math.min(64, price / v);
            int rest = price - n * v;
            ItemCost a = new ItemCost(coin(COINS[i][0]), n);
            if (rest <= 0) return new ItemCost[] {a, null};
            for (int j = i + 1; j < COINS.length; j++) {
                int w = Integer.parseInt(COINS[j][1]);
                if (rest >= w || j == COINS.length - 1) {
                    return new ItemCost[] {a, new ItemCost(coin(COINS[j][0]), Math.min(64, (rest + w - 1) / w))};
                }
            }
            return new ItemCost[] {a, null};
        }
        return null;
    }

    /** The largest coin that fits the price, as many as it divides (rounded down). */
    static ItemStack coinsResult(int price) {
        if (coin(COINS[5][0]) == null) return new ItemStack(Items.EMERALD, Math.min(64, Math.max(1, price / 8)));
        for (String[] c : COINS) {
            int v = Integer.parseInt(c[1]);
            if (price >= v) return new ItemStack(coin(c[0]), Math.min(64, price / v));
        }
        return null;
    }

    // --- Merchant ---
    @Override public void setTradingPlayer(Player p) { tradingPlayer = p; }
    @Override public Player getTradingPlayer() { return tradingPlayer; }
    @Override public MerchantOffers getOffers() { return offers; }
    @Override public void overrideOffers(MerchantOffers o) { offers = o; }
    @Override public int getVillagerXp() { return tradeXp; }
    @Override public void overrideXp(int xp) {}
    @Override public boolean showProgressBar() { return TownRole.of(role()).trades; }
    @Override public SoundEvent getNotifyTradeSound() { return SoundEvents.VILLAGER_YES; }
    @Override public boolean isClientSide() { return level().isClientSide; }
    @Override public void notifyTradeUpdated(ItemStack stack) {}

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        if (tradingPlayer instanceof ServerPlayer sp) {
            KingdomDef def = KingdomDefs.get(kingdom());
            if (def == null) return;
            KingdomsData data = KingdomsData.get(sp.server);
            int i = offers.indexOf(offer);
            if (i >= 0 && i < offerTrades.size()) {
                try {
                    Shops.ShopTrade sh = offerTrades.get(i);
                    Economy.traded(sp.server, data, def, sp, sh.base(), offerPrices.get(i));
                    if (sh.isRare()) {
                        Shops.markSold(data.state(def.id()), sh);
                        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} bought the rare {} at {}", sp.getGameProfile().getName(), sh.key(), def.id());
                    }
                } catch (Exception ex) {
                    DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: trade bookkeeping failed: {}", ex.toString());
                }
            }
            Reputation.add(data, sp, def, KConfig.REP_TRADE.get());
            try {
                TownRole tr = TownRole.of(role());
                tradeXp += offer.getXp();
                int up = TradeLevels.add(data.state(def.id()), sp.getUUID(), tr, offer.getXp());
                if (up > 0) {
                    tradeLevel = up;
                    sp.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.trade_level_up", getDisplayName(),
                            Component.translatable("merchant.level." + up)));
                    DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} reached trade level {} with {} {}", sp.getGameProfile().getName(), up, def.id(), tr.key);
                }
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: trade level failed: {}", ex.toString());
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (tradingPlayer != null && (!tradingPlayer.isAlive() || tradingPlayer.distanceToSqr(this) > 64 || !(tradingPlayer.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu))) {
            tradingPlayer = null;
        }
        if (tradingPlayer != null) getNavigation().stop();
        if (!level().isClientSide && (tickCount + getId()) % 20 == 0) updateIdle();
    }

    private boolean idle;

    /** Far from every player (48 blocks): no walking or looking around, so far townsfolk cost almost nothing. */
    private void updateIdle() {
        boolean far = level().getNearestPlayer(this, 48.0) == null;
        if (far == idle) return;
        idle = far;
        if (far) {
            goalSelector.disableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE);
            goalSelector.disableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.LOOK);
            getNavigation().stop();
        } else {
            goalSelector.enableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE);
            goalSelector.enableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.LOOK);
        }
    }
}
