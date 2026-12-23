package jet.mixin;

import jet.Sling;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class SlingUseMixin {
    @Inject(method="interactOn",at=@At("HEAD"),cancellable=true)
    private void jet$hook(Entity e,InteractionHand hand,Vec3 hit,CallbackInfoReturnable<InteractionResult> ci){
        Player p=(Player)(Object)this;
        if(p.isSpectator()||!p.isShiftKeyDown()||!p.getItemInHand(hand).is(Items.LEAD))return;
        HappyGhast g;
        Entity load;
        if(e instanceof HappyGhast ghast && Sling.equipped(ghast)) {
            g=ghast;load=Sling.load(g);
        } else if(Sling.supports(e)) {
            load=e;
            g=e.getVehicle() instanceof HappyGhast owner && Sling.equipped(owner)?owner:Sling.nearest(e);
            if(g==null)return;
        } else return;
        if(!p.level().isClientSide()) Sling.toggle(p,g,load);
        ci.setReturnValue(InteractionResult.SUCCESS);
    }
}
