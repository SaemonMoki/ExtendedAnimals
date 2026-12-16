package mokiyoki.enhancedanimals.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MudSplatParticle extends TerrainParticle {

    protected MudSplatParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, BlockState state) {
        super(level, x, y, z, xd, yd, zd, state);
        TextureAtlasSprite top = topSprite(level, state);
        if (top != null) {
            this.setSprite(top);
        }
    }

    private static TextureAtlasSprite topSprite(ClientLevel level, BlockState state) {
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        for (BakedQuad quad : model.getQuads(state, Direction.UP, level.random)) {
            return quad.getSprite();
        }
        for (BakedQuad quad : model.getQuads(state, null, level.random)) {
            if (quad.getDirection() == Direction.UP) {
                return quad.getSprite();
            }
        }
        return null;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<BlockParticleOption> {
        @Override
        public Particle createParticle(BlockParticleOption options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            BlockState state = options.getState();
            return state.isAir() ? null : new MudSplatParticle(level, x, y, z, xd, yd, zd, state);
        }
    }
}
