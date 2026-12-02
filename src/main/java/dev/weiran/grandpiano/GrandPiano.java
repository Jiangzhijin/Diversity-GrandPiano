package dev.weiran.grandpiano;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.network.*;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
@Mod(GrandPiano.ID)
public class GrandPiano {
 public static final String ID="grandpiano";
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(ID);
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
 public static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> SEATS=DeferredRegister.create(Registries.ENTITY_TYPE,ID);
 public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<SeatEntity>> SEAT=SEATS.register("seat",()->net.minecraft.world.entity.EntityType.Builder.<SeatEntity>of(SeatEntity::new,net.minecraft.world.entity.MobCategory.MISC).sized(.1f,.1f).clientTrackingRange(8).updateInterval(1).build("grandpiano:seat"));
 public static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,ID);
 public static final DeferredBlock<PianoBlock> PIANO=BLOCKS.register("piano",()->new PianoBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion()));
 public static final DeferredBlock<PianoBlock> DRUMS=BLOCKS.register("drums",()->new PianoBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion()));
 public static final DeferredBlock<SpeakerBlock> SPEAKER=BLOCKS.register("speaker",()->new SpeakerBlock(BlockBehaviour.Properties.of().strength(2.5f)));
 public static final DeferredBlock<CableBlock> CABLE=BLOCKS.register("cable",()->new CableBlock(BlockBehaviour.Properties.of().strength(.5f).noOcclusion()));
 public static final DeferredItem<BlockItem> DRUM_ITEM=ITEMS.registerSimpleBlockItem(DRUMS),SPEAKER_ITEM=ITEMS.registerSimpleBlockItem(SPEAKER),CABLE_ITEM=ITEMS.registerSimpleBlockItem(CABLE);
 public static final DeferredBlock<PianoPart> PART=BLOCKS.register("piano_part",()->new PianoPart(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion().noLootTable()));
 public static final DeferredItem<BlockItem> ITEM=ITEMS.registerSimpleBlockItem(PIANO);
 public static final java.util.function.Supplier<BlockEntityType<PianoEntity>> ENTITY=ENTITIES.register("piano",()->BlockEntityType.Builder.of(PianoEntity::new,PIANO.get(),DRUMS.get()).build(null));
 public GrandPiano(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);SEATS.register(bus);bus.addListener(this::network);bus.addListener(this::creative);}
 void creative(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.FUNCTIONAL_BLOCKS){e.accept(ITEM.get());e.accept(DRUM_ITEM.get());e.accept(SPEAKER_ITEM.get());e.accept(CABLE_ITEM.get());}}
 void network(RegisterPayloadHandlersEvent e){e.registrar("1").playBidirectional(Note.TYPE,Note.CODEC,(n,c)->c.enqueueWork(()->{
  if(c.player() instanceof net.minecraft.server.level.ServerPlayer player){
   if(n.note()==0&&PianoBlock.isSeated(player,n.pos())){player.stopRiding();return;}
   if(n.note()==2&&PianoBlock.isSeated(player,n.pos())){PianoBlock.toggleLid(player.level(),n.pos());return;}
   if(n.note()==1&&PianoBlock.isSeated(player,n.pos())&&(n.velocity()==0||n.velocity()==127)){StageNetwork.broadcast(player.serverLevel(),n);return;}
   if(!PianoBlock.isSeated(player,n.pos())||n.note()<21||n.note()>108||n.velocity()<0||n.velocity()>128)return;
   StageNetwork.broadcast(player.serverLevel(),n);
  }else ClientPiano.receive(n);
 }));}
 public record Note(BlockPos pos,int note,int velocity) implements CustomPacketPayload {
  public static final Type<Note> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(ID,"note"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Note> CODEC=StreamCodec.of((b,n)->{b.writeBlockPos(n.pos);b.writeByte(n.note);b.writeByte(n.velocity);},b->new Note(b.readBlockPos(),b.readUnsignedByte(),b.readUnsignedByte()));
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
}
