package dev.weiran.grandpiano;
import javax.sound.sampled.*;
import java.util.concurrent.ConcurrentHashMap;
/** Original additive piano-like voice, no external sound assets. */
final class PianoAudio {
 private static final ConcurrentHashMap<String,Voice> voices=new ConcurrentHashMap<>();
 private static boolean started;
 static volatile float masterGain=1;
 static volatile String error="";
 static class Voice {double phase;volatile double age,release=-1;volatile double left=.707,right=.707,cutoff=18000,wet=.035;volatile int delayLeft,delayRight;double filtered,smoothLeft=.707,smoothRight=.707;final double[] delay=new double[64];int cursor;final double freq,volume;boolean drum;int note;long noise=123456789;Voice(int note,int v,double gain){this.note=note;freq=440*Math.pow(2,(note-69)/12.0);volume=v/127.0*gain;}}
 static boolean active(String key){return voices.containsKey(key);}
 static void note(String key,int note,int velocity,double gain){note(key,note,velocity,gain,false);}
 static synchronized void note(String key,int note,int velocity,double gain,boolean drum){
  if(velocity==0){Voice v=voices.get(key);if(v!=null&&!v.drum)v.release=v.age;return;}
  Voice voice=new Voice(note,velocity,gain);voice.drum=drum;voices.put(key,voice);
  if(!started){started=true;Thread t=new Thread(PianoAudio::run,"Grand Piano audio");t.setDaemon(true);t.start();}
 }
 static void spatial(String key,StageAudio.Stereo mix){Voice v=voices.get(key);if(v!=null){v.left=mix.left();v.right=mix.right();}}
 static void spatial(String key,StageAudio.Spatial mix){Voice v=voices.get(key);if(v!=null){v.left=mix.left();v.right=mix.right();v.delayLeft=mix.delayLeft();v.delayRight=mix.delayRight();v.cutoff=mix.cutoff();v.wet=mix.wet();}}
 static void stop(){voices.clear();}
 static void run(){
  try(SourceDataLine line=AudioSystem.getSourceDataLine(new AudioFormat(44100,16,2,true,false))){
   line.open(new AudioFormat(44100,16,2,true,false),4096);line.start();byte[] out=new byte[1024];
   double[] echoL=new double[8192],echoR=new double[8192];int echoCursor=0;
   while(true){for(int i=0;i<256;i++){double sample=0,rightSample=0,sendL=0,sendR=0;
    for(var entry:voices.entrySet()){Voice v=entry.getValue();double release=v.release<0?1:Math.exp(-(v.age-v.release)*18);
     if(v.age>15||release<.001){voices.remove(entry.getKey(),v);continue;}
     double env=(1-Math.exp(-v.age*500))*Math.exp(-v.age*(.5+v.freq/2500))*release;
     double tone=Math.sin(v.phase)+.35*Math.sin(v.phase*2.001)*Math.exp(-v.age*2)+.15*Math.sin(v.phase*3.004)*Math.exp(-v.age*4)+.07*Math.sin(v.phase*7)*Math.exp(-v.age*9);
     if(v.drum){v.noise=v.noise*1664525+1013904223;double noise=((v.noise>>>16)&65535)/32767.5-1;boolean kick=v.note==35||v.note==36,snare=v.note==38||v.note==40;double decay=kick?7:snare?12:v.note==46||v.note==49?4:35;env=Math.exp(-v.age*decay);tone=kick?Math.sin(2*Math.PI*(48*v.age+5*(1-Math.exp(-v.age*30)))):snare?.75*noise+.25*Math.sin(v.age*2*Math.PI*185):v.note>=41&&v.note<=45?.7*Math.sin(v.age*2*Math.PI*(110+(v.note-41)*18))+.3*noise:noise*.6+Math.sin(v.age*2*Math.PI*3700)*.15;if(v.age>3){voices.remove(entry.getKey(),v);continue;}}else{double brightness=.1+v.volume*.8;tone=0;for(int h=1;h<=9;h++){double partial=Math.pow(h,-1.5)*Math.exp(-v.age*h*(.18+v.freq/9000))*Math.pow(brightness,(h-1)*.18);tone+=partial*Math.sin(v.phase*h*Math.sqrt(1+.00006*h*h));}tone+=.035*Math.sin(v.phase*.9992)*Math.exp(-v.age*.7);}
     double mono=tone*env*v.volume*.16;double alpha=1-Math.exp(-2*Math.PI*v.cutoff/44100);v.filtered+=alpha*(mono-v.filtered);v.delay[v.cursor]=v.filtered;
     v.smoothLeft+=(v.left-v.smoothLeft)*.003;v.smoothRight+=(v.right-v.smoothRight)*.003;double earL=v.delay[(v.cursor-v.delayLeft+64)%64]*v.smoothLeft,earR=v.delay[(v.cursor-v.delayRight+64)%64]*v.smoothRight;sample+=earL;rightSample+=earR;sendL+=earL*v.wet;sendR+=earR*v.wet;v.cursor=(v.cursor+1)%64;v.phase+=2*Math.PI*v.freq/44100;v.age+=1.0/44100;
    }
    double dryL=sample,dryR=rightSample;double reflectionL=echoR[(echoCursor+8192-1297)%8192]*.6+echoL[(echoCursor+8192-2293)%8192]*.4;double reflectionR=echoL[(echoCursor+8192-1499)%8192]*.6+echoR[(echoCursor+8192-2609)%8192]*.4;
    sample+=reflectionL;rightSample+=reflectionR;echoL[echoCursor]=sendL+reflectionL*.35;echoR[echoCursor]=sendR+reflectionR*.35;echoCursor=(echoCursor+1)%8192;
    short s=(short)(Math.tanh(sample)*30000*masterGain);short right=(short)(Math.tanh(rightSample)*30000*masterGain);out[i*4]=(byte)s;out[i*4+1]=(byte)(s>>8);out[i*4+2]=(byte)right;out[i*4+3]=(byte)(right>>8);
   }line.write(out,0,out.length);}
  }catch(Exception e){error=net.minecraft.network.chat.Component.translatable("piano.audio.error").getString();e.printStackTrace();started=false;voices.clear();}
 }
}
