package mokiyoki.enhancedanimals.model.animation.pig;

import mokiyoki.enhancedanimals.entity.EnhancedPig;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.pig.PigJoint.*;

public class PigMoves {
    private static final float HEAD_TURN_LIMIT = Mth.HALF_PI * 0.75F;
    private static final float SIDE_LEG_SWING = Mth.HALF_PI * 0.25F;
    private static final float WALLOW_ARCHES_PER_SECOND = 0.3F;
    private static final float WALLOW_SCRUBS_PER_SECOND = 1.5F;
    private static final float WALLOW_SHIVERS_PER_SECOND = 9.0F;
    private static final float MUD_SHAKES_PER_SECOND = 6.0F;
    private static final float TAIL_SPINS_PER_SECOND = 4.0F;
    private static final float BODY_HALF_DEPTH = 5.0F;

    public static void lookAround(PigRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float pitch = status.headPitch();
        float yaw = status.headYaw();
        float headX = Math.min(pitch * 0.65F, 0.0F);
        float neckYaw = yaw * 0.2F;

        pose.rotateXTo(NECK, pitch - headX).rotateZTo(NECK, -neckYaw);
        pose.rotateXTo(HEAD, headX).rotateZTo(HEAD, -Mth.clamp(yaw - neckYaw, -HEAD_TURN_LIMIT, HEAD_TURN_LIMIT));
        pose.rotateXTo(JAW, 0.0F);
    }

    public static void graze(PigRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float down = play.ramp(2.0F, 0.8F);
        boolean chewing = play.seconds() > 2.8F;
        boolean bite = Mth.cos(play.seconds() * 10.0F) > 0.0F;

        float headX = chewing && bite ? Mth.HALF_PI * 0.3F : Mth.HALF_PI * 0.1F;
        float snoutX = chewing && !bite ? -Mth.HALF_PI * 0.2F : 0.0F;
        float jawX = !chewing ? -Mth.HALF_PI * 0.1F : bite ? -Mth.HALF_PI * 0.2F : -Mth.HALF_PI * 0.05F;

        pose.rotateZTo(NECK, 0.0F).rotateZTo(HEAD, 0.0F);
        pose.lerpTowards(NECK, Motion.ROTATE_X, Mth.HALF_PI * 0.2F, play.ramp(1.6F, 0.6F));
        pose.lerpTowards(HEAD, Motion.ROTATE_X, headX, down);
        pose.lerpTowards(SNOUT, Motion.ROTATE_X, snoutX, down);
        pose.lerpTowards(JAW, Motion.ROTATE_X, jawX, down);
    }

    public static void twitchEar(PigRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float flick = Mth.cos(play.seconds() * 16.0F) > 0.0F ? 1.0F : 0.0F;
        Joint ear = play.pickSide(EAR_LEFT, EAR_RIGHT);
        pose.rotateX(ear, play.chosenSide() * 0.3F * flick);
        pose.rotateZ(ear, play.chosenSide() * 0.2F * flick);
    }

    public static void lieOnSide(PigRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        int side = play.chosenSide();
        PigRig.freeLegs(pose, 1.0F);

        pose.rotateZ(ROOT, side * Mth.HALF_PI);
        pose.moveY(ROOT, body.measurement(PigMeasurement.SIDE_DROP));
        pose.rotateXTo(ROOT, 0.0F);

        pose.rotateXTo(NECK, 0.0F).rotateZ(NECK, side * Mth.HALF_PI * 0.05F);
        pose.rotateXTo(HEAD, 0.0F).rotateZ(HEAD, side * Mth.HALF_PI * 0.1F);

        Joint frontSwung = play.pickSide(LEG_FRONT_LEFT, LEG_FRONT_RIGHT);
        Joint frontSplayed = play.pickSide(LEG_FRONT_RIGHT, LEG_FRONT_LEFT);
        Joint backSwung = play.pickSide(LEG_BACK_LEFT, LEG_BACK_RIGHT);
        Joint backSplayed = play.pickSide(LEG_BACK_RIGHT, LEG_BACK_LEFT);

        pose.rotateX(frontSwung, SIDE_LEG_SWING).rotateZ(frontSwung, 0.0F);
        pose.rotateX(backSwung, -SIDE_LEG_SWING).rotateZ(backSwung, 0.0F);
        pose.rotateX(frontSplayed, 0.0F).rotateZ(frontSplayed, -side * SIDE_LEG_SWING);
        pose.rotateX(backSplayed, 0.0F).rotateZ(backSplayed, -side * SIDE_LEG_SWING);
    }

