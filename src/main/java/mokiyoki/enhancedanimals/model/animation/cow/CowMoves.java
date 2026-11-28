package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static net.minecraft.util.Mth.HALF_PI;
import static mokiyoki.enhancedanimals.model.animation.cow.CowJoint.*;

public class CowMoves {
    public static final float FLY_SHAKE_SECONDS = 2.4F;
    private static final float HEAD_SHAKES_PER_SECOND = 3.5F;
    private static final float BODY_SHAKES_PER_SECOND = 5.0F;
    private static final float TAIL_SWISHES_PER_SECOND = 2.0F;
    private static final float BODY_ROLL_DEPTH = 6.0F;

    public static void lookAround(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float pitch = status.headPitch();
        float yaw = status.headYaw();
        float neckX = Math.min((pitch * 0.65F) - 0.2F, 0.0F);
        float neckY = yaw * 0.65F;
        float headY = Mth.clamp(yaw - neckY, -HALF_PI * 0.75F, HALF_PI * 0.75F);

        pose.rotateXTo(NECK, neckX).rotateYTo(NECK, neckY);
        pose.rotateXTo(HEAD, (pitch - neckX) + HALF_PI * 0.2F).rotateYTo(HEAD, headY);
        pose.rotateYTo(HUMP, (neckY + headY) * 0.5F);
    }

    public static void walkTail(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float sway = Mth.cos(status.walkPhase()) * status.walkAmount();
        pose.rotateZ(TAIL_BASE, HALF_PI * 0.3F * sway);
        pose.rotateZ(TAIL_MID, HALF_PI * 0.2F * sway);
        pose.rotateZ(TAIL, HALF_PI * 0.1F * sway);
        pose.rotateZ(TAIL_TIP, HALF_PI * 0.2F * sway);
    }

    public static void gallopTail(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float sway = Mth.cos(status.walkPhase()) * Math.min(1.0F, status.limbSwingAmount());
        pose.rotateX(TAIL_BASE, 0.6F);
        pose.rotateZ(TAIL_BASE, HALF_PI * 0.1F * sway);
        pose.rotateZ(TAIL_MID, HALF_PI * 0.15F * sway);
        pose.rotateZ(TAIL, HALF_PI * 0.15F * sway);
        pose.rotateZ(TAIL_TIP, HALF_PI * 0.2F * sway);
    }

    public static void graze(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float down = play.ramp(2.0F, 0.8F);
        boolean chewing = play.seconds() > 2.8F;
        boolean bite = Mth.cos(play.seconds() * 10.0F) > 0.0F;

        float neckX = !chewing || bite ? HALF_PI * 0.55F : HALF_PI * 0.5F;
        float headX = !chewing ? HALF_PI * 0.1F : bite ? HALF_PI * 0.2F : HALF_PI * 0.5F;
        float jawX = !chewing ? -HALF_PI * 0.1F : bite ? -HALF_PI * 0.2F : -HALF_PI * 0.05F;

        pose.rotateYTo(NECK, 0.0F).rotateYTo(HEAD, 0.0F).rotateYTo(HUMP, 0.0F);
        pose.lerpTowards(NECK, Motion.ROTATE_X, neckX, down);
        pose.lerpTowards(HEAD, Motion.ROTATE_X, headX, down);
        pose.lerpTowards(JAW, Motion.ROTATE_X, jawX, down);
    }

    public static void twitchEar(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float flick = Mth.cos(play.seconds() * 16.0F) > 0.0F ? -1.0F : 0.5F;
        if (play.chosenSide() > 0) {
            pose.rotateX(EAR_LEFT, HALF_PI * 0.5F * flick);
            pose.rotateY(EAR_LEFT, HALF_PI * 0.25F * flick);
            pose.takeOverRotation(EAR_RIGHT);
        } else {
            pose.rotateX(EAR_RIGHT, HALF_PI * 0.5F * flick);
            pose.rotateY(EAR_RIGHT, -HALF_PI * 0.25F * flick);
            pose.takeOverRotation(EAR_LEFT);
        }
    }

    public static void shakeOffFlies(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float seconds = play.seconds();
        float side = play.chosenSide();
        float strength = play.between(0.85F, 1.15F);

        float dip = play.window(0.0F, 0.35F, 1.8F, 0.5F);
        pose.rotateX(NECK, 0.22F * dip);
        pose.rotateX(HEAD, 0.12F * dip);

        float headShake = play.window(0.25F, 0.15F, 1.4F, 0.4F) * strength;
        float headPhase = Mth.TWO_PI * HEAD_SHAKES_PER_SECOND * (seconds - 0.25F);
        pose.rotateZ(NECK, side * 0.12F * headShake * Mth.sin(headPhase + 0.5F));
        pose.rotateZ(HEAD, side * 0.5F * headShake * Mth.sin(headPhase));
        pose.rotateY(HEAD, side * 0.14F * headShake * Mth.sin(headPhase - 0.6F));

        float earsLagging = 1.15F * Mth.sin(headPhase - 1.0F) - Mth.sin(headPhase);
        float earSwing = side * 0.5F * headShake * earsLagging;
        float earFlap = 0.25F * headShake * Mth.sin(2.0F * headPhase - 1.2F);
        float earFlick = 0.2F * headShake * Mth.sin(2.0F * headPhase - 0.4F);
        pose.rotateZ(EAR_LEFT, earSwing + earFlap).rotateX(EAR_LEFT, earFlick);
        pose.rotateZ(EAR_RIGHT, earSwing - earFlap).rotateX(EAR_RIGHT, earFlick);

        float bodyShake = play.window(0.95F, 0.12F, 1.95F, 0.5F) * strength;
        float bodyPhase = Mth.TWO_PI * BODY_SHAKES_PER_SECOND * (seconds - 0.95F);
        float roll = side * 0.07F * bodyShake * Mth.sin(bodyPhase);
        pose.rotateZ(BODY, roll);
        pose.moveX(BODY, BODY_ROLL_DEPTH * Mth.sin(roll));
        pose.rotateZ(NECK, -roll * 0.6F);
        pose.rotateZ(HUMP, side * 0.05F * bodyShake * Mth.sin(bodyPhase + 0.7F));
        pose.rotateY(BODY, side * 0.025F * bodyShake * Mth.sin(bodyPhase - 1.2F));

        float tailSwish = play.window(1.4F, 0.15F, 2.4F, 0.5F);
        float tailPhase = Mth.TWO_PI * TAIL_SWISHES_PER_SECOND * (seconds - 1.4F);
        pose.rotateZ(TAIL_BASE, side * 0.35F * tailSwish * Mth.sin(tailPhase));
        pose.rotateZ(TAIL_MID, side * 0.45F * tailSwish * Mth.sin(tailPhase - 0.6F));
        pose.rotateZ(TAIL, side * 0.5F * tailSwish * Mth.sin(tailPhase - 1.2F));
        pose.rotateZ(TAIL_TIP, side * 0.6F * tailSwish * Mth.sin(tailPhase - 1.8F));
    }

    public static void restHead(CowRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        int side = play.chosenSide();
        pose.rotateTo(NECK, 0.6F, side * 0.75F, side * 0.1F);
        pose.rotateTo(HEAD, 0.3F, side * 0.5F, side * 0.3F);
        pose.rotateYTo(HUMP, 0.0F);
    }
}
