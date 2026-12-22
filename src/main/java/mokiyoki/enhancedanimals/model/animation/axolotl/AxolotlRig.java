package mokiyoki.enhancedanimals.model.animation.axolotl;

import mokiyoki.enhancedanimals.entity.EnhancedAxolotl;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.modeldata.AxolotlModelData;
import mokiyoki.enhancedanimals.model.modeldata.AxolotlPhenotype;
import mokiyoki.enhancedanimals.model.modeldata.AxolotlTailLength;

import java.util.List;

import static mokiyoki.enhancedanimals.model.animation.axolotl.AxolotlJoint.*;

public class AxolotlRig extends AnimalRig {
    private static final float ROOT_Y = 20.0F;
    private static final float ROOT_Z = 4.0F;

    public AxolotlPhenotype phenotype;
    public float growth;
    public boolean noAi;
    public boolean inWater;
    public boolean playingDead;
    public boolean hasEggs;

    public AxolotlRig() {
        super(AxolotlJoint.class);
    }

    public void update(EnhancedAxolotl axolotl, AxolotlModelData data) {
        AxolotlPhenotype phenotype = data.getPhenotype();
        if (phenotype != this.phenotype) {
            markRestPoseDirty();
        }
        this.phenotype = phenotype;
        this.growth = data.growthAmount;
        this.noAi = axolotl.isNoAi();
        this.inWater = axolotl.isInWaterOrBubble();
        this.playingDead = axolotl.isPlayingDead();
        this.hasEggs = data.hasEggs;

        setMeasurement(CommonMeasurement.GROWTH, this.growth);
    }

    @Override
    public void buildRestPose(Pose rest) {
        AxolotlPhenotype a = this.phenotype;
        rest.moveTo(ROOT, 0.0F, ROOT_Y, ROOT_Z);

        float tailZ;
        float backLegZ;
        if (!a.isLong) {
            tailZ = 10.0F;
            backLegZ = -1.0F;
        } else if (a.tailLength == AxolotlTailLength.EXTRALONG) {
            tailZ = 14.0F;
            backLegZ = 3.0F;
        } else {
            tailZ = 12.0F;
            backLegZ = 1.0F;
        }
        rest.moveZTo(TAIL, tailZ);
        rest.moveZTo(LEG_BACK_LEFT, backLegZ);
        rest.moveZTo(LEG_BACK_RIGHT, backLegZ);
    }

    @Override
    public List<String> debugInfoLines() {
        AxolotlPhenotype a = this.phenotype;
        return List.of(
                String.format("body %s  tail %s", a.isLong ? "long" : "normal", a.tailLength),
                String.format("growth %.2f  flags in water %s playing dead %s eggs %s", this.growth, this.inWater, this.playingDead, this.hasEggs));
    }
}
