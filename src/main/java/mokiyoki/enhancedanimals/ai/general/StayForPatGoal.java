package mokiyoki.enhancedanimals.ai.general;

import mokiyoki.enhancedanimals.entity.EnhancedCow;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class StayForPatGoal extends Goal {
    private final EnhancedCow cow;

    public StayForPatGoal(EnhancedCow cow) {
        this.cow = cow;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.cow.getPatter() != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.cow.getNavigation().stop();
        this.cow.setAIStatus(AIStatus.FOCUSED);
    }

    @Override
    public void tick() {
        this.cow.setAIStatus(AIStatus.FOCUSED);
    }

    @Override
    public void stop() {
        if (this.cow.getAIStatus() == AIStatus.FOCUSED) {
            this.cow.setAIStatus(AIStatus.NONE);
        }
    }
}
