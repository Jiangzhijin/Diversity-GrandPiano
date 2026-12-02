package dev.weiran.grandpiano;
final class StageNetwork {
 static void broadcast(net.minecraft.server.level.ServerLevel l,GrandPiano.Note n){var outputs=SignalRoute.speakers(l,n.pos());for(var player:l.players()){boolean hear=player.distanceToSqr(n.pos().getX(),n.pos().getY(),n.pos().getZ())<64*64;for(var q:outputs)hear|=player.distanceToSqr(q.getX(),q.getY(),q.getZ())<64*64;if(hear)net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,n);}}
}
