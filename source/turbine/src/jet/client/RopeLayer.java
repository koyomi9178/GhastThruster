package jet.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import jet.Rope;
import net.minecraft.client.model.animal.ghast.HappyGhastModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HappyGhastRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
public final class RopeLayer extends RenderLayer<HappyGhastRenderState, HappyGhastModel> {
    public interface View {void jet$length(float value);float jet$length();}
    private static final Identifier TEX = Identifier.parse("minecraft:textures/block/ladder.png");
    public RopeLayer(RenderLayerParent<HappyGhastRenderState, HappyGhastModel> parent) { super(parent); }
    @Override public void submit(PoseStack stack, SubmitNodeCollector nodes, int light, HappyGhastRenderState state, float y, float x) {
        if (state.isBaby || state.isInvisible || !Rope.enabled(state.bodyItem)) return;
        final float length=((View)state).jet$length();
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0);
        stack.pushPose();
        stack.translate(0, 1.501f - (float) Rope.TOP, (float) Rope.BACK);
        nodes.submitCustomGeometry(stack, RenderTypes.entityCutoutCull(TEX), (pose, out) -> {
            for (int i = 0; i < length; i++) {
                float h = i, step=Math.min(1f,length-h), w = (float) Rope.HALF_WIDTH;
                for (int side = -1; side <= 1; side += 2) {
                    float a = side * w, b = -a, ua = side < 0 ? 0 : 1, ub = 1 - ua;
                    vertex(pose, out, a, h, ua, 0, side, light, overlay);
                    vertex(pose, out, a, h + step, ua, step, side, light, overlay);
                    vertex(pose, out, b, h + step, ub, step, side, light, overlay);
                    vertex(pose, out, b, h, ub, 0, side, light, overlay);
                }
            }
        });
        stack.popPose();
    }
    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float u, float v, int n, int light, int overlay) {
        out.addVertex(pose, x, y, 0).setColor(-1).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, 0, 0, n);
    }
}
