# Animation framework

Every genetic animal has a slightly different body: longer legs, a lower body, a bigger comb, no tail.
This framework lets you write an animation **once** and have it fit every one of those bodies.

Chickens, cows (including mooshrooms and mooblooms), pigs, sheep, llamas, turtles, axolotls and rabbits are on it. Horses still use their old `setupAnim` code until they are ported.

---

## The idea in one picture

```
 genes ──► AnimalBody ──► rest pose ──► + rule ──► + rule ──► + rule ──► fit legs to ground ──► model parts
               │           (where every                                    (legs fold to
               │            joint sits when                                 keep feet on
               │            doing nothing)                                  the ground)
               └─ measurements (leg length, sit drop, body angle …)
```

1. The **body** reads the genes and works out the **rest pose**: where every joint sits when the animal is doing nothing.
2. **Animation rules** each add a move on top, as a *change from the rest pose*.
3. The body then **fits the legs to the ground** (parts that must follow other parts, and IK so the feet stay where the moves put them).
4. The result is copied onto the model parts. Nothing is saved between frames except each rule's own timer.

Because every rule is relative to a rest pose that is built from the genes, the same "lower the head 30°" or "sit down"
works on a bantam, a creeper-legged hen and an upright game bird without any `if` statements.

---

## Words you will see

| Word | What it is | Where |
|---|---|---|
| `Joint` | A name for a body part, such as `NECK` or `WING_LEFT`. Moves only ever talk about joints. Each animal has its own enum of joints. | `Joint.java` (base), `chicken/ChickenJoint.java`, `cow/CowJoint.java`, `pig/PigJoint.java`, `sheep/SheepJoint.java`, `llama/LlamaJoint.java`, `turtle/TurtleJoint.java`, `axolotl/AxolotlJoint.java`, `rabbit/RabbitJoint.java` |
| `ModelPartLinks` | Says which model part each joint is, and copies the finished pose onto them. Built once in the model constructor. | `ModelPartLinks.java` |
| `AnimalRig` | One animal's body: rest pose, measurements, leg fitting. One per entity. | `AnimalRig.java` (base), `chicken/ChickenRig.java`, `cow/CowRig.java`, `pig/PigRig.java`, `sheep/SheepRig.java`, `llama/LlamaRig.java`, `turtle/TurtleRig.java`, `axolotl/AxolotlRig.java`, `rabbit/RabbitRig.java` |
| `Measurement` | A number worked out from the genes that any move can read. Shared ones are in `CommonMeasurement` (`LEG_LENGTH`, `SIT_DROP` …), and an animal can add its own. | `Measurement.java` (base), `CommonMeasurement.java`, `chicken/ChickenMeasurement.java`, `pig/PigMeasurement.java`, `sheep/SheepMeasurement.java`, `llama/LlamaMeasurement.java` |
| `Pose` | Position and rotation of every joint. Moves write into one. | `Pose.java` |
| `Motion` | One of the six things a joint can do: `MOVE_X/Y/Z`, `ROTATE_X/Y/Z`. | `Motion.java` |
| `Move` | A function `(body, status, play, pose)` that moves joints. | `Move.java` |
| `AnimationRule` | A move plus *when* it plays, how it fades and how it mixes with the rules before it. | `AnimationRule.java` |
| `MixMode` | `REPLACE` (default) or `ADD_ON_TOP`. | `MixMode.java` |
| `PlayProgress` | The rule's own clock and random choices (`seconds()`, `chosenSide()`, `randomChoice()` …). | `PlayProgress.java` |
| `AnimalStatus` | What the animal is doing this frame: time, movement, where the head looks, health, current state. | `AnimalStatus.java` |
| `StateMachine` | The animal's state, such as `STANDING`, `ASLEEP` or `BROODING`, with timed transitions. | `StateMachine.java`, `chicken/ChickenState.java`, `cow/CowState.java`, `pig/PigState.java`, `sheep/SheepState.java`, `llama/LlamaState.java`, `turtle/TurtleState.java` |
| `Animator` | The state machine plus the ordered list of rules. One per species. | `chicken/ChickenAnimations.java`, `cow/CowAnimations.java`, `pig/PigAnimations.java`, `sheep/SheepAnimations.java`, `llama/LlamaAnimations.java`, `turtle/TurtleAnimations.java`, `axolotl/AxolotlAnimations.java`, `rabbit/RabbitAnimations.java` |
| `AnimationInstance` | One animal's running copy of an animator: its body, timers and last pose. Kept in the model data. | `AnimationInstance.java` |
| `KeyframeClip` | A keyframe animation, in the same format Blockbench exports. | `keyframe/`, `chicken/ChickenClips.java`, `cow/CowClips.java`, `pig/PigClips.java`, `sheep/SheepClips.java`, `llama/LlamaClips.java` |
| Foot target | A *virtual* joint. Move it and the leg IK follows. Two legs: `FOOT_TARGET_LEFT/RIGHT`. Four legs: `FOOT_TARGET_FRONT_LEFT`, `..._FRONT_RIGHT`, `..._BACK_LEFT`, `..._BACK_RIGHT`. | `ChickenBody.fitLegsToGround`, `CowBody.fitLegsToGround`, `PigRig.fitLegsToGround` |

---

## Five rules

1. **Everything is a change from the rest pose.** `pose.rotateX(NECK, 0.3F)` means "0.3 rad more than this bird's normal neck".
   If you really need an exact angle, use the `...To` methods: `pose.rotateXTo(BODY, 0.0F)` means "level, whatever the genes say".
2. **Move feet, not legs.** Write to the foot targets and lower or raise the body. The IK bends the legs to match.
   This is what makes sitting, lying down, scratching and walking work for every leg length.
   Foot targets are measured from where the foot normally stands, so they stay put on the ground when the body moves.
3. **Rules lower in the list win.** A rule replaces only the joint motions it touches.
   If a rule must keep a joint still even though it doesn't move it, call `pose.takeOver(HEAD)`.
4. **Use measurements, not magic numbers.** `body.measurement(CommonMeasurement.SIT_DROP)` instead of `5.0F`.
5. **Never keep pose state yourself.** No saving `xRot` between frames, no `lerpTo`. Use `play.seconds()`, `play.ramp(...)` and
   rule fades for smooth movement. Everything is time-based, so it runs at the same speed at any frame rate.

Each animal's joints are its own: a chicken move can only use `ChickenJoint`s. Using a `CowJoint` by mistake
fails straight away with a message such as `CowJoint.TAIL can't be used in a ChickenJoint pose`.

Units: model pixels, **+Y is down**, **-Z is forward** (towards the head), rotations in **radians**.
Inside clips, `degreeVec` takes degrees and `posVec` uses Blockbench's "up is +Y", exactly like vanilla.

---

## Recipe: add a new procedural move

Say chickens should stretch their wings now and then.

**1. Write the move** in `chicken/ChickenMoves.java`:

