package mopeio.world;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Generated world: terrain plus entities and food. */
public record World(WorldConfig config, WorldMap map, List<Entity> animals, List<FoodItem> food) {
    public Map<Biome, Integer> tileCounts() {
        Map<Biome, Integer> m = new EnumMap<>(Biome.class);
        for (int y = 0; y < map.height; y++) for (int x = 0; x < map.width; x++) m.merge(map.get(x, y), 1, Integer::sum);
        return m;
    }
}
