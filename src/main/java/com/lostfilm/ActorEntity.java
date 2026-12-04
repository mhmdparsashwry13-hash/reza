package com.lostfilm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/** A film actor. role 0 = Ali (Steve), role 1 = Mamad (Alex). */
public class ActorEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> ROLE =
            SynchedEntityData.defineId(ActorEntity.class, EntityDataSerializers.INT);

    public ActorEntity(EntityType<? extends ActorEntity> type, Level level) {
        super(type, level);
        this.setInvulnerable(true);
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ROLE, 0);
    }

    public int getRole() { return this.entityData.get(ROLE); }
    public void setRole(int r) { this.entityData.set(ROLE, r); }

    @Override
    public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Role", getRole());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setRole(tag.getInt("Role"));
    }
}
