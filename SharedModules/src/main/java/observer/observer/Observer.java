package observer.observer;

import observer.observer.event.ChangeEvent;

public interface Observer<E extends ChangeEvent> {
    void update(E e);
}