```java
public static void wingStretch(ChickenBody body, AnimalStatus status, PlayProgress play, Pose pose) {
    float amount = play.fadeInOut(0.4F, 0.6F);
    Joint wing = play.chosenSide() > 0 ? WING_RIGHT : WING_LEFT;
    pose.rotateZ(wing, play.chosenSide() * 1.2F * amount);
    pose.moveZ(FOOT_TARGET_LEFT, play.chosenSide() > 0 ? 0.0F : body.shankLength() * 0.6F * amount);
}
```

**2. Add a rule** in `chicken/ChickenAnimations.java`, at the point in the list where it should win over the rules above it:

```java
.rule(AnimationRule.of("wingStretch", ChickenMoves::wingStretch)
        .startEvery(30.0F, 90.0F)
        .forSeconds(1.5F)
        .allowOnlyIn(STANDING)
        .fade(0.3F, 0.4F))
```

**3. Try it:** `/animdebug play wingStretch` forces it on every chicken. Then `/animdebug lineup chicken` shows it on every leg and body type at once.

### Choosing when a rule plays

| Method | Means |
|---|---|
| `.playWhile((body, status) -> ...)` | Playing for as long as the condition holds. |
| `.playWhileIn(ASLEEP)` | Playing for as long as the animal is in this state. |
| `.startWhen((body, status) -> ...)` | Starts once when the condition becomes true, then plays to the end. Needs a length from a clip or `.forSeconds(...)`. |
| `.startEvery(min, max)` | Starts by itself after a random number of seconds. Needs `.forSeconds(...)`. |
| `.allowOnlyWhen(...)` / `.allowOnlyIn(...)` | Gates only: they never start anything. If one closes while playing, the rule fades out. |
| `.forSeconds(s)` / `.forSeconds(min, max)` | How long one play lasts, random between min and max. |
| `.fade(in, out)` | Seconds to blend in and out. This is what makes transitions smooth. |
| `.addOnTop()` | Adds on top of whatever is there instead of replacing it. Good for breathing and twitches. |
| `.smoothed(rate)` | The rule's output chases its target instead of jumping to it. Good for following something jumpy, such as head look. Higher catches up faster. |
| `.randomlyMirrored()` | For clips: each time it starts, plays as authored or mirrored left ↔ right. Author one side only. |

### Handy `PlayProgress` methods (inside a move)

| Method | Gives |
|---|---|
| `play.seconds()` | Seconds since this rule started. |
| `play.progress()` | 0 to 1 over the rule's length. |
| `play.ramp(start, duration)` | Eased 0 to 1, starting at `start` seconds. Use it for "first turn, then bend". |
| `play.window(start, rise, end, fall)` | Eased 0 → 1 → 0: rises over `rise` seconds from `start`, falls over `fall` seconds so it reaches 0 at `end`. Use it to stage the phases of a move. |
| `play.fadeInOut(in, out)` | Eased 0 → 1 → 0 across the rule's length. |
| `play.chosenSide()` | +1 or -1, chosen randomly each time the rule starts. Use it for left or right. |
| `play.randomChoice(n)` | A random option `0..n-1`, chosen each time the rule starts. |
| `play.randomValue()` | A random number from 0 to 1, fixed for this play. |
| `play.between(a, b)` | A random number between a and b, fixed for this play. |
| `play.switchOnAndOffRandomly(onMin, onMax, offMin, offMax)` | Flips between true and false at random intervals. |

### Handy `Pose` methods

| Method | Does |
|---|---|
| `move`, `moveX/Y/Z`, `rotate`, `rotateX/Y/Z` | Add to the joint (relative). |
| `moveTo`, `moveXTo…`, `rotateTo`, `rotateXTo…` | Set the joint to an exact value. |
| `lerpTowards(joint, motion, target, fraction)` | Go `fraction` (0 to 1) of the way to an exact value. Ideal with `play.ramp`. |
| `takeOver(joints...)` / `takeOverRotation(joints...)` | Claim joints without moving them, so earlier rules can't move them either. |
| `x(j)`, `xRot(j)` … | Read the joint's current value. |
| `pose.rest()` | The rest pose, if you need to read it. |

`JointChain.of(TAIL_BASE, TAIL_MID, TAIL).shares(3, 2, 1).rotateY(pose, angle)` spreads one rotation along several joints.

---

## Recipe: add a keyframe clip (or paste one from Blockbench)

Clips use the same format as vanilla's later `AnimationDefinition`, with the classes renamed
(`AnimationDefinition` → `KeyframeClip`, `AnimationChannel` → `KeyframeTrack`, `KeyframeAnimations` → `ClipPlayer`, `addAnimation` → `addTrack`).
A Blockbench **Export → Animations → Java (Mojang mappings)** pastes in after a find-and-replace of those four names:

```java
public static KeyframeClip peckTwice() {
    return KeyframeClip.Builder.withLength(1.0F)
            .addTrack("bNeck", new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                    new Keyframe(0.0F, ClipPlayer.degreeVec(0.0F, 0.0F, 0.0F), KeyframeTrack.Interpolations.LINEAR),
                    new Keyframe(0.25F, ClipPlayer.degreeVec(60.0F, 0.0F, 0.0F), KeyframeTrack.Interpolations.CATMULLROM),
                    new Keyframe(0.5F, ClipPlayer.degreeVec(0.0F, 0.0F, 0.0F), KeyframeTrack.Interpolations.CATMULLROM)))
            .build();
}
```

* Import from `mokiyoki.enhancedanimals.model.animation.keyframe`, not from vanilla.
* Part names such as `"bNeck"` are looked up through the model part links. You can also write `ChickenJoint.NECK` instead of a string.
* Make clips **methods**, not `static final` fields, so `/animdebug reload` picks up edits.
* Scale tracks aren't supported. Delete them from the export.
* Extra interpolations: `SMOOTH` (eased) and `STEP` (snap).

Use a clip in a rule with `AnimationRule.<ChickenBody>clip("peckTwice", ChickenClips.peckTwice())`.
Non-looping clips get their length automatically and hold their last frame.

**One-sided clips:** add `.randomlyMirrored()` to the rule and only animate one side. Each time it plays, it is either as written
or mirrored: `_LEFT` and `_RIGHT` joints swap (`joint.oppositeSide()`), and sideways movement and Y/Z rotation flip. `CowClips.tailSwish()` works like this.

**Keyframes that depend on the body:** any keyframe value can be a lambda that reads the body's measurements:

```java
new Keyframe(2.5F, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F), SMOOTH)
```

`ChickenClips.sitDown()` and `CowClips.lieDown()` use this, so every chicken and cow lowers exactly onto the ground.
The lambda is handed a vector (`into`) to write its result into, so playing a clip creates no new objects every frame;
`posVec`, `degreeVec` and `radianVec` all have an `into` version for this. Fixed keyframes (`new Keyframe(t, degreeVec(...), ...)`), like a pasted Blockbench export, need no change.

---

## Recipe: add a state or a transition

States live in an enum such as `ChickenState` or `CowState`. Transitions are listed in `states()` in the animator:

```java
.from(STANDING).to(ASLEEP).when((body, status) -> body.sleeping && !status.isMoving()).after(0.5F, 10.0F)
```

