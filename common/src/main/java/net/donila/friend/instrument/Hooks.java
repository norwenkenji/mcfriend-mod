package net.donila.friend.instrument;

import net.donila.friend.McFriend;

/**
 * Необязательные подсистемы: QA-стенды и отладочные инструменты.
 *
 * <p>Смысл: рабочая логика не должна ссылаться на отладочный код напрямую. Иначе его нельзя
 * выкинуть из релизной сборки — компилятор потребует класс, которого в jar нет.
 *
 * <p>Как работает: здесь только точка вызова. Сама реализация живёт в пакете
 * {@code net.donila.friend.qa} / {@code net.donila.friend.debug} и подключается по имени класса.
 * В релизной сборке этих пакетов нет — {@link #optional(String)} тихо возвращает {@code null},
 * и все вызовы ниже превращаются в пустышки. Ошибка загрузки не валит игру: отсутствие
 * отладочного модуля — нормальное состояние релиза, а не сбой.
 */
public final class Hooks {

    private Hooks() {
    }

    /**
     * Загружает необязательный класс по имени.
     *
     * @return экземпляр или {@code null}, если класса нет (релизная сборка) или он не поднялся
     */
    public static Object optional(String className) {
        try {
            Class<?> type = Class.forName(className);
            return type.getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException absent) {
            return null;
        } catch (ReflectiveOperationException | LinkageError broken) {
            McFriend.LOGGER.warn("необязательный модуль {} не поднялся: {}", className, broken.toString());
            return null;
        }
    }

    /** QA-стенды: клиентский вход (клавиша проверки, авто-мир «Проверка»). В релизе — пусто. */
    public static void qaClient() {
        Object module = optional("net.donila.friend.qa.QaClient");
        if (module instanceof Runnable install) {
            install.run();
        }
    }

    /** Есть ли в сборке QA-модуль. Нужно интерфейсу, чтобы прятать кнопки проверок. */
    public static boolean hasQa() {
        try {
            Class.forName("net.donila.friend.qa.QaClient");
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        }
    }

    /** Есть ли в сборке отладочный модуль (панели, отчёты, телеметрия). */
    public static boolean hasDebug() {
        try {
            Class.forName("net.donila.friend.debug.ActionLog");
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        }
    }
}
