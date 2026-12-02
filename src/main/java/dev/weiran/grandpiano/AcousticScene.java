package dev.weiran.grandpiano;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
/** Bounded geometry sampling. Samples collision geometry; does not scan unloaded chunks. */
final class AcousticScene {
 record Geometry(double obstruction,double enclosure) {}
 static Geometry sample(Level level,Vec3 source,Vec3 ear){
  Vec3 delta=ear.subtract(source);double distance=delta.length();int steps=Math.min(96,Math.max(1,(int)(distance*3)));java.util.Set<BlockPos> walls=new java.util.HashSet<>();
  for(int i=1;i<steps;i++){BlockPos p=BlockPos.containing(source.add(delta.scale(i/(double)steps)));if(!level.hasChunkAt(p))continue;var state=level.getBlockState(p);if(!state.getCollisionShape(level,p).isEmpty()&&!(state.getBlock() instanceof PianoBlock)&&!(state.getBlock() instanceof PianoPart)&&!(state.getBlock() instanceof SpeakerBlock))walls.add(p);}
  int closed=0,total=0;for(Direction dir:new Direction[]{Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST,Direction.UP}){total++;for(int n=1;n<=10;n++){BlockPos p=BlockPos.containing(ear).relative(dir,n);if(!level.hasChunkAt(p))break;if(!level.getBlockState(p).getCollisionShape(level,p).isEmpty()){closed++;break;}}}
  return new Geometry(Math.min(3,walls.size()),closed/(double)total);
 }
}
