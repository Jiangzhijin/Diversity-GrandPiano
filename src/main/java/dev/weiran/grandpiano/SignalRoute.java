package dev.weiran.grandpiano;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import java.util.*;
/** Physical face-adjacent cable network, bounded to prevent unbounded world scans. */
final class SignalRoute {
 static List<BlockPos> speakers(Level level,BlockPos instrument){
  Set<BlockPos> seen=new HashSet<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();List<BlockPos> outputs=new ArrayList<>();
  var s=level.getBlockState(instrument);if(!(s.getBlock() instanceof PianoBlock))return outputs;
  for(int x=-2;x<=2;x++)for(int z=-1;z<=3;z++){BlockPos p=PianoBlock.partPos(instrument,s.getValue(PianoBlock.FACING),x,z);seen.add(p);queue.add(p);}
  while(!queue.isEmpty()&&seen.size()<512){BlockPos p=queue.removeFirst();for(Direction d:Direction.values()){BlockPos q=p.relative(d);if(!level.hasChunkAt(q)||!seen.add(q))continue;var b=level.getBlockState(q).getBlock();if(b instanceof CableBlock)queue.add(q);else if(b instanceof SpeakerBlock)outputs.add(q);}}
  return outputs;
 }
}
