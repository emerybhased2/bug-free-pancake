package mopeio;

import java.util.LinkedHashSet;
import java.util.Set;

/** Local guest account: coins and owned skins. No passwords, no real payments. */
public final class Account {
    public final String id;
    public String name;
    public int coins;
    public final Set<String> ownedSkins = new LinkedHashSet<>();

    public Account(String id, String name) { this.id = id; this.name = name; }
}
