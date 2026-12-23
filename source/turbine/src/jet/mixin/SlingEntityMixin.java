package jet.mixin;

import com.google.common.collect.ImmutableList;
import jet.Sling;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(Entity.class)
abstract class SlingEntityMixin {
    @Shadow private ImmutableList<Entity> passengers;

    // Vanilla uses passenger order for both seats and pilot selection.
    @Inject(method="addPassenger",at=@At("RETURN"))
    private void jet$seats(Entity added,CallbackInfo ci){
        if(!((Object)this instanceof HappyGhast g)||!(added instanceof Player)||!Sling.equipped(g))return;
        Entity cargo=Sling.load(g);
        if(cargo==null||passengers.getLast()==cargo)return;
        var ordered=ImmutableList.<Entity>builder();
        for(Entity rider:passengers)if(rider!=cargo)ordered.add(rider);
        passengers=ordered.add(cargo).build();
    }
    @Inject(method="startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z",at=@At("HEAD"),cancellable=true)
    private void jet$avoidBoard(Entity target,boolean force,boolean event,CallbackInfoReturnable<Boolean> ci){
        if((Object)this instanceof Player && Sling.carried(target))ci.setReturnValue(false);
    }
    @Inject(method="positionRider(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity$MoveFunction;)V",at=@At("HEAD"),cancellable=true)
    private void jet$underRope(Entity p,Entity.MoveFunction move,CallbackInfo ci){
        if((Object)this instanceof HappyGhast g && Sling.carried(p) && p.getVehicle()==g){
            Sling.position(g,p,move);
            ci.cancel();
        }
    }
    @Inject(method="rideTick",at=@At("HEAD"),cancellable=true)
    private void jet$carriedTick(CallbackInfo ci){
        Entity cargo=(Entity)(Object)this;
        if(!Sling.carried(cargo))return;
        ci.cancel();
        Entity owner=cargo.getVehicle();
        cargo.setDeltaMovement(Vec3.ZERO);
        cargo.baseTick();
        if(cargo.getVehicle()==owner)owner.positionRider(cargo);
    }
}
