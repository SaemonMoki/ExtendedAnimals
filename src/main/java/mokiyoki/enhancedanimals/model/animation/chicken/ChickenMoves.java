package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static net.minecraft.util.Mth.HALF_PI;
import static mokiyoki.enhancedanimals.model.animation.AnimMath.degToRad;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenJoint.*;

public class ChickenMoves {

    public static void lookAround(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float bodyLean = -body.phenotype.bodyAngle / 1.5F;
        float neckAngle = body.phenotype.neckAngle;
        float neckShare = Math.max(0.0F, 1.0F - neckAngle);

        if (play.randomlyOnOff(3.0F, 18.0F, 0.5F, 3.0F)) {
            float pitch = status.headPitch() * 0.5F;
            float yaw = status.headYaw() * 0.5F;
            float neckX = (neckAngle * pitch) + (HALF_PI * bodyLean * neckAngle);
            float headX = (pitch + (pitch * neckShare)) + (HALF_PI * bodyLean * neckShare);
            float neckTilt = neckX / HALF_PI;
            float headTilt = headX / HALF_PI;
            pose.rotateTo(NECK, neckX, yaw * (1.0F - neckTilt), yaw * neckTilt);
            pose.rotateTo(HEAD, headX, yaw * (1.0F - headTilt), yaw * headTilt * headTilt);
        } else {
            float pitch = status.headPitch();
            float yaw = status.headYaw();
            float neckX = (-neckAngle * pitch) + (HALF_PI * bodyLean * neckAngle);
            float neckTilt = neckX / HALF_PI;
            float neckYaw = yaw * (1.0F - neckTilt);
            float eyeTurn = Math.abs(neckYaw / HALF_PI) - HALF_PI;
            pose.rotateTo(NECK, neckX, neckYaw, yaw * neckTilt);
            pose.rotateTo(HEAD, -neckX, pose.rest().yRot(HEAD), (yaw > 0.0F ? 0.5F : -0.5F) * eyeTurn);
        }
    }

    public static void droopTail(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        body.droopTail(pose, 1.0F);
    }

    public static void tailWiggle(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float wag = play.chosenSide() * Mth.cos(play.seconds() * 20.0F) * play.fadeInOut(0.2F, 0.3F);
        body.droopTail(pose, 1.0F);
        pose.rotateZ(TAIL_BASE, degToRad(18.0F) * wag);
        pose.rotateY(TAIL_BASE, degToRad(54.0F) * wag);
    }

    public static void brood(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        pose.moveY(BODY, body.broodDrop());
        pose.rotateXTo(BODY, 0.0F);

        float shuffleFor = play.between(1.0F, 3.0F);
        float settled = play.ramp(shuffleFor, 0.5F);
        float shuffle = Mth.sin(play.seconds() * 22.0F) * (1.0F - settled);

        pose.moveX(BODY, shuffle * 0.5F);
        pose.moveX(NECK, shuffle * -0.25F);
        pose.moveX(HEAD, shuffle * -0.25F);

        float flutter = (Mth.sin(play.seconds() * 20.0F) + 0.8F) * 1.3F;
        float open = AnimMath.lerp(flutter, 1.0F, settled);
        pose.rotateToMirrored(WING_LEFT, WING_RIGHT, open * 0.5F, 0.0F, -open);
    }

