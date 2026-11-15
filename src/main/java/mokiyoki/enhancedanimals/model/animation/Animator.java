package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.debug.AnimationDebug;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Animator<R extends Rig> {
    private static final float MAX_STEP_SECONDS = 0.25F;

    private final String name;
    private final StateMachine<R> states;
    private final List<Layer<R>> layers;

    private Animator(String name, StateMachine<R> states, List<Layer<R>> layers) {
        this.name = name;
        this.states = states;
        this.layers = layers;
    }

    public static <R extends Rig> Builder<R> builder(String name) {
        return new Builder<>(name);
    }

    public String name() {
        return this.name;
    }

    public StateMachine<R> states() {
        return this.states;
    }

    public List<Layer<R>> layers() {
        return this.layers;
    }

    public Pose animate(AnimatorState<R> state, Skeleton skeleton, LivingEntity entity, float ageInTicks, float limbSwing, float limbSwingAmount, float netHeadYaw, float headPitch, boolean layersEnabled) {
        if (state.animator != this) {
            if (skeleton.jointType() != state.rig.joints()) {
                throw new IllegalArgumentException("Animator '" + this.name + "' got a " + skeleton.jointType().getSimpleName() + " skeleton but its rig uses " + state.rig.joints().getSimpleName());
            }
            state.resetFor(this);
        }

        float deltaSeconds = Float.isNaN(state.lastAge) ? 0.0F : Mth.clamp((ageInTicks - state.lastAge) / 20.0F, 0.0F, MAX_STEP_SECONDS);
        state.lastAge = ageInTicks;
        deltaSeconds *= AnimationDebug.timeScale();
        state.clock += deltaSeconds;

        R rig = state.rig;
        AnimationFrame frame = state.frame;
        frame.update(entity, state.clock, deltaSeconds, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        frame.setSkeleton(skeleton);

        if (state.machine != null) {
            Enum<?> forced = AnimationDebug.forcedState(this.states.states());
            if (forced != null) {
                state.machine.force(forced);
            }
            state.machine.update(rig, frame, deltaSeconds);
            frame.setState(state.machine.current(), state.machine.secondsInState());
        }

        rig.clearDebugPoints();
        state.rest.clear();
        skeleton.writeModelDefaults(state.rest);
        rig.buildRestPose(state.rest);
        state.result.copyFrom(state.rest);

        if (layersEnabled) {
            for (int i = 0; i < this.layers.size(); i++) {
                Layer<R> layer = this.layers.get(i);
                Playback play = state.playbacks.get(i);
                updatePlayback(layer, play, rig, frame, deltaSeconds);
                float weight = play.weight();
                if (weight <= 0.0F) {
                    state.smoothed.set(i, null);
                    continue;
                }
                state.scratch.clear();
                layer.animation().animate(rig, frame, play, state.scratch);
                Pose source = state.scratch;
                if (layer.smoothing() > 0.0F) {
                    Pose smooth = state.smoothed.get(i);
                    if (smooth == null) {
                        smooth = Pose.offsetsFrom(state.rest);
                        smooth.copyFrom(state.scratch);
                        state.smoothed.set(i, smooth);
                    } else {
                        smooth.smoothTowards(state.scratch, AnimMath.smoothingFactor(layer.smoothing(), deltaSeconds));
                    }
                    source = smooth;
                }
                state.result.blendOver(source, state.rest, weight, layer.blend());
            }
        }

        rig.constrain(state.result, state.rest, frame);
        skeleton.apply(state.result);
        return state.result;
    }

    private void updatePlayback(Layer<R> layer, Playback play, R rig, AnimationFrame frame, float deltaSeconds) {
        boolean forced = AnimationDebug.isForced(layer.name());
        boolean gates = forced || layer.gatesOpen(rig, frame);

        switch (layer.mode()) {
            case WHILE_TRUE -> {
                boolean active = gates && (forced || layer.triggered(rig, frame));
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
            case PLAY_WHEN -> {
                if (!play.isPlaying()) {
                    if (gates && (forced || layer.triggered(rig, frame))) {
                        startWithLength(layer, play);
                    }
                } else if (!gates || play.isFinished() || (Float.isInfinite(play.length()) && !layer.triggered(rig, frame))) {
                    play.stop();
                }
            }
            case EVERY -> {
                if (!play.isPlaying()) {
                    if (play.nextScheduledStart() < 0.0F) {
                        play.scheduleNextStart(frame.seconds() + AnimMath.lerp(layer.everyMin(), layer.everyMax(), play.random().nextFloat()));
                    }
                    if (gates && (forced || frame.seconds() >= play.nextScheduledStart())) {
                        startWithLength(layer, play);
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
            raw = layer.fadeInSeconds() <= 0.0F ? 1.0F : Math.min(1.0F, raw + deltaSeconds / layer.fadeInSeconds());
        } else if (raw > target) {
            raw = layer.fadeOutSeconds() <= 0.0F ? 0.0F : Math.max(0.0F, raw - deltaSeconds / layer.fadeOutSeconds());
        }
        play.setWeight(raw);

        if (play.isPlaying() || raw > 0.0F) {
            play.advance(deltaSeconds);
        }
    }

    private void startWithLength(Layer<R> layer, Playback play) {
        play.start(Float.POSITIVE_INFINITY);
        play.setLength(layer.rollLength(play.roll()));
    }

    public static final class Builder<R extends Rig> {
        private final String name;
        private StateMachine<R> states;
        private final List<Layer<R>> layers = new ArrayList<>();

        private Builder(String name) {
            this.name = name;
        }

        public Builder<R> states(StateMachine<R> states) {
            this.states = states;
            return this;
        }

        public Builder<R> layer(Layer<R> layer) {
            for (Layer<R> existing : this.layers) {
                if (existing.name().equals(layer.name())) {
                    throw new IllegalArgumentException("Two layers are both named '" + layer.name() + "' in animator " + this.name);
                }
            }
            this.layers.add(layer);
            return this;
        }

        public Animator<R> build() {
            return new Animator<>(this.name, this.states, Collections.unmodifiableList(new ArrayList<>(this.layers)));
        }
    }
}
