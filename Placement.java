package playeresp;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import playeresp.mixin.GhostDisplayAccess;
import static playeresp.BlockTools.*;

public final class Placement {
    static Block brush;
    static final Map<BlockPos,Piece> placed=new HashMap<>();
    static int next=-1000000,delay;
    static final class Piece {
        final Block block;
        Display.BlockDisplay entity;
        Piece(Block block){this.block=block;}
        void spawn(BlockPos pos){
            var display=new Display.BlockDisplay(EntityTypes.BLOCK_DISPLAY,world);
            while(world.getEntity(next)!=null)next--;
            display.setId(next--);
            display.setPos(pos.getX(),pos.getY(),pos.getZ());
            display.setOldPosAndRot();
            display.setNoGravity(true);
            ((GhostDisplayAccess)display).esp$state(block.defaultBlockState());
            world.addEntity(display);
            entity=display;
        }
        void hide(){
            if(entity!=null && world.getEntity(entity.getId())==entity)
                world.removeEntity(entity.getId(),Entity.RemovalReason.DISCARDED);
            entity=null;
        }
    }
    static void clear(){
        for(var p:placed.values())p.hide();
        placed.clear();exit();
    }
    public static void exit(){brush=null;delay=0;}
    public static boolean active(){return brush!=null&&visible&&world!=null;}
    static void tick(Minecraft mc){
        if(!visible)exit();
        if(delay>0)delay--;
        if(world==null||mc.player==null)return;
        var it=placed.entrySet().iterator();
        while(it.hasNext()){
            var pair=it.next();var pos=pair.getKey();var piece=pair.getValue();
            if(!visible||!world.isLoaded(pos)){piece.hide();continue;}
            if(!world.getBlockState(pos).isAir()){
                piece.hide();ghosts.merge(piece.block,BigInteger.ONE,BigInteger::add);it.remove();continue;
            }
            if(piece.entity==null||world.getEntity(piece.entity.getId())!=piece.entity)piece.spawn(pos);
        }
    }
    static BlockHitResult target(Minecraft mc){
        var player=mc.player;
        var from=player.getEyePosition();
        var end=from.add(player.getViewVector(1).scale(player.blockInteractionRange()));
        BlockHitResult hit=mc.hitResult instanceof BlockHitResult b && b.getType()==HitResult.Type.BLOCK?b:null;
        double best=from.distanceToSqr(hit==null?end:hit.getLocation());
        for(var pos:BlockPos.betweenClosed(new AABB(from,end))){
            if(!placed.containsKey(pos))continue;
            var test=AABB.clip(List.of(new AABB(0,0,0,1,1,1)),from,end,pos.immutable());
            if(test!=null&&from.distanceToSqr(test.getLocation())<best){
                best=from.distanceToSqr(test.getLocation());hit=test;
            }
        }
        return hit;
    }
    public static void click(boolean add){
        var mc=Minecraft.getInstance();
        if(mc.level!=world||mc.player==null||mc.gui.screen()!=null||!active()||(add&&delay>0))return;
        var hit=target(mc);
        if(hit==null)return;
        var base=hit.getBlockPos();
        if(!add){
            var piece=placed.remove(base);
            if(piece!=null){piece.hide();ghosts.merge(piece.block,BigInteger.ONE,BigInteger::add);}
            return;
        }
        var pos=base.relative(hit.getDirection());
        var count=ghosts.getOrDefault(brush,BigInteger.ZERO);
        if(count.signum()<=0||world.isOutsideBuildHeight(pos)||!world.isLoaded(pos)||placed.containsKey(pos)
            ||!world.getBlockState(pos).isAir()||!mc.player.isWithinBlockInteractionRange(pos,0))return;
        var piece=new Piece(brush);
        piece.spawn(pos);placed.put(pos.immutable(),piece);
        if(count.equals(BigInteger.ONE))ghosts.remove(brush);
        else ghosts.put(brush,count.subtract(BigInteger.ONE));
        delay=4;
    }
    static void hud(GuiGraphicsExtractor g,Minecraft mc){
        if(!active())return;
        String t=brush.getName().getString()+" × "+ghosts.getOrDefault(brush,BigInteger.ZERO)+Lang.t(" · ПКМ + / ЛКМ − · G выход");
        g.text(mc.font,mc.font.plainSubstrByWidth(t,g.guiWidth()-10),5,g.guiHeight()-54,0xff76ffef,true);
    }
}
