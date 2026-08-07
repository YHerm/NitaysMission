package mission;

public class Main {

    public static void main(String[] args) {
        VersionedMap<String, Integer> map = new VersionedMap<>();

        map.put("alice", 10);
        map.put("bob", 20);

        map.transform("alice", value -> value * 2);

        System.out.println(map.get("alice")); // 20

        map.undo();

        System.out.println(map.get("alice")); // 10

        map.redo();

        System.out.println(map.get("alice")); // 20

        map.remove("alice");
        map.undo();

        System.out.println(map.get("alice")); // 20

        map.executeAll(
            commands,
            change -> System.out.println(
                "Changed: " + change.key()
            ),
            error -> System.out.println(
                "Failed: " + error.getMessage()
            )
        );

    }

}