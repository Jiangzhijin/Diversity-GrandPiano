package dev.weiran.grandpiano;
public final class StageAudioCheck {
 public static void main(String[] args) {
  var center=StageAudio.project(0,0,1);var right=StageAudio.project(Math.PI/2,0,1);var left=StageAudio.project(-Math.PI/2,0,1);
  if(Math.abs(center.left()-center.right())>1e-9||right.right()<.999||right.left()>1e-7||left.left()<.999||left.right()>1e-7)throw new AssertionError("stereo projection");
  var far=StageAudio.project(0,48,1);if(far.left()!=0||far.right()!=0)throw new AssertionError("distance attenuation");
  var invalid=StageAudio.project(Double.NaN,0,1);if(invalid.left()!=0||invalid.right()!=0)throw new AssertionError("invalid geometry");
  var near=StageAudio.realistic(0,2,1,0,0);var blocked=StageAudio.realistic(0,2,1,2,1);var ear=StageAudio.realistic(Math.PI/2,2,1,0,0);var rear=StageAudio.realistic(Math.PI,2,1,0,0);if(blocked.left()>=near.left()||blocked.cutoff()>=near.cutoff()||blocked.wet()<=near.wet()||ear.delayLeft()<=0||ear.delayRight()!=0||rear.cutoff()>=near.cutoff())throw new AssertionError("binaural/obstruction/reverb");
  System.out.println("PASS: stereo geometry, constant-power center, attenuation and invalid input");
 }
}
