package jet.mixin;
import jet.Rope;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public abstract class RopeClimbMixin {
@Inject(method="onClimbable", at=@At("HEAD"), cancellable=true)
private void jet$ropeClimb(CallbackInfoReturnable<Boolean> cir) {
if(!((Object)this instanceof Player p) || p.isShiftKeyDown()) return;
for(HappyGhast g : p.level().getEntitiesOfClass(HappyGhast.class,p.getBoundingBox().inflate(10.0))) {
if(Rope.contains(g,p)) { cir.setReturnValue(true); return; }
}
}
}