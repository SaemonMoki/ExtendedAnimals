package mokiyoki.enhancedanimals.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponents;
import mokiyoki.enhancedanimals.util.CustomDataHelper;
import net.minecraft.network.chat.Component;
import mokiyoki.enhancedanimals.ai.ECLlamaFollowCaravan;
import mokiyoki.enhancedanimals.ai.ECRunAroundLikeCrazy;
import mokiyoki.enhancedanimals.ai.EnhancedEatPlantsGoal;
import mokiyoki.enhancedanimals.ai.general.EnhancedBreedGoal;
import mokiyoki.enhancedanimals.ai.general.EnhancedLookAtGoal;
import mokiyoki.enhancedanimals.ai.general.EnhancedLookRandomlyGoal;
import mokiyoki.enhancedanimals.ai.general.EnhancedPanicGoal;
import mokiyoki.enhancedanimals.ai.general.EnhancedTemptGoal;
import mokiyoki.enhancedanimals.ai.general.EnhancedWanderingGoal;
import mokiyoki.enhancedanimals.ai.general.EnhancedWaterAvoidingRandomWalkingEatingGoal;
import mokiyoki.enhancedanimals.ai.general.SeekShelterGoal;
import mokiyoki.enhancedanimals.ai.general.StayShelteredGoal;
import mokiyoki.enhancedanimals.entity.genetics.LlamaGeneticsInitialiser;
import mokiyoki.enhancedanimals.ai.general.GrazingGoal;
import mokiyoki.enhancedanimals.init.FoodSerialiser;
import mokiyoki.enhancedanimals.init.ModBlocks;
import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.init.ModItems;
import mokiyoki.enhancedanimals.items.CustomizableSaddleEnglish;
import mokiyoki.enhancedanimals.items.CustomizableSaddleWestern;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import mokiyoki.enhancedanimals.model.modeldata.LlamaModelData;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;
import java.util.*;

import static mokiyoki.enhancedanimals.init.FoodSerialiser.llamaFoodMap;
import static mokiyoki.enhancedanimals.init.ModEntities.ENHANCED_LLAMA;
import static mokiyoki.enhancedanimals.renderer.textures.LlamaTexture.calculateLlamaTextures;
import static mokiyoki.enhancedanimals.util.Reference.LLAMA_AUTOSOMAL_GENES_LENGTH;

public class EnhancedLlama extends EnhancedAnimalRideableAbstract implements RangedAttackMob, GeneticShearable {

    //avalible UUID spaces : [ S X X 3 X 5 X 7 - 8 9 10 11 - 12 13 14 15 - 16 17 18 19 - 20 21 22 23 24 25 26 27 28 29 30 31 ]

