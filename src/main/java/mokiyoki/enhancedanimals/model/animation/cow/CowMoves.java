package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.AnimationFrame;
import mokiyoki.enhancedanimals.model.animation.Channel;
import mokiyoki.enhancedanimals.model.animation.Playback;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.cow.CowJoint.*;

public final class CowMoves {
    private static final float HALF_PI = Mth.HALF_PI;

    private CowMoves() {
    }

    public static void lookAround(CowRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float pitch = frame.headPitch();
        float yaw = frame.headYaw();
        float neckX = Math.min((pitch * 0.65F) - 0.2F, 0.0F);
        float neckY = yaw * 0.65F;
        float headY = Mth.clamp(yaw - neckY, -HALF_PI * 0.75F, HALF_PI * 0.75F);

        pose.rotateXTo(NECK, neckX).rotateYTo(NECK, neckY);
        pose.rotateXTo(HEAD, (pitch - neckX) + HALF_PI * 0.2F).rotateYTo(HEAD, headY);
        pose.rotateYTo(HUMP, (neckY + headY) * 0.5F);
    }

    public static void walkTail(CowRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float sway = Mth.cos(frame.limbSwing() * 0.6662F) * Math.min(1.0F, frame.limbSwingAmount());
        pose.rotateZ(TAIL_BASE, HALF_PI * 0.3F * sway);
        pose.rotateZ(TAIL_MID, HALF_PI * 0.2F * sway);
        pose.rotateZ(TAIL, HALF_PI * 0.1F * sway);
        pose.rotateZ(TAIL_TIP, HALF_PI * 0.2F * sway);
    }

    public static void graze(CowRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float down = play.ramp(2.0F, 0.8F);
        boolean chewing = play.seconds() > 2.8F;
        boolean bite = Mth.cos(play.seconds() * 10.0F) > 0.0F;

        float neckX = !chewing || bite ? HALF_PI * 0.55F : HALF_PI * 0.5F;
        float headX = !chewing ? HALF_PI * 0.1F : bite ? HALF_PI * 0.2F : HALF_PI * 0.5F;
        float jawX = !chewing ? -HALF_PI * 0.1F : bite ? -HALF_PI * 0.2F : -HALF_PI * 0.05F;

        pose.rotateYTo(NECK, 0.0F).rotateYTo(HEAD, 0.0F).rotateYTo(HUMP, 0.0F);
        pose.towards(NECK, Channel.X_ROT, neckX, down);
        pose.towards(HEAD, Channel.X_ROT, headX, down);
        pose.towards(JAW, Channel.X_ROT, jawX, down);
    }

    public static void twitchEar(CowRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float flick = Mth.cos(play.seconds() * 16.0F) > 0.0F ? -1.0F : 0.5F;
        if (play.side() > 0) {
            pose.rotateX(EAR_LEFT, HALF_PI * 0.5F * flick);
            pose.rotateY(EAR_LEFT, HALF_PI * 0.25F * flick);
            pose.holdRotation(EAR_RIGHT);
        } else {
            pose.rotateX(EAR_RIGHT, HALF_PI * 0.5F * flick);
            pose.rotateY(EAR_RIGHT, -HALF_PI * 0.25F * flick);
            pose.holdRotation(EAR_LEFT);
        }
    }

    public static void restHead(CowRig rig, AnimationFrame frame, Playback play, Pose pose) {
        int side = play.side();
        pose.rotateTo(NECK, 0.6F, side * 0.75F, side * 0.1F);
        pose.rotateTo(HEAD, 0.3F, side * 0.5F, side * 0.3F);
        pose.rotateYTo(HUMP, 0.0F);
    }
}
