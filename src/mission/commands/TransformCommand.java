package mission.commands;

import mission.Change;
import mission.EntryState;
import mission.exceptions.InvalidValueException;
import mission.exceptions.MissingKeyException;
import mission.Operation;

import java.util.Map;
import java.util.function.UnaryOperator;

public final class TransformCommand<K, V> extends MapCommand<K, V> {

    private final UnaryOperator<V> transform;

    public TransformCommand(K key, UnaryOperator<V> transform) {
        super(key);
        this.transform = transform;
    }

    @Override
    public Change<K, V> execute(Map<K, V> currentValues) throws MissingKeyException, InvalidValueException {
        if (!currentValues.containsKey(getKey())) {
            throw new MissingKeyException();
        }
        V newValue = transform.apply(currentValues.get(getKey()));
        if (newValue == null) {
            throw new InvalidValueException();
        }
        return new Change<>(
            getKey(),
            new EntryState<>(true, currentValues.remove(getKey())),
            new EntryState<>(true, currentValues.put(getKey(), newValue)),
            Operation.TRANSFORM
        );
    }

}
