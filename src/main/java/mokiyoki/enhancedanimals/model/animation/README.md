# Animation framework

Every genetic animal has a slightly different body: longer legs, a lower body, a bigger comb, no tail.
This framework lets you write an animation **once** and have it fit every one of those bodies.

Chickens and cows (including mooshrooms and mooblooms) are on it. Other animals still use their old `setupAnim` code until they are ported.

---

## The idea in one picture

```
 genes ──► Rig ──► rest pose ──► + layer ──► + layer ──► + layer ──► constraints & IK ──► model parts
            │        (where every                                         (legs fold to
            │         joint sits when                                      keep feet on
            │         doing nothing)                                       the ground)
            └─ measures (leg length, sit drop, body angle …)
```

1. The **rig** reads the genes and works out the **rest pose**: where every joint sits when the animal is doing nothing.
2. **Layers** each add a movement on top, as an *offset from the rest pose*.
3. The rig then applies **constraints** (parts that must follow other parts) and **IK** (legs bend so the feet stay where the animations put them).
4. The result is written to the model parts. Nothing is saved between frames except the layers' own timers.

Because every layer is relative to a rest pose that is built from the genes, the same "lower the head 30°" or "sit down"
works on a bantam, a creeper-legged hen and an upright game bird without any `if` statements.

---

## Words you will see

| Word | What it is | Where |
|---|---|---|
| `Joint` | A name for a body part, such as `NECK` or `WING_LEFT`. Animations only ever talk about joints. Each animal has its own enum of joints. | `Joint.java` (base), `chicken/ChickenJoint.java`, `cow/CowJoint.java` |
| `Skeleton` | Says which model part each joint is. Built once in the model constructor. | `Skeleton.java` |
| `Rig` | One animal's body: rest pose, measures, constraints, IK. One per entity. | `chicken/ChickenRig.java`, `cow/CowRig.java` |
| `Measure` | A body measurement any animation can read. Shared ones are in `BodyMeasure` (`LEG_LENGTH`, `SIT_DROP` …), and an animal can add its own. | `Measure.java` (base), `BodyMeasure.java`, `chicken/ChickenMeasure.java` |
| `Pose` | Position and rotation of every joint. Layers write into one. | `Pose.java` |
| `Animation` | A function `(rig, frame, play, pose)` that moves joints. | `Animation.java` |
| `Layer` | An animation plus *when* it plays, how it fades and how it blends. | `Layer.java` |
| `Playback` | The layer's own clock and random choices (`seconds()`, `side()`, `pick()` …). | `Playback.java` |
| `AnimationFrame` | What is happening this frame: time, movement, where the head looks, health. | `AnimationFrame.java` |
| `StateMachine` | The animal's stance, such as `STANDING`, `ASLEEP` or `BROODING`, with timed transitions. | `StateMachine.java` |
| `Animator` | The state machine plus the ordered list of layers. One per species. | `chicken/ChickenAnimations.java`, `cow/CowAnimations.java` |
| Clip | A keyframe animation (`AnimationDefinition`), in the same format Blockbench exports. | `keyframe/`, `chicken/ChickenClips.java` |
| Foot target | A *virtual* joint. Move it and the leg IK follows. Two legs: `FOOT_TARGET_LEFT/RIGHT`. Four legs: `FOOT_TARGET_FRONT_LEFT`, `..._FRONT_RIGHT`, `..._BACK_LEFT`, `..._BACK_RIGHT`. | `ChickenRig.constrain`, `CowRig.constrain` |

---

## Five rules

1. **Everything is an offset from the rest pose.** `pose.rotateX(NECK, 0.3F)` means "0.3 rad more than this bird's normal neck".
   If you really need an exact angle, use the `...To` methods: `pose.rotateXTo(BODY, 0.0F)` means "level, whatever the genes say".
2. **Move feet, not legs.** Write to the foot targets and lower or raise the body. The IK bends the legs to match.
   This is what makes sitting, lying down, scratching and walking work for every leg length.
   Foot targets are measured from where the foot normally stands, so they stay put on the ground when the body moves.
