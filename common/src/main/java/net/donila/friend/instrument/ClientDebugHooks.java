package net.donila.friend.instrument;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

/**
 * Клиентский отладочный слой: подписки на отладочные пакеты, метки на экране, дампы.
 *
 * <p>Отдельно от {@link DebugHooks}, потому что внутри {@code net.minecraft.client}:
 * на выделенном сервере этот класс грузить нельзя.
 */
public interface ClientDebugHooks {

    /** Подписаться на отладочные пакеты (трассировка, удержание клавиш, режим резца). */
    void register();

    /** Запросить номер следующей метки на экране. */
    int markNext();

    /** Снять снимок для метки. */
    void markSnapshot(MinecraftServer server, int number);

    /** Записать текст метки. */
    void markText(int number, String text);

    /** Дамп среза для стенда резца. */
    void sliceDump(Player player, BlockPos pos);

    ClientDebugHooks NONE = new ClientDebugHooks() {
        @Override
        public void register() {
        }

        @Override
        public int markNext() {
            return 0;
        }

        @Override
        public void markSnapshot(MinecraftServer server, int number) {
        }

        @Override
        public void markText(int number, String text) {
        }

        @Override
        public void sliceDump(Player player, BlockPos pos) {
        }
    };
}
