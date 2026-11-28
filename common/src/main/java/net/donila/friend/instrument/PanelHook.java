package net.donila.friend.instrument;

import java.util.List;

/**
 * Канал отладочной панели: сущность отдаёт состояние, панель возвращает команды.
 *
 * <p>Контракт живёт в релизном коде, потому что рабочий код его использует: он спрашивает
 * «есть ли открытая панель», публикует состояние и забирает накопленные команды. Сама панель
 * (HTTP-сервер, страница, очереди) — в пакете {@code debug} и в релиз не попадает.
 *
 * <p>Типы {@link Flip}, {@link Edit}, {@link Forget} — данные, а не поведение: они определены здесь,
 * чтобы рабочий код не зависел от отладочного пакета.
 */
public interface PanelHook {

    /** Команда «включи/выключи умение». */
    record Flip(String name, boolean on) {
    }

    /** Команда «поставь счётчик». */
    record Edit(String meter, double value) {
    }

    /** Команда «забудь запись дневника». */
    record Forget(long entry) {
    }

    /** Открыта ли панель (в релизе — всегда {@code false}). */
    boolean running();

    /** Запуск панели на старте сервера. */
    void start(boolean openBrowser);

    /** Опубликовать состояние сущности в формате JSON. */
    void publish(int who, String json);

    /** Забыть состояние сущности (например, при смерти). */
    void forget(int who);

    /** Забрать накопленные переключения умений. */
    List<Flip> flips(int who);

    /** Забрать накопленные правки счётчиков. */
    List<Edit> take(int who);

    /** Забрать накопленные «забудь запись». */
    List<Forget> forgets(int who);

    /** Пустая реализация для релизной сборки: всё выключено, всё пусто. */
    PanelHook NONE = new PanelHook() {
        @Override
        public boolean running() {
            return false;
        }

        @Override
        public void start(boolean openBrowser) {
        }

        @Override
        public void publish(int who, String json) {
        }

        @Override
        public void forget(int who) {
        }

        @Override
        public List<Flip> flips(int who) {
            return List.of();
        }

        @Override
        public List<Edit> take(int who) {
            return List.of();
        }

        @Override
        public List<Forget> forgets(int who) {
            return List.of();
        }
    };
}
