package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimationFrame;
import mokiyoki.enhancedanimals.model.animation.Channel;
import mokiyoki.enhancedanimals.model.animation.Playback;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenJoint.*;

public final class ChickenMoves {
    private static final float HALF_PI = Mth.HALF_PI;

    private ChickenMoves() {
    }

    public static void lookAround(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float bodyLean = -rig.phenotype.bodyAngle / 1.5F;
        float neckAngle = rig.phenotype.neckAngle;
        float neckShare = Math.max(0.0F, 1.0F - neckAngle);

        if (play.alternate(3.0F, 18.0F, 0.5F, 3.0F)) {
            float pitch = frame.headPitch() * 0.5F;
            float yaw = frame.headYaw() * 0.5F;
            float neckX = (neckAngle * pitch) + (HALF_PI * bodyLean * neckAngle);
            float headX = (pitch + (pitch * neckShare)) + (HALF_PI * bodyLean * neckShare);
            float neckTilt = neckX / HALF_PI;
            float headTilt = headX / HALF_PI;
            pose.rotateTo(NECK, neckX, yaw * (1.0F - neckTilt), yaw * neckTilt);
            pose.rotateTo(HEAD, headX, yaw * (1.0F - headTilt), yaw * headTilt * headTilt);
        } else {
            float pitch = frame.headPitch();
            float yaw = frame.headYaw();
            float neckX = (-neckAngle * pitch) + (HALF_PI * bodyLean * neckAngle);
            float neckTilt = neckX / HALF_PI;
            float neckYaw = yaw * (1.0F - neckTilt);
            float eyeTurn = Math.abs(neckYaw / HALF_PI) - HALF_PI;
            pose.rotateTo(NECK, neckX, neckYaw, yaw * neckTilt);
            pose.rotateTo(HEAD, -neckX, pose.rest().yRot(HEAD), (yaw > 0.0F ? 0.5F : -0.5F) * eyeTurn);
        }
    }

    public static void droopTail(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
        rig.droopTail(pose, 1.0F);
    }

    public static void tailWiggle(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float wag = play.side() * Mth.cos(play.seconds() * 20.0F) * play.envelope(0.2F, 0.3F);
        rig.droopTail(pose, 1.0F);
        pose.rotateZ(TAIL_BASE, HALF_PI * 0.2F * wag);
        pose.rotateY(TAIL_BASE, HALF_PI * 0.6F * wag);
    }

    public static void brood(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
        pose.moveY(BODY, rig.broodDrop());
        pose.rotateXTo(BODY, 0.0F);

        float shuffleFor = play.between(1.0F, 3.0F);
        float settled = play.ramp(shuffleFor, 0.5F);
        float shuffle = Mth.sin(play.seconds() * 22.0F) * (1.0F - settled);

        pose.moveX(BODY, shuffle * 0.5F);
        pose.moveX(NECK, shuffle * -0.25F);
        pose.moveX(HEAD, shuffle * -0.25F);

        float flutter = (Mth.sin(play.seconds() * 20.0F) + 0.8F) * 1.3F;
        float open = AnimMath.lerp(flutter, 1.0F, settled);
        pose.rotateTo(WING_LEFT, open * 0.5F, 0.0F, -open);
        pose.rotateTo(WING_RIGHT, open * 0.5F, 0.0F, open);
    }

    public static void sleepHead(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float turn = play.ramp(0.0F, 1.5F);
        float tuck = play.ramp(0.8F, 1.2F);

        pose.towards(NECK, Channel.Y_ROT, play.side() * HALF_PI * 1.85F, turn);
        pose.towards(NECK, Channel.Y, -6.01F, turn);
        pose.towards(NECK, Channel.X_ROT, HALF_PI, tuck);
        pose.towards(NECK, Channel.Z, -3.75F, tuck);
        pose.hold(HEAD);
        rig.droopTail(pose, 1.0F);
    }