3. **Layers lower in the list win.** A layer overrides only the joint channels it touches.
   If a layer must keep a joint still even though it doesn't animate it, call `pose.hold(HEAD)`.
4. **Use measures, not magic numbers.** `rig.measure(BodyMeasure.SIT_DROP)` instead of `5.0F`.
5. **Never keep pose state yourself.** No saving `xRot` between frames, no `lerpTo`. Use `play.seconds()`, `play.ramp(...)` and
   layer fades for smooth movement. Everything is time-based, so it runs at the same speed at any frame rate.

Each animal's joints are its own: a chicken animation can only use `ChickenJoint`s. Using a `CowJoint` by mistake
fails straight away with a message such as `CowJoint.TAIL can't be used in a ChickenJoint pose`.

Units: model pixels, **+Y is down**, **-Z is forward** (towards the head), rotations in **radians**.
Inside clips, `degreeVec` takes degrees and `posVec` uses Blockbench's "up is +Y", exactly like vanilla.

---

## Recipe: add a new procedural animation

Say chickens should stretch their wings now and then.

**1. Write the movement** in `chicken/ChickenMoves.java`:

```java
public static void wingStretch(ChickenRig rig, AnimationFrame frame, Playback play, Pose pose) {
    float amount = play.envelope(0.4F, 0.6F);
    Joint wing = play.side() > 0 ? WING_RIGHT : WING_LEFT;
    pose.rotateZ(wing, play.side() * 1.2F * amount);
    pose.moveZ(FOOT_TARGET_LEFT, play.side() > 0 ? 0.0F : rig.shankLength() * 0.6F * amount);
}
```

**2. Add a layer** in `chicken/ChickenAnimations.java`, at the point in the list where it should win over the layers above it:

```java
.layer(Layer.of("wingStretch", ChickenMoves::wingStretch)
        .every(30.0F, 90.0F)
        .lasting(1.5F)
        .onlyIn(STANDING)
        .fade(0.3F, 0.4F))
```

**3. Try it:** `/animdebug play wingStretch` forces it on every chicken. Then `/animdebug lineup chicken` shows it on every leg and body type at once.

### Choosing when a layer plays

| Method | Means |
|---|---|
| `.whileTrue((rig, frame) -> ...)` | On for as long as the condition holds. |
| `.whileIn(ASLEEP)` | Shorthand for "while in this state". |
| `.playWhen((rig, frame) -> ...)` | Starts when the condition is true, then plays to the end. Needs a length from a clip or `.lasting(...)`. |
| `.every(min, max)` | Starts by itself after a random number of seconds. Needs `.lasting(...)`. |
| `.onlyWhen(...)` / `.onlyIn(...)` | Extra gates. If one closes while playing, the layer fades out. |
| `.lasting(s)` / `.lasting(min, max)` | Length in seconds, random between min and max. |
| `.fade(in, out)` | Seconds to blend in and out. This is what makes transitions smooth. |
| `.additive()` | Adds on top of whatever is there instead of replacing it. Good for breathing and twitches. |
| `.smoothed(rate)` | Softens a layer that follows something jumpy, such as head look. Higher is snappier. |
| `.randomSide()` | For clips: each time it starts, plays as authored or mirrored left ↔ right. Author one side only. |

### Handy `Playback` methods (inside an animation)

| Method | Gives |
|---|---|
| `play.seconds()` | Seconds since this layer started. |
| `play.progress()` | 0 to 1 over the layer's length. |
| `play.ramp(start, duration)` | Eased 0 to 1, starting at `start` seconds. Use it for "first turn, then bend". |
| `play.envelope(in, out)` | Eased 0 → 1 → 0 across the layer's length. |
| `play.side()` | +1 or -1, chosen randomly each time the layer starts. Use it for left or right. |
| `play.pick(n)` | A random option `0..n-1`, chosen each time the layer starts. |
| `play.between(a, b)` | A random number between a and b, fixed for this play. |
| `play.alternate(onMin, onMax, offMin, offMax)` | Flips between true and false at random intervals. |

