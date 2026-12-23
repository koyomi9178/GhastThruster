package jet.mixin;

import jet.client.Rotor;
import net.minecraft.client.renderer.entity.state.HappyGhastRenderState;
import org.spongepowered.asm.mixin.*;

@Mixin(HappyGhastRenderState.class)
abstract class TurbineStateMixin implements Rotor.View, jet.client.RopeLayer.View {
 @Unique private float jet$length;
 public void jet$length(float value){jet$length=value;}
 public float jet$length(){return jet$length;}
 @Unique private Rotor.Snapshot jet$motion;
 public Rotor.Snapshot jet$pose(){return jet$motion;}
 public void jet$setPose(Rotor.Snapshot s){jet$motion=s;}
}
