package snow.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Friends you have marked as Snow Client users. Stored only on your computer. */
public final class Users {
    private Users() {}

    private static List<String> all() {
        return new ArrayList<>(Arrays.asList(Config.text("user.list").split(",")));
    }

    public static boolean marked(String name) {
        return all().contains(name);
    }

    public static void toggle(String name) {
        List<String> names = all();
        if (!names.remove(name)) names.add(name);
        names.remove("");
        Config.set("user.list", String.join(",", names));
    }
}