    private static final EntityDataAccessor<Integer> DATA_STRENGTH_ID = SynchedEntityData.defineId(EnhancedLlama.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_INVENTORY_SIZE = SynchedEntityData.defineId(EnhancedLlama.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COAT_LENGTH = SynchedEntityData.defineId(EnhancedLlama.class, EntityDataSerializers.INT);



    public float destPos;

    private static final int SEXLINKED_GENES_LENGTH = 2;

    private int maxCoatLength;
    private int currentCoatLength;
    private int timeForGrowth = 0;

    protected String motherUUID = "";

    private boolean didSpit;
    private boolean jollyBlanket;

    private int despawnDelay = -1;
    private boolean resetTexture = true;

    private static final int woolRegenTimer = (int)(24000/ GeneticAnimalsConfig.COMMON.woolMultiplierLlama.get());

    private GrazingGoal grazingGoal;

    @Nullable
    private EnhancedLlama caravanHead;
    @Nullable
    private EnhancedLlama caravanTail;

    private LlamaModelData llamaModelData;

    public EnhancedLlama(EntityType<? extends EnhancedLlama> entityType, Level worldIn) {
        super(entityType, worldIn, SEXLINKED_GENES_LENGTH, LLAMA_AUTOSOMAL_GENES_LENGTH, true);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    private Map<Block, EnhancedEatPlantsGoal.EatValues> createGrazingMap() {
        Map<Block, EnhancedEatPlantsGoal.EatValues> ediblePlants = new HashMap<>();
        ediblePlants.put(Blocks.WHEAT, new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(Blocks.AZURE_BLUET, new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(ModBlocks.GROWABLE_AZURE_BLUET.get(), new EnhancedEatPlantsGoal.EatValues(7, 2, 750));
        ediblePlants.put(Blocks.BLUE_ORCHID, new EnhancedEatPlantsGoal.EatValues(3, 7, 375));
        ediblePlants.put(ModBlocks.GROWABLE_BLUE_ORCHID.get(), new EnhancedEatPlantsGoal.EatValues(3, 7, 375));
        ediblePlants.put(Blocks.CORNFLOWER, new EnhancedEatPlantsGoal.EatValues(3, 7, 375));
        ediblePlants.put(ModBlocks.GROWABLE_CORNFLOWER.get(), new EnhancedEatPlantsGoal.EatValues(7, 7, 375));
        ediblePlants.put(Blocks.DANDELION, new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(ModBlocks.GROWABLE_DANDELION.get(), new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(Blocks.SUNFLOWER, new EnhancedEatPlantsGoal.EatValues(3, 7, 375));
        ediblePlants.put(ModBlocks.GROWABLE_SUNFLOWER.get(), new EnhancedEatPlantsGoal.EatValues(3, 7, 375));
        ediblePlants.put(Blocks.SHORT_GRASS, new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(ModBlocks.GROWABLE_GRASS.get(), new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(Blocks.TALL_GRASS, new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(ModBlocks.GROWABLE_TALL_GRASS.get(), new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(Blocks.FERN, new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(ModBlocks.GROWABLE_FERN.get(), new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(Blocks.LARGE_FERN, new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(ModBlocks.GROWABLE_LARGE_FERN.get(), new EnhancedEatPlantsGoal.EatValues(3, 7, 750));
        ediblePlants.put(Blocks.CACTUS, new EnhancedEatPlantsGoal.EatValues(1, 1, 3000));

        return ediblePlants;
    }

    private EnhancedWaterAvoidingRandomWalkingEatingGoal wanderEatingGoal;

    @Override
    protected void registerGoals() {
        int napmod = this.random.nextInt(1000);
        this.grazingGoal = new GrazingGoal(this, 1.0D);
        this.wanderEatingGoal = new EnhancedWaterAvoidingRandomWalkingEatingGoal(this, 1.0D, 7, 0.001F, 120, 2, 50);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EnhancedBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new EnhancedTemptGoal(this, 1.0D, 1.2D, false, Items.CARROT_ON_A_STICK));
        this.goalSelector.addGoal(2, new ECRunAroundLikeCrazy(this, 1.2D));
        this.goalSelector.addGoal(3, new ECLlamaFollowCaravan(this, (double)2.1F));
        this.goalSelector.addGoal(4, new RangedAttackGoal(this, 1.25D, 40, 20.0F));
        this.goalSelector.addGoal(5, new EnhancedPanicGoal(this, 1.2D));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(7, new EnhancedEatPlantsGoal(this, createGrazingMap()));
        this.goalSelector.addGoal(8, this.grazingGoal);
        this.goalSelector.addGoal(9, this.wanderEatingGoal);
        this.goalSelector.addGoal(10, new StayShelteredGoal(this, 5723, 7000, napmod));
        this.goalSelector.addGoal(11, new SeekShelterGoal(this, 1.0D, 5723, 7000, napmod));
        this.goalSelector.addGoal(12, new EnhancedWanderingGoal(this, 1.0D));
        this.goalSelector.addGoal(13, new EnhancedLookAtGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(13, new EnhancedLookAtGoal(this, EnhancedAnimalAbstract.class, 6.0F));
        this.goalSelector.addGoal(14, new EnhancedLookRandomlyGoal(this));
        this.targetSelector.addGoal(1, new EnhancedLlama.HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new EnhancedLlama.DefendTargetGoal(this));
    }


    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STRENGTH_ID, 0);
        builder.define(DATA_INVENTORY_SIZE, 0);
        builder.define(COAT_LENGTH, -1);
    }

    protected String getSpecies() {
        return "entity.eanimod.enhanced_llama";
    }

    @Override
    protected FoodSerialiser.AnimalFoodMap getAnimalFoodType() {
        return llamaFoodMap();
    }

    @Override
    protected long getAdultAge() {
        if (this.adultAge != null) return this.adultAge;
        this.adultAge = GeneticAnimalsConfig.COMMON.adultAgeLlama.get().longValue();
        return this.adultAge;
    }

    @Override
    protected int gestationConfig() {
        return GeneticAnimalsConfig.COMMON.gestationDaysLlama.get();
    }

    private void setStrength(int strengthIn) {
        this.entityData.set(DATA_STRENGTH_ID, strengthIn);
    }

    public int getStrength() {
        return this.entityData.get(DATA_STRENGTH_ID);
    }

    private void setInventorySizeData(int invSizeIn) {
        this.entityData.set(DATA_INVENTORY_SIZE, invSizeIn);
    }

    public int getInventorySizeData() {
        return this.entityData.get(DATA_INVENTORY_SIZE);
    }

//    @Override
//    public int getInventorySize() {
//        if (this.getInventorySizeData() == 0 && this.hasChest()) {
//            this.setStrengthAndInventory();
//            this.initInventory();
//        }
//        return !this.hasChest() || this.genetics == null  ? 7 : 7 + (3 * this.getInventorySizeData());
//    }

    private void setCoatLength(int coatLength) {
        this.entityData.set(COAT_LENGTH, coatLength);
    }

    public int getCoatLength() {
        return this.entityData.get(COAT_LENGTH);
    }

    public int getMaxCoatLength() {
        return this.maxCoatLength;
    }

    @Override
    public double getPassengersRidingOffset() {
        ItemStack saddleSlot = this.getEnhancedInventory().getItem(1);
        double yPos;
        if (saddleSlot.getItem() instanceof CustomizableSaddleWestern) {
            yPos = 1.25D;
        } else if (saddleSlot.getItem() instanceof CustomizableSaddleEnglish) {
            yPos = 1.2D;
        } else {
            yPos = 1.15D;
        }

        return yPos*(Math.pow(this.getAnimalSize(), 1.2F));
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose poseIn) {
        return EntityDimensions.scalable(0.8F, 1.87F).scale(this.getDimensionScale());
    }

    public float getDimensionScale() {
        float size = this.getAnimalSize() > 0.0F ? this.getAnimalSize() : 1.0F;
        float newbornSize = 0.35F;
        return this.isGrowing() ? (newbornSize + ((size-newbornSize) * (this.growthAmount()))) : size;
    }

    protected boolean isImmobile() {
        return this.getHealth() <= 0.0F;
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.175D)
                .add(JUMP_STRENGTH);
    }

    @Override
    public InteractionResult mobInteract(Player entityPlayer, InteractionHand hand) {
        ItemStack itemStack = entityPlayer.getItemInHand(hand);
        Item item = itemStack.getItem();

        if (item == ModItems.ENHANCED_LLAMA_EGG.get()) {
            return InteractionResult.SUCCESS;
        }

        if (this.isVehicle()) {
            return super.mobInteract(entityPlayer, hand);
        }

        if (!this.level().isClientSide && !hand.equals(InteractionHand.OFF_HAND)) {
            if (item instanceof ShearsItem) {
                List<ItemStack> woolToDrop = onSheared(entityPlayer, itemStack, null, null);
                java.util.Random rand = new java.util.Random();
                woolToDrop.forEach(d -> {
                    net.minecraft.world.entity.item.ItemEntity ent = this.spawnAtLocation(d, 1.0F);
                    ent.setDeltaMovement(ent.getDeltaMovement().add((double) ((rand.nextFloat() - rand.nextFloat()) * 0.1F), (double) (rand.nextFloat() * 0.05F), (double) ((rand.nextFloat() - rand.nextFloat()) * 0.1F)));
                });
            }
        }
        return super.mobInteract(entityPlayer, hand);
    }

    public void aiStep() {
        super.aiStep();
        this.destPos = (float)((double)this.destPos + (double)(this.onGround() ? -1 : 4) * 0.3D);
        this.destPos = Mth.clamp(this.destPos, 0.0F, 1.0F);
        if (!this.level().isClientSide) {
            if (this.despawnDelay != -1) {
                this.tryDespawn();
            }
        }
    }

    protected void runExtraIdleTimeTick() {
        if (hunger <= 36000) {
            timeForGrowth++;
        }
        if (timeForGrowth >= woolRegenTimer) {
            timeForGrowth = 0;

            long age = this.getEnhancedAnimalAge(); //overloaded version of getAge

            int maxcoat = age >= this.getAdultAge() ? this.maxCoatLength : (int)(this.maxCoatLength*this.growthAmount());

            if (maxcoat > currentCoatLength) {
                currentCoatLength++;
                setCoatLength(currentCoatLength);
            }
        }
    }

    @Override
    protected void lethalGenes() {
    }


    protected  void incrementHunger() {
        if(sleeping) {
            hunger = hunger + (0.5F*getHungerModifier());
        } else {
            hunger = hunger + (1.0F*getHungerModifier());
        }
    }

    @Override
    protected EnhancedAnimalAbstract createEnhancedChild(Level level, EnhancedAnimalAbstract otherParent) {
        EnhancedLlama enhancedllama = ENHANCED_LLAMA.get().create(this.level());
        Genes babyGenes = new Genes(this.genetics).makeChild(this.getOrSetIsFemale(), otherParent.getOrSetIsFemale(), otherParent.getGenes());
        enhancedllama.setGenes(babyGenes);
        enhancedllama.setSharedGenes(babyGenes);
        enhancedllama.setSireName(otherParent.getCustomName()==null ? "???" : otherParent.getCustomName().getString());
        enhancedllama.setDamName(this.getCustomName()==null ? "???" : this.getCustomName().getString());
        enhancedllama.setParent(this.getUUID().toString());
        enhancedllama.setAge(clampToInt(-enhancedllama.getAdultAge()));
        enhancedllama.setBirthTime();
        enhancedllama.setEntityStatus(EntityState.CHILD_STAGE_ONE.toString());
        enhancedllama.setInitialDefaults();
        enhancedllama.currentCoatLength = 0;
        enhancedllama.setCoatLength(0);
        enhancedllama.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        return enhancedllama;
    }

    protected void createAndSpawnEnhancedChild(Level inWorld) {
        EnhancedLlama enhancedllama = ENHANCED_LLAMA.get().create(this.level());
        Genes babyGenes = new Genes(this.genetics).makeChild(this.getOrSetIsFemale(), this.mateGender, this.mateGenetics);
        defaultCreateAndSpawn(enhancedllama, inWorld, babyGenes, -this.getAdultAge());
        enhancedllama.setInitialDefaults();
        enhancedllama.currentCoatLength = 0;
        enhancedllama.setCoatLength(0);

        this.level().addFreshEntity(enhancedllama);
    }

    @Override
    protected boolean canBePregnant() {
        return true;
    }

    @Override
    protected boolean canLactate() {
        return false;
    }

    @Override
    protected float getJumpHeight() {
        if (this.getEnhancedInventory().getItem(0).getItem() == Items.CHEST) {
            return 0.48F;
        } else {
            float size = this.getAnimalSize();
            return 0.48F + (((size - 0.8F) / 0.2F) * 0.1F);
        }
    }

    protected float getJumpFactorModifier() {
        return 0.1F;
    }

    @Override
    protected float getMovementFactorModifier() {
        float speedMod = 1.0F;
        float size = this.getAnimalSize();
        if (size < 1.0F) {
            speedMod = speedMod * size * size;
        }

        float chestMod = 0.0F;
        ItemStack chestSlot = this.getEnhancedInventory().getItem(0);
        if (chestSlot.getItem() == Items.CHEST) {
            chestMod = (1.0F-((size-0.7F)*1.25F)) * 0.4F;
        }

        return 0.4F + (speedMod * 0.4F) - chestMod;
    }

    @Override
    @Nullable
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return BuiltInLootTables.EMPTY;
    }

    protected SoundEvent getAmbientSound() {
        if (isAnimalSleeping()) {
            return null;
        }
        return SoundEvents.LLAMA_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource damageSourceIn)
    {
        return SoundEvents.LLAMA_HURT;
    }

    protected SoundEvent getDeathSound()
    {
        return SoundEvents.LLAMA_DEATH;
    }

    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        super.playStepSound(pos, blockIn);
        this.playSound(SoundEvents.LLAMA_STEP, 0.15F, 1.0F);
        if (!this.isSilent() && (this.getBells() || this.jollyBlanket)) {
            this.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.5F, 0.75F);
        }
    }

    @Override
    protected void updateInventorySlots() {
        super.updateInventorySlots();
        CompoundTag equipmentTag = CustomDataHelper.getTagElement(this.animalInventory.getItem(4), "eanimod_equipment");
        this.jollyBlanket = equipmentTag != null && equipmentTag.getString("blanket").equals("jolly");
    }

    protected void playChestEquipSound() {
        this.playSound(SoundEvents.LLAMA_CHEST, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
    }

    @Override
    public boolean isShearable(@Nullable Player player, ItemStack item, Level world, BlockPos pos) {
        return !this.level().isClientSide && this.currentCoatLength >= 0 && !isBaby();
    }

    @Override
    public java.util.List<ItemStack> onSheared(@Nullable Player player, ItemStack item, Level world, BlockPos pos) {
        java.util.List<ItemStack> ret = new java.util.ArrayList<>();
        int[] genes = this.genetics.getAutosomalGenes();
        if (!this.level().isClientSide && !isBaby()) {
            if (currentCoatLength == 1) {
                int i = this.random.nextInt(4);
                if (i>3){
                    ret.add(new ItemStack(getWoolBlocks(genes)));
                }
            } else if (currentCoatLength == 2) {
                int i = this.random.nextInt(2);
                if (i>0){
                    ret.add(new ItemStack(getWoolBlocks(genes)));
                }
            } else if (currentCoatLength == 3) {
                int i = this.random.nextInt(4);
                if (i>0){
                    ret.add(new ItemStack(getWoolBlocks(genes)));
                }
            } else if (currentCoatLength == 4) {
                ret.add(new ItemStack(getWoolBlocks(genes)));
            }

        }
        currentCoatLength = -1;
        setCoatLength(currentCoatLength);
        return ret;
    }

    private Block getWoolBlocks (int[] genes) {
        Block returnBlocks;

            if (genes[6] == 1 || genes[7] == 1) {
                returnBlocks = Blocks.WHITE_WOOL;
            } else if (genes[14] == 1 || genes[15] == 1) {
                returnBlocks = Blocks.BLACK_WOOL;
            } else if (genes[14] == 3 || genes[15] == 3) {
                returnBlocks = Blocks.BROWN_WOOL;
            } else {
                if (genes[16] == 1 || genes[17] == 1) {
                    returnBlocks = Blocks.YELLOW_WOOL;
                } else if (genes[16] >= 5 && genes[17] >= 5) {
                    if (genes[16] == 5 || genes[17] == 5) {
                        returnBlocks = Blocks.RED_WOOL;
                    } else {
                        returnBlocks = Blocks.BLACK_WOOL;
                    }
                } else {
                    returnBlocks = Blocks.BROWN_WOOL;
                }
            }

            if (returnBlocks.equals(Blocks.BLACK_WOOL) && (genes[8] == 1 || genes[9] == 1)) {
                returnBlocks = Blocks.GRAY_WOOL;
            }

            if (genes[10] == 2 && genes[11] == 2) {
                boolean i = random.nextBoolean();
                if (i) {
                    returnBlocks = Blocks.WHITE_WOOL;
                }
            }

            if (genes[12] == 1 || genes[13] == 1) {
                boolean i = random.nextBoolean();
                if (i) {
                    returnBlocks = Blocks.WHITE_WOOL;
                }
            }

        return returnBlocks;
    }

    @Override
    public boolean shouldDropExperience() { return true; }

    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHitIn) {
        super.dropCustomDeathLoot(level, source, recentlyHitIn);
        int[] genes = this.genetics.getAutosomalGenes();
        long age = this.getEnhancedAnimalAge(); //overloaded version of getAge
        boolean woolDrop = false;
        int lootCount = 0;

        if (!this.isOnFire()) {

            long adultAge = this.getAdultAge();
            int i = random.nextInt(100);
            if ((age * 100 / adultAge) > i) {

                if (genes[20] != 1 && genes[21] != 1) {
                    woolDrop = true;
                    lootCount = 1;
                    if (currentCoatLength > 2 && age > adultAge * 2 / 3) {
                        if (random.nextBoolean()) {
                            lootCount++;
                        }
                    }
                } else {
                    lootCount = random.nextInt(3);
                    if (lootCount !=0 && age < adultAge) {
                        lootCount--;
                        if (lootCount !=0 && age < adultAge * 2 / 3) {
                            lootCount--;
                        }
                    }
                }

            }

            if (woolDrop) {
                ItemStack fleeceStack = new ItemStack(getWoolBlocks(genes), lootCount);
                this.spawnAtLocation(fleeceStack);
            } else {
                ItemStack leatherStack = new ItemStack(Items.LEATHER, lootCount);
                this.spawnAtLocation(leatherStack);
            }
        }
    }

    public void makeTraderLlama() {
        this.getGenes().setAutosomalGene(2, 2, 3, 2, 3, 2, 3);
        this.targetSelector.addGoal(1, new EnhancedLlama.FollowTraderGoal(this));
        if (isChristmas()) {
            makeJollyLlama();
        } else {
            ItemStack traderBlanket = new ItemStack(Items.BLUE_CARPET);
            traderBlanket.set(DataComponents.CUSTOM_NAME, Component.literal("Trader's Blanket"));
            CustomDataHelper.updateTag(traderBlanket, tag -> tag.put("tradersblanket", new CompoundTag()));
            this.animalInventory.setItem(4, traderBlanket);
        }

        this.setStrengthAndInventory();
    }

    public void makeJollyLlama() {
        ItemStack jollyBlanket = new ItemStack(Items.GREEN_CARPET);
        jollyBlanket.set(DataComponents.CUSTOM_NAME, Component.literal("Jolly Blanket"));
        CustomDataHelper.updateTagElement(jollyBlanket, "eanimod_equipment", tag -> tag.putString("blanket", "jolly"));
        this.animalInventory.setItem(4, jollyBlanket);
    }

    private void tryDespawn() {
        if (this.canDespawn()) {
            this.despawnDelay = this.isLeashedToTrader() ? ((WanderingTrader)this.getLeashHolder()).getDespawnDelay() - 1 : this.despawnDelay - 1;
            if (this.despawnDelay <= 0) {
                this.dropLeash(true, false);
                this.remove(RemovalReason.DISCARDED);
            }

        }
    }

    private boolean canDespawn() {
        return false;
    }

    private boolean isLeashedToTrader() {
        return this.getLeashHolder() instanceof WanderingTrader;
    }

    private boolean isLeashedToStranger() {
        return this.isLeashed() && !this.isLeashedToTrader();
    }


    @Override
    public LlamaModelData getModelData() {
        return this.llamaModelData;
    }

    @Override
    public void setModelData(AnimalModelData animalModelData) {
        this.llamaModelData = (LlamaModelData) animalModelData;
    }

    public String getTexture() {
        if (this.enhancedAnimalTextureGrouping == null) {
            this.setTexturePaths();
        } else if (this.resetTexture) {
            this.resetTexture = false;
            this.reloadTextures();
        }

        return getCompiledTextures("enhanced_llama");
    }

    protected void setTexturePaths() {
        if (this.getGenes() != null) {
            calculateLlamaTextures(this, this.getGenes().getAutosomalGenes());
        }
    }

    @Override
    public void initilizeAnimalSize() {
        int[] genes = this.genetics.getAutosomalGenes();
        float size = 1.0F;

        if (genes[0] < 3) {
            size = size - 0.025F;
            if (genes[0] < 2) {
                size = size - 0.025F;
            }
        }
        if (genes[1] < 3) {
            size = size - 0.025F;
            if (genes[1] < 2) {
                size = size - 0.025F;
            }
        }
        if (genes[2] < 3) {
            size = size - 0.025F;
            if (genes[2] < 2) {
                size = size - 0.025F;
            }
        }
        if (genes[3] < 3) {
            size = size - 0.025F;
            if (genes[3] < 2) {
                size = size - 0.025F;
            }
        }

        // 0.8F - 1F
        this.setAnimalSize(size);
    }


    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);

        compound.putInt("Strength", this.getStrength());
        compound.putInt("InventorySize", this.getInventorySizeData());
        compound.putFloat("CoatLength", this.getCoatLength());

        if (this.despawnDelay != -1) {
            compound.putInt("DespawnDelay", this.despawnDelay);
        }

    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setStrength(compound.getInt("Strength"));
        this.setInventorySizeData(compound.getInt("InventorySize"));
        currentCoatLength = compound.getInt("CoatLength");
        this.setCoatLength(currentCoatLength);

        if (compound.contains("DespawnDelay", 99)) {
            this.despawnDelay = compound.getInt("DespawnDelay");
        }

        //resets the max so we don't have to store it
        setMaxCoatLength();

        if (!compound.getString("breed").isEmpty()) {
            long age = this.getEnhancedAnimalAge(); //overloaded version of getAge
            this.currentCoatLength = age >= this.getAdultAge() ? this.maxCoatLength : (int)(this.maxCoatLength*(((float)age/(float)this.getAdultAge())));
            this.setCoatLength(this.currentCoatLength);
        }
    }

    @Override
    protected void fixGeneLengths() {
        if (this.genetics.getNumberOfAutosomalGenes() < LLAMA_AUTOSOMAL_GENES_LENGTH) {
            this.genetics.setAutosomalGenes(Arrays.copyOf(this.genetics.getAutosomalGenes(), LLAMA_AUTOSOMAL_GENES_LENGTH));
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor inWorld, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData livingdata) {
        if (this.hasAlreadySpawned()) {
            return livingdata;
        }
        livingdata =  commonInitialSpawnSetup(inWorld, livingdata, 120000, 20000, 500000, spawnReason);

        setStrengthAndInventory();
        setInitialCoat();

        return livingdata;
    }

//    @Override
//    protected int[] createInitialSpawnChildGenes(int[] spawnGenes1, int[] spawnGenes2, int[] mitosis, int[] mateMitosis) {
//        return getCriaGenes(mitosis, mateMitosis);
//    }

    @Override
    protected Genes createInitialGenes(LevelAccessor world, BlockPos pos, boolean isDomestic) {
        return new LlamaGeneticsInitialiser().generateNewGenetics(world, pos, isDomestic);
    }

    @Override
    public Genes createInitialBreedGenes(LevelAccessor world, BlockPos pos, String breed) {
        return new LlamaGeneticsInitialiser().generateWithBreed(world, pos, breed);
    }

    @Override
    public void setInitialDefaults() {
        super.setInitialDefaults();
        setStrengthAndInventory();
        setInitialCoat();
    }

    @Override
    protected void initializeHealth(EnhancedAnimalAbstract animal, float health) {
        int[] genes = this.genetics.getAutosomalGenes();
        health = 0;

        if (genes[34] != 4 && genes[35] != 4) {
            if (genes[34] == 1 || genes[35] == 1) {
                health += 2.0F;
            } else if (genes[34] == genes[35]) {
                health = 3.0F;
            } else {
                health = 4.0F;
            }
        } else if (genes[34] != genes[35]) {
            if (genes[34] == 1 || genes[35] == 1) {
                health += 2.0F;
            } else {
                health += 3.0F;
            }
        }

        if (genes[36] != 4 && genes[37] != 4) {
            if (genes[36] == 1 || genes[37] == 1) {
                health += 2.0F;
            } else if (genes[36] == genes[37]) {
                health = 3.0F;
            } else {
                health = 4.0F;
            }
        } else if (genes[36] != genes[37]) {
            if (genes[36] == 1 || genes[37] == 1) {
                health += 2.0F;
            } else {
                health += 3.0F;
            }
        }

        if (genes[38] != 4 && genes[39] != 4) {
            if (genes[38] == 1 || genes[39] == 1) {
                health += 2.0F;
            } else if (genes[38] == genes[39]) {
                health = 3.0F;
            } else {
                health = 4.0F;
            }
        } else if (genes[38] != genes[39]) {
            if (genes[38] == 1 || genes[39] == 1) {
                health += 2.0F;
            } else {
                health += 3.0F;
            }
        }

        if (genes[0] != 1 && genes[1] != 1) {
            if (genes[0] == 2 && genes[1] == 2) {
                health += 1.0F;
            } else if (genes[0] == 3 && genes[1] == 3) {
                health += 2.0F;
            } else {
                health += 3.0F;
            }
        }

        float sizeMod = animal.getAnimalSize();
        if (sizeMod > 1.0F) {
            sizeMod = 1.0F;
        }

        super.initializeHealth(animal, (health + 15F) * sizeMod);
    }

    private void setStrengthAndInventory() {
        int[] genes = this.genetics.getAutosomalGenes();
        int inv = 1;
        int str;
        if (genes[2] != 1 && genes[3] != 1) {
            if (genes[2] == genes[3]) {
                inv = inv + 1;
            } else {
                inv = inv + 2;
            }
        }

        if (genes[4] == 1 || genes[5] == 1) {
            str = inv;
        }else if (genes[4] == genes[5]) {
            str = inv + 1;
        } else {
            str = inv + 2;
        }

        setStrength(str);

        if (this.hasChest()) {
            if (genes[0] != 1 && genes[1] != 1) {
                if (genes[0] == genes[1]) {
                    inv = inv + 1;
                } else {
                    inv = inv + 2;
                }
            }
            setInventorySizeData(inv);
        }
    }

    private void setMaxCoatLength() {
        int[] genes = this.genetics.getAutosomalGenes();
        float maxCoatLength = 0.0F;

        if (genes[22] >= 2 || genes[23] >= 2){
            if (genes[22] == 3 && genes[23] == 3){
                maxCoatLength = 1.25F;
            }else if (genes[22] == 3 || genes[23] == 3) {
                maxCoatLength = 1F;
            }else if (genes[22] == 2 && genes[23] == 2) {
                maxCoatLength = 0.75F;
            }else {
                maxCoatLength = 0.5F;
            }

            if (genes[24] == 2){
                maxCoatLength = maxCoatLength - 0.25F;
            }
            if (genes[25] == 2){
                maxCoatLength = maxCoatLength - 0.25F;
            }

            if (genes[26] == 2 && genes[27] == 2){
                maxCoatLength = maxCoatLength + (0.75F * (maxCoatLength/1.75F));
            }

        }else{
            maxCoatLength = 0;
        }

        if (maxCoatLength < 0.5){
            maxCoatLength = 0;
        }else if (maxCoatLength < 1){
            maxCoatLength = 1;
        }else if (maxCoatLength < 1.5){
            maxCoatLength = 2;
        }else if (maxCoatLength < 2) {
            maxCoatLength = 3;
        }else{
            maxCoatLength = 4;
        }

        this.maxCoatLength = (int)maxCoatLength;

    }

    public void setInitialCoat() {
        setMaxCoatLength();
        long age = this.getEnhancedAnimalAge(); //overloaded version of getAge
        this.currentCoatLength = age >= this.getAdultAge() ? this.maxCoatLength : (int)(this.maxCoatLength*(((float)age/(float)this.getAdultAge())));
        setCoatLength(this.currentCoatLength);
    }

    private void spit(LivingEntity target) {
        EnhancedEntityLlamaSpit entityllamaspit = new EnhancedEntityLlamaSpit(this.level(), this);
        double d0 = target.getX() - this.getX();
        double d1 = target.getBoundingBox().minY + (double)(target.getBbHeight() / 3.0F) - entityllamaspit.getY();
        double d2 = target.getZ() - this.getZ();
        float f = Mth.sqrt((float) (d0 * d0 + d2 * d2)) * 0.2F;
        entityllamaspit.shoot(d0, d1 + (double)f, d2, 1.5F, 10.0F);
        this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.LLAMA_SPIT, this.getSoundSource(), 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
        this.level().addFreshEntity(entityllamaspit);
        this.didSpit = true;
    }

    private void setDidSpit(boolean didSpitIn) {
        this.didSpit = didSpitIn;
    }

    public void fall(float distance, float damageMultiplier) {
        int i = Mth.ceil((distance * 0.5F - 3.0F) * damageMultiplier);
        if (i > 0) {
            if (distance >= 6.0F) {
                this.hurt(this.damageSources().fall(), (float)i);
                if (this.isVehicle()) {
                    for(Entity entity : this.getIndirectPassengers()) {
                        entity.hurt(this.damageSources().fall(), (float)i);
                    }
                }
            }

            BlockState blockstate = this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() - 0.2D - (double)this.yRotO, this.getZ()));
            if (!blockstate.isAir() && !this.isSilent()) {
                SoundType soundtype = blockstate.getSoundType();
                this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(), soundtype.getVolume() * 0.5F, soundtype.getPitch() * 0.75F);
            }

        }
    }

    public void leaveCaravan() {
        if (this.caravanHead != null) {
            this.caravanHead.caravanTail = null;
        }

        this.caravanHead = null;
    }

    public void joinCaravan(EnhancedLlama caravanHeadIn) {
        this.caravanHead = caravanHeadIn;
        this.caravanHead.caravanTail = this;
    }

    public boolean hasCaravanTrail() {
        return this.caravanTail != null;
    }

    public boolean inCaravan() {
        return this.caravanHead != null;
    }

    @Nullable
    public EnhancedLlama getCaravanHead() {
        return this.caravanHead;
    }

    protected double followLeashSpeed() {
        return 2.0D;
    }

    protected SoundEvent getAngrySound() {
        return SoundEvents.LLAMA_ANGRY;
    }

    /**
     * Attack the specified entity using a ranged attack.
     */

    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        this.spit(target);
    }

    static class DefendTargetGoal extends NearestAttackableTargetGoal<Wolf> {
        public DefendTargetGoal(EnhancedLlama llama) {
            super(llama, Wolf.class, 16, false, true, (p_220789_0_) -> {
                return !((Wolf)p_220789_0_).isTame();
            });
        }

        protected double getFollowDistance() {
            return super.getFollowDistance() * 0.25D;
        }
    }

    static class HurtByTargetGoal extends net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal {
        public HurtByTargetGoal(EnhancedLlama llama) {
            super(llama);
        }

        /**
         * Returns whether an in-progress EntityAIBase should continue executing
         */
        public boolean canContinueToUse() {
            if (this.mob instanceof EnhancedLlama) {
                EnhancedLlama llamaentity = (EnhancedLlama)this.mob;
                if (llamaentity.didSpit) {
                    llamaentity.setDidSpit(false);
                    return false;
                }
            }

            return super.canContinueToUse();
        }
    }

    public class FollowTraderGoal extends TargetGoal {
        private final EnhancedLlama enhancedllama;
        private LivingEntity targetEntity;
        private int revengeTimer;

        public FollowTraderGoal(EnhancedLlama enhancedLlama) {
            super(enhancedLlama, false);
            this.enhancedllama = enhancedLlama;
            this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        /**
         * Returns whether the EntityAIBase should begin execution.
         */
        public boolean canUse() {
            if (!this.enhancedllama.isLeashed()) {
                return false;
            } else {
                Entity entity = this.enhancedllama.getLeashHolder();
                if (!(entity instanceof WanderingTrader)) {
                    return false;
                } else {
                    WanderingTrader wanderingtraderentity = (WanderingTrader)entity;
                    this.targetEntity = wanderingtraderentity.getLastHurtByMob();
                    int i = wanderingtraderentity.getLastHurtByMobTimestamp();
                    return i != this.revengeTimer && this.canAttack(this.targetEntity, TargetingConditions.DEFAULT);
                }
            }
        }

        public void start() {
            this.mob.setTarget(this.targetEntity);
            Entity entity = this.enhancedllama.getLeashHolder();
            if (entity instanceof WanderingTrader) {
                this.revengeTimer = ((WanderingTrader)entity).getLastHurtByMobTimestamp();
            }

            super.start();
        }
    }
}
