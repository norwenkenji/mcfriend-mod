package net.donila.friend.instrument;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/**
 * Телеметрия действий Бори: журнал того, что он делает и почему.
 *
 * <p>Рабочая логика сообщает события, не зная, куда они идут. В отладочной сборке их пишет
 * {@code debug.ActionLog} в файл и панель; в релизной — {@link #NONE}, и все вызовы
 * превращаются в пустые методы. Без этого журнал тянул бы за собой отладочный пакет
 * и не давал убрать его из jar.
 */
public interface Telemetry {

    /** Включён ли журнал: если нет, рабочий код не тратит время на подготовку сообщений. */
    boolean writing();

    /** Тик сущности. */
    void tick(BoryaEntity who);

    /** Тик на клиенте (для отладочного показа). */
    void clientTick(BoryaEntity who);

    /** Дороги к цели нет. */
    void noRoad(BoryaEntity who, BlockPos to);

    /** По Боре попали. */
    void wasHit(BoryaEntity who, DamageSource from, float before, boolean shield, int shieldTicks,
                boolean holds, boolean inShield, double push);

    /** Боря отскочил от стрелы. */
    void bounce(BoryaEntity who, Entity from, BlockPos to);

    /** Боря шагнул вбок от стрелка. */
    void stepAside(BoryaEntity who, Entity shooter, int drawTicks, String where);

    /** Боря бьёт. */
    void strike(BoryaEntity who, Entity target, boolean hit, float before, float after, boolean jumping);

    Telemetry NONE = new Telemetry() {
        @Override
        public boolean writing() {
            return false;
        }

        @Override
        public void tick(BoryaEntity who) {
        }

        @Override
        public void clientTick(BoryaEntity who) {
        }

        @Override
        public void noRoad(BoryaEntity who, BlockPos to) {
        }

        @Override
        public void wasHit(BoryaEntity who, DamageSource from, float before, boolean shield, int shieldTicks,
                           boolean holds, boolean inShield, double push) {
        }

        @Override
        public void bounce(BoryaEntity who, Entity from, BlockPos to) {
        }

        @Override
        public void stepAside(BoryaEntity who, Entity shooter, int drawTicks, String where) {
        }

        @Override
        public void strike(BoryaEntity who, Entity target, boolean hit, float before, float after, boolean jumping) {
        }
    };
}
