package mission;

import mission.commands.MapCommand;
import mission.commands.PutCommand;
import mission.commands.RemoveCommand;
import mission.commands.TransformCommand;
import mission.exceptions.InvalidValueException;
import mission.exceptions.MapException;
import mission.exceptions.MissingKeyException;
import mission.exceptions.NothingToUndoException;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public class VersionedMap<K, V> {

    private final Map<K, V> currentValues;
    private final Stack<Change<K, V>> changes;
    private final Stack<Change<K, V>> undos;

    public VersionedMap() {
        this.currentValues = new HashMap<>();
        this.changes = new Stack<>();
        this.undos = new Stack<>();
    }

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
       changes.push(execute(new PutCommand<>(key, value)));
       undos.clear();
       return changes.peek();
    }

    public Change<K, V> remove(K key) throws InvalidValueException, MissingKeyException {
        changes.push(execute(new RemoveCommand<>(key)));
        undos.clear();
        return changes.peek();
    }

    public Change<K, V> transform(K key, UnaryOperator<V> transformer) throws InvalidValueException, MissingKeyException {
        changes.push(execute(new TransformCommand<>(key, transformer)));
        undos.clear();
        return changes.peek();
    }

    private Change<K, V> cancelAction(Stack<Change<K, V>> changes) throws NothingToUndoException, InvalidValueException,
        MissingKeyException {
        if (changes.isEmpty()) {
            throw new NothingToUndoException();
        }

        Change<K, V> lastChange = changes.pop();
        if (lastChange.operation() == Operation.REMOVE) {
            return execute(new PutCommand<>(lastChange.key(), lastChange.before().value()));
        }

        if (lastChange.operation() == Operation.TRANSFORM) {
            return execute(new TransformCommand<>(lastChange.key(), v -> lastChange.before().value()));
        }

        if (lastChange.before().exists()) {
            return execute(new TransformCommand<>(lastChange.key(), v -> lastChange.before().value()));
        }
        return execute(new RemoveCommand<>(lastChange.key()));
    }

    public Change<K, V> undo() throws NothingToUndoException, InvalidValueException, MissingKeyException {
        return undos.push(cancelAction(changes));
    }

    public Change<K, V> redo() throws NothingToUndoException, InvalidValueException, MissingKeyException {
        return changes.push(cancelAction(undos));
    }

    public void executeAll(
        Collection<? extends MapCommand<K, V>> commands,
        Consumer<? super Change<K, V>> successHandler,
        Consumer<? super MapException> errorHandler
    ) {
        for (MapCommand<K, V> command : commands) {
            Change<K, V> change;
            try {
                change = execute(command);
                successHandler.accept(change);
            } catch (MapException mapException) {
                errorHandler.accept(mapException);
            }
        }
    }



}
