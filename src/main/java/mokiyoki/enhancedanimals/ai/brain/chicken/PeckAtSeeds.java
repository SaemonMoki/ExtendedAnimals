package mokiyoki.enhancedanimals.ai.brain.chicken;

import com.google.common.collect.ImmutableMap;
import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.init.ModMemoryModuleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.schedule.Activity;

public class PeckAtSeeds extends Behavior<EnhancedChicken> {
    private static final float RUN_SPEED = 1.5F;
    private static final double PECKING_REACH = 1.0D;
    private static final double PUSHED_AWAY = 2.0D;
    private static final int GIVE_UP_TICKS = 300;

    private ItemEntity seeds;
    private boolean pecking;
    private long giveUpAt;

    public PeckAtSeeds() {
        super(ImmutableMap.<MemoryModuleType<?>, MemoryStatus>builder()
                .put(ModMemoryModuleTypes.SEEDS_TOSSED_NEARBY.get(), MemoryStatus.VALUE_PRESENT)
                .put(ModMemoryModuleTypes.PAUSE_BRAIN.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.FOCUS_BRAIN.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.SLEEPING.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.ROOSTING.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.EGG_LAYING.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.BROODY.get(), MemoryStatus.VALUE_ABSENT)
                .build(), 600);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, EnhancedChicken chicken) {
        ItemEntity tossed = chicken.getBrain().getMemory(ModMemoryModuleTypes.SEEDS_TOSSED_NEARBY.get()).orElse(null);
        if (tossed == null || !tossed.isAlive() || tossed.level != level) {
            chicken.getBrain().eraseMemory(ModMemoryModuleTypes.SEEDS_TOSSED_NEARBY.get());
            return false;
        }
        return !chicken.isBrooding() && !isPanicking(chicken);
    }

    @Override
    protected void start(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        Brain<EnhancedChicken> brain = chicken.getBrain();
        this.seeds = brain.getMemory(ModMemoryModuleTypes.SEEDS_TOSSED_NEARBY.get()).orElseThrow();
        brain.eraseMemory(ModMemoryModuleTypes.SEEDS_TOSSED_NEARBY.get());
        brain.setMemory(ModMemoryModuleTypes.FOCUS_BRAIN.get(), true);
        this.pecking = false;
        this.giveUpAt = gameTime + GIVE_UP_TICKS;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        Brain<EnhancedChicken> brain = chicken.getBrain();
        return this.seeds != null && this.seeds.isAlive()
                && !isPanicking(chicken)
                && !brain.hasMemoryValue(ModMemoryModuleTypes.PAUSE_BRAIN.get())
                && !brain.hasMemoryValue(ModMemoryModuleTypes.SLEEPING.get())
                && (this.pecking || gameTime < this.giveUpAt);
    }

    @Override
    protected void tick(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        if (TossedSeeds.finishIfEaten(this.seeds, gameTime)) {
            return;
        }

        double distance = horizontalDistance(chicken, this.seeds);
        if (!this.pecking) {
            if (this.seeds.isOnGround() && distance <= PECKING_REACH) {
                this.pecking = true;
                chicken.getNavigation().stop();
                chicken.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                chicken.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(this.seeds, false));
                chicken.setPeckingSeeds(true);
                TossedSeeds.startPecking(this.seeds, chicken, gameTime);
            } else {
                BehaviorUtils.setWalkAndLookTargetMemories(chicken, this.seeds, RUN_SPEED, 0);
            }
        } else if (distance > PUSHED_AWAY) {
            this.pecking = false;
            this.giveUpAt = gameTime + GIVE_UP_TICKS;
            chicken.setPeckingSeeds(false);
            TossedSeeds.stopPecking(this.seeds, chicken);
        }
    }

    @Override
    protected void stop(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        if (this.pecking && this.seeds != null) {
            TossedSeeds.stopPecking(this.seeds, chicken);
        }
        Brain<EnhancedChicken> brain = chicken.getBrain();
        brain.eraseMemory(ModMemoryModuleTypes.FOCUS_BRAIN.get());
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
        chicken.setPeckingSeeds(false);
        this.pecking = false;
        this.seeds = null;
    }

    private static boolean isPanicking(EnhancedChicken chicken) {
        return chicken.getBrain().isActive(Activity.PANIC);
    }

    private static double horizontalDistance(EnhancedChicken chicken, ItemEntity seeds) {
        double dx = chicken.getX() - seeds.getX();
        double dz = chicken.getZ() - seeds.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }
}
