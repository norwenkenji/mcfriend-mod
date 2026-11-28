package net.donila.friend.instrument;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.Path;

/**
 * Серверная половина отладочных отчётов: маршруты, пути, рамки.
 *
 * <p>Рабочая логика строит данные и отдаёт их сюда. Кто именно это рисует на клиенте —
 * не её дело. В релизной сборке реализация отсутствует, все вызовы уходят в
 * {@link #NONE}: данных никто не собирает и пакеты не уходят.
 *
 * <p>Почему интерфейс, а не прямой класс: пакеты и их кодек — это отладочный транспорт.
 * Если оставить их в релизе, сервер начнёт слать пакеты, которых клиент не ждёт.
 */
public interface ReportsServer {

    /** Есть ли отчёты в этой сборке. Рабочий код спрашивает, прежде чем считать данные. */
    boolean enabled();

    /** Объявить пакеты серверной стороны. */
    void register();

    /** Рамка, которую игрок выделил инструментом. */
    void box(ServerPlayer player, boolean hasA, BlockPos a, boolean hasB, BlockPos b);

    /** Путь сущности: что шла, чем кончилось, куда целилась, что отвергла. */
    void path(Entity who, Path walking, Path attempt, BlockPos target, List<BlockPos> rejected, List<BlockPos> queued);

    /** Маршрут сущности — всем игрокам рядом. */
    void routeNear(Entity who, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel, float millis, int cells);

    /** Маршрут — конкретному игроку (рисование по кнопке). */
    void route(ServerPlayer player, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel);

    ReportsServer NONE = new ReportsServer() {
        @Override
        public boolean enabled() {
            return false;
        }

        @Override
        public void register() {
        }

        @Override
        public void box(ServerPlayer player, boolean hasA, BlockPos a, boolean hasB, BlockPos b) {
        }

        @Override
        public void path(Entity who, Path walking, Path attempt, BlockPos target, List<BlockPos> rejected, List<BlockPos> queued) {
        }

        @Override
        public void routeNear(Entity who, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel, float millis, int cells) {
        }

        @Override
        public void route(ServerPlayer player, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel) {
        }
    };
}
