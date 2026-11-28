package net.donila.friend.instrument;

/**
 * Клиентская половина отладочных отчётов: приём пакетов, рисование, переключение.
 *
 * <p>Отдельно от {@link ReportsServer}, потому что на выделенном сервере нет клиентских
 * классов: один общий мост тянул бы {@code net.minecraft.client} и падал на сервере.
 *
 * <p>В релизной сборке — {@link #NONE}: ничего не регистрируется, рисовать нечего.
 */
public interface ReportsClient {

    /** Подписаться на пакеты и нарисовать отчёты в мире. */
    void register();

    /** Сбросить накопленное (смена мира, выход). */
    void forget();

    /** Переключить режим маршрутов, вернуть новое состояние для сообщения игроку. */
    int cycleRoutes();

    /** Включить или выключить показ путей. */
    void togglePaths();

    /** Включён ли показ путей — для текста сообщения. */
    boolean pathsEnabled();

    ReportsClient NONE = new ReportsClient() {
        @Override
        public void register() {
        }

        @Override
        public void forget() {
        }

        @Override
        public int cycleRoutes() {
            return 0;
        }

        @Override
        public void togglePaths() {
        }

        @Override
        public boolean pathsEnabled() {
            return false;
        }
    };
}
