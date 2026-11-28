package net.donila.friend.qa;

/**
 * Клиентский вход QA-стендов.
 *
 * <p>Этот класс — единственное, что видит {@link net.donila.friend.instrument.Hooks}: он создаётся
 * по имени через {@code Class.forName}, поэтому в релизной сборке (где пакета {@code qa} нет)
 * загрузка просто не находится и ничего не происходит.
 *
 * <p>Так QA-код не тянет за собой рабочую логику и не требует правок в точке входа мода.
 */
public final class QaClient implements Runnable {

    @Override
    public void run() {
        ПроверкаКлиент.register();
    }
}
