package dev.dragonfall.kingdoms;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.inventory.MerchantMenu;

/**
 * The vanilla trading screen, plus change-making: when the player picks an offer that costs coins they don't hold in
 * the exact denominations (a Crown for a 24-spur loaf), their coins are re-minted into the exact coins first, so any
 * coins of enough total value pay. The client sees a plain vanilla merchant menu.
 */
public class TownMerchantMenu extends MerchantMenu {
    private final Inventory inv;

    public TownMerchantMenu(int id, Inventory inv, Merchant merchant) {
        super(id, inv, merchant);
        this.inv = inv;
    }

    @Override
    public void tryMoveItems(int index) {
        try {
            makeChange(index);
        } catch (Exception e) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: making change failed: {}", e.toString());
        }
        super.tryMoveItems(index);
    }

    private void makeChange(int index) {
        if (!(inv.player instanceof ServerPlayer sp)) return;
        if (index < 0 || index >= getOffers().size()) return;
        MerchantOffer offer = getOffers().get(index);
        long[] want = new long[KingdomNpc.COINS.length];
        long wantValue = add(want, offer.getCostA()) + add(want, offer.getCostB());
        if (wantValue == 0) return;
        // coins already in the payment slots go back first, as vanilla would do
        for (int s = 0; s < 2; s++) {
            ItemStack st = getSlot(s).getItem();
            if (!st.isEmpty() && value(st.getItem()) > 0) {
                getSlot(s).set(ItemStack.EMPTY);
                inv.placeItemBackInInventory(st);
            }
        }
        boolean lacking = false;
        for (int i = 0; i < want.length; i++) {
            Item it = KingdomNpc.coin(KingdomNpc.COINS[i][0]);
            if (want[i] > 0 && (it == null || count(it) < want[i])) lacking = true;
        }
        if (!lacking) return;
        long have = Economy.coinsIn(sp);
        if (have < wantValue) return;
        var items = inv.items;
        for (int i = 0; i < items.size(); i++) if (value(items.get(i).getItem()) > 0) items.set(i, ItemStack.EMPTY);
        for (int i = 0; i < want.length; i++) {
            Item it = KingdomNpc.coin(KingdomNpc.COINS[i][0]);
            long n = want[i];
            while (n > 0) {
                int k = (int) Math.min(n, it.getDefaultMaxStackSize());
                ItemStack st = new ItemStack(it, k);
                if (!inv.add(st)) sp.drop(st, false);
                n -= k;
            }
        }
        Economy.giveCoins(sp, have - wantValue);
        inv.setChanged();
    }

    /** Adds a cost's coins to want[] and returns its value in spurs (0 for non-coin costs). */
    private static long add(long[] want, ItemStack cost) {
        if (cost.isEmpty()) return 0;
        for (int i = 0; i < KingdomNpc.COINS.length; i++) {
            Item it = KingdomNpc.coin(KingdomNpc.COINS[i][0]);
            if (it != null && cost.is(it)) {
                want[i] += cost.getCount();
                return (long) cost.getCount() * Long.parseLong(KingdomNpc.COINS[i][1]);
            }
        }
        return 0;
    }

    private static int value(Item item) {
        for (String[] c : KingdomNpc.COINS) {
            Item it = KingdomNpc.coin(c[0]);
            if (it != null && it == item) return Integer.parseInt(c[1]);
        }
        return 0;
    }

    private int count(Item it) {
        int n = 0;
        for (ItemStack st : inv.items) if (st.is(it)) n += st.getCount();
        return n;
    }
}
