package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.Layer;
import mokiyoki.enhancedanimals.model.animation.StateMachine;
import mokiyoki.enhancedanimals.model.animation.moves.BipedWalk;
import mokiyoki.enhancedanimals.model.animation.moves.WingFlap;

import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenJoint.*;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenStance.ASLEEP;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenStance.BROODING;
import static mokiyoki.enhancedanimals.model.animation.chicken.ChickenStance.STANDING;

public final class ChickenAnimations {
    private ChickenAnimations() {
    }

    private static StateMachine<ChickenRig> stances() {
        return StateMachine.<ChickenRig, ChickenStance>startIn(STANDING)
                .fromAny().to(BROODING).when((rig, frame) -> rig.brooding && !frame.isMoving())
                .from(BROODING).to(STANDING).when((rig, frame) -> !rig.brooding || frame.isMoving())
                .from(STANDING).to(ASLEEP).when((rig, frame) -> rig.sleeping && !frame.isMoving()).after(0.5F, 10.0F)
                .from(ASLEEP).to(STANDING).when((rig, frame) -> !rig.sleeping || frame.isMoving())
                .build();
    }

    public static Animator<ChickenRig> build() {
        return Animator.<ChickenRig>builder("chicken")
                .states(stances())

                .layer(Layer.of("walk", BipedWalk.<ChickenRig>create(BODY, FOOT_TARGET_LEFT, FOOT_TARGET_RIGHT).stride(0.55F).lift(0.35F).crouch(0.1F))
                        .whileTrue((rig, frame) -> frame.isMoving() || frame.limbSwingAmount() > 0.01F)
                        .onlyIn(STANDING)
                        .fade(0.15F, 0.4F))

                .layer(Layer.of("look", ChickenMoves::lookAround)
                        .whileTrue((rig, frame) -> frame.isLooking())
                        .onlyIn(STANDING)
                        .fade(0.4F, 0.6F)
                        .smoothed(3.0F))

                .layer(Layer.of("flap", WingFlap.<ChickenRig>create(WING_LEFT, WING_RIGHT))
                        .whileTrue((rig, frame) -> !frame.isOnGround() || frame.horizontalSpeedSqr() >= 0.05F)
                        .fade(0.1F, 0.3F))

                .layer(Layer.of("hurtTail", ChickenMoves::droopTail)
                        .whileTrue((rig, frame) -> frame.isHurt() && rig.hasTail())
                        .fade(0.3F, 1.0F))

                .layer(Layer.of("tailWiggle", ChickenMoves::tailWiggle)
                        .every(50.0F, 150.0F)
                        .lasting(2.0F)
                        .onlyIn(STANDING)
                        .onlyWhen((rig, frame) -> !frame.isHurt() && rig.hasTail())
                        .fade(0.2F, 0.3F))

                .layer(Layer.<ChickenRig>clip("sit", ChickenClips.sitDown())
                        .whileIn(ASLEEP)
                        .fade(0.3F, 1.2F))

                .layer(Layer.of("brood", ChickenMoves::brood)
                        .whileIn(BROODING)
                        .fade(1.0F, 1.0F))

                .layer(Layer.of("sleepHead", ChickenMoves::sleepHead)
                        .whileTrue((rig, frame) -> rig.sleeping)
                        .onlyIn(ASLEEP, BROODING)
                        .fade(1.5F, 0.8F))

                .layer(Layer.of("graze", ChickenMoves::graze)
                        .playWhen((rig, frame) -> rig.grazing)
                        .onlyIn(STANDING)
                        .lasting(5.0F)
                        .fade(0.4F, 0.5F))

                .layer(Layer.of("preen", ChickenMoves::preen)
                        .playWhen((rig, frame) -> rig.preening)
                        .onlyIn(STANDING)
                        .lasting(1.5F, 5.5F)
                        .fade(0.4F, 0.4F))

                .layer(Layer.<ChickenRig>clip("crow", ChickenClips.crow())
                        .playWhen((rig, frame) -> rig.isCrowing())
                        .onlyIn(STANDING)
                        .fade(0.3F, 0.5F))

                .layer(Layer.of("crowFlap", WingFlap.<ChickenRig>create(WING_LEFT, WING_RIGHT))
                        .playWhen((rig, frame) -> rig.crowTick > 100)
                        .lasting(1.0F)
                        .fade(0.1F, 0.3F))

                .build();
    }
}
