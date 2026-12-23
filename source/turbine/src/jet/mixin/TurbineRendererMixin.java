package jet.mixin;

import jet.Steam;
import jet.client.Rotor;
import jet.client.TurbineLayer;
import java.util.WeakHashMap;
import net.minecraft.client.model.animal.ghast.HappyGhastModel;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.HappyGhastRenderState;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HappyGhastRenderer.class)
abstract class TurbineRendererMixin extends AgeableMobRenderer<HappyGhast,HappyGhastRenderState,HappyGhastModel> {
 protected TurbineRendererMixin(EntityRendererProvider.Context ctx,HappyGhastModel a,HappyGhastModel b,float shadow){
  super(ctx,a,b,shadow);
 }
 @Unique private WeakHashMap<HappyGhast,Rotor> jet$motions;
 @Inject(method="<init>",at=@At("RETURN"))
 private void jet$install(EntityRendererProvider.Context ctx,CallbackInfo ci){
  jet$motions=new WeakHashMap<>();
  addLayer(new TurbineLayer(this));
 addLayer(new jet.client.RopeLayer(this));
 }
 @Inject(method="extractRenderState(Lnet/minecraft/world/entity/animal/happyghast/HappyGhast;Lnet/minecraft/client/renderer/entity/state/HappyGhastRenderState;F)V",at=@At("RETURN"))
 private void jet$update(HappyGhast g,HappyGhastRenderState state,float partial,CallbackInfo ci){
  Rotor.View view=(Rotor.View)state;
  ((jet.client.RopeLayer.View)state).jet$length((float)jet.Sling.length(g));
  view.jet$setPose(null);
  if(state.isBaby||!Steam.engine(state.bodyItem)){
   jet$motions.remove(g);
   return;
  }
  var a=g.getAttribute(Attributes.FLYING_SPEED);
  boolean active=state.isRidden && a!=null && a.hasModifier(Steam.ID);
  var motion=jet$motions.get(g);
  if(motion==null){motion=new Rotor();jet$motions.put(g,motion);}
  view.jet$setPose(motion.sample(state.ageInTicks,active));
 }
}
