package net.donila.friend.debug;

import net.donila.friend.instrument.Origin;

/**
 * Мост меток места вызова: делегирует в {@link Откуда}.
 *
 * <p>В релизной сборке класса нет, и {@code instrument.Hooks.origin()} возвращает пустые метки
 * без чтения стека.
 */
public final class OriginImpl implements Origin {

    @Override
    public String here() {
        return Откуда.где();
    }

    @Override
    public String here(Class<?> skip) {
        return Откуда.где(skip);
    }
}