`after(min, max)` means the condition must hold for a random 0.5–10 s before switching.
Transitions are checked in order, and the first one that completes wins. Rules react with `.playWhileIn(...)` or `.allowOnlyIn(...)`.

## Recipe: add a joint

1. Add a name to the animal's joint enum, e.g. `ChickenJoint`. Mark it `(true)` if it is virtual, meaning not a model part, like the foot targets.
2. Link it in the model constructor: `.bind(ChickenJoint.MY_PART, myWrappedPart)`.
3. If its rest position depends on genes, set it in the rig's `buildRestPose`.

---

## Porting another animal (checklist)

1. `XJoint implements Joint`: an enum of the animal's joints, with foot targets marked `(true)`. Copy `CowJoint` and rename.
   Use the same names as other animals where the part is the same (`ROOT`, `BODY`, `NECK`, `HEAD`, `TAIL` …) so moves read alike.
   If the animal needs measurements `CommonMeasurement` doesn't have, add an `XMeasurement implements Measurement` enum too.
2. `XRig extends AnimalRig`: a constructor calling `super(XJoint.class)`,
   an `update(entity, modelData)` that copies phenotype values and live flags and sets the measurements,
   plus `buildRestPose` (port the old "first frame" pose code here) and `fitLegsToGround` for parts that follow others and for IK.
   The rest pose is cached: it is only rebuilt when `update` calls `invalidateRestPose()`, the model's part links change, or the animators are reloaded.
   So in `update`, call `invalidateRestPose()` whenever any value `buildRestPose` reads has changed (`CowRig` compares the phenotype; `ChickenRig` also compares sex, growth and comb growth).
   Debug points from `markDebugPoint` are only recorded while `/animdebug skeleton` or `labels` is on.
3. `XState`: an enum of the animal's states.
4. `XAnimations.build()`: a state machine plus rules. If the animal's real walk looks slow or short next to `/animdebug play walk`, set `.limbSwingScale(...)` on the builder (see the llama). Reuse `moves/` (`BipedWalk`, `QuadrupedWalk`, `EarBounce`, `HeadBob`, `WingFlap`) and write new shared moves there.
   Shared moves are told which joints to move, e.g. `QuadrupedWalk.create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT)`.
   Goats and horses can start from `CowRig`, `SheepRig` or `LlamaRig`: four two-part legs with the same IK. Animals with one-piece legs can start from `PigRig`.
5. Register it in `ModAnimators`.
6. In the model data, keep an `AnimationInstance<XBody>` and override `animationInstance()` so the debug panel can see it.
7. In the model: build a `new ModelPartLinks(XJoint.class)` in the constructor, and make `setupAnim` call `body.update(...)` then `ModAnimators.X.get().animate(...)`.
   Delete the old `saveAnimationValues` and `readInitialAnimationValues`.
