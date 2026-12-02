package dev.weiran.grandpiano;
/** Output-device preference is local to this client and survives game restarts. */
final class OutputMode {
 private static final java.nio.file.Path FILE=net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("grandpiano-output.properties");
 static boolean headphones=load();
 static boolean load(){try{java.util.Properties p=new java.util.Properties();if(java.nio.file.Files.exists(FILE))try(var in=java.nio.file.Files.newInputStream(FILE)){p.load(in);}return Boolean.parseBoolean(p.getProperty("headphones","false"));}catch(java.io.IOException e){return false;}}
 static void toggle(){headphones=!headphones;try{java.util.Properties p=new java.util.Properties();p.setProperty("headphones",Boolean.toString(headphones));java.nio.file.Files.createDirectories(FILE.getParent());try(var out=java.nio.file.Files.newOutputStream(FILE)){p.store(out,"Grand Piano audio output");}}catch(java.io.IOException e){e.printStackTrace();}}
 static StageAudio.Spatial adapt(StageAudio.Spatial s){return headphones?s:new StageAudio.Spatial(s.left(),s.right(),0,0,s.cutoff(),s.wet());}
}
