package jet.client;

/** Integrated angular velocity in radians per tick, sampled at render time. */
public final class Rotor {
 private float last=Float.NaN, angular, angle;
 public record Snapshot(float radians,boolean powered){}
 public Snapshot sample(float time,boolean moving){
  float dt=Float.isFinite(last)?Math.clamp(time-last,0f,10f):0;
  last=time;
  float target=moving?.50f:0f, tau=moving?2.4f:3.1f;
  float decay=(float)Math.exp(-dt/tau);
  angle=(angle+dt*target+(angular-target)*tau*(1-decay))%(float)(2*Math.PI);
  angular=target+(angular-target)*decay;
  return new Snapshot(angle,moving);
 }
 public interface View {
  Snapshot jet$pose();
  void jet$setPose(Snapshot s);
 }
}
