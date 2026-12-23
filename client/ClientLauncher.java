import net.fabricmc.loader.impl.launch.knot.Knot;
import net.fabricmc.api.EnvType;
import java.nio.file.*;
public class ClientLauncher {
 public static void main(String[] args) {
  try {
   var k=new Knot(EnvType.CLIENT);
   var cl=k.init(args);
   k.addToClassPath(Path.of("checks").toAbsolutePath());
   k.loadIntoTarget("checks.ClientCheck").getMethod("run",String[].class).invoke(null,(Object)args);
  } catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
}
