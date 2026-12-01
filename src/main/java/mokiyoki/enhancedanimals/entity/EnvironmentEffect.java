package mokiyoki.enhancedanimals.entity;

import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum EnvironmentEffect {
    CLEAN(""),
    MOSSY("equipment/blanket/moss_carpet.png"), //turtles and axolotls if water not deep for awhile (in water 2blocks tall or less, this would be best started and rechecked later with a scheduler)
    MUDDY("equipment/blanket/mud.png"), //become muddy if walking through hydrated farmland, in later version also mud, pigs can sometimes have a flower on their head
    DRIED_MUD("equipment/blanket/mud/dried.png"), //mud dried from not being in mud awhile
    DIRTY(ImmutableMap.of(Blocks.DIRT, "equipment/blanket/dirt.png", Blocks.SAND, "equipment/blanket/sand.png", Blocks.RED_SAND, "equipment/blanket/red_sand.png")), //when animals roll around in dirt. pigs can get sometimes dirty if they have turned dirt into farmland
    DUSTY(ImmutableMap.of(Blocks.DIRT, "equipment/blanket/dirt/dust.png", Blocks.SAND, "equipment/blanket/sand/dust.png", Blocks.RED_SAND, "equipment/blanket/red_sand/dust.png")), //mild form of dirty happens randomly in the same conditions as dirty
    SNOWY("equipment/blanket/snow.png"); //snowed on

    public final String texture;
    private final ImmutableMap<Block, String> variants;

    EnvironmentEffect(String texture) {
        this.texture = texture;
        this.variants = ImmutableMap.of();
    }

    EnvironmentEffect(ImmutableMap<Block, String> variants) {
        this.texture = variants.values().asList().get(0);
        this.variants = variants;
    }

    public String getTexture(Block block) {
        return this.variants.getOrDefault(block, this.texture);
    }
}
