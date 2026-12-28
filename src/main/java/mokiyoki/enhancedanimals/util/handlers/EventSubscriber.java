package mokiyoki.enhancedanimals.util.handlers;

import mokiyoki.enhancedanimals.EnhancedAnimals;
import mokiyoki.enhancedanimals.ai.brain.chicken.TossedSeeds;
import mokiyoki.enhancedanimals.blocks.SparseGrassBlock;
import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.entity.EnhancedAxolotl;
import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.entity.EnhancedCow;
import mokiyoki.enhancedanimals.entity.EnhancedLlama;
import mokiyoki.enhancedanimals.entity.EnhancedMoobloom;
import mokiyoki.enhancedanimals.entity.EnhancedMooshroom;
import mokiyoki.enhancedanimals.entity.EnhancedPig;
import mokiyoki.enhancedanimals.entity.EnhancedRabbit;
import mokiyoki.enhancedanimals.entity.EnhancedSheep;
import mokiyoki.enhancedanimals.entity.EnhancedTurtle;
import mokiyoki.enhancedanimals.capability.carry.CarryCapabilityProvider;
import mokiyoki.enhancedanimals.init.FoodSerialiser;
import mokiyoki.enhancedanimals.init.ModBlocks;
import mokiyoki.enhancedanimals.init.ModCriteriaTriggers;
import mokiyoki.enhancedanimals.init.ModItems;
import mokiyoki.enhancedanimals.init.ModTags;
import mokiyoki.enhancedanimals.network.CarrySyncPacket;
import mokiyoki.enhancedanimals.network.EAEquipmentPacket;
import mokiyoki.enhancedanimals.network.EAPacketHandler;
import mokiyoki.enhancedanimals.tileentity.ChickenNestTileEntity;
import mokiyoki.enhancedanimals.util.EanimodVillagerTrades;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraftforge.common.IForgeShearable;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityLeaveWorldEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.Collections;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

import static mokiyoki.enhancedanimals.ai.brain.ValidatePath.isValidPath;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_AXOLOTL;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_CHICKEN;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_COW;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_LLAMA;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_MOOBLOOM;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_MOOSHROOM;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_PIG;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_RABBIT;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_SHEEP;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_TURTLE;

/**
 * Created by saemon on 8/09/2018.
 */
