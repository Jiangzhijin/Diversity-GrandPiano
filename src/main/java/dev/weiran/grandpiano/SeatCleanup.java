package dev.weiran.grandpiano;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.PacketDistributor;
@EventBusSubscriber(modid=GrandPiano.ID)
public class SeatCleanup {
 static void stopAt(net.minecraft.server.level.ServerLevel l,BlockPos p){StageNetwork.broadcast(l,new GrandPiano.Note(p,1,0));for(int n=21;n<=108;n++)StageNetwork.broadcast(l,new GrandPiano.Note(p,n,0));}
 @SubscribeEvent public static void tick(EntityTickEvent.Post e){
  if(e.getEntity() instanceof ArmorStand a&&!a.level().isClientSide&&a.tickCount>10&&!a.isVehicle()){
   for(String tag:a.getTags())if(tag.startsWith("grandpiano:")){try{BlockPos p=BlockPos.of(Long.parseLong(tag.substring(11)));stopAt((net.minecraft.server.level.ServerLevel)a.level(),p);}catch(NumberFormatException ignored){}a.discard();break;}
  }
 }
}