### Handy `Pose` methods

| Method | Does |
|---|---|
| `move`, `moveX/Y/Z`, `rotate`, `rotateX/Y/Z` | Add to the joint (relative). |
| `moveTo`, `moveXTo…`, `rotateTo`, `rotateXTo…` | Set the joint to an exact value. |
| `towards(joint, channel, target, amount)` | Go `amount` (0 to 1) of the way to an exact value. Ideal with `play.ramp`. |
| `hold(joints...)` | Keep joints at rest, overriding layers above. |
| `x(j)`, `xRot(j)` … | Read the joint's current value. |
| `pose.rest()` | The rest pose, if you need to read it. |

`Chain.of(TAIL_BASE, TAIL_MID, TAIL).shares(3, 2, 1).rotateY(pose, angle)` spreads one rotation along several joints.

---

## Recipe: add a keyframe clip (or paste one from Blockbench)

Clips use the same classes and format as vanilla's later `AnimationDefinition`, so a Blockbench
**Export → Animations → Java (Mojang mappings)** pastes straight in:

```java
public static AnimationDefinition peckTwice() {
    return AnimationDefinition.Builder.withLength(1.0F)
            .addAnimation("bNeck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.25F, KeyframeAnimations.degreeVec(60.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();
}
```

* Import from `mokiyoki.enhancedanimals.model.animation.keyframe`, not from vanilla.
* Part names such as `"bNeck"` are looked up through the skeleton. You can also write `ChickenJoint.NECK` instead of a string.
* Make clips **methods**, not `static final` fields, so `/animdebug reload` picks up edits.
* Scale channels aren't supported. Delete them from the export.
* Extra interpolations: `SMOOTH` (eased) and `STEP` (snap).

Use a clip in a layer with `Layer.<ChickenRig>clip("peckTwice", ChickenClips.peckTwice())`.
Non-looping clips get their length automatically and hold their last frame.

**One-sided clips:** add `.randomSide()` to the layer and only animate one side. Each time it plays, it is either as written
or mirrored: `_LEFT` and `_RIGHT` joints swap, and sideways movement and Y/Z rotation flip. `CowClips.tailSwish()` works like this.

**Keyframes that depend on the body:** any keyframe value can be a lambda that reads the rig's measures:

```java
new Keyframe(2.5F, rig -> posVec(0.0F, -rig.measure(BodyMeasure.SIT_DROP), 0.0F), SMOOTH)
```

`ChickenClips.sitDown()` and `CowClips.lieDown()` use this, so every chicken and cow lowers exactly onto the ground.

---

## Recipe: add a state or a transition

States live in an enum such as `ChickenStance` or `CowStance`. Transitions are listed in `stances()` in the animator:

```java
.from(STANDING).to(ASLEEP).when((rig, frame) -> rig.sleeping && !frame.isMoving()).after(0.5F, 10.0F)
```

`after(min, max)` means the condition must hold for a random 0.5–10 s before switching.
Transitions are checked in order, and the first one that completes wins. Layers react with `.whileIn(...)` or `.onlyIn(...)`.

## Recipe: add a joint

1. Add a name to the animal's joint enum, e.g. `ChickenJoint`. Mark it `(true)` if it is virtual, meaning not a model part, like the foot targets.
2. Bind it in the model constructor: `.bind(ChickenJoint.MY_PART, myWrappedPart)`.
3. If its rest position depends on genes, set it in the rig's `buildRestPose`.

---

## Porting another animal (checklist)

1. `XJoint implements Joint`: an enum of the animal's joints, with foot targets marked `(true)`. Copy `CowJoint` and rename.
   Use the same names as other animals where the part is the same (`ROOT`, `BODY`, `NECK`, `HEAD`, `TAIL` …) so moves read alike.
   If the animal needs measures the shared `BodyMeasure` doesn't have, add an `XMeasure implements Measure` enum too.