    public static void sleepHead(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float turn = play.ramp(0.0F, 1.5F);
        float tuck = play.ramp(0.8F, 1.2F);

        pose.lerpTowards(NECK, Motion.ROTATE_Y, play.chosenSide() * degToRad(166.5F), turn);
        pose.lerpTowards(NECK, Motion.MOVE_Y, -6.01F, turn);
        pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(90.0F), tuck);
        pose.lerpTowards(NECK, Motion.MOVE_Z, -3.75F, tuck);
        pose.takeOver(HEAD);
        body.droopTail(pose, 1.0F);
    }

    public static void graze(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float seconds = play.seconds();
        float pecking = play.ramp(2.3F, 0.4F);
        float scratching = 1.0F - pecking;

        pose.rotateYTo(NECK, 0.0F).rotateZTo(NECK, 0.0F);
        pose.rotateYTo(HEAD, 0.0F).rotateZTo(HEAD, 0.0F);

        if (scratching > 0.0F) {
            scratchGround(body, pose, seconds, scratching);
        }

        if (pecking > 0.0F) {
            peckGround(pose, seconds - 2.5F, 1.0F, pecking);
        }
    }

    public static void dustBathe(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float seconds = play.seconds();
        float scratchFor = ChickenRig.DUST_BATH_SCRATCH_SECONDS;
        float down = play.ramp(scratchFor - 0.3F, 1.2F);
        float scratching = 1.0F - down;
        float bathing = play.ramp(scratchFor + 0.6F, 0.6F);
        int side = play.chosenSide();

        pose.rotateYTo(NECK, 0.0F).rotateZTo(NECK, 0.0F);
        pose.rotateYTo(HEAD, 0.0F).rotateZTo(HEAD, 0.0F);

        if (scratching > 0.0F) {
            scratchGround(body, pose, seconds, scratching);
            pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(45.0F), scratching * play.pulse(0.7F));
        }

        if (down > 0.0F) {
            pose.lerpTowards(BODY, Motion.MOVE_Y, pose.rest().y(BODY) + body.measurement(CommonMeasurement.SIT_DROP), down);
            pose.lerpTowards(BODY, Motion.ROTATE_X, 0.0F, down);
            pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(35.0F), down);
        }

        if (bathing > 0.0F) {
            float burst = play.spring(0, play.randomlyOnOff(0.8F, 2.0F, 0.4F, 1.2F) ? 1.0F : 0.0F, 8.0F, 0.0F) * bathing;
            float shimmy = play.wave(4.5F) * burst;
            float rock = side * (0.25F + 0.1F * play.wave(0.3F)) * bathing;

            pose.rotateZ(BODY, rock + shimmy * 0.2F);
            pose.rotateY(BODY, play.wave(2.2F) * 0.12F * burst);
            pose.moveX(BODY, shimmy * 0.6F);

            float flick = (0.5F + 0.5F * play.wave(6.0F)) * burst;
            float open = 0.6F + 0.8F * flick;
            pose.lerpTowards(WING_LEFT, Motion.ROTATE_X, open * 0.4F, bathing);
            pose.lerpTowards(WING_RIGHT, Motion.ROTATE_X, open * 0.4F, bathing);
            pose.lerpTowards(WING_LEFT, Motion.ROTATE_Z, -open, bathing);
            pose.lerpTowards(WING_RIGHT, Motion.ROTATE_Z, open, bathing);

            pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(55.0F), bathing);
            pose.rotateY(NECK, -side * 0.3F * bathing);
            pose.rotateZ(HEAD, side * 0.4F * bathing + shimmy * 0.15F);

            float push = burst * play.pulse(3.0F);
            pose.moveZ(play.pickSide(FOOT_TARGET_RIGHT, FOOT_TARGET_LEFT), body.shankLength() * 0.5F * push);

            body.droopTail(pose, bathing);
        }
    }

    private static void scratchGround(ChickenRig body, Pose pose, float seconds, float amount) {
        pose.lerpTowards(BODY, Motion.ROTATE_X, 0.0F, amount);
        pose.lerpTowards(BODY, Motion.MOVE_Y, 2.0F, amount);
        pose.lerpTowards(NECK, Motion.ROTATE_X, 0.0F, amount);

        float kick = Mth.sin(seconds * 10.0F) * amount;
        float shank = body.shankLength();
        float left = Math.max(0.0F, kick);
        float right = Math.max(0.0F, -kick);
        pose.move(FOOT_TARGET_LEFT, 0.0F, -shank * 0.35F * left, shank * 0.8F * left);
        pose.move(FOOT_TARGET_RIGHT, 0.0F, -shank * 0.35F * right, shank * 0.8F * right);
    }

    public static void peckSeeds(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float down = play.ramp(0.0F, 0.3F);
        float pecks = play.randomlyOnOff(0.8F, 2.0F, 0.25F, 0.7F) ? 1.0F : 0.0F;

        pose.rotateYTo(NECK, 0.0F).rotateZTo(NECK, 0.0F);
        pose.rotateYTo(HEAD, 0.0F).rotateZTo(HEAD, 0.0F);
        peckGround(pose, play.seconds() * 1.3F, pecks, down);
        body.mouth(pose, pecks * Math.max(0.0F, Mth.sin(play.seconds() * 19.5F)) * down);
    }

    private static void peckGround(Pose pose, float peckSeconds, float peckDepth, float amount) {
        float neckX = degToRad(87.75F) - degToRad(15.75F) * peckDepth * Mth.cos(peckSeconds * 15.0F);
        pose.lerpTowards(BODY, Motion.ROTATE_X, 0.5F, amount);
        pose.lerpTowards(NECK, Motion.MOVE_Y, -4.5F, amount);
        pose.lerpTowards(NECK, Motion.ROTATE_X, neckX, amount);
        pose.lerpTowards(HEAD, Motion.ROTATE_X, -(neckX - 1.0F), amount);
    }

    public static void preen(ChickenRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        int side = play.chosenSide();
        float turn = play.ramp(0.0F, 0.6F);
        float bend = play.ramp(0.35F, 0.5F);
        float busy = play.ramp(0.8F, 0.2F);
        float swing = 0.5F - 0.5F * Mth.cos(play.seconds() * 15.0F);
        float nibble = degToRad(22.5F) * play.pulse(5.0F);

        Spot spot = Spot.values()[play.randomChoice(body.hasTail() ? 4 : 3)];
        switch (spot) {
            case BELLY -> {
                pose.lerpTowards(NECK, Motion.MOVE_Y, -4.5F, turn);
                pose.lerpTowards(NECK, Motion.MOVE_Z, -2.75F, turn);
                pose.lerpTowards(NECK, Motion.ROTATE_Y, 0.0F, turn);
                pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(153.0F), bend);
                pose.lerpTowards(HEAD, Motion.ROTATE_X, 0.3F, bend);
                pose.rotateYTo(HEAD, AnimMath.lerp(degToRad(13.5F), degToRad(-13.5F), swing) * busy);
            }
            case WING -> {
                pose.lerpTowards(NECK, Motion.MOVE_Y, -4.01F, turn);
                pose.lerpTowards(NECK, Motion.ROTATE_Y, side * degToRad(126.0F), turn);
                pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(54.0F), bend);
                pose.lerpTowards(NECK, Motion.MOVE_Z, -3.75F, bend);
                pose.lerpTowards(HEAD, Motion.ROTATE_X, degToRad(27.0F), bend);
                pose.lerpTowards(play.pickSide(WING_RIGHT, WING_LEFT), Motion.ROTATE_Y, -side * 0.5F, bend);
                pose.rotateYTo(HEAD, side * AnimMath.lerp(degToRad(27.0F), degToRad(36.0F), swing) * busy);
            }
            case OIL_GLAND -> {
                pose.lerpTowards(NECK, Motion.MOVE_Y, -6.01F, turn);
                pose.lerpTowards(NECK, Motion.ROTATE_Y, side * degToRad(157.5F), turn);
                pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(67.5F), bend);
                pose.lerpTowards(NECK, Motion.MOVE_Z, -3.75F, bend);
                pose.lerpTowards(HEAD, Motion.ROTATE_X, 0.0F, bend);
                pose.rotateYTo(HEAD, side * AnimMath.lerp(degToRad(27.0F), degToRad(49.5F), swing) * busy);
            }
            case TAIL -> {
                pose.lerpTowards(NECK, Motion.MOVE_Y, -5.01F, turn);
                pose.lerpTowards(NECK, Motion.ROTATE_Y, side * degToRad(157.5F), turn);
                pose.lerpTowards(NECK, Motion.ROTATE_X, degToRad(67.5F), bend);
                pose.lerpTowards(NECK, Motion.MOVE_Z, -3.75F, bend);
                pose.lerpTowards(HEAD, Motion.ROTATE_X, -degToRad(81.0F), bend);
                pose.lerpTowards(TAIL, Motion.ROTATE_Y, -0.6F * side, bend);
                pose.lerpTowards(TAIL_MID, Motion.ROTATE_Z, -0.4F * side, bend);
                pose.lerpTowards(TAIL_BASE, Motion.ROTATE_Y, -1.0F * side, bend);
                pose.rotateYTo(HEAD, side * AnimMath.lerp(degToRad(27.0F), degToRad(49.5F), swing) * busy);
            }
        }
        body.mouth(pose, nibble * busy);
    }

    private enum Spot {
        BELLY,
        WING,
        OIL_GLAND,
        TAIL
    }
}
