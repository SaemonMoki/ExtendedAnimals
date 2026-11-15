package mokiyoki.enhancedanimals.model.animation.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import mokiyoki.enhancedanimals.debug.AnimalLineup;
import mokiyoki.enhancedanimals.model.animation.AnimatorRegistry;
import mokiyoki.enhancedanimals.model.animation.Layer;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.TextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = Reference.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AnimationDebugCommands {
    private static final String[] HELP = {
            "/animdebug skeleton [on|off]  - draw joints, bones and IK targets",
            "/animdebug labels [on|off]    - name the joints of the animal you look at",
            "/animdebug panel [on|off]     - show state and layer weights of the animal you look at",
            "/animdebug speed <multiplier> - slow down or speed up every animation",
            "/animdebug pause | resume     - freeze or unfreeze animation time",
            "/animdebug play <layer>       - force a layer on for every animal that has it",
            "/animdebug state <state>      - force every animal into a state",
            "/animdebug stop               - stop forcing layers and states",
            "/animdebug reload             - rebuild every animator after a code hot-swap",
            "/animdebug lineup <animal>    - spawn a row of body variants (needs cheats)",
            "/animdebug lineup clear       - remove lineup animals",
            "/animdebug off                - turn all debugging off"
    };

    private static final SuggestionProvider<CommandSourceStack> LAYERS = (context, builder) -> SharedSuggestionProvider.suggest(layerNames(), builder);
    private static final SuggestionProvider<CommandSourceStack> STATES = (context, builder) -> SharedSuggestionProvider.suggest(stateNames(), builder);
    private static final SuggestionProvider<CommandSourceStack> ANIMALS = (context, builder) -> SharedSuggestionProvider.suggest(lineupChoices(), builder);

    private AnimationDebugCommands() {
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("animdebug")
                .executes(AnimationDebugCommands::help)
                .then(toggle("skeleton", AnimationDebug::showSkeleton, AnimationDebug::setShowSkeleton))
                .then(toggle("labels", AnimationDebug::showLabels, AnimationDebug::setShowLabels))
                .then(toggle("panel", AnimationDebug::showPanel, AnimationDebug::setShowPanel))
                .then(Commands.literal("speed")
                        .then(Commands.argument("multiplier", FloatArgumentType.floatArg(0.0F, 10.0F))
                                .executes(ctx -> {
                                    AnimationDebug.setSpeed(FloatArgumentType.getFloat(ctx, "multiplier"));
                                    return reply(ctx, "Animation speed x" + AnimationDebug.speed());
                                })))
                .then(Commands.literal("pause").executes(ctx -> {
                    AnimationDebug.setPaused(true);
                    return reply(ctx, "Animations paused");
                }))
                .then(Commands.literal("resume").executes(ctx -> {
                    AnimationDebug.setPaused(false);
                    return reply(ctx, "Animations resumed");
                }))
                .then(Commands.literal("play")
                        .then(Commands.argument("layer", StringArgumentType.word()).suggests(LAYERS)
                                .executes(ctx -> {
                                    String layer = StringArgumentType.getString(ctx, "layer");
                                    if (!layerNames().contains(layer)) {
                                        return reply(ctx, "No layer called '" + layer + "'. Known layers: " + String.join(", ", layerNames()));
                                    }
                                    AnimationDebug.forceLayer(layer);
                                    return reply(ctx, "Forcing layer '" + layer + "' on. Use /animdebug stop to release it");
                                })))
                .then(Commands.literal("state")
                        .then(Commands.argument("state", StringArgumentType.word()).suggests(STATES)
                                .executes(ctx -> {
                                    String state = StringArgumentType.getString(ctx, "state");
                                    AnimationDebug.forceState(state);
                                    return reply(ctx, "Forcing state '" + state + "'. Use /animdebug stop to release it");
                                })))
                .then(Commands.literal("stop").executes(ctx -> {
                    AnimationDebug.forceLayer(null);
                    AnimationDebug.forceState(null);
                    return reply(ctx, "No longer forcing any layer or state");
                }))
                .then(Commands.literal("reload").executes(ctx -> {
                    AnimatorRegistry.reloadAll();
                    return reply(ctx, "Rebuilt " + AnimatorRegistry.all().size() + " animator(s)");
                }))
                .then(Commands.literal("lineup")
                        .then(Commands.argument("animal", StringArgumentType.word()).suggests(ANIMALS)
                                .executes(ctx -> {
                                    String animal = StringArgumentType.getString(ctx, "animal");
                                    if (Minecraft.getInstance().player == null) {
                                        return 0;
                                    }
                                    Minecraft.getInstance().player.chat("/animlineup " + animal);
                                    return 1;
                                })))
                .then(Commands.literal("off").executes(ctx -> {
                    AnimationDebug.resetAll();
                    SkeletonRecorder.clear();
                    return reply(ctx, "Animation debugging off");
                })));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> toggle(String name, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Commands.literal(name)
                .executes(ctx -> {
                    setter.accept(!getter.get());
                    return reply(ctx, name + " " + (getter.get() ? "on" : "off"));
                })
                .then(Commands.literal("on").executes(ctx -> {
                    setter.accept(true);
                    return reply(ctx, name + " on");
                }))
                .then(Commands.literal("off").executes(ctx -> {
                    setter.accept(false);
                    return reply(ctx, name + " off");
                }));
    }

    private static int help(CommandContext<CommandSourceStack> ctx) {
        for (String line : HELP) {
            ctx.getSource().sendSuccess(new TextComponent(line), false);
        }
        return 1;
    }

    private static int reply(CommandContext<CommandSourceStack> ctx, String message) {
        ctx.getSource().sendSuccess(new TextComponent(message), false);
        return 1;
    }

    private static List<String> lineupChoices() {
        List<String> choices = new ArrayList<>(AnimalLineup.names());
        choices.add("clear");
        return choices;
    }

    private static List<String> layerNames() {
        List<String> names = new ArrayList<>();
        for (AnimatorRegistry.Handle<?> handle : AnimatorRegistry.all()) {
            for (Layer<?> layer : handle.get().layers()) {
                if (!names.contains(layer.name())) {
                    names.add(layer.name());
                }
            }
        }
        return names;
    }

    private static List<String> stateNames() {
        List<String> names = new ArrayList<>();
        for (AnimatorRegistry.Handle<?> handle : AnimatorRegistry.all()) {
            if (handle.get().states() != null) {
                for (Enum<?> state : handle.get().states().states()) {
                    if (!names.contains(state.name())) {
                        names.add(state.name());
                    }
                }
            }
        }
        return names;
    }
}
