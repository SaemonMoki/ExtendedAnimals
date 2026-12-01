package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

//shuffles the feet sideways when the animal spins on the spot. front feet step one way and back feet the other,
public class QuadrupedTurn<R extends AnimalRig> implements Move<R> {
    //same step order as the walk
    private static final float FRONT_LEFT = 0.25F;
    private static final float FRONT_RIGHT = 0.75F;
    private static final float BACK_LEFT = 0.0F;
    private static final float BACK_RIGHT = 0.5F;

    private final Joint frontLeftFoot;
    private final Joint frontRightFoot;
    private final Joint backLeftFoot;
    private final Joint backRightFoot;
    //sideStep and lift are a fraction of the leg length
    private float sideStep = 0.22F;
    private float lift = 0.2F;
    //how many steps each foot takes to turn a quarter of the way round
    private float stepsPerQuarterTurn = 1.25F;
    //how fast it has to be turning (radians a second because minecraft loooooves radians...) before the steps are full size
    private float fullStepsAt = 1.5F;

    private QuadrupedTurn(Joint frontLeftFoot, Joint frontRightFoot, Joint backLeftFoot, Joint backRightFoot) {
        this.frontLeftFoot = frontLeftFoot;
        this.frontRightFoot = frontRightFoot;
        this.backLeftFoot = backLeftFoot;
        this.backRightFoot = backRightFoot;
    }

    public static <R extends AnimalRig> QuadrupedTurn<R> create(Joint frontLeftFoot, Joint frontRightFoot, Joint backLeftFoot, Joint backRightFoot) {
        return new QuadrupedTurn<>(frontLeftFoot, frontRightFoot, backLeftFoot, backRightFoot);
    }

    public QuadrupedTurn<R> sideStep(float sideStep) {
        this.sideStep = sideStep;
        return this;
    }

    public QuadrupedTurn<R> lift(float lift) {
        this.lift = lift;
        return this;
    }

    public QuadrupedTurn<R> stepsPerQuarterTurn(float stepsPerQuarterTurn) {
        this.stepsPerQuarterTurn = stepsPerQuarterTurn;
        return this;
    }

    public QuadrupedTurn<R> fullStepsAt(float fullStepsAt) {
        this.fullStepsAt = fullStepsAt;
        return this;
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        //once it's walking the walk does the feet, so this backs off
        float notWalking = 1.0F - Math.min(1.0F, status.limbSwingAmount() / 0.3F);
        float amount = Math.min(1.0F, Math.abs(status.turnSpeed()) / this.fullStepsAt) * notWalking;
        float leg = body.measurement(CommonMeasurement.LEG_LENGTH);
        //goes backwards when turning the other way, which flips which way the lifted foot travels
        float phase = AnimMath.cycles(status.turned() / Mth.HALF_PI * this.stepsPerQuarterTurn);

        step(pose, this.frontLeftFoot, phase + AnimMath.cycles(FRONT_LEFT), 1.0F, leg, amount);
        step(pose, this.frontRightFoot, phase + AnimMath.cycles(FRONT_RIGHT), 1.0F, leg, amount);
        step(pose, this.backLeftFoot, phase + AnimMath.cycles(BACK_LEFT), -1.0F, leg, amount);
        step(pose, this.backRightFoot, phase + AnimMath.cycles(BACK_RIGHT), -1.0F, leg, amount);
    }

    //same circle as the walk but side to side, foot only comes up while it's swinging over
    private void step(Pose pose, Joint footTarget, float phase, float side, float leg, float amount) {
        Steps.step(pose, footTarget, Motion.MOVE_X, phase, side * this.sideStep * leg, this.lift * leg, amount);
    }
}
