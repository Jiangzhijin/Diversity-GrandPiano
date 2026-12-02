package dev.weiran.grandpiano;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
@EventBusSubscriber(modid=GrandPiano.ID,value=Dist.CLIENT)
public final class ClientPiano {
 static final java.util.Map<net.minecraft.core.BlockPos,Integer> acousticTick=new java.util.HashMap<>();
 static final java.util.Map<net.minecraft.core.BlockPos,AcousticScene.Geometry> acoustics=new java.util.HashMap<>();
 static final java.util.Map<String,net.minecraft.core.BlockPos> emitters=new java.util.HashMap<>();
 static boolean drums(){var mc=Minecraft.getInstance();return piano!=null&&mc.level!=null&&mc.level.getBlockState(piano).is(GrandPiano.DRUMS.get());}
 static BlockPos piano;static CameraType previous;static final boolean[] down=new boolean[128],held=new boolean[128];static boolean pedal;
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){Minecraft mc=Minecraft.getInstance();BlockPos found=null;
  if(mc.player!=null&&mc.level!=null&&mc.player.getVehicle() instanceof SeatEntity a)found=a.anchor();
  if(found!=null&&!(mc.level.getBlockState(found).getBlock() instanceof PianoBlock))found=null;
  if(found!=null&&!found.equals(piano)){piano=found;previous=mc.options.getCameraType();mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);var facing=mc.level.getBlockState(piano).getValue(PianoBlock.FACING);mc.player.setYRot(facing.getOpposite().toYRot());mc.player.setXRot(15);mc.setScreen(new PianoScreen());}
  if(found==null&&piano!=null){panic();piano=null;MidiInput.close();if(previous!=null)mc.options.setCameraType(previous);if(mc.screen instanceof PianoScreen)mc.setScreen(null);}
  DrumController.poll();
  PianoAudio.masterGain=mc.options.getSoundSourceVolume(net.minecraft.sounds.SoundSource.MASTER)*mc.options.getSoundSourceVolume(net.minecraft.sounds.SoundSource.RECORDS);
  if(mc.level==null){PianoAudio.stop();emitters.clear();acoustics.clear();acousticTick.clear();}else if(mc.player!=null){emitters.entrySet().removeIf(a->!PianoAudio.active(a.getKey()));for(var a:emitters.entrySet()){var q=a.getValue();if(mc.player.tickCount%5==0){try{var source=net.minecraft.core.BlockPos.of(Long.parseLong(a.getKey().substring(0,a.getKey().indexOf(':'))));if(!q.equals(source)&&!SignalRoute.speakers(mc.level,source).contains(q)){PianoAudio.note(a.getKey(),60,0,1);continue;}}catch(NumberFormatException ignored){}}double dx=q.getX()+.5-mc.player.getX(),dz=q.getZ()+.5-mc.player.getZ(),dy=q.getY()+.5-mc.player.getEyeY();double az=Math.atan2(-dx,dz)-Math.toRadians(mc.player.getYRot());double facing=1;var state=mc.level.getBlockState(q);if(state.getBlock() instanceof SpeakerBlock){var dir=state.getValue(SpeakerBlock.FACING);double dot=-(dx*dir.getStepX()+dz*dir.getStepZ())/Math.max(.001,Math.hypot(dx,dz));facing=.35+.65*Math.max(0,dot);}if(mc.player.tickCount-acousticTick.getOrDefault(q,-1000)>=10||!acoustics.containsKey(q)){acousticTick.put(q,mc.player.tickCount);acoustics.put(q,AcousticScene.sample(mc.level,new net.minecraft.world.phys.Vec3(q.getX()+.5,q.getY()+.7,q.getZ()+.5),mc.player.getEyePosition()));}var geometry=acoustics.get(q);PianoAudio.spatial(a.getKey(),OutputMode.adapt(StageAudio.realistic(-az,Math.sqrt(dx*dx+dy*dy+dz*dz),facing,geometry.obstruction(),geometry.enclosure())));}}
 }
 static void input(int n,int v){if(piano==null||n<21||n>108)return;down[n]=v>0;if(v==0&&pedal){held[n]=true;send(n,128);return;}held[n]=false;send(n,v);}
 static void sustain(boolean on){if(piano==null||pedal==on)return;pedal=on;send(1,on?127:0);if(!on)for(int n=21;n<=108;n++)if(held[n]&&!down[n]){held[n]=false;send(n,0);}}
 static void send(int n,int v){var msg=new GrandPiano.Note(piano,n,v);play(msg);PacketDistributor.sendToServer(msg);}
 static void panic(){if(piano!=null&&pedal)send(1,0);if(piano!=null)for(int n=21;n<=108;n++)if(down[n]||held[n]){send(n,0);}java.util.Arrays.fill(down,false);java.util.Arrays.fill(held,false);pedal=false;}
 public static void receive(GrandPiano.Note msg){if(piano!=null&&piano.equals(msg.pos()))return;play(msg);}
 static void play(GrandPiano.Note msg){Minecraft mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;if(msg.note()==1){if(mc.level.getBlockEntity(msg.pos()) instanceof PianoEntity pe)pe.pedalTarget=msg.velocity()>0;return;}
  double distance=mc.player.distanceToSqr(msg.pos().getX()+.5,msg.pos().getY()+.5,msg.pos().getZ()+.5);double gain=Math.max(0,1-Math.sqrt(distance)/48);
  if(msg.velocity()!=128){var outputs=SignalRoute.speakers(mc.level,msg.pos());if(outputs.isEmpty())outputs=java.util.List.of(msg.pos());for(var output:outputs){String key=msg.pos().asLong()+":"+msg.note()+":"+output.asLong();PianoAudio.note(key,msg.note(),msg.velocity(),1,mc.level.getBlockState(msg.pos()).is(GrandPiano.DRUMS.get()));emitters.put(key,output);}if(msg.velocity()==0){String prefix=msg.pos().asLong()+":"+msg.note()+":";for(String key:emitters.keySet())if(key.startsWith(prefix))PianoAudio.note(key,msg.note(),0,1);}}
  if(mc.level.getBlockEntity(msg.pos()) instanceof PianoEntity pe){pe.pressed[msg.note()]=msg.velocity()>0&&msg.velocity()!=128?Long.MAX_VALUE:0;if(msg.velocity()>0&&msg.velocity()<128)pe.strike[msg.note()]=msg.velocity()/127f;}
 }
}
