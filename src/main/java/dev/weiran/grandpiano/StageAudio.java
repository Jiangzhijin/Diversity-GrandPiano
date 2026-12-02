package dev.weiran.grandpiano;

/** Constant-power stereo projection. Azimuth is relative to the listener's forward axis. */
final class StageAudio {
    record Stereo(double left, double right) {}
 record Spatial(double left,double right,int delayLeft,int delayRight,double cutoff,double wet) {}
 /** Spherical-head approximation, 18 cm ear spacing and 343 m/s speed of sound. */
 static Spatial realistic(double azimuth,double distance,double facing,double occlusion,double enclosure){
  if(!Double.isFinite(azimuth)||!Double.isFinite(distance)||!Double.isFinite(facing)||!Double.isFinite(occlusion)||!Double.isFinite(enclosure))return new Spatial(0,0,0,0,1000,0);
  double d=Math.max(0,distance),pan=Math.sin(azimuth),front=Math.cos(azimuth);
  double range=Math.max(0,1-Math.pow(d/64,4));
  double gain=range/(1+Math.pow(d/7,1.3))*Math.max(.12,Math.min(1,facing))*Math.pow(.38,Math.max(0,Math.min(3,occlusion)));
  double farEar=1-.32*Math.abs(pan);
  double left=Math.sqrt((1-pan*.75)/2)*gain*(pan>0?farEar:1),right=Math.sqrt((1+pan*.75)/2)*gain*(pan<0?farEar:1);
  int delay=(int)Math.round(44100*.18/343*Math.abs(pan));
  double cutoff=18000*Math.exp(-d*.012)*(front<0?.58:1)*Math.pow(.32,Math.max(0,Math.min(3,occlusion)));
  return new Spatial(left,right,pan>0?delay:0,pan<0?delay:0,Math.max(450,cutoff),Math.min(.28,.035+Math.max(0,Math.min(1,enclosure))*.2));
 }

    static Stereo project(double azimuth, double distance, double sourceFacingGain) {
        if (!Double.isFinite(azimuth) || !Double.isFinite(distance) || !Double.isFinite(sourceFacingGain))
            return new Stereo(0, 0);
        double gain = Math.max(0, 1 - Math.max(0, distance) / 48) * Math.max(0, Math.min(1, sourceFacingGain));
        double pan = Math.sin(azimuth);
        return new Stereo(gain * Math.sqrt((1 - pan) / 2), gain * Math.sqrt((1 + pan) / 2));
    }
}
