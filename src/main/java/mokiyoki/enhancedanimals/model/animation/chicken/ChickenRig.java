package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.ik.TwoBoneIK;
import mokiyoki.enhancedanimals.model.modeldata.ChickenModelData;
import mokiyoki.enhancedanimals.model.modeldata.ChickenPhenotype;
import mokiyoki.enhancedanimals.model.modeldata.ChickenPhenotypeEnums.Comb;
import mokiyoki.enhancedanimals.model.modeldata.ChickenPhenotypeEnums.Crested;
import mokiyoki.enhancedanimals.model.modeldata.ChickenPhenotypeEnums.EarType;

import java.util.List;

import static net.minecraft.util.Mth.HALF_PI;
import static mokiyoki.enhancedanimals.model.animation.AnimMath.degToRad;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenJoint.*;

public class ChickenRig extends AnimalRig {
    private static final float GROUND_Y = 24.5F;
    public static final float DUST_BATH_SCRATCH_SECONDS = 3.0F;

    private final TwoBoneIK.Result leftLeg = new TwoBoneIK.Result();
    private final TwoBoneIK.Result rightLeg = new TwoBoneIK.Result();

    public ChickenPhenotype phenotype;
    public boolean female;
    public float growth;
    public float combGrowth;
    public boolean noAi;

    public boolean sleeping;
    public boolean brooding;
    public boolean preening;
    public boolean grazing;
    public boolean peckingSeeds;
    public boolean dustBathing;
    public int crowTick;

    public ChickenRig() {
        super(ChickenJoint.class);
    }

    public void update(EnhancedChicken chicken, ChickenModelData data) {
        ChickenPhenotype phenotype = data.getPhenotype();
        if (phenotype != this.phenotype || data.isFemale != this.female || data.growthAmount != this.growth || data.extraGrowth != this.combGrowth) {
            markRestPoseDirty();
        }
        this.phenotype = phenotype;
        this.female = data.isFemale;
        this.growth = data.growthAmount;
        this.combGrowth = data.extraGrowth;
        this.noAi = chicken.isNoAi();
        this.sleeping = data.sleeping;
        this.brooding = data.isBrooding();
        this.preening = chicken.preening;
        this.grazing = chicken.isGrazing();
        this.peckingSeeds = chicken.isPeckingSeeds();
        this.dustBathing = chicken.isDustBathing();
        this.crowTick = chicken.crowTick;

        ChickenPhenotype c = this.phenotype;
        float bodyRestY = 2.0F + c.bodyY;
        setMeasurement(CommonMeasurement.HEIGHT, c.height);
        setMeasurement(CommonMeasurement.LEG_LENGTH, shankLength());
        setMeasurement(CommonMeasurement.SIT_DROP, (GROUND_Y - c.height) - bodyRestY);
        setMeasurement(ChickenMeasurement.BODY_ANGLE, c.bodyAngle);
        setMeasurement(ChickenMeasurement.NECK_ANGLE, c.neckAngle);
        setMeasurement(ChickenMeasurement.WING_ANGLE, c.wingAngle);
        setMeasurement(ChickenMeasurement.TAIL_ANGLE, c.tailAngle);
        setMeasurement(CommonMeasurement.GROWTH, this.growth);
    }

    public boolean isCrowing() {
        return this.crowTick > 0;
    }

    public boolean hasTail() {
        return !this.phenotype.rumpless && !this.phenotype.isScaleless;
    }

    public float shankLength() {
        return (GROUND_Y - 2.0F) - this.phenotype.height;
    }

    public float femurLength() {
        return Math.max(1.5F, shankLength() * 0.5F);
    }

    public float broodDrop() {
        return measurement(CommonMeasurement.SIT_DROP) - 2.0F;
    }

    public float legFold() {
        return Math.max(this.leftLeg.fold, this.rightLeg.fold);
    }

    public void mouth(Pose pose, float openness) {
        pose.rotateX(BEAK, -0.08F * openness);
        pose.rotateX(JAW, 0.4F * openness);
    }

    public void droopTail(Pose pose, float amount) {
        float towardsDown = 1.0F - this.phenotype.tailAngle;
        pose.rotateX(TAIL_BASE, -0.7F * towardsDown * amount);
        pose.moveZ(TAIL_BASE, 3.5F * towardsDown * amount);
    }

