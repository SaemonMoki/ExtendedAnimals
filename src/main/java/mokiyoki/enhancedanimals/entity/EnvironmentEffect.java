package mokiyoki.enhancedanimals.entity;

import com.google.common.collect.ImmutableList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Objects;

public enum EnvironmentEffect {
    CLEAN(""),
    MOSSY("equipment/blanket/moss_carpet.png"), //turtles and axolotls if water not deep for awhile (in water 2blocks tall or less, this would be best started and rechecked later with a scheduler), degrades if they are dry or in deep water
    MUDDY("equipment/blanket/mud.png"), //become muddy if walking through hydrated farmland, in later version also mud, pigs can sometimes have a flower on their head
    DRIED_MUD("equipment/blanket/mud/dried.png"), //mud dried from not being in mud awhile, dried mud can degrade into (dirt) dusty
    DIRTY(ImmutableList.of("equipment/blanket/dirt.png", "equipment/blanket/", ".png")), //when animals roll around in dirt. pigs can get sometimes dirty if they have turned dirt into farmland
    DUSTY(ImmutableList.of("equipment/blanket/dirt/dust.png", "equipment/blanket/", "/dust.png")), //mild form of dirty happens randomly in the same conditions as dirty, Dirty can degrade into dusty, dusty can degrade into clean
    SNOWY("equipment/blanket/snow.png"); //snowed on

    public final String texture;
    private final ImmutableList<String> textureParts;

    EnvironmentEffect(String texture) {
        this.texture = texture;
        this.textureParts = ImmutableList.of();
    }

    EnvironmentEffect(ImmutableList<String> textureParts) {
        this.texture = textureParts.get(0);
        this.textureParts = textureParts;
    }

    public String getTexture(Block block) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        if (id.getNamespace().equals("minecraft")) {
            return textureParts.get(1) + id.getPath() + textureParts.get(2);
        }
        return textureParts.get(1) + id.getNamespace() + "/" + id.getPath() + textureParts.get(2);
    }
}