//@Mod.EventBusSubscriber(bus=Mod.EventBusSubscriber.Bus.MOD)
public class EventSubscriber {
    @SubscribeEvent
    public void onItemTossed(ItemTossEvent event) {
        ItemEntity tossed = event.getEntityItem();
        if (!tossed.level.isClientSide && TossedSeeds.isSeeds(tossed.getItem())) {
            TossedSeeds.alertChickensNear(tossed);
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void editMobs(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (event.loadedFromDisk()) {
            if (event.getWorld() instanceof ServerLevel && entity instanceof EnhancedAnimalAbstract) {
                if (GeneticAnimalsConfig.COMMON.passageOfTimeEnabled.get() && !((EnhancedAnimalAbstract) entity).isNoAi()) {
                    ((EnhancedAnimalAbstract)entity).checkActionsForPassageOfTime(event.getWorld().getGameTime());
                }
            }
        } else {
            if (event.getWorld() instanceof ServerLevel serverLevel && entity instanceof EnhancedChicken enhancedChicken) {
                if (enhancedChicken.getOrSetIsFemale()) {
                    ChunkAccess chunk = serverLevel.getChunkSource().getChunkNow((int)enhancedChicken.getX() >> 4, (int)enhancedChicken.getZ() >> 4);

                    if (chunk != null && chunk.getStatus().isOrAfter(ChunkStatus.FULL)) {

                        var executor = LogicalSidedProvider.WORKQUEUE.get(LogicalSide.SERVER);
                        executor.tell(new TickTask( serverLevel.getServer().getTickCount() + 1, () -> {
                            if (enhancedChicken.getNest() != BlockPos.ZERO) {
                                if (!isValidPath(enhancedChicken, enhancedChicken.getNest(), 24)) {
                                    enhancedChicken.setNest(BlockPos.ZERO); //Loaded into the world unusually means we reset the nest pos or reset for following comparison
                                }
                            }

                            if(event.getWorld().getBlockEntity(enhancedChicken.blockPosition().below()) instanceof ChickenNestTileEntity chickenNestEntity) {
                                chickenNestEntity.setNestDecayTime(serverLevel.getGameTime());
                                enhancedChicken.rateAndSetBetterNest(chickenNestEntity.getBlockPos());
                                enhancedChicken.setNest(chickenNestEntity.getBlockPos());
                            } else if (event.getWorld().getBlockEntity(enhancedChicken.blockPosition()) instanceof ChickenNestTileEntity chickenNestEntity) {
                                chickenNestEntity.setNestDecayTime(serverLevel.getGameTime());
                                enhancedChicken.rateAndSetBetterNest(chickenNestEntity.getBlockPos());
                                enhancedChicken.setNest(chickenNestEntity.getBlockPos());
                            }
                        }));
                    }
                }
            }
        }

        if (entity instanceof Mob mob) {
            if (entity instanceof Villager) {
                Set<String> tags = entity.getTags();
                if (!tags.contains("eanimodTradeless")) {
                    if (!entity.getTags().contains("eanimodTrader")) {
                        entity.addTag("eanimodTrader");
                    }
                }
            } else if (entity.getType().is(ModTags.EntityTypes.HUNTING_WOLVES)) {
                final Predicate<LivingEntity> TARGETS = (targetEntity) -> {
                    return targetEntity.getType().is(ModTags.EntityTypes.WOLF_HUNTABLE) || (targetEntity.getType().is(ModTags.EntityTypes.WOLF_HUNTABLE_IF_BABY) && targetEntity.isBaby());
                };
                mob.targetSelector.addGoal(3, new AvoidEntityGoal<>((Wolf) entity, EnhancedLlama.class, 24.0F, 1.5D, 1.5D));
                mob.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>((Wolf) entity, Animal.class, false, TARGETS));
                mob.targetSelector.addGoal(6, new NonTameRandomTargetGoal<>((Wolf) entity, EnhancedTurtle.class, false, EnhancedTurtle.TARGET_DRY_BABY));
            } else if (entity.getType().is(ModTags.EntityTypes.HUNTING_FOXES)) {
                int priority = 5;
                if (entity instanceof Fox) {
                    priority = ((Fox) entity).getFoxType() == Fox.Type.RED ? 4 : 6;
                }
                mob.targetSelector.addGoal(priority, new NearestAttackableTargetGoal<>((Fox) entity, Animal.class, 10, false, false, (targetEntity) -> {
                    return targetEntity instanceof EnhancedChicken || targetEntity instanceof EnhancedRabbit;
                }));
                mob.targetSelector.addGoal(priority, new NearestAttackableTargetGoal<>((Fox) entity, EnhancedTurtle.class, 10, true, false, EnhancedTurtle.TARGET_DRY_BABY));
            } else if (entity instanceof Cat) {
                ((Cat) entity).targetSelector.addGoal(1, new NonTameRandomTargetGoal<>((Cat) entity, EnhancedTurtle.class, false, EnhancedTurtle.TARGET_DRY_BABY));
                ((Cat) entity).targetSelector.addGoal(1, new NonTameRandomTargetGoal<>((Cat) entity, Animal.class, false, (targetEntity) -> {
                    return targetEntity.isBaby() && (targetEntity instanceof EnhancedChicken || targetEntity instanceof EnhancedRabbit);
                }));
            } else if (entity instanceof Ocelot) {
                ((Ocelot) entity).targetSelector.addGoal(1, new NearestAttackableTargetGoal<>((Ocelot) entity, EnhancedTurtle.class, 10, true, false, EnhancedTurtle.TARGET_DRY_BABY));
                ((Ocelot) entity).targetSelector.addGoal(1, new NearestAttackableTargetGoal<>((Ocelot) entity, EnhancedChicken.class, false));
            } else if (entity instanceof Zombie) {
                if (!(entity instanceof ZombifiedPiglin)) {
                    ((Zombie) entity).targetSelector.addGoal(5, new NearestAttackableTargetGoal<>((Zombie) entity, EnhancedTurtle.class, 10, true, false, EnhancedTurtle.TARGET_DRY_BABY));
                    if (entity instanceof Drowned) {
                        ((Drowned) entity).targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(((Drowned) entity), EnhancedAxolotl.class, true, false));
                    }
                }
                ((Zombie) entity).targetSelector.addGoal(4, new BreakCustomBlockGoal(ModBlocks.TURTLE_EGG.get(), (Zombie) entity, SoundEvents.ZOMBIE_DESTROY_EGG, SoundSource.HOSTILE, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 1.0D, 3));
            } else if (entity instanceof AbstractSkeleton) {
                ((AbstractSkeleton) entity).targetSelector.addGoal(3, new NearestAttackableTargetGoal<>((AbstractSkeleton) entity, EnhancedTurtle.class, 10, true, false, EnhancedTurtle.TARGET_DRY_BABY));
            } else if (entity instanceof Guardian) {
                ((Guardian) entity).targetSelector.addGoal(1, new NearestAttackableTargetGoal<>((Guardian) entity, LivingEntity.class, 10, true, false, (targetEntity) -> {
                    return (targetEntity instanceof EnhancedAxolotl) && targetEntity.distanceToSqr(entity) > 9.0D;
                }));
            } else if (entity instanceof EnhancedAnimalAbstract) {
                if (((EnhancedAnimalAbstract) entity).isLeashed()) {
                    Entity leashHolder = ((EnhancedAnimalAbstract) entity).getLeashHolder();
                    if (leashHolder instanceof WanderingTrader) {
                        ((EnhancedAnimalAbstract) entity).scheduleDespawn(((WanderingTrader) leashHolder).getDespawnDelay() - 1);
                    }
                }
                if (entity instanceof EnhancedChicken) {
                    if (((EnhancedChicken) entity).isChickenJockey()) {
                        ((EnhancedChicken) entity).scheduleDespawn(4000);
                    }
                    ((EnhancedChicken) entity).scheduleLookForNest(ThreadLocalRandom.current().nextInt(600));
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void entityLeaveWorldEvent(EntityLeaveWorldEvent event) {
        Entity entity = event.getEntity();
        if (event.getWorld() instanceof ServerLevel && entity instanceof EnhancedAnimalAbstract && entity.getRemovalReason() != Entity.RemovalReason.KILLED) {
            ((EnhancedAnimalAbstract)entity).setUnloadTime(event.getWorld().getGameTime());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void babyEntitySpawnEvent(BabyEntitySpawnEvent event) {
        if (event.getParentA() instanceof EnhancedAnimalAbstract && event.getChild() == null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onAddReloadListenerEvent(AddReloadListenerEvent e) {
        e.addListener(new FoodSerialiser());
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingUpdateEvent(LivingEvent.LivingUpdateEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Villager && entity.getTags().contains("eanimodTrader")) {
            VillagerProfession profession = ((Villager)entity).getVillagerData().getProfession();
            Set<String> tags = entity.getTags();
            if (profession != null) {
                if ((profession.equals(VillagerProfession.LEATHERWORKER) && GeneticAnimalsConfig.COMMON.leatherWorkerTrades.get())|| (profession.equals(VillagerProfession.SHEPHERD) && GeneticAnimalsConfig.COMMON.shepardTrades.get())) {
                    int level = ((Villager)entity).getVillagerData().getLevel();
                    switch (level) {
                        case 1 :
                            if (!tags.contains("eanimodTrader_1")) {
                                entity.addTag("eanimodTrader_1");
                                ((Villager)entity).getOffers().add(new EanimodVillagerTrades().getEanimodTrade(profession, 1));
                            }
                            break;
                        case 2 :
                            if (!tags.contains("eanimodTrader_2")) {
                                entity.addTag("eanimodTrader_2");
                                if (ThreadLocalRandom.current().nextBoolean()) {
                                    ((Villager)entity).getOffers().add(new EanimodVillagerTrades().getEanimodTrade(profession,2));
                                }
                            }
                            break;
                        case 3 :
                            if (!tags.contains("eanimodTrader_3")) {
                                entity.addTag("eanimodTrader_3");
                                if (ThreadLocalRandom.current().nextBoolean()) {
                                    ((Villager)entity).getOffers().add(new EanimodVillagerTrades().getEanimodTrade(profession,3));
                                }
                            }
                            break;
                        case 4 :
                            if (!tags.contains("eanimodTrader_4")) {
                                entity.addTag("eanimodTrader_4");
                                if (ThreadLocalRandom.current().nextBoolean()) {
                                    ((Villager)entity).getOffers().add(new EanimodVillagerTrades().getEanimodTrade(profession,4));
                                }
                            }
                            break;
                        case 5 :
                            if (!tags.contains("eanimodTrader_5")) {
                                entity.addTag("eanimodTrader_5");
                                if (ThreadLocalRandom.current().nextBoolean()) {
                                    ((Villager)entity).getOffers().add(new EanimodVillagerTrades().getEanimodTrade(profession,5));
                                }
                            }
                    }
                } else {
                    if (tags.contains("eanimodTrader_1")) {
                        entity.removeTag("eanimodTrader_1");
                    }
                }
            }
        } else if (entity instanceof WanderingTrader) {
            if (!entity.getTags().contains("eanimodTradeless")) {
                entity.addTag("eanimodTradeless");
                int i = 1;
                while (ThreadLocalRandom.current().nextInt(2, 6) >= i) {
                    ((WanderingTrader)entity).getOffers().add(new EanimodVillagerTrades().getWanderingEanimodTrade());
                    i++;
                }
            }
        } else if (!entity.getCommandSenderWorld().isClientSide()) {
            if (entity instanceof Sheep) {
                if (!GeneticAnimalsConfig.COMMON.spawnVanillaSheep.get() && GeneticAnimalsConfig.COMMON.spawnGeneticSheep.get()) {
                    if (entity.getClass().getName().toLowerCase().contains("sheep")) {
                        EnhancedSheep enhancedSheep = ENHANCED_SHEEP.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.NATURAL, false, false);
                        if (enhancedSheep != null) {
                            enhancedSheep.setFleeceDyeColour(((Sheep) entity).getColor());
                            if (entity.hasCustomName()) {
                                enhancedSheep.setCustomName(entity.getCustomName());
                            }
                            if (((Sheep) entity).isBaby()) {
                                int age = ((Sheep) entity).getAge();
                                enhancedSheep.setAge(age);
                                enhancedSheep.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 72000);
                            } else {
                                enhancedSheep.setAge(0);
                                enhancedSheep.setBirthTime(entity.getCommandSenderWorld(), -500000);
                            }
                            if (((Sheep) entity).isLeashed()) {
                                enhancedSheep.setLeashedTo(((Sheep) entity).getLeashHolder(), true);
                            }
                        }
                        entity.remove(Entity.RemovalReason.DISCARDED);
                    }
                }
            } else if (entity instanceof Chicken) {
                if (!GeneticAnimalsConfig.COMMON.spawnVanillaChickens.get() && GeneticAnimalsConfig.COMMON.spawnGeneticChickens.get()) {
                    if (entity.getClass().getName().toLowerCase().contains("chicken")) {
                        if (((Chicken)entity).isChickenJockey){
                            Chicken vanillaChicken = ((Chicken) entity);
                            if (!vanillaChicken.getPassengers().isEmpty() && entity.tickCount > 1) {
                                List<Entity> riders = vanillaChicken.getPassengers();
                                EnhancedChicken enhancedChicken = ENHANCED_CHICKEN.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.JOCKEY, false, false);
                                if (enhancedChicken != null) {
                                    if (entity.hasCustomName()) {
                                        enhancedChicken.setCustomName(entity.getCustomName());
                                    }
                                    if (((Chicken) entity).isBaby()) {
                                        int age = ((Chicken) entity).getAge();
                                        enhancedChicken.setAge(age);
                                        enhancedChicken.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 60000);
                                    } else {
                                        enhancedChicken.setAge(0);
                                        enhancedChicken.setBirthTime(entity.getCommandSenderWorld(), -500000);
                                    }
                                    if (((Chicken) entity).isLeashed()) {
                                        enhancedChicken.setLeashedTo(((Chicken) entity).getLeashHolder(), true);
                                    }
                                    enhancedChicken.setChickenJockey(true);
                                    for (Entity rider : riders) {
                                        rider.startRiding(enhancedChicken);
                                    }
                                }
                                entity.remove(Entity.RemovalReason.DISCARDED);
                            } else {
                                if (!entity.hasCustomName()) {
                                    entity.remove(Entity.RemovalReason.DISCARDED);
                                }
                            }
                        } else {
                            EnhancedChicken enhancedChicken = ENHANCED_CHICKEN.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.NATURAL, false, false);
                            if (enhancedChicken != null) {
                                if (entity.hasCustomName()) {
                                    enhancedChicken.setCustomName(entity.getCustomName());
                                }
                                if (((Chicken) entity).isBaby()) {
                                    int age = ((Chicken) entity).getAge();
                                    enhancedChicken.setAge(age);
                                    enhancedChicken.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 60000);
                                } else {
                                    enhancedChicken.setAge(0);
                                    enhancedChicken.setBirthTime(entity.getCommandSenderWorld(), -500000);
                                }
                                if (((Chicken) entity).isLeashed()) {
                                    enhancedChicken.setLeashedTo(((Chicken) entity).getLeashHolder(), true);
                                }
                            }
                            entity.remove(Entity.RemovalReason.DISCARDED);
                            event.setCanceled(true);
                        }
                    }
                }
            } else if (entity instanceof Pig) {
                if (!GeneticAnimalsConfig.COMMON.spawnVanillaPigs.get() && GeneticAnimalsConfig.COMMON.spawnGeneticPigs.get()) {
                    if (entity.getClass().getName().toLowerCase().contains("pig")) {
                        EnhancedPig enhancedPig = ENHANCED_PIG.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.NATURAL, false, false);
                        if (enhancedPig != null) {
                            if (entity.hasCustomName()) {
                                enhancedPig.setCustomName(entity.getCustomName());
                            }
                            if (((Pig) entity).isBaby()) {
                                int age = ((Pig) entity).getAge();
                                enhancedPig.setAge(age);
                                enhancedPig.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 60000);
                            } else {
                                enhancedPig.setAge(0);
                                enhancedPig.setBirthTime(entity.getCommandSenderWorld(), -500000);
                            }
                            if (((Pig) entity).isSaddled()) {
                                enhancedPig.equipAnimal(false, true, null);
                            }
                            if (((Pig) entity).isLeashed()) {
                                enhancedPig.setLeashedTo(((Pig) entity).getLeashHolder(), true);
                            }
                        }
                        entity.remove(Entity.RemovalReason.DISCARDED);
                        event.setCanceled(true);
                    }
                }
            } else if (entity instanceof Cow) {
                if (entity instanceof MushroomCow) {
                    if (!GeneticAnimalsConfig.COMMON.spawnVanillaMooshroom.get() && GeneticAnimalsConfig.COMMON.spawnGeneticMooshroom.get()) {
                        if (entity.getClass().getName().toLowerCase().contains("shroom")) {
                            EnhancedMooshroom enhancedMooshroom = ENHANCED_MOOSHROOM.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.NATURAL, false, false);
                            if (enhancedMooshroom != null) {
                                if (entity.hasCustomName()) {
                                    enhancedMooshroom.setCustomName(entity.getCustomName());
                                }
                                if (((MushroomCow) entity).isBaby()) {
                                    int age = ((MushroomCow) entity).getAge();
                                    enhancedMooshroom.setAge(age);
                                    enhancedMooshroom.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 84000);
                                } else {
                                    enhancedMooshroom.setAge(0);
                                    enhancedMooshroom.setBirthTime(entity.getCommandSenderWorld(), -500000);
                                }
                                enhancedMooshroom.setMooshroomType(EnhancedMooshroom.Type.valueOf(((MushroomCow) entity).getMushroomType().name()));
                                if (((MushroomCow) entity).isLeashed()) {
                                    enhancedMooshroom.setLeashedTo(((MushroomCow) entity).getLeashHolder(), true);
                                }
                            }
                            entity.remove(Entity.RemovalReason.DISCARDED);
                            event.setCanceled(true);
                        }
                    }
                } else if (entity.getClass().getName().toLowerCase().contains("bloom")) {
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticMoobloom.get()) {
                        EnhancedMoobloom enhancedMoobloom = ENHANCED_MOOBLOOM.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.NATURAL, false, false);
                        if (enhancedMoobloom!=null) {
                            if (entity.hasCustomName()) {
                                enhancedMoobloom.setCustomName(entity.getCustomName());
                            }
                            if (((Cow) entity).isBaby()) {
                                int age = ((Cow) entity).getAge();
                                enhancedMoobloom.setAge(age);
                                enhancedMoobloom.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 84000);
                            } else {
                                enhancedMoobloom.setAge(0);
                                enhancedMoobloom.setBirthTime(entity.getCommandSenderWorld(), -500000);
                            }
                            if (((Cow) entity).isLeashed()) {
                                enhancedMoobloom.setLeashedTo(Objects.requireNonNull(((Cow) entity).getLeashHolder()), true);
                            }

                            entity.remove(Entity.RemovalReason.DISCARDED);
                            event.setCanceled(true);
                        }
                    }
                } else if (entity.getClass().getName().toLowerCase().contains("cow")) {
                    if (!GeneticAnimalsConfig.COMMON.spawnVanillaCows.get() && GeneticAnimalsConfig.COMMON.spawnGeneticCows.get()) {
                        EnhancedCow enhancedCow = ENHANCED_COW.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.NATURAL, false, false);;
                        if (enhancedCow!=null) {
                            if (entity.hasCustomName()) {
                                enhancedCow.setCustomName(entity.getCustomName());
                            }
                            if (((Cow)entity).isBaby()) {
                                int age = ((Cow) entity).getAge();
                                enhancedCow.setAge(age);
                                enhancedCow.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 84000);
                            } else {
                                enhancedCow.setAge(0);
                                enhancedCow.setBirthTime(entity.getCommandSenderWorld(), -500000);
                            }
                            if (((Cow) entity).isLeashed()) {
                                enhancedCow.setLeashedTo(((Cow) entity).getLeashHolder(), true);
                            }

                            entity.remove(Entity.RemovalReason.DISCARDED);
                            event.setCanceled(true);
                        }
                    }
                }
            } else if (entity instanceof Llama) {
                if (!GeneticAnimalsConfig.COMMON.spawnVanillaLlamas.get() && GeneticAnimalsConfig.COMMON.spawnGeneticLlamas.get()) {
                    if (entity.getClass().getName().toLowerCase().contains("llama")) {
                        if (!(((Llama) entity).getLeashHolder() instanceof WanderingTrader)) {
                            EnhancedLlama enhancedLlama = ENHANCED_LLAMA.get().create(entity.getCommandSenderWorld());
                            enhancedLlama.moveTo(entity.getX(), entity.getY(), entity.getZ(), (entity.getYRot()), entity.getXRot());
                            enhancedLlama.yBodyRot = ((Llama) entity).yBodyRot;
                            String breed = "";
                            switch (((Llama) entity).getVariant()) {
                                case 0:
                                    breed = "cream";
                                    break;
                                case 1:
                                    breed = "white";
                                    break;
                                case 2:
                                    breed = "brown";
                                    break;
                                case 3:
                                default:
                                    breed = "gray";
                            }
                            Genes llamaGenes = enhancedLlama.createInitialBreedGenes(entity.getCommandSenderWorld(), entity.blockPosition(), breed);
                            enhancedLlama.setGenes(llamaGenes);
                            enhancedLlama.setSharedGenes(llamaGenes);
                            enhancedLlama.initilizeAnimalSize();
                            enhancedLlama.setInitialCoat();
                            enhancedLlama.getReloadTexture();
                            enhancedLlama.setTame(((Llama) entity).isTamed());

                            if (enhancedLlama != null) {
                                if (entity.hasCustomName()) {
                                    enhancedLlama.setCustomName(entity.getCustomName());
                                }
                                if (((Llama) entity).isBaby()) {
                                    int age = ((Llama) entity).getAge();
                                    enhancedLlama.setAge(age);
                                    enhancedLlama.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 120000);
                                    if (entity instanceof TraderLlama) {
                                        enhancedLlama.equipTraderAnimal(false);
                                    } else {
                                        enhancedLlama.equipAnimal(false, ((Llama) entity).getSwag());
                                    }
                                } else {
                                    enhancedLlama.setAge(0);
                                    enhancedLlama.setBirthTime(entity.getCommandSenderWorld(), -500000);
                                    if (entity instanceof TraderLlama) {
                                        enhancedLlama.equipTraderAnimal(((Llama) entity).hasChest());
                                        enhancedLlama.makeTraderLlama();
                                        enhancedLlama.setInitialDefaults();
                                    } else {
                                        enhancedLlama.equipAnimal(((Llama) entity).hasChest(), ((Llama) entity).getSwag());
                                    }
                                    if (((Llama) entity).hasChest()) {
                                        CompoundTag nbt = entity.serializeNBT();
                                        ListTag listnbt = nbt.getList("Items", 10);

                                        for (int i = 0; i < listnbt.size(); ++i) {
                                            CompoundTag compoundnbt = listnbt.getCompound(i);
                                            int j = compoundnbt.getByte("Slot") & 255;
                                            if (j >= 2 && j + 5 < enhancedLlama.getEnhancedInventory().getContainerSize()) {
                                                enhancedLlama.getEnhancedInventory().setItem(j + 5, ItemStack.of(compoundnbt));
                                            }
                                        }
                                    }
                                }
                                enhancedLlama.getCommandSenderWorld().addFreshEntity(enhancedLlama);
                                if (((Llama) entity).isLeashed()) {
                                    enhancedLlama.setLeashedTo(((Llama) entity).getLeashHolder(), true);
                                }
                            }
                        } else if (entity instanceof TraderLlama) {
                            ((TraderLlama) entity).dropLeash(true, false);
                        }
                        entity.remove(Entity.RemovalReason.DISCARDED);
                        event.setCanceled(true);
                    }
                }
            } else if (entity instanceof Rabbit) {
                if (!GeneticAnimalsConfig.COMMON.spawnVanillaRabbits.get() && GeneticAnimalsConfig.COMMON.spawnGeneticRabbits.get()) {
                    if (entity.getClass().getName().toLowerCase().contains("rabbit")) {
                        EnhancedRabbit enhancedRabbit = ENHANCED_RABBIT.get().create(entity.getCommandSenderWorld());
                        if (enhancedRabbit != null) {
                            enhancedRabbit.moveTo(entity.getX(), entity.getY(), entity.getZ(), (entity.getYRot()), entity.getXRot());
                            enhancedRabbit.yBodyRot = ((Rabbit) entity).yBodyRot;
                            String breed = "";
                            switch (((Rabbit) entity).getRabbitType()) {
                                case 1:
                                case 3:
                                    breed = "snow";
                                    break;
                                case 4:
                                    breed = "desert";
                                    break;
                                default:
                                    breed = "forest";
                            }
                            Genes rabbitGenes = enhancedRabbit.createInitialBreedGenes(entity.getCommandSenderWorld(), entity.blockPosition(), breed);
                            enhancedRabbit.setGenes(rabbitGenes);
                            enhancedRabbit.setSharedGenes(rabbitGenes);
                            enhancedRabbit.initilizeAnimalSize();
                            enhancedRabbit.setInitialCoat();
                            enhancedRabbit.getReloadTexture();

                            if (entity.hasCustomName()) {
                                enhancedRabbit.setCustomName(entity.getCustomName());
                            }
                            if (((Rabbit) entity).isBaby()) {
                                int age = ((Rabbit) entity).getAge();
                                enhancedRabbit.setAge(age);
                                enhancedRabbit.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 48000);
                            } else {
                                enhancedRabbit.setAge(0);
                                enhancedRabbit.setBirthTime(entity.getCommandSenderWorld(), -500000);
                            }
                            entity.getCommandSenderWorld().addFreshEntity(enhancedRabbit);
                        }
                        entity.remove(Entity.RemovalReason.DISCARDED);
                        event.setCanceled(true);
                    }
                }
            } else if (entity instanceof Turtle) {
                if (!GeneticAnimalsConfig.COMMON.spawnVanillaTurtles.get() && GeneticAnimalsConfig.COMMON.spawnGeneticTurtles.get()) {
                    if (entity.getClass().getName().toLowerCase().contains("turtle")) {
                        EnhancedTurtle enhancedTurtle = ENHANCED_TURTLE.get().spawn((ServerLevel) entity.getCommandSenderWorld(), null, null, null, entity.blockPosition(), MobSpawnType.NATURAL, false, false);
                        if (enhancedTurtle != null) {
                            if (entity.hasCustomName()) {
                                enhancedTurtle.setCustomName(entity.getCustomName());
                            }
                            if (((Turtle) entity).isBaby()) {
                                int age = ((Turtle) entity).getAge();
                                enhancedTurtle.setAge(age);
                                enhancedTurtle.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 60000);
                            } else {
                                enhancedTurtle.setAge(0);
                                enhancedTurtle.setBirthTime(entity.getCommandSenderWorld(), -500000);
                            }
                            if (((Turtle) entity).isLeashed()) {
                                enhancedTurtle.setLeashedTo(((Turtle) entity).getLeashHolder(), true);
                            }
                        }
                        entity.remove(Entity.RemovalReason.DISCARDED);
                        event.setCanceled(true);
                    }
                }
            } else if (entity instanceof Axolotl) {
                if (!GeneticAnimalsConfig.COMMON.spawnVanillaAxolotls.get() && GeneticAnimalsConfig.COMMON.spawnGeneticAxolotls.get()) {
                    if (entity.getClass().getName().toLowerCase().contains("axolotl")) {
                        EnhancedAxolotl enhancedAxolotl = ENHANCED_AXOLOTL.get().create(entity.getCommandSenderWorld());
                        if (enhancedAxolotl != null) {
                            enhancedAxolotl.moveTo(entity.getX(), entity.getY(), entity.getZ(), (entity.getYRot()), entity.getXRot());
                            enhancedAxolotl.yBodyRot = ((Axolotl) entity).yBodyRot;
                            String breed = "";
                            if (entity.getTags().contains("WanderingTrader")) {
                                breed = "WanderingTrader";
                            } else {
                                switch (((Axolotl) entity).getVariant()) {
                                    case BLUE -> breed = "rarebluevarient";
                                    case CYAN -> breed = "cyanvarient";
                                    case LUCY -> breed = "lucyvarient";
                                    case GOLD -> breed = "goldvarient";
                                    case WILD -> breed = "wildvarient";
                                }
                            }
                            Genes axolotlGenes = enhancedAxolotl.createInitialBreedGenes(entity.getCommandSenderWorld(), entity.blockPosition(), breed);
                            enhancedAxolotl.setGenes(axolotlGenes);
                            enhancedAxolotl.setSharedGenes(axolotlGenes);
                            enhancedAxolotl.initilizeAnimalSize();
                            enhancedAxolotl.getReloadTexture();

                            if (((Axolotl)entity).fromBucket()) {
                                enhancedAxolotl.setFromBucket(true);
                            }
                            if (entity.hasCustomName()) {
                                enhancedAxolotl.setCustomName(entity.getCustomName());
                            }
                            if (((Axolotl) entity).isBaby()) {
                                int age = ((Axolotl) entity).getAge();
                                enhancedAxolotl.setAge(age);
                                enhancedAxolotl.setBirthTime(entity.getCommandSenderWorld(), (-age / 24000) * 48000);
                            } else {
                                enhancedAxolotl.setAge(0);
                                enhancedAxolotl.setBirthTime(entity.getCommandSenderWorld(), -500000);
                            }
                            entity.getCommandSenderWorld().addFreshEntity(enhancedAxolotl);
                        }
                        entity.remove(Entity.RemovalReason.DISCARDED);
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onStartEntityTracking(PlayerEvent.StartTracking event) {
        Entity targetEntity = event.getTarget();
        if (targetEntity instanceof EnhancedAnimalAbstract) {
            Player trackingPlayer = event.getPlayer();

            for(int invSlot = 0; invSlot < 7; invSlot++) {
                ItemStack inventoryItemStack = ((EnhancedAnimalAbstract)targetEntity).getEnhancedInventory().getItem(invSlot);
                EAEquipmentPacket equipmentPacket = new EAEquipmentPacket(targetEntity.getId(), invSlot, inventoryItemStack);
                EnhancedAnimals.channel.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) trackingPlayer), equipmentPacket);
            }
        } else if (targetEntity instanceof Player carryingPlayer) {
            ServerPlayer trackingPlayer = (ServerPlayer) event.getPlayer();
            //always send the true current state, even empty otherwise a newly-tracking client can be left with
            //a stale "carrying" render from a previous tracking session if the item was dropped while untracked
            carryingPlayer.getCapability(CarryCapabilityProvider.CARRY_CAP).ifPresent(cap ->
                    EnhancedAnimals.channel.send(PacketDistributor.PLAYER.with(() -> trackingPlayer), new CarrySyncPacket(carryingPlayer.getId(), cap.getCarried())));
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getPlayer() instanceof ServerPlayer serverPlayer && event.getInventory() instanceof CraftingContainer craftingGrid) {
            serverPlayer.level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, craftingGrid, serverPlayer.level).ifPresent(recipe -> {
                List<ItemStack> ingredients = new ArrayList<>();
                for (int i = 0; i < craftingGrid.getContainerSize(); i++) {
                    if (!craftingGrid.getItem(i).isEmpty()) {
                        ingredients.add(craftingGrid.getItem(i));
                    }
                }
                ModCriteriaTriggers.RECIPE_CRAFTED.trigger(serverPlayer, recipe.getId(), ingredients);
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getPlayer() instanceof ServerPlayer serverPlayer) {
            EAPacketHandler.handleCarryToggle(serverPlayer, -1);
        }
    }

    //the logout-time sync above can fail to reach a disconnecting client this self-corrects on (re)join
    //regardless of how the previous session ended, since the server's own capability state is always correct
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(CarryCapabilityProvider.CARRY_CAP).ifPresent(cap ->
                    EnhancedAnimals.channel.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new CarrySyncPacket(serverPlayer.getId(), cap.getCarried())));
        }
    }

    //LOWEST so any mods cancelling this shit means the animal won't be in a weird state
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntityLiving() instanceof ServerPlayer serverPlayer) {
            EAPacketHandler.dropCarriedOnDeath(serverPlayer);
        }
    }

    //leaving the End replaces the player object, so carry the animal over to the new one.
    //Again, why do I have safeguard against this crap Mojang? Why is just the End different in how dimensions are handled!
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        original.getCapability(CarryCapabilityProvider.CARRY_CAP).ifPresent(oldCap ->
                event.getPlayer().getCapability(CarryCapabilityProvider.CARRY_CAP).ifPresent(newCap ->
                        newCap.setCarried(oldCap.getCarried())));
        original.invalidateCaps();
    }

    //the client clears its carry state on every level switch, these fire after the respawn packet so the resync lands after the clear
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getPlayer() instanceof ServerPlayer serverPlayer) {
            EAPacketHandler.syncCarryToSelf(serverPlayer);
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getPlayer() instanceof ServerPlayer serverPlayer) {
            EAPacketHandler.syncCarryToSelf(serverPlayer);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void livingspawnEvent(LivingSpawnEvent.SpecialSpawn event) {
        Entity entity = event.getEntity();
        if (entity instanceof WanderingTrader) {
            LevelAccessor world = event.getWorld();
            ((WanderingTrader)entity).setDespawnDelay(48000);
            if(world instanceof ServerLevel) {
                if(!GeneticAnimalsConfig.COMMON.spawnVanillaLlamas.get()) {
                    for (int i = 0; i < 2; i++) {
                        BlockPos blockPos = nearbySpawn(((ServerLevel)world), new BlockPos(entity.blockPosition()));
                        EnhancedLlama enhancedLlama = ENHANCED_LLAMA.get().spawn((ServerLevel)world, null, null, null, blockPos, MobSpawnType.EVENT, false, false);
                        if(enhancedLlama != null) {
                            enhancedLlama.setLeashedTo(entity, true);
                            enhancedLlama.setAge(0);
                            enhancedLlama.setBirthTime(entity.getCommandSenderWorld(), -((ThreadLocalRandom.current().nextInt(25)*500000) + 10000000));
                            enhancedLlama.makeTraderLlama();
                            enhancedLlama.setInitialDefaults();
                            enhancedLlama.scheduleDespawn(((WanderingTrader) entity).getDespawnDelay());
                        }
                    }
                }

                if (ThreadLocalRandom.current().nextInt(5) == 0) {
                    List<EntityType> animals = new ArrayList<>();
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticCows.get() && GeneticAnimalsConfig.COMMON.wanderingTraderCow.get()) {
                        animals.add(ENHANCED_COW.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticSheep.get() && GeneticAnimalsConfig.COMMON.wanderingTraderSheep.get()) {
                        animals.add(ENHANCED_SHEEP.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticChickens.get() && GeneticAnimalsConfig.COMMON.wanderingTraderChicken.get()) {
                        animals.add(ENHANCED_CHICKEN.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticPigs.get() && GeneticAnimalsConfig.COMMON.wanderingTraderPig.get()) {
                        animals.add(ENHANCED_PIG.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticRabbits.get() && GeneticAnimalsConfig.COMMON.wanderingTraderRabbit.get()) {
                        animals.add(ENHANCED_RABBIT.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticLlamas.get() && GeneticAnimalsConfig.COMMON.wanderingTraderLlama.get()) {
                        animals.add(ENHANCED_LLAMA.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticTurtles.get() && GeneticAnimalsConfig.COMMON.wanderingTraderTurtle.get()) {
                        animals.add(ENHANCED_TURTLE.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticMooshroom.get() && GeneticAnimalsConfig.COMMON.wanderingTraderMooshroom.get()) {
                        animals.add(ENHANCED_MOOSHROOM.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticMoobloom.get() && GeneticAnimalsConfig.COMMON.wanderingTraderMoobloom.get()) {
                        animals.add(ENHANCED_MOOBLOOM.get());
                    }
                    if (GeneticAnimalsConfig.COMMON.spawnGeneticAxolotls.get() && GeneticAnimalsConfig.COMMON.wanderingTraderAxolotl.get()) {
                        animals.add(ENHANCED_AXOLOTL.get());
                    }

                    if (!animals.isEmpty()) {

                        Collections.shuffle(animals);

                        int listSize = animals.size();
                        int selection = listSize == 1 ? 0 : ThreadLocalRandom.current().nextInt(listSize);

                        if (animals.get(selection) == ENHANCED_TURTLE.get()) {
                            ItemStack stack = new ItemStack(ModItems.TURTLE_EGG_ITEM.get(), 1);
                            ((WanderingTrader) entity).getOffers().add(new MerchantOffer(new ItemStack(Items.EMERALD, 16), stack, ThreadLocalRandom.current().nextBoolean() ? 1 : 2, 1, 0.0F));
                        } else if (animals.get(selection) == ENHANCED_AXOLOTL.get()) {
                            ItemStack stack = new ItemStack(Items.AXOLOTL_BUCKET, 1);
                            CompoundTag tag = stack.getOrCreateTag();
                            tag.putInt("Variant", ThreadLocalRandom.current().nextInt(5));
                            //TODO make some sort of nicer wandering trader axolotl bucket. The other animals should probably also get some sort of item with which they can be traded for.
                            ((WanderingTrader) entity).getOffers().add(new MerchantOffer(new ItemStack(Items.EMERALD, 16), stack, ThreadLocalRandom.current().nextBoolean() ? 1 : 2, 1, 0.0F));
                        } else {
                            for (int i = 1; i <= 2; i++) {
                                BlockPos blockPos = nearbySpawn(((ServerLevel) world), new BlockPos(entity.blockPosition()));
                                EnhancedAnimalAbstract enhancedAnimal = (EnhancedAnimalAbstract) animals.get(selection).create(((ServerLevel) world).getLevel());

                                if (enhancedAnimal != null) {
                                    Genes animalGenes = enhancedAnimal.createInitialBreedGenes(entity.getCommandSenderWorld(), entity.blockPosition(), "WanderingTrader");
                                    enhancedAnimal.setGenes(animalGenes);
                                    enhancedAnimal.setSharedGenes(animalGenes);
                                    enhancedAnimal.setInitialDefaults();
                                    enhancedAnimal.initilizeAnimalSize();
                                    enhancedAnimal.getReloadTexture();
                                    enhancedAnimal.setLeashedTo(entity, true);
                                    enhancedAnimal.scheduleDespawn(((WanderingTrader) entity).getDespawnDelay());

                                    enhancedAnimal.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                                    world.addFreshEntity(enhancedAnimal);

                                    if (enhancedAnimal instanceof EnhancedLlama || ThreadLocalRandom.current().nextBoolean()) {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!entity.getTags().contains("eanimodTradeless")) {
                entity.addTag("eanimodTradeless");
                if (GeneticAnimalsConfig.COMMON.wanderingTraderTrades.get()) {
                    int i = 1;
                    while (ThreadLocalRandom.current().nextInt(2, 6) >= i) {
                        ((WanderingTrader) entity).getOffers().add(new EanimodVillagerTrades().getWanderingEanimodTrade());
                        i++;
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBlockInteractEvent(PlayerInteractEvent.RightClickBlock event) {
        ItemStack itemStack = event.getItemStack();
        Item item = itemStack.getItem();
        Block block = event.getWorld().getBlockState(event.getPos()).getBlock();
        if (block.defaultBlockState().is(ModTags.Blocks.HAY_BLOCKS) && (itemStack.is(ModTags.Items.HAY_CUTTING_TOOLS))) {
            Direction.Axis axis = event.getWorld().getBlockState(event.getPos()).getValue(BlockStateProperties.AXIS);
            event.getWorld().setBlock(event.getPos(), ModBlocks.UNBOUNDHAY_BLOCK.get().defaultBlockState().setValue(BlockStateProperties.AXIS, axis), 11);
            if (event.getPlayer() instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, event.getPos(), itemStack);
            }
        } else if (block instanceof SparseGrassBlock && (item instanceof HoeItem)) {
            event.getWorld().setBlock(event.getPos(), Blocks.FARMLAND.defaultBlockState(), 11);
        } else if (block instanceof SparseGrassBlock && (item instanceof ShovelItem)) {
            event.getWorld().setBlock(event.getPos(), Blocks.DIRT_PATH.defaultBlockState(), 11);
        }
    }

    @SubscribeEvent
    public void onShearAnimal(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isClientSide() || event.getPlayer().isSecondaryUseActive()) {
            return;
        }

        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof ShearsItem
                && event.getTarget() instanceof EnhancedAnimalAbstract animal
                && animal instanceof IForgeShearable shearable
                && !shearable.isShearable(stack, animal.level, animal.blockPosition())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingHurtEvent(LivingHurtEvent event) {
        if (event.getEntity() instanceof EnhancedAnimalAbstract geneticAnimal && geneticAnimal.invulnerable > 0) {
            event.setCanceled(true);
        }
        if (GeneticAnimalsConfig.COMMON.onlyKilledWithAxe.get()) {
            if (event.getEntity() instanceof EnhancedAnimalAbstract) {
                Entity damageSource = event.getSource().getDirectEntity();
                if (damageSource instanceof Player) {
                    if (!(((Player) damageSource).getMainHandItem().is(ModTags.Items.BUTCHER_TOOLS))) {
                        event.setCanceled(true);
                    }
                } else {
                    event.setCanceled(true);
                }
            }
        } else if (event.getEntity().hasCustomName()) {
            Entity entity = event.getEntity();
            if (entity instanceof EnhancedPig || entity.getClass().getName().toLowerCase().contains("pig")) {
                String name = entity.getCustomName().getString().toLowerCase();
                if (name.equals("technoblade") || name.equals("techno")) {
                    event.setCanceled(true);
                }
            }
        }
    }

//    @SubscribeEvent
//    public void openInventoryEvent(GuiOpenEvent event) {
//        if (event.getGui() instanceof InventoryScreen) {
//                PlayerEntity player = Minecraft.getInstance().player;
//            if (player!= null) {
//                if (player.world.isRemote()) {
//                    Entity riddenAnimal = player.getRidingEntity();
//                    if (riddenAnimal instanceof EnhancedAnimalRideableAbstract) {
//                        if (!riddenAnimal.getTags().contains("OpenEnhancedAnimalRidenGUI")) {
//                            riddenAnimal.addTag("OpenEnhancedAnimalRidenGUI");
//                        }
//                        event.setCanceled(true);
//                    }
//                }
//            }
//        }


//        if (event instanceof PlayerContainerEvent.Open && player.getRidingEntity() instanceof EnhancedAnimalRideableAbstract) {
//            PlayerInventory playerInv = player.inventory;
//            Entity ridingAnimal = player.getRidingEntity();
//            event.setCanceled(true);
//            ((EnhancedAnimalRideableAbstract)ridingAnimal).openInfoInventory(((EnhancedAnimalRideableAbstract) ridingAnimal), ((EnhancedAnimalRideableAbstract) ridingAnimal).getEnhancedInventory(), player);
//        }
//    }

//    @SubscribeEvent
//    public void onLootTableLoad(LootTableLoadEvent event) {
//        ResourceLocation name = event.getName();
//        String path = event.getName().getPath();
//       if (path.startsWith("chests/")) {
//            if (name.equals(LootTables.CHESTS_WOODLAND_MANSION)) {
//                event.getTable().addPool();
//            }
//       }
//    }

    private BlockPos nearbySpawn(Level world, BlockPos blockPosOfEntity) {
        BlockPos blockpos = blockPosOfEntity;

        for(int i = 0; i < 10; ++i) {
            int j = blockPosOfEntity.getX() + world.random.nextInt(4 * 2) - 4;
            int k = blockPosOfEntity.getZ() + world.random.nextInt(4 * 2) - 4;
            int l = world.getHeight(Heightmap.Types.WORLD_SURFACE, j, k);
            BlockPos blockpos1 = new BlockPos(j, l, k);
            if (NaturalSpawner.isSpawnPositionOk(SpawnPlacements.Type.ON_GROUND, world, blockpos1, EntityType.WANDERING_TRADER)) {
                blockpos = blockpos1;
                break;
            }
        }

        return blockpos;
    }

    private class BreakCustomBlockGoal extends RemoveBlockGoal {
        Random rand = new Random();
        SoundEvent breakingEvent;
        SoundSource breakingSoundCategory;
        SoundEvent brokenEvent;
        SoundSource brokenSoundCategory;

        BreakCustomBlockGoal(Block block, PathfinderMob creatureIn, SoundEvent breakingEvent, SoundSource breakingSoundCategory, SoundEvent brokenEvent, SoundSource brokenSoundCategory, double speed, int yMax) {
            super(block, creatureIn, speed, yMax);
            this.breakingEvent = breakingEvent;
            this.breakingSoundCategory = breakingSoundCategory;
            this.brokenEvent = brokenEvent;
            this.brokenSoundCategory = brokenSoundCategory;
        }

        public void playDestroyProgressSound(LevelAccessor worldIn, BlockPos pos) {
            worldIn.playSound((Player)null, pos, this.breakingEvent, this.breakingSoundCategory, 0.5F, 0.9F + rand.nextFloat() * 0.2F);
        }

        public void playBreakSound(Level worldIn, BlockPos pos) {
            worldIn.playSound((Player)null, pos, this.brokenEvent, this.brokenSoundCategory, 0.7F, 0.9F + worldIn.random.nextFloat() * 0.2F);
        }

        public double acceptedDistance() {
            return 1.14D;
        }
    }
}
