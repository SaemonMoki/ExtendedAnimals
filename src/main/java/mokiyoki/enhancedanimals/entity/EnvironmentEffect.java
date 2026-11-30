package mokiyoki.enhancedanimals.entity;

public enum EnvironmentEffect {
    CLEAN(""),
    MOSSY("equipment/blanket/moss_carpet.png"), //turtles and axolotls if water not deep for awhile (in water 2blocks tall or less, this would be best started and rechecked later with a scheduler)
    MUDDY("equipment/blanket/mud.png"), //become muddy if walking through hydrated farmland, in later version also mud, pigs can sometimes have a flower on their head
    DRIED_MUD("equipment/blanket/mud/dried.png"), //mud dried from not being in mud awhile
    DIRTY("equipment/blanket/dirt.png"), //when animals roll around in dirt. pigs can get sometimes dirty if they have turned dirt into farmland
    DUSTY("equipment/blanket/dirt/dust.png"), //mild form of dirty happens randomly in the same conditions as dirty
    SNOWY("equipment/blanket/snow.png"); //snowed on

    public final String texture;

    EnvironmentEffect(String texture) {
        this.texture = texture;
    }
}
