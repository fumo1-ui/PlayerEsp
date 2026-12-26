package playeresp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class Motion extends Screen {
    static LocalPlayer owner;
    static ClientInput input;
    static Vec3 pos;
    static long last;
    static boolean fly,oldFly,oldMay;
    static float oldSpeed;
    static int camSpeed=2,speed=2;
    static final float[] rates={.25f,.5f,1,1.5f,2,3,5};
    public Motion(){super(Component.literal(Lang.t("Полёт")));}
    public boolean isPauseScreen(){return false;}
    public void onClose(){minecraft.gui.setScreen(new Menu());}
    static void stop(){
        if(owner!=null && input!=null)owner.input=input;
        input=null;pos=null;
    }
    static void flight(boolean enable){
        var a=owner.getAbilities();
        if(enable&&!fly){oldFly=a.flying;oldMay=a.mayfly;oldSpeed=a.getFlyingSpeed();}
        a.mayfly=enable||oldMay;a.flying=enable||oldFly;
        a.setFlyingSpeed(enable?.05f*rates[speed]:oldSpeed);
        fly=enable;
    }
    public static void check(){
        var p=Minecraft.getInstance().player;
        if(owner!=p || p==null || !p.isAlive()){
            stop();if(fly)flight(false);owner=p;
        }
    }
    public static void toggle(){
        check();
        if(pos!=null){stop();return;}
        if(owner==null||!owner.isAlive())return;
        Placement.exit();BlockTools.mining=false;
        input=owner.input;owner.input=new ClientInput();
        pos=owner.getEyePosition();last=System.nanoTime();
    }
    public static Vec3 camera(){
        if(pos==null)return null;
        var mc=Minecraft.getInstance();
        if(mc.player!=owner||mc.level==null)return null;
        long now=System.nanoTime();
        double dt=Math.min(.1,(now-last)*1e-9);last=now;
        if(mc.gui.screen()==null && mc.isWindowActive()){
            var k=mc.options;
            int f=(k.keyUp.isDown()?1:0)-(k.keyDown.isDown()?1:0);
            int l=(k.keyLeft.isDown()?1:0)-(k.keyRight.isDown()?1:0);
            int u=(k.keyJump.isDown()?1:0)-(k.keyShift.isDown()?1:0);
            double yaw=Math.toRadians(owner.getYRot());
            var dir=new Vec3(l*Math.cos(yaw)-f*Math.sin(yaw),u,l*Math.sin(yaw)+f*Math.cos(yaw));
            pos=pos.add(dir.normalize().scale(dt*8*rates[camSpeed]));
        }
        return pos;
    }
    public static void pick(float partial){
        var mc=Minecraft.getInstance();
        if(pos==null||owner==null||mc.player!=owner||mc.level==null)return;
        var v=owner.getViewVector(partial);
        double br=owner.blockInteractionRange(),er=owner.entityInteractionRange();
        var end=pos.add(v.scale(br));
        var b=mc.level.clip(new ClipContext(pos,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,owner));
        mc.crosshairPickEntity=null;
        mc.hitResult=b.getType()==HitResult.Type.BLOCK && !owner.isWithinBlockInteractionRange(b.getBlockPos(),0)?
            BlockHitResult.miss(end,b.getDirection(),b.getBlockPos()):b;
        double best=Math.min(er*er,pos.distanceToSqr(b.getLocation()));
        var to=pos.add(v.scale(er));
        for(var e:mc.level.getEntities(owner,new AABB(pos,to).inflate(1))){
            if(!(e instanceof LivingEntity)||!e.isPickable()||e.isSpectator())continue;
            var hit=e.getBoundingBox().inflate(e.getPickRadius()).clip(pos,to);
            if(hit.isEmpty()||owner.getEyePosition().distanceToSqr(hit.get())>er*er)continue;
            double d=pos.distanceToSqr(hit.get());
            if(d<best){best=d;mc.hitResult=new EntityHitResult(e,hit.get());mc.crosshairPickEntity=e;}
        }
    }
    void row(int i,String name,Runnable action){
        addRenderableWidget(Button.builder(Component.literal(name),b->{action.run();rebuildWidgets();})
            .bounds(width/2-110,height/2-60+24*i,220,20).build());
    }
    protected void init(){
        check();
        row(0,"Freecam [F6]   "+(pos!=null?Lang.t("ВКЛ"):Lang.t("ВЫКЛ")),Motion::toggle);
        row(1,Lang.t("Скорость камеры × ")+rates[camSpeed],()->camSpeed=(camSpeed+1)%rates.length);
        row(2,"Fly   "+(fly?Lang.t("ВКЛ"):Lang.t("ВЫКЛ")),()->{if(owner!=null)flight(!fly);});
        row(3,Lang.t("Скорость Fly × ")+rates[speed],()->{speed=(speed+1)%rates.length;if(fly)flight(true);});
        addRenderableWidget(Button.builder(Component.literal(Lang.t("Назад")),b->onClose()).bounds(width/2-110,height/2+40,220,20).build());
    }
}
