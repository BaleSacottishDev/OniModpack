package dev.dragonfall.kingdoms;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** A player's standing with one kingdom, lowest first. */
public enum Status {
    ENEMY(ChatFormatting.RED, 1.6),
    STRANGER(ChatFormatting.GRAY, 1.25),
    CITIZEN(ChatFormatting.GREEN, 1.0),
    NOBLE(ChatFormatting.AQUA, 0.85),
    RULER(ChatFormatting.GOLD, 0.7);

    public final ChatFormatting color;
    /** Price multiplier when this player buys from the kingdom. */
    public final double priceFactor;

    Status(ChatFormatting color, double priceFactor) {
        this.color = color;
        this.priceFactor = priceFactor;
    }

    public Component label() {
        return Component.translatable("status.dragonfall_kingdoms." + name().toLowerCase()).withStyle(color);
    }
}
