# Animation framework: known issues and missing features

Found in a review of the framework. Nothing here has been fixed yet.

## Broken

### 1. `/animdebug state` doesn't hold the forced state
`Animator.animate` calls `machine.force(forced)` and then `machine.update(...)` in the same frame. Any transition that applies moves the animal straight back out of the forced state.

- Forcing `ASLEEP` on an awake cow does nothing visible. `ASLEEP → STANDING` has no delay and `!body.sleeping` is true, so the state is back to `STANDING` before the rules run, and `lieDown` never plays.
- Forcing `RUNNING` on a standing cow drops it to `STANDING` every 0.25 s for one frame. The gallop rules dip and the walk rules blip.

**Fix:** while a state is forced, skip `update` and only advance `secondsInState`.

### 2. Gallop hooves sink into the ground with `gallopKnees` off
The `gallopKnees` rule is commented out in `CowAnimations`. The gallop's `crouch(0.14)` and `rumpLift(0.06)` were tuned on the assumption that bent knees absorb the lowered body. With straight legs:

- At mid-stance the front hooves sink about 1.4 px into the ground.
- As a hoof moves forward or back, `StraightLeg` switches into its tilt mode and the leg swings quickly. This is the same mechanism as the walk jolt (issue 4), only stronger.

**Fix:** either put `gallopKnees` back, or set `crouch` and `rumpLift` to roughly 0 for straight-legged running. The README still lists `gallopKnees`, and its `gallop` row says "the front knees take up the rest".

### 3. Anything fast counts as running, not just panicking
The `STANDING → RUNNING` transition only checks `groundSpeed`, which is how far the cow moved since the last tick. That's also true when it's in a minecart or boat, dragged on a lead, pushed by a water current, or knocked back.

`gallopTail` lifts the tail by a fixed `0.6F` that isn't scaled by stride, so a cow sitting in a boat holds its tail up, and its walk ears and head bob switch off.

**Fix:** require `!status.entity().isPassenger() && status.limbSwingAmount() > ~0.3` as well as the speed.

## Buggy or rough

### 4. The walk legs jolt at the ends of the stride
`StraightLeg`'s tilt mode overshoots when a hoof lifts (0.22 → 0.32 rad), so the leg twitches back and forth before swinging the other way.

**Fix:** make straight legs only aim at the hoof, and lift the hoof with a `sin²` curve so it leaves the ground smoothly.

### 5. Random timed rules fire as soon as they're allowed again
For `START_EVERY` rules (`earTwitch`, `tailSwish`, `flyShake`, the chicken's `tailWiggle`), the countdown keeps running while the rule isn't allowed. If it runs out during that time, the rule fires the moment it's allowed again. A cow that stops walking, stops running or wakes up therefore often twitches, swishes or shakes straight away.

**Fix:** in `Animator.updatePlayback`, if the start time passes while the rule isn't allowed, pick a new time instead of firing.

### 6. Feet slide briefly when switching between walk and gallop
The two rules cross-fade over about 0.3 s, but their footfalls are timed differently. While they blend, a hoof that's planted in one gait and lifted in the other hovers halfway or slides. It's minor; shorter fades would hide it.

### 7. Not confirmed in-game yet
- The direction of the gallop tail lift (`CowMoves.gallopTail`, `0.6F`).
- The running thresholds `START_RUNNING_SPEED` 0.16 and `STOP_RUNNING_SPEED` 0.12. They're calculated, not measured.

## Missing features

- **Flat ground only:** legs fit to a fixed `GROUND_Y`, so hooves float or sink on stairs, slabs and slopes. There is no terrain probing yet.
- **Eight animals:** chickens, cows, pigs, sheep, llamas, turtles, axolotls and rabbits use the framework. Horses are still on the old per-model code.
- **No tests in the repo:** the randomized `Pose` equivalence test only existed in a scratch folder. It's worth adding as a unit test.
- **Missing cow behaviours:** no reaction to being hit, no turning on the spot, and no swimming. The walk plays in water with legs fitted to an imaginary floor.
