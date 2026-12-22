package mokiyoki.enhancedanimals.model.animation.rabbit;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.rabbit.RabbitJoint.*;

public class RabbitMoves {
    private static final float HP = Mth.HALF_PI;
    private static final float MAX_EAR_TURN = HP * 0.25F;
    public static final float SIT_UP_RISE_SECONDS = 0.6F;
    private static final float HANGING_PAW_ANGLE = -10.0F * Mth.DEG_TO_RAD;
    private static final float FRONT_LEG_REST = -HP;
    private static final float NECK_LEVELLING = 0.9F;
    private static final float RUMP_TILT = 20.0F * Mth.DEG_TO_RAD;
    private static final float RUMP_REAR_BOTTOM_Y = 7.5F;
    private static final float RUMP_REAR_BOTTOM_Z = 8.5F;
    private static final float BODY_SINK_Y = 3.0F;
    private static final float BODY_SINK_Z = 3.5F;
    private static final float HEAD_LIFT = 5.5F;
    private static final float HEAD_FORWARD = 1.0F;
    private static final float HEAD_SCAN_RANGE = 0.8F;
    private static final float GLANCE_SECONDS = 1.6F;
    private static final float GLANCE_HOLD = 0.6F;
    public static final float SETTLE_SECONDS = 0.6F;
    private static final float EAR_SWIVEL_RANGE = 0.35F;
    private static final float NOSE_TWITCHES_PER_SECOND = 9.0F;

    public static void lookAround(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float pitch = status.headPitch() * 0.5F;
        float yaw = status.headYaw() * 0.5F;
        pose.rotateXTo(NECK, pitch).rotateYTo(NECK, yaw);
        pose.rotateXTo(HEAD, pitch).rotateYTo(HEAD, yaw);
    }

    public static void hop(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float hop = body.hop;
        float backLeg = HP * (-0.2F + 0.6F * hop);
        float tibia = -0.25F * hop;
        float foot = HP * (-0.8F + 0.8F * hop);
        float frontLeg = -1.6F + (40.0F * hop + 11.0F) * Mth.DEG_TO_RAD;

        pose.rotateXTo(BODY, hop * 30.0F * Mth.DEG_TO_RAD);
        pose.rotateXTo(BUTT, hop * -15.0F * Mth.DEG_TO_RAD);
        pose.rotateXTo(LEG_FRONT_LEFT, frontLeg).rotateXTo(LEG_FRONT_RIGHT, frontLeg);
        pose.rotateXTo(LEG_BACK_LEFT, backLeg).rotateXTo(LEG_BACK_RIGHT, backLeg);
        pose.rotateXTo(TIBIA_BACK_LEFT, tibia).rotateXTo(TIBIA_BACK_RIGHT, tibia);
        pose.rotateXTo(FOOT_BACK_LEFT, foot).rotateXTo(FOOT_BACK_RIGHT, foot);
    }

    public static void listen(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float turn = Math.min(Math.abs(status.headYaw() * 0.5F), MAX_EAR_TURN);
        if (body.lopLeft()) {
            pose.moveYTo(EAR_LEFT, 0.0F);
        } else {
            pose.rotateTo(EAR_LEFT, 0.0F, turn, 0.0F);
        }
        if (body.lopRight()) {
            pose.moveYTo(EAR_RIGHT, 0.0F);
        } else {
            pose.rotateTo(EAR_RIGHT, 0.0F, -turn, 0.0F);
        }
    }

    public static void pinEarsBack(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        if (!body.lopLeft()) {
            pose.rotateTo(EAR_LEFT, -1.35F, -0.4F, HP);
        }
        if (!body.lopRight()) {
            pose.rotateTo(EAR_RIGHT, -1.35F, 0.4F, -HP);
        }
    }

    public static void flapLopEars(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        if (body.lopLeft()) {
            pose.rotateXTo(EAR_LEFT, -Mth.PI);
        }
        if (body.lopRight()) {
            pose.rotateXTo(EAR_RIGHT, -Mth.PI);
        }
    }

    public static void twitchNose(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        pose.moveY(NOSE_TIP, body.noseTwitch);
    }

