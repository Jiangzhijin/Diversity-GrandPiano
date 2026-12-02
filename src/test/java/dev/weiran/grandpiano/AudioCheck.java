package dev.weiran.grandpiano;
/** Run with -ea; exercises actual polyphonic audio, note-off and panic. */
public class AudioCheck {
 public static void main(String[] args)throws Exception {
  for(int n:new int[]{60,64,67})PianoAudio.note("test:"+n,n,100,1);
  Thread.sleep(700);
  for(int n:new int[]{60,64,67})PianoAudio.note("test:"+n,n,0,1);
  Thread.sleep(700);PianoAudio.stop();
  if(!PianoAudio.error.isEmpty())throw new AssertionError(PianoAudio.error);
  System.out.println("PASS: polyphonic audio device opened, chord/note-off/panic executed");
 }
}