8. Wrap `gaRender` in `SkeletonRecorder.begin(...)` / `SkeletonRecorder.end()` so the skeleton view works.
9. `XLineup extends AnimalLineup` in `mokiyoki.enhancedanimals.debug`, with the body variants, and add it to `AnimalLineup.ALL`.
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
| `/animdebug panel` | Shows the looked-at animal's state, every rule's weight and time, its measurements and its traits. |
| `/animdebug speed 0.25` | Slow motion, or fast-forward with a value above 1. |
| `/animdebug pause` / `resume` | Freezes animation time so you can inspect a pose. |
| `/animdebug play <rule>` | Forces a rule on for every animal that has it. Tab completes. A rule with `walk` in its name (`walk`, `walkTail`) also makes standing animals walk on the spot, and one with `gallop` or `run` in its name gallops on the spot, so the stride can be watched without moving them. Real walking is unaffected. |
| `/animdebug state <state>` | Forces a state, e.g. `ASLEEP` (works for chickens, cows, pigs, sheep, llamas and turtles; axolotls have no states). Forcing `RUNNING` also gallops standing cows on the spot, with every running rule (knees, tail, ears, head). |
| `/animdebug stop` | Releases forced rules and states. |
| `/animdebug lineup chicken` | Spawns a row of chickens that share one genome but differ in body: long legs, creeper legs, upright, level, bantam, crested, rumpless, a rooster, a chick and so on. They don't walk away. Needs cheats. |
| `/animdebug lineup cow` | The same for cows: a bull, a calf, dwarfs, polled, long horns, wide and narrow bodies, a hump, floppy and small ears, hairy. |
| `/animdebug lineup pig` | The same for pigs: a boar, a piglet, long and short bodies and snouts, floppy and erect ears, fat, muscled, curly and straight tails, waddles. |
| `/animdebug lineup sheep` | The same for sheep: a polled ewe, a ram, a lamb, a horned ewe, scurs, poly horns (only if the sheep's variation allows them), a long tail, a fat tail and a woolly face. |
| `/animdebug lineup llama` | The same for llamas: a female, a male, a cria, banana ears, a long coat, a high nose and a low nose. |
| `/animdebug lineup turtle` | The same for turtles: a female, a male and a hatchling. |
| `/animdebug lineup axolotl` | The same for axolotls: a standard, a larva, a long body, long and extra long tails, and a long body with each tail. |
| `/animdebug lineup rabbit` | The same for rabbits: a doe, a buck, a kit, a dwarf, full and half lops, a lion head and a dwarf lop. |
| `/animdebug lineup clear` | Removes them. |
| `/animdebug reload` | Rebuilds every animator. |
| `/animdebug off` | Turns everything off. |

### Live editing loop

1. Start the client from IntelliJ in **Debug** mode.
2. Edit a move, clip or rule setting.
3. **Build → Recompile** the file (or Ctrl+Shift+F9). IntelliJ hot-swaps the change in.
4. `/animdebug reload`, then `/animdebug play <rule>` in front of a lineup.

Changing method bodies always hot-swaps. Adding new methods or lambdas needs the JetBrains Runtime (enhanced class redefinition) or a restart.

---

## Chicken reference

**States** (`ChickenState`): `STANDING` → `ASLEEP` (after 0.5–10 s of sleeping while still), `STANDING` → `DUST_BATHING` (dust bathing and not moving), and any → `BROODING` (brooding and not moving).

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `walk` | while moving, standing | Foot targets stride and lift, body crouches and bobs. IK does the legs. |
| `look` | while the head has a look target | Neck and head follow the look, alternating two-eye and one-eye looking. |
| `flap` | in the air or running fast | Wings beat. |
| `hurtTail` | while hurt | Tail droops. |
| `tailWiggle` | every 50–150 s | Tail shakes. |
| `sit` (clip) | in `ASLEEP` | Body settles to the ground (uses `SIT_DROP`). |
| `brood` | in `BROODING` | Body lowers and shuffles, wings fluff out. |
| `sleepHead` | while sleeping and sat down | Head tucks to a random side, tail droops. |
| `dustBathe` | in `DUST_BATHING` | Scratches the ground for `ChickenRig.DUST_BATH_SCRATCH_SECONDS` (3 s), then sits down by `SIT_DROP` and leans to a random side. From the end of the scratching it fluffs its feathers up the same way a brooding hen does (the feather scaling in `ModelEnhancedChicken.renderToBuffer`). Then wiggles in random bursts: the body shimmies and twists, the wings fluff out and flick, one foot pushes back, the head rubs sideways near the ground and the tail droops. Stands back up as the rule fades out. The server side is `DustBathe` (see below). |
| `graze` | when grazing (5 s) | Scratch the ground with alternating feet, then peck. |
| `peckSeeds` | while pecking at tossed seeds | Head down, pecking in short random bursts. |
| `preen` | while preening (1.5–5.5 s each) | Preens belly, wing, oil gland or tail, on a random side. |
| `crow` (clip) | when crowing (6 s) | Stretch up, beak open. |
| `crowFlap` | first second of a crow | Wings beat. |

**Dust bathing (server side):** chickens can get `DUSTY` and `DIRTY`, but never straight away. When the dirt roll in `EnhancedAnimalAbstract.runEnvironmentTick` comes up (`rollDirtEffect`, overridden in `EnhancedChicken`), the chicken saves the result in the `DUST_BATH` memory instead. Chickens use their own odds: a 1 in 10 chance per check (`DUST_BATH_CHANCE`) of wanting a bath, which then ends `DIRTY` 1 time in 5 (`DUST_BATH_DIRTY_CHANCE`) and `DUSTY` otherwise. Unlike other animals, it can also roll while it is already `DUSTY` or `DIRTY`, and a dirty chicken uses the same roll, so most baths turn it back to `DUSTY`. The `DustBathe` brain behaviour picks the memory up, holds the chicken still and sets the synced `DUST_BATHING` flag for `EnhancedChicken.DUST_BATH_SECONDS` (11 s). Throughout the bath it sends a small puff every 8–25 ticks at random: 2–4 block particles from that block at the feet, and 2–3 `DUST` particles tinted to the block's map colour a little higher up, as a haze. When the bath finishes, the effect is applied, so bathing in sand gives sand dust. Whether the chicken is dry and on a `eanimod:dirty` block is only checked when the bath starts, and that block is the one used for the texture. If the bath is cut short (panic, sleep, being picked up or ridden), nothing is applied.

**Joints:** `ChickenJoint`.

**Measurements:** `CommonMeasurement.HEIGHT`, `LEG_LENGTH` (shank), `SIT_DROP`, `GROWTH`, and `ChickenMeasurement.BODY_ANGLE`, `NECK_ANGLE`, `WING_ANGLE`, `TAIL_ANGLE`.
Chicken-only traits are fields on `ChickenRig` (`phenotype`, `female`, `brooding`, `crowTick`, `hasTail()` …).

---

## Cow reference

Used by cows, mooshrooms and mooblooms.

**States** (`CowState`): `STANDING` → `ASLEEP` (after 0.5–10 s of sleeping while still), and back when it wakes or moves.
`STANDING` → `RUNNING` once it has moved faster than 0.16 blocks per tick (`status.groundSpeed()`) for 0.15 s, and back once it has been under 0.12 for 0.25 s.
A walking cow covers about 0.085 blocks per tick and a panicking one about 0.19, so only panicking (and anything as fast) gallops; the gap between the two speeds stops it flickering between walk and gallop.

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `walk` | while moving, standing | `QuadrupedWalk` in a four-beat `WALK` gait: hooves stride and lift, body lowers slightly and pitches nose-down while front hooves are up (`bodyPitch`), and rolls so each side rises while its legs swing and dips while they bear weight (`bodyRoll`). Legs follow the hooves, straight unless a rule bends the knees. |
| `gallop` | while moving, in `RUNNING` | `QuadrupedWalk` in a transverse `GALLOP` gait (left hind, right hind, then left fore, right fore). The body rises once per stride and rocks front to back (`bodyPitch` -0.05: the forehand lifts while the front legs reach), and the rump is carried higher than the shoulders (`rumpLift` 0.06). It crouches 0.14 of a leg so the raised hind hooves still reach the ground; the front knees take up the rest. Full stride is reached at a limb swing of 0.7 (`fullStrideAt`), since a panicking cow's limb swing sits around 0.75. |
| `gallopKnees` | in `RUNNING` | Turns on knee bending (`CowRig.bendKnees`) so the legs fold through the stride instead of swinging straight. |
| `gallopTail` | in `RUNNING` | Tail lifts away from the rump and sways with the stride. |
| `walkTail` | while moving | Tail sways with the stride. |
| `look` | while the head has a look target, standing or running | Neck and head share the turn, the hump follows. |
| `graze` | when grazing (4.5 s) | Head goes down 2 s in, then chews. |
| `earTwitch` | every 1.5–31.5 s, standing | One ear flicks. |
| `sleepEarTwitch` | every 1.5–61.5 s, asleep | The same, less often. |
| `walkEars` | while moving, standing, added on top | `EarBounce` following the `walk` rule. The ears follow the head's slow motion a little late (`lag`, 0.08 of a stride): they sway with the body roll once per stride (`swing`) and droop and lift with the nose-down rocking, once per front footstep (`bounce`). The walk's motion is smoothed over a quarter stride first, so the quick per-footfall bob doesn't make them jitter. |
| `walkHead` | while moving, standing, added on top | `HeadBob` following the `walk` rule: the head carries slightly lower (`dip`, 0.08 rad) and nods with the nose-down rocking once per front footstep (`nod`), a touch late (`lag`, 0.05 of a stride). Spread over the neck and head 75/25 with a `JointChain`. It is added on top after `look`, so it still bobs while the cow looks around. |
| `gallopEars` | while moving, in `RUNNING`, added on top | `EarBounce` following the `gallop` rule, with a stronger `bounce` (3.2) since a gallop barely rolls side to side. |
| `gallopHead` | while moving, in `RUNNING`, added on top | `HeadBob` following the `gallop` rule: carried lower (`dip` 0.15 rad) and nodding with the rocking once per stride (`nod` 2.4). |
| `flyShake` | every 25–90 s, standing still and not grazing, added on top | Shakes off flies for 2.4 s. The head dips, then rolls and twists side to side about 3.5 times a second; the neck starts each swing and the head follows. The ears lag behind the head and flap. Then the shake runs down the body as a quick roll about 5 times a second: the shoulders lead, the rump follows, and the neck steadies the head. It ends with a tail swish. Every part eases in and out, the strength varies by ±15%, and the direction is random. |
| `pat` | when the cow is patted on the head (`EnhancedCow.PAT_SECONDS`, 3.4 s), standing, added on top | A right-click with an empty hand that hits the cow's rendered head pats it, and a click anywhere else still mounts. Each frame the model records where its head and muzzle were drawn (`CowModelData.headCentre`, `muzzle`). `PatClientHandler` casts the player's view ray against spheres around them and, if the head is closer than whatever vanilla picked, sends `PatAnimalPacket` instead of the normal click. The server (`EnhancedCow.startPat`) sends entity event 14, which turns on `CowRig.patted` for 5 ticks and pops hearts at the head halfway through. For the length of the pat, `StayForPatGoal` and `customServerAiStep` keep the cow still and looking at the patter. Being hurt, the patter leaving or dying, or someone mounting it ends the pat early. The cow leans into the hand: neck up and nose raised, head tilting to a random side, then slowly rubbing against the hand while the ears relax and droop and swing a little behind the head. The tail swishes lazily. It finishes with a small nod and a few contented chews. Strength varies by ±15%. Once the server confirms the pat, the patter's own first-person arm eases towards the middle of the screen and circles slowly for the same `PAT_SECONDS`, in time with the cow's rubbing (`PatClientHandler.onRenderHand`). The head position is only recorded for cows within 8 blocks of the player. |
| `tailSwish` (clip) | every 4–30 s, standing | Tail flicks to one side (`randomlyMirrored`). |
| `lieDown` (clip) | in `ASLEEP` | Body lowers by `SIT_DROP` while straight legs fold flat at the hip: front legs forward 90° and hips 3 px lower, back legs back 90° and hips 3 px further back. Settles quickly then eases in over 2 s. |
| `restHead` | in `ASLEEP` | Neck and head turn to a random side. |

**Joints** (`CowJoint`): `ROOT`, `BODY`, `HUMP`, `NECK`, `HEAD`, `JAW`, `EAR_LEFT/RIGHT`, `HORNS`,
`SHOULDER_FRONT_LEFT/RIGHT`, `HIP_BACK_LEFT/RIGHT`, `UPPER_LEG_FRONT_LEFT` … `UPPER_LEG_BACK_RIGHT`, `LOWER_LEG_FRONT_LEFT` … `LOWER_LEG_BACK_RIGHT`,
`TAIL_ROOT`, `TAIL_BASE`, `TAIL_MID`, `TAIL`, `TAIL_TIP`, the four foot targets, and `KNEE_BEND`.
Legs hang from `ROOT`, not `BODY`, so move `ROOT` to raise or lower the whole cow.
Each upper leg hangs from a pivot inside the body: shoulders 8 px up, hips 5 px up (`SHOULDER_HEIGHT`, `HIP_HEIGHT` in `CowRig`). The pivot doesn't rotate. Walking slides it along the body with the hoof, so the top of the leg rolls forward as the hoof reaches forward and back as it pushes back, while the leg itself swings from its own top. How far it slides is a share of the hoof's stride offset (`SHOULDER_SLIDE_SHARE` 0.5, `HIP_SLIDE_SHARE` 0.35). While a hoof is lifted its pivot rises with it (`SHOULDER_LIFT_SHARE` 0.6, `HIP_LIFT_SHARE` 0.4), so the shoulder rolls up as the leg swings through and the hoof clears the ground. Leg fitting accounts for `ROOT` pitch and roll, so tilting `ROOT` keeps the hooves on the ground and the legs hanging straight down.
Legs stay straight by default and swing from the hip (`StraightLeg`). Any rule can bend the knees with `CowRig.bendKnees(pose, amount)`: 0 is straight, 1 is the full two-part leg IK (front knees bend forward, back hocks bend backward). `KNEE_BEND` is a virtual joint, so it fades in and out with the rule like anything else. In a clip, use a `POSITION` track on `KNEE_BEND` with the amount as x. The debug panel shows the current amount.

**Measurements** (`CommonMeasurement` only): `HEIGHT` (standing `ROOT` y), `LEG_LENGTH` (10, or 8 for dwarfs), `SIT_DROP` (how far `ROOT` drops to lie down), `GROWTH`.
Cow-only traits are fields on `CowRig` (`phenotype`, `sleeping`, `grazing`, `hornGrowth`, `upperLegLength()` …).

---

## Pig reference

**Model layout:** the pig's body cubes are built lying along +Y, so `bBody` carries a 90° X rotation. `bPig` (`ROOT`) is upright like the cow's, and the legs hang from it.
Everything on the body (`BODY`, `BUTT`, `NECK`, `HEAD`, `EAR_*`, `SNOUT`, `JAW`, the tail) is in that turned frame: X rotation is still pitch (positive is nose down), but **Z rotation is yaw**: `-Z` on a pig joint turns it the way `+Y` turns a cow joint.

**States** (`PigState`): `STANDING` → `ASLEEP` (lying on its belly, after 0.5–4 s of sleeping while still) → `ASLEEP_ON_SIDE` (after another 4–10 s).
Waking or moving rolls it back from its side to `ASLEEP`, and it only stands up once it has been in `ASLEEP` for `ROLL_BACK_SECONDS` (1.2 s), so the roll back finishes first.
Wallowing works the same way with its own two states: `STANDING` → `LYING_IN_MUD` as soon as the pig is wallowing, → `WALLOWING` (on its side, rubbing) after `EnhancedPig.WALLOW_LIE_DOWN_SECONDS` (3 s, the length of the lie-down clip), and back through `LYING_IN_MUD` when the wallow ends or it is moved.

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `walk` | while moving, standing | `QuadrupedWalk` in a four-beat `WALK` gait. Feet stride and lift, the body pitches and rolls a little. |
| `turn` | while turning on the spot, standing, added on top | `QuadrupedTurn` side steps. |
| `look` | while the head has a look target, standing | Looking down is all neck; looking up is shared 35/65 between neck and head. The neck takes 20% of the turn and the head the rest, up to 67.5°. |
| `graze` | when grazing (4.5 s) | Neck goes down from 1.6 s and the head from 2 s, then it roots: the head nods, the snout flicks up and the jaw chews. |
| `walkHead` | while moving, standing, added on top | `HeadBob` following the `walk` rule, with a small `dip` (0.05 rad). |
| `earTwitch` | every 1.5–31.5 s, standing | One ear flicks. |
| `sleepEarTwitch` | every 1.5–61.5 s, asleep | The same, less often. |
| `lieDown` (clip) | in `ASLEEP`, `ASLEEP_ON_SIDE`, `LYING_IN_MUD` or `WALLOWING` | Front first: kneels by 1.4 s (`ROOT` down `KNEEL_DROP` and nose down 13.5°, front legs fold back 54°), then lies flat by 3 s (`ROOT` down `SIT_DROP`, front legs back 90°, back legs forward 90°). Turns on `FREE_LEGS` in the first 0.4 s. Standing up is the rule fading out over 1.5 s. |
| `lieOnSide` | in `ASLEEP_ON_SIDE` | Rolls `ROOT` 90° onto a random side over 1.5 s, sits it at `SIDE_DROP`, swings one front and one back leg and splays the other two, and turns the head slightly. |
| `wallow` | in `WALLOWING` | `lieOnSide`, then from `WALLOW_ROLL_SECONDS` (1.5 s) the rub eases in. The body arches slowly about every 3 s (neck and rump lift back) and leans up off the mud a little with each arch. `ROOT` doesn't move or pitch, so the body doesn't float. The head is held level and only dips into the mud in random bursts (1.5 s long, in about 60% of 2.6 s slots), scrubbing and nodding with the snout pushed down. Short random shivers (0.7 s, in about 45% of 3.4 s slots) jiggle the body, head and ears. Every 1.5–4 s the upper front leg paddles for 0.5–1 s. Strength varies by ±15%. The random bursts come from a stateless hash of the slot and the play's random value, so they don't need `randomlyOnOff`, which the kick uses. |
| `mudShake` | starts on `shakingOffMud`, in `STANDING`, added on top, 2 s | A big shake after getting up, travelling nose to tail: a slight brace and crouch, the head rolls hard at 6 shakes a second with the ears lagging and flapping, then the body rolls about its middle (lagging the head), the rump follows further behind, and the tail spins. Dies down towards the end. |

**Wallowing (server side):** standing on a block that makes pigs muddy no longer turns them `MUDDY` straight away. When the environment check finds a pig on mud and it isn't already `MUDDY`, `EnhancedPig.onMud` (overriding the new `EnhancedAnimalAbstract.onMud` hook) gives it an urge to wallow until the next check. `WallowInMudGoal` picks the urge up if the pig is still on the ground on mud, and isn't sleeping, angry, hurt, wet, ridden or riding. It holds the pig still and sets the synced `WALLOWING` flag for `EnhancedPig.WALLOW_SECONDS` (13.5 s: 3 s lying down, 1.5 s rolling over, 9 s rubbing). The pig turns `MUDDY` halfway through the rubbing (`WALLOW_MUDDY_AT_TICKS`, 9 s in). After the flag goes off, the goal holds the pig still for another `WALLOW_GET_UP_SECONDS` (2.8 s) while it rolls back and stands, then for `MUD_SHAKE_SECONDS` (2 s) while it shakes off. The shake is signalled by the synced `SHAKING_OFF_MUD` flag, which is only on for the first `MUD_SHAKE_SIGNAL_TICKS` (10) so the `startWhen` rule doesn't restart when it finishes. Mud splats (block particles of the block it lay in) fly up every 3–7 ticks while it rubs, and in a big spray through the shake. Anything on that list interrupting it ends the wallow early, and if that happens before the halfway point the pig doesn't get muddy. A pig that is already `MUDDY` and stands on mud just stays muddy, as before.

**Joints** (`PigJoint`): `ROOT`, `BODY`, `BUTT`, `NECK`, `HEAD`, `SNOUT`, `JAW`, `EAR_LEFT/RIGHT`, `LEG_FRONT_LEFT` … `LEG_BACK_RIGHT`, `TAIL_ROOT`, `TAIL_0` … `TAIL_5`, the four foot targets, and `FREE_LEGS`.
The legs are one piece each, front 8 px and back 6 px long, so they only ever aim straight at their foot target (`StraightLeg`), with the same `ROOT` pitch and roll handling as the cow.
`FREE_LEGS` is a virtual joint like the cow's `KNEE_BEND`: 0 (the default) keeps the feet planted, 1 lets the legs follow only what the rules give them. Set it with `PigRig.freeLegs(pose, amount)`. Lying down and lying on the side need it, because the leg fitting would otherwise undo the folded legs and counter the 90° roll.
The mouth position, the snout's genetic angle and the tusks never animate, so `ModelEnhancedPig.shapeMouth` sets them from the phenotype every frame.

**Measurements:** `CommonMeasurement.HEIGHT` (16), `LEG_LENGTH` (7, the average of the front and back legs), `SIT_DROP` (6.2), `GROWTH`, and `PigMeasurement.KNEEL_DROP` (4.2), `SIDE_DROP` (4).
Pig-only traits are fields on `PigRig` (`phenotype`, `sleeping`, `grazing`, `hipZ()` …).

---

## Sheep reference

**Model layout:** the legs hang from `bSheep` (`ROOT`) through shoulder and hip pivots (`bShoulderFL/FR`, `bHipBL/BR`), like the cow's. Each leg's pivot sits in the middle of the leg, so it swings and folds about its centre. The leg cubes are where they always were, so the standing sheep looks the same as before.

**States** (`SheepState`): `STANDING` → `ASLEEP` (after 0.5–10 s of sleeping while still). When it wakes or moves, it goes to `GETTING_UP` if it had finished lying down (`SheepClips.LYING`, 2.8 s), or straight back to `STANDING` if it hadn't. `GETTING_UP` → `STANDING` once the get-up clip has finished (`SheepClips.GET_UP`, 1.6 s).

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `walk` | while moving, standing | `QuadrupedWalk` in a four-beat `WALK` gait. Hooves stride and lift, the body pitches and rolls a little. Legs stay straight and swing from the top. |
| `turn` | while turning on the spot, standing, added on top | `QuadrupedTurn` side steps. |
| `walkTail` | while moving, standing | Tail sways with the stride. |
| `look` | while the head has a look target, standing | Looking down is all neck, looking up is shared with the head. The neck takes 65% of the turn and the head the rest, up to 67.5°. |
| `graze` | when grazing (4.5 s) | Neck goes down 2 s in, then it bites and chews: the neck dips, the head tips and the jaw opens and closes. |
| `walkHead` | while moving, standing, added on top | `HeadBob` following the `walk` rule, with a small `dip` (0.05 rad). |
| `earTwitch` | every 1.5–31.5 s, standing | One ear flicks. |
| `sleepEarTwitch` | every 1.5–61.5 s, asleep | The same, less often. |
| `tailWiggle` | every 1.5–31.5 s, standing | Tail wags quickly to one side. Fat tails wag less (scaled by `1 - tailFat`). |
| `lieDown` (clip) | in `ASLEEP` | Front first: kneels by 1.2 s (`ROOT` down `KNEEL_DROP` and nose down 22.5°, front knees fold under), then lies by 2.8 s (`ROOT` down `SIT_DROP`, level again, front legs folded under and hind legs tucked forward). Turns on `FREE_LEGS` in the first 0.4 s. Fades out over 0.6 s, which is how a sheep that wakes before it has finished lying down stands back up. |
| `getUp` (clip) | in `GETTING_UP` | Ported from the old sheep get-up. By 0.6 s the body is partway up (`ROOT` down `RISE_DROP`) and tilted nose-up 9°, with the front knees still folded and the hind legs still tucked forward. By 1.2 s the body is at full height and level, and by 1.6 s the legs are straight. `FREE_LEGS` stays on until 1.2 s and then hands back to the leg fitting. |
| `restHead` | in `ASLEEP` | Once it is lying, the neck turns to a random side and the head rests on the ground beside it. |

**Joints** (`SheepJoint`): `ROOT`, `BODY`, `NECK`, `HEAD`, `JAW`, `EAR_LEFT/RIGHT`, `SHOULDER_FRONT_LEFT/RIGHT`, `HIP_BACK_LEFT/RIGHT`,
`UPPER_LEG_FRONT_LEFT` … `UPPER_LEG_BACK_RIGHT`, `LOWER_LEG_FRONT_LEFT` … `LOWER_LEG_BACK_RIGHT`, `TAIL_ROOT`, `TAIL_BASE`, `TAIL_MID`, `TAIL`, `TAIL_TIP`,
the four foot targets, `KNEE_BEND` and `FREE_LEGS`.
Leg fitting is the cow's (pivots slide and lift with the hoof, `ROOT` pitch and roll keep the legs hanging straight down, `SheepRig.bendKnees` turns on the two-part IK), plus the pig's `FREE_LEGS`: at 1 the legs follow only what the rules give them, which `lieDown` needs to fold the knees.
The horns never animate, so `ModelEnhancedSheep.shapeHorns` sets the horn bases and segments from the phenotype and horn growth every frame.

**Measurements:** `CommonMeasurement.HEIGHT` (11), `LEG_LENGTH` (10), `SIT_DROP` (7.1), `GROWTH`, and `SheepMeasurement.KNEEL_DROP` (3.1), `RISE_DROP` (2).
Sheep-only traits are fields on `SheepRig` (`phenotype`, `sleeping`, `grazing`, `coatLength`, `tailFat()` …).

---

## Llama reference

**Model layout:** like the sheep, the legs hang from `bLlama` (`ROOT`) through shoulder and hip pivots (`bShoulderFL/FR`, `bHipBL/BR`), with each leg's pivot in the middle of the leg. The leg cubes, wool layers and toes are where they always were, so the standing llama looks the same as before. The toes (`bToe*`) are joints too.

**How llamas move (what the animations are based on):** camelids walk in a lateral sequence: each hind foot is followed by the front foot on the same side. When they speed up they pace, moving both legs on one side almost together, which makes the body sway side to side. They rest in kush, lying on the chest with all four legs folded underneath. Llamas carry the head high and steady. A threatened llama holds its head up, pins its ears back and lifts its tail a little. That posture isn't animated yet.

**Stride speed:** the walk's clock is vanilla's limb swing, which grows with distance walked. A wandering llama is slow (movement speed 0.175), so its real limb swing is only about 0.26 a tick, which made the stride cycle slowly and stay short. `LlamaAnimations` sets `.limbSwingScale(2.3F)` on the animator, which multiplies the real limb swing and limb swing amount (never the `/animdebug` fake swing), so a walking llama strides like `/animdebug play walk`. The scaled stride can't advance faster than 1 a tick (vanilla's own top limb swing), and the scaled amount is capped at 1, so a llama dragged on a lead strides no faster than any animal at full speed. Other animals keep the default of 1, which skips all of this.

