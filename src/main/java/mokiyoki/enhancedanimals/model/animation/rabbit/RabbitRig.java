package mokiyoki.enhancedanimals.model.animation.rabbit;

import mokiyoki.enhancedanimals.entity.EnhancedRabbit;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.modeldata.RabbitModelData;
import mokiyoki.enhancedanimals.model.modeldata.RabbitPhenotype;
import net.minecraft.util.Mth;

import java.util.List;

import static mokiyoki.enhancedanimals.model.animation.rabbit.RabbitJoint.*;

public class RabbitRig extends AnimalRig {
    private static final float HP = Mth.HALF_PI;
    private static final float EAR_Z = -2.5F;
    private static final float LOP_EAR_Y = 1.0F;

    public RabbitPhenotype phenotype;
    public float growth;
    public boolean noAi;
    public boolean sleeping;
    public float hop;
    public boolean falling;
    public boolean inWater;
    public float noseTwitch;

    public RabbitRig() {
        super(RabbitJoint.class);
    }

    public void update(EnhancedRabbit rabbit, RabbitModelData data, float ageInTicks) {
        RabbitPhenotype phenotype = data.getPhenotype();
        if (phenotype != this.phenotype) {
            markRestPoseDirty();
        }
        this.phenotype = phenotype;
        this.growth = data.growthAmount;
        this.noAi = rabbit.isNoAi();
        this.sleeping = data.sleeping;
        this.hop = Mth.sin(rabbit.getJumpCompletion(ageInTicks - (int) ageInTicks) * Mth.PI);
        this.falling = rabbit.getY() < rabbit.yOld;
        this.inWater = rabbit.isInWater();
        this.noseTwitch = data.noseTwitch;

        setMeasurement(CommonMeasurement.GROWTH, this.growth);
    }

    public boolean lopLeft() {
        return this.phenotype.lop[0];
    }

    public boolean lopRight() {
        return this.phenotype.lop[1];
    }

    public boolean anyLop() {
        return lopLeft() || lopRight();
    }

    @Override
    public void buildRestPose(Pose rest) {
        RabbitPhenotype r = this.phenotype;

        rest.moveZTo(NOSE, r.dwarf ? -8.0F : -9.0F);

        if (r.lop[0]) {
            rest.moveTo(EAR_LEFT, 1.0F + r.lopL * 3.0F, LOP_EAR_Y, EAR_Z).rotateTo(EAR_LEFT, -HP * (2.1F - r.lopL), -HP, -HP);
        } else {
            rest.moveTo(EAR_LEFT, 1.0F + r.lopL * 3.0F, r.lopL, EAR_Z).rotateTo(EAR_LEFT, -0.675F, -0.9F, 0.7F);
        }
        if (r.lop[1]) {
            rest.moveTo(EAR_RIGHT, -(1.0F + r.lopR * 3.0F), LOP_EAR_Y, EAR_Z).rotateTo(EAR_RIGHT, -HP * (2.1F - r.lopR), HP, HP);
        } else {
            rest.moveTo(EAR_RIGHT, -(1.0F + r.lopR * 3.0F), r.lopR, EAR_Z).rotateTo(EAR_RIGHT, -0.675F, 0.9F, -0.7F);
        }

        rest.rotateXTo(LEG_FRONT_LEFT, -HP);
        rest.rotateXTo(LEG_FRONT_RIGHT, -HP);
        rest.rotateXTo(LEG_BACK_LEFT, -HP * 0.2F);
        rest.rotateXTo(LEG_BACK_RIGHT, -HP * 0.2F);
        rest.rotateXTo(FOOT_BACK_LEFT, -HP * 0.8F);
        rest.rotateXTo(FOOT_BACK_RIGHT, -HP * 0.8F);
    }

    @Override
    public List<String> debugInfoLines() {
        RabbitPhenotype r = this.phenotype;
        return List.of(
                String.format("ears lop L%s %.2f R%s %.2f  %s  mane %s", r.lop[0], r.lopL, r.lop[1], r.lopR, r.dwarf ? "dwarf" : "normal", r.lionsMane),
                String.format("growth %.2f  hop %.2f  falling %s  sleeping %s  nose %.2f", this.growth, this.hop, this.falling, this.sleeping, this.noseTwitch));
    }
}
