package be.sweele.guineapigs.entity;

import be.sweele.guineapigs.GuineaPigsMod;
import be.sweele.guineapigs.variant.GuineaPigVariant;
import be.sweele.guineapigs.variant.GuineaPigVariants;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Optional;
import java.util.function.Supplier;

public class GuineaPig extends TamableAnimal {
    /** One carrot in three tames, matching the ocelot's feel. */
    public static final int TAME_CHANCE_DENOMINATOR = 3;
    /** A bred baby rolls a coat outside its parents' this often. */
    public static final int MUTATION_CHANCE_DENOMINATOR = 20;
    /** Ticks between pets, so holding the button does not spam hearts. */
    private static final int PET_COOLDOWN_TICKS = 20;
    /** Offset that lifts a carried guinea pig to about chest height. */
    private static final net.minecraft.world.phys.Vec3 CARRY_OFFSET =
            new net.minecraft.world.phys.Vec3(0.0D, -1.0D, -0.35D);

    private int petCooldown;

    public static final TagKey<net.minecraft.world.item.Item> FOOD_TAG =
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, GuineaPigsMod.id("guinea_pig_food"));

    /**
     * The variant's registry id, synced as a string. Vanilla syncs a Holder via
     * a bespoke serializer, but custom data serializers cannot be registered
     * from a mod in 26.2, and the registry is synced anyway so both sides can
     * resolve the id.
     */
    private static final EntityDataAccessor<String> DATA_VARIANT_ID =
            SynchedEntityData.defineId(GuineaPig.class, EntityDataSerializers.STRING);

    public GuineaPig(EntityType<? extends GuineaPig> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                // TemptGoal reads this every tick in 26.2; without it the
                // server crashes on the entity's first AI step.
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT_ID, "");
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        // Untamed guinea pigs keep their distance; tamed ones do not.
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.3D, 1.5D,
                entity -> !this.isTame()));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.1D, stack -> stack.is(FOOD_TAG), false));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.1D, 6.0F, 2.0F));
        // Herd animals: a lone guinea pig walks back to its own kind.
        this.goalSelector.addGoal(7, new StayWithHerdGoal(this, 1.0D, 6.0D, 3.0D, 16.0D));
        this.goalSelector.addGoal(8, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
    }

    // --- variant state -----------------------------------------------------

    public Holder<GuineaPigVariant> getVariant() {
        RegistryAccess access = this.registryAccess();
        String raw = this.entityData.get(DATA_VARIANT_ID);
        if (!raw.isEmpty()) {
            Identifier id = Identifier.tryParse(raw);
            if (id != null) {
                Optional<Holder.Reference<GuineaPigVariant>> found = access
                        .lookupOrThrow(GuineaPigVariants.REGISTRY_KEY)
                        .get(net.minecraft.resources.ResourceKey.create(GuineaPigVariants.REGISTRY_KEY, id));
                if (found.isPresent()) {
                    return found.get();
                }
            }
        }
        return GuineaPigVariants.any(access);
    }

    public void setVariant(Holder<GuineaPigVariant> variant) {
        variant.unwrapKey().ifPresent(key ->
                this.entityData.set(DATA_VARIANT_ID, key.identifier().toString()));
    }

    // --- interaction -------------------------------------------------------

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(FOOD_TAG);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);

        if (!this.isTame()) {
            if (this.isFood(held)) {
                if (!this.level().isClientSide()) {
                    held.consume(1, player);
                    if (this.random.nextInt(TAME_CHANCE_DENOMINATOR) == 0) {
                        this.tame(player);
                        this.setOrderedToSit(false);
                        this.level().broadcastEntityEvent(this, (byte) 7);
                    } else {
                        this.level().broadcastEntityEvent(this, (byte) 6);
                    }
                }
                return InteractionResult.SUCCESS;
            }
            // A wild guinea pig can be scooped up too — you do not have to tame
            // one first to carry it home.
            if (held.isEmpty()) {
                return this.pickUp(player);
            }
            return InteractionResult.PASS;
        }

        // Tamed: food still breeds and heals, so bare hands drive everything else.
        if (this.isFood(held)) {
            return super.mobInteract(player, hand);
        }
        if (this.isOwnedBy(player) && held.isEmpty()) {
            if (player.isShiftKeyDown()) {
                if (!this.level().isClientSide()) {
                    this.stopRiding();
                    this.setOrderedToSit(!this.isOrderedToSit());
                    this.jumping = false;
                    this.navigation.stop();
                }
                return InteractionResult.SUCCESS;
            }
            if (this.isOrderedToSit() || this.isInSittingPose()) {
                return this.pet();
            }
            return this.pickUp(player);
        }
        return super.mobInteract(player, hand);
    }

    // --- carrying and petting ---------------------------------------------

    /** Hearts and a squeak. Cosmetic only — petting does not affect taming. */
    private InteractionResult pet() {
        if (!this.level().isClientSide()) {
            if (this.petCooldown > 0) {
                return InteractionResult.CONSUME;
            }
            this.petCooldown = PET_COOLDOWN_TICKS;
            this.level().broadcastEntityEvent(this, (byte) 7);
            // Closest vanilla squeak to a guinea pig's wheek.
            this.playSound(SoundEvents.RABBIT_AMBIENT, 0.7F, 1.5F);
        }
        return InteractionResult.SUCCESS;
    }

    private InteractionResult pickUp(Player player) {
        if (!this.level().isClientSide()) {
            if (isCarrying(player)) {
                // One at a time; otherwise they stack into a tower.
                return InteractionResult.CONSUME;
            }
            this.setOrderedToSit(false);
            this.navigation.stop();
            this.startRiding(player, true, false);
        }
        return InteractionResult.SUCCESS;
    }

    /** True when this player already has a guinea pig aboard. */
    public static boolean isCarrying(Player player) {
        for (net.minecraft.world.entity.Entity passenger : player.getPassengers()) {
            if (passenger instanceof GuineaPig) {
                return true;
            }
        }
        return false;
    }

    public boolean isBeingCarried() {
        return this.getVehicle() instanceof Player;
    }

    /**
     * Where the animal sits on its carrier. The player's own attachment point
     * cannot be changed without a mixin, but a passenger may offset itself,
     * which is enough to lift it to chest height.
     */
    @Override
    public net.minecraft.world.phys.Vec3 getVehicleAttachmentPoint(net.minecraft.world.entity.Entity vehicle) {
        if (vehicle instanceof Player) {
            return CARRY_OFFSET;
        }
        return super.getVehicleAttachmentPoint(vehicle);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.petCooldown > 0) {
            this.petCooldown--;
        }
        if (!this.level().isClientSide() && this.getVehicle() instanceof Player carrier) {
            // Sneaking sets the animal down; also bail out of anything unsafe.
            if (carrier.isShiftKeyDown()
                    || carrier.isInWater()
                    || carrier.isPassenger()
                    || carrier.isSleeping()
                    || !carrier.isAlive()) {
                this.stopRiding();
            }
        }
    }


    // --- breeding ----------------------------------------------------------

    /**
     * Which coat a baby gets. Pure and side-effect free so it can be tested
     * without a running game: mutations come from {@code mutationSource}.
     */
    public static Holder<GuineaPigVariant> inheritVariant(
            Holder<GuineaPigVariant> first,
            Holder<GuineaPigVariant> second,
            Supplier<Holder<GuineaPigVariant>> mutationSource,
            RandomSource random) {
        if (random.nextInt(MUTATION_CHANCE_DENOMINATOR) == 0) {
            Holder<GuineaPigVariant> mutated = mutationSource.get();
            if (mutated != null) {
                return mutated;
            }
        }
        return random.nextBoolean() ? first : second;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        GuineaPig baby = GuineaPigsMod.GUINEA_PIG.create(level, EntitySpawnReason.BREEDING);
        if (baby == null) {
            return null;
        }
        if (partner instanceof GuineaPig other) {
            RegistryAccess access = level.registryAccess();
            baby.setVariant(inheritVariant(
                    this.getVariant(),
                    other.getVariant(),
                    () -> GuineaPigVariants.randomAny(access, level.getRandom()).orElse(null),
                    level.getRandom()));
        } else {
            baby.setVariant(this.getVariant());
        }
        return baby;
    }

    // --- spawning and persistence -----------------------------------------

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        EntitySpawnReason reason, SpawnGroupData data) {
        GuineaPigVariants.selectForSpawn(SpawnContext.create(level, this.blockPosition()))
                .ifPresent(this::setVariant);
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, this.getVariant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, GuineaPigVariants.REGISTRY_KEY).ifPresent(this::setVariant);
    }
}