    public static void sitUp(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float t = play.seconds();
        float settle = status.state() == RabbitState.SETTLING_DOWN ? 1.0F - AnimMath.smoothstep(Mth.clamp(status.secondsInState() / SETTLE_SECONDS, 0.0F, 1.0F)) : 1.0F;
        float rise = play.ramp(0.0F, SIT_UP_RISE_SECONDS) * settle;
        float pitch = -play.between(80.0F, 88.0F) * Mth.DEG_TO_RAD * rise;
        float rumpPitch = -RUMP_TILT * rise;

        Pose rest = pose.rest();
        float jointY = rest.y(BUTT);
        float jointZ = rest.z(BUTT);
        float cornerY = jointY + RUMP_REAR_BOTTOM_Y;
        float cornerZ = jointZ + RUMP_REAR_BOTTOM_Z;

        float tippedJointY = cornerY + rotatedY(rumpPitch, jointY - cornerY, jointZ - cornerZ);
        float tippedJointZ = cornerZ + rotatedZ(rumpPitch, jointY - cornerY, jointZ - cornerZ);
        float sinkY = rotatedY(rumpPitch, BODY_SINK_Y * rise, BODY_SINK_Z * rise);
        float sinkZ = rotatedZ(rumpPitch, BODY_SINK_Y * rise, BODY_SINK_Z * rise);

        pose.rotateX(ROOT, pitch);
        pose.moveY(ROOT, tippedJointY + sinkY - rotatedY(pitch, jointY, jointZ));
        pose.moveZ(ROOT, tippedJointZ + sinkZ - rotatedZ(pitch, jointY, jointZ));
        pose.moveY(BUTT, rotatedY(-pitch, -sinkY, -sinkZ));
        pose.moveZ(BUTT, rotatedZ(-pitch, -sinkY, -sinkZ));
        pose.rotateX(BUTT, rumpPitch - pitch);
        pose.rotateX(LEG_BACK_LEFT, -rumpPitch).rotateX(LEG_BACK_RIGHT, -rumpPitch);
        pose.rotateX(NECK, -pitch * NECK_LEVELLING);
        pose.moveY(HEAD, -HEAD_LIFT * rise).moveZ(HEAD, -HEAD_FORWARD * rise);

        float breath = 0.04F * Mth.sin(t * Mth.TWO_PI * 2.0F) * rise;
        float hang = (HANGING_PAW_ANGLE - FRONT_LEG_REST) * rise - pitch;
        pose.rotateX(LEG_FRONT_LEFT, hang + breath);
        pose.rotateX(LEG_FRONT_RIGHT, hang + breath * 0.8F);

        float alert = rise * (status.isLooking() ? 0.4F : 1.0F);
        float scan = glance(play, t) * HEAD_SCAN_RANGE * alert;
        float sniff = stepped(play, 1, t, 2.3F, 0.5F) * 0.15F * alert;
        pose.rotateY(NECK, scan * 0.35F).rotateY(HEAD, scan * 0.65F);
        pose.rotateX(HEAD, -0.05F * rise - Math.abs(sniff));
        pose.rotateZ(HEAD, -scan * 0.15F);

        if (play.randomlyOnOff(0.8F, 2.0F, 0.3F, 1.0F)) {
            float twitch = Math.max(0.0F, Mth.sin(t * Mth.TWO_PI * NOSE_TWITCHES_PER_SECOND)) * rise;
            pose.moveY(NOSE_TIP, 0.35F * twitch);
            pose.moveY(NOSE, 0.15F * twitch);
        }
    }

    public static void sitUpEars(RabbitRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        Pose rest = pose.rest();
        float t = play.seconds();
        float left = stepped(play, 2, t, 1.3F, 0.55F) * EAR_SWIVEL_RANGE;
        float right = stepped(play, 3, t, 1.1F, 0.55F) * EAR_SWIVEL_RANGE;
        float quiver = 0.03F * Mth.sin(t * 7.0F);

        if (body.lopLeft()) {
            pose.rotateTo(EAR_LEFT, rest.xRot(EAR_LEFT) + quiver, rest.yRot(EAR_LEFT) + left * 0.3F, rest.zRot(EAR_LEFT));
        } else {
            pose.rotateTo(EAR_LEFT, -0.15F + quiver, -0.15F + left, 0.1F);
        }
        if (body.lopRight()) {
            pose.rotateTo(EAR_RIGHT, rest.xRot(EAR_RIGHT) - quiver, rest.yRot(EAR_RIGHT) + right * 0.3F, rest.zRot(EAR_RIGHT));
        } else {
            pose.rotateTo(EAR_RIGHT, -0.15F - quiver, 0.15F + right, -0.1F);
        }
    }

    private static float rotatedY(float angle, float y, float z) {
        return y * Mth.cos(angle) - z * Mth.sin(angle);
    }

    private static float rotatedZ(float angle, float y, float z) {
        return y * Mth.sin(angle) + z * Mth.cos(angle);
    }

    private static float glance(PlayProgress play, float seconds) {
        int slot = (int) (seconds / GLANCE_SECONDS);
        float within = seconds / GLANCE_SECONDS - slot;
        float move = AnimMath.smoothstep(Mth.clamp((within - GLANCE_HOLD) / (1.0F - GLANCE_HOLD), 0.0F, 1.0F));
        return AnimMath.lerp(glanceTarget(play, slot), glanceTarget(play, slot + 1), move);
    }

    private static float glanceTarget(PlayProgress play, int slot) {
        if (slot == 0) {
            return 0.0F;
        }
        if (slotTarget(play, 4, slot) < -0.6F) {
            return 0.0F;
        }
        int side = (slot + (play.randomValue() > 0.5F ? 1 : 0)) % 2 == 0 ? 1 : -1;
        return side * (0.75F + 0.25F * slotTarget(play, 5, slot));
    }

    private static float stepped(PlayProgress play, int channel, float seconds, float slotSeconds, float holdFraction) {
        int slot = (int) (seconds / slotSeconds);
        float within = seconds / slotSeconds - slot;
        float from = slotTarget(play, channel, slot);
        float to = slotTarget(play, channel, slot + 1);
        float move = AnimMath.smoothstep(Mth.clamp((within - holdFraction) / (1.0F - holdFraction), 0.0F, 1.0F));
        return AnimMath.lerp(from, to, move);
    }

    private static float slotTarget(PlayProgress play, int channel, int slot) {
        if (slot == 0) {
            return 0.0F;
        }
        int h = Float.floatToIntBits(play.randomValue()) ^ (channel * 73856093) ^ (slot * 19349663);
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return (h & 0xFFFF) / 32767.5F - 1.0F;
    }
}
