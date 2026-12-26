import net.fabricmc.loader.impl.launch.knot.Knot;
import net.fabricmc.api.EnvType;
public class Check {
 public static void main(String[] args) {
  try {
   var knot = new Knot(EnvType.CLIENT);
   var cl=knot.init(new String[]{"--gameDir",System.getProperty("user.dir"),"--version","26.3"});
   knot.addToClassPath(java.nio.file.Path.of("classes").toAbsolutePath());
   Class.forName("Replay",true,cl).getMethod("main",String[].class).invoke(null,(Object)args);
   System.out.println("KNOT OK");System.exit(0);
  } catch(Throwable e) {e.printStackTrace();System.exit(1);}
 }
}
