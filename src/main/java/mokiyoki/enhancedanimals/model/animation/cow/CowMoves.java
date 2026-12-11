package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.JointChain;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.AnimMath.degToRad;
import static mokiyoki.enhancedanimals.model.animation.cow.CowJoint.*;

public class CowMoves {
    public static final float FLY_SHAKE_SECONDS = 2.4F;
    private static final float PAT_RUBS_PER_SECOND = 0.9F;
    private static final float PAT_CHEWS_PER_SECOND = 2.5F;
    private static final float PAT_TAIL_SWISHES_PER_SECOND = 0.7F;
    private static final float HEAD_SHAKES_PER_SECOND = 3.5F;
    private static final float BODY_SHAKES_PER_SECOND = 5.0F;
    private static final float TAIL_SWISHES_PER_SECOND = 2.0F;
    private static final float BODY_ROLL_DEPTH = 6.0F;
    private static final float EAR_SPRING_SPEED = 24.0F;
    private static final float EAR_WOBBLE = 0.7F;
    private static final JointChain WHOLE_TAIL = JointChain.of(TAIL_BASE, TAIL_MID, TAIL, TAIL_TIP);

    public static void lookAround(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float pitch = status.headPitch();
        float yaw = status.headYaw();
        float neckX = Math.min((pitch * 0.65F) - 0.2F, 0.0F);
        float neckY = yaw * 0.65F;
        float headY = Mth.clamp(yaw - neckY, -degToRad(67.5F), degToRad(67.5F));

        pose.rotateXTo(NECK, neckX).rotateYTo(NECK, neckY);
        pose.rotateXTo(HEAD, (pitch - neckX) + degToRad(18.0F)).rotateYTo(HEAD, headY);
        pose.rotateYTo(HUMP, (neckY + headY) * 0.5F);
    }

    public static void walkTail(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float sway = Mth.cos(status.walkPhase()) * status.walkAmount();
        pose.rotateZ(TAIL_BASE, degToRad(27.0F) * sway);
        pose.rotateZ(TAIL_MID, degToRad(18.0F) * sway);
        pose.rotateZ(TAIL, degToRad(9.0F) * sway);
        pose.rotateZ(TAIL_TIP, degToRad(18.0F) * sway);
    }

    public static void gallopTail(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float sway = Mth.cos(status.walkPhase()) * Math.min(1.0F, status.limbSwingAmount());
        pose.rotateX(TAIL_BASE, 0.6F);
        pose.rotateZ(TAIL_BASE, degToRad(9.0F) * sway);
        pose.rotateZ(TAIL_MID, degToRad(13.5F) * sway);
        pose.rotateZ(TAIL, degToRad(13.5F) * sway);
        pose.rotateZ(TAIL_TIP, degToRad(18.0F) * sway);
    }

    public static void graze(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float down = play.ramp(2.0F, 0.8F);
        boolean chewing = play.seconds() > 2.8F;
        boolean bite = Mth.cos(play.seconds() * 10.0F) > 0.0F;

        float neckX = !chewing || bite ? degToRad(49.5F) : degToRad(45.0F);
        float headX = !chewing ? degToRad(9.0F) : bite ? degToRad(18.0F) : degToRad(45.0F);
        float jawX = !chewing ? -degToRad(9.0F) : bite ? -degToRad(18.0F) : -degToRad(4.5F);

        pose.rotateYTo(NECK, 0.0F).rotateYTo(HEAD, 0.0F).rotateYTo(HUMP, 0.0F);
        pose.lerpTowards(NECK, Motion.ROTATE_X, neckX, down);
        pose.lerpTowards(HEAD, Motion.ROTATE_X, headX, down);
        pose.lerpTowards(JAW, Motion.ROTATE_X, jawX, down);
    }

    public static void twitchEar(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float flick = Mth.cos(play.seconds() * 16.0F) > 0.0F ? -1.0F : 0.5F;
        Joint ear = play.pickSide(EAR_LEFT, EAR_RIGHT);
        pose.rotateX(ear, degToRad(45.0F) * flick);
        pose.rotateY(ear, play.chosenSide() * degToRad(22.5F) * flick);
        pose.takeOverRotation(play.pickSide(EAR_RIGHT, EAR_LEFT));
    }

