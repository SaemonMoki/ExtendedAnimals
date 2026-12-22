package mokiyoki.enhancedanimals.model.animation.llama;

import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.llama.LlamaJoint.*;

public class LlamaMoves {
    private static final float HP = Mth.HALF_PI;

    public static void lookAround(LlamaRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float pitch = status.headPitch();
        float yaw = status.headYaw();
        float headX = Math.min(pitch * 0.85F, 0.0F);
        float neckY = yaw * 0.5F;
        float headY = Mth.clamp(yaw - neckY, -HP * 0.75F, HP * 0.75F);

        pose.rotateXTo(NECK, pitch - headX).rotateYTo(NECK, neckY);
        pose.rotateXTo(HEAD, headX).rotateYTo(HEAD, headY);
    }

    public static void graze(LlamaRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        Pose rest = pose.rest();
        float down = play.ramp(2.0F, 0.8F);
        float reach = play.ramp(2.4F, 0.6F);
        boolean chewing = play.seconds() > 2.8F;
        boolean bite = Mth.cos(play.seconds() * 10.0F) > 0.0F;

        float neckX = !chewing || bite ? HP * 1.55F : HP * 1.5F;
        float headX = !chewing ? -HP * 0.5F : bite ? -HP : -HP * 0.75F;

        pose.rotateYTo(NECK, 0.0F).rotateYTo(HEAD, 0.0F);
        pose.lerpTowards(NECK, Motion.ROTATE_X, neckX, down);
        pose.lerpTowards(HEAD, Motion.ROTATE_X, headX, down);
        pose.lerpTowards(NECK, Motion.MOVE_Y, rest.y(NECK) + 4.0F, reach);
        pose.lerpTowards(HEAD, Motion.MOVE_Y, rest.y(HEAD) - 2.0F, reach);
        pose.lerpTowards(HEAD, Motion.MOVE_Z, rest.z(HEAD) - 3.0F, reach);
    }

    public static void twitchEar(LlamaRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float flick = Mth.cos(play.seconds() * 16.0F) > 0.0F ? 1.0F : 0.5F;
        int side = play.chosenSide();
        Joint ear = play.pickSide(EAR_LEFT, EAR_RIGHT);
        pose.rotateZ(ear, -side * HP * 0.5F * flick);
        pose.rotateY(ear, side * HP * 0.5F * flick);
        pose.takeOverRotation(play.pickSide(EAR_RIGHT, EAR_LEFT));
    }

    public static void restHead(LlamaRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        Pose rest = pose.rest();
        float lower = play.ramp(1.5F, 1.5F);
        pose.lerpTowards(NECK, Motion.ROTATE_Y, 0.0F, lower);
        pose.lerpTowards(HEAD, Motion.ROTATE_Y, 0.0F, lower);
        pose.lerpTowards(NECK, Motion.ROTATE_X, HP * 1.35F, lower);
        pose.lerpTowards(HEAD, Motion.ROTATE_X, -HP * 1.35F, lower);
        pose.lerpTowards(NECK, Motion.MOVE_Y, rest.y(NECK) + 3.0F, lower);
        pose.lerpTowards(HEAD, Motion.MOVE_Y, rest.y(HEAD) - 5.0F, lower);
        pose.lerpTowards(HEAD, Motion.MOVE_Z, rest.z(HEAD), lower);
    }
}
