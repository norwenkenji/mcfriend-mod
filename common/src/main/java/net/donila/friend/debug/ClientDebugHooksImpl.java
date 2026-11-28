package net.donila.friend.debug;


import net.donila.friend.client.ChiselRenderer;
import net.donila.friend.client.Tracer;
import net.donila.friend.instrument.ClientDebugHooks;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Клиентский мост отладочного слоя: подписки на отладочные пакеты, метки, дампы.
 *
 * <p>{@link ClientOnly} — маркер: на выделенном сервере этот класс не грузится.
 */
@ClientOnly
public final class ClientDebugHooksImpl implements ClientDebugHooks {

    @Override
    public void register() {
        Platform.get().network().onClient(TraceMode.TYPE, (payload, context) -> {
            context.client().execute(() -> Tracer.set(context.client(), payload.on()));
        });
        Platform.get().network().onClient(HoldKeys.TYPE, (payload, context) -> {
            var client = context.client();
            client.options.keyUp.setDown(payload.forward());
            client.options.keySprint.setDown(payload.sprint());
            client.options.keyJump.setDown(payload.jump());
            if (client.player != null) {
                client.player.setSprinting(payload.sprint());
            }
        });
        Platform.get().network().onClient(ChiselMode.TYPE, (payload, context) -> {
            context.client().execute(() -> ChiselRenderer.showing(payload.on()));
        });
    }

    @Override
    public int markNext() {
        return Отметка.следующая();
    }

    @Override
    public void markSnapshot(MinecraftServer server, int number) {
        Отметка.снимок(server, number);
    }

    @Override
    public void markText(int number, String text) {
        Отметка.текст(number, text);
    }

    @Override
    public void sliceDump(net.minecraft.world.entity.player.Player player, BlockPos pos) {
        Slice.dump(player, pos);
    }
}
