package dev.dragonfall.handsonapothic.mixin;

import com.pockyl.diegesis.api.station.MenuBinding;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hands-On Vanilla binds its enchanting station to the vanilla enchantment menu only.
 * Apothic Enchanting opens its own menu type (a subclass of the vanilla EnchantmentMenu, same item and lapis slots,
 * same three buttons), so a binding that takes the vanilla enchantment menu also takes Apothic's.
 * The server side is untouched: the table still opens through Apothic's own code path.
 */
@Mixin(value = MenuBinding.class, remap = false)
abstract class MenuBindingMixin {
    private static final ResourceLocation APOTHIC_TABLE = ResourceLocation.fromNamespaceAndPath("apothic_enchanting", "enchanting_table");

    @Inject(method = "accepts", at = @At("RETURN"), cancellable = true)
    private void handson_apothic$acceptApothicTable(MenuType<?> type, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || type == null) return;
        if (!((MenuBinding) (Object) this).accepted().contains(MenuType.ENCHANTMENT)) return;
        if (APOTHIC_TABLE.equals(BuiltInRegistries.MENU.getKey(type))) cir.setReturnValue(true);
    }
}
