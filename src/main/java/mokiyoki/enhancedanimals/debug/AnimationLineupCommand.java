package mokiyoki.enhancedanimals.debug;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.init.ModEntities;
import mokiyoki.enhancedanimals.util.Genes;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Reference.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AnimationLineupCommand {
    public static final String LINEUP_TAG = "eanimod_animation_lineup";
    private static final double SPACING = 1.5D;
    private static final double DISTANCE_IN_FRONT = 4.0D;

    private AnimationLineupCommand() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("animlineup")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("chicken").executes(AnimationLineupCommand::spawnChickens))
                .then(Commands.literal("clear").executes(AnimationLineupCommand::clear)));
    }

    private static int spawnChickens(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ServerLevel level = ctx.getSource().getLevel();
        List<LineupVariant> variants = ChickenLineup.VARIANTS;

        Vec3 forward = Vec3.directionFromRotation(0.0F, player.getYRot()).normalize();
        Vec3 sideways = new Vec3(-forward.z, 0.0D, forward.x);
        Vec3 centre = player.position().add(forward.scale(DISTANCE_IN_FRONT));
        float faceThePlayer = player.getYRot() + 180.0F;
        long adultAge = GeneticAnimalsConfig.COMMON.adultAgeChicken.get();

        Genes shared = null;
        for (int i = 0; i < variants.size(); i++) {
            LineupVariant variant = variants.get(i);
            EnhancedChicken chicken = ModEntities.ENHANCED_CHICKEN.get().create(level);
            if (chicken == null) {
                continue;
            }
            Vec3 at = centre.add(sideways.scale((i - (variants.size() - 1) / 2.0D) * SPACING));
            chicken.moveTo(at.x, at.y, at.z, faceThePlayer, 0.0F);
            chicken.setYHeadRot(faceThePlayer);
            chicken.setYBodyRot(faceThePlayer);
            chicken.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(at)), MobSpawnType.COMMAND, null, null);

            if (shared == null) {
                shared = new Genes(chicken.getGenes());
            }
            Genes genes = new Genes(shared);
            variant.genes().accept(genes);
            chicken.setGenes(genes);
            chicken.setIsFemale(variant.isFemale());
            chicken.setInitialDefaults();

            chicken.setAge(0);
            chicken.setBirthTime(level, variant.isBaby() ? 0L : -(adultAge * 2L));

            chicken.setCustomName(new TextComponent(variant.name()));
            chicken.setCustomNameVisible(true);
            chicken.setPersistenceRequired();
            chicken.addTag(LINEUP_TAG);
            if (chicken.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
                chicken.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0D);
            }
            level.addFreshEntity(chicken);
        }

        ctx.getSource().sendSuccess(new TextComponent("Spawned " + variants.size() + " lineup chickens. Remove them with /animdebug lineup clear"), false);
        return variants.size();
    }

    private static int clear(CommandContext<CommandSourceStack> ctx) {
        List<Entity> toRemove = new ArrayList<>();
        for (Entity entity : ctx.getSource().getLevel().getAllEntities()) {
            if (entity instanceof EnhancedAnimalAbstract && entity.getTags().contains(LINEUP_TAG)) {
                toRemove.add(entity);
            }
        }
        toRemove.forEach(Entity::discard);
        ctx.getSource().sendSuccess(new TextComponent("Removed " + toRemove.size() + " lineup animals"), false);
        return toRemove.size();
    }
}
