package net.donila.friend.debug;



import net.donila.friend.platform.Network;
import net.donila.friend.platform.Platform;
import com.sun.net.httpserver.HttpServer;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.instrument.DebugHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Серверный мост отладочного слоя: переводит вызовы контракта на инструменты разработчика.
 *
 * <p>В релизной сборке класса нет — {@code Hooks.debug()} возвращает {@link DebugHooks#NONE}.
 */
public final class DebugHooksImpl implements DebugHooks {

    @Override
    public boolean available() {
        return true;
    }

    @Override
    public void registerAll() {
        Platform.get().network().s2c(new Network.Type<>(TraceMode.class, TraceMode.ID, TraceMode::read));
        Platform.get().network().s2c(new Network.Type<>(HoldKeys.class, HoldKeys.ID, HoldKeys::read));
        Platform.get().network().s2c(new Network.Type<>(ChiselMode.class, ChiselMode.ID, ChiselMode::read));

        WeatherPanel.register();
        SkillsPanel.register();
        VillagerInBed.register();
        SkillsCommand.register();
        BoryaCommand.register();
        PlayerTrace.register();
        ЛогБеты.подключить();
        Replay.register();
        HomePlots.register();
    }

    @Override
    public void tickStart(MinecraftServer server) {
        TickMeter.begin(server);
    }

    @Override
    public void tickEnd(MinecraftServer server) {
        SpeedTest.tickAll();
        JumpTest.tickAll();
        TickMeter.end(server);
    }

    @Override
    public void searched(double millis) {
        TickMeter.searched(millis);
    }

    @Override
    public void blockBegan(Player player, net.minecraft.world.level.Level level, BlockPos pos) {
        ChiselTest.began(player, level, pos);
    }

    @Override
    public void blockBroke(Player player, net.minecraft.world.level.Level level, BlockPos pos, BlockState state) {
        ChiselTest.broke(player, level, pos, state);
    }

    @Override
    public void chiselToggle(Player player) {
        ChiselTest.toggle(player);
    }

    @Override
    public void boryaState(BoryaEntity who) {
        WeatherPanel.боря(who);
    }

    @Override
    public void routes(HttpServer server) {
        WeatherPanel.routes(server);
        SkillsPanel.routes(server);
    }

    @Override
    public void addresses(int port, List<String> lan) {
        WeatherPanel.адреса(port, lan);
        SkillsPanel.адреса(port, lan);
    }

    @Override
    public void giftProbe(Player who, String what, double p, boolean gift, double angle, double look,
                          double far, double near, double fell, double beside, double speed, double stood) {
        ПробаПодарка.сказать(who, what, p, gift, angle, look, far, near, fell, beside, speed, stood);
    }

    @Override
    public void traceMode(ServerPlayer player, boolean on) {
        Platform.get().sendToPlayer(player, new TraceMode(on));
    }

    @Override
    public String describeJump(net.minecraft.world.level.Level level, BlockPos from, BlockPos to, Object body) {
        return Slice.overJump(level, from, to, (net.donila.friend.move.Moves.Body) body);
    }

    @Override
    public boolean speedRunning() {
        return SpeedTest.running();
    }

    @Override
    public void speedStop() {
        SpeedTest.stop();
    }

    @Override
    public void speedStart(ServerPlayer player, BlockPos start, BlockPos finish) {
        SpeedTest.start(player, start, finish);
    }

    @Override
    public boolean jumpRunning() {
        return JumpTest.running();
    }

    @Override
    public void jumpStop() {
        JumpTest.stop();
    }

    @Override
    public void jumpStart(ServerPlayer player, BlockPos start, BlockPos line) {
        JumpTest.start(player, start, line);
    }
}
