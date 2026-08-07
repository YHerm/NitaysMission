package mission.commands;

import mission.Change;
import mission.exceptions.InvalidValueException;
import mission.exceptions.MissingKeyException;

import java.util.Map;

public abstract class MapCommand<K, V> {

    private final K key;

    protected MapCommand(K key) {
        this.key = key;
    }

    public final K getKey() {
        return key;
    }

    public abstract Change<K, V> execute(Map<K, V> currentValues) throws MissingKeyException, InvalidValueException;
}
