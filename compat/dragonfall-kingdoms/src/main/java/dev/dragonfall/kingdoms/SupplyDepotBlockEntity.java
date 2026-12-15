package dev.dragonfall.kingdoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SupplyDepotBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SIZE = 54;
    private final SimpleContainer items = new SimpleContainer(SIZE) {
        @Override
        public void setChanged() {
            super.setChanged();
            SupplyDepotBlockEntity.this.setChanged();
        }
    };

    public SupplyDepotBlockEntity(BlockPos pos, BlockState state) {
        super(DragonfallKingdoms.SUPPLY_DEPOT_BE.get(), pos, state);
    }

    /** Depots loaded on the server, for uniforms (kingdoms.36). */
    static final java.util.Set<SupplyDepotBlockEntity> LOADED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) LOADED.add(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED.remove(this);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        LOADED.remove(this);
    }

    public SimpleContainer container() {
        return items;
    }

    /** The ruled town whose land the depot stands in, or null. */
    KingdomsData.State town() {
        if (!(level instanceof ServerLevel sl)) return null;
        Kingdoms.Hit hit = Kingdoms.at(sl.getServer(), sl, worldPosition);
        if (hit == null || hit.zone() == Kingdoms.Zone.BUFFER || hit.state().ruler == null) return null;
        return hit.state();
    }

    /** Once a second: food inside becomes the town's food while it has room. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, SupplyDepotBlockEntity be) {
        if (level.getGameTime() % 20 != (pos.asLong() & 15)) return;
        try {
            KingdomsData.State s = be.town();
            if (s == null) return;
            KingdomsData data = KingdomsData.get(((ServerLevel) level).getServer());
            long room = Economy.cap(s) - s.food;
            long got = 0;
            for (int i = 0; i < SIZE && room > 0; i++) {
                ItemStack st = be.items.getItem(i);
                int n = nutrition(st);
                if (n <= 0) continue;
                int take = (int) Math.min(st.getCount(), Math.max(1, room / n));
                if ((long) take * n > room && take > 1) take--;
                st.shrink(take);
                got += (long) take * n;
                room -= (long) take * n;
            }
            if (got > 0) {
                s.food += got;
                s.depotFoodToday += got;
                be.items.setChanged();
                data.setDirty();
            }
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: supply depot at {} failed: {}", pos, ex.toString());
        }
    }

    static int nutrition(ItemStack st) {
        if (st.isEmpty()) return 0;
        FoodProperties f = st.getFoodProperties(null);
        return f == null ? 0 : f.nutrition();
    }

    void report(Player p) {
        KingdomsData.State s = town();
        KingdomDef def = s == null ? null : KingdomDefs.get(s.id);
        if (s == null || def == null) p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.depot_no_town"), true);
        else p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.depot_town", def.name(), s.food, Economy.cap(s)), true);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.dragonfall_kingdoms.supply_depot");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return ChestMenu.sixRows(id, inv, items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < SIZE; i++) list.set(i, items.getItem(i));
        ContainerHelper.saveAllItems(tag, list, reg);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, list, reg);
        for (int i = 0; i < SIZE; i++) items.setItem(i, list.get(i));
    }
}
