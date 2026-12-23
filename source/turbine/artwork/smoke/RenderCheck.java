package checks;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.state.HappyGhastRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.HappyGhastRenderer;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import java.lang.reflect.Proxy;
import jet.client.*;
public class RenderCheck {
 public static void run() throws Exception{
  net.minecraft.SharedConstants.tryDetectVersion();
  net.minecraft.server.Bootstrap.bootStrap();
  for(var cls:new Class<?>[]{HappyGhast.class,HappyGhastRenderer.class,HappyGhastRenderState.class}){
   long hooks=java.util.Arrays.stream(cls.getDeclaredMethods()).filter(m->m.getName().contains("jet$")).count();
   System.out.println(cls.getSimpleName()+" injected methods "+hooks);
   if(hooks<2)throw new AssertionError("missing mixin on "+cls);
  }
  var mod=net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("ghast_thruster").orElseThrow();
  for(int size:new int[]{16,32,64,128,256,512}){
    var icon=mod.getMetadata().getIconPath(size).orElseThrow();
    try(var stream=java.nio.file.Files.newInputStream(mod.findPath(icon).orElseThrow())){
      var bitmap=javax.imageio.ImageIO.read(stream);
      if(bitmap==null || bitmap.getWidth()!=256 || bitmap.getHeight()!=256)throw new AssertionError("Invalid icon");
      System.out.println("ICON PASS "+size+" -> "+icon);
    }
  }
  var state=new HappyGhastRenderState();
  var view=(Rotor.View)state;
  var layer=new TurbineLayer(null);
  var stack=new PoseStack();
  int[] count={0};
  var sink=(SubmitNodeCollector)Proxy.newProxyInstance(RenderCheck.class.getClassLoader(), new Class[]{SubmitNodeCollector.class},(pr,method,args)->{
    if(!method.getName().equals("submitCustomGeometry"))throw new AssertionError(method);
    var type=(RenderType)args[1];
    try(var buffer=new ByteBufferBuilder(500000)){
     var vertices=new BufferBuilder(buffer,type.primitiveTopology(),type.format());
     ((SubmitNodeCollector.CustomGeometryRenderer)args[2]).render(((PoseStack)args[0]).last(),vertices);
     try(var mesh=vertices.buildOrThrow()){
      int n=mesh.drawState().vertexCount();
      if(n<=0||n%4!=0)throw new AssertionError();
      count[0]+=n/4;
     }
    }
    return null;
  });
  layer.submit(stack,sink,0,state,0,0);
  if(count[0]!=0)throw new AssertionError("ordinary harness changed");
  for(int i=0;i<12;i++){
   count[0]=0;
   view.jet$setPose(new Rotor.Snapshot(i*.25f,i!=0));
   layer.submit(stack,sink,0,state,0,0);
   if(count[0]!=829||!stack.isEmpty())throw new AssertionError("render failed "+count[0]);
  }
  for(var cls:new Class<?>[]{net.minecraft.world.entity.Entity.class,net.minecraft.world.entity.player.Player.class}){
   if(java.util.Arrays.stream(cls.getDeclaredMethods()).noneMatch(m->m.getName().contains("jet$")))throw new AssertionError("No cargo mixin");
  }
  System.out.println("TURBINE RENDER PASS "+count[0]+" quads in each of 12 poses");
  var lookup=net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
  for(var pending:net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(lookup))pending.apply();
  var harness=new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:red_harness")));
  net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,harness,t->t.putInt("jet_rope",1));
  state.bodyItem=harness;
  var rope=new RopeLayer(null);
  for(float length:new float[]{12f,6.5f,2.75f}){
   count[0]=0;((RopeLayer.View)state).jet$length(length);
   rope.submit(stack,sink,0,state,0,0);
   if(count[0]!=(int)Math.ceil(length)*2||!stack.isEmpty())throw new AssertionError("rope "+count[0]);
  }
  System.out.println("PASS variable rope rendering");
 }
}



