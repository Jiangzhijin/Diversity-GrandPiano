package dev.weiran.grandpiano;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
public class PianoEntity extends BlockEntity {
 public final long[] pressed=new long[128];
 public final float[] keyDepth=new float[128],strike=new float[128];
 public float lidProgress=0,pedalDepth=0;public boolean pedalTarget;public long lastFrame=System.nanoTime();
 public PianoEntity(BlockPos p,BlockState s){super(GrandPiano.ENTITY.get(),p,s);}
}
