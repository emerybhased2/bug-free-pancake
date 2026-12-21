package mopeio;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The game-server region list, parsed from the ORIGINAL (unpatched) archived client.js, where it is hardcoded as
 *   i="USA-East";s("USA 1","104.207.132.63",i);s("USA 2",...)...
 * Note: the archive only holds the v209 client (Arquivo.pt has no 2020/2021 client.js), so these are its IPs.
 */
public final class RegionList {
    public record Server(String name, String ip, String region) {}

    private final List<Server> servers = new ArrayList<>();

    public RegionList(byte[] originalClientJs) {
        String js = new String(originalClientJs, StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("\\bi=\"([^\"]+)\";|\\bs\\(\"([^\"]+)\",\"(\\d{1,3}(?:\\.\\d{1,3}){3})\",i\\)").matcher(js);
        String region = null;
        while (m.find()) {
            if (m.group(1) != null) region = m.group(1);
            else if (region != null) servers.add(new Server(m.group(2), m.group(3), region));
        }
    }

    public List<Server> servers() { return servers; }

    public Map<String, List<Server>> byRegion() {
        Map<String, List<Server>> r = new LinkedHashMap<>();
        for (Server s : servers) r.computeIfAbsent(s.region(), k -> new ArrayList<>()).add(s);
        return r;
    }
}
