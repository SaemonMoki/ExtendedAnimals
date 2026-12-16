package mokiyoki.enhancedanimals.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WaterDripParticle extends TextureSheetParticle {

    protected WaterDripParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.setSize(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.lifetime = (int) (64.0D / (this.random.nextDouble() * 0.8D + 0.2D));
        this.setColor(0.2F, 0.3F, 1.0F);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
            return;
        }

        this.yd -= this.gravity;
        this.move(this.xd, this.yd, this.zd);
        if (this.onGround) {
            this.remove();
            return;
        }

        this.xd *= 0.98D;
        this.yd *= 0.98D;
        this.zd *= 0.98D;

        BlockPos pos = new BlockPos(this.x, this.y, this.z);
        FluidState fluid = this.level.getFluidState(pos);
        if (!fluid.isEmpty() && this.y < pos.getY() + fluid.getHeight(this.level, pos)) {
            this.remove();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            WaterDripParticle particle = new WaterDripParticle(level, x, y, z);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
