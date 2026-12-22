package mokiyoki.enhancedanimals.model.animation.turtle;

import mokiyoki.enhancedanimals.entity.EnhancedTurtle;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.modeldata.TurtleModelData;
import mokiyoki.enhancedanimals.model.modeldata.TurtlePhenotype;
import net.minecraft.util.Mth;

import java.util.List;

import static mokiyoki.enhancedanimals.model.animation.turtle.TurtleJoint.*;

public class TurtleRig extends AnimalRig {
    public TurtlePhenotype phenotype;
    public float growth;
    public boolean noAi;
    public boolean digging;
    public boolean swimming;
    public boolean hasEggs;

    public TurtleRig() {
        super(TurtleJoint.class);
    }

    public void update(EnhancedTurtle turtle, TurtleModelData data) {
        TurtlePhenotype phenotype = data.getPhenotype();
        if (phenotype != this.phenotype) {
            markRestPoseDirty();
        }
        this.phenotype = phenotype;
        this.growth = data.growthAmount;
        this.noAi = turtle.isNoAi();
        this.digging = turtle.isDigging();
        this.swimming = turtle.isInWater() || !turtle.isOnGround();
        this.hasEggs = data.hasEggs;

        setMeasurement(CommonMeasurement.GROWTH, this.growth);
    }

    @Override
    public void buildRestPose(Pose rest) {
        rest.rotateXTo(HEAD, -Mth.HALF_PI);
    }

    @Override
    public List<String> debugInfoLines() {
        return List.of(String.format("growth %.2f  flags swimming %s digging %s eggs %s", this.growth, this.swimming, this.digging, this.hasEggs));
    }
}
