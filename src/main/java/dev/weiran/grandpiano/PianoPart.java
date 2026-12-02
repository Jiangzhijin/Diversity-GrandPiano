package dev.weiran.grandpiano;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
public class PianoPart extends Block {
 public static final IntegerProperty DX=IntegerProperty.create("dx",0,6),DZ=IntegerProperty.create("dz",0,6);
 public static final BooleanProperty BENCH=BooleanProperty.create("bench");
 public PianoPart(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(DX,3).setValue(DZ,3).setValue(BENCH,false));}
 protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(DX,DZ,BENCH);}
 protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
 protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Block.box(0,0,0,16,s.getValue(BENCH)?12:28,16);}
 static BlockPos core(BlockState s,BlockPos p){return p.offset(s.getValue(DX)-3,0,s.getValue(DZ)-3);}
 protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){BlockPos q=core(s,p);BlockState main=l.getBlockState(q);return main.getBlock() instanceof PianoBlock instrument?instrument.useWithoutItem(main,l,q,player,hit):InteractionResult.PASS;}
 protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){if(!l.isClientSide&&!s.is(next.getBlock()))l.scheduleTick(core(s,p),l.getBlockState(core(s,p)).getBlock(),1);super.onRemove(s,l,p,next,moving);}
 public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){if(!l.isClientSide){BlockPos q=core(s,p);if(l.getBlockState(q).getBlock() instanceof PianoBlock)l.destroyBlock(q,!player.isCreative());}return super.playerWillDestroy(l,p,s,player);}
}
