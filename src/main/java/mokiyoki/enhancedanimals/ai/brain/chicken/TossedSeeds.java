package mokiyoki.enhancedanimals.ai.brain.chicken;

import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.init.ModMemoryModuleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.Tags;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class TossedSeeds {
    public static final int ALERT_RADIUS = 15;
    public static final int PECKING_TICKS = 100;
    private static final int ALERT_EXPIRY_TICKS = 200;

    private static final Map<ItemEntity, Pile> PILES = new WeakHashMap<>();

    private TossedSeeds() {
    }

    public static boolean isSeeds(ItemStack stack) {
        return stack.is(Tags.Items.SEEDS);
    }

    public static void alertChickensNear(ItemEntity seeds) {
        double radiusSqr = ALERT_RADIUS * ALERT_RADIUS;
        for (EnhancedChicken chicken : seeds.level.getEntitiesOfClass(EnhancedChicken.class, seeds.getBoundingBox().inflate(ALERT_RADIUS),
                chicken -> !chicken.isNoAi() && chicken.distanceToSqr(seeds) <= radiusSqr)) {
            chicken.getBrain().setMemoryWithExpiry(ModMemoryModuleTypes.SEEDS_TOSSED_NEARBY.get(), seeds, ALERT_EXPIRY_TICKS);
        }
    }

    static void startPecking(ItemEntity seeds, EnhancedChicken chicken, long gameTime) {
        PILES.computeIfAbsent(seeds, s -> new Pile(gameTime + PECKING_TICKS)).peckers.add(chicken);
    }

    static void stopPecking(ItemEntity seeds, EnhancedChicken chicken) {
        Pile pile = PILES.get(seeds);
        if (pile != null) {
            pile.peckers.remove(chicken);
            if (pile.peckers.isEmpty()) {
                PILES.remove(seeds);
            }
        }
    }

    static boolean finishIfEaten(ItemEntity seeds, long gameTime) {
        Pile pile = PILES.get(seeds);
        if (pile == null || gameTime < pile.eatenAt) {
            return false;
        }
        PILES.remove(seeds);
        ItemStack stack = seeds.getItem();
        for (EnhancedChicken chicken : pile.peckers) {
            chicken.decreaseHunger(chicken.getHungerRestored(stack));
        }
        seeds.level.playSound(null, seeds.getX(), seeds.getY(), seeds.getZ(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.5F, 1.2F);
        seeds.discard();
        return true;
    }

    private static final class Pile {
        private final long eatenAt;
        private final Set<EnhancedChicken> peckers = new LinkedHashSet<>();

        private Pile(long eatenAt) {
            this.eatenAt = eatenAt;
        }
    }
}
