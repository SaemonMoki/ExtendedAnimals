package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.debug.AnimationDebug;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Animator<R extends AnimalRig> {
    private static final float MAX_STEP_SECONDS = 0.25F;

    private final String name;
    private final StateMachine<R> states;
    private final List<AnimationRule<R>> rules;

    private Animator(String name, StateMachine<R> states, List<AnimationRule<R>> rules) {
        this.name = name;
        this.states = states;
        this.rules = rules;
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

    public Pose animate(AnimationInstance<R> state, ModelPartLinks partLinks, LivingEntity entity, float ageInTicks, float limbSwing, float limbSwingAmount, float netHeadYaw, float headPitch, boolean layersEnabled) {
        if (state.animator != this) {
            if (partLinks.jointType() != state.body.joints()) {
                throw new IllegalArgumentException("Animator '" + this.name + "' got a " + partLinks.jointType().getSimpleName() + " part links but its body uses " + state.body.joints().getSimpleName());
            }
            state.resetFor(this);
        }

        float deltaSeconds = Float.isNaN(state.lastAge) ? 0.0F : Mth.clamp((ageInTicks - state.lastAge) / 20.0F, 0.0F, MAX_STEP_SECONDS);
        state.lastAge = ageInTicks;
        deltaSeconds *= AnimationDebug.timeScale();
        state.clock += deltaSeconds;

        if (AnimationDebug.wantsFakeWalk() && limbSwingAmount < 0.01F) {
            state.fakeLimbSwing += deltaSeconds * 20.0F * AnimationDebug.FAKE_WALK_SWING_AMOUNT;
            limbSwing = state.fakeLimbSwing;
            limbSwingAmount = AnimationDebug.FAKE_WALK_SWING_AMOUNT;
        }

        R body = state.body;
        AnimalStatus status = state.status;
        status.update(entity, state.clock, deltaSeconds, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        status.setSkeleton(partLinks);

        if (state.machine != null) {
            Enum<?> forced = AnimationDebug.forcedState(this.states.states());
            if (forced != null) {
                state.machine.force(forced);
            }
            state.machine.update(body, status, deltaSeconds);
            status.setState(state.machine.current(), state.machine.secondsInState());
        }

        body.clearDebugPoints();
        state.rest.clear();
        partLinks.writeModelDefaults(state.rest);
        body.buildRestPose(state.rest);
        state.result.copyFrom(state.rest);

        if (layersEnabled) {
            for (int i = 0; i < this.rules.size(); i++) {
                AnimationRule<R> rule = this.rules.get(i);
                PlayProgress play = state.progress.get(i);
                updatePlayback(rule, play, body, status, deltaSeconds);
                float weight = play.weight();
                if (weight <= 0.0F) {
                    state.smoothed.set(i, null);
                    continue;
                }
                state.scratch.clear();
                rule.move().animate(body, status, play, state.scratch);
                Pose source = state.scratch;
                if (rule.smoothing() > 0.0F) {
                    Pose smooth = state.smoothed.get(i);
                    if (smooth == null) {
                        smooth = Pose.changesFrom(state.rest);
                        smooth.copyFrom(state.scratch);
                        state.smoothed.set(i, smooth);
                    } else {
                        smooth.smoothTowards(state.scratch, AnimMath.smoothingFactor(rule.smoothing(), deltaSeconds));
                    }
                    source = smooth;
                }
                state.result.blendOver(source, state.rest, weight, rule.mixMode());
            }
        }

        body.fitLegsToGround(state.result, state.rest, status);
        partLinks.apply(state.result);
        return state.result;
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
                    if (play.nextScheduledStart() < 0.0F) {
                        play.scheduleNextStart(status.seconds() + AnimMath.lerp(rule.everyMin(), rule.everyMax(), play.random().nextFloat()));
                    }
                    if (gates && (forced || status.seconds() >= play.nextScheduledStart())) {
                        startWithLength(rule, play);
                        play.scheduleNextStart(-1.0F);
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

    public static final class Builder<R extends AnimalRig> {
        private final String name;
        private StateMachine<R> states;
        private final List<AnimationRule<R>> rules = new ArrayList<>();

        private Builder(String name) {
            this.name = name;
        }

        public Builder<R> states(StateMachine<R> states) {
            this.states = states;
            return this;
        }

        public Builder<R> rule(AnimationRule<R> rule) {
            for (AnimationRule<R> existing : this.rules) {
                if (existing.name().equals(rule.name())) {
                    throw new IllegalArgumentException("Two rules are both named '" + rule.name() + "' in animator " + this.name);
                }
            }
            this.rules.add(rule);
            return this;
        }

        public Animator<R> build() {
            return new Animator<>(this.name, this.states, Collections.unmodifiableList(new ArrayList<>(this.rules)));
        }
    }
}
