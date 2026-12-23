package jet;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One actual passenger tree per sling. No items or entities are re-created. */
public final class Sling {
    private Sling() {}
    public static boolean supports(Entity e) {
        return e instanceof AbstractBoat || e instanceof Minecart ||
               e instanceof MinecartChest || e instanceof MinecartHopper;
    }
    public static boolean equipped(HappyGhast g) {
        return g.isAlive() && !g.isBaby() && Rope.enabled(g.getItemBySlot(EquipmentSlot.BODY));
    }
    public static Entity load(HappyGhast g) {
        for (Entity e : g.getPassengers()) if (supports(e)) return e;
        return null;
    }
    public static boolean carried(Entity e) {
        return supports(e) && e.getVehicle() instanceof HappyGhast g && equipped(g);
    }
    public static double length(HappyGhast g) {
        Entity e=load(g);
        if(e==null)return Rope.LENGTH;
        return Math.clamp(Rope.anchor(g).y-e.getY()-.65*e.getBbHeight(),.25,Rope.LENGTH);
    }
    private static double lateral(Vec3 anchor,Entity e) {
        double x=anchor.x-e.getX(),z=anchor.z-e.getZ();
        return x*x+z*z;
    }
    public static HappyGhast nearest(Entity e) {
        HappyGhast found=null;
        double best=9.00001;
        for(HappyGhast g:e.level().getEntitiesOfClass(HappyGhast.class,e.getBoundingBox().inflate(6,14,6))) {
            if(!equipped(g))continue;
            Vec3 a=Rope.anchor(g);
            double d=lateral(a,e),height=a.y-e.getY();
            if(height>=1 && height<=Rope.LENGTH+1.5 && d<best) {found=g;best=d;}
        }
        return found;
    }
    private static void message(Player p,String text) {
        if(p!=null)p.sendOverlayMessage(Component.literal(text));
    }
    private static void alert(HappyGhast g,String text) {
        for(Entity e:g.getPassengers())if(e instanceof Player p)message(p,text);
    }
    public static void toggle(Player p,HappyGhast g,Entity e) {
        if(g.level().isClientSide()||p.isSpectator()||!p.mayBuild()||!equipped(g))return;
        if(e==null){message(p,"请手持拴绳，蹲下右键绳梯附近的船或矿车");return;}
        if(!supports(e)||!e.isAlive()||e.level()!=g.level())return;
        if(e.getVehicle()==g) {
            if(!canUnload(e)){message(p,"下方悬空，请将载具降到离地面或水面 1.5 格以内");return;}
            release(e);message(p,"已卸下载具");return;
        }
        if(load(g)!=null){message(p,"这条绳梯已经挂有载具");return;}
        if(e.isPassenger()||g.isPassenger()||e.hasIndirectPassenger(g)||
           e instanceof Leashable l && l.isLeashed()){
            message(p,"请先解除载具或乐魂的骑乘、牵引关系");return;
        }
        if(e.getSelfAndPassengers().anyMatch(x->x instanceof Player)){
            message(p,"请让玩家先下车，动物和村民可留在载具内");return;
        }
        Vec3 a=Rope.anchor(g);
        if(lateral(a,e)>9.00001 || a.y-e.getY()<1 || a.y-e.getY()>Rope.LENGTH+1.5)return;
        Vec3 dest=target(g,e);
        if(dest==null || !clear(e,dest)) {message(p,"挂接路线被挡住了，请移到开阔处");return;}
        if(!e.startRiding(g,true,true)){message(p,"载具暂时无法挂接");return;}
        e.setDeltaMovement(Vec3.ZERO);
        e.resetFallDistance();
        g.positionRider(e);
        message(p,"已挂接 "+e.getName().getString()+" · 降落后蹲下用拴绳右键卸载");
    }
    // Reel in the lower rungs when terrain or water lies under the hook.
    public static Vec3 target(HappyGhast g,Entity e) {
        Vec3 a=Rope.anchor(g);
        double floor=a.y-Rope.LENGTH-e.getBbHeight()*.65;
        double ceiling=a.y-1.0;
        double half=e.getBbWidth()*.5;
        AABB column=new AABB(a.x-half,floor,a.z-half,a.x+half,ceiling,a.z+half);
        for(var hit:e.level().getBlockAndLiquidCollisions(e,column)){
            if(!hit.isEmpty())floor=Math.max(floor,hit.max(Direction.Axis.Y));
        }
        if(floor+e.getBbHeight()>ceiling || floor<e.level().getMinY())return null;
        return new Vec3(a.x,floor,a.z);
    }
    private static boolean clear(Entity e,Vec3 dest){
        Vec3 delta=dest.subtract(e.position());
        if(delta.lengthSqr()>24*24)return false;
        AABB b=e.getBoundingBox().deflate(.015);
        for(Entity rider:e.getIndirectPassengers())b=b.minmax(rider.getBoundingBox().deflate(.015));
        double lift=Math.max(0,delta.y);
        AABB top=b.move(0,lift,0);
        AABB over=top.move(delta.x,0,delta.z);
        return e.level().noBlockCollision(e,b.expandTowards(0,lift,0)) &&
               e.level().noBlockCollision(e,top.expandTowards(delta.x,0,delta.z)) &&
               e.level().noBlockCollision(e,over.expandTowards(0,Math.min(0,delta.y),0)) &&
               e.level().noBorderCollision(e,b.move(delta));
    }
    public static boolean canUnload(Entity e){
        AABB b=e.getBoundingBox().deflate(.025).expandTowards(0,-1.525,0);
        return e.level().getBlockAndLiquidCollisions(e,b).iterator().hasNext();
    }
    public static void release(Entity e) {
        e.stopRiding();
        e.setDeltaMovement(Vec3.ZERO);
        e.resetFallDistance();
    }
    public static void position(HappyGhast g,Entity e,Entity.MoveFunction move) {
        Vec3 dest=target(g,e);
        if(dest==null||(!g.level().isClientSide()&&!clear(e,dest))){
            if(!g.level().isClientSide()){
                alert(g,"吊运路线受阻，载具已在障碍前脱钩");
                release(e);
            }
            return;
        }
        move.accept(e,dest.x,dest.y,dest.z);
        e.setDeltaMovement(Vec3.ZERO);
        e.resetFallDistance();
    }
}
