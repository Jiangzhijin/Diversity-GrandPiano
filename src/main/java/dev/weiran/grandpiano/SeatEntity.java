package dev.weiran.grandpiano;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
public class SeatEntity extends Entity {
 static final EntityDataAccessor<BlockPos> ANCHOR=SynchedEntityData.defineId(SeatEntity.class,EntityDataSerializers.BLOCK_POS);
 public SeatEntity(EntityType<? extends SeatEntity> type,Level l){super(type,l);noPhysics=true;setNoGravity(true);}
 protected void defineSynchedData(SynchedEntityData.Builder b){b.define(ANCHOR,BlockPos.ZERO);}
 public BlockPos anchor(){return entityData.get(ANCHOR);}
 public void anchor(BlockPos p){entityData.set(ANCHOR,p);}
 protected void readAdditionalSaveData(CompoundTag tag){anchor(BlockPos.of(tag.getLong("Piano")));}
 protected void addAdditionalSaveData(CompoundTag tag){tag.putLong("Piano",anchor().asLong());}
 public void tick(){super.tick();if(!level().isClientSide&&((tickCount>10&&!isVehicle())||!(level().getBlockState(anchor()).getBlock() instanceof PianoBlock))){SeatCleanup.stopAt((net.minecraft.server.level.ServerLevel)level(),anchor());discard();}}
}
