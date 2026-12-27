package mokiyoki.enhancedanimals.capability.egg;

import mokiyoki.enhancedanimals.capability.nestegg.EggHolder;
import mokiyoki.enhancedanimals.util.Genes;
import mokiyoki.enhancedanimals.util.Parentage;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Created by saemon on 30/09/2018.
 */
public interface IEggCapability {

    void setEggData(Genes genes, String sireName, String damName);

    void setEggData(EggHolder eggHolder);

    Genes getGenes();
    void setGenes(Genes genes);

    String getSire();
    void setSire(String name);

    String getDam();
    void setDam(String name);

    @Nullable
    Parentage getParentage();
    void setParentage(@Nullable Parentage parentage);

    EggHolder getEggHolder(ItemStack itemStack);
}
