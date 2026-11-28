package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.instrument.PanelHook;

/**
 * Мост между релизным контрактом {@link PanelHook} и самой панелью.
 *
 * <p>Рабочий код зовёт {@code Hooks.panel()}, {@code Hooks} находит этот класс по имени и создаёт
 * его. В релизной сборке пакета {@code debug} нет — класса нет, моста нет, работает пустышка
 * {@link PanelHook#NONE}.
 *
 * <p>Здесь только перевод типов: {@code Panel} держит в записях ещё и {@code who}, а контракт
 * получает уже отфильтрованные команды своей сущности.
 */
public final class PanelImpl implements PanelHook {

    @Override
    public boolean running() {
        return Panel.running();
    }

    @Override
    public void start(boolean openBrowser) {
        Panel.start(openBrowser);
    }

    @Override
    public void publish(int who, String json) {
        Panel.publish(who, json);
    }

    @Override
    public void forget(int who) {
        Panel.forget(who);
    }

    @Override
    public List<Flip> flips(int who) {
        List<Flip> out = new ArrayList<>();
        for (Panel.Flip flip : Panel.flips(who)) {
            out.add(new Flip(flip.name(), flip.on()));
        }
        return out;
    }

    @Override
    public List<Edit> take(int who) {
        List<Edit> out = new ArrayList<>();
        for (Panel.Edit edit : Panel.take(who)) {
            out.add(new Edit(edit.meter(), edit.value()));
        }
        return out;
    }

    @Override
    public List<Forget> forgets(int who) {
        List<Forget> out = new ArrayList<>();
        for (Panel.Forget forget : Panel.forgets(who)) {
            out.add(new Forget(forget.entry()));
        }
        return out;
    }
}
