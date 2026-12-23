package jet.mixin;
import jet.Rope;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LocalPlayer.class)
public abstract class RopePlayerMixin {
@Unique private HappyGhast jet$ropeGhast;
@Unique private Vec3 jet$ropeAnchor;
@Unique private boolean jet$ropeReleased;
@Inject(method="tick", at=@At("HEAD"))
private void jet$climb(CallbackInfo ci) {
LocalPlayer p=(LocalPlayer)(Object)this;
var keys=Minecraft.getInstance().options;
if (p.isPassenger() || keys.keyShift.isDown()) {
    if (p.isPassenger()) jet$ropeReleased = false;
    else if (jet$ropeGhast != null) jet$ropeReleased = true;
    jet$ropeGhast = null; jet$ropeAnchor = null; jet$ropePosition = null; return;
}
if (jet$ropeReleased) {
    boolean inside = false;
    for (HappyGhast g : p.level().getEntitiesOfClass(HappyGhast.class, p.getBoundingBox().inflate(10.0))) {
        if (Rope.contains(g, p)) { inside = true; break; }
    }
    if (!inside) jet$ropeReleased = false;
    return;
}
if(jet$ropeGhast!=null && !jet$ropeGhast.isRemoved() && jet$ropeAnchor!=null && jet$ropePosition!=null) {
Vec3 a=Rope.anchor(jet$ropeGhast), d=a.subtract(jet$ropeAnchor);
Vec3 walked=p.position().subtract(jet$ropePosition);
if(d.lengthSqr()<4.0 && walked.lengthSqr()<4.0)
p.move(MoverType.SELF,new Vec3(d.x-walked.x,d.y,d.z-walked.z));
}
HappyGhast found=null;
for(HappyGhast g:p.level().getEntitiesOfClass(HappyGhast.class,p.getBoundingBox().inflate(10.0))) {
if(Rope.contains(g,p)) { found=g; break; }
}
jet$ropeGhast=found;
jet$ropeAnchor=found==null?null:Rope.anchor(found);
jet$ropePosition=found==null?null:p.position();
if(found==null) return;
double y=keys.keyUp.isDown()||keys.keyJump.isDown()?0.2:keys.keyDown.isDown()?-0.2:0.0;
if((p.getY()>=jet$ropeAnchor.y+0.4 && y>0) || (p.getY()<=jet$ropeAnchor.y-jet.Sling.length(found)+0.1 && y<0)) y=0;
p.setDeltaMovement(0,y,0);
p.resetFallDistance();
}
@Unique private Vec3 jet$ropePosition;
}