package mission;

import mission.commands.MapCommand;
import mission.commands.PutCommand;
import mission.commands.RemoveCommand;
import mission.commands.TransformCommand;
import mission.exceptions.InvalidValueException;
import mission.exceptions.MissingKeyException;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class VersionedMap<K, V> {

    public final Map<K, V> currentValues;

    public VersionedMap() {this.currentValues = new HashMap<>();}

    public V get(K key) throws MissingKeyException {
        if (!currentValues.containsKey(key)) {
            throw new MissingKeyException();
        }
        return currentValues.get(key);
    }

    public boolean containsKey(K key) {
        return currentValues.containsKey(key);
    }

    public int size() {
        return currentValues.size();
    }

    private Change<K, V> execute(MapCommand<K, V> command) throws InvalidValueException, MissingKeyException {
        return command.execute(currentValues);
    }

    public Change<K, V> put(K key, V value) throws InvalidValueException, MissingKeyException {
        return execute(new PutCommand<>(key, value));
    }

    public Change<K, V> remove(K key) throws InvalidValueException, MissingKeyException {
        return execute(new RemoveCommand<>(key));
    }

    public Change<K, V> transform(
        K key,
        UnaryOperator<V> transformer
    ) throws InvalidValueException, MissingKeyException {
        return execute(new TransformCommand<>(key, transformer));
    }



}
