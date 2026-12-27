package mokiyoki.enhancedanimals.entity;

import com.google.common.collect.Maps;
import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.EnhancedAnimals;
import mokiyoki.enhancedanimals.ai.general.AIStatus;
import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.util.Colouration;
import mokiyoki.enhancedanimals.entity.util.Equipment;
import mokiyoki.enhancedanimals.entity.util.Variation;
import mokiyoki.enhancedanimals.entity.util.VariationKeys;
import mokiyoki.enhancedanimals.gui.EnhancedAnimalContainer;
import mokiyoki.enhancedanimals.init.FoodSerialiser;
import mokiyoki.enhancedanimals.init.ModCriteriaTriggers;
import mokiyoki.enhancedanimals.init.ModItems;
import mokiyoki.enhancedanimals.init.ModDataSerializers;
import mokiyoki.enhancedanimals.init.ModParticles;
import mokiyoki.enhancedanimals.init.ModTags;
import mokiyoki.enhancedanimals.items.CustomizableAnimalEquipment;
import mokiyoki.enhancedanimals.items.CustomizableBridle;
import mokiyoki.enhancedanimals.items.CustomizableCollar;
import mokiyoki.enhancedanimals.items.CustomizableSaddleEnglish;
import mokiyoki.enhancedanimals.items.CustomizableSaddleVanilla;
import mokiyoki.enhancedanimals.items.CustomizableSaddleWestern;
import mokiyoki.enhancedanimals.items.DebugGenesBook;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import mokiyoki.enhancedanimals.network.EAEquipmentPacket;
import mokiyoki.enhancedanimals.renderer.texture.TextureCacheKeyWriter;
import mokiyoki.enhancedanimals.renderer.texture.TextureGrouping;
import mokiyoki.enhancedanimals.renderer.texture.TextureSlotBuilder;
import mokiyoki.enhancedanimals.renderer.texture.TextureLayer;
import mokiyoki.enhancedanimals.renderer.texture.TexturingType;
import mokiyoki.enhancedanimals.util.EnhancedAnimalInfo;
import mokiyoki.enhancedanimals.util.Genes;
import mokiyoki.enhancedanimals.util.Parentage;
import mokiyoki.enhancedanimals.util.scheduling.AnimalScheduledFunction;
import mokiyoki.enhancedanimals.util.scheduling.Schedules;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LerpingModel;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static mokiyoki.enhancedanimals.util.scheduling.Schedules.DESPAWN_SCHEDULE;
import static mokiyoki.enhancedanimals.util.scheduling.Schedules.RESIZE_AND_REFRESH_TEXTURE_SCHEDULE;

public abstract class EnhancedAnimalAbstract extends Animal implements ContainerListener, LerpingModel, TextureCacheKeyWriter {

    protected static final EntityDataAccessor<String> SHARED_GENES = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.STRING);
    protected static final EntityDataAccessor<Boolean> SLEEPING = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Long> BIRTH_TIME = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, ModDataSerializers.LONG);
    public static final long UNSET_BIRTH_TIME = 0;
    private static final EntityDataAccessor<Float> ANIMAL_SIZE = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> ENTITY_STATUS = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> BAG_SIZE = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> MILK_AMOUNT = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> HAS_COLLAR = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> RESET_TEXTURE = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.BOOLEAN);
    //0 means no stored seed yet, so one is derived from the UUID
    private static final EntityDataAccessor<Integer> VARIATION_SEED = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.INT);
    //empty unless the animal predates variation seeds, then the uuid its old patterns were read from
    private static final EntityDataAccessor<String> LEGACY_VARIATION_UUID = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.STRING);
    //SEX_UNSET, SEX_FEMALE or SEX_MALE
    private static final EntityDataAccessor<Byte> SEX = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.BYTE);
    private static final byte SEX_UNSET = 0;
    private static final byte SEX_FEMALE = 1;
    private static final byte SEX_MALE = 2;
    private static final EntityDataAccessor<String> ENVIRONMENT_TEXTURE = SynchedEntityData.defineId(EnhancedAnimalAbstract.class, EntityDataSerializers.STRING);
    private static final String CLIPPED_TEXTURE_SUFFIX = "_clipped";
    private static final int ENVIRONMENT_CHECK_INTERVAL = 200;
    private static final int GROW_MOSS_TICKS = 6000;
    private static final int WET_DRIP_CHANCE = 5;
    private static final int DRYING_DRIP_CHANCE_MULTIPLIER = 3;
    public static final int SOAKED_WET_TICKS = 800;
    public static final int DRYING_WET_TICKS = 280;
    private static final byte WASHED_EVENT = 15;
    private static final int WASH_TICKS = 16;
    private static final float WASH_DRIP_DENSITY = 14.0F;
    private static final int DRY_MUD_TICKS = 2400;
    private static final int DIRTY_CHANCE = 600;
    private static final int DUSTY_CHANCE = 150;

    private final NonNullList<ItemStack> equipmentArray = NonNullList.withSize(7, ItemStack.EMPTY);

    protected static final String CACHE_DELIMITER = "-";

    private static final String COLLAR = "equipment/d_collar.png";
    private static final String COLLAR_TEXTURE = "equipment/collar_leather.png";
    private static final String[] COLLAR_HARDWARE = new String[] {
            "equipment/collar_ringiron.png", "equipment/collar_ringgold.png", "equipment/collar_ringdiamond.png",
            "equipment/collar_belliron.png", "equipment/collar_bellgold.png", "equipment/collar_belldiamond.png"
    };

    private static final Ingredient MILK_ITEMS = Ingredient.of(ModItems.MILK_BOTTLE.get(), ModItems.HALF_MILK_BOTTLE.get());

    // Genetic Info
    protected Genes genetics;
    protected Genes mateGenetics;
    protected Boolean mateGender;
    @Nullable
    private UUID breeder;
    protected Genes genesSplitForClient;
    protected static final int WTC = GeneticAnimalsConfig.COMMON.wildTypeChance.get();
    public String breed = "";
    protected String mateName = "???";
    protected String sireName = "???";
    protected String damName = "???";
    protected Boolean isFemale;

    protected Long adultAge = null;

    protected Boolean unbreedable = false;

    //Hunger
    protected float hunger = 0F;
    protected int hungerLimit = 0;
    protected int healTicks = 0;
    protected boolean bottleFeedable = false;
    protected int animalEatingTimer;
    public int eatingTicks;
    protected AIStatus currentAIStatus = AIStatus.NONE;

    //Sleeping
    protected boolean sleeping = false;
    protected int awokenTimer = 0;

    //Animations
    private final Map<String, Vector3f> modelRotationValues = Maps.newHashMap();
    private int blink = 0;
    private int earTwitchTicker = 0;
    private int earTwitch = 0;
    private WetnessEffect wetness = WetnessEffect.DRY;
    private int wetTicks;
    private int washTicks;

    //Parent
//    protected EnhancedAnimalAbstract parent = null;
    protected String motherUUID = "";

    //Pregnancy
    protected int gestationTimer = 0;
    protected boolean pregnant = false;

    //Lactation
    protected int lactationTimer = 0;
    protected float maxBagSize = 1;
    protected int timeUntilNextMilk;

    //Texture
    protected TextureGrouping enhancedAnimalTextureGrouping;
    protected TextureGrouping enhancedAnimalEnvironmentGrouping;
    protected TextureGrouping enhancedAnimalEnvironmentClippedGrouping;
    protected Map<Equipment, TextureGrouping> enhancedAnimalEquipmentGrouping = new HashMap<>();

    protected final List<String> texturesIndexes = new ArrayList<>();
    protected String compiledTexture;
    protected String environmentTexture;
    private EnvironmentEffect environmentEffect = EnvironmentEffect.CLEAN;
    protected final Map<Equipment, List<String>> equipmentTextures = new HashMap<>();
    protected String compiledEquipmentTexture;
    public Colouration colouration = new Colouration();
    protected boolean bells;
    protected Boolean reload = true; //used in a toggle manner

    //Inventory
    protected SimpleContainer animalInventory;

    //Size
    private int reloadSizeTime = 0;

    public boolean updateColouration = true;

    //PhotoMode
    public boolean isInPhotoMode = false;

    //LoadUnload
    protected Long unloadTime;

    //Protections
    public int invulnerable = 100;

    public int suffocationTimer = 0;

    //Overrides
    @Nullable
    private CompoundTag leashNBTTag;

    public Map<String, AnimalScheduledFunction> scheduledToRun = new HashMap<>();

    /*
    Entity Construction
    */

    protected EnhancedAnimalAbstract(EntityType<? extends EnhancedAnimalAbstract> type, Level worldIn, int SgenesSize, int AgenesSize, boolean bottleFeedable) {
        super(type, worldIn);
        this.genetics = new Genes(new int[SgenesSize], new int[AgenesSize]);
        this.mateGenetics = new Genes(new int[SgenesSize], new int[AgenesSize]);
        this.mateGender = false;
        this.bottleFeedable = bottleFeedable;
        initInventory();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SHARED_GENES, new String());
        this.entityData.define(SLEEPING, false);
        this.entityData.define(TAMED, false);
        this.entityData.define(ENTITY_STATUS, new String());
        this.entityData.define(BIRTH_TIME, UNSET_BIRTH_TIME);
        this.entityData.define(ANIMAL_SIZE, 0.0F);
        if (canLactate()) {
            this.entityData.define(BAG_SIZE, 0.0F);
            this.entityData.define(MILK_AMOUNT, 0);
        }
        this.entityData.define(HAS_COLLAR, false);
        this.entityData.define(RESET_TEXTURE, false);
        this.entityData.define(VARIATION_SEED, 0);
        this.entityData.define(LEGACY_VARIATION_UUID, "");
        this.entityData.define(SEX, SEX_UNSET);
        this.entityData.define(ENVIRONMENT_TEXTURE, "");
    }

    @Override
    protected void registerGoals() { }

    protected void setMateName(String mateName) {
        if (mateName!=null && !mateName.equals("")) {
            this.mateName = mateName;
        } else {
            this.mateName = "???";
        }
    }

    public void setSireName(String sireName) {
        if (sireName!=null && !sireName.equals("")) {
            this.sireName = sireName;
        } else {
            this.sireName = "???";
        }
    }

    public void setDamName(String damName) {
        if (damName!=null && !damName.equals("")) {
            this.damName = damName;
        } else {
            this.damName = "???";
        }
    }

    protected void setBreed(String breed) {
        this.breed = breed;
    }

    /*
    Animal expected abstracts and overrides
    */

    //returns the species name in the selected language
    protected abstract String getSpecies();

    //returns the age an animal becomes an adult
    protected abstract long getAdultAge();

    //returns the age when the animal finishes growing
    protected long getFullSizeAge() {
        return getAdultAge();
    }

    //returns if the animal is still growing
    public boolean isGrowing() {
        return this.getEnhancedAnimalAge() < this.getFullSizeAge();
    }

    //returns how grown the animal is
    public float growthAmount() {
        long age = Math.max(this.getEnhancedAnimalAge(), 0L);
        long fullSizeAge = this.getFullSizeAge();
        return age >= fullSizeAge ? 1.0F : age/(float)fullSizeAge;
    }

    //returns the config for the animals gestation or any overrides
    protected abstract int gestationConfig();

    //the amount hunger is incremented
    protected abstract void incrementHunger();

    //anything extra to run during not idling
    protected abstract void runExtraIdleTimeTick();

    //any lethal genes checks the animal has
    protected abstract void lethalGenes();

    //when the animal wakes up
    public boolean sleepingConditional() {
        return (!this.level.isDay() && this.awokenTimer == 0 && !this.sleeping);
    }

    //toggles the reloading
    protected void toggleReloadTexture() {
        this.entityData.set(RESET_TEXTURE, !this.getReloadTexture());
    }

    public boolean getReloadTexture() {
        return this.entityData.get(RESET_TEXTURE);
    }

    @OnlyIn(Dist.CLIENT)
    public abstract String getTexture();

    @OnlyIn(Dist.CLIENT)
    protected void reloadTextures() {
        this.texturesIndexes.clear();
        this.enhancedAnimalTextureGrouping = null;
        this.compiledTexture = null;
        this.setTexturePaths();
    }

    //for setting the textures
    @OnlyIn(Dist.CLIENT)
    protected abstract void setTexturePaths();

    //called during construction to set up the animal size
    public abstract void initilizeAnimalSize();

    //method to create a new child
    protected abstract EnhancedAnimalAbstract createEnhancedChild(Level world, EnhancedAnimalAbstract otherParent);

    //method to create and spawn the new child
    protected abstract void createAndSpawnEnhancedChild(Level world);

    //used to set if an animal runs the pregnancy code
    protected abstract boolean canBePregnant();

    //used to set if an animal can producte milk
    protected abstract boolean canLactate();


    //used to set if an animal can have a saddle
    public boolean canHaveSaddle() {
        return false;
    }

    //used to set if an animal can have a bridle
    public boolean canHaveBridle() {
        return false;
    }

    //used to set if an animal can have armour
    public boolean canHaveArmour() {
        return false;
    }

    //used to set if an animal can have a blanket
    public boolean canHaveBlanket() {
        return false;
    }

    //used to set if an animal can have a banner
    public boolean canHaveBanner() {
        return false;
    }

    //used to set if an animal can have a harness
    public boolean canHaveHarness() {
        return false;
    }

    //used to set if an animal can have a chest
    public boolean canHaveChest() {
        return false;
    }

    /*
    Getters and Setters for variables and datamanagers
    */

    protected abstract FoodSerialiser.AnimalFoodMap getAnimalFoodType();

    public void setBirthTime() {
        this.setBirthTime(this.level.getLevelData().getGameTime());
    }

    public void setBirthTime(Level world, long age) {
        this.setBirthTime(world.getLevelData().getGameTime() + age);
    }

    public void setBirthTime(long birthTime) {
        this.entityData.set(BIRTH_TIME, birthTime);
    }

    public long getBirthTime() {
        return this.entityData.get(BIRTH_TIME);
    }

    public static long parseBirthTime(String birthTime) {
        if (birthTime == null || birthTime.isEmpty()) {
            return UNSET_BIRTH_TIME;
        }
        try {
            long parsed = Long.parseLong(birthTime);
            return parsed == 0L ? UNSET_BIRTH_TIME : parsed;
        } catch (NumberFormatException e) {
            return UNSET_BIRTH_TIME;
        }
    }

    //clamped because minecraft...
    public static int clampToInt(long value) {
        return (int)Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }

    protected static boolean isChristmas() {
      LocalDate date = LocalDate.now();
      return date.getMonth() == Month.DECEMBER && date.getDayOfMonth() >= 24 && date.getDayOfMonth() <= 26;
    }


