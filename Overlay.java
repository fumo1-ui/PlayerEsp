package playeresp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class Overlay {
    static void frame(GuiGraphicsExtractor g,float left,float top,float right,float bottom){
        int l=Math.round(left),r=Math.max(l+1,Math.round(right));
        int u=Math.round(top),d=Math.max(u+1,Math.round(bottom));
        int t=Math.min(Menu.settings[5]+1,Math.min(r-l,d-u)/2),c=Menu.color();
        if(t==0){g.fill(l,u,r,d,c);return;}
        g.fill(l,u,r,u+t,c);
        g.fill(l,d-t,r,d,c);
        if(d-u>2*t){
            g.fill(l,u+t,l+t,d-t,c);
            g.fill(r-t,u+t,r,d-t,c);
        }
    }
    static void edge(GuiGraphicsExtractor g,float x,float y,float a,float b){
        float dx=a-x,dy=b-y,t=Menu.settings[5]+1;
        if(dx==0 && dy==0) return;
        // Sweep the same axis-aligned square between the two projected vertices.
        var pose=g.pose();
        pose.pushMatrix();
        if(Math.abs(dx)>=Math.abs(dy)){
            if(dx<0){x=a;y=b;dx=-dx;dy=-dy;}
            pose.translate(x,y-t/2).shearY(dy/dx).scale(dx,t);
        }else{
            if(dy<0){x=a;y=b;dx=-dx;dy=-dy;}
            pose.translate(x-t/2,y).shearX(dx/dy).scale(t,dy);
        }
        g.fill(0,0,1,1,Menu.color());
        pose.popMatrix();
    }
    static void vertex(GuiGraphicsExtractor g,float x,float y){
        int t=Menu.settings[5]+1;
        var pose=g.pose();
        pose.pushMatrix();
        pose.translate(x-t*.5f,y-t*.5f);
        g.fill(0,0,t,t,Menu.color());
        pose.popMatrix();
    }
    static boolean healthObjective(net.minecraft.world.scores.Objective o){
        if(o==null) return false;
        if(o.getCriteria()==net.minecraft.world.scores.criteria.ObjectiveCriteria.HEALTH ||
            o.getRenderType()==net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.HEARTS) return true;
        String label=o.getDisplayName().getString().strip();
        return o.getName().matches("(?i)(hp|health|player_?health)") ||
            label.matches("(?iu)(hp|health|хп|здоровье|[❤♥]️?)");
    }
    static final java.util.regex.Pattern NUMBER=java.util.regex.Pattern.compile("[0-9]{1,6}(?:[.,][0-9]+)?");
    static final java.util.regex.Pattern HEART=java.util.regex.Pattern.compile("(?iu)[❤♥♡❣]|\\b(?:hp|хп|здоровье|health)\\b");
    static float parseLabel(String text,boolean known){
        String clean=text.replaceAll("§[0-9a-fA-Fk-orK-ORxX]","").strip();
        if(!known && !HEART.matcher(clean).find()) return Float.NaN;
        var match=NUMBER.matcher(clean);
        if(!match.find()) return Float.NaN;
        String number=match.group();
        if(match.find() || clean.contains("%") || clean.contains("-")) return Float.NaN;
        return Float.parseFloat(number.replace(',','.'));
    }
    static String chooseHealth(int mode,float hp,float score){
        String direct=Float.isFinite(hp)&&hp>=0?healthText(hp):"? HP";
        String shown=Float.isFinite(score)?healthText(score):"? HP";
        return switch(mode){
            case 1 -> direct;
            case 2 -> shown;
            case 3 -> Lang.t("Игрок: ")+direct+Lang.t(" | Табло: ")+shown;
            default -> Float.isFinite(score)?shown:direct;
        };
    }     static String readHealth(net.minecraft.world.entity.player.Player p,net.minecraft.world.scores.Scoreboard board){
        int mode=Menu.settings[9];
        float hp=p.getHealth();
        if(mode==1) return chooseHealth(mode,hp,Float.NaN);
        var below=board.getDisplayObjective(net.minecraft.world.scores.DisplaySlot.BELOW_NAME);
        var label=p.belowNameDisplay();
        float score=label==null?Float.NaN:parseLabel(label.getString(),healthObjective(below));
        if(!Float.isFinite(score)){
            var tab=board.getDisplayObjective(net.minecraft.world.scores.DisplaySlot.LIST);
            if(healthObjective(tab)){
                var info=board.getPlayerScoreInfo(p,tab);
                if(info!=null){
                    var format=tab.numberFormatOrDefault(net.minecraft.network.chat.numbers.StyledFormat.NO_STYLE);
                    score=parseLabel(info.formatValue(format).getString(),true);
                }
            }
        }
        return chooseHealth(mode,hp,score);
    }     static String healthText(float health){
        int tenths=Math.round(Math.max(0f,health)*10f);
        return (tenths/10)+"."+(tenths%10)+" HP";
    }
    public static void draw(GuiGraphicsExtractor g){
        var mc=Minecraft.getInstance();
        int mode=Menu.settings[3];
        if(!Menu.on(0)||mc.level==null||mc.player==null||(mode==0&&!Menu.on(2)&&!Menu.on(8))) return;
        var camera=mc.gameRenderer.mainCamera();
        var origin=camera.position();
        var matrix=camera.getViewRotationProjectionMatrix(new Matrix4f());
        float[] x=new float[8],y=new float[8];
        var v=new Vector4f();
        int w=g.guiWidth(),h=g.guiHeight();
        players: for(var p:mc.level.players()){
            if(p==mc.player||p.isRemoved()||!Menu.inRange(mc.player.distanceToSqr(p))) continue;
            var offset=p.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)).subtract(p.position()).subtract(origin);
            var box=p.getBoundingBox().move(offset);
            float left=Float.MAX_VALUE,right=-left,top=left,bottom=right;
            for(int i=0;i<8;i++){
                v.set((float)((i&1)==0?box.minX:box.maxX),(float)((i&2)==0?box.minY:box.maxY),
                      (float)((i&4)==0?box.minZ:box.maxZ),1f);
                matrix.transform(v);
                if(v.w<=0.05f||!v.isFinite()) continue players;
                x[i]=(1+v.x/v.w)*w/2;
                y[i]=(1-v.y/v.w)*h/2;
                left=Math.min(left,x[i]); right=Math.max(right,x[i]);
                top=Math.min(top,y[i]); bottom=Math.max(bottom,y[i]);
            }
            if(right<0||left>w||bottom<0||top>h) continue;
            if(mode==2){
                for(int i=0;i<8;i++) vertex(g,x[i],y[i]);
                for(int i=0;i<8;i++) for(int bit=1;bit<=4;bit*=2)
                    if((i&bit)==0) edge(g,x[i],y[i],x[i|bit],y[i|bit]);
            }else if(mode==1){
                frame(g,left,top,right,bottom);
            }
            if(Menu.on(2)||Menu.on(8)){
                String name=Menu.on(2)?p.getPlainTextName():"";
                if(Menu.on(8)) name+=(name.isEmpty()?"":"  ")+readHealth(p,mc.level.getScoreboard());
                int size=mc.font.width(name),tx=Math.round((left+right-size)/2),ty=Math.round(top)-14;
                if(Menu.on(6)) g.fill(tx-3,ty-2,tx+size+3,ty+10,0xb010131b);
                g.text(mc.font,name,tx,ty,0xffffffff,true);
            }
        }
    }
}