**States** (`LlamaState`): `STANDING` → `PACING` once it has moved faster than 0.12 blocks per tick for 0.15 s, with a limb swing over 0.3, while not riding anything. It goes back once it has been under 0.09 for 0.25 s, or when it gets into a boat or minecart. These are the cow's running speeds scaled by the llama's slower movement speed (0.175 against 0.23), and the extra checks avoid known issue 3. Following a caravan, panicking and being ridden fast all pace.
`STANDING` → `ASLEEP` (after 0.5–10 s of sleeping while still). When it wakes or moves, it goes to `GETTING_UP` if it had finished lying down (`LlamaClips.LYING`, 2.8 s), or straight back to `STANDING` if it hadn't. `GETTING_UP` → `STANDING` once the get-up clip has finished (`LlamaClips.GET_UP`, 2.3 s).

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `walk` | while moving, standing | `QuadrupedWalk` in the lateral-sequence `WALK` gait. Feet stride and lift, the body pitches and rolls a little. |
| `pace` | while moving, in `PACING` | `QuadrupedWalk` in the `PACE` gait: both legs on one side move together, with a strong side-to-side roll (`bodyRoll` 0.12). Full stride at a limb swing of 0.7. |
| `turn` | while turning on the spot, standing, added on top | `QuadrupedTurn` side steps. |
| `look` | while the head has a look target, standing or pacing | Looking down is all neck; looking up is 85% head. The neck takes half the turn and the head the rest, up to 67.5°. |
| `graze` | when grazing (4.5 s) | The long neck swings down 2 s in, the neck base drops and the head reaches forward, then it bites and chews: the neck dips and the head tips. |
| `walkHead` | while moving, standing, added on top | `HeadBob` following the `walk` rule, kept small (no `dip`, `nod` 0.6) because llamas hold the head steady. |
| `earTwitch` | every 1.5–31.5 s, standing | One ear flicks outwards and back. |
| `sleepEarTwitch` | every 1.5–61.5 s, asleep | The same, less often. |
| `lieDown` (clip) | in `ASLEEP` | Into kush, front first: kneels by 1.2 s (`ROOT` down `KNEEL_DROP` and nose down 27°, front knees folded under), then lies by 2.8 s (`ROOT` down `SIT_DROP`, level again, front legs folded flat, hind legs tucked forward under the body, toes folded). Turns on `FREE_LEGS` in the first 0.4 s. Fades out over 0.6 s, which is how a llama that wakes before it has finished lying down stands back up. |
| `getUp` (clip) | in `GETTING_UP`, randomly mirrored | Ported from the old llama get-up. Hind end first: by 0.7 s the rump is up (`ROOT` down `RISE_DROP`, nose-up 9°) with the front knees still folded. By 1.2 s one front leg has stepped forward and planted its foot. By 2.0 s the body is at full height and level, and by 2.3 s the legs are straight. The mirroring picks which front leg steps. `FREE_LEGS` stays on until 2.0 s. |
| `restHead` | in `ASLEEP` | Once it is lying, the neck stretches forward and down and the head rests level on the ground in front. |

