package mokiyoki.enhancedanimals.model.modeldata;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.cow.CowRig;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class CowModelData extends AnimalModelData {
    private static final float HEAD_RADIUS = 5.0F / 16.0F;
    private static final float MUZZLE_RADIUS = 4.0F / 16.0F;

    public float bagSize = 0.0F;
    public float hornGrowth = 0.0F;
    private AnimationInstance<CowRig> animationInstance;
    public final Vector3f headCentre = new Vector3f();
    public final Vector3f muzzle = new Vector3f();
    public float headScale;
    public boolean headRecorded;

    public CowPhenotype getPhenotype() {
        return (CowPhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<CowRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<CowRig> animationInstance) {
        this.animationInstance = animationInstance;
    }

    @Nullable
    public Vec3 headPosition(LivingEntity entity, float partialTick) {
        return this.headRecorded ? toWorld(entity, partialTick, this.headCentre) : null;
    }

    public double headHitDistance(LivingEntity entity, float partialTick, Vec3 from, Vec3 direction) {
        if (!this.headRecorded) {
            return Double.POSITIVE_INFINITY;
        }
        Vec3 head = toWorld(entity, partialTick, this.headCentre);
        Vec3 nose = toWorld(entity, partialTick, this.muzzle);
        double hit = sphereHit(from, direction, head, HEAD_RADIUS * this.headScale);
        hit = Math.min(hit, sphereHit(from, direction, head.add(nose).scale(0.5D), MUZZLE_RADIUS * this.headScale));
        return Math.min(hit, sphereHit(from, direction, nose, MUZZLE_RADIUS * this.headScale));
    }

    private static Vec3 toWorld(LivingEntity entity, float partialTick, Vector3f local) {
        Vector3f rotated = local.copy();
        rotated.transform(Vector3f.YP.rotationDegrees(180.0F - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
        return entity.getPosition(partialTick).add(rotated.x(), rotated.y(), rotated.z());
    }

    private static double sphereHit(Vec3 from, Vec3 direction, Vec3 centre, double radius) {
        Vec3 toCentre = centre.subtract(from);
        double along = toCentre.dot(direction);
        double missSqr = toCentre.lengthSqr() - along * along;
        double radiusSqr = radius * radius;
        if (missSqr > radiusSqr) {
            return Double.POSITIVE_INFINITY;
        }
        double entry = along - Math.sqrt(radiusSqr - missSqr);
        return entry >= 0.0D ? entry : (along >= 0.0D ? 0.0D : Double.POSITIVE_INFINITY);
    }
}
