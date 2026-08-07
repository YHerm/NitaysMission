package mission;

public record EntryState<V>(
    boolean exists,
    V value
) {

    public EntryState(boolean exists, V value) {
       this.exists = exists;
        if (!exists) {
            value = null;
        }
        this.value = value;
    }

}
