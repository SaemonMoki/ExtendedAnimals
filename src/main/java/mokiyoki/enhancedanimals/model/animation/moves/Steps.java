package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

public class Steps {
    //takes a foot round in a circle as phase goes up. it swings back and forth along the given way and only lifts
    //while it's swinging over, then it's planted for the other half. amount scales the whole thing down, 0 to 1. Just returns back how high it lifted
    //math hurty brainy...
    public static float step(Pose pose, Joint footTarget, Motion along, float phase, float reach, float lift, float amount) {
        pose.add(footTarget, along, reach * Mth.cos(phase) * amount);
        float up = lift * Math.max(0.0F, Mth.sin(phase)) * amount;
        pose.moveY(footTarget, -up);
        return up;
    }
}
