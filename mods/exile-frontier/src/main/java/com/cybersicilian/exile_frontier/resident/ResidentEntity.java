package com.cybersicilian.exile_frontier.resident;

import com.cybersicilian.exile_frontier.ExileFrontier;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * A town folk specialist (stand-in until Exile Commons ships the shared townsperson; see package-info). Which
 * specialist it is comes from a {@link ResidentDefinition}; the id is synced so the client picks the right skin.
 */
public class ResidentEntity extends AbstractVillager {
    private static final EntityDataAccessor<String> RESIDENT_ID =
            SynchedEntityData.defineId(ResidentEntity.class, EntityDataSerializers.STRING);
    private static final ResourceLocation DEFAULT_RESIDENT = ExileFrontier.id("wayfinder");
    private static final int HOME_RADIUS = 12;

    @Nullable
    private BlockPos home;
    /** Held in the Sunken Foundry (the Archivist, the Mechanist): doesn't move, can't be hurt, doesn't trade. */
    private boolean bound;

    public ResidentEntity(EntityType<? extends ResidentEntity> type, Level level) {
        super(type, level);
        ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
        getNavigation().setCanFloat(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RESIDENT_ID, "");
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Monster.class, 8.0F, 0.6, 0.75));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(2, new OpenDoorGoal(this, true));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.6));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.5));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    /** Turns this entity into a given specialist living in a given room. */
    public void become(ResourceLocation id, ResidentDefinition def, BlockPos homePos) {
        entityData.set(RESIDENT_ID, id.toString());
        setCustomName(Component.literal(def.name()));
        setCustomNameVisible(true);
        setHome(homePos);
    }

    /** Places this specialist in the Foundry as a captive, before they can be freed and move to town. */
    public void bind(ResourceLocation id, ResidentDefinition def) {
        entityData.set(RESIDENT_ID, id.toString());
        setCustomName(Component.literal(def.name()));
        setCustomNameVisible(true);
        bound = true;
        setNoAi(true);
        setInvulnerable(true);
    }

    public boolean isBound() {
        return bound;
    }

    public void setHome(BlockPos homePos) {
        home = homePos;
        restrictTo(homePos, HOME_RADIUS);
    }

    public Optional<ResourceLocation> residentId() {
        String raw = entityData.get(RESIDENT_ID);
        return raw.isEmpty() ? Optional.empty() : Optional.ofNullable(ResourceLocation.tryParse(raw));
    }

    @Nullable
    private ResidentDefinition definition() {
        return residentId().map(ResidentDefinitions::get).orElse(null);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isTrading() || isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (bound) {
            if (!level().isClientSide) {
                com.cybersicilian.exile_frontier.foundry.BoundCaptives.interact(this, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide) {
            ResidentDefinition def = definition();
            if (def != null && !def.lines().isEmpty()) {
                String line = def.lines().get(random.nextInt(def.lines().size()));
                player.sendSystemMessage(Component.literal("<" + def.name() + "> " + line));
            }
            if (!getOffers().isEmpty()) {
                setTradingPlayer(player);
                openTradingScreen(player, getDisplayName(), 1);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void updateTrades() {
        ResidentDefinition def = definition();
        if (def == null) {
            return;
        }
        MerchantOffers offers = getOffers();
        for (ResidentDefinition.Trade trade : def.trades()) {
            var cost = trade.cost().resolve();
            var result = trade.result().stack();
            if (cost.isEmpty() || result.isEmpty()) {
                ExileFrontier.LOG.debug("Skipping a {} trade: an item it names is not in this pack", def.name());
                continue;
            }
            Optional<ItemCost> extra = trade.extraCost()
                    .flatMap(c -> c.resolve().map(item -> new ItemCost(item, c.count())));
            // No vanilla XP in this pack, so trades give none.
            offers.add(new MerchantOffer(new ItemCost(cost.get(), trade.cost().count()), extra, result.get(),
                    trade.maxUses(), 0, 0.0F));
        }
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        // The pack has no vanilla XP.
    }

    public boolean showProgressBar() {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    protected SoundEvent getTradeUpdatedSound(boolean yes) {
        return yes ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        // Walked off or got pushed away: come home when nobody is close enough to see it happen.
        if (home != null && tickCount % 100 == 0 && distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) > 48 * 48
                && level().getNearestPlayer(this, 24.0) == null) {
            teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
        if (residentId().isEmpty()) {
            // A spawn egg or summon command: show the first specialist so it can be tested without a house.
            entityData.set(RESIDENT_ID, DEFAULT_RESIDENT.toString());
        }
        return result;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!bound && level() instanceof ServerLevel server) {
            residentId().ifPresent(id -> TownData.get(server.getServer()).died(id.toString(), server.getGameTime()));
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Resident", entityData.get(RESIDENT_ID));
        tag.putBoolean("Bound", bound);
        if (home != null) {
            tag.putLong("Home", home.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(RESIDENT_ID, tag.getString("Resident"));
        bound = tag.getBoolean("Bound");
        if (tag.contains("Home")) {
            setHome(BlockPos.of(tag.getLong("Home")));
        }
    }
}
