package dev.weiran.grandpiano;
import javax.sound.midi.*;
import java.util.*;
final class MidiInput {
 static String tr(String key,Object... args){return net.minecraft.network.chat.Component.translatable(key,args).getString();}
 static MidiDevice device;static Transmitter transmitter;static int selected=-1;static String status=tr("piano.midi.off");
 static List<MidiDevice.Info> inputs(){return Arrays.stream(MidiSystem.getMidiDeviceInfo()).filter(i->{try{MidiDevice d=MidiSystem.getMidiDevice(i);return d.getMaxTransmitters()!=0&&!(d instanceof Sequencer)&&!(d instanceof Synthesizer);}catch(Exception e){return false;}}).toList();}
 static void close(){if(transmitter!=null)transmitter.close();if(device!=null)device.close();transmitter=null;device=null;}
 static void cycle(){close();ClientPiano.panic();var all=inputs();selected++;if(selected>=all.size()){selected=-1;status=tr(all.isEmpty()?"piano.midi.none":"piano.midi.off");return;}
  try{device=MidiSystem.getMidiDevice(all.get(selected));device.open();transmitter=device.getTransmitter();transmitter.setReceiver(new Receiver(){public void close(){}public void send(MidiMessage msg,long stamp){
   if(msg instanceof ShortMessage m){int cmd=m.getCommand(),n=m.getData1(),v=m.getData2();
    net.minecraft.client.Minecraft.getInstance().execute(()->{if(cmd==ShortMessage.NOTE_ON)ClientPiano.input(n,v);else if(cmd==ShortMessage.NOTE_OFF)ClientPiano.input(n,0);else if(cmd==ShortMessage.CONTROL_CHANGE&&n==64)ClientPiano.sustain(v>=64);else if(cmd==ShortMessage.CONTROL_CHANGE&&(n==120||n==123))ClientPiano.panic();});
   }
  }});status=tr("piano.midi.connected",all.get(selected).getName());}catch(Exception e){close();selected=-1;status=tr("piano.midi.error");e.printStackTrace();}
 }
}