//    private void setParent(String motherUUID) {
//        if (this.isChild()) {
//            List<EnhancedAnimalAbstract> list = this.world.getEntitiesWithinAABB(this.getClass(), this.getBoundingBox().grow(8.0D, 4.0D, 8.0D));
//            EnhancedAnimalAbstract animalentity = null;
//            double d0 = Double.MAX_VALUE;
//
//            for (EnhancedAnimalAbstract animalentity1 : list) {
//                if (animalentity1.getUniqueID().equals(motherUUID)) {
//                    double d1 = this.getDistanceSq(animalentity1);
//                    if (!(d1 > d0)) {
//                        d0 = d1;
//                        animalentity = animalentity1;
//                    }
//                }
//            }
//
//            if (!(animalentity == null || d0 < 2.0D)) {
//                if (animalentity instanceof EnhancedAnimalAbstract) {
//                    this.parent = (EnhancedAnimalAbstract) animalentity;
//                }
//            }
//        }
//    }

    public EnhancedAnimalAbstract getMother() {
            List<? extends EnhancedAnimalAbstract> list = this.level.getEntitiesOfClass(this.getClass(), this.getBoundingBox().inflate(8.0D, 4.0D, 8.0D));
            EnhancedAnimalAbstract animalEntity = null;
            double d0 = Double.MAX_VALUE;

            for (EnhancedAnimalAbstract animalentity1 : list) {
                if (animalentity1.getUUID().toString().equals(motherUUID)) {
                    double d1 = this.distanceToSqr(animalentity1);
                    if (!(d1 > d0)) {
                        d0 = d1;
                        animalEntity = animalentity1;
                    }
                }
            }

            return animalEntity;
    }

    protected void setParent(String parentUUID) {
//        this.parent = parent;
        this.motherUUID = parentUUID;
    }

