package mokiyoki.enhancedanimals.ai.brain.chicken;

import com.google.common.collect.ImmutableMap;
import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.entity.EnvironmentEffect;
import mokiyoki.enhancedanimals.init.ModMemoryModuleTypes;
import mokiyoki.enhancedanimals.init.ModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.state.BlockState;

public class DustBathe extends Behavior<EnhancedChicken> {

    private EnvironmentEffect result;
    private BlockState bathedIn;
    private long finishAt;
    private boolean finished;

    public DustBathe() {
        super(ImmutableMap.<MemoryModuleType<?>, MemoryStatus>builder()
                .put(ModMemoryModuleTypes.DUST_BATH.get(), MemoryStatus.VALUE_PRESENT)
                .put(ModMemoryModuleTypes.PAUSE_BRAIN.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.FOCUS_BRAIN.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.SLEEPING.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.ROOSTING.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.EGG_LAYING.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.BROODY.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.SEEKING_SHELTER.get(), MemoryStatus.VALUE_ABSENT)
                .put(ModMemoryModuleTypes.SEEKING_NEST.get(), MemoryStatus.VALUE_ABSENT)
                .build(), EnhancedChicken.DUST_BATH_TICKS + 20);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, EnhancedChicken chicken) {
        if (chicken.isBrooding() || chicken.isPassenger() || isPanicking(chicken) || !canBatheHere(level, chicken)) {
            chicken.getBrain().eraseMemory(ModMemoryModuleTypes.DUST_BATH.get());
            return false;
        }
        return true;
    }

    @Override
    protected void start(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        Brain<EnhancedChicken> brain = chicken.getBrain();
        this.result = brain.getMemory(ModMemoryModuleTypes.DUST_BATH.get()).orElseThrow();
        this.bathedIn = level.getBlockState(chicken.getOnPos());
        brain.eraseMemory(ModMemoryModuleTypes.DUST_BATH.get());
        brain.setMemory(ModMemoryModuleTypes.FOCUS_BRAIN.get(), true);
        holdStill(chicken);
        chicken.setDustBathing(true);
        this.finishAt = gameTime + EnhancedChicken.DUST_BATH_TICKS;
        this.finished = false;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        return !this.finished
                && !isPanicking(chicken)
                && !chicken.isPassenger()
                && !chicken.getBrain().hasMemoryValue(ModMemoryModuleTypes.PAUSE_BRAIN.get())
                && !chicken.getBrain().hasMemoryValue(ModMemoryModuleTypes.SLEEPING.get());
    }

    @Override
    protected void tick(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        holdStill(chicken);
        if (gameTime >= this.finishAt) {
            chicken.setEnvironmentEffect(this.result, this.bathedIn);
            this.finished = true;
        }
    }

    @Override
    protected void stop(ServerLevel level, EnhancedChicken chicken, long gameTime) {
        Brain<EnhancedChicken> brain = chicken.getBrain();
        brain.eraseMemory(ModMemoryModuleTypes.FOCUS_BRAIN.get());
        brain.eraseMemory(ModMemoryModuleTypes.PAUSE_WALKING.get());
        chicken.setDustBathing(false);
        this.result = null;
        this.bathedIn = null;
    }

    private static void holdStill(EnhancedChicken chicken) {
        Brain<EnhancedChicken> brain = chicken.getBrain();
        chicken.getNavigation().stop();
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
        brain.setMemory(ModMemoryModuleTypes.PAUSE_WALKING.get(), true);
    }

    private static boolean canBatheHere(ServerLevel level, EnhancedChicken chicken) {
        BlockState standingOn = level.getBlockState(chicken.getOnPos());
        return chicken.isOnGround() && !chicken.isInWaterRainOrBubble() && standingOn.is(ModTags.Blocks.DIRTY);
    }

    private static boolean isPanicking(EnhancedChicken chicken) {
        return chicken.getBrain().isActive(Activity.PANIC);
    }
}