**Joints** (`LlamaJoint`): `ROOT`, `BODY`, `NECK`, `HEAD`, `EAR_LEFT/RIGHT`, `SHOULDER_FRONT_LEFT/RIGHT`, `HIP_BACK_LEFT/RIGHT`,
`UPPER_LEG_FRONT_LEFT` … `UPPER_LEG_BACK_RIGHT`, `LOWER_LEG_FRONT_LEFT` … `LOWER_LEG_BACK_RIGHT`, `TOE_FRONT_LEFT` … `TOE_BACK_RIGHT`,
the four foot targets, `KNEE_BEND` and `FREE_LEGS`.
Leg fitting is the sheep's, and while the feet are planted the toes are turned back by the whole leg's tilt, so the foot pads stay flat on the ground as the legs swing. With `FREE_LEGS` on, the toes only follow the rules, which is how `lieDown` and `getUp` fold them.
The ear tips (banana ears), the nose position and the chest height never animate, so `ModelEnhancedLlama.shapeFixedParts` sets them every frame.

**Measurements:** `CommonMeasurement.HEIGHT` (12), `LEG_LENGTH` (12), `SIT_DROP` (9.25), `GROWTH`, and `LlamaMeasurement.KNEEL_DROP` (7.8), `RISE_DROP` (4.5).
Llama-only traits are fields on `LlamaRig` (`phenotype`, `sleeping`, `grazing`, `coatLength` …).