2. `XRig extends Rig`: a constructor calling `super(XJoint.class)`,
   an `update(entity, modelData)` that copies phenotype values and live flags and sets the measures,
   plus `buildRestPose` (port the old "first frame" pose code here) and `constrain` for parts that follow others and for IK.
3. `XAnimations.build()`: a state machine plus layers. Reuse `moves/` (`BipedWalk`, `QuadrupedWalk`, `WingFlap`) and write new shared moves there.
   Shared moves are told which joints to move, e.g. `QuadrupedWalk.create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT)`.
   Sheep, pigs, goats, llamas and horses can start from `CowRig`: four two-part legs with the same IK.
4. Register it in `ModAnimators`.
5. In the model data, keep an `AnimatorState<XRig>` and override `animatorState()` so the debug panel can see it.
6. In the model: build a `new Skeleton(XJoint.class)` in the constructor, and make `setupAnim` call `rig.update(...)` then `ModAnimators.X.get().animate(...)`.
   Delete the old `saveAnimationValues` and `readInitialAnimationValues`.
7. Wrap `gaRender` in `SkeletonRecorder.begin(...)` / `SkeletonRecorder.end()` so the skeleton view works.
8. `XLineup extends AnimalLineup` in `mokiyoki.enhancedanimals.debug`, with the body variants, and add it to `AnimalLineup.ALL`.
   `/animdebug lineup x` then works by itself.

Parts that never move once the genes are known, such as cow horn segments, mushrooms and saddle pieces, don't need to be joints.
Set them directly in the model, from the phenotype, every frame (see `ModelEnhancedCow.shapeHorns`).

Look at `ModelEnhancedChicken.setupAnim` or `ModelEnhancedCow.setupAnim` for the whole thing in about 20 lines.

---

## Debug tools

All `/animdebug` commands are client-side. Run `/animdebug` on its own for the list.

| Command | What it does |
|---|---|
| `/animdebug skeleton` | Draws every joint through the body: white bones, red/green/blue X/Y/Z axes, and yellow crosses for IK hips and foot targets. |
| `/animdebug labels` | Writes joint names on the animal you look at. |
| `/animdebug panel` | Shows the looked-at animal's state, every layer's weight and time, its measures and its traits. |
| `/animdebug speed 0.25` | Slow motion, or fast-forward with a value above 1. |
| `/animdebug pause` / `resume` | Freezes animation time so you can inspect a pose. |
| `/animdebug play <layer>` | Forces a layer on for every animal that has it. Tab completes. |
| `/animdebug state <state>` | Forces a state, e.g. `ASLEEP` (works for chickens and cows). |
| `/animdebug stop` | Releases forced layers and states. |
| `/animdebug lineup chicken` | Spawns a row of chickens that share one genome but differ in body: long legs, creeper legs, upright, level, bantam, crested, rumpless, a rooster, a chick and so on. They don't walk away. Needs cheats. |
| `/animdebug lineup cow` | The same for cows: a bull, a calf, dwarfs, polled, long horns, wide and narrow bodies, a hump, floppy and small ears, hairy. |
| `/animdebug lineup clear` | Removes them. |
| `/animdebug reload` | Rebuilds every animator. |
| `/animdebug off` | Turns everything off. |

### Live editing loop

1. Start the client from IntelliJ in **Debug** mode.
2. Edit a move, clip or layer setting.
3. **Build → Recompile** the file (or Ctrl+Shift+F9). IntelliJ hot-swaps the change in.
4. `/animdebug reload`, then `/animdebug play <layer>` in front of a lineup.

Changing method bodies always hot-swaps. Adding new methods or lambdas needs the JetBrains Runtime (enhanced class redefinition) or a restart.

---

## Chicken reference

**States:** `STANDING` → `ASLEEP` (after 0.5–10 s of sleeping while still), and any → `BROODING` (brooding and not moving).

