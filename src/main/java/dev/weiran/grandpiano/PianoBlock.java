package dev.weiran.grandpiano;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
public class PianoBlock extends BaseEntityBlock {
 public static final MapCodec<PianoBlock> CODEC=simpleCodec(PianoBlock::new);
 public static final BooleanProperty OPEN=BooleanProperty.create("open");
 public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
 public PianoBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(OPEN,true));}
 protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,OPEN);}
 public BlockState getStateForPlacement(BlockPlaceContext c){Direction d=c.getHorizontalDirection().getOpposite();for(int x=-2;x<=2;x++)for(int z=-1;z<=3;z++){BlockPos q=partPos(c.getClickedPos(),d,x,z);if(!q.equals(c.getClickedPos())&&!c.getLevel().getBlockState(q).canBeReplaced(c))return null;}return defaultBlockState().setValue(FACING,d);}
 public static BlockPos partPos(BlockPos p,Direction d,int x,int z){return p.relative(d.getClockWise(),x).relative(d,-z);}
 protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){if(!l.isClientSide&&!old.is(this)){for(int x=-2;x<=2;x++)for(int z=-1;z<=3;z++){BlockPos q=partPos(p,s.getValue(FACING),x,z);if(!q.equals(p))l.setBlock(q,GrandPiano.PART.get().defaultBlockState().setValue(PianoPart.DX,p.getX()-q.getX()+3).setValue(PianoPart.DZ,p.getZ()-q.getZ()+3).setValue(PianoPart.BENCH,z==-1),3);}}}
 public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new PianoEntity(p,s);}
 protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 protected VoxelShape getShape(BlockState s,net.minecraft.world.level.BlockGetter l,BlockPos p,CollisionContext c){return Block.box(0,0,0,16,28,16);}
 public static void toggleLid(Level l,BlockPos p){BlockState s=l.getBlockState(p);if(!s.is(GrandPiano.PIANO.get()))return;boolean open=!s.getValue(OPEN);l.setBlock(p,s.setValue(OPEN,open),3);l.playSound(null,p,open?net.minecraft.sounds.SoundEvents.WOODEN_TRAPDOOR_OPEN:net.minecraft.sounds.SoundEvents.WOODEN_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,.3f,.6f);}
 public static boolean isSeated(Player p,BlockPos pos){return p.getVehicle() instanceof SeatEntity a&&a.anchor().equals(pos)&&p.level().getBlockState(pos).getBlock() instanceof PianoBlock;}
 protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){
  if(l.isClientSide)return InteractionResult.SUCCESS;
  if(player.isShiftKeyDown()){toggleLid(l,p);return InteractionResult.CONSUME;}
  String tag="grandpiano:"+p.asLong();
  var seats=l.getEntitiesOfClass(SeatEntity.class,new AABB(p).inflate(4),a->a.anchor().equals(p));
  if(seats.stream().anyMatch(Entity::isVehicle))return InteractionResult.CONSUME;
  seats.forEach(Entity::discard);
  Direction d=s.getValue(FACING);SeatEntity seat=new SeatEntity(GrandPiano.SEAT.get(),l);seat.anchor(p);seat.setPos(p.getX()+.5+d.getStepX()*1.15,p.getY()+.72,p.getZ()+.5+d.getStepZ()*1.15);
  seat.setInvisible(true);seat.setNoGravity(true);seat.setInvulnerable(true);seat.setSilent(true);seat.setYRot(d.getOpposite().toYRot());
  l.addFreshEntity(seat);player.startRiding(seat,true);return InteractionResult.CONSUME;
 }
 protected void tick(BlockState s,net.minecraft.server.level.ServerLevel l,BlockPos p,net.minecraft.util.RandomSource random){for(int x=-2;x<=2;x++)for(int z=-1;z<=3;z++){BlockPos q=partPos(p,s.getValue(FACING),x,z);if(!q.equals(p)&&!l.getBlockState(q).is(GrandPiano.PART.get())){l.destroyBlock(p,true);return;}}}
 protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){if(!s.is(next.getBlock())){if(!l.isClientSide)SeatCleanup.stopAt((net.minecraft.server.level.ServerLevel)l,p);for(int x=-2;x<=2;x++)for(int z=-1;z<=3;z++){BlockPos q=partPos(p,s.getValue(FACING),x,z);if(l.getBlockState(q).is(GrandPiano.PART.get()))l.removeBlock(q,false);}}if(!s.is(next.getBlock()))l.getEntitiesOfClass(SeatEntity.class,new AABB(p).inflate(4),a->a.anchor().equals(p)).forEach(Entity::discard);super.onRemove(s,l,p,next,moving);}
}
