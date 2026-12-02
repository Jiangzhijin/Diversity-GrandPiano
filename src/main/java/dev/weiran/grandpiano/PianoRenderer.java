package dev.weiran.grandpiano;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
@EventBusSubscriber(modid=GrandPiano.ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public class PianoRenderer implements BlockEntityRenderer<PianoEntity> {
 public PianoRenderer(BlockEntityRendererProvider.Context c){}
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerBlockEntityRenderer(GrandPiano.ENTITY.get(),PianoRenderer::new);e.registerEntityRenderer(GrandPiano.SEAT.get(),c->new net.minecraft.client.renderer.entity.EntityRenderer<SeatEntity>(c){public net.minecraft.resources.ResourceLocation getTextureLocation(SeatEntity seat){return net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/block/black_concrete.png");}});}
 public void render(PianoEntity pe,float tick,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
  pose.pushPose();pose.translate(.5,0,.5);Direction d=pe.getBlockState().getValue(PianoBlock.FACING);pose.mulPose(Axis.YP.rotationDegrees(switch(d){case EAST->-90;case SOUTH->180;case WEST->90;default->0;}));pose.translate(-.5,0,-.5);
  long now=System.nanoTime();float dt=Math.min(.05f,(now-pe.lastFrame)/1_000_000_000f);pe.lastFrame=now;float blend=1-(float)Math.exp(-dt*10);
  pe.lidProgress+=((pe.getBlockState().getValue(PianoBlock.OPEN)?1:0)-pe.lidProgress)*(1-(float)Math.exp(-dt*3));pe.pedalDepth+=((pe.pedalTarget?1:0)-pe.pedalDepth)*blend;
  for(int n=21;n<=108;n++){pe.keyDepth[n]+=((pe.pressed[n]>0?1:0)-pe.keyDepth[n])*(1-(float)Math.exp(-dt*25));pe.strike[n]*=(float)Math.exp(-dt*13);}
  if(pe.getBlockState().is(GrandPiano.DRUMS.get())){DrumModel.render(pe,pose,buffers,light,overlay);pose.popPose();return;}
  PianoMesh m=new PianoMesh(pose,buffers,light,overlay);int black=PianoMesh.LACQUER,gold=PianoMesh.GOLD;
  double[][] outline=PianoMesh.outline(0),inside=PianoMesh.inset(PianoMesh.outline(.63),.95,.15,1.7);
  // Continuous curved lacquer case with a fine champagne-metal double rim.
  m.slab(outline,1.35,.40,black);m.slab(PianoMesh.inset(outline,1.0015,.5,1.8),1.36,.018,gold);m.slab(PianoMesh.inset(outline,1.0015,.5,1.8),1.73,.02,PianoMesh.LIGHT_GOLD);
  m.slab(outline,1.75,.075,black);m.slab(inside,1.823,.006,0x6e4729);
  m.slab(PianoMesh.inset(PianoMesh.outline(.63),.89,.15,1.7),1.83,.008,0xb98b4b);
  // Cast plate, individually spaced strings, bridges and tuning-pin rail.
  for(int i=0;i<88;i++){double x=-1.7+i*(4.3/88);double end=3.4-Math.pow(i/88.0,1.4)*2.05;double motion=pe.strike[21+i]*.012*Math.sin(now/1_000_000_000.0*40+i);double mid=(.78+end)/2;m.beam(x,1.847,.78,(x+x*.63-.5)/2+motion,1.847,mid,.0035,i<16?0xa9653c:0xded4ad);m.beam((x+x*.63-.5)/2+motion,1.847,mid,x*.63-.5,1.847,end,.0035,i<16?0xa9653c:0xded4ad);}
  m.beam(-1.65,1.86,1.05,.65,1.86,3.2,.035,gold);m.beam(-1.7,1.86,2.5,1.6,1.86,1.7,.035,gold);
  for(int i=0;i<38;i++){double x=-1.6+i*.11;m.lathe(x,.78,new double[][]{{1.84,.011},{1.89,.011}},0xbec4c9);}
  // Moving action: each note lifts its own lever and felt hammer.
  for(int n=21;n<=108;n++){double x=-1.65+(n-21)*4.3/88;pose.pushPose();pose.translate(x,1.88,.9);pose.mulPose(Axis.XP.rotationDegrees(-pe.strike[n]*16));m.box(-.012,0,0,.024,.018,.22,0x72563b);m.bevel(-.018,.025,.18,.036,.045,.055,.003,0xe4d5b5);pose.popPose();}
  // Lid uses the same smooth outline; thin gold edges and subtle lacquer highlights.
  pose.pushPose();pose.translate(-2,1.86,.6);pose.mulPose(Axis.ZP.rotationDegrees(22*pe.lidProgress));
  double[][] lid=PianoMesh.outline(.6);for(double[] p:lid){p[0]+=2;p[1]-=.6;}
  m.slab(lid,0,.085,black);m.slab(PianoMesh.inset(lid,1.0015,2.3,1.5),.065,.008,gold);m.slab(PianoMesh.inset(lid,.993,2.3,1.5),.073,.025,black);
  m.box(.08,.099,.15,.018,.002,2.5,0x49515c);m.box(.13,.099,.15,.035,.002,2.5,0x282e38);
  pose.popPose();
  m.beam(1.65,1.84,1.6,1.65,1.86+1.36*pe.lidProgress,1.6,.035,black);
  for(double z:new double[]{.85,1.85,2.85})m.beam(-2,1.88,z,-2,1.88,z+.16,.027,gold);
  // Sculpted legs, collars and brass caster assemblies.
  for(double[] leg:new double[][]{{-1.7,.28},{2.55,.28},{-1.25,3.12}}){double x=leg[0],z=leg[1];
   m.lathe(x,z,new double[][]{{.16,.055},{.24,.062},{.48,.072},{1.08,.105},{1.2,.135},{1.35,.135}},black);
   m.lathe(x,z,new double[][]{{.20,.065},{.29,.065}},gold);m.lathe(x,z,new double[][]{{1.19,.14},{1.225,.14}},gold);
   m.beam(x,.13,z-.08,x,.13,z+.08,.095,0x24252a);m.beam(x,.13,z-.09,x,.13,z+.09,.06,gold);
   m.bevel(x-.18,1.26,z-.18,.36,.12,.36,.055,black);
  }
  // Keybed, rounded cheeks and narrow brass fallboard inlay.
  m.bevel(-1.92,1.65,-.13,4.84,.12,.65,.035,black);
  m.bevel(-2,1.76,-.1,.17,.17,.7,.045,black);m.bevel(2.83,1.76,-.1,.17,.17,.7,.045,black);
  m.bevel(-1.84,1.82,.47,4.68,.18,.12,.025,black);m.box(-1.82,1.835,.466,4.64,.009,.006,gold);
  // Upholstered bench with piping, button tufts and turned legs.
  m.bevel(-.82,.57,-1.02,2.64,.12,.76,.06,black);m.slab(PianoMesh.rounded(-.8,-1,2.6,.72,.08),.69,.018,gold);
  m.bevel(-.8,.71,-1,2.6,.13,.72,.10,0x25202a);
  for(int row=0;row<2;row++)for(int col=0;col<6;col++){double x=-.57+col*.42,z=-.81+row*.32;m.lathe(x,z,new double[][]{{.839,.022},{.842,.022}},0x0c0d12);m.beam(x-.12,.841,z-.10,x+.12,.841,z+.1,.0015,0x3c333b);m.beam(x-.12,.841,z+.10,x+.12,.841,z-.1,.0015,0x3c333b);}
  for(double x:new double[]{-.63,1.43})for(double z:new double[]{-.86,-.43}){m.lathe(x,z,new double[][]{{.04,.04},{.13,.05},{.47,.065},{.58,.075}},black);m.lathe(x,z,new double[][]{{.04,.043},{.13,.052}},gold);}
  // Lyre-shaped pedal support, linkage rods and rounded pedal spoons.
  m.beam(.12,1.35,.38,.25,.27,.25,.045,black);m.beam(.88,1.35,.38,.75,.27,.25,.045,black);m.bevel(.12,.23,.12,.76,.09,.2,.04,black);
  for(int i=0;i<3;i++){double x=.22+i*.27;pose.pushPose();pose.translate(x,.22,.22);pose.mulPose(Axis.XP.rotationDegrees(i==2?-12*pe.pedalDepth:0));pose.translate(-x,-.22,-.22);m.beam(x,.2,.2,x,.14,-.22,.025,gold);m.bevel(x-.065,.12,-.37,.13,.055,.25,.06,PianoMesh.LIGHT_GOLD);m.beam(x,.23,.25,x,1.34,.5,.009,gold);pose.popPose();}
  // Fretted music desk with a decorative brass motif and a thin score shelf.
  pose.pushPose();pose.translate(-.38,1.82+.15*pe.lidProgress,.7);pose.scale(1,.03f+.97f*pe.lidProgress,1);pose.mulPose(Axis.XP.rotationDegrees(-15));m.bevel(0,0,0,1.76,.59,.065,.055,black);
  for(int side:new int[]{-1,1})for(int i=0;i<36;i++){double a=i*Math.PI*2/36,b=(i+1)*Math.PI*2/36;m.beam(.88+side*(.13+.29*Math.cos(a)),.29+.15*Math.sin(a),-.012,.88+side*(.13+.29*Math.cos(b)),.29+.15*Math.sin(b),-.012,.0055,gold);}
  m.beam(.88,.13,-.015,.99,.29,-.015,.008,gold);m.beam(.99,.29,-.015,.88,.45,-.015,.008,gold);m.beam(.88,.45,-.015,.77,.29,-.015,.008,gold);m.beam(.77,.29,-.015,.88,.13,-.015,.008,gold);
  m.beam(.08,.08,-.01,1.68,.08,-.01,.007,gold);m.beam(.08,.51,-.01,1.68,.51,-.01,.007,gold);m.bevel(-.03,-.02,-.09,1.82,.05,.15,.015,black);pose.popPose();
  float width=4.5f/52;int white=0;
  for(int n=21;n<=108;n++){boolean sharp=PianoScreen.black(n);float x=-1.75f+white*width;if(sharp)x-=width*.30f;else white++;double y=1.79-pe.keyDepth[n]*.028+(sharp?.035:0);
   m.bevel(x,y,-.085,sharp?width*.60:width*.955,sharp?.085:.04,sharp?.32:.55,.004,sharp?0x171b22:(n%2==0?0xeee9d9:0xe8e3d4));
   if(sharp)m.box(x+.005,y+.086,-.06,.004,.001,.25,0x3b414c);
  }
  // Original Chinese maker's mark on the fallboard.
  pose.pushPose();pose.translate(.5,1.967,.463);pose.scale(.009f,-.009f,.009f);var font=Minecraft.getInstance().font;String label="星 辉";font.drawInBatch(label,-font.width(label)/2f,0,0xffdec58b,false,pose.last().pose(),buffers,net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,light);pose.popPose();
  pose.popPose();
 }
 public boolean shouldRenderOffScreen(PianoEntity p){return true;}
}
