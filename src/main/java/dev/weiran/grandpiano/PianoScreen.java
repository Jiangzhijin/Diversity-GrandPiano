package dev.weiran.grandpiano;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import java.util.*;
public class PianoScreen extends Screen {
 static boolean panelVisible=true;
 static void togglePanel(){panelVisible=!panelVisible;if(net.minecraft.client.Minecraft.getInstance().screen instanceof PianoScreen screen)screen.rebuildWidgets();}
 static final String WHITE_KEYS="QWERTYUIOP[]\\";
 static final int[] WHITE_NOTES={0,2,4,5,7,9,11,12,14,16,17,19,21};
 static final java.util.Map<Integer,Integer> BLACK_KEYS=java.util.Map.of(50,1,51,3,53,6,54,8,55,10,57,13,48,15,61,18,259,20);
 static final java.util.Map<Integer,Integer> DRUM_KEYS=java.util.Map.of(81,36,87,38,69,42,82,46,84,45,89,47,85,50,73,49,79,51);
 static int offset(int key){int i=WHITE_KEYS.indexOf((char)key);return i>=0?WHITE_NOTES[i]:BLACK_KEYS.getOrDefault(key,-1);}final Map<Integer,Integer> playing=new HashMap<>();int base=60;int mouseNote=-1;
 public PianoScreen(){super(Component.translatable("piano.title"));}
 void toggleLid(){if(!ClientPiano.drums()&&ClientPiano.piano!=null)PacketDistributor.sendToServer(new GrandPiano.Note(ClientPiano.piano,2,0));}
 protected void init(){if(!panelVisible){addRenderableWidget(Button.builder(Component.translatable("panel.show"),b->togglePanel()).bounds(width-100,5,94,20).build());return;}addRenderableWidget(Button.builder(Component.translatable("panel.hide"),b->togglePanel()).bounds(width-100,166,94,20).build());addRenderableWidget(Button.builder(Component.translatable(OutputMode.headphones?"audio.headphones":"audio.speakers"),b->{OutputMode.toggle();b.setMessage(Component.translatable(OutputMode.headphones?"audio.headphones":"audio.speakers"));}).bounds(width/2-100,139,200,20).build());if(!ClientPiano.drums())addRenderableWidget(Button.builder(Component.translatable("piano.lid"),b->toggleLid()).bounds(width/2+4,116,88,20).build());addRenderableWidget(Button.builder(Component.translatable("piano.midi"),b->{MidiInput.cycle();}).bounds(width/2-182,116,88,20).build());addRenderableWidget(Button.builder(Component.translatable("piano.panic"),b->{playing.clear();ClientPiano.panic();}).bounds(width/2-89,116,88,20).build());addRenderableWidget(Button.builder(Component.translatable("piano.leave"),b->onClose()).bounds(width/2+97,116,88,20).build());}
 public boolean isPauseScreen(){return false;}
 public void renderBackground(GuiGraphics g,int x,int y,float t){}
 public void render(GuiGraphics g,int x,int y,float t){if(!panelVisible){g.drawString(font,Component.translatable("panel.hidden"),8,8,0xffeeeeee);super.render(g,x,y,t);return;}g.fill(0,0,width,190,0xb5101720);g.drawCenteredString(font,Component.translatable(ClientPiano.drums()?"drums.title":"piano.title").getString()+"  |  "+MidiInput.status,width/2,8,0xffe4bd);
  if(ClientPiano.drums()){int[] notes={36,38,42,46,45,47,50,49,51};String[] labels={"Q 底鼓","W 军鼓","E 闭镲","R 开镲","T 低嗵鼓","Y 中嗵鼓","U 高嗵鼓","I 强音镲","O 叮叮镲"};for(int i=0;i<9;i++){int xx=width/2-180+(i%3)*120,yy=26+(i/3)*18;g.fill(xx,yy,xx+116,yy+16,ClientPiano.down[notes[i]]?0xffc89845:0xff344052);g.drawCenteredString(font,labels[i],xx+58,yy+4,0xffeeeeee);}}else{int whiteCount=52;float kw=Math.min((width-24)/52f,12);float left=(width-whiteCount*kw)/2;int white=0;
  for(int n=21;n<=108;n++)if(!black(n)){int xx=(int)(left+white++*kw);g.fill(xx,27,xx+(int)kw-1,79,ClientPiano.down[n]?0xffd6aa54:ClientPiano.held[n]?0xffa8c8dc:0xffeeeeee);}
  white=0;for(int n=21;n<=108;n++){if(!black(n)){white++;continue;}int xx=(int)(left+white*kw-kw*.3);g.fill(xx,27,xx+(int)(kw*.6),59,ClientPiano.down[n]?0xffbd8631:0xff16191f);}
  }g.drawCenteredString(font,Component.translatable(ClientPiano.drums()?"drums.keys":"piano.keys",base/12-1,Component.translatable(ClientPiano.pedal?"piano.on":"piano.off").getString()).getString(),width/2,87,0xffffff);
  g.drawCenteredString(font,PianoAudio.error.isEmpty()?Component.translatable(ClientPiano.drums()?"drums.help":"piano.help").getString():PianoAudio.error,width/2,101,0xc5ceda);if(ClientPiano.drums())g.drawCenteredString(font,Component.translatable(DrumController.device>=0?"drums.controller":"drums.no_controller",DrumController.name).getString(),width/2-25,176,0xbad5cd);super.render(g,x,y,t);
 }
 static boolean black(int n){return switch(n%12){case 1,3,6,8,10->true;default->false;};}
 public boolean keyPressed(int key,int scan,int mods){if(key==GLFW.GLFW_KEY_F4){togglePanel();return true;}if(key==GLFW.GLFW_KEY_V){OutputMode.toggle();rebuildWidgets();return true;}if(key==GLFW.GLFW_KEY_C&&!ClientPiano.drums()){toggleLid();return true;}if(key==GLFW.GLFW_KEY_SPACE&&ClientPiano.drums()){ClientPiano.input(36,110);return true;}if(key==GLFW.GLFW_KEY_SPACE){ClientPiano.sustain(true);return true;}if(key==GLFW.GLFW_KEY_Z&&!ClientPiano.drums()){base=Math.max(24,base-12);return true;}if(key==GLFW.GLFW_KEY_X&&!ClientPiano.drums()){base=Math.min(84,base+12);return true;}
  int index=offset(key);if(index>=0){if(!playing.containsKey(key)){int note=ClientPiano.drums()?DRUM_KEYS.getOrDefault(key,36):base+index;playing.put(key,note);ClientPiano.input(note,100);}return true;}return super.keyPressed(key,scan,mods);}
 public boolean keyReleased(int key,int scan,int mods){if(key==GLFW.GLFW_KEY_SPACE&&ClientPiano.drums()){ClientPiano.input(36,0);return true;}if(key==GLFW.GLFW_KEY_SPACE){ClientPiano.sustain(false);return true;}Integer n=playing.remove(key);if(n!=null){ClientPiano.input(n,0);return true;}return super.keyReleased(key,scan,mods);}
 public boolean mouseClicked(double x,double y,int button){if(panelVisible&&ClientPiano.drums()&&button==0&&x>=width/2-180&&x<width/2+180&&y>=26&&y<80){int col=(int)((x-(width/2-180))/120),row=(int)((y-26)/18);if(col>=0&&col<3&&row>=0&&row<3){mouseNote=new int[]{36,38,42,46,45,47,50,49,51}[row*3+col];ClientPiano.input(mouseNote,100);return true;}}if(panelVisible&&button==0&&y>=27&&y<=79){float kw=Math.min((width-24)/52f,12),left=(width-52*kw)/2;int white=0,hit=-1;for(int n=21;n<=108;n++){if(!black(n)){float xx=left+white++*kw;if(x>=xx&&x<xx+kw)hit=n;}}if(y<=59){white=0;for(int n=21;n<=108;n++){if(!black(n)){white++;continue;}float xx=left+white*kw-kw*.3f;if(x>=xx&&x<xx+kw*.6f){hit=n;break;}}}if(hit>=0){mouseNote=hit;ClientPiano.input(hit,100);return true;}}return super.mouseClicked(x,y,button);}
 public boolean mouseReleased(double x,double y,int button){if(mouseNote>=0){ClientPiano.input(mouseNote,0);mouseNote=-1;return true;}return super.mouseReleased(x,y,button);}
 public boolean mouseDragged(double x,double y,int b,double dx,double dy){if(b==0&&(!panelVisible||y>190)&&minecraft.player!=null){minecraft.player.turn(dx,dy);return true;}return super.mouseDragged(x,y,b,dx,dy);}
 public void onClose(){ClientPiano.panic();if(ClientPiano.piano!=null)PacketDistributor.sendToServer(new GrandPiano.Note(ClientPiano.piano,0,0));super.onClose();}
 public void removed(){playing.clear();ClientPiano.panic();}
}
