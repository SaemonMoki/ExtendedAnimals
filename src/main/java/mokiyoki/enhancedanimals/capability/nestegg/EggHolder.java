package mokiyoki.enhancedanimals.capability.nestegg;

import mokiyoki.enhancedanimals.util.Genes;
import mokiyoki.enhancedanimals.util.Parentage;

import javax.annotation.Nullable;

public class EggHolder {
    private final String sire;
    private final String dam;
    private final Genes genes;
    private boolean hasParents;
    @Nullable
    private final Parentage parentage;

    public EggHolder (String sire, String dam, Genes genes, boolean hasParents, @Nullable Parentage parentage) {
        this.sire = sire!=null && !sire.equals("") ? sire : "???";
        this.dam = dam!=null && !dam.equals("") ? dam : "???";
        this.genes = genes;
        this.hasParents = hasParents;
        this.parentage = parentage;
    }

    public String getSire() {
        return this.sire;
    }

    public String getDam() {
        return this.dam;
    }

    public Genes getGenes() {
        return this.genes;
    }

    public boolean hasParents() {
        return this.hasParents;
    }

    @Nullable
    public Parentage getParentage() {
        return this.parentage;
    }
}