    public static void shakeOffFlies(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float side = play.chosenSide();
        float strength = play.between(0.85F, 1.15F);

        float dip = play.window(0.0F, 0.35F, 1.8F, 0.5F);
        pose.rotateX(NECK, 0.22F * dip);
        pose.rotateX(HEAD, 0.12F * dip);

        float headShake = play.window(0.25F, 0.15F, 1.4F, 0.4F) * strength;
        pose.rotateZ(NECK, side * 0.12F * headShake * play.wave(HEAD_SHAKES_PER_SECOND, 0.25F, 0.5F));
        float headRoll = side * 0.5F * headShake * play.wave(HEAD_SHAKES_PER_SECOND, 0.25F);
        pose.rotateZ(HEAD, headRoll);
        pose.rotateY(HEAD, side * 0.14F * headShake * play.wave(HEAD_SHAKES_PER_SECOND, 0.25F, -0.6F));

        //the ears try to follow the head but lag and overshoot, so take the head's roll back off to get how far they swing on it
        float earSwing = play.spring(0, headRoll, EAR_SPRING_SPEED, EAR_WOBBLE) - headRoll;
        float earFlap = 0.25F * headShake * play.wave(HEAD_SHAKES_PER_SECOND * 2.0F, 0.25F, -1.2F);
        float earFlick = 0.2F * headShake * play.wave(HEAD_SHAKES_PER_SECOND * 2.0F, 0.25F, -0.4F);
        pose.addPair(EAR_LEFT, EAR_RIGHT, Motion.ROTATE_Z, earSwing, earFlap);
        pose.rotateX(EAR_LEFT, earFlick).rotateX(EAR_RIGHT, earFlick);

        float bodyShake = play.window(0.95F, 0.12F, 1.95F, 0.5F) * strength;
        float roll = side * 0.07F * bodyShake * play.wave(BODY_SHAKES_PER_SECOND, 0.95F);
        pose.rotateZ(BODY, roll);
        pose.moveX(BODY, BODY_ROLL_DEPTH * Mth.sin(roll));
        pose.rotateZ(NECK, -roll * 0.6F);
        pose.rotateZ(HUMP, side * 0.05F * bodyShake * play.wave(BODY_SHAKES_PER_SECOND, 0.95F, 0.7F));
        pose.rotateY(BODY, side * 0.025F * bodyShake * play.wave(BODY_SHAKES_PER_SECOND, 0.95F, -1.2F));

        float tailSwish = play.window(1.4F, 0.15F, 2.4F, 0.5F);
        WHOLE_TAIL.ripple(pose, Motion.ROTATE_Z, play.wavePhase(TAIL_SWISHES_PER_SECOND, 1.4F), 0.6F, side * tailSwish, 0.35F, 0.45F, 0.5F, 0.6F);
    }

    public static void enjoyPat(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float side = play.chosenSide();
        float strength = play.between(0.85F, 1.15F);

        float lean = play.window(0.25F, 0.5F, 3.1F, 0.7F) * strength;
        pose.rotateX(NECK, -0.18F * lean);
        pose.rotateX(HEAD, -0.32F * lean);

        float tilt = play.window(0.6F, 0.6F, 2.9F, 0.7F) * strength;
        float rub = play.window(0.9F, 0.4F, 2.7F, 0.6F) * strength;
        float headRoll = side * (0.28F * tilt + 0.08F * rub * play.wave(PAT_RUBS_PER_SECOND, 0.9F));
        pose.rotateZ(NECK, side * 0.06F * tilt);
        pose.rotateZ(HEAD, headRoll);
        pose.rotateY(HEAD, side * 0.06F * rub * play.wave(PAT_RUBS_PER_SECOND, 0.9F, AnimMath.cycles(0.25F)));
        pose.rotateX(NECK, 0.05F * rub * play.wave(PAT_RUBS_PER_SECOND, 0.9F, AnimMath.cycles(0.5F)));

        float earRelax = 0.25F * play.window(0.4F, 0.8F, 3.1F, 0.8F);
        float earSwing = play.spring(0, headRoll, 10.0F, 0.5F) - headRoll;
        pose.addPair(EAR_LEFT, EAR_RIGHT, Motion.ROTATE_Z, earSwing, earRelax);

        float nod = play.window(2.8F, 0.25F, 3.3F, 0.3F);
        pose.rotateX(HEAD, 0.1F * nod);

        float chew = play.window(2.3F, 0.2F, 3.3F, 0.3F);
        pose.rotateX(JAW, 0.2F * chew * play.pulse(PAT_CHEWS_PER_SECOND));

        float tailSwish = 0.4F * play.window(0.8F, 0.5F, 3.3F, 0.8F);
        WHOLE_TAIL.ripple(pose, Motion.ROTATE_Z, play.wavePhase(PAT_TAIL_SWISHES_PER_SECOND, 0.8F), 0.6F, side * tailSwish, 0.35F, 0.45F, 0.5F, 0.6F);
    }

    public static void restHead(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        int side = play.chosenSide();
        pose.rotateTo(NECK, 0.6F, side * 0.75F, side * 0.1F);
        pose.rotateTo(HEAD, 0.3F, side * 0.5F, side * 0.3F);
        pose.rotateYTo(HUMP, 0.0F);
    }
}
