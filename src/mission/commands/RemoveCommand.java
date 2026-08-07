package mission.commands;

import mission.Change;
import mission.EntryState;
import mission.exceptions.MissingKeyException;
import mission.Operation;

import java.util.Map;

public final class RemoveCommand<K, V> extends MapCommand<K, V> {

    public RemoveCommand(K key) {
        super(key);
    }

    @Override
    public Change<K, V> execute(Map<K, V> currentValues) throws MissingKeyException {
        if (!currentValues.containsKey(getKey())) {
            throw new MissingKeyException();
        }
        return new Change<>(
            getKey(),
            new EntryState<>(true, currentValues.remove(getKey())),
            new EntryState<>(false, null),
            Operation.REMOVE
        );
    }

}