**Layers, in order (later wins):**

| Layer | Plays | Moves |
|---|---|---|
| `walk` | while moving, standing | Foot targets stride and lift, body crouches and bobs. IK does the legs. |
| `look` | while the head has a look target | Neck and head follow the look, alternating two-eye and one-eye looking. |
| `flap` | in the air or running fast | Wings beat. |
| `hurtTail` | while hurt | Tail droops. |
| `tailWiggle` | every 50–150 s | Tail shakes. |
| `sit` (clip) | in `ASLEEP` | Body settles to the ground (uses `SIT_DROP`). |
| `brood` | in `BROODING` | Body lowers and shuffles, wings fluff out. |
| `sleepHead` | while sleeping and sat down | Head tucks to a random side, tail droops. |
| `graze` | when grazing (5 s) | Scratch the ground with alternating feet, then peck. |
| `preen` | while preening (1.5–5.5 s each) | Preens belly, wing, oil gland or tail, on a random side. |
| `crow` (clip) | when crowing (6 s) | Stretch up, beak open. |
| `crowFlap` | first second of a crow | Wings beat. |

**Joints:** `ChickenJoint`.

**Measures:** `BodyMeasure.HEIGHT`, `LEG_LENGTH` (shank), `SIT_DROP`, `GROWTH`, and `ChickenMeasure.BODY_ANGLE`, `NECK_ANGLE`, `WING_ANGLE`, `TAIL_ANGLE`.
Chicken-only traits are fields on `ChickenRig` (`phenotype`, `female`, `brooding`, `crowTick`, `hasTail()` …).

---

## Cow reference

Used by cows, mooshrooms and mooblooms.

**States:** `STANDING` → `ASLEEP` (after 0.5–10 s of sleeping while still), and back when it wakes or moves.

**Layers, in order (later wins):**

| Layer | Plays | Moves |
|---|---|---|
| `walk` | while moving, standing | `QuadrupedWalk` in a four-beat `WALK` gait: hooves stride and lift, body lowers slightly. IK does the legs. |
| `walkTail` | while moving | Tail sways with the stride. |
| `look` | while the head has a look target | Neck and head share the turn, the hump follows. |
| `graze` | when grazing (4.5 s) | Head goes down 2 s in, then chews. |
| `earTwitch` | every 1.5–31.5 s, standing | One ear flicks. |
| `sleepEarTwitch` | every 1.5–61.5 s, asleep | The same, less often. |
| `tailSwish` (clip) | every 4–30 s, standing | Tail flicks to one side (`randomSide`). |
| `lieDown` (clip) | in `ASLEEP` | Body lowers by `SIT_DROP`, front hooves tuck back, then back hooves tuck forward. |
| `restHead` | in `ASLEEP` | Neck and head turn to a random side. |

**Joints** (`CowJoint`): `ROOT`, `BODY`, `HUMP`, `NECK`, `HEAD`, `JAW`, `EAR_LEFT/RIGHT`, `HORNS`,
`UPPER_LEG_FRONT_LEFT` … `UPPER_LEG_BACK_RIGHT`, `LOWER_LEG_FRONT_LEFT` … `LOWER_LEG_BACK_RIGHT`,
`TAIL_ROOT`, `TAIL_BASE`, `TAIL_MID`, `TAIL`, `TAIL_TIP`, and the four foot targets.
Legs hang from `ROOT`, not `BODY`, so move `ROOT` to raise or lower the whole cow.
Front knees bend forward and back hocks bend backward.

**Measures** (`BodyMeasure` only): `HEIGHT` (standing `ROOT` y), `LEG_LENGTH` (10, or 8 for dwarfs), `SIT_DROP` (how far `ROOT` drops to lie down), `GROWTH`.
Cow-only traits are fields on `CowRig` (`phenotype`, `sleeping`, `grazing`, `hornGrowth`, `upperLegLength()` …).
