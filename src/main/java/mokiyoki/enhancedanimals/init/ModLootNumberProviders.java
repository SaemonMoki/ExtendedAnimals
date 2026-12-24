package mokiyoki.enhancedanimals.init;

import mokiyoki.enhancedanimals.advancement.GeneCountProvider;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.core.Registry;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModLootNumberProviders {

    public static final DeferredRegister<LootNumberProviderType> LOOT_NUMBER_PROVIDERS_DEFERRED_REGISTRY = DeferredRegister.create(Registry.LOOT_NUMBER_PROVIDER_REGISTRY, Reference.MODID);

    public static final RegistryObject<LootNumberProviderType> GENE_COUNT = LOOT_NUMBER_PROVIDERS_DEFERRED_REGISTRY.register("gene_count", () -> new LootNumberProviderType(new GeneCountProvider.Serializer()));

    public static void register(IEventBus modEventBus) {
        LOOT_NUMBER_PROVIDERS_DEFERRED_REGISTRY.register(modEventBus);
    }
}