---

## Turtle reference

**Model layout:** `bBody` carries a 90° X rotation like the pig's, so the head is in that turned frame: X rotation is pitch and Z rotation is yaw. The flippers hang from `bTurtle` (`ROOT`) and only rotate. There is no leg fitting.

**States** (`TurtleState`): `ON_LAND` while on the ground and out of water, `SWIMMING` otherwise. Both switch straight away.

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `crawl` | in `ON_LAND` | The front flippers sweep sideways (Y rotation) with the limb swing, the back flippers less. While digging a nest the front flippers sweep four times as fast and twice as far. |
| `swim` | in `SWIMMING` | Front flippers stroke up and down (Z rotation), back flippers paddle (X rotation), opposite pairs out of step. |
| `look` | while the head has a look target | Head pitch and yaw follow the look. |

These are the old turtle model's formulas, unchanged. The rest pose turns the head -90° to undo the body's rotation.

**Joints** (`TurtleJoint`): `ROOT`, `BODY`, `HEAD`, `LEG_FRONT_LEFT` … `LEG_BACK_RIGHT`.
**Measurements:** `CommonMeasurement.GROWTH` only.

---

## Axolotl reference

**Model layout:** `ROOT` is the model's `base` part itself, placed at y 20, z 4. The tail and back legs move back for long bodies and long tails (`AxolotlRig.buildRestPose`). The legs are sprawled flippers and only rotate. There is no leg fitting.

