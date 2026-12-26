package playeresp;
import java.math.BigInteger;
import java.util.*;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.*;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class BlockTools {
    static final Path path=FabricLoader.getInstance().getConfigDir().resolve("playeresp-blocks.properties");
    static final Set<Block> targets=new HashSet<>(), ores=new HashSet<>();
    static final Map<Block,BigInteger> ghosts=new LinkedHashMap<>();
    static final Map<Block,ItemStack> icons=new HashMap<>();
    static final Map<BlockPos,Block> seen=new LinkedHashMap<>();
    static boolean mining,highlight,visible=true;
    static int radius=12, cursor;
    static ClientLevel world;
    static BlockPos center;
    static {
        Properties p=new Properties();
        if(Files.exists(path))try(var in=Files.newInputStream(path)){p.load(in);}
        catch(Exception e){e.printStackTrace();}
        String defaults="diamond_ore,deepslate_diamond_ore,ancient_debris";
        load(targets,p.getProperty("mine",defaults));
        load(ores,p.getProperty("ores",defaults));
        highlight=Boolean.parseBoolean(p.getProperty("highlight","false"));
        radius=switch(p.getProperty("radius","12")){case "0"->0; case "8"->8; case "16"->16;default->12;};
    }
    static void load(Set<Block> set,String list){
        for(String s:list.split(",")){
            var key=Identifier.tryParse(s);
            if(key!=null) BuiltInRegistries.BLOCK.getOptional(key).ifPresent(set::add);
        }
    }
    static String id(Block b){return BuiltInRegistries.BLOCK.getKey(b).toString();}
    static String ids(Set<Block> set){return String.join(",",set.stream().map(BlockTools::id).sorted().toList());}
    static void save(){
        var p=new Properties();
        p.setProperty("mine",ids(targets));p.setProperty("ores",ids(ores));
        p.setProperty("highlight",""+highlight);p.setProperty("radius",""+radius);
        try(var out=Files.newOutputStream(path)){p.store(out,"Player ESP blocks");}
        catch(Exception e){e.printStackTrace();}
        ChunkScan.reset();seen.clear(); cursor=0;
    }
    public static boolean mine(Minecraft mc){
        if(!mining || mc.player==null || mc.level!=world || mc.level==null || mc.gui.screen()!=null ||
           !mc.isWindowActive() || !mc.mouseHandler.isMouseGrabbed() || mc.player.isSpectator() ||
           !mc.player.isAlive() || mc.player.isUsingItem() || !(mc.hitResult instanceof BlockHitResult hit)
           || hit.getType()!=HitResult.Type.BLOCK) return false;
        var pos=hit.getBlockPos();
        var state=mc.level.getBlockState(pos);
        return targets.contains(state.getBlock()) && !state.isAir() && state.getDestroySpeed(mc.level,pos)>=0
            && mc.player.isWithinBlockInteractionRange(pos,0);
    }
    public static void tick(Minecraft mc){
        if(mc.level!=world){
            ChunkScan.reset();Placement.clear();world=mc.level;mining=false;seen.clear();ghosts.clear();cursor=0;center=null;
        }
        Placement.tick(mc);
        if(world==null || mc.player==null || !highlight || ores.isEmpty())return;
        if(radius==0)ChunkScan.tick(mc.player.blockPosition());
        int local=radius==0?16:radius; int n=local*2+1;
        var here=mc.player.blockPosition();
        if(center==null || center.distSqr(here)>16){center=here;cursor=0;seen.clear();}
        if(cursor==0){
            center=here;
            seen.entrySet().removeIf(e->e.getKey().distSqr(here)>local*local ||
                !world.isLoaded(e.getKey()) || world.getBlockState(e.getKey()).getBlock()!=e.getValue());
        }
        var pos=new BlockPos.MutableBlockPos();
        for(int i=0;i<2400 && cursor<n*n*n;i++,cursor++){
            int x=cursor%n-local,y=cursor/(n*n)-local,z=cursor/n%n-local;
            if(x*x+y*y+z*z>local*local) continue;
            pos.set(center.getX()+x,center.getY()+y,center.getZ()+z);
            if(!world.isLoaded(pos)) continue;
            Block block=world.getBlockState(pos).getBlock();
            if(ores.contains(block) && (seen.size()<2048 || seen.containsKey(pos)))seen.put(pos.immutable(),block);
            else seen.remove(pos);
        }
        if(cursor>=n*n*n) cursor=0;
    }
    static int tint(Block b){
        String s=id(b);
        if(s.contains("diamond"))return 0xff52ffff;
        if(s.contains("gold"))return 0xffffda36;
        if(s.contains("emerald"))return 0xff34ff80;
        if(s.contains("redstone"))return 0xffff4646;
        if(s.contains("lapis"))return 0xff649aff;
        if(s.contains("copper"))return 0xffff975c;
        if(s.contains("ancient_debris"))return 0xffff82ef;
        if(s.contains("iron"))return 0xffffd6b1;
        return 0xffeeeeee;
    }
    public static void draw(GuiGraphicsExtractor g){
        var mc=Minecraft.getInstance();
        if(mc.level==null||world!=mc.level||mc.player==null)return;
        if(mining)g.text(mc.font,Lang.t("Автомайн"),6,g.guiHeight()-16,0xff75ffbd,true);
        Placement.hud(g,mc);
        if(!highlight)return;
        String stats=radius==0&&!ores.isEmpty()?Lang.t("ESP ∞ · рядом ")+seen.size()+Lang.t(" · чанков с целями ")+ChunkScan.chunks():Lang.t("ESP блоков · ")+radius+Lang.t(" м · ")+(ores.isEmpty()?Lang.t("выберите блоки"):Lang.t("найдено ")+seen.size());
        g.fill(4,4,10+mc.font.width(stats),18,0xc4101927);
        g.text(mc.font,stats,7,7,0xff85ffdb,true);
        if(seen.isEmpty()&&radius!=0)return;
        var camera=mc.gameRenderer.mainCamera();
        var o=camera.position();
        var mat=camera.getViewRotationProjectionMatrix(new Matrix4f());
        if(radius==0)ChunkScan.draw(g,mat,o,mc.player.blockPosition());
        var v=new Vector4f();
        int w=g.guiWidth(),h=g.guiHeight(),drawn=0;
        for(var e:seen.entrySet()){
            var q=e.getKey();
            v.set((float)(q.getX()+.5-o.x),(float)(q.getY()+.5-o.y),(float)(q.getZ()+.5-o.z),1);
            mat.transform(v);
            if(v.w<.05f || Math.abs(v.x)>v.w || Math.abs(v.y)>v.w) continue;
            int x=Math.round((1+v.x/v.w)*w/2),y=Math.round((1-v.y/v.w)*h/2);
            int c=tint(e.getValue());
            int r=Math.clamp(Math.round(h*0.28f/v.w),4,36);
            if(seen.size()<=128){
                g.fill(x-r,y-r,x+r+1,y-r+1,c);g.fill(x-r,y+r,x+r+1,y+r+1,c);
                g.fill(x-r,y-r,x-r+1,y+r,c);g.fill(x+r,y-r,x+r+1,y+r,c);
            }
            g.fill(x-3,y-3,x+4,y+4,0xc0000000);
            g.fill(x-2,y-2,x+3,y+3,c);
            if(seen.size()<=8 || (Math.abs(x-w/2)<10 && Math.abs(y-h/2)<10))
                g.text(mc.font,e.getValue().getName(),x+6,y-4,c,true);
            if(++drawn>=512)break;
        }
    }
    static ItemStack icon(Block b){return icons.computeIfAbsent(b,k->new ItemStack(k.asItem()));}
    public static void slot(SlotWidget widget,GuiGraphicsExtractor g){
        if(!visible||ghosts.isEmpty())return;
        var mc=Minecraft.getInstance();
        var slot=widget.slot();
        if(mc.player==null||!slot.isActive()||slot.hasItem()||slot.container!=mc.player.getInventory())return;
        int index=slot.getContainerSlot();
        if(index<0||index>=36)return;
        int rank=0;
        for(int i=9;i<45;i++){
            int j=i%36;
            if(j==index)break;
            if(mc.player.getInventory().getItem(j).isEmpty())rank++;
        }
        if(rank>=ghosts.size())return;
        var it=ghosts.entrySet().iterator();
        while(rank-->0)it.next();
        var entry=it.next();
        int x=widget.getX()+1,y=widget.getY()+1;
        var stack=icon(entry.getKey());
        if(!stack.isEmpty())g.item(stack,x,y);
        else g.text(mc.font,"?",x+5,y+2,0xff94ffff,true);
        g.fill(x,y,x+16,y+2,0xff40ffef);
        String count=entry.getValue().toString();
        String shortCount=count.length()>3?"99+":count;
        g.text(mc.font,shortCount,x+17-mc.font.width(shortCount),y+9,0xff88ffff,true);
        if(widget.isHovered())g.setTooltipForNextFrame(Component.literal(Lang.t("Фантом · ")+entry.getKey().getName().getString()+" × "+count),g.mouseX(),g.mouseY());
    }
}
