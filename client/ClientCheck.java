package checks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import jet.*;
public class ClientCheck {
 static volatile net.minecraft.world.item.crafting.display.RecipeDisplayId bookId;
 static void check(boolean ok, String msg){ if(!ok) throw new AssertionError(msg); }
 static void mark(String s){ System.out.println("GT_CHECK "+s); }
 static int fuel(ItemStack s){return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getIntOr("jet_ticks",-1);}
 static ItemStack stack(Item i){return i==null?ItemStack.EMPTY:new ItemStack(i);}
 static void test(ServerPlayer player){
  var world=player.level();
  var rm=world.getServer().getRecipeManager();
  mark("joined "+world.dimension()+" gameMode="+player.gameMode()+" loader="+net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("fabricloader").get().getMetadata().getVersion());
  var table=player.blockPosition().offset(1,0,0);
  world.setBlockAndUpdate(table,Blocks.CRAFTING_TABLE.defaultBlockState());
  Item red=Items.HARNESS.pick(DyeColor.RED);
  var pattern=new Item[]{null,Items.COPPER_INGOT,null,Items.BLAZE_ROD,red,Items.BLAZE_ROD,null,Items.FIRE_CHARGE,null};
  var input=CraftingInput.of(3,3,Arrays.stream(pattern).map(ClientCheck::stack).toList());
  var recipe=rm.getRecipeFor(RecipeType.CRAFTING,input,world).orElseThrow();
  mark("found "+recipe.id());
  check(recipe.id().toString().contains("jet:propeller"),"wrong recipe");
  for (var dye:DyeColor.values()){
   pattern[4]=Items.HARNESS.pick(dye);
   var testInput=CraftingInput.of(3,3,Arrays.stream(pattern).map(ClientCheck::stack).toList());
   var found=rm.getRecipeFor(RecipeType.CRAFTING,testInput,world).orElseThrow(()->new AssertionError("harness "+dye));
   check(found.id().equals(recipe.id()) && Steam.engine(found.value().assemble(testInput)), "color "+dye);
  }
  mark("PASS all 16 vanilla harnesses");
  pattern[4]=red;
  for(var bad:new Item[]{Items.MAGMA_CREAM,Items.WIND_CHARGE,null}){
   pattern[7]=bad;
   var wrong=CraftingInput.of(3,3,Arrays.stream(pattern).map(ClientCheck::stack).toList());
   check(rm.getRecipeFor(RecipeType.CRAFTING,wrong,world).filter(r->r.id().equals(recipe.id())).isEmpty(),"bad bottom");
  }
  pattern[7]=Items.FIRE_CHARGE;
  mark("PASS reject magma cream, wind charge, missing fire charge");
  boolean blue=!Files.exists(Path.of("charge-check"));
  var trigger=blue?Items.HARNESS.pick(DyeColor.BLUE):Items.FIRE_CHARGE;
  boolean known=player.getRecipeBook().contains(recipe.id());
  player.getInventory().setItem(0,stack(trigger));
  player.inventoryMenu.broadcastChanges();
  check(player.getRecipeBook().contains(recipe.id()),"recipe unlock "+trigger);
  mark("PASS recipe book "+trigger+" known before="+known);
  player.getInventory().setItem(0,ItemStack.EMPTY);
  if(blue && !known)pattern[4]=Items.HARNESS.pick(DyeColor.BLUE);
  var block=world.getBlockState(table);
  if(known){
   for(int i=0;i<9;i++)player.getInventory().setItem(i,stack(pattern[i]));
   player.inventoryMenu.broadcastChanges();
   rm.listDisplaysForRecipe(recipe.id(),entry->bookId=entry.id());
   check(bookId!=null,"recipe book display missing");
  }
  player.openMenu(block.getMenuProvider(world,table));
  var menu=(CraftingMenu)player.containerMenu;
  if(known){menu.broadcastChanges();return;}
  for(int i=0;i<9;i++) if(pattern[i]!=null)menu.getSlot(i+1).set(stack(pattern[i]));
  var result=menu.getResultSlot().getItem();
  mark("workbench result "+result+" "+result.getHoverName().getString()+" "+result.get(DataComponents.ITEM_MODEL));
  check(Steam.engine(result)&&result.getCount()==1&&fuel(result)==0,"workbench output");
  menu.broadcastChanges();
 }
 static void finish(ServerPlayer player){
  var world=player.level();
  var menu=(CraftingMenu)player.containerMenu;
  var engine=menu.getCarried();
  check(Steam.engine(engine)&&menu.getResultSlot().getItem().isEmpty(),"pick up output");
  for(int i=1;i<=9;i++) check(menu.getSlot(i).getItem().isEmpty(),"item not consumed "+i);
  menu.setCarried(ItemStack.EMPTY);
  player.closeContainer();
  mark("PASS 3x3 pickup, ingredients consumed");
  var g=EntityTypes.HAPPY_GHAST.create(world,EntitySpawnReason.COMMAND);
  g.setNoAi(true);g.setNoGravity(true);g.setPos(player.getX(),player.getY()+1,player.getZ()+4);
  check(world.addFreshEntity(g),"spawn ghast");
  player.setItemInHand(InteractionHand.MAIN_HAND,engine);
  player.interactOn(g,InteractionHand.MAIN_HAND,Vec3.ZERO);
  var body=g.getItemBySlot(EquipmentSlot.BODY);
  check(Steam.engine(body),"equip failed");
  player.setItemInHand(InteractionHand.MAIN_HAND,stack(Items.COAL));
  player.interactOn(g,InteractionHand.MAIN_HAND,Vec3.ZERO);
  check(fuel(body)==1600&&player.getMainHandItem().isEmpty(),"coal "+fuel(body));
  player.setShiftKeyDown(true);player.setItemInHand(InteractionHand.MAIN_HAND,stack(Items.LADDER));
  player.interactOn(g,InteractionHand.MAIN_HAND,Vec3.ZERO);
  body=g.getItemBySlot(EquipmentSlot.BODY);
  check(Rope.enabled(body)&&player.getMainHandItem().isEmpty()&&fuel(body)==1600,"install rope");
  var saved=g.position();
  g.setYRot(0);
  g.setPos(player.getX(),player.getY()+3,player.getZ()+Rope.BACK);
  player.setShiftKeyDown(false);
  check(Rope.contains(g,player)&&player.onClimbable(),"grab rope");
  player.setShiftKeyDown(true);
  check(!player.onClimbable(),"release rope");
  g.setPos(saved);
  mark("PASS climbable, sneak release");
  player.setItemInHand(InteractionHand.MAIN_HAND,stack(Items.SHEARS));
  player.interactOn(g,InteractionHand.MAIN_HAND,Vec3.ZERO);
  body=g.getItemBySlot(EquipmentSlot.BODY);
  check(!Rope.enabled(body)&&Steam.engine(body)&&fuel(body)==1600,"remove rope");
  mark("PASS equipped, coal +1600, installed and removed rope");
  player.setShiftKeyDown(false);player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
  check(player.startRiding(g,true,false),"ride");
  player.setLastClientInput(new Input(true,false,false,false,false,false,false));
  Steam.tick(g);
  check(fuel(body)==1599,"throttle "+fuel(body));
  player.setLastClientInput(new Input(false,false,false,false,false,false,false));
  Steam.tick(g);
  check(fuel(body)==1599,"idle");
  player.stopRiding();
  player.setItemInHand(InteractionHand.MAIN_HAND,stack(Items.SHEARS));
  player.interactOn(g,InteractionHand.MAIN_HAND,Vec3.ZERO);
  check(g.getItemBySlot(EquipmentSlot.BODY).isEmpty(),"detach");
  mark("PASS throttle, idle, remove engine");
  player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
  g.discard();
 }
 static void watch(){
  Minecraft m=null;
  try{
   for(int i=0;i<800;i++){m=Minecraft.getInstance();if(m!=null&&m.isGameLoadFinished())break; Thread.sleep(100);}
   check(m!=null&&m.isGameLoadFinished(),"title timeout");
   var mc=m;
   Thread.sleep(800);
   mc.submit(()->{
    mark("client loaded screen="+mc.gui.screen()+" gameDir="+mc.gameDirectory);
    check(mc.gameDirectory.toPath().toAbsolutePath().normalize().equals(Path.of(".").toAbsolutePath().normalize()),"not isolated");
    mc.options.pauseOnLostFocus=false;
    mc.options.renderDistance().set(4);
    var flow=mc.createWorldOpenFlows();
    String id="ThrusterTest";
    if(mc.getLevelSource().levelExists(id)){
     mark("reopen test world");
     flow.openWorld(id,()->mark("world open aborted"));
    }else{
     mark("create test world");
     flow.createFreshLevel(id,new LevelSettings(id,GameType.SURVIVAL,LevelSettings.DifficultySettings.DEFAULT,true,WorldDataConfiguration.DEFAULT),
      new WorldOptions(10778L,false,false),WorldPresets::createNormalWorldDimensions,new TitleScreen());
    }
   }).get(55,TimeUnit.SECONDS);
   boolean joined=false;
   for(int i=0;i<270;i++){
    if(mc.submit(()->mc.player!=null&&mc.level!=null&&mc.getSingleplayerServer()!=null&&mc.gui.screen()==null).get(35,TimeUnit.SECONDS)){joined=true;break;}
    if(i%20==0) mark("waiting for level "+mc.gui.screen());
    Thread.sleep(200);
   }
   check(joined,"not in world");
   Thread.sleep(4100);
   var server=mc.getSingleplayerServer();
   server.submit(()->test(server.getPlayerList().getPlayers().getFirst())).get(25,TimeUnit.SECONDS);
   if(bookId!=null){
    Thread.sleep(550);
    mc.submit(()->{
     var menu=(CraftingMenu)mc.player.containerMenu;
     mc.gameMode.handlePlaceRecipe(menu.containerId,bookId,false);
     mark("sent recipe book auto-fill");
    }).get(10,TimeUnit.SECONDS);
   }
   Thread.sleep(2300);
   mc.submit(()->{
    var menu=(CraftingMenu)mc.player.containerMenu;
    check(Steam.engine(menu.getResultSlot().getItem()),"result missing client-side");
    if(bookId!=null)mark("PASS client auto-fill from recipe book");
    mark("PASS synchronized to client "+menu.getResultSlot().getItem().getHoverName().getString());
    net.minecraft.client.Screenshot.grab(mc,false);
   }).get(10,TimeUnit.SECONDS);
   Thread.sleep(1300);
   mc.submit(()->{
    var menu=(CraftingMenu)mc.player.containerMenu;
    mc.gameMode.handleContainerInput(menu.containerId,0,0,ContainerInput.PICKUP,mc.player);
   }).get(10,TimeUnit.SECONDS);
   Thread.sleep(500);
   server.submit(()->finish(server.getPlayerList().getPlayers().getFirst())).get(25,TimeUnit.SECONDS);
   Thread.sleep(900);
   mc.submit(()->mc.disconnectWithSavingScreen()).get(25,TimeUnit.SECONDS);
   mark("PASS client world saved");
   Files.writeString(Path.of("PASS.txt"),"Integrated server + workbench + equipment PASS");
  }catch(Throwable e){e.printStackTrace();mark("FAILED "+e);}
  finally{ if(m!=null){ Minecraft current=m; current.execute(()->current.stop()); }else System.exit(3); }
 }
 public static void run(String[] args){
  var t=new Thread(ClientCheck::watch,"GT-test");t.setDaemon(true);t.start();
  var timeout=new Thread(()->{try{Thread.sleep(150000);}catch(Exception e){}Runtime.getRuntime().halt(9);},"GT-timeout");timeout.setDaemon(true);timeout.start();
  net.minecraft.client.main.Main.main(args);
 }
}
