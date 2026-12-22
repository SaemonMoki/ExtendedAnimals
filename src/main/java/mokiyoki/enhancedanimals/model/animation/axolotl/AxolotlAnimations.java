package mokiyoki.enhancedanimals.model.animation.axolotl;

import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.Animator;

public class AxolotlAnimations {

    private static boolean moving(AnimalStatus status) {
        return status.isMoving() || status.isTurning(0.25F);
    }

    public static Animator<AxolotlRig> build() {
        return Animator.<AxolotlRig>builder("axolotl")

                .rule(AnimationRule.of("restOnGround", AxolotlMoves::restOnGround)
                        .playWhile((body, status) -> !body.playingDead && !body.inWater && !moving(status))
                        .fade(0.5F, 0.5F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("crawl", AxolotlMoves::crawl)
                        .playWhile((body, status) -> !body.playingDead && !body.inWater && moving(status))
                        .fade(0.3F, 0.5F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("hover", AxolotlMoves::hover)
                        .playWhile((body, status) -> !body.playingDead && body.inWater && !moving(status))
                        .fade(0.5F, 0.5F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("swim", AxolotlMoves::swim)
                        .playWhile((body, status) -> !body.playingDead && body.inWater && moving(status))
                        .fade(0.3F, 0.5F))

                .rule(AnimationRule.of("playDead", AxolotlMoves::playDead)
                        .playWhile((body, status) -> body.playingDead)
                        .fade(0.6F, 0.6F)
                        .smoothed(3.0F))

                .build();
    }
}
