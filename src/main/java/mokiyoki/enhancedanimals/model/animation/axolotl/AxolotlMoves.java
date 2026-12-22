package mokiyoki.enhancedanimals.model.animation.axolotl;

import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.axolotl.AxolotlJoint.*;

public class AxolotlMoves {
    private static final float HP = Mth.HALF_PI;

    private static float ticks(AnimalStatus status) {
        return status.seconds() * 20.0F;
    }

    public static void restOnGround(AxolotlRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float f = ticks(status) * 0.09F;
        float f1 = Mth.sin(f);
        float f2 = Mth.cos(f);
        float f3 = f1 * f1 - 2.0F * f1;
        float f4 = f2 * f2 - 3.0F * f1;

        pose.rotateTo(HEAD, -0.09F * f3, 0.0F, play.chosenSide() * 0.2F);
        pose.rotateYTo(TAIL, -0.1F + 0.1F * f3);
        gills(pose, 0.6F + 0.05F * f4);
        legs(pose, 1.1F, -1.0F, 0.0F, 0.8F, -2.3F, 0.5F);
        pose.rotateTo(ROOT, 0.0F, status.headYaw(), 0.0F);
    }

    public static void crawl(AxolotlRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float f = ticks(status) * 0.11F;
        float f1 = Mth.cos(f);
        float f2 = (f1 * f1 - 2.0F * f1) / 5.0F;
        float f3 = 0.7F * f1;
        float headYaw = 0.09F * f1;

        pose.rotateTo(HEAD, 0.0F, headYaw, 0.0F);
        pose.rotateYTo(TAIL, headYaw);
        gills(pose, 0.6F - 0.08F * (f1 * f1 + 2.0F * Mth.sin(f)));
        pose.rotateTo(LEG_BACK_RIGHT, 0.9424779F, 1.5F - f2, -0.1F);
        pose.rotateTo(LEG_FRONT_RIGHT, 1.0995574F, HP - f3, 0.0F);
        pose.rotateTo(LEG_BACK_LEFT, 0.9424779F, -1.0F - f2, 0.0F);
        pose.rotateTo(LEG_FRONT_LEFT, 1.0995574F, -HP - f3, 0.0F);
        pose.rotateTo(ROOT, 0.0F, status.headYaw(), 0.0F);
    }

    public static void hover(AxolotlRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float f = ticks(status) * 0.075F;
        float f1 = Mth.cos(f);
        float bob = Mth.sin(f) * 0.15F;
        float pitch = -0.15F + 0.075F * f1;

        pose.rotateTo(ROOT, pitch, 0.0F, 0.0F);
        pose.moveYTo(ROOT, 22.0F - bob);
        pose.rotateTo(HEAD, -pitch, 0.0F, 0.0F);
        pose.rotateXTo(GILLS_TOP, 0.2F * f1);
        pose.rotateYTo(GILLS_LEFT, -0.3F * f1 - 0.19F);
        pose.rotateYTo(GILLS_RIGHT, 0.3F * f1 + 0.19F);
        mirroredLegs(pose, 2.3561945F - f1 * 0.11F, 0.47123894F, 1.7278761F, HP * 0.5F - f1 * 0.2F, 2.042035F, 0.0F);
        pose.rotateYTo(TAIL, 0.5F * f1);
    }

    public static void swim(AxolotlRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float f = ticks(status) * 0.33F;
        float f1 = Mth.sin(f);
        float f2 = Mth.cos(f);
        float f3 = 0.13F * f1;

        pose.rotateTo(ROOT, status.headPitch() + f3, 0.0F, 0.0F);
        pose.moveYTo(ROOT, 20.0F - 0.2F * f2);
        pose.rotateTo(HEAD, -f3 * 1.8F, 0.0F, 0.0F);
        pose.rotateXTo(GILLS_TOP, -0.5F * f1 - 0.8F);
        pose.rotateYTo(GILLS_LEFT, 0.3F * f1 + 0.9F);
        pose.rotateYTo(GILLS_RIGHT, -0.3F * f1 - 0.9F);
        pose.rotateYTo(TAIL, 0.3F * Mth.cos(f * 0.9F));
        mirroredLegs(pose, 1.8849558F, -0.4F * f1, HP, 1.8849558F, -0.2F * f2 - 0.1F, HP);
    }

    public static void playDead(AxolotlRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        mirroredLegs(pose, 1.4137167F, 1.0995574F, Mth.PI / 4.0F, HP * 0.5F, 2.042035F, 0.0F);
        pose.rotateTo(ROOT, -0.15F, ticks(status) * Mth.DEG_TO_RAD, play.chosenSide() * 0.35F);
        pose.rotateTo(HEAD, 0.0F, 0.0F, 0.0F);
        pose.rotateYTo(TAIL, 0.0F);
        pose.rotateTo(GILLS_TOP, 0.0F, 0.0F, 0.0F);
        pose.rotateTo(GILLS_LEFT, 0.0F, 0.0F, 0.0F);
        pose.rotateTo(GILLS_RIGHT, 0.0F, 0.0F, 0.0F);
    }

    private static void gills(Pose pose, float spread) {
        pose.rotateXTo(GILLS_TOP, spread);
        pose.rotateYTo(GILLS_LEFT, -spread);
        pose.rotateYTo(GILLS_RIGHT, spread);
    }

    private static void legs(Pose pose, float backX, float backY, float backZ, float frontX, float frontY, float frontZ) {
        pose.rotateTo(LEG_BACK_LEFT, backX, backY, backZ);
        pose.rotateTo(LEG_FRONT_LEFT, frontX, frontY, frontZ);
        pose.rotateTo(LEG_BACK_RIGHT, backX, -backY, -backZ);
        pose.rotateTo(LEG_FRONT_RIGHT, frontX, -frontY, -frontZ);
    }

    private static void mirroredLegs(Pose pose, float backX, float backY, float backZ, float frontX, float frontY, float frontZ) {
        pose.rotateTo(LEG_BACK_RIGHT, backX, backY, backZ);
        pose.rotateTo(LEG_FRONT_RIGHT, frontX, frontY, frontZ);
        pose.rotateTo(LEG_BACK_LEFT, backX, -backY, -backZ);
        pose.rotateTo(LEG_FRONT_LEFT, frontX, -frontY, -frontZ);
    }
}