    public static void graze(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
        float t = play.seconds();
        float pecking = play.ramp(2.3F, 0.4F);
        float scratching = 1.0F - pecking;

        pose.rotateYTo(NECK, 0.0F).rotateZTo(NECK, 0.0F);
        pose.rotateYTo(HEAD, 0.0F).rotateZTo(HEAD, 0.0F);

        if (scratching > 0.0F) {
            pose.towards(BODY, Channel.X_ROT, 0.0F, scratching);
            pose.towards(BODY, Channel.Y, 2.0F, scratching);
            pose.towards(NECK, Channel.X_ROT, 0.0F, scratching);

            float kick = Mth.sin(t * 10.0F) * scratching;
            float shank = rig.shankLength();
            float left = Math.max(0.0F, kick);
            float right = Math.max(0.0F, -kick);
            pose.move(FOOT_TARGET_LEFT, 0.0F, -shank * 0.35F * left, shank * 0.8F * left);
            pose.move(FOOT_TARGET_RIGHT, 0.0F, -shank * 0.35F * right, shank * 0.8F * right);
        }

        if (pecking > 0.0F) {
            float peck = t - 2.5F;
            float neckX = HALF_PI * (0.975F - 0.175F * Mth.cos(peck * 15.0F));
            pose.towards(BODY, Channel.X_ROT, 0.5F, pecking);
            pose.towards(NECK, Channel.Y, -4.5F, pecking);
            pose.towards(NECK, Channel.X_ROT, neckX, pecking);
            pose.towards(HEAD, Channel.X_ROT, -(neckX - 1.0F), pecking);
        }
    }

    public static void preen(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
        int side = play.side();
        float turn = play.ramp(0.0F, 0.6F);
        float bend = play.ramp(0.35F, 0.5F);
        float busy = play.ramp(0.8F, 0.2F);
        float swing = 0.5F - 0.5F * Mth.cos(play.seconds() * 15.0F);
        float nibble = 0.25F * HALF_PI * 0.5F * (1.0F - Mth.cos(play.seconds() * 10.0F * Mth.PI));

        Spot spot = Spot.values()[play.pick(rig.hasTail() ? 4 : 3)];
        switch (spot) {
            case BELLY -> {
                pose.towards(NECK, Channel.Y, -4.5F, turn);
                pose.towards(NECK, Channel.Z, -2.75F, turn);
                pose.towards(NECK, Channel.Y_ROT, 0.0F, turn);
                pose.towards(NECK, Channel.X_ROT, HALF_PI * 1.7F, bend);
                pose.towards(HEAD, Channel.X_ROT, 0.3F, bend);
                pose.rotateYTo(HEAD, HALF_PI * AnimMath.lerp(0.15F, -0.15F, swing) * busy);
            }
            case WING -> {
                pose.towards(NECK, Channel.Y, -4.01F, turn);
                pose.towards(NECK, Channel.Y_ROT, side * HALF_PI * 1.4F, turn);
                pose.towards(NECK, Channel.X_ROT, HALF_PI * 0.6F, bend);
                pose.towards(NECK, Channel.Z, -3.75F, bend);
                pose.towards(HEAD, Channel.X_ROT, HALF_PI * 0.3F, bend);
                if (side > 0) {
                    pose.towards(WING_RIGHT, Channel.Y_ROT, -0.5F, bend);
                } else {
                    pose.towards(WING_LEFT, Channel.Y_ROT, 0.5F, bend);
                }
                pose.rotateYTo(HEAD, side * HALF_PI * AnimMath.lerp(0.3F, 0.4F, swing) * busy);
            }
            case OIL_GLAND -> {
                pose.towards(NECK, Channel.Y, -6.01F, turn);
                pose.towards(NECK, Channel.Y_ROT, side * HALF_PI * 1.75F, turn);
                pose.towards(NECK, Channel.X_ROT, HALF_PI * 0.75F, bend);
                pose.towards(NECK, Channel.Z, -3.75F, bend);
                pose.towards(HEAD, Channel.X_ROT, 0.0F, bend);
                pose.rotateYTo(HEAD, side * HALF_PI * AnimMath.lerp(0.3F, 0.55F, swing) * busy);
            }
            case TAIL -> {
                pose.towards(NECK, Channel.Y, -5.01F, turn);
                pose.towards(NECK, Channel.Y_ROT, side * HALF_PI * 1.75F, turn);
                pose.towards(NECK, Channel.X_ROT, HALF_PI * 0.75F, bend);
                pose.towards(NECK, Channel.Z, -3.75F, bend);
                pose.towards(HEAD, Channel.X_ROT, -HALF_PI * 0.9F, bend);
                pose.towards(TAIL, Channel.Y_ROT, -0.6F * side, bend);
                pose.towards(TAIL_MID, Channel.Z_ROT, -0.4F * side, bend);
                pose.towards(TAIL_BASE, Channel.Y_ROT, -1.0F * side, bend);
                pose.rotateYTo(HEAD, side * HALF_PI * AnimMath.lerp(0.3F, 0.55F, swing) * busy);
            }
        }
        rig.mouth(pose, nibble * busy);
    }

    private enum Spot {
        BELLY,
        WING,
        OIL_GLAND,
        TAIL
    }
}
