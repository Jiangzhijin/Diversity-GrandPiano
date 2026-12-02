package dev.weiran.grandpiano;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Batched, smooth furniture geometry; all dimensions are in world blocks. */
final class PianoMesh {
    static final int LACQUER=0x171c25, EDGE=0x303844, GOLD=0xc6a35d, LIGHT_GOLD=0xe7cc8a;
    static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath(GrandPiano.ID,"textures/white.png");
    final PoseStack pose;
    final VertexConsumer out;
    final int light, overlay;

    PianoMesh(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        this.pose=pose;this.out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));this.light=light;this.overlay=overlay;
    }
    void quad(double[] a,double[] b,double[] c,double[] d,int color) {
        double ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=c[0]-a[0],vy=c[1]-a[1],vz=c[2]-a[2];
        double nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx,len=Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(len<1e-10)return;
        for(double[] v:new double[][]{a,b,c,d})out.addVertex(pose.last(),(float)v[0],(float)v[1],(float)v[2]).setColor(0xff000000|color).setUv(.5f,.5f).setOverlay(overlay).setLight(light).setNormal(pose.last(),(float)(nx/len),(float)(ny/len),(float)(nz/len));
    }
    static double[] v(double x,double y,double z){return new double[]{x,y,z};}
    static int shade(int c,double f){return ((int)(((c>>16)&255)*f)<<16)|((int)(((c>>8)&255)*f)<<8)|(int)((c&255)*f);}
    void slab(double[][] poly,double y,double h,int color) {
        double cx=0,cz=0;for(double[] p:poly){cx+=p[0];cz+=p[1];}cx/=poly.length;cz/=poly.length;
        for(int i=0;i<poly.length;i++){double[] a=poly[i],b=poly[(i+1)%poly.length];
            quad(v(cx,y+h,cz),v(b[0],y+h,b[1]),v(a[0],y+h,a[1]),v(a[0],y+h,a[1]),color);
            quad(v(cx,y,cz),v(a[0],y,a[1]),v(b[0],y,b[1]),v(b[0],y,b[1]),shade(color,.75));
            quad(v(a[0],y,a[1]),v(a[0],y+h,a[1]),v(b[0],y+h,b[1]),v(b[0],y,b[1]),shade(color,.85));
        }
    }
    void box(double x,double y,double z,double w,double h,double depth,int color){slab(new double[][]{{x,z},{x+w,z},{x+w,z+depth},{x,z+depth}},y,h,color);}
    static double[][] inset(double[][] poly,double scale,double cx,double cz){double[][] r=new double[poly.length][2];for(int i=0;i<poly.length;i++){r[i][0]=cx+(poly[i][0]-cx)*scale;r[i][1]=cz+(poly[i][1]-cz)*scale;}return r;}
    static double[][] rounded(double x,double z,double w,double depth,double radius){double[][] p=new double[28][2];int n=0;for(int c=0;c<4;c++){double cx=x+(c==0||c==3?radius:w-radius),cz=z+(c<2?radius:depth-radius);for(int i=0;i<7;i++){double t=Math.toRadians(180+c*90+i*15);p[n++]=new double[]{cx+Math.cos(t)*radius,cz+Math.sin(t)*radius};}}return p;}
    void bevel(double x,double y,double z,double w,double h,double depth,double radius,int color){
        double[][] outer=radius<.01?new double[][]{{x,z},{x+w,z},{x+w,z+depth},{x,z+depth}}:rounded(x,z,w,depth,radius),inner=inset(outer,.97,x+w/2,z+depth/2);
        slab(outer,y,h-.015,color);
        for(int i=0;i<outer.length;i++){int k=(i+1)%outer.length;quad(v(outer[i][0],y+h-.015,outer[i][1]),v(inner[i][0],y+h,inner[i][1]),v(inner[k][0],y+h,inner[k][1]),v(outer[k][0],y+h-.015,outer[k][1]),shade(color,1.08));}
        slab(inner,y+h-.001,.001,color);
    }
    void lathe(double x,double z,double[][] profile,int color){
        int sides=20;
        for(int j=0;j<profile.length-1;j++)for(int i=0;i<sides;i++){
            double a=i*Math.PI*2/sides,b=(i+1)*Math.PI*2/sides,y=profile[j][0],r=profile[j][1],yy=profile[j+1][0],rr=profile[j+1][1];
            quad(v(x+Math.cos(a)*r,y,z+Math.sin(a)*r),v(x+Math.cos(a)*rr,yy,z+Math.sin(a)*rr),v(x+Math.cos(b)*rr,yy,z+Math.sin(b)*rr),v(x+Math.cos(b)*r,y,z+Math.sin(b)*r),color);
        }
    }
    void beam(double x,double y,double z,double xx,double yy,double zz,double radius,int color){
        org.joml.Vector3d dir=new org.joml.Vector3d(xx-x,yy-y,zz-z).normalize();org.joml.Vector3d u=new org.joml.Vector3d(0,1,0);if(Math.abs(dir.y)>.98)u.set(1,0,0);u.cross(dir).normalize().mul(radius);org.joml.Vector3d w=new org.joml.Vector3d(dir).cross(u);
        for(int i=0;i<10;i++){double a=i*Math.PI/5,b=(i+1)*Math.PI/5;org.joml.Vector3d p=new org.joml.Vector3d(u).mul(Math.cos(a)).add(new org.joml.Vector3d(w).mul(Math.sin(a))),q=new org.joml.Vector3d(u).mul(Math.cos(b)).add(new org.joml.Vector3d(w).mul(Math.sin(b)));quad(v(x+p.x,y+p.y,z+p.z),v(x+q.x,y+q.y,z+q.z),v(xx+q.x,yy+q.y,zz+q.z),v(xx+p.x,yy+p.y,zz+p.z),color);}
    }
    static double[][] outline(double front) {
        java.util.List<double[]> p=new java.util.ArrayList<>();p.add(new double[]{-2,front});p.add(new double[]{3,front});p.add(new double[]{3,1.0});
        curve(p,3,1,2.95,1.7,1.25,1.75,1.2,2.7);
        curve(p,1.2,2.7,1.15,4.1,-2,4.25,-2,3.15);
        return p.toArray(double[][]::new);
    }
    static void curve(java.util.List<double[]> p,double x,double z,double a,double b,double c,double d,double xx,double zz){for(int i=1;i<=24;i++){double t=i/24.0,s=1-t;p.add(new double[]{s*s*s*x+3*s*s*t*a+3*s*t*t*c+t*t*t*xx,s*s*s*z+3*s*s*t*b+3*s*t*t*d+t*t*t*zz});}}
}
