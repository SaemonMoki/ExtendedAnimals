package mokiyoki.enhancedanimals.util;

import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;

import javax.annotation.Nullable;
import java.util.UUID;

public record Parentage(UUID breeder, Genes mother, boolean motherIsFemale, Genes father, boolean fatherIsFemale) {
    private static final String KEY = "Parentage";

    public Parentage {
        mother = copyOf(mother);
        father = copyOf(father);
    }

    @Nullable
    public EnhancedAnimalAbstract createMother(EnhancedAnimalAbstract child) {
        return createParent(child, this.mother, this.motherIsFemale);
    }

    @Nullable
    public EnhancedAnimalAbstract createFather(EnhancedAnimalAbstract child) {
        return createParent(child, this.father, this.fatherIsFemale);
    }

    @Nullable
    private static EnhancedAnimalAbstract createParent(EnhancedAnimalAbstract child, Genes genes, boolean isFemale) {
        EntityType<?> type = child.getType();
        if (!(type.create(child.level) instanceof EnhancedAnimalAbstract parent)) {
            return null;
        }
        parent.setGenes(copyOf(genes));
        parent.setIsFemale(isFemale);
        parent.moveTo(child.getX(), child.getY(), child.getZ());
        return parent;
    }

    public static void save(CompoundTag compound, @Nullable Parentage parentage) {
        if (parentage == null) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Breeder", parentage.breeder);
        tag.put("Mother", saveParent(parentage.mother, parentage.motherIsFemale));
        tag.put("Father", saveParent(parentage.father, parentage.fatherIsFemale));
        compound.put(KEY, tag);
    }

    @Nullable
    public static Parentage load(CompoundTag compound) {
        CompoundTag tag = compound.getCompound(KEY);
        if (!tag.hasUUID("Breeder")) {
            return null;
        }
        CompoundTag mother = tag.getCompound("Mother");
        CompoundTag father = tag.getCompound("Father");
        return new Parentage(tag.getUUID("Breeder"), loadGenes(mother), mother.getBoolean("IsFemale"), loadGenes(father), father.getBoolean("IsFemale"));
    }

    public static void remove(CompoundTag compound) {
        compound.remove(KEY);
    }

    private static CompoundTag saveParent(Genes genes, boolean isFemale) {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("SGenes", genes.getSexlinkedGenes());
        tag.putIntArray("AGenes", genes.getAutosomalGenes());
        tag.putBoolean("IsFemale", isFemale);
        return tag;
    }

    private static Genes loadGenes(CompoundTag tag) {
        return new Genes(tag.getIntArray("SGenes"), tag.getIntArray("AGenes"));
    }

    private static Genes copyOf(Genes genes) {
        return new Genes(genes.getSexlinkedGenes().clone(), genes.getAutosomalGenes().clone());
    }
}
