package jet;
import net.minecraft.world.phys.Vec3;

/** The same dimensions drive the render layer and the two particle emitters. */
public final class Mount {
 public static final float UNIT=.08f, BACK=2.56f, AXIS_HEIGHT=2.30f, AXIS_X=10, AXIS_Y=9;
 public static Vec3 nozzle(float yawDegrees,float scale,int side) {
  double yaw=Math.toRadians(yawDegrees);
  double sideOffset=side*AXIS_X*UNIT*scale, back=(BACK+10*UNIT)*scale;
  return new Vec3(back*Math.sin(yaw)+sideOffset*Math.cos(yaw),AXIS_HEIGHT*scale,
                   -back*Math.cos(yaw)+sideOffset*Math.sin(yaw));
 }
 private Mount(){}
}
