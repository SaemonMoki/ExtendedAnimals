package mokiyoki.enhancedanimals.init;

import mokiyoki.enhancedanimals.util.Reference;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES_DEFERRED_REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Reference.MODID);

    public static final RegistryObject<SimpleParticleType> FEATHER = PARTICLE_TYPES_DEFERRED_REGISTRY.register("feather", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> WATER_DRIP = PARTICLE_TYPES_DEFERRED_REGISTRY.register("water_drip", () -> new SimpleParticleType(false));
    public static final RegistryObject<ParticleType<BlockParticleOption>> MUD_SPLAT = PARTICLE_TYPES_DEFERRED_REGISTRY.register("mud_splat", () -> new ParticleType<BlockParticleOption>(false, BlockParticleOption.DESERIALIZER) {
        @Override
        public Codec<BlockParticleOption> codec() {
            return BlockParticleOption.codec(this);
        }
    });

    public static void register(IEventBus modEventBus) {
        PARTICLE_TYPES_DEFERRED_REGISTRY.register(modEventBus);
    }
}