//    private EnhancedAnimalAbstract getParent() {
//        return this.parent;
//    }

    protected void setEntityStatus(String status) {
        this.entityData.set(ENTITY_STATUS, status);
    }

    public String getEntityStatus() {
        return this.entityData.get(ENTITY_STATUS);
    }

    public void setSleeping(Boolean sleeping) {
        this.sleeping = sleeping;
        this.entityData.set(SLEEPING, sleeping); }

    public Boolean isAnimalSleeping() {
        if (this.level.dimensionType().bedWorks()) {
            if (this.isInWaterRainOrBubble()) {
                return false;
            } else if (!(this.getLeashHolder() instanceof LeashFenceKnotEntity) && this.getLeashHolder() != null) {
                return false;
            } else {
                return this.entityData.get(SLEEPING);
            }
        }
        return false;
    }

    public void awaken() {
        this.awokenTimer = 200;
        setSleeping(false);
    }

    protected void setAnimalSize(float size) {
        this.entityData.set(ANIMAL_SIZE, size);
    }

    public float getAnimalSize() {
        return this.entityData.get(ANIMAL_SIZE);
    }

    public float getHunger(){
        return this.hunger;
    }

    public void decreaseHunger(float decrease) {
        if (this.hunger - decrease < 0) {
            this.hunger = 0;
        } else {
            this.hunger = this.hunger - decrease;
        }
    }

    protected float getHungerModifier() {
        return GeneticAnimalsConfig.COMMON.hungerScaling.get().hungerScalingValue;
    }

    public boolean isRainingInLevel() {
        return this.getLevel().getLevelData().isRaining();
    }

    public boolean isWet() {
        return this.wetness == WetnessEffect.WET;
    }

    public int getWetTicks() {
        return this.wetTicks;
    }

    public EnvironmentEffect getEnvironmentEffect() {
        return this.environmentEffect;
    }

    public boolean canHaveEnvironmentEffect(EnvironmentEffect effect) {
        return false;
    }

    protected String getEnvironmentEffectTexture(EnvironmentEffect effect) {
        return effect.texture;
    }

    public void setEnvironmentEffect(EnvironmentEffect effect) {
        setEnvironmentEffectTexture(effect, getEnvironmentEffectTexture(effect));
    }

    public void setEnvironmentEffect(EnvironmentEffect effect, BlockState standingOn) {
        setEnvironmentEffectTexture(effect, effect.getTexture(standingOn.getBlock()));
    }

    private void setEnvironmentEffectTexture(EnvironmentEffect effect, String texture) {
        if (effect == EnvironmentEffect.CLEAN || canHaveEnvironmentEffect(effect)) {
            this.environmentEffect = effect;
            this.entityData.set(ENVIRONMENT_TEXTURE, texture);
        }
    }

    public static boolean isMud(BlockState state) {
        if (state.is(ModTags.Blocks.MUDDY)) {
            if (state.is(Blocks.FARMLAND)) {
                return state.getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE;
            }
            return true;
        }
        return false;
    }

    private static boolean isDirt(BlockState state) {
        return state.is(ModTags.Blocks.DIRTY);
    }

    private boolean isInShallowWater() {
        BlockPos pos = this.blockPosition();
        return this.level.getFluidState(pos).is(FluidTags.WATER) && !this.level.getFluidState(pos.below()).is(FluidTags.WATER) && !this.level.getFluidState(pos.above(2)).is(FluidTags.WATER);
    }

    private boolean isSnowingOn() {
        if (!this.level.isRaining()) {
            return false;
        }
        BlockPos pos = this.blockPosition();
        if (!this.level.canSeeSky(pos)) {
            return false;
        }
        Biome biome = this.level.getBiome(pos).value();
        return biome.getPrecipitation() == Biome.Precipitation.SNOW && biome.coldEnoughToSnow(pos);
    }

    public void growMoss() {
        if (isInShallowWater()) {
            setEnvironmentEffect(EnvironmentEffect.MOSSY);
        }
    }

    public void dryMud() {
        if (getEnvironmentEffect() == EnvironmentEffect.MUDDY) {
            setEnvironmentEffect(EnvironmentEffect.DRIED_MUD);
        }
    }

    protected void updateEnvironmentTexture() {
        String texture = this.entityData.get(ENVIRONMENT_TEXTURE);
        if (texture.isEmpty()) {
            this.environmentTexture = null;
            this.enhancedAnimalEnvironmentGrouping = null;
            this.enhancedAnimalEnvironmentClippedGrouping = null;
        } else {
            this.environmentTexture = texture;
            this.enhancedAnimalEnvironmentClippedGrouping = new TextureGrouping(TexturingType.MERGE_GROUP);
            this.enhancedAnimalEnvironmentClippedGrouping.addTextureLayers(optionalLayer(clippedTexturePath(texture)));
            this.enhancedAnimalEnvironmentGrouping = new TextureGrouping(TexturingType.MERGE_GROUP);
            this.enhancedAnimalEnvironmentGrouping.addTextureLayers(optionalLayer(texture));
        }
        this.compiledEquipmentTexture = null;
    }

    private static TextureLayer optionalLayer(String texture) {
        TextureLayer layer = new TextureLayer(texture);
        layer.setOptional(true);
        return layer;
    }

    private static String clippedTexturePath(String texture) {
        int extension = texture.lastIndexOf('.');
        return extension < 0 ? texture + CLIPPED_TEXTURE_SUFFIX : texture.substring(0, extension) + CLIPPED_TEXTURE_SUFFIX + texture.substring(extension);
    }

    public AIStatus getAIStatus() {
        return this.currentAIStatus;
    }

    public void setAIStatus(AIStatus aiStatus) {
        this.currentAIStatus = aiStatus;
    }

    public void createNewHungerLimit() {
        this.hungerLimit = this.getHungerLimit() + ThreadLocalRandom.current().nextInt(1000);
    }

    public int getHungerLimit() {
        return 2000;
    }

    public boolean isTame() {
        return this.entityData.get(TAMED);
    }

    public void setTame(boolean tame) {
        this.entityData.set(TAMED, tame);
    }

    public int getAge() {
        if (getEnhancedAnimalAge() < getAdultAge()) {
            return -1;
        } else return 0;
    }

    //overloaded version of getAge
    public long getEnhancedAnimalAge() {
        long gameTime = this.level.getLevelData().getGameTime();
        long birthTime = getBirthTime();
        if (birthTime != UNSET_BIRTH_TIME) {
            return gameTime - birthTime;
        }
        //an animal with no birth time is assumed to be a fresh adult
        if (this.level instanceof ServerLevel) {
            setBirthTime(gameTime - this.getAdultAge());
        }
        return this.getAdultAge();
    }

    protected void setBagSize(float size) { this.entityData.set(BAG_SIZE, size); }

    public float getBagSize() {
        return this.entityData.get(BAG_SIZE);
    }

    protected void setMilkAmount(Integer milkAmount) {
        this.entityData.set(MILK_AMOUNT, milkAmount);
    }

    public Integer getMilkAmount() { return this.entityData.get(MILK_AMOUNT); }

    public int decreaseMilk(int decrease) {
        int milk = getMilkAmount();
        if (milk >= 1) {
            setMilkAmount(milk - decrease);
            return milk >= decrease ? 0 : decrease-milk;
        } else {
            this.playSound(Objects.requireNonNull(getHurtSound(DamageSource.GENERIC)), 1.0F, 1.0F);
            return -1;
        }
    }

    protected void setMaxBagSize(){ }

    public void setGenes(int[] sgenes, int[] agenes) {
        this.genetics.setGenes(sgenes, agenes);
    }

    public void setGenes(Genes genes) {
        this.genetics.setGenes(genes);
    }

    public Genes getGenes(){
        if (this.level instanceof ServerLevel) {
            return this.genetics;
        } else {
            return this.getClientSidedGenes();
        }
    }

    @OnlyIn(Dist.CLIENT)
    public Map<String, Vector3f> getModelRotationValues() {
        return this.modelRotationValues;
    }

    @OnlyIn(Dist.CLIENT)
    public boolean getBlink() {
        return this.blink == 0 || this.blink >= 6;
    }

    @OnlyIn(Dist.CLIENT)
    public float getEarTwitch() {
        int timer = this.earTwitchTicker;
        boolean left = true;
        if (timer < 0) {
            timer = -timer;
            left = false;
        }
        if (timer < 40) {
           if (timer > 30) {
               this.earTwitch--;
           } else if (timer > 20) {
               this.earTwitch++;
           } else if (timer > 10) {
               this.earTwitch--;
           } else {
               this.earTwitch++;
           }
        }

        if (left) {
            return ((this.earTwitch*0.15F) + 10);
        } else {
            return ((this.earTwitch*0.15F) - 10);
        }

    }

    public boolean hasCollar() {
        return this.entityData.get(HAS_COLLAR);
    }

    public void setCollar(boolean collared) {
        this.entityData.set(HAS_COLLAR, collared);
        List<String> previousCollarTextures = this.equipmentTextures.get(Equipment.COLLAR);
        List<String> newCollarTextures = getCollarTextures();

        if(collared) {
            if(previousCollarTextures == null || !previousCollarTextures.containsAll(newCollarTextures)){
                this.equipmentTextures.put(Equipment.COLLAR, newCollarTextures);
                TextureGrouping collarGroup = new TextureGrouping(TexturingType.MERGE_GROUP);
                for(int i = 0; i < newCollarTextures.size(); ++i) {
                    if (i == 0) {
                        collarGroup.addTextureLayers(new TextureLayer(TexturingType.APPLY_COLLAR_COLOUR, newCollarTextures.get(0)));
                    } else {
                        collarGroup.addTextureLayers(new TextureLayer(newCollarTextures.get(i)));
                    }
                }


                this.enhancedAnimalEquipmentGrouping.put(Equipment.COLLAR, collarGroup);
            }
        } else {
            if(previousCollarTextures != null){
                this.equipmentTextures.remove(Equipment.COLLAR);
                this.enhancedAnimalEquipmentGrouping.remove(Equipment.COLLAR);
            }
        }
        this.compiledEquipmentTexture = null; //reset compiled string
    }
    //used to set if an animal is wearing bells

    protected boolean getBells() {
        return this.bells;
    }


    /*
    General Info
    */

    public boolean getOrSetIsFemale() {
        byte sex = this.entityData.get(SEX);
        if (sex == SEX_UNSET) {
            boolean isFemale = getVariation().hex(VariationKeys.SEX) < 8;
            if (!this.level.isClientSide) {
                setIsFemale(isFemale);
            }
            return isFemale;
        }
        return sex == SEX_FEMALE;
    }

    public void setIsFemale(boolean isFemale) {
        this.entityData.set(SEX, isFemale ? SEX_FEMALE : SEX_MALE);
    }

    protected void setIsFemale(CompoundTag compound) {
        if (compound.contains("IsFemale")) {
            setIsFemale(compound.getBoolean("IsFemale"));
        } else {
            //saves from before sex was stored used the first uuid character
            setIsFemale(getStringUUID().toCharArray()[0] - 48 < 8);
        }
    }

    /**
     * The "sex" variation value, 0-7 for females and 8-15 for males; for features that were
     * tied to the old sex uuid character. Agrees with {@link #getOrSetIsFemale()}, except on
     * legacy animals where it is the old uuid character as it always was.
     */
    public int getSexVariation() {
        Variation variation = getVariation();
        if (variation.isLegacy()) {
            //exactly the old character, even where it disagrees with the stored sex
            return variation.hex(VariationKeys.SEX);
        }
        int value = variation.get(VariationKeys.SEX, 8);
        return getOrSetIsFemale() ? value : value + 8;
    }

    /*
    Variation
    */

    /** Per-animal randomness for patterns and shapes; see {@link Variation}. */
    public Variation getVariation() {
        return new Variation(getVariationSeed(), this.entityData.get(LEGACY_VARIATION_UUID));
    }

    public int getVariationSeed() {
        int seed = this.entityData.get(VARIATION_SEED);
        return seed != 0 ? seed : Variation.seedFrom(this.getUUID());
    }

    public void setVariationSeed(int seed) {
        this.entityData.set(VARIATION_SEED, seed);
    }

    /** Makes this animal look the same as {@code other}, e.g. when a mooshroom is sheared into a cow. */
    public void copyVariationFrom(EnhancedAnimalAbstract other) {
        this.setVariationSeed(other.getVariationSeed());
        this.entityData.set(LEGACY_VARIATION_UUID, other.entityData.get(LEGACY_VARIATION_UUID));
        this.setIsFemale(other.getOrSetIsFemale());
    }

    protected void readVariation(CompoundTag compound) {
        if (compound.contains("VariationSeed")) {
            this.setVariationSeed(compound.getInt("VariationSeed"));
            this.entityData.set(LEGACY_VARIATION_UUID, compound.getString("LegacyVariationUUID"));
        } else if (compound.contains("Genetics") || compound.contains("Genes")) {
            //saved before variation seeds were added: old features keep reading the old uuid
            this.entityData.set(LEGACY_VARIATION_UUID, getLegacyVariationUUID(compound));
            this.setVariationSeed(Variation.seedFrom(this.getUUID()));
        }
        //otherwise this is a new animal built from a tag (/summon, spawners), so it keeps the
        //seed it already takes from its uuid
    }

    protected void writeVariation(CompoundTag compound) {
        compound.putInt("VariationSeed", this.getVariationSeed());
        String legacyUUID = this.entityData.get(LEGACY_VARIATION_UUID);
        if (!legacyUUID.isEmpty()) {
            compound.putString("LegacyVariationUUID", legacyUUID);
        }
    }

    /** The uuid string this animal's patterns were read from before variation seeds were saved. */
    protected String getLegacyVariationUUID(CompoundTag compound) {
        return this.getStringUUID();
    }

    /*
    On Load / Unload
    */

    public void checkActionsForPassageOfTime(long loadTime) {}

    public void setUnloadTime(long unloadTime) {
        this.unloadTime = unloadTime;
    }

    /*
    Tick
    */

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide) {
            for(int invSlot = 0; invSlot < 7; invSlot++) {
                ItemStack inventoryItemStack = this.animalInventory.getItem(invSlot);
                ItemStack equipmentItemStack = equipmentArray.get(invSlot);

                if (!ItemStack.matches(inventoryItemStack, equipmentItemStack)) {
                    if (!inventoryItemStack.equals(equipmentItemStack, true)) {
                        EAEquipmentPacket equipmentPacket = new EAEquipmentPacket(this.getId(), invSlot, inventoryItemStack);
                        EnhancedAnimals.channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> this), equipmentPacket);
                    }
                    this.equipmentArray.set(invSlot, inventoryItemStack.copy());
                }
            }
        }
    }

    @Override
    protected void tickLeash() {
        if (this.leashNBTTag != null) {
            super.tickLeash();
            this.leashNBTTag = null;
        }

        if (this.getLeashHolder() != null) {
            if (!this.isAlive() || !this.getLeashHolder().isAlive()) {
                this.dropLeash(true, true);
            }
        }

        Entity entity = this.getLeashHolder();
        if (entity != null && entity.level == this.level) {
            this.restrictTo(new BlockPos(entity.blockPosition()), 5);
            float distanceToEntity = this.distanceTo(entity);

            this.onLeashDistance(distanceToEntity);
            if (distanceToEntity > 10.0F) {
                this.dropLeash(true, true);
                this.goalSelector.disableControlFlag(Goal.Flag.MOVE);
            } else if (distanceToEntity > 6.0F) {
                double deltaX = (entity.getX() - this.getX()) / (double)distanceToEntity;
                double deltaY = (entity.getY() - this.getY()) / (double)distanceToEntity;
                double deltaZ = (entity.getZ() - this.getZ()) / (double)distanceToEntity;
                this.setDeltaMovement(this.getDeltaMovement().add(Math.copySign(deltaX * deltaX * 0.4D, deltaX), Math.copySign(deltaY * deltaY * 0.4D, deltaY), Math.copySign(deltaZ * deltaZ * 0.4D, deltaZ)));
            } else if (!ableToMoveWhileLeashed()) {
                this.goalSelector.enableControlFlag(Goal.Flag.MOVE);
                Vec3 direction = entity.position().subtract(this.position()).normalize().scale((double)Math.max(distanceToEntity - 2.0F, 0.0F));
                this.getNavigation().moveTo(this.getX() + direction.x, this.getY() + direction.y, this.getZ() + direction.z, this.followLeashSpeed());
            }
        }
    }

    @Nullable
    public Entity getLeashHolder() {
        if (!this.isInPhotoMode) {
            return super.getLeashHolder();
        }
        return null;
    }

    protected boolean ableToMoveWhileLeashed() {
        return !(this.getLeashHolder() instanceof LivingEntity);
    }

    /*
    Living Tick
    */

    @Override
    public void aiStep() {
        super.aiStep();

        if (invulnerable > 0) {
            invulnerable--;
        }

        if (suffocationTimer > 0 && !this.isInWall()) {
            suffocationTimer = 0;
        }

        if (!scheduledToRun.isEmpty()) {
            scheduledToRun.values().forEach(scheduledFunction -> {
                scheduledFunction.tick();
                if (scheduledFunction.getTicksToWait() <= 0) {
                    scheduledFunction.runFunction(this);
                    scheduledFunction.runRepeatCondition(this);
                }
            });
            scheduledToRun.values().removeIf(scheduledFunction -> scheduledFunction.getTicksToWait() <= 0);
        }

        //run client-sided tick stuff
        if (this.level.isClientSide) {
            runLivingTickClient();

//            if (this.serializeNBT().contains("OpenEnhancedAnimalRidenGUI")) {
//                if (this.isBeingRidden()) {
//                    if (this.getRidingEntity() instanceof PlayerEntity) {
//                        this.openGUI((PlayerEntity)this.getRidingEntity());
//                        this.removeTag("OpenEnhancedAnimalRidenGUI");
//                    }
//                }
//            }
        } else {
//            //run server-sided tick stuff
//            if (this.serializeNBT().contains("OpenEnhancedAnimalRidenGUI")) {
//                if (this.isBeingRidden()) {
//                    if (this.getRidingEntity() instanceof PlayerEntity) {
//                        this.openGUI((PlayerEntity)this.getRidingEntity());
//                        this.removeTag("OpenEnhancedAnimalRidenGUI");
//                    }
//                }
//            }

            if (sleepingConditional()) {
                setSleeping(true);
                this.healTicks = 0;
            } else if (awokenTimer > 0) {
                this.awokenTimer--;
            } else if (this.level.isDay() && this.sleeping) {
                setSleeping(false);
            }

            //not outside AI processing distance
            if (this.getNoActionTime() < 100) {
                if (this.hunger <= 72000) {
                    if (this.sleeping) {
                        if ((this.hunger <= (gestationConfig()/2))) {
                            incrementHunger();
                        }
                        this.healTicks++;
                        if (this.healTicks > 100 && hunger < 6000 && this.getMaxHealth() > this.getHealth()) {
                            this.heal(2.0F);
                            this.hunger = this.hunger + 1000;
                            this.healTicks = 0;
                        }
                    } else {
                        incrementHunger();
                    }
                }
                runExtraIdleTimeTick();
            }

            if ((this.tickCount + this.getId()) % ENVIRONMENT_CHECK_INTERVAL == 0) {
                runEnvironmentTick();
            }

            runPregnancyTick();

            lethalGenes();
        }
    }

    protected void runLivingTickClient() {
        this.animalEatingTimer = Math.max(0, this.animalEatingTimer - 1);

        boolean asleep = isAnimalSleeping();
        //blinking animation timer
        if (asleep) {
            this.blink = 1;
        } else {
            if (this.blink == 0) {
                this.blink = random.nextInt(400);
            } else {
                this.blink--;
            }
        }

        //ear twitch timer
        if (this.earTwitchTicker == 0) {
            if (asleep) {
                this.earTwitchTicker = random.nextInt(2400);
            } else {
                this.earTwitchTicker = random.nextInt(1200);
            }
            if (random.nextBoolean()) {
                this.earTwitchTicker = -this.earTwitchTicker;
            }
        } else if (this.earTwitchTicker > 0) {
            this.earTwitchTicker--;
        } else {
            this.earTwitchTicker++;
        }

        this.wetness = this.isInWaterRainOrBubble() ? WetnessEffect.WET : WetnessEffect.DRY;

        if (this.wetness == WetnessEffect.WET) {
            this.wetTicks = SOAKED_WET_TICKS + DRYING_WET_TICKS;
        } else if (this.wetTicks > 0) {
            this.wetTicks--;
        }

        if (this.wetTicks > 0) {
            int dripChance = this.wetTicks > DRYING_WET_TICKS ? WET_DRIP_CHANCE : WET_DRIP_CHANCE * DRYING_DRIP_CHANCE_MULTIPLIER;
            if (this.random.nextInt(dripChance) == 0 && !this.isUnderWater()) {
                spawnDripParticle();
            }
        }

        if (this.washTicks > 0) {
            this.washTicks--;
            spawnWashParticles();
        }
    }

    private void spawnWashParticles() {
        float width = this.getBbWidth();
        float height = this.getBbHeight();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float sin = Mth.sin(yaw);
        float cos = Mth.cos(yaw);
        int count = Mth.ceil(width * height * WASH_DRIP_DENSITY);

        for (int i = 0; i < count; i++) {
            boolean overBack = this.random.nextInt(3) == 0;
            double along = (this.random.nextDouble() - 0.5D) * width * 1.5D;
            double across = overBack ? (this.random.nextDouble() - 0.5D) * width : (this.random.nextBoolean() ? 0.5D : -0.5D) * width * (0.9D + this.random.nextDouble() * 0.2D);
            double up = height * (overBack ? 1.0D + this.random.nextDouble() * 0.3D : 0.7D + this.random.nextDouble() * 0.3D);
            this.level.addParticle(ModParticles.WATER_DRIP.get(),
                    this.getX() + across * cos - along * sin,
                    this.getY() + up,
                    this.getZ() + across * sin + along * cos,
                    0.0D, 0.0D, 0.0D);
        }
    }

    private void spawnDripParticle() {
        float width = this.getBbWidth();
        this.level.addParticle(ModParticles.WATER_DRIP.get(),
                this.getX() + (this.random.nextDouble() - 0.5D) * width,
                this.getY() + this.random.nextDouble() * this.getBbHeight(),
                this.getZ() + (this.random.nextDouble() - 0.5D) * width,
                0.0D, 0.0D, 0.0D);
    }

    protected void runEnvironmentTick() {
        boolean wet = this.isInWaterRainOrBubble();
        this.wetness = wet ? WetnessEffect.WET : WetnessEffect.DRY;

        EnvironmentEffect current = getEnvironmentEffect();

        if (wet) {
            if (current != EnvironmentEffect.CLEAN && current != EnvironmentEffect.MOSSY) {
                setEnvironmentEffect(EnvironmentEffect.CLEAN);
            }
            if (current != EnvironmentEffect.MOSSY && canHaveEnvironmentEffect(EnvironmentEffect.MOSSY) && !this.scheduledToRun.containsKey(Schedules.GROW_MOSS_SCHEDULE.funcName) && isInShallowWater()) {
                this.scheduledToRun.put(Schedules.GROW_MOSS_SCHEDULE.funcName, Schedules.GROW_MOSS_SCHEDULE.function.apply(GROW_MOSS_TICKS));
            }
            return;
        }

        BlockState standingOn = this.level.getBlockState(this.getOnPos());

        if (isMud(standingOn)) {
            this.scheduledToRun.remove(Schedules.DRY_MUD_SCHEDULE.funcName);
            onMud(current, standingOn);
            return;
        }

        if (current == EnvironmentEffect.MUDDY) {
            if (!this.scheduledToRun.containsKey(Schedules.DRY_MUD_SCHEDULE.funcName)) {
                this.scheduledToRun.put(Schedules.DRY_MUD_SCHEDULE.funcName, Schedules.DRY_MUD_SCHEDULE.function.apply(DRY_MUD_TICKS));
            }
            return;
        }

        if (current != EnvironmentEffect.SNOWY && canHaveEnvironmentEffect(EnvironmentEffect.SNOWY) && isSnowingOn()) {
            setEnvironmentEffect(EnvironmentEffect.SNOWY);
            return;
        }

        if (isDirt(standingOn)) {
            rollDirtEffect(current, standingOn);
        }
    }

    protected void onMud(EnvironmentEffect current, BlockState standingOn) {
        setEnvironmentEffect(EnvironmentEffect.MUDDY);
    }

    protected void rollDirtEffect(EnvironmentEffect current, BlockState standingOn) {
        if (current != EnvironmentEffect.CLEAN && current != EnvironmentEffect.DUSTY) {
            return;
        }
        if (this.random.nextInt(DIRTY_CHANCE) == 0) {
            setEnvironmentEffect(EnvironmentEffect.DIRTY, standingOn);
        } else if (current == EnvironmentEffect.CLEAN && this.random.nextInt(DUSTY_CHANCE) == 0) {
            setEnvironmentEffect(EnvironmentEffect.DUSTY, standingOn);
        }
    }

    protected void runPregnancyTick() {
        if(this.pregnant) {
            this.gestationTimer++;
            int days = gestationConfig();
            if (this.gestationTimer > days + 1200) {
                this.setAge(600);
            }
            if (days/2 < this.gestationTimer) {
                setEntityStatus(EntityState.PREGNANT.toString());
            }
//            if (this.hunger > getPregnancyHungerLimit() && days !=0) {
//                this.pregnant = false;
//                this.gestationTimer = 0;
//                setEntityStatus(EntityState.ADULT.toString());
//            }
            if (this.gestationTimer >= days) {
                this.pregnant = false;
                this.gestationTimer = 0;
                setEntityStatus(EntityState.MOTHER.toString());

                if (canLactate()) {
                    initialMilk();
                }

                int numberOfChildren = getNumberOfChildren();

                for (int i = 0; i < numberOfChildren; i++) {
//                    mixMateMitosisGenes();
//                    mixMitosisGenes();
                    createAndSpawnEnhancedChild(this.level);
                }
                resetMateName();
                this.mateName = "???"; //reset the mate name
                this.setBreeder(null);

                if (this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                    int i = 1;
                    while (i > 0) {
                        int j = ExperienceOrb.getExperienceValue(i);
                        i -= j;
                        this.level.addFreshEntity(new ExperienceOrb(this.level, this.getX(), this.getY(), this.getZ(), j));
                    }
                }
            }
        }
    }

    protected void resetMateName() {
        this.mateName = "???"; //reset the mate name
    }

    protected float getPregnancyHungerLimit() {
        return 12000F;
    }

    protected void initialMilk() {
        lactationTimer = -48000;
        setMilkAmount(4);

        float milkBagSize = 4 / (6*this.maxBagSize);

        this.setBagSize((milkBagSize*(this.maxBagSize/3.0F))+(this.maxBagSize*2.0F/3.0F));
    }

    protected int getNumberOfChildren() {
        return 1;
    }

    public boolean isPlantEaten() {
        return this.eatingTicks == 0;
    }

    /*
    Animal interaction from player and other entities
    */

    @Override
    public InteractionResult mobInteract(Player entityPlayer, InteractionHand hand) {
        ItemStack itemStack = entityPlayer.getItemInHand(hand);
        Item item = itemStack.getItem();
        if (entityPlayer.isSecondaryUseActive()) {
            this.openGUI(entityPlayer);
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }

        if (!this.level.isClientSide && !hand.equals(InteractionHand.OFF_HAND)) {
            boolean isChild = this.isBaby();
            if (item instanceof DebugGenesBook) {
                Minecraft.getInstance().keyboardHandler.setClipboard(this.entityData.get(SHARED_GENES));
            } else if (!isChild && isBreedingItem(itemStack)) {
                if (this.hunger >= 4000 || (!this.pregnant && this.canFallInLove())) {
                    decreaseHunger(getHungerRestored(itemStack));
                    this.usePlayerItem(entityPlayer, hand, itemStack);
                    if (!this.pregnant && this.canFallInLove()) {
                        this.setInLove(entityPlayer);
                    }
                    return InteractionResult.SUCCESS;
                } else {
                    return InteractionResult.PASS;
                }
            } else if (isChild && (isBreedingItem(itemStack)) || (this.bottleFeedable && MILK_ITEMS.test(itemStack))) {
                if (this.hunger >= 4000 || GeneticAnimalsConfig.COMMON.feedGrowth.get()) {
                    boolean isHungry = this.hunger >= 4000;
                    if (GeneticAnimalsConfig.COMMON.feedGrowth.get()) {
                        this.ageUp((int) ((-this.getEnhancedAnimalAge() / 20) * 0.1F), true);
                    }
                    if (MILK_ITEMS.test(itemStack)) {
                        if (item == ModItems.HALF_MILK_BOTTLE.get()) {
                            if (isHungry) {
                                decreaseHunger(6000);
                            }
                            swapItemStack(entityPlayer, hand, itemStack, Items.GLASS_BOTTLE);
                        } else if (item == ModItems.MILK_BOTTLE.get() ) {
                            if (hunger >= 12000) {
                                decreaseHunger(12000);
                                swapItemStack(entityPlayer, hand, itemStack, Items.GLASS_BOTTLE);
                            } else {
                                if (isHungry) {
                                    decreaseHunger(6000);
                                }
                                swapItemStack(entityPlayer, hand, itemStack, ModItems.HALF_MILK_BOTTLE.get());
                            }
                        }
                    } else {
                        if (isHungry) {
                            decreaseHunger(getHungerRestored(itemStack));
                        }
                        shrinkItemStack(entityPlayer, itemStack);
                    }
                    return InteractionResult.SUCCESS;
                } else {
                    return InteractionResult.PASS;
                }
            } else if (isFoodItem(itemStack)) {
                if (hunger >= 4000) {
                    decreaseHunger(getHungerRestored(itemStack));
                    shrinkItemStack(entityPlayer, itemStack);
                    return InteractionResult.SUCCESS;
                } else {
                    return InteractionResult.PASS;
                }
            }

        }

        if (itemStack.is(Items.WATER_BUCKET) && !hand.equals(InteractionHand.OFF_HAND)) {
            if (!this.level.isClientSide) {
                if (!entityPlayer.getAbilities().instabuild) {
                    entityPlayer.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                setEnvironmentEffect(EnvironmentEffect.CLEAN);
                this.level.broadcastEntityEvent(this, WASHED_EVENT);
            } else {
                this.wetness = WetnessEffect.WET;
                this.wetTicks = SOAKED_WET_TICKS + DRYING_WET_TICKS;
            }

            return InteractionResult.SUCCESS;
        }

        if (this.level.isClientSide) {
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }

    private void shrinkItemStack(Player entityPlayer, ItemStack itemStack) {
        if (!entityPlayer.getAbilities().instabuild) {
            itemStack.shrink(1);
        } else {
            if (itemStack.getCount() > 1) {
                itemStack.shrink(1);
            }
        }
    }

    private void swapItemStack(Player entityPlayer, InteractionHand hand, ItemStack itemStack, Item swapItem) {
        if (!entityPlayer.getAbilities().instabuild) {
            if (itemStack.isEmpty()) {
                entityPlayer.setItemInHand(hand, new ItemStack(swapItem));
            } else if (!entityPlayer.getInventory().add(new ItemStack(swapItem))) {
                entityPlayer.drop(new ItemStack(swapItem), false);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public Colouration getRgb() {
        for (int i = 1; i <= 6;i++) {
            Item item = this.getEnhancedInventory().getItem(i).getItem();
            if (item instanceof CustomizableAnimalEquipment) {
                setColourToSlot(item, i);
            }
        }

        return this.colouration;
    }

    protected void setColourToSlot(Item item, int i) {
        if (item instanceof CustomizableSaddleEnglish || item instanceof CustomizableSaddleWestern || item instanceof CustomizableSaddleVanilla) {
            this.colouration.setSaddleColour(Colouration.getEquipmentColor(this.getEnhancedInventory().getItem(i)));
        } else if (item instanceof CustomizableBridle) {
            this.colouration.setBridleColour(Colouration.getEquipmentColor(this.getEnhancedInventory().getItem(i)));
        } else if (item instanceof CustomizableCollar) {
            this.colouration.setCollarColour(Colouration.getEquipmentColor(this.getEnhancedInventory().getItem(i)));
        } else if (item instanceof CustomizableAnimalEquipment) {
            this.colouration.setHarnessColour(Colouration.getEquipmentColor(this.getEnhancedInventory().getItem(i)));
        }
    }

    /*
    NBT read/write
    */
    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);

        this.writeNBTGenes("Genetics", compound, this.genetics);
        this.writeNBTGenes("MateGenetics", compound, this.mateGenetics);

        compound.putBoolean("Unbreedable", this.unbreedable);

        compound.putFloat("Hunger", hunger);

        compound.putString("Status", getEntityStatus());

        compound.putLong("BirthTime", this.getBirthTime());

        compound.putString("MateName", this.mateName);
        if (this.breeder != null) {
            compound.putUUID("Breeder", this.breeder);
        }
        compound.putString("SireName", this.sireName);
        compound.putString("DamName", this.damName);

        compound.putBoolean("Tamed", this.isTame());

        compound.putString("MotherUUID", this.motherUUID);

        if (canBePregnant()) {
            compound.putBoolean("Pregnant", this.pregnant);
        }
        compound.putInt("Gestation", this.gestationTimer);

        if (canLactate()) {
            compound.putInt("Lactation", this.lactationTimer);
            compound.putInt("milk", getMilkAmount());
        }

        compound.putBoolean("Collared", this.hasCollar());

        if (this.environmentEffect != EnvironmentEffect.CLEAN) {
            compound.putString("EnvironmentEffect", this.environmentEffect.name());
            compound.putString("EnvironmentTexture", this.entityData.get(ENVIRONMENT_TEXTURE));
        }

        compound.putBoolean("IsFemale", this.getOrSetIsFemale());

        this.writeVariation(compound);

        if (this.unloadTime != null) {
            compound.putLong("UnloadTime", this.unloadTime);
        }

        writeInventory(compound);

        writeScheduling(compound);
    }

    protected void writeInventory(CompoundTag compound) {
        ListTag listnbt = new ListTag();

        if (!this.animalInventory.getItem(0).isEmpty()) {
            compound.put("Chest", this.animalInventory.getItem(0).save(new CompoundTag()));
        }

        if (!this.animalInventory.getItem(1).isEmpty()) {
            compound.put("Saddle", this.animalInventory.getItem(1).save(new CompoundTag()));
        }

        if (!this.animalInventory.getItem(2).isEmpty()) {
            compound.put("Armour", this.animalInventory.getItem(2).save(new CompoundTag()));
        }

        if (!this.animalInventory.getItem(3).isEmpty()) {
            compound.put("Bridle", this.animalInventory.getItem(3).save(new CompoundTag()));
        }

        if (!this.animalInventory.getItem(4).isEmpty()) {
            compound.put("Blanket", this.animalInventory.getItem(4).save(new CompoundTag()));
        }

        if (!this.animalInventory.getItem(5).isEmpty()) {
            compound.put("Harness", this.animalInventory.getItem(5).save(new CompoundTag()));
        }

        if (!this.animalInventory.getItem(6).isEmpty()) {
            compound.put("Banner", this.animalInventory.getItem(6).save(new CompoundTag()));
        }

        for(int i = 7; i < this.animalInventory.getContainerSize(); ++i) {
            ItemStack itemstack = this.animalInventory.getItem(i);
            if (!itemstack.isEmpty()) {
                CompoundTag compoundnbt = new CompoundTag();
                compoundnbt.putByte("Slot", (byte)i);
                itemstack.save(compoundnbt);
                listnbt.add(compoundnbt);
            }
        }

        compound.put("Items", listnbt);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);

        this.readNBTGenes(compound, "Genetics", this.genetics);
        this.readNBTGenes(compound, "MateGenetics", this.mateGenetics);

        this.unbreedable = compound.getBoolean("Unbreedable");

        this.hunger = compound.getFloat("Hunger");

        this.setEntityStatus(compound.getString("Status"));

        this.setBirthTime(readBirthTime(compound));

        this.setTame(compound.getBoolean("Tamed"));

        this.motherUUID = compound.getString("MotherUUID");

//        this.setParent(this.motherUUID);

        if (canBePregnant()) {
            this.pregnant = compound.getBoolean("Pregnant");
        }
        this.gestationTimer = compound.getInt("Gestation");

        this.setBreed(compound.getString("breed"));

        //from MobEntity parent
        if (compound.contains("Leash", 10)) {
            this.leashNBTTag = compound.getCompound("Leash");
        }

        if (this.level instanceof ServerLevel) {
            geneFixer();
        }

        this.readVariation(compound);
        this.setIsFemale(compound);

        setSharedGenes(this.genetics);
        initilizeAnimalSize();

        resetGrowingAgeToAge();

        if (canLactate()) {
            this.lactationTimer = compound.getInt("Lactation");
            this.setMilkAmount(compound.getInt("milk"));
            this.setMaxBagSize();
        }

        this.setCollar(compound.getBoolean("Collared"));

        if (compound.contains("EnvironmentEffect")) {
            setEnvironmentEffectTexture(EnvironmentEffect.valueOf(compound.getString("EnvironmentEffect")), compound.getString("EnvironmentTexture"));
        }

        this.setMateName(compound.getString("MateName"));
        this.breeder = compound.hasUUID("Breeder") ? compound.getUUID("Breeder") : null;
        this.setSireName(compound.getString("SireName"));
        this.setDamName(compound.getString("DamName"));

        this.toggleReloadTexture();

        this.unloadTime = compound.getLong("UnloadTime");

        readInventory(compound);

        readScheduling(compound);
    }

    //worlds saved before birth times became longs stored them as a string
    private long readBirthTime(CompoundTag compound) {
        if (compound.contains("BirthTime", 4)) {
            return compound.getLong("BirthTime");
        } else if (compound.contains("BirthTime", 8)) {
            return parseBirthTime(compound.getString("BirthTime"));
        }
        return UNSET_BIRTH_TIME;
    }

    protected void resetGrowingAgeToAge() {
        long resetAge = this.getEnhancedAnimalAge() - this.getAdultAge();
        super.setAge(resetAge >= 0L ? 0 : clampToInt(resetAge));
    }

    private void readInventory(CompoundTag compound) {
        this.initInventory();

        if (compound.contains("Chest", 10)) {
            ItemStack itemstack = ItemStack.of(compound.getCompound("Chest"));
            this.animalInventory.setItem(0, itemstack);
        }

        if (compound.contains("Saddle", 10)) {
            ItemStack itemstack = ItemStack.of(compound.getCompound("Saddle"));
            this.animalInventory.setItem(1, itemstack);
        }

        if (compound.contains("Armour", 10)) {
            ItemStack itemstack = ItemStack.of(compound.getCompound("Armour"));
            this.animalInventory.setItem(2, itemstack);
        }

        if (compound.contains("Bridle", 10)) {
            ItemStack itemstack = ItemStack.of(compound.getCompound("Bridle"));
            this.animalInventory.setItem(3, itemstack);
        }

        if (compound.contains("Blanket", 10)) {
            ItemStack itemstack = ItemStack.of(compound.getCompound("Blanket"));
            this.animalInventory.setItem(4, itemstack);
        }

        if (compound.contains("Harness", 10)) {
            ItemStack itemstack = ItemStack.of(compound.getCompound("Harness"));
            this.animalInventory.setItem(5, itemstack);
        }

        if (compound.contains("Banner", 10)) {
            ItemStack itemstack = ItemStack.of(compound.getCompound("Banner"));
            this.animalInventory.setItem(6, itemstack);
        }

        ListTag listnbt = compound.getList("Items", 10);

        for(int i = 0; i < listnbt.size(); ++i) {
            CompoundTag compoundnbt = listnbt.getCompound(i);
            int j = compoundnbt.getByte("Slot") & 255;
            if (j >= 0 && j < this.animalInventory.getContainerSize()) {
                this.animalInventory.setItem(j, ItemStack.of(compoundnbt));
            }
        }

        this.updateInventorySlots();
    }

    private void writeScheduling(CompoundTag compound) {
        if (!this.scheduledToRun.isEmpty()) {
            CompoundTag schedulesTag = new CompoundTag();

            this.scheduledToRun.keySet().forEach(schedule -> schedulesTag.putIntArray(schedule, this.scheduledToRun.get(schedule).getTickState()));

            compound.put("Schedules", schedulesTag);
        }
    }

    private void readScheduling(CompoundTag compound) {
        if (compound.contains("Schedules")) {
            CompoundTag schedules = compound.getCompound("Schedules");

            schedules.getAllKeys().forEach(scheduleTag -> {
                int[] tickStates = schedules.getIntArray(scheduleTag);
                AnimalScheduledFunction scheduleFunction = Schedules.getScheduledFunction(scheduleTag, tickStates[0]);
                if (tickStates.length > 1) {
                    scheduleFunction.setInitialTicks(tickStates[1]);
                }
                this.scheduledToRun.put(scheduleTag, scheduleFunction);
            });
        }
    }

    protected void writeNBTGenes(String name, CompoundTag compound, Genes genetics) {
        CompoundTag nbttagcompound = new CompoundTag();
        nbttagcompound.putIntArray("SGenes", genetics.getSexlinkedGenes());
        nbttagcompound.putIntArray("AGenes", genetics.getAutosomalGenes());
        compound.put(name, nbttagcompound);
    }

    protected void readNBTGenes(CompoundTag compoundNBT, String key, Genes genetics) {
        if (compoundNBT.contains(key)) {
            CompoundTag nbtGenetics = compoundNBT.getCompound(key);
            genetics.setGenes(nbtGenetics.getIntArray("SGenes"), nbtGenetics.getIntArray("AGenes"));
        } else {
            readLegacyGenes(compoundNBT.getList(key.equals("Genetics") ? "Genes" : "FatherGenes", 10), genetics);
        }
    }

    protected void readLegacyGenes(ListTag geneList, Genes genetics) {
        if (geneList.getCompound(0).contains("Sgene")) {
            int sexlinkedlength = genetics.getNumberOfSexlinkedGenes();
            for (int i = 0; i < sexlinkedlength; i++) {
                genetics.setSexlinkedGene(i, geneList.getCompound(i).getInt("Sgene"));
            }

            int length = genetics.getNumberOfAutosomalGenes();
            for (int i = 0; i < length; i++) {
                genetics.setAutosomalGene(i, geneList.getCompound(i+sexlinkedlength).getInt("Agene"));
            }
        } else {
            int length = genetics.getNumberOfSexlinkedGenes();
            for (int i = 0; i < length; i++) {
                genetics.setSexlinkedGene(i, 1);
            }

            for (int i = 0; i < geneList.size(); ++i) {
                genetics.setAutosomalGene(i, geneList.getCompound(i).getInt("Gene"));
            }
        }
    }

    /*
    Entity Creation
    */

    protected void defaultCreateAndSpawn(EnhancedAnimalAbstract enhancedAnimalChild, Level inWorld, Genes babyGenes, long childAge) {
        enhancedAnimalChild.setGenes(babyGenes);
        enhancedAnimalChild.setSharedGenes(babyGenes);
        enhancedAnimalChild.initilizeAnimalSize();
        enhancedAnimalChild.setAge(clampToInt(childAge));
        enhancedAnimalChild.setBirthTime(inWorld.getGameTime());
        enhancedAnimalChild.setEntityStatus(EntityState.CHILD_STAGE_ONE.toString());
        enhancedAnimalChild.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        enhancedAnimalChild.setParent(this.getUUID().toString());
        enhancedAnimalChild.setSireName(this.mateName);
        String name = "???";
        if (this.getCustomName()!=null) {
            name = this.getCustomName().getString();
        }
        enhancedAnimalChild.setDamName(name);
        ModCriteriaTriggers.ANIMAL_BORN.triggerBorn(enhancedAnimalChild, this, this.createParentage());
    }

    @Override
    public boolean canBreed() {
        if (this.getEnhancedAnimalAge() < this.getAdultAge() || this.unbreedable) {
            return false;
        }
        return true;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
        if (this == ageable) {
            return createEnhancedChild(serverWorld, (EnhancedAnimalAbstract) ageable);
        }

        if (this.getAdultAge() <= this.getEnhancedAnimalAge()) {
            if (GeneticAnimalsConfig.COMMON.omnigenders.get()) {
                if (this.pregnant) {
                    ((EnhancedAnimalAbstract)ageable).handlePartnerBreeding(this);
                } else {
                    this.handlePartnerBreeding(ageable);
                }
            } else if (this.getOrSetIsFemale()) {
                this.handlePartnerBreeding(ageable);
            } else {
                ((EnhancedAnimalAbstract)ageable).handlePartnerBreeding(this);
            }
            this.setAge(10);
            this.resetLove();
            ageable.setAge(10);
            ((EnhancedAnimalAbstract) ageable).resetLove();

            ServerPlayer entityplayermp = this.getLoveCause();
            if (entityplayermp == null && ((EnhancedAnimalAbstract) ageable).getLoveCause() != null) {
                entityplayermp = ((EnhancedAnimalAbstract) ageable).getLoveCause();
            }

            if (entityplayermp != null) {
                entityplayermp.awardStat(Stats.ANIMALS_BRED);
                CriteriaTriggers.BRED_ANIMALS.trigger(entityplayermp, this, ((EnhancedAnimalAbstract) ageable), (AgeableMob) null);
            }
        }

        return null;
    }

    @Nullable
    public UUID getBreeder() {
        return this.breeder;
    }

    public void setBreeder(@Nullable UUID breeder) {
        this.breeder = breeder;
    }

    protected void rememberBreeder(EnhancedAnimalAbstract partner) {
        ServerPlayer player = this.getLoveCause() != null ? this.getLoveCause() : partner.getLoveCause();
        this.setBreeder(player == null ? null : player.getUUID());
    }

    @Nullable
    protected Parentage createParentage() {
        if (this.breeder == null || this.mateGenetics == null) {
            return null;
        }
        return new Parentage(this.breeder, this.genetics, this.getOrSetIsFemale(), this.mateGenetics, Boolean.TRUE.equals(this.mateGender));
    }

    protected void handlePartnerBreeding(AgeableMob ageable) {
        this.rememberBreeder((EnhancedAnimalAbstract) ageable);
        this.pregnant = true;
        this.mateGenetics = ((EnhancedAnimalAbstract)ageable).getGenes();
        this.mateGender = ((EnhancedAnimalAbstract)ageable).getOrSetIsFemale();
        if (ageable.hasCustomName()) {
            this.setMateName(ageable.getCustomName().getString());
        }
    }

    /**
     * Returns true if the mob is currently able to mate with the specified mob.
     */
    @Override
    public boolean canMate(Animal otherAnimal) {
        if (otherAnimal == this) {
            return false;
        } else if (otherAnimal.getClass() != this.getClass()) {
            return false;
        } else {
            if (GeneticAnimalsConfig.COMMON.omnigenders.get() || (this.getOrSetIsFemale() ^ ((EnhancedAnimalAbstract)otherAnimal).getOrSetIsFemale())) {
                return this.isInLove() && otherAnimal.isInLove();
            }
            return false;
        }
    }

    /*
    Inventory
    */

    public SimpleContainer getEnhancedInventory() {
        return this.animalInventory;
    }

    @Override
    public void containerChanged(Container invBasic) {
        boolean flag = this.entityData.get(HAS_COLLAR);
        boolean flag2 = this.bells;
        this.updateInventorySlots();
        if (this.tickCount > 20 && !flag && this.entityData.get(HAS_COLLAR)) {
            this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F, 1.0F);
            if (!flag2 && this.bells) {
                this.playSound(SoundEvents.NOTE_BLOCK_CHIME, 0.5F, 1.0F);
            }
        }
        this.updateInventorySlots();
    }

    protected void updateInventorySlots() {
        boolean hasCollar = false;
        this.bells = false;
        for (int i = 1; i <= 6;i++) {
            if (this.animalInventory.getItem(i).getItem() instanceof CustomizableCollar) {
                hasCollar = true;
                if (((CustomizableCollar) this.animalInventory.getItem(i).getItem()).getHasBells()) {
                    this.bells = true;
                }
                break;
            }
        }
        this.setCollar(hasCollar);
        if (!this.level.isClientSide) {
        }
    }

    public int getInventorySize() {
        return 22;
    }

    protected void initInventory() {
        SimpleContainer inventory = this.animalInventory;
        this.animalInventory = new SimpleContainer(this.getInventorySize());
        if (inventory != null) {
            inventory.removeListener(this);
            int i = Math.min(inventory.getContainerSize(), this.animalInventory.getContainerSize());

            for(int j = 0; j < i; ++j) {
                ItemStack itemstack = inventory.getItem(j);
                if (!itemstack.isEmpty()) {
                    this.animalInventory.setItem(j, itemstack.copy());
                }
            }
        }

        this.animalInventory.addListener(this);
        this.updateInventorySlots();
        this.itemHandler = net.minecraftforge.common.util.LazyOptional.of(() -> new net.minecraftforge.items.wrapper.InvWrapper(this.animalInventory));
    }

    public boolean setSlot(int inventorySlot, ItemStack itemStackIn) {
        int i = inventorySlot - 400;
        if (i >= 0 && i < 2 && i < this.animalInventory.getContainerSize()) {
            if (i == 0 && itemStackIn.getItem() != Items.SADDLE) {
                return false;
            } else {
                return false;
            }
        } else {
            int j = inventorySlot - 500 + 2;
            if (j >= 7 && j < this.animalInventory.getContainerSize()) {
                this.animalInventory.setItem(j, itemStackIn);
                return true;
            } else {
                return false;
            }
        }
    }

    protected void dropEquipment() {
        super.dropEquipment();
        if (this.animalInventory != null) {
            for(int i = 0; i < this.animalInventory.getContainerSize(); ++i) {
                ItemStack itemstack = this.animalInventory.getItem(i);
                if (!itemstack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(itemstack)) {
                    this.spawnAtLocation(itemstack);
                }
            }

        }
    }

    protected ItemStack getReplacementItemWithColour(ItemStack itemStack) {
        ItemStack replacementItem = new ItemStack(itemStack.getItem(), 1);
        if (((CustomizableAnimalEquipment)itemStack.getItem()).hasCustomColor(itemStack)) {
            ((CustomizableAnimalEquipment)replacementItem.getItem()).setColor(replacementItem, ((CustomizableAnimalEquipment)itemStack.getItem()).getColor(itemStack));
        }
        return replacementItem;
    }

    protected net.minecraftforge.common.util.LazyOptional<?> itemHandler = null;

    @Override
    public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
        if (this.isAlive() && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && itemHandler != null)
            return itemHandler.cast();
        return super.getCapability(capability, facing);
    }

    @Override
    public void remove(Entity.RemovalReason removalReason) {
        super.remove(removalReason);
        if (removalReason.shouldDestroy() && itemHandler != null) {
            itemHandler.invalidate();
            itemHandler = null;
        }
    }

    /*
    GUI
    */

    public void openGUI(Player playerEntity) {
        if (!this.level.isClientSide && (!this.isVehicle() || this.hasPassenger(playerEntity))) {
            this.openInfoInventory(this, this.animalInventory, playerEntity);
        }
    }

    public void openInfoInventory(EnhancedAnimalAbstract enhancedAnimal, Container inventoryIn, Player playerEntity) {
        if(!playerEntity.level.isClientSide) {

            EnhancedAnimalInfo animalInfo = new EnhancedAnimalInfo();
            animalInfo.health = (int)(10 * (this.getHealth() / this.getMaxHealth()));
            animalInfo.hunger = (int)(this.getHunger() / 7200);
            animalInfo.isFemale = this.getOrSetIsFemale();
            animalInfo.pregnant = getPregnancyProgression();
            if (animalInfo.hasName = this.hasCustomName()) {
                animalInfo.name = this.getAnimalsName();
            } else {
                animalInfo.name = getSpecies();
            }
            animalInfo.agePrefix = this.getAnimalsAgeString();
            animalInfo.age = this.getEnhancedAnimalAge();
            animalInfo.sire = this.sireName;
            animalInfo.dam = this.damName;
            animalInfo.tameness = this.isTame()?10:0;
            animalInfo.environmentEffect = this.getEnvironmentEffect().name();

            if(playerEntity instanceof ServerPlayer) {
                ServerPlayer entityPlayerMP = (ServerPlayer)playerEntity;
                NetworkHooks.openGui(entityPlayerMP, new MenuProvider() {
                    @Override
                    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
                        return new EnhancedAnimalContainer(windowId, inventory, enhancedAnimal, animalInfo);
                    }

                    @Override
                    public Component getDisplayName() {
                        return new TranslatableComponent("eanimod.animalinfocontainer");
                    }
                }, buf -> {
                    buf.writeInt(enhancedAnimal.getId());
                    animalInfo.write(buf);
                });
            }
        }
    }

    protected int getPregnancyProgression() {
        if (this.canBePregnant() && this.pregnant) {
            return (10 * this.gestationTimer)/gestationConfig();
        }
        return -1;
    }

    protected String getAnimalsName() {
        String name = "";
        if (this.getCustomName() != null) {
            name = this.getCustomName().getContents();
        }

        return name;
    }

    protected String getAnimalsAgeString() {
        long age = this.getEnhancedAnimalAge();
        long adultAge = getAdultAge();
        if (age < adultAge) {
            if (age > (adultAge*3)/4) {
                return "YOUNG";
            } else if (age > adultAge/3) {
                return "BABY";
            } else {
                return "NEWBORN";
            }
        }
        return "ADULT";
    }

    @Override
    public boolean isBaby() {
        return this.getEnhancedAnimalAge() < getAdultAge(); //overloaded version of getAge
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (this.level.isClientSide) {
            if (ANIMAL_SIZE.equals(key)) {
                this.scheduledToRun.put(RESIZE_AND_REFRESH_TEXTURE_SCHEDULE.funcName, RESIZE_AND_REFRESH_TEXTURE_SCHEDULE.function.apply(50));
            } else if (ENVIRONMENT_TEXTURE.equals(key)) {
                updateEnvironmentTexture();
            }
        }

        super.onSyncedDataUpdated(key);
    }

    public void scheduleDespawn(int ticksToWait) {
        this.scheduledToRun.put(DESPAWN_SCHEDULE.funcName, DESPAWN_SCHEDULE.function.apply(ticksToWait));
    }

    public void despawn() {
        if (this.isLeashed()) {
            if (this.getLeashHolder() instanceof WanderingTrader && !this.hasCustomName()) {
                this.dropLeash(true, false);
                this.discard();
            }
        }
    }

    /*
    Client Sided Work
    */

    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        if (id == 10) {
            this.animalEatingTimer = 40;
        } else if (id == WASHED_EVENT) {
            this.washTicks = WASH_TICKS;
        } else {
            super.handleEntityEvent(id);
        }
    }

    //Eating Animation
    @OnlyIn(Dist.CLIENT)
    public boolean isGrazing() {
        return this.animalEatingTimer > 0;
    }

