package jet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;

public final class Steam {
 static final Identifier LEGACY=Identifier.parse("jet:thrust");
 public static final Identifier ID=Identifier.parse("ghast_thruster:steam");
 static final AttributeModifier BOOST=new AttributeModifier(ID,Math.sqrt(2)-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
 static final Identifier MODEL=Identifier.parse("ghast_thruster:twin");
 static final int CAP=72000;
 // Ask the game's furnace for the burn duration, including world-specific overrides.
 static final class Burner extends FurnaceBlockEntity {
  Burner(BlockPos pos){super(pos,Blocks.FURNACE.defaultBlockState());}
  int duration(ServerLevel world,ItemStack fuel){return getBurnDuration(world,fuel);}
 }
 public static boolean engine(ItemStack s){
  if(s.isEmpty())return false;
  if(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getIntOr("jet_steam",0)==1)return true;
  var mods=s.get(DataComponents.ATTRIBUTE_MODIFIERS);
  return mods!=null && mods.modifiers().stream().anyMatch(e->e.modifier().id().equals(LEGACY));
 }
 static int read(ItemStack s){
  return Math.clamp(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getIntOr("jet_ticks",0),0,CAP);
 }
 static void write(ItemStack s,int ticks){
  CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.putInt("jet_steam",1);t.putInt("jet_ticks",ticks);});
 }
 static void migrate(ItemStack s){
  if (!MODEL.equals(s.get(DataComponents.ITEM_MODEL))) {
   s.set(DataComponents.ITEM_MODEL,MODEL);
   s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE,false);
   s.set(DataComponents.ITEM_NAME,Component.literal("乐魂推进器 · 双涡轮").withStyle(net.minecraft.ChatFormatting.AQUA));
  }
  var mods=s.get(DataComponents.ATTRIBUTE_MODIFIERS);
  if(mods==null||mods.modifiers().stream().noneMatch(e->e.modifier().id().equals(LEGACY)))return;
  s.set(DataComponents.ATTRIBUTE_MODIFIERS,new ItemAttributeModifiers(mods.modifiers().stream().filter(e->!e.modifier().id().equals(LEGACY)).toList()));
  s.set(DataComponents.LORE,new ItemLore(java.util.List.of(Component.literal("手持熔炉燃料右键加料 · 潜行空手右键查看余量"))));
  write(s,read(s));
 }
 static boolean load(ItemStack s,int duration){
  int n=read(s);
  if(duration<=0||duration>CAP-n)return false;
  write(s,n+duration);return true;
 }
 static void show(ServerPlayer p,int n){
  int seconds=(n+19)/20;
  p.sendOverlayMessage(Component.literal(n==0?"§7蒸汽耗尽 · 普通飞行":"§6蒸汽推进器 §f"+seconds/60+" 分 "+seconds%60+" 秒 §7/ 60 分"));
 }
 public static void interact(HappyGhast g,ServerPlayer p,ItemStack s,ItemStack fuel){
  migrate(s);
  if(fuel.isEmpty()){show(p,read(s));return;}
  ServerLevel world=(ServerLevel)g.level();
  int duration=new Burner(g.blockPosition()).duration(world,fuel);
  if(!load(s,duration)){p.sendOverlayMessage(Component.literal(duration<=0?"燃料无效":"剩余容量不足，燃料已保留"));return;}
  if(!p.isCreative()){
   var rest=fuel.getItem().getCraftingRemainder();
   fuel.shrink(1);
   if(rest!=null){var out=rest.create();if(!p.addItem(out))p.spawnAtLocation(world,out);}
  }
  show(p,read(s));
  world.sendParticles(ParticleTypes.SMOKE,g.getX(),g.getY(0.95),g.getZ(),9,0.45,0.2,0.45,0.03);
 }
 static boolean drive(ItemStack s,Input i,AttributeInstance a){
  int n=read(s);
  boolean active=n>0 && i!=null && (i.forward()||i.backward()||i.left()||i.right()||i.jump());
  if(active){
   if(!a.hasModifier(ID))a.addTransientModifier(BOOST);
   write(s,n-1);
  }else if(a.hasModifier(ID))a.removeModifier(ID);
  return active;
 }
 public static void tick(HappyGhast g){
  if(!(g.level() instanceof ServerLevel world))return;
  var a=g.getAttribute(Attributes.FLYING_SPEED);
  if(a==null)return;
  var s=g.getItemBySlot(EquipmentSlot.BODY);
  if(!engine(s)){if(a.hasModifier(ID))a.removeModifier(ID);return;}
  migrate(s);
  var p=g.getControllingPassenger() instanceof ServerPlayer driver?driver:null;
  if(drive(s,p==null?null:p.getLastClientInput(),a)){
   int n=read(s);
   if(n%20==0)show(p,n);
   if(n%4==0){
    for(int side=-1;side<=1;side+=2) {
     var nozzle=Mount.nozzle(g.yBodyRot,g.getScale(),side);
     double angle=Math.toRadians(g.yBodyRot);
     world.sendParticles(ParticleTypes.CLOUD,g.getX()+nozzle.x,g.getY()+nozzle.y,g.getZ()+nozzle.z,
                         0,Math.sin(angle),.08,-Math.cos(angle),.19);
    }
   }
  }
 }
}
