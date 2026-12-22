package mokiyoki.enhancedanimals.model.animation.turtle;

import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.turtle.TurtleJoint.*;

public class TurtleMoves {
    private static final float SWIM_STROKE = 0.6662F * 0.6F;

    public static void lookAround(TurtleRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        pose.rotateXTo(HEAD, status.headPitch() - Mth.HALF_PI);
        pose.rotateZTo(HEAD, -status.headYaw());
    }

    public static void crawl(TurtleRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float speed = body.digging ? 4.0F : 1.0F;
        float reach = body.digging ? 2.0F : 1.0F;
        float swing = status.limbSwing();
        float amount = status.limbSwingAmount();
        pose.rotateY(LEG_FRONT_LEFT, Mth.cos(speed * swing * 5.0F) * 8.0F * amount * reach);
        pose.rotateY(LEG_FRONT_RIGHT, Mth.cos(speed * swing * 5.0F + Mth.PI) * 8.0F * amount * reach);
        pose.rotateY(LEG_BACK_LEFT, Mth.cos(swing * 5.0F) * 3.0F * amount);
        pose.rotateY(LEG_BACK_RIGHT, Mth.cos(swing * 5.0F + Mth.PI) * 3.0F * amount);
    }

    public static void swim(TurtleRig body, AnimalStatus status, PlayProgress play, Pose pose) {
        float stroke = status.limbSwing() * SWIM_STROKE;
        float amount = status.limbSwingAmount();
        pose.rotateZ(LEG_FRONT_LEFT, Mth.cos(stroke) * 0.5F * amount);
        pose.rotateZ(LEG_FRONT_RIGHT, Mth.cos(stroke + Mth.PI) * 0.5F * amount);
        pose.rotateX(LEG_BACK_LEFT, Mth.cos(stroke + Mth.PI) * 0.5F * amount);
        pose.rotateX(LEG_BACK_RIGHT, Mth.cos(stroke) * 0.5F * amount);
    }
}
