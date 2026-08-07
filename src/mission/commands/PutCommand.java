package mission.commands;

import mission.Change;
import mission.EntryState;
import mission.Operation;

import java.util.Map;

public final class PutCommand<K, V> extends MapCommand<K, V> {

    private final V value;

    public PutCommand(K key, V value) {
        super(key);
        this.value = value;
    }

    @Override
    public Change<K, V> execute(Map<K, V> currentValues) {
        return new Change<>(
            getKey(),
            new EntryState<>(currentValues.containsKey(getKey()), currentValues.get(getKey())),
            new EntryState<>(true, currentValues.put(getKey(), value)),
            Operation.PUT
        );
    }

}
