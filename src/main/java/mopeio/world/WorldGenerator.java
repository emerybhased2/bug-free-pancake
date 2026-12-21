package mopeio.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Builds a World from a seed: terrain, then animals and food spread per biome. Same seed, same world. */
public final class WorldGenerator {
    private WorldGenerator() {}

    public static World generate(WorldConfig cfg) {
        WorldMap map = TerrainGenerator.generate(cfg);
        Random rnd = new Random(cfg.seed() * 31 + 7);
        List<Entity> animals = new ArrayList<>();
        List<FoodItem> food = new ArrayList<>();
        int ts = cfg.tileSize();
        for (int y = 0; y < map.height; y++) {
            for (int x = 0; x < map.width; x++) {
                Biome b = map.get(x, y);
                List<AnimalType> natives = Animals.livingIn(b);
                if (!natives.isEmpty() && rnd.nextDouble() < SpawnTable.animalsPer100Tiles(b) / 100.0) {
                    animals.add(new Entity(natives.get(rnd.nextInt(natives.size())),
                            (x + rnd.nextDouble()) * ts, (y + rnd.nextDouble()) * ts, rnd.nextDouble() * Math.PI * 2));
                }
                if (rnd.nextDouble() < SpawnTable.foodPer100Tiles(b) / 100.0) {
                    food.add(new FoodItem(FoodItem.kindFor(b), (x + rnd.nextDouble()) * ts, (y + rnd.nextDouble()) * ts));
                }
            }
        }
        return new World(cfg, map, animals, food);
    }
}
