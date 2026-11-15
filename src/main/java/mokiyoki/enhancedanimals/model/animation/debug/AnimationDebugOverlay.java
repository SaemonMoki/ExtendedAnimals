package mokiyoki.enhancedanimals.model.animation.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.model.animation.AnimatorState;
import mokiyoki.enhancedanimals.model.animation.Measure;
import mokiyoki.enhancedanimals.model.animation.Rig;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.client.gui.IIngameOverlay;
import net.minecraftforge.client.gui.OverlayRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class AnimationDebugOverlay {
    private static final int BACKGROUND = 0x90000000;
    private static final int WHITE = 0xFFFFFF;
    private static final int GREY = 0xA0A0A0;
    private static final int GREEN = 0x55FF55;
    private static final int YELLOW = 0xFFFF55;

    private static int targetId = -1;

    private AnimationDebugOverlay() {
    }

    public static void register() {
        OverlayRegistry.registerOverlayTop("Genetic Animals Animation Debug", (IIngameOverlay) AnimationDebugOverlay::render);
    }

    public static boolean isTarget(Entity entity) {
        return entity.getId() == targetId;
    }

    private static void render(ForgeIngameGui gui, PoseStack poseStack, float partialTick, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        updateTarget(minecraft);
        if (!AnimationDebug.showPanel() || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }

        List<Line> lines = new ArrayList<>();
        lines.add(new Line("Animation debug", YELLOW));
        lines.add(new Line(String.format("speed x%.2f%s   forced layer: %s   forced state: %s",
                AnimationDebug.speed(), AnimationDebug.isPaused() ? " (paused)" : "",
                orNone(AnimationDebug.forcedLayer()), orNone(AnimationDebug.forcedStateName())), GREY));

        Entity entity = targetId == -1 ? null : minecraft.level.getEntity(targetId);
        AnimatorState<?> state = entity instanceof EnhancedAnimalAbstract animal ? stateOf(animal) : null;
        if (state == null || state.animator() == null) {
            lines.add(new Line("Look at an animated animal to inspect it", WHITE));
        } else {
            lines.add(new Line(String.format("%s  #%d  animator '%s'", entity.getName().getString(), entity.getId(), state.animator().name()), WHITE));
            if (state.state() != null) {
                lines.add(new Line(String.format("state %s  (%.1fs)", state.state().name(), state.secondsInState()), WHITE));
            }
            lines.add(new Line("layers  (weight, time, mode)", GREY));
            for (AnimatorState.LayerStatus layer : state.layerStatuses()) {
                String time = layer.playing() || layer.weight() > 0.0F
                        ? (Float.isInfinite(layer.length()) ? String.format("%.1fs", layer.seconds()) : String.format("%.1f/%.1fs", layer.seconds(), layer.length()))
                        : "";
                lines.add(new Line(String.format(" %s %-11s %4.2f  %-9s %s", layer.weight() > 0.0F ? ">" : " ", layer.name(), layer.weight(), time, layer.mode()),
                        layer.weight() > 0.0F ? GREEN : GREY));
            }
            Rig rig = state.rig();
            StringBuilder measures = new StringBuilder("measures");
            for (Map.Entry<Measure, Float> measure : rig.measures().entrySet()) {
                measures.append(String.format("  %s %.2f", measure.getKey().name().toLowerCase(), measure.getValue()));
            }
            lines.add(new Line(measures.toString(), GREY));
            for (String extra : rig.describe()) {
                lines.add(new Line(extra, GREY));
            }
        }

        Font font = minecraft.font;
        int panelWidth = 0;
        for (Line line : lines) {
            panelWidth = Math.max(panelWidth, font.width(line.text()));
        }
        int x = 4;
        int y = 4;
        int lineHeight = font.lineHeight + 1;
        GuiComponent.fill(poseStack, x - 2, y - 2, x + panelWidth + 2, y + lines.size() * lineHeight + 1, BACKGROUND);
        for (Line line : lines) {
            font.draw(poseStack, line.text(), x, y, line.colour());
            y += lineHeight;
        }
    }

    private static void updateTarget(Minecraft minecraft) {
        Entity looked = minecraft.crosshairPickEntity;
        if (looked instanceof EnhancedAnimalAbstract animal && stateOf(animal) != null) {
            targetId = looked.getId();
        } else if (minecraft.level == null || (targetId != -1 && minecraft.level.getEntity(targetId) == null)) {
            targetId = -1;
        }
    }

    private static AnimatorState<?> stateOf(EnhancedAnimalAbstract animal) {
        AnimalModelData data = animal.getModelData();
        return data == null ? null : data.animatorState();
    }

    private static String orNone(String value) {
        return value == null ? "none" : value;
    }

    private record Line(String text, int colour) {
    }
}
