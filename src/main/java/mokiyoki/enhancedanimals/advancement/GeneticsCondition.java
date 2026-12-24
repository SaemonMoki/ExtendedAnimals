package mokiyoki.enhancedanimals.advancement;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.init.ModLootConditions;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public record GeneticsCondition(Target target, List<GenePredicate> autosomal, List<GenePredicate> sexlinked) implements LootItemCondition {
    private static final double LOOK_DISTANCE = 100.0D;

    @Override
    public LootItemConditionType getType() {
        return ModLootConditions.GENETICS.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public boolean test(LootContext context) {
        EnhancedAnimalAbstract animal = this.target.findAnimal(context);
        if (animal == null) {
            return false;
        }

        Genes genes = animal.getGenes();
        int[] autosomalGenes = genes.getAutosomalGenes();
        int[] sexlinkedGenes = genes.getSexlinkedGenes(hasTwoSexlinkedAlleles(animal));
        return this.autosomal.stream().allMatch(gene -> gene.matches(autosomalGenes))
                && this.sexlinked.stream().allMatch(gene -> gene.matches(sexlinkedGenes));
    }

    static boolean hasTwoSexlinkedAlleles(EnhancedAnimalAbstract animal) {
        return !(animal instanceof EnhancedChicken && animal.getOrSetIsFemale());
    }

    public enum Target {
        THIS,
        VEHICLE,
        LOOKING_AT;

        @Nullable
        EnhancedAnimalAbstract findAnimal(LootContext context) {
            Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
            return entity != null && this.find(entity) instanceof EnhancedAnimalAbstract animal ? animal : null;
        }

        @Nullable
        private Entity find(Entity entity) {
            return switch (this) {
                case THIS -> entity;
                case VEHICLE -> entity.getVehicle();
                case LOOKING_AT -> findLookedAt(entity);
            };
        }

        @Nullable
        private static Entity findLookedAt(Entity viewer) {
            Vec3 eyes = viewer.getEyePosition();
            Vec3 end = eyes.add(viewer.getViewVector(1.0F).scale(LOOK_DISTANCE));
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(viewer.level, viewer, eyes, end, new AABB(eyes, end).inflate(1.0D), entity -> !entity.isSpectator(), 0.0F);
            if (hit == null || !(hit.getEntity() instanceof EnhancedAnimalAbstract animal) || !animal.hasLineOfSight(viewer)) {
                return null;
            }
            return animal;
        }

        static Target byName(String name) {
            for (Target target : values()) {
                if (target.serializedName().equals(name)) {
                    return target;
                }
            }
            throw new JsonSyntaxException("Unknown genetics target '" + name + "'");
        }

        String serializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<GeneticsCondition> {
        @Override
        public void serialize(JsonObject json, GeneticsCondition condition, JsonSerializationContext context) {
            json.addProperty("target", condition.target.serializedName());
            json.add("autosomal", GenePredicate.listToJson(condition.autosomal));
            json.add("sexlinked", GenePredicate.listToJson(condition.sexlinked));
        }

        @Override
        public GeneticsCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            Target target = Target.byName(GsonHelper.getAsString(json, "target", Target.THIS.serializedName()));
            return new GeneticsCondition(target, GenePredicate.listFromJson(json, "autosomal"), GenePredicate.listFromJson(json, "sexlinked"));
        }
    }
}
