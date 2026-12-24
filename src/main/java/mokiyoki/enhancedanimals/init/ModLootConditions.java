package mokiyoki.enhancedanimals.init;

import mokiyoki.enhancedanimals.advancement.GeneticsCondition;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.core.Registry;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModLootConditions {

    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS_DEFERRED_REGISTRY = DeferredRegister.create(Registry.LOOT_ITEM_REGISTRY, Reference.MODID);

    public static final RegistryObject<LootItemConditionType> GENETICS = LOOT_CONDITIONS_DEFERRED_REGISTRY.register("genetics", () -> new LootItemConditionType(new GeneticsCondition.Serializer()));

    public static void register(IEventBus modEventBus) {
        LOOT_CONDITIONS_DEFERRED_REGISTRY.register(modEventBus);
    }
}
