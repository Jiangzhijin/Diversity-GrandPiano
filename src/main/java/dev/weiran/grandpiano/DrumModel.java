package dev.weiran.grandpiano;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
final class DrumModel {
 static void drum(PianoMesh m,PoseStack pose,double x,double y,double z,double radius,double depth,int note,PianoEntity e,boolean vertical){
  pose.pushPose();pose.translate(x,y,z);if(vertical)pose.mulPose(Axis.XP.rotationDegrees(90));
  // Lacquered shell with fine vertical wood figuring and layered bearing edges.
  for(int i=0;i<64;i++){double a=i*Math.PI/32,b=(i+1)*Math.PI/32;int color=PianoMesh.shade(0x771d30,.82+.18*Math.sin(i*1.7)*Math.sin(i*.43));m.quad(PianoMesh.v(Math.cos(a)*radius,0,Math.sin(a)*radius),PianoMesh.v(Math.cos(a)*radius,depth,Math.sin(a)*radius),PianoMesh.v(Math.cos(b)*radius,depth,Math.sin(b)*radius),PianoMesh.v(Math.cos(b)*radius,0,Math.sin(b)*radius),color);}
  m.lathe(0,0,new double[][]{{.03,radius+.004},{.045,radius+.004}},0xae774d);m.lathe(0,0,new double[][]{{depth-.045,radius+.004},{depth-.03,radius+.004}},0xae774d);
  m.lathe(0,0,new double[][]{{-.015,radius+.025},{.025,radius+.025}},0xbfc5ce);m.lathe(0,0,new double[][]{{depth-.025,radius+.025},{depth+.015,radius+.025}},0xbfc5ce);
  double[][] head=new double[40][2];for(int i=0;i<40;i++)head[i]=new double[]{Math.cos(i*Math.PI/20)*radius,Math.sin(i*Math.PI/20)*radius};m.slab(head,depth+.016-e.strike[note]*.025,.008,0xd9d5cd);m.slab(head,-.02,.008,0x282a31);
  m.lathe(0,0,new double[][]{{depth+.025,radius*.95},{depth+.028,radius*.95}},0xa5a6a2);
  m.lathe(0,0,new double[][]{{depth+.026,radius*.84},{depth+.028,radius*.84}},0xc3c1b9);
  for(int i=0;i<10;i++){double a=i*Math.PI/5;double xx=Math.cos(a)*(radius+.035),zz=Math.sin(a)*(radius+.035);m.bevel(xx-.025,.06,zz-.025,.05,.07,.05,.008,0xd4d8de);m.bevel(xx-.025,depth-.13,zz-.025,.05,.07,.05,.008,0xd4d8de);m.lathe(xx,zz,new double[][]{{depth-.01,.014},{depth+.065,.014},{depth+.07,.023}},0xe1e4e8);m.beam(Math.cos(a)*(radius+.03),.03,Math.sin(a)*(radius+.03),Math.cos(a)*(radius+.03),depth-.03,Math.sin(a)*(radius+.03),.013,0xc7ccd3);}if(!vertical){m.bevel(-.05,depth+.027,.1,.10,.003,.04,.004,0xb5b4ae);}else{m.lathe(.2,0,new double[][]{{-.023,.09},{-.03,.09}},0x08090b);}pose.popPose();
 }
 static void stand(PianoMesh m,double x,double y,double z){m.beam(x,.1,z,x,y*.55,z,.025,0x6b727a);m.beam(x,y*.5,z,x,y,z,.014,0xd4d9df);m.lathe(x,z,new double[][]{{y*.52,.035},{y*.56,.035}},0x363c44);m.beam(x-.05,y*.54,z,x+.07,y*.54,z,.012,0xc2c7cd);for(int i=0;i<3;i++){double a=i*Math.PI*2/3;m.beam(x,.35,z,x+Math.cos(a)*.35,.045,z+Math.sin(a)*.35,.014,0x9ca4ae);m.bevel(x+Math.cos(a)*.35-.045,.01,z+Math.sin(a)*.35-.04,.09,.05,.08,.015,0x171a20);}}
 static void cymbal(PianoMesh m,PoseStack pose,double x,double y,double z,double radius,int note,PianoEntity e){stand(m,x,y,z);pose.pushPose();pose.translate(x,y,z);pose.mulPose(Axis.XP.rotationDegrees((float)(Math.sin(System.nanoTime()/1e8)*e.strike[note]*10)));m.lathe(0,0,new double[][]{{0,.01},{.07,.07},{.025,.14},{0,radius},{-.012,radius},{.01,.14},{.045,.07},{0,.01}},0xc5a252);for(int i=1;i<28;i++)m.lathe(0,0,new double[][]{{.003,radius*i/28},{.005,radius*i/28+.002}},0xa58b52);m.lathe(0,0,new double[][]{{.065,.035},{.09,.035}},0x353536);m.beam(-.045,.105,0,.045,.105,0,.011,0xc7ccd1);
  for(int i=0;i<24;i++){double a=i*2.399963,r=radius*Math.sqrt((i+.5)/24)*.88;m.lathe(Math.cos(a)*r,Math.sin(a)*r,new double[][]{{.003,.006},{.005,.006}},0xb09250);}pose.popPose();}
 static void render(PianoEntity e,PoseStack pose,MultiBufferSource b,int light,int overlay){PianoMesh m=new PianoMesh(pose,b,light,overlay);
  drum(m,pose,.5,.73,1.8,.72,.8,36,e,true);pose.pushPose();pose.translate(-.25,1.3,1);pose.mulPose(Axis.XP.rotationDegrees(-12));drum(m,pose,0,0,0,.37,.42,45,e,false);pose.popPose();pose.pushPose();pose.translate(.65,1.45,1.15);pose.mulPose(Axis.XP.rotationDegrees(-15));drum(m,pose,0,0,0,.34,.4,47,e,false);pose.popPose();drum(m,pose,1.55,.75,1.5,.46,.55,50,e,false);drum(m,pose,-.65,.88,.05,.4,.22,38,e,false);
  stand(m,-.65,.88,.05);m.beam(.5,1.1,1.45,.5,1.5,1.45,.025,0xb7bfc9);m.beam(-.25,1.3,1,.5,1.4,1.45,.02,0xb7bfc9);m.beam(.65,1.45,1.15,.5,1.4,1.45,.02,0xb7bfc9);
  for(int i=0;i<2;i++){double x=i==0?-.13:1.13;m.beam(x,.4,1.5,x+(i==0?-.2:.2),.04,1.8,.025,0xc7ccd3);m.bevel(x+(i==0?-.2:.2)-.04,.01,1.76,.08,.05,.09,.01,0x1c2026);}for(double x:new double[]{1.2,1.85})stand(m,x,.75,1.5);
  cymbal(m,pose,-1.45,1.65,.65,.5,42,e);cymbal(m,pose,-1.3,2.15,1.8,.7,49,e);cymbal(m,pose,1.65,2,2.6,.75,51,e);cymbal(m,pose,-1.45,1.59,.65,.5,46,e);
  m.lathe(.5,-.65,new double[][]{{.62,.31},{.66,.35},{.76,.35},{.80,.3},{.80,0}},0x211d26);m.lathe(.5,-.65,new double[][]{{.66,.355},{.675,.355}},0x795f47);stand(m,.5,.65,-.65);m.bevel(.3,.06,.35,.22,.04,.45,.03,0xaab1bb);pose.pushPose();pose.translate(.4,.13,.75);pose.mulPose(Axis.XP.rotationDegrees(-e.strike[36]*30));m.beam(0,0,0,0,.5,.18,.015,0x979fa9);m.lathe(0,.18,new double[][]{{.45,.055},{.54,.055}},0xe3ded3);pose.popPose();
  m.bevel(-1.52,.055,-.05,.16,.05,.44,.03,0x9099a4);m.beam(-1.44,.1,.2,-1.44,1.6,.65,.009,0xa4acb5);
  for(int i=0;i<2;i++){pose.pushPose();pose.translate(i==0?-.35:.4,1.05,.05);pose.mulPose(Axis.XP.rotationDegrees(-e.strike[i==0?38:42]*35));m.beam(0,0,0,.2,.1,.65,.013,0xd1aa72);pose.popPose();}
 }
}