    @Override
    public void buildRestPose(Pose rest) {
        ChickenPhenotype c = this.phenotype;

        rest.moveYTo(ROOT, c.height);

        rest.rotateXTo(BODY, c.bodyAngle);
        rest.moveYTo(BODY, 2.0F + c.bodyY);
        rest.moveZTo(BODY, c.bodyZ);

        float bodyLean = -c.bodyAngle / 1.5F;
        rest.moveTo(NECK, 0.0F, -2.5F, -3.5F);
        rest.rotateTo(NECK, HALF_PI * bodyLean * c.neckAngle, 0.0F, 0.0F);
        rest.rotateTo(HEAD, HALF_PI * bodyLean * Math.max(0.0F, 1.0F - c.neckAngle), 0.0F, 0.0F);
        rest.moveZTo(HEAD, headZFor(c.bodyAngle));
        rest.rotateTo(BEAK, 0.08F, 0.0F, 0.0F);
        rest.rotateTo(JAW, 0.0F, 0.0F, 0.0F);

        rest.rotateTo(TAIL_BASE, -0.8F - (c.tailAngle * 0.7F), 0.0F, 0.0F);
        rest.moveZTo(TAIL_BASE, 1.0F + (c.tailAngle * 3.5F));
        rest.rotateTo(TAIL_MID, 0.5F - (c.tailAngle * 0.6F), 0.0F, 0.0F);
        rest.moveYTo(TAIL_MID, 2.0F - (c.tailAngle * 2.5F));
        rest.moveZTo(TAIL_MID, this.female || this.growth != 1.0F ? 2.0F : 1.5F);
        rest.rotateTo(TAIL, (0.6F - (c.tailAngle * 0.8F)) + (1.0F - c.tailPinch), 0.0F, 0.0F);
        rest.moveYTo(TAIL, -(4.0F + c.tailAngle));
        rest.moveZTo(TAIL, 1.5F);

        float wingZ = -3.0F - (0.95F * (c.bodyAngle + (c.wingAngle * c.wingAngle)));
        rest.moveYTo(WING_LEFT, c.wingPlacement).moveZTo(WING_LEFT, wingZ).rotateTo(WING_LEFT, c.wingAngle, 0.0F, 0.0F);
        rest.moveYTo(WING_RIGHT, c.wingPlacement).moveZTo(WING_RIGHT, wingZ).rotateTo(WING_RIGHT, c.wingAngle, 0.0F, 0.0F);

        rest.moveYTo(FOOT_LEFT, shankLength());
        rest.moveYTo(FOOT_RIGHT, shankLength());
        rest.moveYTo(LEG_FEATHERS_LEFT, 17.5F - c.height);
        rest.moveYTo(LEG_FEATHERS_RIGHT, 17.5F - c.height);

        if (c.ear != EarType.NONE) {
            rest.moveZTo(EARS, c.earSize == 13 && c.ear == EarType.ROUND ? 0.2F : 0.0F);
        }

        buildRestComb(rest, c);
    }

    private float headZFor(float bodyPitch) {
        float neckAngle = this.phenotype.neckAngle;
        return 0.3F + (bodyPitch < 0.0F ? ((bodyPitch * (1.0F - neckAngle)) / HALF_PI) * 1.1F : 0.0F);
    }

    private void buildRestComb(Pose rest, ChickenPhenotype c) {
        rest.moveTo(COMB_BASE, 0.0F, -2.0F, -2.5F).rotateTo(COMB_BASE, 0.0F, 0.0F, 0.0F);
        rest.moveTo(COMB, 0.0F, 0.0F, 0.0F).rotateTo(COMB, 0.0F, 0.0F, 0.0F);
        rest.rotateTo(CREST, 0.0F, 0.0F, 0.0F);

        if (!c.isCombed()) {
            return;
        }

        int size = c.combSize;
        if (c.duplex) {
            switch (c.comb) {
                case SINGLE -> rest.rotateTo(COMB, size * degToRad(1.8F), size * degToRad(-1.8F), HALF_PI * -(0.5F - (0.075F * size)));
                case ROSE_ONE, ROSE_TWO -> rest.rotateTo(COMB, 0.0F, size * degToRad(-1.8F), degToRad(-22.5F));
                case WALNUT -> rest.rotateTo(COMB, 0.0F, 0.0F, 0.0F);
                default -> rest.rotateTo(COMB, 0.0F, 0.0F, degToRad(-11.25F));
            }
        } else if (c.combFlop != 0.0F) {
            float flop = c.combFlop * this.combGrowth;
            float lift = flop > 0.0F ? -0.5F : 0.5F;
            Comb type = c.comb;
            switch (type) {
                case WALNUT, PEA -> {
                    flop *= 0.375F;
                    rest.rotateZTo(COMB, flop * 0.9F);
                    rest.moveXTo(COMB, switch (size) {
                        case 1, 2 -> flop * 0.5F;
                        case 3 -> flop * 0.75F;
                        default -> flop;
                    });
                }
                case ROSE_ONE, ROSE_TWO -> {
                    flop *= 0.375F;
                    rest.rotateZTo(COMB, flop * 1.8F * (type == Comb.ROSE_ONE ? 0.8F : 0.65F));
                    rest.moveXTo(COMB, flop * 0.5F);
                    rest.rotateZTo(COMB_BASE, flop * 1.8F * 0.35F);
                    rest.moveYTo(COMB_BASE, -2.0F + (flop * -0.25F));
                    rest.moveXTo(COMB_BASE, flop);
                    if (type == Comb.ROSE_TWO && size > 0) {
                        rest.moveYTo(COMB, flop);
                    }
                }
                case SINGLE -> {
                    flop *= 0.75F;
                    rest.rotateZTo(COMB, flop * (1.8F + (0.15F * size)));
                    rest.moveXTo(COMB, flop * 0.5F);
                    rest.moveYTo(COMB, flop * lift * 0.2F);
                }
                default -> {
                    flop *= 0.75F;
                    rest.rotateZTo(COMB, flop * 1.8F);
                    rest.moveXTo(COMB, flop * 0.5F);
                    rest.moveYTo(COMB, flop * lift * 0.2F);
                }
            }
        }

        if (c.crestType != Crested.NONE) {
            rest.rotateXTo(COMB, rest.xRot(COMB) + 0.785F);
            rest.rotateXTo(CREST, -rest.xRot(COMB) * 0.5F);
        }
    }

