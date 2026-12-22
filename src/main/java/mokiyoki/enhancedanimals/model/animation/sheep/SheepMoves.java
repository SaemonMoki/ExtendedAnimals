package mokiyoki.enhancedanimals.model.animation.sheep;

import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.AnimMath.degToRad;
import static mokiyoki.enhancedanimals.model.animation.sheep.SheepJoint.*;

public class SheepMoves {
    private static final float NECK_ANGLE = Mth.HALF_PI * 0.5F;
    private static final float JAW_OPEN = -Mth.HALF_PI * 0.2F;
    private static final float TAIL_WIGGLE_SPEED = 20.0F;

    public static void lookAround(SheepRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float pitch = status.headPitch();
        float yaw = status.headYaw();
        float headX = Math.min(pitch * 0.65F, 0.0F);
        float neckY = yaw * 0.65F;
        float headY = Mth.clamp(yaw - neckY, -Mth.HALF_PI * 0.75F, Mth.HALF_PI * 0.75F);

        pose.rotateXTo(NECK, (pitch - headX) + NECK_ANGLE).rotateYTo(NECK, neckY);
        pose.rotateXTo(HEAD, headX).rotateYTo(HEAD, headY);
    }

    public static void graze(SheepRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float down = play.ramp(2.0F, 0.8F);
        boolean chewing = play.seconds() > 2.8F;
        boolean bite = Mth.cos(play.seconds() * 10.0F) > 0.0F;

        float neckX = !chewing ? Mth.HALF_PI * 1.05F : bite ? Mth.HALF_PI * 1.4F : Mth.HALF_PI * 1.3F;
        float headX = !chewing || bite ? 0.0F : -Mth.HALF_PI * 0.2F;
        float jawX = !chewing || bite ? JAW_OPEN : 0.0F;

        pose.rotateYTo(NECK, 0.0F).rotateYTo(HEAD, 0.0F);
        pose.lerpTowards(NECK, Motion.ROTATE_X, neckX, down);
        pose.lerpTowards(HEAD, Motion.ROTATE_X, headX, down);
        pose.lerpTowards(JAW, Motion.ROTATE_X, jawX, down);
    }

    public static void twitchEar(SheepRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float flick = Mth.cos(play.seconds() * 16.0F) > 0.0F ? -1.0F : 0.5F;
        Joint ear = play.pickSide(EAR_LEFT, EAR_RIGHT);
        pose.rotateX(ear, degToRad(45.0F) * flick);
        pose.rotateY(ear, play.chosenSide() * degToRad(22.5F) * flick);
        pose.takeOverRotation(play.pickSide(EAR_RIGHT, EAR_LEFT));
    }

    public static void walkTail(SheepRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float sway = Mth.cos(status.walkPhase()) * status.walkAmount();
        pose.rotateZ(TAIL_BASE, degToRad(27.0F) * sway);
        pose.rotateZ(TAIL_MID, degToRad(18.0F) * sway);
        pose.rotateZ(TAIL, degToRad(9.0F) * sway);
        pose.rotateZ(TAIL_TIP, degToRad(9.0F) * sway);
    }

    public static void wiggleTail(SheepRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float wiggle = play.chosenSide() * Mth.cos(play.seconds() * TAIL_WIGGLE_SPEED) * (1.0F - body.tailFat());
        pose.rotateZTo(TAIL_BASE, degToRad(63.0F) * wiggle);
        pose.rotateZTo(TAIL_MID, degToRad(45.0F) * wiggle);
        pose.rotateZTo(TAIL, degToRad(27.0F) * wiggle);
        pose.rotateZTo(TAIL_TIP, degToRad(18.0F) * wiggle);
    }

    public static void restHead(SheepRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        int side = play.chosenSide();
        float turn = play.ramp(2.0F, 1.5F);
        pose.lerpTowards(NECK, Motion.ROTATE_X, Mth.PI * 0.55F, turn);
        pose.lerpTowards(NECK, Motion.ROTATE_Y, side * 0.9F, turn);
        pose.lerpTowards(HEAD, Motion.ROTATE_X, 0.0F, turn);
        pose.lerpTowards(HEAD, Motion.ROTATE_Y, side * Mth.HALF_PI * 0.75F, play.ramp(2.8F, 1.2F));
    }
}
