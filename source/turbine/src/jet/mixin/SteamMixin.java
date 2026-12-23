package jet.mixin;
import jet.Steam;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(HappyGhast.class)
abstract class SteamMixin {
 @Inject(method="tick",at=@At("HEAD"))
 private void jet$tick(CallbackInfo ci){Steam.tick((HappyGhast)(Object)this);}
 @Inject(method="canAddPassenger",at=@At("HEAD"),cancellable=true)
 private void jet$keepSeats(net.minecraft.world.entity.Entity added,CallbackInfoReturnable<Boolean> ci){
  var g=(HappyGhast)(Object)this;
  if(added instanceof Player && jet.Sling.equipped(g) && jet.Sling.load(g)!=null)
   ci.setReturnValue(g.getPassengers().size()<5);
 }
 @Inject(method="mobInteract",at=@At("HEAD"),cancellable=true)
 private void jet$interact(Player p,InteractionHand hand,CallbackInfoReturnable<InteractionResult> ci){
  var g=(HappyGhast)(Object)this;
  var s=g.getItemBySlot(EquipmentSlot.BODY);
  var held=p.getItemInHand(hand);
 if(held.is(net.minecraft.world.item.Items.SHEARS) && jet.Sling.equipped(g) && jet.Sling.load(g)!=null){
  if(p instanceof ServerPlayer sp)sp.sendOverlayMessage(net.minecraft.network.chat.Component.literal("请先降落并用拴绳卸下载具，再拆绳梯"));
  ci.setReturnValue(InteractionResult.SUCCESS);return;
 }
 if(jet.Rope.handles(g,p,held)){
  if(p instanceof ServerPlayer sp)jet.Rope.interact(g,sp,held);
  ci.setReturnValue(InteractionResult.SUCCESS);return;
 }
  if(!Steam.engine(s)||!(held.has(DataComponents.COOKING_FUEL)||(held.isEmpty()&&p.isShiftKeyDown())))return;
  if(p instanceof ServerPlayer sp)Steam.interact(g,sp,s,held);
  ci.setReturnValue(InteractionResult.SUCCESS);
 }
}