    public static void wallow(PigRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        lieOnSide(body, status, play, pose);

        int side = play.chosenSide();
        float start = EnhancedPig.WALLOW_ROLL_SECONDS;
        float strength = play.ramp(start, 1.0F) * play.between(0.85F, 1.15F);

        float arch = (0.5F + 0.5F * play.wave(WALLOW_ARCHES_PER_SECOND, start, -Mth.HALF_PI)) * strength;
        pose.rotateZ(ROOT, -side * 0.08F * arch);
        pose.rotateX(NECK, -0.14F * arch);
        pose.rotateX(HEAD, -0.06F * arch);
        pose.rotateX(BUTT, 0.1F * arch);

        pose.rotateZ(HEAD, -side * 0.08F * strength);

        float faceRub = burst(play, start + 0.6F, 2.6F, 1.5F, 0.6F, 1) * strength;
        float scrub = play.wave(WALLOW_SCRUBS_PER_SECOND, start);
        pose.rotateZ(NECK, side * 0.12F * faceRub);
        pose.rotateZ(HEAD, side * (0.22F + 0.08F * scrub) * faceRub);
        pose.rotateX(HEAD, 0.1F * scrub * faceRub);
        pose.rotateX(SNOUT, -0.12F * faceRub);

        float shiver = burst(play, start + 1.2F, 3.4F, 0.7F, 0.45F, 2) * strength;
        pose.rotateZ(ROOT, 0.035F * shiver * play.wave(WALLOW_SHIVERS_PER_SECOND, start));
        pose.rotateY(HEAD, 0.12F * shiver * play.wave(WALLOW_SHIVERS_PER_SECOND, start, -0.8F));
        float earFlap = 0.3F * shiver * play.wave(WALLOW_SHIVERS_PER_SECOND, start, -1.6F);
        pose.rotateX(EAR_LEFT, earFlap).rotateX(EAR_RIGHT, earFlap);

        boolean resting = play.randomlyOnOff(1.5F, 4.0F, 0.5F, 1.0F);
        float kick = play.spring(0, resting ? 0.0F : 1.0F, 8.0F, 0.2F) * strength;
        Joint kickingLeg = play.pickSide(LEG_FRONT_RIGHT, LEG_FRONT_LEFT);
        pose.rotateX(kickingLeg, 0.6F * kick * play.wave(WALLOW_SCRUBS_PER_SECOND, start));
    }

    public static void shakeOffMud(PigRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        int side = play.chosenSide();
        float strength = play.between(0.9F, 1.15F);
        float settle = 1.0F - 0.45F * play.ramp(0.5F, EnhancedPig.MUD_SHAKE_SECONDS - 0.8F);

        float brace = play.window(0.0F, 0.25F, 1.7F, 0.4F);
        pose.moveY(ROOT, 0.6F * brace);
        pose.rotateX(NECK, 0.15F * brace);

        float headShake = play.window(0.15F, 0.12F, 1.2F, 0.35F) * strength * settle;
        float headRoll = side * 0.55F * headShake * play.wave(MUD_SHAKES_PER_SECOND, 0.15F);
        pose.rotateY(HEAD, headRoll);
        pose.rotateZ(NECK, side * 0.1F * headShake * play.wave(MUD_SHAKES_PER_SECOND, 0.15F, -0.7F));

        float earLag = play.spring(0, headRoll, 16.0F, 0.6F) - headRoll;
        float earFlap = 0.35F * headShake * play.wave(MUD_SHAKES_PER_SECOND * 2.0F, 0.15F, -1.0F);
        pose.rotateY(EAR_LEFT, earLag).rotateY(EAR_RIGHT, earLag);
        pose.rotateX(EAR_LEFT, earFlap).rotateX(EAR_RIGHT, earFlap);

        float bodyShake = play.window(0.45F, 0.12F, 1.6F, 0.4F) * strength * settle;
        float roll = side * 0.18F * bodyShake * play.wave(MUD_SHAKES_PER_SECOND, 0.15F, -1.4F);
        pose.rotateZ(BODY, roll);
        pose.moveX(BODY, -BODY_HALF_DEPTH * Mth.sin(roll));
        pose.rotateY(NECK, -roll * 0.5F);
        pose.rotateY(BUTT, side * 0.14F * bodyShake * play.wave(MUD_SHAKES_PER_SECOND, 0.15F, -2.4F));

        float tailSpin = play.window(0.9F, 0.15F, EnhancedPig.MUD_SHAKE_SECONDS, 0.4F);
        float spin = play.wavePhase(TAIL_SPINS_PER_SECOND, 0.9F);
        pose.rotateX(TAIL_ROOT, 0.4F * tailSpin * Mth.sin(spin));
        pose.rotateZ(TAIL_ROOT, 0.4F * tailSpin * Mth.cos(spin));
    }

    private static float burst(PlayProgress play, float start, float period, float length, float chance, int salt) {
        float t = play.seconds() - start;
        if (t < 0.0F) {
            return 0.0F;
        }
        int slot = Mth.floor(t / period);
        if (hash(play, slot, salt) >= chance) {
            return 0.0F;
        }
        float into = t - slot * period - hash(play, slot, salt + 7) * (period - length);
        if (into < 0.0F || into > length) {
            return 0.0F;
        }
        float rise = Mth.sin(Mth.PI * into / length);
        return rise * rise;
    }

    private static float hash(PlayProgress play, int slot, int salt) {
        float x = (float) Math.sin(slot * 12.9898D + salt * 78.233D + play.randomValue() * 437.585D) * 43758.547F;
        return x - Mth.floor(x);
    }
}
