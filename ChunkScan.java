package playeresp;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import net.minecraft.world.phys.Vec3;
import static playeresp.BlockTools.*;

public final class ChunkScan {
    private static final Set<LevelChunk> loaded=Collections.newSetFromMap(new WeakHashMap<>());
    private static final ArrayDeque<LevelChunk> queue=new ArrayDeque<>();
    private static final Map<LevelChunk,Map<Block,BlockPos>> markers=new LinkedHashMap<>();
    private static int cooldown;
    public static void track(LevelChunk c){if(c!=null)loaded.add(c);}
    static void reset(){markers.clear();queue.clear();cooldown=0;}
    private static boolean current(LevelChunk c){
        var p=c.getPos();
        return c.getLevel()==world && world.getChunkSource().getChunk(p.x(),p.z(),ChunkStatus.FULL,false)==c;
    }
    private static double distance(LevelChunk c,BlockPos eye){
        var p=c.getPos();
        double dx=p.getMinBlockX()+8.-eye.getX(),dz=p.getMinBlockZ()+8.-eye.getZ();
        return dx*dx+dz*dz;
    }
    static void tick(BlockPos eye){
        if(queue.isEmpty()){
            if(cooldown-->0)return;
            markers.keySet().removeIf(c->!current(c));
            var list=new ArrayList<>(loaded);
            list.removeIf(c->!current(c));
            list.sort(Comparator.comparingDouble(c->distance(c,eye)));
            queue.addAll(list);cooldown=10;
        }
        long deadline=System.nanoTime()+1800000;
        for(int i=0;i<32&&!queue.isEmpty();i++){
            var chunk=queue.removeFirst();
            if(!current(chunk)){markers.remove(chunk);continue;}
            scan(chunk,eye);
            if(System.nanoTime()>=deadline)break;
        }
    }
    // Keep a representative of each selected block per distant chunk.
    private static void scan(LevelChunk chunk,BlockPos eye){
        var hits=new HashMap<Block,BlockPos>();
        int bx=chunk.getPos().getMinBlockX(),bz=chunk.getPos().getMinBlockZ();
        var sections=chunk.getSections();
        var pos=new BlockPos.MutableBlockPos();
        for(int i=0;i<sections.length;i++){
            var section=sections[i];
            if(section.hasOnlyAir()||!section.maybeHas(s->ores.contains(s.getBlock())))continue;
            int by=chunk.getSectionYFromSectionIndex(i)*16;
            for(int j=0;j<4096;j++){
                int x=j&15,y=j>>8,z=(j>>4)&15;
                Block block=section.getBlockState(x,y,z).getBlock();
                if(!ores.contains(block))continue;
                pos.set(bx+x,by+y,bz+z);
                var old=hits.get(block);
                if(old==null||pos.distSqr(eye)<old.distSqr(eye))hits.put(block,pos.immutable());
            }
        }
        if(hits.isEmpty())markers.remove(chunk);else markers.put(chunk,hits);
    }
    static int chunks(){return markers.size();}
    static void draw(GuiGraphicsExtractor g,Matrix4f mat,Vec3 o,BlockPos eye){
        int w=g.guiWidth(),h=g.guiHeight();
        var v=new Vector4f();
        int cols=w/6+1;
        BitSet occupied=new BitSet(cols*(h/6+1));
        for(var group:markers.values())for(var e:group.entrySet()){
            var q=e.getValue();
            if(q.distSqr(eye)<=256 && seen.containsKey(q))continue;
            v.set((float)(q.getX()+.5-o.x),(float)(q.getY()+.5-o.y),(float)(q.getZ()+.5-o.z),1);
            mat.transform(v);
            if(v.w<.05f||Math.abs(v.x)>v.w||Math.abs(v.y)>v.w)continue;
            int x=Math.round((1+v.x/v.w)*w/2),y=Math.round((1-v.y/v.w)*h/2);
            int cell=x/6+(y/6)*cols;
            if(occupied.get(cell))continue;
            occupied.set(cell);
            int color=tint(e.getKey());
            g.fill(x-2,y-2,x+3,y+3,0xc5000000);
            g.fill(x-1,y-1,x+2,y+2,color);
        }
    }
}
