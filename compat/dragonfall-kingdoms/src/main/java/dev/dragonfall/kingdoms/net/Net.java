package dev.dragonfall.kingdoms.net;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Payload registration. The client handler is only ever called on the client, so its class never loads on a server. */
public final class Net {
    public static void register(RegisterPayloadHandlersEvent e) {
        PayloadRegistrar r = e.registrar("1").optional();
        r.playToClient(BoardView.TYPE, BoardView.CODEC, (v, ctx) -> ctx.enqueueWork(() -> dev.dragonfall.kingdoms.client.BoardScreen.show(v)));
        r.playToServer(BoardAction.TYPE, BoardAction.CODEC, (a, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof net.minecraft.server.level.ServerPlayer sp) dev.dragonfall.kingdoms.Boards.act(sp, a);
        }));
        r.playToClient(ManageView.TYPE, ManageView.CODEC, (v, ctx) -> ctx.enqueueWork(() -> dev.dragonfall.kingdoms.client.BoardScreen.showManage(v)));
        r.playToServer(ManageAction.TYPE, ManageAction.CODEC, (a, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof net.minecraft.server.level.ServerPlayer sp) dev.dragonfall.kingdoms.Manage.act(sp, a);
        }));
        r.playToClient(MilitaryView.TYPE, MilitaryView.CODEC, (v, ctx) -> ctx.enqueueWork(() -> dev.dragonfall.kingdoms.client.MilitaryScreen.show(v)));
        r.playToServer(MilitaryAction.TYPE, MilitaryAction.CODEC, (a, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof net.minecraft.server.level.ServerPlayer sp) dev.dragonfall.kingdoms.Army.act(sp, a);
        }));
    }

    private Net() {}
}
