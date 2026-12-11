package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.StateMachine;
import mokiyoki.enhancedanimals.model.animation.moves.BipedWalk;
import mokiyoki.enhancedanimals.model.animation.moves.WingFlap;

import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenJoint.*;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenState.ASLEEP;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenState.BROODING;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenState.DUST_BATHING;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenState.STANDING;

public class ChickenAnimations {
    private static StateMachine<ChickenRig> states() {
        return StateMachine.<ChickenRig, ChickenState>startIn(STANDING)
                .fromAny().to(BROODING).when((body, status) -> body.brooding && !status.isMoving())
                .from(BROODING).to(STANDING).when((body, status) -> !body.brooding || status.isMoving())
                .from(STANDING).to(DUST_BATHING).when((body, status) -> body.dustBathing && !status.isMoving())
                .from(DUST_BATHING).to(STANDING).when((body, status) -> !body.dustBathing || status.isMoving())
                .from(STANDING).to(ASLEEP).when((body, status) -> body.sleeping && !status.isMoving()).after(0.5F, 10.0F)
                .from(ASLEEP).to(STANDING).when((body, status) -> !body.sleeping || status.isMoving())
                .build();
    }

    public static Animator<ChickenRig> build() {
        return Animator.<ChickenRig>builder("chicken")
                .states(states())

                .rule(AnimationRule.of("walk", BipedWalk.<ChickenRig>create(BODY, FOOT_TARGET_LEFT, FOOT_TARGET_RIGHT).stride(0.55F).lift(0.35F).crouch(0.1F))
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(STANDING)
                        .fade(0.15F, 0.4F))

                .rule(AnimationRule.of("look", ChickenMoves::lookAround)
                        .playWhile((body, status) -> status.isLooking())
                        .allowOnlyIn(STANDING)
                        .fade(0.4F, 0.6F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("flap", WingFlap.<ChickenRig>create(WING_LEFT, WING_RIGHT))
                        .playWhile((body, status) -> !status.isOnGround() || status.horizontalSpeedSqr() >= 0.05F)
                        .fade(0.1F, 0.3F))

                .rule(AnimationRule.of("hurtTail", ChickenMoves::droopTail)
                        .playWhile((body, status) -> status.isHurt() && body.hasTail())
                        .fade(0.3F, 1.0F))

                .rule(AnimationRule.of("tailWiggle", ChickenMoves::tailWiggle)
                        .startEvery(50.0F, 150.0F)
                        .forSeconds(2.0F)
                        .allowOnlyIn(STANDING)
                        .allowOnlyWhen((body, status) -> !status.isHurt() && body.hasTail())
                        .fade(0.2F, 0.3F))

                .rule(AnimationRule.<ChickenRig>clip("sit", ChickenClips.sitDown())
                        .playWhileIn(ASLEEP)
                        .fade(0.3F, 1.2F))

                .rule(AnimationRule.of("brood", ChickenMoves::brood)
                        .playWhileIn(BROODING)
                        .fade(1.0F, 1.0F))

                .rule(AnimationRule.of("sleepHead", ChickenMoves::sleepHead)
                        .playWhile((body, status) -> body.sleeping)
                        .allowOnlyIn(ASLEEP, BROODING)
                        .fade(1.5F, 0.8F))

                .rule(AnimationRule.of("dustBathe", ChickenMoves::dustBathe)
                        .playWhileIn(DUST_BATHING)
                        .fade(0.4F, 1.0F))

                .rule(AnimationRule.of("graze", ChickenMoves::graze)
                        .startWhen((body, status) -> body.grazing)
                        .allowOnlyIn(STANDING)
                        .forSeconds(5.0F)
                        .fade(0.4F, 0.5F))

                .rule(AnimationRule.of("peckSeeds", ChickenMoves::peckSeeds)
                        .playWhile((body, status) -> body.peckingSeeds && !status.isMoving())
                        .allowOnlyIn(STANDING)
                        .fade(0.25F, 0.4F))

                .rule(AnimationRule.of("preen", ChickenMoves::preen)
                        .startWhen((body, status) -> body.preening)
                        .allowOnlyIn(STANDING)
                        .forSeconds(1.5F, 5.5F)
                        .fade(0.4F, 0.4F))

                .rule(AnimationRule.<ChickenRig>clip("crow", ChickenClips.crow())
                        .startWhen((body, status) -> body.isCrowing())
                        .allowOnlyIn(STANDING)
                        .fade(0.3F, 0.5F))

                .rule(AnimationRule.of("crowFlap", WingFlap.<ChickenRig>create(WING_LEFT, WING_RIGHT))
                        .startWhen((body, status) -> body.crowTick > 100)
                        .forSeconds(1.0F)
                        .fade(0.1F, 0.3F))

                .build();
    }
}
