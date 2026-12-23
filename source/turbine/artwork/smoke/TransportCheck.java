package checks;
import java.util.*;
import java.nio.file.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import jet.*;
public class TransportCheck {
 static ServerLevel world;
 static Player player(){
  Player p=new Player(world,new GameProfile(UUID.randomUUID(),"CargoTest")){
   public GameType gameMode(){return GameType.SURVIVAL;}
   public void sendOverlayMessage(net.minecraft.network.chat.Component c){System.out.println("HUD "+c.getString());}
  };
  p.setShiftKeyDown(true);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.LEAD));
  p.setPos(8,100,6);
  return p;
 }
 static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 static <T extends Entity>T spawn(EntityType<T> t,double x,double y,double z){
  T e=t.create(world,EntitySpawnReason.COMMAND);
  e.setPos(x,y,z);e.setYRot(0);e.setOldPosAndRot();
  check(world.addFreshEntity(e),"spawn "+t);
  return e;
 }
 static void use(Player p,Entity target){
  p.interactOn(target,InteractionHand.MAIN_HAND,Vec3.ZERO);
 }
 static HappyGhast ghast(){
  var g=spawn(EntityTypes.HAPPY_GHAST,8,103,8);
  var item=new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:red_harness")));
  CustomData.update(DataComponents.CUSTOM_DATA,item,t->{t.putInt("jet_rope",1);t.putInt("jet_steam",1);});
  g.setItemSlot(EquipmentSlot.BODY,item);
  return g;
 }
 static void travel(EntityType<?> type,boolean wet) throws Exception{
  for(int x=3;x<=13;x++)for(int z=3;z<=13;z++)world.setBlockAndUpdate(new BlockPos(x,99,z),(wet?Blocks.WATER:Blocks.STONE).defaultBlockState());
  HappyGhast g=ghast();Player p=player();
  Entity e=spawn(type,8,100,5.5);
  if(e instanceof Container c)c.setItem(0,new ItemStack(Items.DIAMOND,23));
  boolean villager=type==EntityTypes.OAK_BOAT||type==EntityTypes.MINECART;
  if(villager){
   var v=spawn(EntityTypes.VILLAGER,8,100.4,5.5);
   check(v.startRiding(e,true,false),"villager load");e.positionRider(v);
  }
  System.out.println("HOOK "+type+" target "+Sling.target(g,e)+" original "+e.position());
  System.out.println("DETAIL mayBuild="+p.mayBuild()+" shift="+p.isShiftKeyDown()+" equipped="+Sling.equipped(g)+" nearby="+Sling.nearest(e)+" hand="+p.getMainHandItem()+" passenger="+e.isPassenger()+" levelCount="+world.getEntitiesOfClass(HappyGhast.class,e.getBoundingBox().inflate(15)).size());
  use(p,e);
  check(e.getVehicle()==g,"attach "+type+" pos "+e.position());
  check(!p.startRiding(e,true,false),"no player on cargo");
  check(p.getMainHandItem().getCount()==1,"lead");
  Entity next=spawn(EntityTypes.MINECART,10,100,5.4);
  use(p,next);check(next.getVehicle()==null,"duplicate");next.discard();
  for(int i=0;i<=60;i++){
   g.setPos(8+i*.03,103+.2*i,8);g.setYRot(i*2f);
   e.rideTick();
   for(Entity rider:e.getPassengers()) e.positionRider(rider);
   Vec3 goal=Sling.target(g,e);
   check(goal!=null && e.getVehicle()==g && goal.distanceTo(e.position())<.01,"flight "+i+" "+e.position()+" "+goal);
  }
  check(Math.abs(Sling.length(g)-12)<.001,"extension");
  use(p,e);check(e.getVehicle()==g,"midair protection");
  var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,world.registryAccess());
  check(g.save(out),"save");
  var restored=(HappyGhast)EntityType.loadEntityRecursive(EntityTypes.HAPPY_GHAST,out.buildResult(),world,EntitySpawnReason.LOAD,EntityProcessor.NOP);
  check(restored!=null && Sling.equipped(restored) && Sling.load(restored)!=null,"load");
  var copy=Sling.load(restored);
  copy.rideTick();
  check(copy.getVehicle()==restored,"attached after reload");
  if(villager)check(copy.getFirstPassenger()!=null&&copy.getFirstPassenger().getType()==EntityTypes.VILLAGER,"villager missing");
  if(copy instanceof Container c)check(c.getItem(0).is(Items.DIAMOND)&&c.getItem(0).getCount()==23,"inventory");
  for(int i=60;i>=0;i--){
   g.setPos(8+i*.03,103+.2*i,8);g.setYRot(i*2f);e.rideTick();
   for(Entity rider:e.getPassengers())e.positionRider(rider);
  }
  check(e.getVehicle()==g && e.getY()>=99.75 && e.getY()<=100.25,"ground "+e.position());
  use(p,e);check(!e.isPassenger(),"unload");
  if(villager)check(e.getFirstPassenger()!=null,"lost npc");
  for(Entity rider:List.copyOf(e.getPassengers()))rider.discard();
  e.discard();g.discard();
  System.out.println("CARGO PASS "+type+" water="+wet);
 }
 static void liveTrip(){
  var g=ghast();var p=player();
  g.setNoGravity(true);g.setNoAi(true);
  var boat=spawn(EntityTypes.OAK_BOAT,8,100,5.45);
  var villager=spawn(EntityTypes.VILLAGER,8,100.4,5.45);
  check(villager.startRiding(boat,true,false),"villager pickup");
  boat.positionRider(villager);
  use(p,boat);check(boat.getVehicle()==g,"boat pickup");
  for(int i=0;i<180;i++){
   g.setDeltaMovement(Vec3.ZERO);
   g.move(MoverType.SELF,new Vec3(0,i<75?.18:i<105?0:-.18,0));
   g.setYRot(2*i);
   world.tickNonPassenger(g);
   check(boat.getVehicle()==g && villager.getVehicle()==boat && villager.isAlive(),"NPC server tick "+i);
   check(Sling.target(g,boat).distanceTo(boat.position())<.015,"NPC boat location "+i);
   check(boat.distanceTo(villager)<2,"passenger stranded");
   if(i==75)check(boat.getY()>104,"ground clearance "+g.position()+" "+boat.position());
  }
  use(p,boat);check(!boat.isPassenger()&&villager.getVehicle()==boat,"land NPC");
  System.out.println("CARGO PASS 180 server ticks with villager on board");
  villager.discard();boat.discard();g.discard();
 }
 static void obstacleAndSeats(){
  for(int x=1;x<=14;x++)for(int z=2;z<=13;z++)
   world.setBlockAndUpdate(new BlockPos(x,99,z),Blocks.STONE.defaultBlockState());
  var g=ghast();var p=player();
  var e=spawn(EntityTypes.MINECART,8,100,5.4);
  Player pilot=player();pilot.setShiftKeyDown(false);
  check(pilot.startRiding(e,true,false),"test player boarding");
  use(p,e);check(!e.isPassenger(),"occupied player protection");
  pilot.stopRiding();use(p,e);check(e.getVehicle()==g,"attach again");
  Player[] seats={player(),player(),player(),player(),player()};
  for(int n=0;n<5;n++){
   seats[n].setShiftKeyDown(false);
   boolean ok=seats[n].startRiding(g,false,false);
   check(ok==(n<4),"seat "+n);
  }
  check(g.getFirstPassenger()==seats[0] && g.getPassengers().getLast()==e,"seat order");
  seats[0].stopRiding();check(g.getFirstPassenger()==seats[1],"driver change");
  for(Player pl:seats)if(pl.isPassenger())pl.stopRiding();
  g.setNoAi(true);g.setNoGravity(true);
  for(int k=0;k<10;k++){
   g.setPos(8,103+k*.45,8);g.setYRot(0);
   world.tickNonPassenger(g);
   check(e.getVehicle()==g && Sling.target(g,e).distanceTo(e.position())<.01,"server tick");
  }
  g.setPos(8,103,8);
  g.setYRot(0);world.tickNonPassenger(g);
  for(int y=100;y<109;y++)world.setBlockAndUpdate(new BlockPos(9,y,5),Blocks.STONE.defaultBlockState());
  g.setPos(9.5,103,8);e.rideTick();
  check(e.getVehicle()==null && e.getX()<9,"obstruction stop");
  g.setPos(8,103,8);
  use(p,e);check(e.getVehicle()==g,"rehook");
  use(p,g);check(!e.isPassenger(),"detach from mount");
  check(!Sling.supports(EntityTypes.TNT_MINECART.create(world,EntitySpawnReason.COMMAND)),"TNT safety");
  System.out.println("PASS seats, rider guard, wall, rehook, mount release, excluded TNT, server passenger ticks");
  g.discard();e.discard();
 }
 public static void run()throws Exception{
  SharedConstants.tryDetectVersion();Bootstrap.bootStrap();
  net.fabricmc.loader.impl.FabricLoaderImpl.INSTANCE.invokeEntrypoints("main",net.fabricmc.api.ModInitializer.class,net.fabricmc.api.ModInitializer::onInitialize);
  var root=LevelStorageSource.createDefault(Path.of("isolated-tests"));
  var store=root.validateAndCreateAccess("sling-"+System.currentTimeMillis());
  var server=GameTestServer.create(Thread.currentThread(),store,ServerPacksSource.createPackRepository(store),Optional.empty(),false,1);
  try {
   var init=GameTestServer.class.getDeclaredMethod("initServer");init.setAccessible(true);init.invoke(server);
   world=server.overworld();world.setChunkForced(0,0,true);
   for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)world.getChunk(x,z);
   long limit=System.nanoTime()+8000000000L;
   server.managedBlock(()->world.isPositionEntityTicking(new BlockPos(8,100,8))||System.nanoTime()>limit);
   world.tick(()->true);
   travel(EntityTypes.CHEST_MINECART,false);
   travel(EntityTypes.MINECART,false);
   travel(EntityTypes.HOPPER_MINECART,false);
   travel(EntityTypes.OAK_BOAT,false);
   travel(EntityTypes.OAK_CHEST_BOAT,true);
   travel(EntityTypes.BAMBOO_RAFT,true);
   travel(EntityTypes.BAMBOO_CHEST_RAFT,true);
   liveTrip();obstacleAndSeats();System.out.println("TRANSPORT PASS");
  } finally {server.close();}
 }
}






