package mokiyoki.enhancedanimals.model.animation.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AnimationDebugRenderer {
    private static final float AXIS_LENGTH = 0.08F;
    private static final float POINT_SIZE = 0.03F;
    private static final Matrix4f IDENTITY = identity();

    private AnimationDebugRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        SkeletonRecorder.Recording recording = SkeletonRecorder.take(event.getEntity().getId());
        if (recording == null) {
            return;
        }

        MultiBufferSource buffers = event.getMultiBufferSource();
        if (AnimationDebug.showSkeleton()) {
            VertexConsumer lines = buffers.getBuffer(DebugRenderTypes.SEE_THROUGH_LINES);
            for (SkeletonRecorder.JointSnapshot snapshot : recording.joints()) {
                Vector3f origin = transform(snapshot.matrix(), 0.0F, 0.0F, 0.0F);
                if (snapshot.parent() != null) {
                    SkeletonRecorder.JointSnapshot parent = recording.find(snapshot.parent());
                    if (parent != null) {
                        line(lines, transform(parent.matrix(), 0.0F, 0.0F, 0.0F), origin, 255, 255, 255);
                    }
                }
                line(lines, origin, transform(snapshot.matrix(), AXIS_LENGTH, 0.0F, 0.0F), 255, 60, 60);
                line(lines, origin, transform(snapshot.matrix(), 0.0F, AXIS_LENGTH, 0.0F), 60, 255, 60);
                line(lines, origin, transform(snapshot.matrix(), 0.0F, 0.0F, AXIS_LENGTH), 60, 120, 255);
            }
            for (AnimalRig.DebugPoint point : recording.points()) {
                SkeletonRecorder.JointSnapshot space = recording.find(point.space());
                if (space == null) {
                    continue;
                }
                Vector3f p = point.position();
                float x = p.x() / 16.0F;
                float y = p.y() / 16.0F;
                float z = p.z() / 16.0F;
                line(lines, transform(space.matrix(), x - POINT_SIZE, y, z), transform(space.matrix(), x + POINT_SIZE, y, z), 255, 220, 0);
                line(lines, transform(space.matrix(), x, y - POINT_SIZE, z), transform(space.matrix(), x, y + POINT_SIZE, z), 255, 220, 0);
                line(lines, transform(space.matrix(), x, y, z - POINT_SIZE), transform(space.matrix(), x, y, z + POINT_SIZE), 255, 220, 0);
            }
        }

        if (AnimationDebug.showLabels() && AnimationDebugOverlay.isTarget(event.getEntity())) {
            drawLabels(recording, event.getPoseStack(), buffers);
        }
    }

    private static void drawLabels(SkeletonRecorder.Recording recording, PoseStack poseStack, MultiBufferSource buffers) {
        Matrix4f toEntity = poseStack.last().pose().copy();
        if (!toEntity.invert()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        for (SkeletonRecorder.JointSnapshot snapshot : recording.joints()) {
            Vector3f view = transform(snapshot.matrix(), 0.0F, 0.0F, 0.0F);
            Vector4f local = new Vector4f(view.x(), view.y(), view.z(), 1.0F);
            local.transform(toEntity);

            poseStack.pushPose();
            poseStack.translate(local.x(), local.y(), local.z());
            poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
            poseStack.scale(-0.01F, -0.01F, 0.01F);
            String label = snapshot.joint().displayName();
            font.drawInBatch(label, -font.width(label) / 2.0F, 0.0F, 0xFFFFFF, false, poseStack.last().pose(), buffers, true, 0x80000000, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }
    }

    private static Vector3f transform(Matrix4f matrix, float x, float y, float z) {
        Vector4f v = new Vector4f(x, y, z, 1.0F);
        v.transform(matrix);
        return new Vector3f(v.x(), v.y(), v.z());
    }

    private static void line(VertexConsumer lines, Vector3f from, Vector3f to, int r, int g, int b) {
        Vector3f normal = to.copy();
        normal.sub(from);
        if (!normal.normalize()) {
            return;
        }
        lines.vertex(IDENTITY, from.x(), from.y(), from.z()).color(r, g, b, 255).normal(normal.x(), normal.y(), normal.z()).endVertex();
        lines.vertex(IDENTITY, to.x(), to.y(), to.z()).color(r, g, b, 255).normal(normal.x(), normal.y(), normal.z()).endVertex();
    }

    private static Matrix4f identity() {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();
        return matrix;
    }
}
