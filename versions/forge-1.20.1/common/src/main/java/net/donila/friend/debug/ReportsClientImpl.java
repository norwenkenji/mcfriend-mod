package net.donila.friend.debug;

import net.donila.friend.instrument.ReportsClient;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;

/**
 * Клиентская половина отладочных отчётов для 1.20.1.
 *
 * <p>Разница с 1.21.1 — только подписка на пакеты по классу вместо типа с кодеком.
 *
 * <p>{@link ClientOnly} — маркер: класс нельзя грузить на выделенном сервере,
 * внутри есть {@code net.minecraft.client}.
 */
@ClientOnly
public final class ReportsClientImpl implements ReportsClient {

    @Override
    public void register() {
        Platform.get().network().onClient(PathReport.class, (payload, context) -> PathDebugRenderer.accept(payload));
        Platform.get().network().onClient(RouteReport.class, (payload, context) -> RouteDebugRenderer.accept(payload));
        Platform.get().network().onClient(
            BoxReport.class, (payload, context) -> context.client().execute(() -> BoxRenderer.accept(payload))
        );

        Platform.get().client().afterEntities(PathDebugRenderer::render);
        Platform.get().client().afterEntities(BoxRenderer::render);
        Platform.get().client().afterEntities(RouteDebugRenderer::render);
    }

    @Override
    public void forget() {
        PathDebugRenderer.forget();
        RouteDebugRenderer.forget();
        BoxRenderer.forget();
    }

    @Override
    public int cycleRoutes() {
        return RouteDebugRenderer.cycle();
    }

    @Override
    public void togglePaths() {
        PathDebugRenderer.toggle();
    }

    @Override
    public boolean pathsEnabled() {
        return PathDebugRenderer.isEnabled();
    }
}
