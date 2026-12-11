package mokiyoki.enhancedanimals.init;

import com.mojang.serialization.Codec;
import mokiyoki.enhancedanimals.entity.EnvironmentEffect;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.core.SerializableUUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;
import java.util.UUID;

public class ModMemoryModuleTypes {

    public static final DeferredRegister<MemoryModuleType<?>> MEMORY_MODULE_TYPE_DEFERRED_REGISTRY = DeferredRegister.create(ForgeRegistries.MEMORY_MODULE_TYPES, Reference.MODID);

    public static final RegistryObject<MemoryModuleType<Boolean>> HAS_EGG = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("has_egg", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> PAUSE_BRAIN = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("pause_brain", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> PAUSE_WALKING = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("pause_walking", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Integer>> PAUSE_BETWEEN_EATING = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("pause_between_eating", () -> new MemoryModuleType<Integer>(Optional.of(Codec.INT)));
    public static final RegistryObject<MemoryModuleType<Boolean>> FOCUS_BRAIN = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("focus_brain", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> SEEKING_SHELTER = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("seeking_shelter", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> SEEKING_FOOD = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("seeking_food", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> BROODY = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("broody", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> EGG_LAYING = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("egg_laying", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> ROOSTING = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("roosting", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> SEEKING_NEST = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("nesting", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> SLEEPING = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("sleeping", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<Boolean>> HUNGRY = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("hungry", () -> new MemoryModuleType<Boolean>(Optional.of(Codec.BOOL)));
    public static final RegistryObject<MemoryModuleType<UUID>> MOTHER_UUID = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("mother_uuid", () -> new MemoryModuleType<UUID>(Optional.of(SerializableUUID.CODEC)));
    public static final RegistryObject<MemoryModuleType<ItemEntity>> SEEDS_TOSSED_NEARBY = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("seeds_tossed_nearby", () -> new MemoryModuleType<ItemEntity>(Optional.empty()));
    public static final RegistryObject<MemoryModuleType<EnvironmentEffect>> DUST_BATH = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("dust_bath", () -> new MemoryModuleType<EnvironmentEffect>(Optional.empty()));
    public static final RegistryObject<MemoryModuleType<LivingEntity>> MOTHER = MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register("mother", () -> new MemoryModuleType<LivingEntity>(Optional.empty()));

    public static void register(IEventBus modEventBus) {
        MEMORY_MODULE_TYPE_DEFERRED_REGISTRY.register(modEventBus);
    }
}