**No state machine.** Each pose is a rule that plays while its condition holds, and the rules cross-fade. "Moving" means moving or turning, like the old model.

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `restOnGround` | out of water, still | Head bobs gently and tilts to a random side, gills breathe, legs splayed out, and the body turns to face where it looks. |
| `crawl` | out of water, moving | Legs paddle in a crawl, head and tail swing side to side together, gills flutter, body turns to face where it looks. |
| `hover` | in water, still | Floats nose-up and bobs slowly, head level, gills sway, legs held out, tail swishes. |
| `swim` | in water, moving | Body pitches with the swim and undulates, head counters it, gills swept back, legs tucked against the body, tail sweeps. |
| `playDead` | while playing dead | Rolls onto a random side, legs out, gills and tail still, and slowly turns while it floats. |

These are the old axolotl model's formulas. All but `swim` are `smoothed(3)`, which matches the old easing. `swim` isn't smoothed, so its quick undulation keeps its full size.
One fix from the old code: lying still on land set the left legs and then overwrote them with a mirror of the right legs, so the right legs kept whatever the previous pose left them at. Now the left legs are set and the right legs mirror them, which is what the code meant to do.

**Joints** (`AxolotlJoint`): `ROOT`, `BODY`, `HEAD`, `GILLS_TOP/LEFT/RIGHT`, `LEG_FRONT_LEFT` … `LEG_BACK_RIGHT`, `TAIL`.
**Measurements:** `CommonMeasurement.GROWTH` only.

---

## Rabbit reference

**Model layout:** the front legs hang from `bBody`, and the back legs hang from `bButt` through the tibia and foot. The rest pose is the old sitting pose: front legs forward -90°, thighs -18°, feet -72°. The ears' rest pose comes from the genes (`RabbitRig.buildRestPose`). Upright ears lie back relaxed. Lop ears hang down by their lop amount, set out from the head and dropped 1 px.

**No walk.** Rabbits only move by hopping, and the hop is driven by the entity's own jump progress (`EnhancedRabbit.getJumpCompletion`), not the limb swing.

**States** (`RabbitState`): `STANDING` → `SITTING_UP` once the rabbit has been idle for a random 15–45 s. Idle means not moving, not mid-hop, on the ground, not in water and not hurt. After a random 4–8 s it moves on to `SETTLING_DOWN`, eases back down over `RabbitMoves.SETTLE_SECONDS` (0.6 s), then returns to `STANDING`. If it stops being idle at any point, for example by hopping or being hurt, it cancels straight to `STANDING`. The `sitUp` rule then fades out in only 0.15 s, so a rabbit that hops off doesn't hop while still half sitting up.

**Rules, in order (later wins):**

| Rule | Plays | Moves |
|---|---|---|
| `look` | while the head has a look target | Neck and head each take half the pitch and yaw. |
| `hop` | while a hop is in progress | Follows the hop's arc: the body tips rump-up by up to 30° with the rump itself turned back 15°, the front legs reach forward, and the thighs, tibias and feet extend to push off, then it all folds back as it lands. |
| `pinnedEars` | while hurt and not listening | Upright ears pin flat back. Lop ears don't change. |
| `listen` | while the head is turned | Upright ears stand up and splay outwards by up to 22.5°. Lop ears lift to sit level with the head. |
| `sitUp` | in `SITTING_UP` and `SETTLING_DOWN`, added on top | Sits up on its haunches to look around. Over 0.6 s the rabbit sits up on its haunches. The rump stays down on the ground as the base, tipping back 20° (`RUMP_TILT`) on its rear-bottom edge. The body rises almost straight up (a random 80–88°) out of the rump's front-top, sunk 3 px down and 3.5 px back into it (`BODY_SINK_Y/Z`) so the two blocks merge into one haunch. `ROOT` is placed so the body's joint lands at that sunk point, `BUTT` is moved and turned to stay where the rump should be, and the thighs are turned back by the rump's tilt so the hind legs stay folded flat. Standing up turns the body's front into its top, so the head (which hangs down from the neck joint) would sink into the chest. It is lifted 5.5 px and brought 1 px forward (`HEAD_LIFT`, `HEAD_FORWARD`) to sit on top of the body. The neck takes back 90% of the tilt, so the head stays level with the nose a touch up. The front legs hang limp 10° forward of straight down and sway slightly with fast breathing. The head looks from side to side. Each 1.6 s it holds a glance for 60% of the time, then turns smoothly to the next. Glances alternate left and right at 75–100% of 0.8 rad, with about one in five looking straight ahead instead. The head takes 65% of each turn and the neck 35%. It also lifts its nose to sniff now and then and tilts a little into each turn. All of that is cut to 40% while it is looking at something, so the look rule still leads. The nose wiggles quickly (9 a second) in 0.8–2 s bursts with 0.3–1 s pauses, on top of the normal twitch: the nose tip by 0.35 px and the whole muzzle by 0.15 px. In `SETTLING_DOWN` everything eases back to zero over 0.6 s. |
| `sitUpEars` | in `SITTING_UP` | Upright ears stand alert and swivel on their own to random angles (up to 0.35 rad), each on its own timing, with a slight quiver. Lop ears stay down and only sway a little. It replaces `listen` and `pinnedEars` while sitting up. |
| `lopFlap` | while falling, lop ears only | Lop ears flip up towards -180° and settle back, with slow fades (0.9 s) so a short fall only lifts them partway. |
| `noseTwitch` | always, added on top | The nose tip moves with the entity's synced nose twitch. |

These are the old rabbit model's formulas. One fix: the old hop set the left tibia twice and never moved the right one. Both tibias now move.

The random glances and ear swivels come from a stateless hash of the time slot and the play's random value (`RabbitMoves.stepped`). Each sit-up looks different, and nothing is stored between frames.

**Joints** (`RabbitJoint`): `ROOT`, `BODY`, `BUTT`, `NECK`, `HEAD`, `NOSE`, `NOSE_TIP`, `EAR_LEFT/RIGHT`, `LEG_FRONT_LEFT/RIGHT`, `LEG_BACK_LEFT/RIGHT`, `TIBIA_BACK_LEFT/RIGHT`, `FOOT_BACK_LEFT/RIGHT`, `TAIL`.
**Measurements:** `CommonMeasurement.GROWTH` only.