//    //Eating Animation
//    @OnlyIn(Dist.CLIENT)
//    public float getHeadRotationPointY(float partialTickTime) {
//        if (this.animalEatingTimer <= 0) {
//            return 0.0F;
//        } else if (this.animalEatingTimer >= 4 && this.animalEatingTimer <= 36) {
//            return 0.2F;
//        } else {
//            return this.animalEatingTimer < 4 ? ((float)this.animalEatingTimer - partialTickTime) / 4.0F : -((float)(this.animalEatingTimer - 40) - partialTickTime) / 4.0F;
//        }
//    }
//    //Eating Animation
//
//    @OnlyIn(Dist.CLIENT)
//    public float getHeadRotationAngleX(float partialTickTime) {
//        if (this.animalEatingTimer > 4 && this.animalEatingTimer <= 36) {
//            float f = ((float)(this.animalEatingTimer - 4) - partialTickTime) / 32.0F;
//            return ((float)Math.PI / 5F) + ((float)Math.PI * 7F / 100F) * Mth.sin(f * 28.7F);
//        } else {
//            return this.animalEatingTimer > 0 ? ((float)Math.PI / 5F) : this.getXRot() * 0.017453292F;
//        }
//    }

    //------------

    //TODO replace this when personalities is finished
    public boolean setTamedBy(Player player) {
        //TODO save player's name to be displayed in GUI
//        this.setOwnerUniqueId(player.getUniqueID());
        this.setTame(true);
        if (player instanceof ServerPlayer) {
            CriteriaTriggers.TAME_ANIMAL.trigger((ServerPlayer)player, this);
        }

        this.level.broadcastEntityEvent(this, (byte)7);
        return true;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return getAnimalFoodType().isBreedingItem(stack.getItem());
    }

    public boolean isFoodItem(ItemStack stack) {
        return getAnimalFoodType().isFoodItem(stack.getItem());
    }

    public boolean isBreedingItem(ItemStack stack) {
        return getAnimalFoodType().isBreedingItem(stack.getItem());
    }

    public int getHungerRestored(ItemStack stack) {
        return getAnimalFoodType().getHungerRestored(stack.getItem());
    }

    public void setSharedGenes(Genes genes) {
        this.entityData.set(SHARED_GENES, genes.getGenesAsString());
    }

    @OnlyIn(Dist.CLIENT)
    private Genes getClientSidedGenes() {
        if(this.genesSplitForClient==null) {
            String sharedGenes = this.entityData.get(SHARED_GENES);
            if (sharedGenes.isEmpty()) {
                return null;
            }

            Genes genes = new Genes(sharedGenes);

            this.genesSplitForClient = genes;
            return genes;
        }
        return this.genesSplitForClient;
    }

    public TextureSlotBuilder layer(TextureGrouping textureGroup) {
        return new TextureSlotBuilder(this, textureGroup);
    }

    @Override
    public void writeKeyField(String... fragments) {
        Collections.addAll(this.texturesIndexes, fragments);
        this.texturesIndexes.add(CACHE_DELIMITER);
    }

    @Override
    public void addSkippedSlot() {
        this.texturesIndexes.add(CACHE_DELIMITER);
    }

    @Override
    public void addSkippedSlots(int count) {
        for (int i = 0; i < count; i++) {
            this.texturesIndexes.add(CACHE_DELIMITER);
        }
    }

    public void addDelimiter() {
        addDelimiter(String.valueOf(0));
    }

    public void addDelimiter(String delimiter) {
        this.texturesIndexes.add(delimiter);
        this.texturesIndexes.add(CACHE_DELIMITER);
    }

    @OnlyIn(Dist.CLIENT)
    public TextureGrouping getTextureGrouping() {
        TextureGrouping compiledGroup = new TextureGrouping(TexturingType.MERGE_GROUP);
        if (this.enhancedAnimalTextureGrouping != null) {
            if (this.enhancedAnimalEnvironmentClippedGrouping != null) {
                compiledGroup.addGrouping(TextureGrouping.clip(this.enhancedAnimalTextureGrouping, this.enhancedAnimalEnvironmentClippedGrouping));
            } else {
                compiledGroup.addGrouping(this.enhancedAnimalTextureGrouping);
            }
        }
        if (this.enhancedAnimalEnvironmentGrouping != null) {
            compiledGroup.addGrouping(this.enhancedAnimalEnvironmentGrouping);
        }
        for (Equipment equipmentKey : this.enhancedAnimalEquipmentGrouping.keySet()) {
            compiledGroup.addGrouping(this.enhancedAnimalEquipmentGrouping.get(equipmentKey));
        }

        return compiledGroup;
    }

    @OnlyIn(Dist.CLIENT)
    public void setTextureGrouping(TextureGrouping textureGrouping) {
        this.enhancedAnimalTextureGrouping = textureGrouping;
    }

    protected String getCompiledTextures(String eanimal) {
        if (this.compiledTexture == null) {
            this.compiledTexture = String.join("", texturesIndexes) + eanimal + "/";
        }

        if (this.compiledEquipmentTexture == null) {
            StringBuilder sb = new StringBuilder();
            if (this.environmentTexture != null) {
                sb.append(this.environmentTexture).append("/");
            }
            for (List<String> textures : this.equipmentTextures.values()) {
                for (String texture : textures) {
                    sb.append(texture).append("/");
                }
            }
            this.compiledEquipmentTexture = sb.toString();
        }

        return this.compiledTexture + this.compiledEquipmentTexture;
    }

    protected void geneFixer() {
        fixGeneLengths();

        if (!this.breed.isEmpty()) {
            this.genetics = this.breed.equals("village") ? createInitialGenes(this.level, new BlockPos(this.blockPosition()), true) : createInitialBreedGenes(this.level, new BlockPos(this.blockPosition()), this.breed);
            setInitialDefaults();
            long childAge = this.getAdultAge();
            if (this.random.nextInt(20) == 0) {
                childAge = randomAgeUpTo(childAge);
                this.setAge(clampToInt(childAge));
                this.setBirthTime(this.level, -childAge);
            } else {
                this.setAge(0);
                if (this.random.nextInt(20) == 0) {
                    this.setBirthTime(this.level, -((ThreadLocalRandom.current().nextInt(50) * 192000) + 1536000));
                } else {
                    this.setBirthTime(this.level, -((ThreadLocalRandom.current().nextInt(50) * 100000) + childAge));
                }
            }
        } else if (this.genetics.getAutosomalGene(0) == 0) {
            this.genetics = createInitialGenes(this.level, new BlockPos(this.blockPosition()), true);
            setInitialDefaults();
            long childAge = this.getAdultAge();
            if (this.random.nextInt(20) == 0) {
                childAge = randomAgeUpTo(childAge);
                this.setAge(clampToInt(childAge));
                this.setBirthTime(this.level, -childAge);
            } else {
                this.setAge(0);
                if (this.random.nextInt(20) == 0) {
                    this.setBirthTime(this.level, -((ThreadLocalRandom.current().nextInt(50) * 192000) + 1536000));
                } else {
                    this.setBirthTime(this.level, -((ThreadLocalRandom.current().nextInt(50) * 100000) + childAge));
                }
            }
        } else {
            int[] sexlinkedGenes = this.genetics.getSexlinkedGenes();
            int[] autosomalGenes = this.genetics.getAutosomalGenes();
            int genelength = this.genetics.getNumberOfSexlinkedGenes() - 1;
            for (int i = genelength; sexlinkedGenes[i] == 0; i--) {
                this.genetics.setSexlinkedGene(i, 1);
                if (i <= 0) {
                    break;
                }
            }
            genelength = this.genetics.getNumberOfAutosomalGenes() - 1;
            for (int i = genelength; autosomalGenes[i] == 0; i--) {
                this.genetics.setAutosomalGene(i, 1);
                if (i <= 0) {
                    break;
                }
            }
        }
    }

    protected abstract void fixGeneLengths();

    public void setMateGenes(Genes genes){
        this.mateGenetics = genes;
    }

    public void setMateGender(Boolean gender){
        this.mateGender = gender;
    }

    public void setGrowingAge() {
        super.setAge(clampToInt(-this.getAdultAge()));
    }

    //overriden to prevent aging up when fed
    @Override
    public void ageUp(int growthSeconds, boolean updateForcedAge) {
        long birthTime = getBirthTime();
        if (birthTime != UNSET_BIRTH_TIME) {
            this.setBirthTime(birthTime - (long)(getAdultAge()*0.1));
        }
        super.ageUp(growthSeconds, updateForcedAge);
        if (!this.isBaby() && this.getEnhancedAnimalAge() <= -1) {
            this.setAge(0);
        }
    }

    private long randomAgeUpTo(long ageUpTo) {
        return this.random.nextInt(clampToInt(Math.max(ageUpTo, 1L)));
    }

    protected SpawnGroupData commonInitialSpawnSetup(LevelAccessor inWorld, @Nullable SpawnGroupData livingdata, long childAge, int ageMinimum, int ageMaximum, MobSpawnType spawnReason) {
        Genes spawnGenes;

        if (spawnReason.equals(MobSpawnType.STRUCTURE)) {
            spawnGenes = createInitialGenes(this.level, new BlockPos(this.blockPosition()), true);
        } else if (livingdata instanceof GroupData) {
            spawnGenes = new Genes(((GroupData)livingdata).groupGenes).makeChild(true, false, ((GroupData)livingdata).groupGenes);
        } else {
            spawnGenes = createInitialGenes(this.level, new BlockPos(this.blockPosition()), false);
            livingdata = new GroupData(spawnGenes);
        }

        this.genetics = spawnGenes;

        boolean canBePregnant = false;
        if (this.random.nextInt(20) == 0) {
            long age = randomAgeUpTo(childAge);
            this.setAge(clampToInt(age));
            this.setBirthTime(this.level, -age);
        } else {
            this.setAge(0);
            if (this.random.nextInt(20) == 0) {
                this.setBirthTime(this.level, -((ThreadLocalRandom.current().nextInt(50) * 192000) + 1536000));
            } else {
                this.setBirthTime(this.level, -((ThreadLocalRandom.current().nextInt(50) * 100000) + childAge));
            }

            if (spawnReason.equals(MobSpawnType.CHUNK_GENERATION)) {
                canBePregnant = GeneticAnimalsConfig.COMMON.omnigenders.get() ? this.random.nextInt(50) == 0 : this.getOrSetIsFemale() && this.random.nextInt(25) == 0;
            }
        }

        setInitialDefaults();

        if (canBePregnant) {
            if (this.bottleFeedable) {
                this.pregnant = true;
            }
            if (this.random.nextInt(5) == 0) {
                int x = this.random.nextBoolean() ? this.random.nextInt(600) : -this.random.nextInt(600);
                int z = this.random.nextBoolean() ? this.random.nextInt(600) : -this.random.nextInt(600);
                BlockPos matePos = new BlockPos(this.blockPosition().offset(x, 0, z));
                this.mateGenetics = createInitialGenes(this.level, matePos, false);
            } else {
                this.mateGenetics = ((GroupData)livingdata).groupGenes;
            }
            this.mateGender = false;
        }

        return livingdata;
    }

    protected abstract Genes createInitialGenes(LevelAccessor inWorld, BlockPos pos, boolean isDomestic);

    public abstract Genes createInitialBreedGenes(LevelAccessor inWorld, BlockPos pos, String breed);

    public void setInitialDefaults() {
        setSharedGenes(this.genetics);
        initilizeAnimalSize();
        initializeHealth(this, this.getMaxHealth());
    }

    protected void initializeHealth(EnhancedAnimalAbstract animal, float health) {
        animal.getAttribute(Attributes.MAX_HEALTH).setBaseValue((double)health);
        animal.heal(animal.getMaxHealth() - animal.getHealth());
    }

    @OnlyIn(Dist.CLIENT)
    public AnimalModelData getModelData() {
        return null;
    }

    @OnlyIn(Dist.CLIENT)
    public void setModelData(AnimalModelData animalModelData) {}

    public static class GroupData implements SpawnGroupData {
        public Genes groupGenes;

        public GroupData(Genes groupGenes) {
            this.groupGenes = groupGenes;
        }
    }

    private List<String> getCollarTextures() {
        List<String> collarTextures = new ArrayList<>();

        if (this.getEnhancedInventory() != null) {
            ItemStack collarSlot = ItemStack.EMPTY;
            for (int i = 1; i <= 6;i++) {
                if (this.animalInventory.getItem(i).getItem() instanceof CustomizableCollar) {
                    collarSlot = this.animalInventory.getItem(i);
                    break;
                }
            }
            if (collarSlot != ItemStack.EMPTY) {
                Item collar = collarSlot.getItem();
                collarTextures.add(COLLAR);
                if (collar == ModItems.COLLAR_BASIC_CLOTH_IRONRING.get()) {
                    collarTextures.add(COLLAR_HARDWARE[0]);
                } else if (collar == ModItems.COLLAR_BASIC_CLOTH_GOLDRING.get()) {
                    collarTextures.add(COLLAR_HARDWARE[1]);
                } else if (collar == ModItems.COLLAR_BASIC_CLOTH_DIAMONDRING.get()) {
                    collarTextures.add(COLLAR_HARDWARE[2]);
                } else if (collar == ModItems.COLLAR_BASIC_CLOTH_IRONBELL.get()) {
                    collarTextures.add(COLLAR_HARDWARE[3]);
                } else if (collar == ModItems.COLLAR_BASIC_CLOTH_GOLDBELL.get()) {
                    collarTextures.add(COLLAR_HARDWARE[4]);
                } else if (collar == ModItems.COLLAR_BASIC_CLOTH_DIAMONDBELL.get()) {
                    collarTextures.add(COLLAR_HARDWARE[5]);
                } else if (collar == ModItems.COLLAR_BASIC_LEATHER.get()) {
                    collarTextures.add(COLLAR_TEXTURE);
                } else if (collar == ModItems.COLLAR_BASIC_LEATHER_IRONRING.get()) {
                    collarTextures.add(COLLAR_TEXTURE);
                    collarTextures.add(COLLAR_HARDWARE[0]);
                } else if (collar == ModItems.COLLAR_BASIC_LEATHER_GOLDRING.get()) {
                    collarTextures.add(COLLAR_TEXTURE);
                    collarTextures.add(COLLAR_HARDWARE[1]);
                } else if (collar == ModItems.COLLAR_BASIC_LEATHER_DIAMONDRING.get()) {
                    collarTextures.add(COLLAR_TEXTURE);
                    collarTextures.add(COLLAR_HARDWARE[2]);
                } else if (collar == ModItems.COLLAR_BASIC_LEATHER_IRONBELL.get()) {
                    collarTextures.add(COLLAR_TEXTURE);
                    collarTextures.add(COLLAR_HARDWARE[3]);
                } else if (collar == ModItems.COLLAR_BASIC_LEATHER_GOLDBELL.get()) {
                    collarTextures.add(COLLAR_TEXTURE);
                    collarTextures.add(COLLAR_HARDWARE[4]);
                } else if (collar == ModItems.COLLAR_BASIC_LEATHER_DIAMONDBELL.get()) {
                    collarTextures.add(COLLAR_TEXTURE);
                    collarTextures.add(COLLAR_HARDWARE[5]);
                }
            }
        }

        return collarTextures;
    }
}
