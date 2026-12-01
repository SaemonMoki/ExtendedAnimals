package mokiyoki.enhancedanimals.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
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

    private AnimationLineupCommand() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("animlineup").requires(source -> source.hasPermission(2));
        for (AnimalLineup lineup : AnimalLineup.ALL) {
            command.then(Commands.literal(lineup.name()).executes(ctx -> spawn(ctx, lineup)));
        }
        event.getDispatcher().register(command.then(Commands.literal("clear").executes(AnimationLineupCommand::clear)));
    }

    private static int spawn(CommandContext<CommandSourceStack> ctx, AnimalLineup lineup) throws CommandSyntaxException {
        List<LineupVariant> variants = lineup.variants();
        double spacing = lineup.spacing();
        long adultAge = lineup.adultAge();
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ServerLevel level = ctx.getSource().getLevel();

        Vec3 forward = Vec3.directionFromRotation(0.0F, player.getYRot()).normalize();
        Vec3 sideways = new Vec3(-forward.z, 0.0D, forward.x);
        Vec3 centre = player.position().add(forward.scale(2.0D + spacing * 1.5D));
        float faceThePlayer = player.getYRot() + 180.0F;

        Genes shared = null;
        for (int i = 0; i < variants.size(); i++) {
            LineupVariant variant = variants.get(i);
            EnhancedAnimalAbstract animal = lineup.entityType().create(level);
            if (animal == null) {
                continue;
            }
            Vec3 at = centre.add(sideways.scale((i - (variants.size() - 1) / 2.0D) * spacing));
            animal.moveTo(at.x, at.y, at.z, faceThePlayer, 0.0F);
            animal.setYHeadRot(faceThePlayer);
            animal.setYBodyRot(faceThePlayer);
            animal.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(at)), MobSpawnType.COMMAND, null, null);

            //Genes copies share the same arrays, clone them or every animal ends up with the same genes once saved
            if (shared == null) {
                shared = new Genes(animal.getGenes().getSexlinkedGenes().clone(), animal.getGenes().getAutosomalGenes().clone());
            }
            Genes genes = new Genes(shared.getSexlinkedGenes().clone(), shared.getAutosomalGenes().clone());
            variant.genes().accept(genes);
            animal.setGenes(genes);
            animal.setIsFemale(variant.isFemale());
            animal.setInitialDefaults();

            animal.setAge(0);
            animal.setBirthTime(level, variant.isBaby() ? 0L : -(adultAge * 2L));

            animal.setCustomName(new TextComponent(variant.name()));
            animal.setCustomNameVisible(true);
            animal.setPersistenceRequired();
            animal.addTag(LINEUP_TAG);
            if (animal.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
                animal.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0D);
            }
            level.addFreshEntity(animal);
        }

        ctx.getSource().sendSuccess(new TextComponent("spawned " + variants.size()), false);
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
        ctx.getSource().sendSuccess(new TextComponent("removed " + toRemove.size()), false);
        return toRemove.size();
    }
}
