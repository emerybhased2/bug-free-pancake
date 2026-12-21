package mopeio.world;

/** Biome names come from the skin folders in the 2020 captures (land, forest, ocean, desert, arctic). Colors are ours. */
public enum Biome {
    LAND(0x6DB84B), FOREST(0x2F7D32), OCEAN(0x2E7FC1), DESERT(0xDDC57A), ARCTIC(0xE8F3F8);

    public final int rgb;
    Biome(int rgb) { this.rgb = rgb; }
}
