package jet.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.*;
import jet.Mount;
import net.minecraft.client.model.animal.ghast.HappyGhastModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HappyGhastRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;

public final class TurbineLayer extends RenderLayer<HappyGhastRenderState,HappyGhastModel> {
 private static final Identifier TEX=Identifier.parse("ghast_thruster:textures/item/twin.png");
 private static final float[][] PARTS=readMesh();
 private static float[][] readMesh(){
  float[][] out=new float[4][];
  try(var in=new DataInputStream(new BufferedInputStream(TurbineLayer.class.getResourceAsStream("/jet-twin.bin")))){
   for(int i=0;i<out.length;i++){
    int len=in.readInt();
    if(len<=0||len>100000||len%32!=0)throw new IOException("Invalid turbine mesh");
    out[i]=new float[len];
    for(int j=0;j<len;j++)out[i][j]=in.readFloat();
   }
   if(in.read()!=-1)throw new IOException("Unexpected trailing mesh data");
  }catch(IOException e){throw new UncheckedIOException(e);}
  return out;
 }
 public TurbineLayer(RenderLayerParent<HappyGhastRenderState,HappyGhastModel> parent){super(parent);}
 @Override public void submit(PoseStack stack,SubmitNodeCollector nodes,int light,HappyGhastRenderState state,float y,float x){
  Rotor.Snapshot pose=((Rotor.View)state).jet$pose();
  if(pose==null||state.isInvisible)return;
  int overlay=LivingEntityRenderer.getOverlayCoords(state,0);
  stack.pushPose();
  // Undo the living renderer's Y offset. Positive model Z points aft.
  stack.translate(0,1.501f-Mount.AXIS_HEIGHT,Mount.BACK);
  stack.scale(-Mount.UNIT,-Mount.UNIT,Mount.UNIT);
  stack.translate(0,-Mount.AXIS_Y,0);
  draw(stack,nodes,0,light,overlay,-1);
  draw(stack,nodes,3,pose.powered()?0xF000F0:light,overlay,pose.powered()?-1:0xFF42312B);
  for(int side=-1;side<=1;side+=2){
   stack.pushPose();
   stack.translate(side*Mount.AXIS_X,Mount.AXIS_Y,0);
   stack.rotate(new Quaternionf().rotationZ(side*pose.radians()));
   draw(stack,nodes,side<0?1:2,light,overlay,-1);
   stack.popPose();
  }
  stack.popPose();
 }
 private static void draw(PoseStack stack,SubmitNodeCollector nodes,int part,int light,int overlay,int color){
  nodes.submitCustomGeometry(stack,RenderTypes.entityCutoutCull(TEX),(pose,vertices)->
    emit(pose,vertices,part,light,overlay,color));
 }
 public static void emit(PoseStack.Pose pose,VertexConsumer vertices,int part,int light,int overlay,int color){
  float[] mesh=PARTS[part];
  for(int i=0;i<mesh.length;i+=8){
   vertices.addVertex(pose,mesh[i],mesh[i+1],mesh[i+2]).setColor(color)
    .setUv(mesh[i+3],mesh[i+4]).setOverlay(overlay).setLight(light)
    .setNormal(pose,mesh[i+5],mesh[i+6],mesh[i+7]);
  }
 }
}
