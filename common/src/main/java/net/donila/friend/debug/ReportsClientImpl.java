package net.donila.friend.debug;

import net.donila.friend.instrument.ReportsClient;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;

/**
 * Клиентская реализация отчётов: подписки, рисование, переключение режимов.
 *
 * <p>{@link ClientOnly} — маркер для кода, который нельзя грузить на выделенном сервере:
 * здесь есть {@code net.minecraft.client}. Именно поэтому клиентская половина — отдельный
 * класс, а не метод в серверном мосте.
 */
@ClientOnly
public final class ReportsClientImpl implements ReportsClient {

    @Override
    public void register() {
        Platform.get().network().onClient(PathReport.TYPE, (payload, context) -> {
            PathDebugRenderer.accept(payload);
        });
        Platform.get().network().onClient(RouteReport.TYPE, (payload, context) -> {
            RouteDebugRenderer.accept(payload);
        });
        Platform.get().network().onClient(BoxReport.TYPE, (payload, context) -> {
            context.client().execute(() -> BoxRenderer.accept(payload));
        });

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
