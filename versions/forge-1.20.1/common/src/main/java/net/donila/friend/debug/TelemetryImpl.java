package net.donila.friend.debug;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.instrument.Telemetry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/**
 * Мост телеметрии: переводит вызовы контракта на {@link ActionLog}.
 *
 * <p>Находится по имени через {@code instrument.Hooks}; в релизной сборке класса нет,
 * и работает {@link Telemetry#NONE}.
 */
public final class TelemetryImpl implements Telemetry {

    @Override
    public boolean writing() {
        return ActionLog.пишет();
    }

    @Override
    public void tick(BoryaEntity who) {
        ActionLog.тик(who);
    }

    @Override
    public void clientTick(BoryaEntity who) {
        ActionLog.тикКлиента(who);
    }

    @Override
    public void noRoad(BoryaEntity who, BlockPos to) {
        ActionLog.дорогиНет(who, to);
    }

    @Override
    public void wasHit(BoryaEntity who, DamageSource from, float before, boolean shield, int shieldTicks,
                       boolean holds, boolean inShield, double push) {
        ActionLog.поНему(who, from, before, shield, shieldTicks, holds, inShield, push);
    }

    @Override
    public void bounce(BoryaEntity who, Entity from, BlockPos to) {
        ActionLog.отскок(who, from, to);
    }

    @Override
    public void stepAside(BoryaEntity who, Entity shooter, int drawTicks, String where) {
        ActionLog.вбок(who, shooter, drawTicks, where);
    }

    @Override
    public void strike(BoryaEntity who, Entity target, boolean hit, float before, float after, boolean jumping) {
        ActionLog.бьёт(who, target, hit, before, after, jumping);
    }
}
