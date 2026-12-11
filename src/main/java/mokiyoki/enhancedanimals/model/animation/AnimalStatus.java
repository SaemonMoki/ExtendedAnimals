package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class AnimalStatus {
    //0.6662 is what vanilla multiplies limbSwing by for its leg swing don't ask me it just IS... thank you mojang
    private static final float VANILLA_WALK_MULTIPLIER = 0.6662F;
    private static final float MAX_TURN_PER_FRAME = Mth.HALF_PI * 0.5F;
    private static final float TURN_SPEED_RESPONSIVENESS = 8.0F;

    private LivingEntity entity;
    private float seconds;
    private float deltaSeconds;
    private float limbSwing;
    private float limbSwingAmount;
    private float headYaw;
    private float headPitch;
    private boolean moving;
    private boolean onGround;
    private float horizontalSpeedSqr;
    private float groundSpeed;
    private float lastBodyYaw = Float.NaN;
    private float turned;
    private float turnSpeed;
    private float health;
    private Enum<?> state;
    private float secondsInState;
    private ModelPartLinks partLinks;

    void update(LivingEntity entity, float seconds, float deltaSeconds, float partialTick, float limbSwing, float limbSwingAmount, float netHeadYawDegrees, float headPitchDegrees) {
        this.entity = entity;
        this.seconds = seconds;
        this.deltaSeconds = deltaSeconds;
        this.limbSwing = limbSwing;
        this.limbSwingAmount = limbSwingAmount;
        this.headYaw = netHeadYawDegrees * Mth.DEG_TO_RAD;
        this.headPitch = headPitchDegrees * Mth.DEG_TO_RAD;
        this.horizontalSpeedSqr = (float) entity.getDeltaMovement().horizontalDistanceSqr();
        double movedX = entity.getX() - entity.xOld;
        double movedZ = entity.getZ() - entity.zOld;
        this.groundSpeed = (float) Math.sqrt(movedX * movedX + movedZ * movedZ);
        this.moving = this.horizontalSpeedSqr > 1.0E-7F || entity.xOld != entity.getX() || entity.zOld != entity.getZ();
        this.onGround = entity.isOnGround();
        this.health = entity.getMaxHealth() > 0.0F ? entity.getHealth() / entity.getMaxHealth() : 1.0F;
        updateTurning(Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot), deltaSeconds);
    }

    //keeps a running total of how far the body has spun, like limbSwing but for turning
    private void updateTurning(float bodyYaw, float deltaSeconds) {
        float change = Float.isNaN(this.lastBodyYaw) ? 0.0F : Mth.wrapDegrees(bodyYaw - this.lastBodyYaw) * Mth.DEG_TO_RAD;
        this.lastBodyYaw = bodyYaw;
        //a big snap is a spawn or teleport, not a turn
        if (deltaSeconds <= 0.0F || Math.abs(change) > MAX_TURN_PER_FRAME) {
            return;
        }
        this.turned += change;
        this.turnSpeed = AnimMath.damp(this.turnSpeed, change / deltaSeconds, TURN_SPEED_RESPONSIVENESS, deltaSeconds);
    }

    void setPartLinks(ModelPartLinks partLinks) {
        this.partLinks = partLinks;
    }

    void setState(Enum<?> state, float secondsInState) {
        this.state = state;
        this.secondsInState = secondsInState;
    }

    public LivingEntity entity() { return this.entity; }
    public ModelPartLinks partLinks() { return this.partLinks; }
    public float seconds() { return this.seconds; }
    public float deltaSeconds() { return this.deltaSeconds; }
    public float limbSwing() { return this.limbSwing; }
    public float limbSwingAmount() { return this.limbSwingAmount; }
    public float walkPhase() { return this.limbSwing * VANILLA_WALK_MULTIPLIER; }
    public float walkAmount() { return Math.min(1.0F, this.limbSwingAmount); }
    public float headYaw() { return this.headYaw; }
    public float headPitch() { return this.headPitch; }
    public boolean isLooking() { return this.headYaw != 0.0F || this.headPitch != 0.0F; }
    public boolean isMoving() { return this.moving; }
    public boolean isOnGround() { return this.onGround; }
    public float horizontalSpeedSqr() { return this.horizontalSpeedSqr; }
    public float groundSpeed() { return this.groundSpeed; }
    public float turned() { return this.turned; }
    public float turnSpeed() { return this.turnSpeed; }
    public boolean isTurning(float minSpeed) { return Math.abs(this.turnSpeed) > minSpeed; }
    public float health() { return this.health; }
    public boolean isHurt() { return this.health < 1.0F; }
    public Enum<?> state() { return this.state; }
    public float secondsInState() { return this.secondsInState; }

    public boolean isIn(Enum<?>... states) {
        for (Enum<?> s : states) {
            if (s == this.state) {
                return true;
            }
        }
        return false;
    }
}
