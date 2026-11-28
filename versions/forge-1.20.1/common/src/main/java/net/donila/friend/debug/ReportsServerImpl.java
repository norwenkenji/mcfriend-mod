package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.instrument.ReportsServer;
import net.donila.friend.platform.Network;
import net.donila.friend.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.Path;

/**
 * Серверная половина отладочных отчётов для 1.20.1.
 *
 * <p>Отличается от версии 1.21.1 только формой регистрации пакетов: здесь сеть принимает
 * {@link Network.Type} с классом и читателем. Логика та же.
 */
public final class ReportsServerImpl implements ReportsServer {

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    public void register() {
        Platform.get().network().s2c(new Network.Type<>(BoxReport.class, BoxReport.ID, BoxReport::read));
        Platform.get().network().s2c(new Network.Type<>(PathReport.class, PathReport.ID, PathReport::read));
        Platform.get().network().s2c(new Network.Type<>(RouteReport.class, RouteReport.ID, RouteReport::read));
    }

    @Override
    public void box(ServerPlayer player, boolean hasA, BlockPos a, boolean hasB, BlockPos b) {
        Platform.get().sendToPlayer(player, new BoxReport(hasA, a, hasB, b));
    }

    @Override
    public void path(Entity who, Path walking, Path attempt, BlockPos target, List<BlockPos> rejected, List<BlockPos> queued) {
        PathReport report = new PathReport(
            who.getId(),
            PathReport.pointsOf(walking),
            walking == null ? 0 : walking.getNextNodeIndex(),
            PathReport.pointsOf(attempt),
            target,
            new ArrayList<>(rejected == null ? List.of() : rejected),
            new ArrayList<>(queued == null ? List.of() : queued)
        );

        if (who.level() instanceof ServerLevel server) {
            for (ServerPlayer player : server.players()) {
                if (player.distanceToSqr(who) < 4096.0) {
                    Platform.get().sendToPlayer(player, report);
                }
            }
        }
    }

    @Override
    public void routeNear(Entity who, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel, float millis, int cells) {
        RouteReport report = new RouteReport(who.getId(), steps, kinds, step, goal, channel, millis, cells);

        if (who.level() instanceof ServerLevel server) {
            for (ServerPlayer player : server.players()) {
                if (player.distanceToSqr(who) < 4096.0) {
                    Platform.get().sendToPlayer(player, report);
                }
            }
        }
    }

    @Override
    public void route(ServerPlayer player, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel) {
        Platform.get().sendToPlayer(player, new RouteReport(player.getId(), steps, kinds, step, goal, channel));
    }
}
