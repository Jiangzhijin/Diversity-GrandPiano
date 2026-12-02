package dev.weiran.grandpiano;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;
/** Polls GLFW's platform gamepad mappings; no separate controller mod is needed. */
final class DrumController {
 static final int[] NOTES={38,42,45,49,46,51,-1,-1,-1,47,50,36,38,42,46,36,38};
 static final boolean[] previous=new boolean[17];static int device=-1;static String name="";
 static void poll(){
  if(!ClientPiano.drums()){reset();return;}int found=-1;for(int i=GLFW.GLFW_JOYSTICK_1;i<=GLFW.GLFW_JOYSTICK_LAST;i++)if(GLFW.glfwJoystickIsGamepad(i)){if(found<0)found=i;String product=GLFW.glfwGetJoystickName(i);if(product!=null&&(product.toLowerCase(java.util.Locale.ROOT).contains("dualsense")||product.toLowerCase(java.util.Locale.ROOT).contains("ps5"))){found=i;break;}}
  if(found!=device){reset();device=found;name=found<0?"":GLFW.glfwGetJoystickName(found);}if(device<0)return;
  try(GLFWGamepadState state=GLFWGamepadState.calloc()){if(!GLFW.glfwGetGamepadState(device,state)){reset();return;}
   int[] notes={38,42,45,49,46,51,-1,-1,-1,47,50,36,38,42,46};
   for(int i=0;i<15;i++){boolean down=state.buttons(i)==GLFW.GLFW_PRESS;if(down!=previous[i]){if(notes[i]>=0)ClientPiano.input(notes[i],down?110:0);else if(down&&i==6)PianoScreen.togglePanel();else if(down&&i==7&&net.minecraft.client.Minecraft.getInstance().screen instanceof PianoScreen screen)screen.onClose();previous[i]=down;}}
   for(int i=0;i<2;i++){boolean down=state.axes(i==0?GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER:GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER)>.15f;int n=i==0?36:38;if(down!=previous[15+i]){ClientPiano.input(n,down?120:0);previous[15+i]=down;}}
  }
 }
 static void reset(){for(int i=0;i<previous.length;i++){if(previous[i]&&NOTES[i]>=0)ClientPiano.input(NOTES[i],0);previous[i]=false;}device=-1;name="";}
}
