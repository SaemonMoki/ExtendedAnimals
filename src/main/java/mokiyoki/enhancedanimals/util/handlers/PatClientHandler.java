//TODO commented out till later release

//package mokiyoki.enhancedanimals.util.handlers;
//
//import mokiyoki.enhancedanimals.EnhancedAnimals;
//import mokiyoki.enhancedanimals.entity.EnhancedCow;
//import mokiyoki.enhancedanimals.network.PatAnimalPacket;
//import mokiyoki.enhancedanimals.util.Reference;
//import com.mojang.blaze3d.systems.RenderSystem;
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.mojang.math.Vector3f;
//import mokiyoki.enhancedanimals.model.animation.AnimMath;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.player.AbstractClientPlayer;
//import net.minecraft.client.player.LocalPlayer;
//import net.minecraft.client.renderer.entity.player.PlayerRenderer;
//import net.minecraft.util.Mth;
//import net.minecraft.world.InteractionHand;
//import net.minecraft.world.entity.HumanoidArm;
//import net.minecraft.world.phys.AABB;
//import net.minecraft.world.phys.EntityHitResult;
//import net.minecraft.world.phys.HitResult;
//import net.minecraft.world.phys.Vec3;
//import net.minecraftforge.api.distmarker.Dist;
//import net.minecraftforge.client.event.InputEvent;
//import net.minecraftforge.client.event.RenderHandEvent;
//import net.minecraftforge.event.TickEvent;
//import net.minecraftforge.eventbus.api.SubscribeEvent;
//import net.minecraftforge.fml.common.Mod;
//import net.minecraftforge.network.PacketDistributor;
//
//@Mod.EventBusSubscriber(modid = Reference.MODID, value = Dist.CLIENT)
//public class PatClientHandler {
//    private static final int PAT_CONFIRM_TICKS = 20;
//    private static final float HAND_EASE_IN_SECONDS = 0.4F;
//    private static final float HAND_EASE_OUT_SECONDS = 0.5F;
//    private static final float HAND_CIRCLES_PER_SECOND = 0.9F;
//    private static final float HAND_LEAN_DEGREES = 25.0F;
//    private static final float ARM_BASE_X = 0.64F;
//    private static final float ARM_BASE_Y = -0.6F;
//    private static final float ARM_BASE_Z = -0.72F;
//
//    private static int pendingCowId = -1;
//    private static int pendingTicks;
//    private static int patTicks = -1;
//
//    @SubscribeEvent
//    public static void onClickInput(InputEvent.ClickInputEvent event) {
//        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) {
//            return;
//        }
//        Minecraft minecraft = Minecraft.getInstance();
//        LocalPlayer player = minecraft.player;
//        if (player == null || minecraft.level == null || minecraft.gameMode == null || player.isPassenger() || player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()) {
//            return;
//        }
//
//        float partialTick = minecraft.getFrameTime();
//        Vec3 eye = player.getEyePosition(partialTick);
//        Vec3 look = player.getViewVector(partialTick);
//        double reach = minecraft.gameMode.hasFarPickRange() ? 6.0D : 3.0D;
//        HitResult vanillaHit = minecraft.hitResult;
//        double vanillaDistance = vanillaHit == null || vanillaHit.getType() == HitResult.Type.MISS ? reach : vanillaHit.getLocation().distanceTo(eye);
//
//        EnhancedCow patted = null;
//        double closest = reach;
//        AABB searchArea = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(2.0D);
//        for (EnhancedCow cow : minecraft.level.getEntitiesOfClass(EnhancedCow.class, searchArea)) {
//            if (cow.getModelData() == null || cow.isAnimalSleeping() || cow.isVehicle()) {
//                continue;
//            }
//            boolean aimingAtThisCow = vanillaHit instanceof EntityHitResult entityHit && entityHit.getEntity() == cow;
//            double limit = aimingAtThisCow ? reach : Math.min(reach, vanillaDistance);
//            double distance = cow.getModelData().headHitDistance(cow, partialTick, eye, look);
//            if (distance < limit && distance < closest) {
//                closest = distance;
//                patted = cow;
//            }
//        }
//
//        if (patted != null) {
//            EnhancedAnimals.channel.send(PacketDistributor.SERVER.noArg(), new PatAnimalPacket(patted.getId()));
//            pendingCowId = patted.getId();
//            pendingTicks = PAT_CONFIRM_TICKS;
//            event.setSwingHand(false);
//            event.setCanceled(true);
//        }
//    }
//
//    @SubscribeEvent
//    public static void onClientTick(TickEvent.ClientTickEvent event) {
//        if (event.phase != TickEvent.Phase.END) {
//            return;
//        }
//        Minecraft minecraft = Minecraft.getInstance();
//        if (minecraft.level == null || minecraft.player == null) {
//            pendingCowId = -1;
//            patTicks = -1;
//            return;
//        }
//        if (patTicks >= 0 && ++patTicks / 20.0F >= EnhancedCow.PAT_SECONDS) {
//            patTicks = -1;
//        }
//        if (pendingCowId >= 0) {
//            if (minecraft.level.getEntity(pendingCowId) instanceof EnhancedCow cow && cow.isBeingPatted()) {
//                patTicks = 0;
//                pendingCowId = -1;
//            } else if (--pendingTicks <= 0) {
//                pendingCowId = -1;
//            }
//        }
//    }
//
//    @SubscribeEvent
//    public static void onRenderHand(RenderHandEvent event) {
//        Minecraft minecraft = Minecraft.getInstance();
//        AbstractClientPlayer player = minecraft.player;
//        if (patTicks < 0 || player == null || player.isInvisible() || event.getHand() != InteractionHand.MAIN_HAND || !event.getItemStack().isEmpty()) {
//            return;
//        }
//
//        float seconds = (patTicks + event.getPartialTicks()) / 20.0F;
//        float in = AnimMath.smoothstep(seconds / HAND_EASE_IN_SECONDS);
//        float out = AnimMath.smoothstep((EnhancedCow.PAT_SECONDS - seconds) / HAND_EASE_OUT_SECONDS);
//        float weight = Math.min(in, out);
//        float circle = Mth.TWO_PI * HAND_CIRCLES_PER_SECOND * seconds;
//        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1.0F : -1.0F;
//
//        PoseStack poseStack = event.getPoseStack();
//        poseStack.pushPose();
//        poseStack.translate(weight * (side * (-0.38F + 0.07F * Mth.cos(circle))), weight * (0.22F + 0.05F * Mth.sin(circle)), weight * -0.1F);
//        poseStack.translate(side * ARM_BASE_X, ARM_BASE_Y, ARM_BASE_Z);
//        poseStack.mulPose(Vector3f.ZP.rotationDegrees(side * HAND_LEAN_DEGREES * weight));
//        poseStack.translate(side * -ARM_BASE_X, -ARM_BASE_Y, -ARM_BASE_Z);
//        renderArm(poseStack, event, player, side);
//        poseStack.popPose();
//        event.setCanceled(true);
//    }
//
//    private static void renderArm(PoseStack poseStack, RenderHandEvent event, AbstractClientPlayer player, float side) {
//        float swing = event.getSwingProgress();
//        float swingRoot = Mth.sqrt(swing);
//        poseStack.translate(side * (-0.3F * Mth.sin(swingRoot * Mth.PI) + 0.64000005F),
//                0.4F * Mth.sin(swingRoot * Mth.TWO_PI) - 0.6F - event.getEquipProgress() * 0.6F,
//                -0.4F * Mth.sin(swing * Mth.PI) - 0.71999997F);
//        poseStack.mulPose(Vector3f.YP.rotationDegrees(side * 45.0F));
//        poseStack.mulPose(Vector3f.YP.rotationDegrees(side * Mth.sin(swingRoot * Mth.PI) * 70.0F));
//        poseStack.mulPose(Vector3f.ZP.rotationDegrees(side * Mth.sin(swing * swing * Mth.PI) * -20.0F));
//        poseStack.translate(side * -1.0F, 3.6F, 3.5F);
//        poseStack.mulPose(Vector3f.ZP.rotationDegrees(side * 120.0F));
//        poseStack.mulPose(Vector3f.XP.rotationDegrees(200.0F));
//        poseStack.mulPose(Vector3f.YP.rotationDegrees(side * -135.0F));
//        poseStack.translate(side * 5.6F, 0.0F, 0.0F);
//
//        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
//        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
//        if (side > 0.0F) {
//            renderer.renderRightHand(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player);
//        } else {
//            renderer.renderLeftHand(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player);
//        }
//    }
//}
