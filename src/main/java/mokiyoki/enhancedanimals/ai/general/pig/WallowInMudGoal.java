package mokiyoki.enhancedanimals.ai.general.pig;

import mokiyoki.enhancedanimals.ai.general.AIStatus;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.entity.EnhancedPig;
import mokiyoki.enhancedanimals.entity.EnvironmentEffect;
import mokiyoki.enhancedanimals.init.ModParticles;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class WallowInMudGoal extends Goal {
    private final EnhancedPig pig;
    private int ticks;
    private boolean muddied;
    private BlockParticleOption splats;
    private int nextSplatAt;

    public WallowInMudGoal(EnhancedPig pig) {
        this.pig = pig;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!this.pig.wantsToWallow()) {
            return false;
        }
        if (this.pig.getEnvironmentEffect() == EnvironmentEffect.MUDDY || isInterrupted() || !isOnMud()) {
            this.pig.clearWallowUrge();
            return false;
        }
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.ticks < EnhancedPig.MUD_SHAKE_START_TICKS + EnhancedPig.MUD_SHAKE_TICKS && !isInterrupted();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.pig.clearWallowUrge();
        this.ticks = 0;
        this.muddied = false;
        this.splats = new BlockParticleOption(ModParticles.MUD_SPLAT.get(), this.pig.level.getBlockState(this.pig.getOnPos()));
        this.nextSplatAt = EnhancedPig.WALLOW_RUB_START_TICKS + 10;
        holdStill();
        this.pig.setWallowing(true);
    }

    @Override
    public void tick() {
        holdStill();
        this.ticks++;
        if (!this.muddied && this.ticks >= EnhancedPig.WALLOW_MUDDY_AT_TICKS) {
            this.pig.setEnvironmentEffect(EnvironmentEffect.MUDDY);
            this.muddied = true;
        }
        if (this.ticks >= EnhancedPig.WALLOW_TICKS && this.pig.isWallowing()) {
            this.pig.setWallowing(false);
        }
        if (this.ticks < EnhancedPig.WALLOW_TICKS && this.ticks >= this.nextSplatAt) {
            splatWhileRubbing();
            this.nextSplatAt = this.ticks + 3 + this.pig.getRandom().nextInt(5);
        }
        int shakeTicks = this.ticks - EnhancedPig.MUD_SHAKE_START_TICKS;
        if (shakeTicks == 0) {
            this.pig.setShakingOffMud(true);
        } else if (shakeTicks == EnhancedPig.MUD_SHAKE_SIGNAL_TICKS) {
            this.pig.setShakingOffMud(false);
        }
        if (shakeTicks >= 3 && shakeTicks <= 32) {
            flingWhileShaking(shakeTicks);
        }
    }

    private void splatWhileRubbing() {
        if (this.pig.level instanceof ServerLevel level) {
            double spread = this.pig.getBbWidth() * 0.5D;
            level.sendParticles(this.splats,
                    this.pig.getX(), this.pig.getY() + 0.1D, this.pig.getZ(), 2 + this.pig.getRandom().nextInt(3),
                    spread, 0.05D, spread, 0.08D);
        }
    }

    private void flingWhileShaking(int shakeTicks) {
        if (this.pig.level instanceof ServerLevel level) {
            boolean bodyShaking = shakeTicks >= 9;
            double height = this.pig.getBbHeight() * (bodyShaking ? 0.5D : 0.75D);
            double spread = this.pig.getBbWidth() * (bodyShaking ? 0.45D : 0.25D);
            int count = (bodyShaking ? 5 : 2) + this.pig.getRandom().nextInt(4);
            level.sendParticles(this.splats,
                    this.pig.getX(), this.pig.getY() + height, this.pig.getZ(), count,
                    spread, this.pig.getBbHeight() * 0.2D, spread, 0.25D);
        }
    }

    @Override
    public void stop() {
        this.pig.setWallowing(false);
        this.pig.setShakingOffMud(false);
        if (this.pig.getAIStatus() == AIStatus.FOCUSED) {
            this.pig.setAIStatus(AIStatus.NONE);
        }
    }

    private void holdStill() {
        this.pig.getNavigation().stop();
        this.pig.setAIStatus(AIStatus.FOCUSED);
    }

    private boolean isOnMud() {
        return this.pig.isOnGround() && EnhancedAnimalAbstract.isMud(this.pig.level.getBlockState(this.pig.getOnPos()));
    }

    private boolean isInterrupted() {
        return this.pig.isInWaterRainOrBubble()
                || this.pig.isAnimalSleeping()
                || this.pig.isAngry()
                || this.pig.getTarget() != null
                || this.pig.hurtTime > 0
                || this.pig.isVehicle()
                || this.pig.isPassenger();
    }
}
