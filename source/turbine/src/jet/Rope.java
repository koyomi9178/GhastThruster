package jet;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
public final class Rope {
    public static final double BACK = 2.56, TOP = 4.0, LENGTH = 12.0;
    public static final double HALF_WIDTH = 0.75, HALF_DEPTH = 0.45;
    public static boolean enabled(ItemStack harness) {
        return !harness.isEmpty() && harness.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr("jet_rope", 0) == 1;
    }
    public static Vec3 anchor(HappyGhast ghast) {
        double yaw = Math.toRadians(ghast.getYRot());
        return new Vec3(ghast.getX() + BACK * Math.sin(yaw), ghast.getY() + TOP,
                ghast.getZ() - BACK * Math.cos(yaw));
    }
    public static boolean contains(HappyGhast ghast, Player player) {
        if (ghast.isBaby() || player.isPassenger() || !enabled(ghast.getItemBySlot(EquipmentSlot.BODY))) return false;
        Vec3 anchor = anchor(ghast);
        double yaw = Math.toRadians(ghast.getYRot());
        double dx = player.getX() - anchor.x, dz = player.getZ() - anchor.z;
        double side = dx * Math.cos(yaw) + dz * Math.sin(yaw);
        double depth = dx * Math.sin(yaw) - dz * Math.cos(yaw);
        double y = player.getY() - anchor.y;
        return Math.abs(side) <= HALF_WIDTH && Math.abs(depth) <= HALF_DEPTH
                && y >= -Sling.length(ghast) && y <= 0.5;
    }
    public static boolean handles(HappyGhast g, Player p, ItemStack held) {
        ItemStack harness = g.getItemBySlot(EquipmentSlot.BODY);
        return !g.isBaby() && !harness.isEmpty() && p.isShiftKeyDown()
            && ((!enabled(harness) && held.is(Items.LADDER)) || (enabled(harness) && held.is(Items.SHEARS)));
    }
    public static void interact(HappyGhast g, ServerPlayer p, ItemStack held) {
        ItemStack copy = g.getItemBySlot(EquipmentSlot.BODY).copy();
        boolean install = !enabled(copy);
        CustomData.update(DataComponents.CUSTOM_DATA, copy, t -> t.putInt("jet_rope", install ? 1 : 0));
        g.setItemSlot(EquipmentSlot.BODY, copy);
        if (!p.isCreative()) {
            if (install) held.shrink(1);
            else {
                ItemStack out = new ItemStack(Items.LADDER);
                if (!p.addItem(out)) g.spawnAtLocation((ServerLevel) g.level(), out);
            }
        }
        p.sendOverlayMessage(Component.literal(install ? "绳梯已安装" : "绳梯已拆卸"));
    }
    private Rope() {}
}