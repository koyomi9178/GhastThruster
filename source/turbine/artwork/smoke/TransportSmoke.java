import net.fabricmc.loader.impl.launch.knot.Knot;
import net.fabricmc.api.EnvType;
import java.nio.file.*;
public class TransportSmoke {
 public static void main(String[] args){
  try {
   var k = new Knot(EnvType.CLIENT);
   k.init(new String[]{"--gameDir",Path.of(".").toAbsolutePath().normalize().toString(),"--version","26.4.1"});
   k.addToClassPath(Path.of("checks").toAbsolutePath());
   k.loadIntoTarget("checks.TransportCheck").getMethod("run").invoke(null);
   System.out.println("LOADER PASS");
   System.exit(0);
  } catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
}