    @Override
    public void fitLegsToGround(Pose pose, Pose rest, AnimalStatus status) {
        float bodyPitch = pose.xRot(BODY);
        pose.set(BODY, Motion.MOVE_Z, pose.z(BODY) + (bodyPitch - rest.xRot(BODY)));
        pose.set(HEAD, Motion.MOVE_Z, headZFor(bodyPitch) + (pose.z(HEAD) - rest.z(HEAD)));

        pose.set(NECK_INNER, Motion.ROTATE_Y, pose.xRot(NECK) < 0.0F ? -pose.yRot(NECK) : 0.0F);

        pose.rotateTo(COMB_DUPLEX, pose.xRot(COMB), -pose.yRot(COMB), -pose.zRot(COMB));
        pose.set(TAIL_NUB, Motion.MOVE_Y, (pose.z(TAIL_BASE) - 1.0F) * 0.4F);

        solveLeg(pose, rest, LEG_LEFT, FOOT_LEFT, THIGH_LEFT, FOOT_TARGET_LEFT, -1.5F, this.leftLeg);
        solveLeg(pose, rest, LEG_RIGHT, FOOT_RIGHT, THIGH_RIGHT, FOOT_TARGET_RIGHT, 1.5F, this.rightLeg);
    }

    private void solveLeg(Pose pose, Pose rest, Joint leg, Joint foot, Joint thigh, Joint target, float sideX, TwoBoneIK.Result result) {
        float shank = shankLength();
        float femur = femurLength();
        float bodyDrop = pose.y(BODY) - rest.y(BODY);

        float hipY = rest.y(leg) - femur + bodyDrop;
        float hipZ = rest.z(leg);
        float targetY = rest.y(leg) + shank + pose.y(target);
        float targetZ = rest.z(leg) + pose.z(target);

        TwoBoneIK.solve(hipY, hipZ, targetY, targetZ, femur, shank, TwoBoneIK.Bend.KNEE_BACKWARD, result);

        float legOffset = pose.xRot(leg) - rest.xRot(leg);
        pose.set(leg, Motion.MOVE_Y, result.kneeY);
        pose.set(leg, Motion.MOVE_Z, result.kneeZ);
        pose.set(leg, Motion.ROTATE_X, rest.xRot(leg) + result.lowerAngle + legOffset);

        float thighOffset = pose.xRot(thigh) - rest.xRot(thigh);
        pose.set(thigh, Motion.ROTATE_X, rest.xRot(thigh) + (result.upperAngle * 0.6F) + (result.lowerAngle * 0.4F) + thighOffset);
        pose.set(thigh, Motion.MOVE_Y, rest.y(thigh) - Math.max(0.0F, bodyDrop) * 0.25F + (pose.y(thigh) - rest.y(thigh)));

        float footOffset = pose.xRot(foot) - rest.xRot(foot);
        pose.set(foot, Motion.ROTATE_X, rest.xRot(foot) - result.lowerAngle - legOffset + pose.xRot(target) + footOffset);

        markDebugPoint(ROOT, sideX, targetY, targetZ);
        markDebugPoint(ROOT, sideX, hipY, hipZ);
    }

    @Override
    public List<String> debugInfoLines() {
        ChickenPhenotype c = this.phenotype;
        String legs = c.creeper ? (c.hasLongLegs() ? "short (creeper, long)" : "stubby (creeper)") : (c.hasLongLegs() ? "long" : "medium");
        return List.of(
                String.format("legs %s  shank %.1f  femur %.1f  fold L%.2f R%.2f", legs, shankLength(), femurLength(), this.leftLeg.fold, this.rightLeg.fold),
                String.format("comb %s size %d flop %.2f duplex %s crest %s", c.comb, c.combSize, c.combFlop, c.duplex, c.crestType),
                String.format("tail %s angle %.2f pinch %.2f  growth %.2f comb growth %.2f", hasTail() ? "yes" : "no", c.tailAngle, c.tailPinch, this.growth, this.combGrowth),
                String.format("flags sleeping %s brooding %s preening %s grazing %s dustBathing %s crowTick %d", this.sleeping, this.brooding, this.preening, this.grazing, this.dustBathing, this.crowTick));
    }
}
