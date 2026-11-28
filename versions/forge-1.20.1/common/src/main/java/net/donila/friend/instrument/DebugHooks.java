package net.donila.friend.instrument;

import com.sun.net.httpserver.HttpServer;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Серверный отладочный слой: команды разработчика, панели, замеры, стенды резца.
 *
 * <p>Всё это — инструменты разработки, и в релизной сборке их нет. Рабочий код знает только
 * этот интерфейс: {@code Hooks.debug()}. Если реализации нет (релиз), методы пусты,
 * а {@link #available()} возвращает {@code false} — по нему рабочий код решает, показывать ли
 * игроку что-то отладочное.
 *
 * <p>Сознательно один интерфейс на все инструменты: у них общая судьба (в релиз не идут),
 * и дробить на десяток мелких контрактов ради одной строки вызова смысла нет.
 */
public interface DebugHooks {

    /** Есть ли отладочные инструменты в этой сборке. */
    boolean available();

    /** Поднять команды, панели, трассировку, реплеи. */
    void registerAll();

    /** Начало серверного тика: замеры стартуют. */
    void tickStart(MinecraftServer server);

    /** Конец серверного тика: замеры закрываются, тесты прокручиваются. */
    void tickEnd(MinecraftServer server);

    /** Сколько занял поиск пути — для журнала замеров. */
    void searched(double millis);

    /** Игрок начал ломать блок (стенд резца). */
    void blockBegan(Player player, Level level, BlockPos pos);

    /** Игрок сломал блок (стенд резца). */
    void blockBroke(Player player, Level level, BlockPos pos, BlockState state);

    /** Переключение стенда резца. */
    void chiselToggle(Player player);

    /** Сообщить панели погоды состояние Бори. */
    void boryaState(BoryaEntity who);

    /** Добавить отладочные страницы в веб-панель разговора. */
    void routes(HttpServer server);

    /** Сообщить отладочным страницам адреса панели. */
    void addresses(int port, List<String> lan);

    /** Проба броска подарка: вердикт по траектории. */
    void giftProbe(Player who, String what, double p, boolean gift, double angle, double look, double far, double near, double fell, double beside, double speed, double stood);

    /** Включить/выключить отладочную трассировку у игрока. */
    void traceMode(ServerPlayer player, boolean on);

    /** Описание прыжка для журнала (пустая строка в релизе). */
    String describeJump(net.minecraft.world.level.Level level, BlockPos from, BlockPos to, Object body);

    /** Идёт ли замер скорости. */
    boolean speedRunning();

    void speedStop();

    void speedStart(ServerPlayer player, BlockPos start, BlockPos finish);

    /** Идёт ли замер прыжка. */
    boolean jumpRunning();

    void jumpStop();

    void jumpStart(ServerPlayer player, BlockPos start, BlockPos line);

    DebugHooks NONE = new DebugHooks() {
        @Override
        public boolean available() {
            return false;
        }

        @Override
        public void registerAll() {
        }

        @Override
        public void tickStart(MinecraftServer server) {
        }

        @Override
        public void tickEnd(MinecraftServer server) {
        }

        @Override
        public void searched(double millis) {
        }

        @Override
        public void blockBegan(Player player, Level level, BlockPos pos) {
        }

        @Override
        public void blockBroke(Player player, Level level, BlockPos pos, BlockState state) {
        }

        @Override
        public void chiselToggle(Player player) {
        }

        @Override
        public void boryaState(BoryaEntity who) {
        }

        @Override
        public void routes(HttpServer server) {
        }

        @Override
        public void addresses(int port, List<String> lan) {
        }

        @Override
        public void giftProbe(Player who, String what, double p, boolean gift, double angle, double look, double far, double near, double fell, double beside, double speed, double stood) {
        }

        @Override
        public void traceMode(ServerPlayer player, boolean on) {
        }

        @Override
        public String describeJump(net.minecraft.world.level.Level level, BlockPos from, BlockPos to, Object body) {
            return "";
        }

        @Override
        public boolean speedRunning() {
            return false;
        }

        @Override
        public void speedStop() {
        }

        @Override
        public void speedStart(ServerPlayer player, BlockPos start, BlockPos finish) {
        }

        @Override
        public boolean jumpRunning() {
            return false;
        }

        @Override
        public void jumpStop() {
        }

        @Override
        public void jumpStart(ServerPlayer player, BlockPos start, BlockPos line) {
        }
    };
}
