package jet;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.*;
import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.*;
import net.minecraft.core.component.DataComponents;
import java.nio.file.*;
class Test {
 public static void main(String[] args) throws Exception {
  net.minecraft.SharedConstants.tryDetectVersion();
  net.minecraft.server.Bootstrap.bootStrap();
  var lookup=net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
  for(var pending:BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(lookup)) pending.apply();
  var ops=lookup.createSerializationContext(JsonOps.INSTANCE);
  var json=JsonParser.parseString(Files.readString(Path.of("resources/data/jet/recipe/propeller.json")));
  net.minecraft.advancements.Advancement.CODEC.parse(ops,JsonParser.parseString(Files.readString(Path.of("resources/data/jet/advancement/recipes/propeller.json")))).getOrThrow();
  var recipe=(ShapedRecipe)Recipe.DIRECT_CODEC.parse(ops,json).getOrThrow();
  var input=CraftingInput.of(3,3,java.util.List.of(
    ItemStack.EMPTY,new ItemStack(Items.COPPER_INGOT),ItemStack.EMPTY,
    new ItemStack(Items.BLAZE_ROD),new ItemStack(Items.HARNESS.pick(DyeColor.RED)),new ItemStack(Items.BLAZE_ROD),
    ItemStack.EMPTY,new ItemStack(Items.FIRE_CHARGE),ItemStack.EMPTY));
  var item=recipe.assemble(input);
  if(!Steam.engine(item)||Steam.read(item)!=0||item.getCount()!=1)throw new AssertionError("invalid crafted engine");
  var ordinary=new ItemStack(item.getItem());
  if(Steam.engine(ordinary)||!Steam.MODEL.equals(item.get(DataComponents.ITEM_MODEL)))throw new AssertionError("wrong engine detection");
  var prior=(ShapedRecipe)Recipe.DIRECT_CODEC.parse(ops,JsonParser.parseString(Files.readString(Path.of("../steam/resources/data/jet/recipe/propeller.json")))).getOrThrow();
  var oldSteam=prior.assemble(CraftingInput.EMPTY);
  if(!Steam.load(oldSteam,768))throw new AssertionError();
  Steam.migrate(oldSteam);
  if(!Steam.MODEL.equals(oldSteam.get(DataComponents.ITEM_MODEL))||Steam.read(oldSteam)!=768)throw new AssertionError("upgrade failed");
  for(int yaw=0;yaw<360;yaw+=15){
   var l=Mount.nozzle(yaw,1,-1);var r=Mount.nozzle(yaw,1,1);
   if(Math.abs(l.distanceTo(r)-1.6)>1e-5||Math.abs(l.y-2.3)>1e-5)throw new AssertionError();
  }
  var motion=new jet.client.Rotor();
  if(motion.sample(0,false).radians()!=0||motion.sample(20,true).radians()<=0)throw new AssertionError();
  for(int i=21;i<80;i++)motion.sample(i,false);
  if(motion.sample(80,false).radians()!=motion.sample(81,false).radians())throw new AssertionError("coast failed");
  try(var reader=Files.newBufferedReader(Path.of("resources/assets/ghast_thruster/models/item/twin.json"))){
   net.minecraft.client.resources.model.cuboid.CuboidModel.fromStream(reader);
  }
  var a=new AttributeInstance(Attributes.FLYING_SPEED, x->{});
  a.setBaseValue(.05);
  var go=new Input(true,false,false,false,false,false,false);
  var idle=new Input(false,false,false,false,false,false,false);
  if(!Steam.engine(item)||Steam.drive(item,go,a)||a.getValue()!=.05)throw new AssertionError();
  if(!Steam.load(item,1600)||Steam.load(item,Steam.CAP)||Steam.load(item,-1))throw new AssertionError();
  if(Steam.drive(item,idle,a)||Steam.read(item)!=1600)throw new AssertionError();
  if(!Steam.drive(item,go,a)||Math.abs(Math.pow(a.getValue()/.05,2)-2)>1e-6)throw new AssertionError();
  var saved=ItemStack.CODEC.encodeStart(ops,item).getOrThrow();
  var reloaded=ItemStack.CODEC.parse(ops,saved).getOrThrow();
  if(Steam.drive(reloaded,null,a)||Steam.read(reloaded)!=1599||a.getValue()!=.05)throw new AssertionError();
  for(int i=0;i<1599;i++)if(!Steam.drive(reloaded,go,a))throw new AssertionError();
  if(Steam.drive(reloaded,go,a)||a.getValue()!=.05||Steam.read(reloaded)!=0)throw new AssertionError();
  var old=(ShapedRecipe)Recipe.DIRECT_CODEC.parse(ops,JsonParser.parseString(Files.readString(Path.of("../src/data/jet/recipe/propeller.json")))).getOrThrow();
  var previous=old.assemble(CraftingInput.EMPTY);
  if(!Steam.engine(previous)) throw new AssertionError();
  Steam.migrate(previous);
  if(!Steam.engine(previous)||!previous.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().isEmpty()||!previous.get(DataComponents.EQUIPPABLE).canBeSheared())throw new AssertionError();
  for(var fuel:java.util.List.of(Items.COAL,Items.CHARCOAL,Items.LAVA_BUCKET,Items.OAK_PLANKS)){
   System.out.println(fuel+" "+fuel.components().get(DataComponents.COOKING_FUEL).burnTime());
  }
  if(Items.LAVA_BUCKET.getCraftingRemainder().create().getItem()!=Items.BUCKET)throw new AssertionError();
  new Steam.Burner(net.minecraft.core.BlockPos.ZERO);
  System.out.println("PASS");
  System.exit(0);
 }
}
