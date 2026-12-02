package dev.weiran.grandpiano;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
@EventBusSubscriber(modid=GrandPiano.ID,value=Dist.CLIENT)
public class ClientSmoke {
 static net.minecraft.client.CameraType initialCamera;static int tick;static BlockPos pos;
 static void check(boolean ok,String detail){if(!ok)throw new AssertionError(detail);System.out.println("PIANO SMOKE PASS: "+detail);}
 @SubscribeEvent public static void run(ClientTickEvent.Post event){
  if(!Boolean.getBoolean("grandpiano.smoke"))return;
  Minecraft mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;if(mc.isPaused())return;tick++;if(tick==1)initialCamera=mc.options.getCameraType();
  if(tick==40){pos=new BlockPos(3,-60,1);mc.getSingleplayerServer().execute(()->{
   var l=mc.getSingleplayerServer().overworld();l.setDayTime(6000);l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false,mc.getSingleplayerServer());var p=l.players().getFirst();
   for(int x=-3;x<=3;x++)for(int z=-2;z<=4;z++)for(int y=0;y<=4;y++)l.setBlock(pos.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
   var state=GrandPiano.PIANO.get().defaultBlockState();l.setBlock(pos,state,3);
   check(l.getBlockState(pos.north()).is(GrandPiano.PART.get()),"bench footprint created");for(String id:new String[]{"piano","drums","speaker","cable"})check(l.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(GrandPiano.ID,id)).isPresent(),"crafting recipe loaded: "+id);
   l.setBlock(new BlockPos(6,-60,1),GrandPiano.CABLE.get().defaultBlockState(),3);l.setBlock(new BlockPos(7,-60,1),GrandPiano.CABLE.get().defaultBlockState(),3);l.setBlock(new BlockPos(8,-60,1),GrandPiano.SPEAKER.get().defaultBlockState(),3);
   check(SignalRoute.speakers(l,pos).contains(new BlockPos(8,-60,1)),"physical cable routes to speaker");l.removeBlock(new BlockPos(7,-60,1),false);check(SignalRoute.speakers(l,pos).isEmpty(),"broken cable disconnects speaker");
   BlockPos kit=new BlockPos(13,-60,1);l.setBlock(kit,GrandPiano.DRUMS.get().defaultBlockState(),3);check(l.getBlockEntity(kit) instanceof PianoEntity,"drum block entity registered");check(l.getBlockState(kit.north()).is(GrandPiano.PART.get()),"drum kit footprint");
   p.teleportTo(3.5,-60,-.5);GrandPiano.PIANO.get().useWithoutItem(state,l,pos,p,new BlockHitResult(Vec3.atCenterOf(pos),Direction.NORTH,pos,false));
   check(PianoBlock.isSeated(p,pos),"right-click seat mount");
  });}
  if(tick==80){check(PianoScreen.offset(81)==0&&PianoScreen.offset(50)==1&&PianoScreen.offset(87)==2&&PianoScreen.offset(51)==3&&PianoScreen.offset(69)==4,"Q row white keys and number row black keys");check(mc.screen instanceof PianoScreen,"performance screen opened");check(mc.options.getCameraType()==net.minecraft.client.CameraType.THIRD_PERSON_BACK,"third person camera");((PianoScreen)mc.screen).keyPressed(81,0,0);check(ClientPiano.down[60],"computer keyboard note on");check(((PianoEntity)mc.level.getBlockEntity(pos)).pressed[60]>0,"world piano key animation");}
  if(tick==90){check(((PianoEntity)mc.level.getBlockEntity(pos)).keyDepth[60]>.5f,"smooth key depression");}
  if(tick==100){var screen=(PianoScreen)mc.screen;screen.keyPressed(32,0,0);screen.keyReleased(81,0,0);check(((PianoEntity)mc.level.getBlockEntity(pos)).pedalTarget,"pedal animation receives sustain");check(!ClientPiano.down[60]&&ClientPiano.held[60],"sustain holds sound after key release");check(((PianoEntity)mc.level.getBlockEntity(pos)).pressed[60]==0,"sustain does not hold physical key down");screen.keyReleased(32,0,0);check(!ClientPiano.held[60],"pedal release clears sustained note");screen.toggleLid();}
  if(tick==115){check(!mc.level.getBlockState(pos).getValue(PianoBlock.OPEN),"lid command synchronized");check(((PianoEntity)mc.level.getBlockEntity(pos)).lidProgress<.8f,"lid closes smoothly");((PianoScreen)mc.screen).toggleLid();}
  if(tick==130){((PianoScreen)mc.screen).onClose();}
  if(tick==150){check(ClientPiano.piano==null,"leave dismounts");check(mc.options.getCameraType()==initialCamera,"camera restored");System.out.println("PIANO SMOKE ALL PASSED");if(Boolean.getBoolean("grandpiano.preview")){mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().overworld().players().getFirst();p.getAbilities().flying=true;p.onUpdateAbilities();p.teleportTo(0,-58.9,-3.5);});mc.player.setYRot(-35);mc.player.setXRot(12);}}
  if(tick==180){mc.getSingleplayerServer().execute(()->{var l=mc.getSingleplayerServer().overworld();var kit=new BlockPos(13,-60,1);var p=l.players().getFirst();GrandPiano.DRUMS.get().useWithoutItem(l.getBlockState(kit),l,kit,p,new BlockHitResult(Vec3.atCenterOf(kit),Direction.NORTH,kit,false));});}
  if(tick==220){check(ClientPiano.drums(),"drum performance mode");for(int id=0;id<=15;id++)if(org.lwjgl.glfw.GLFW.glfwJoystickPresent(id))System.out.println("GAMEPAD DETECTED: "+org.lwjgl.glfw.GLFW.glfwGetJoystickName(id)+" mapped="+org.lwjgl.glfw.GLFW.glfwJoystickIsGamepad(id));check(mc.screen instanceof PianoScreen,"drum pad screen");for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.Button button)check(!button.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("piano.lid").getString()),"drum screen has no piano lid control");((PianoScreen)mc.screen).keyPressed(81,0,0);check(ClientPiano.down[36],"drum Q triggers kick");((PianoScreen)mc.screen).keyReleased(81,0,0);}
  if(tick==235){PianoScreen.togglePanel();check(!PianoScreen.panelVisible,"drum panel hidden");((PianoScreen)mc.screen).keyPressed(87,0,0);check(ClientPiano.down[38],"drum input while panel hidden");((PianoScreen)mc.screen).keyReleased(87,0,0);PianoScreen.togglePanel();}
  if(tick==250){((PianoScreen)mc.screen).onClose();System.out.println("STAGE AND DRUM CHECKS ALL PASSED");}
  if(tick==170&&Boolean.getBoolean("grandpiano.preview")){mc.player.setYRot(-35);mc.player.setXRot(12);}
 }
}
