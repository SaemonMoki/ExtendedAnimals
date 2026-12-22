package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.debug.AnimationDebug;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Animator<R extends AnimalRig> {
    private static final float MAX_STEP_SECONDS = 0.25F;
    private static final float MAX_SCALED_SWING_PER_TICK = 1.0F;
    private static final float LIMB_SWING_JUMP = 5.0F;

    private final String name;
    private final StateMachine<R> states;
    private final List<AnimationRule<R>> rules;
    private final float limbSwingScale;

    private Animator(String name, StateMachine<R> states, List<AnimationRule<R>> rules, float limbSwingScale) {
        this.name = name;
        this.states = states;
        this.rules = rules;
        this.limbSwingScale = limbSwingScale;
    }

    public static <R extends AnimalRig> Builder<R> builder(String name) {
        return new Builder<>(name);
    }

    public String name() {
        return this.name;
    }

    public StateMachine<R> states() {
        return this.states;
    }

    public List<AnimationRule<R>> rules() {
        return this.rules;
    }

    public Pose animate(AnimationInstance<R> instance, ModelPartLinks partLinks, LivingEntity entity, float ageInTicks, float limbSwing, float limbSwingAmount, float netHeadYaw, float headPitch, boolean layersEnabled) {
        if (instance.animator != this) {
            instance.resetFor(this);
        }

        //real time since the last frame, capped so a lag spike doesn't make everything jump
        float deltaSeconds = Float.isNaN(instance.lastAge) ? 0.0F : Mth.clamp((ageInTicks - instance.lastAge) / 20.0F, 0.0F, MAX_STEP_SECONDS);
        float deltaTicks = deltaSeconds * 20.0F;
        instance.lastAge = ageInTicks;
        deltaSeconds *= AnimationDebug.timeScale();
        instance.clock += deltaSeconds;

        float fakeSwingAmount = AnimationDebug.fakeSwingAmount();
        if (fakeSwingAmount > 0.0F && limbSwingAmount < 0.01F) {
            instance.fakeLimbSwing += deltaSeconds * 20.0F * fakeSwingAmount;
            limbSwing = instance.fakeLimbSwing;
            limbSwingAmount = fakeSwingAmount;
        } else if (this.limbSwingScale != 1.0F) {
            limbSwing = scaledLimbSwing(instance, limbSwing, deltaTicks);
            limbSwingAmount = Math.min(limbSwingAmount * this.limbSwingScale, MAX_SCALED_SWING_PER_TICK);
        }

        R body = instance.body;
        AnimalStatus status = instance.status;
        status.update(entity, instance.clock, deltaSeconds, AnimMath.clampTo0and1(ageInTicks - entity.tickCount), limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        status.setPartLinks(partLinks);

        if (instance.machine != null) {
            Enum<?> forced = AnimationDebug.forcedState(this.states.states());
            if (forced != null) {
                instance.machine.force(forced);
            }
            instance.machine.update(body, status, deltaSeconds);
            status.setState(instance.machine.current(), instance.machine.secondsInState());
        }

        body.clearDebugPoints();
        if (body.isRestPoseDirty() || instance.restBuiltFor != partLinks) {
            instance.rest.clear();
            partLinks.writeModelDefaults(instance.rest);
            body.buildRestPose(instance.rest);
            instance.restBuiltFor = partLinks;
            body.clearRestPoseDirty();
        }
        instance.result.copyFrom(instance.rest);

        if (layersEnabled) {
            for (int i = 0; i < this.rules.size(); i++) {
                AnimationRule<R> rule = this.rules.get(i);
                PlayProgress play = instance.progress.get(i);
                updatePlayback(rule, play, body, status, deltaSeconds);
                float weight = play.weight();
                if (weight <= 0.0F) {
                    instance.smoothed.set(i, null);
                    continue;
                }
                instance.scratch.clear();
                rule.move().animate(body, status, play, instance.scratch);
                Pose source = instance.scratch;
                if (rule.smoothing() > 0.0F) {
                    Pose smooth = instance.smoothed.get(i);
                    if (smooth == null) {
                        smooth = Pose.changesFrom(instance.rest);
                        smooth.copyFrom(instance.scratch);
                        instance.smoothed.set(i, smooth);
                    } else {
                        smooth.smoothTowards(instance.scratch, AnimMath.smoothingFactor(rule.smoothing(), deltaSeconds));
                    }
                    source = smooth;
                }
                instance.result.blendOver(source, instance.rest, weight, rule.mixMode());
            }
        }

        body.fitLegsToGround(instance.result, instance.rest, status);
        partLinks.apply(instance.result);
        return instance.result;
    }

    private float scaledLimbSwing(AnimationInstance<R> instance, float limbSwing, float deltaTicks) {
        float advanced = limbSwing - instance.lastRawLimbSwing;
        if (!Float.isNaN(instance.lastRawLimbSwing) && advanced >= 0.0F && advanced < LIMB_SWING_JUMP) {
            instance.scaledLimbSwing += Math.min(advanced * this.limbSwingScale, MAX_SCALED_SWING_PER_TICK * deltaTicks);
        }
        instance.lastRawLimbSwing = limbSwing;
        return instance.scaledLimbSwing;
    }

    private void updatePlayback(AnimationRule<R> rule, PlayProgress play, R body, AnimalStatus status, float deltaSeconds) {
        boolean forced = AnimationDebug.isForced(rule.name());
        boolean gates = forced || rule.gatesOpen(body, status);

        switch (rule.mode()) {
            case PLAY_WHILE -> {
                boolean active = gates && (forced || rule.triggered(body, status));
                if (active && !play.isPlaying()) {
                    if (play.rawWeight() <= 0.0F) {
                        play.start(Float.POSITIVE_INFINITY);
                    } else {
                        play.resume();
                    }
                } else if (!active && play.isPlaying()) {
                    play.stop();
                }
            }
            case START_WHEN -> {
                if (!play.isPlaying()) {
                    if (gates && (forced || rule.triggered(body, status))) {
                        startWithLength(rule, play);
                    }
                } else if (!gates || play.isFinished() || (Float.isInfinite(play.length()) && !rule.triggered(body, status))) {
                    play.stop();
                }
            }
            case START_EVERY -> {
                if (!play.isPlaying()) {
                    if (play.nextStart() < 0.0F) {
                        play.setNextStart(status.seconds() + Mth.randomBetween(play.random(), rule.everyMin(), rule.everyMax()));
                    }
                    if (gates && (forced || status.seconds() >= play.nextStart())) {
                        startWithLength(rule, play);
                        play.setNextStart(-1.0F);
                    }
                } else if (!gates || play.isFinished()) {
                    play.stop();
                }
            }
        }

        float target = play.isPlaying() ? 1.0F : 0.0F;
        float raw = play.rawWeight();
        if (raw < target) {
            raw = rule.fadeInSeconds() <= 0.0F ? 1.0F : Math.min(1.0F, raw + deltaSeconds / rule.fadeInSeconds());
        } else if (raw > target) {
            raw = rule.fadeOutSeconds() <= 0.0F ? 0.0F : Math.max(0.0F, raw - deltaSeconds / rule.fadeOutSeconds());
        }
        play.setWeight(raw);

        if (play.isPlaying() || raw > 0.0F) {
            play.advance(deltaSeconds);
        }
    }

    private void startWithLength(AnimationRule<R> rule, PlayProgress play) {
        play.start(Float.POSITIVE_INFINITY);
        play.setLength(rule.rollLength(play.randomValue()));
    }

    public static class Builder<R extends AnimalRig> {
        private final String name;
        private StateMachine<R> states;
        private final List<AnimationRule<R>> rules = new ArrayList<>();
        private float limbSwingScale = 1.0F;

        private Builder(String name) {
            this.name = name;
        }

        public Builder<R> states(StateMachine<R> states) {
            this.states = states;
            return this;
        }

        public Builder<R> limbSwingScale(float limbSwingScale) {
            this.limbSwingScale = limbSwingScale;
            return this;
        }

        public Builder<R> rule(AnimationRule<R> rule) {
            this.rules.add(rule);
            return this;
        }

        public Animator<R> build() {
            return new Animator<>(this.name, this.states, Collections.unmodifiableList(new ArrayList<>(this.rules)), this.limbSwingScale);
        }
    }
}
