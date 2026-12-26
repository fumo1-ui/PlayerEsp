package playeresp;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.Properties;

public class Menu extends Screen {
    static boolean english;
    static final Path file=FabricLoader.getInstance().getConfigDir().resolve("playeresp.properties");
    static final String[] labels={"ESP","Контур модели","Ник сверху","Рамка","Цвет","Толщина","Фон ника","Дальность","Здоровье","Источник HP","Fullbright"};
    static final String[] keys={"option0","option1","option2","box","color","width","bg","range","health","hpSource","fullbright"};
    static final String[] toggle={"Выкл","Вкл"};
    static final String[][] values={toggle,toggle,toggle,{"Выкл","2D Box","3D Box"},
        {"Бирюза","Красный","Зелёный","Золото","Белый","Розовый"},
        {"1 px","2 px","3 px"},toggle,{"32 м","64 м","96 м","128 м","Все"},toggle,{"Авто","Игрок","Табло","Оба"},toggle};
    static final int[] colors={0xff35ffff,0xffff5353,0xff62ff72,0xffffd850,0xffffffff,0xffff70cb};
    static final int[] settings={1,0,1,2,0,0,1,4,1,0,1};
    static {
        if(Files.exists(file)) try(var in=Files.newInputStream(file)){
            Properties p=new Properties();
            p.load(in);
            english="en".equals(p.getProperty("language"));
            for(int i=0;i<keys.length;i++){
                String v=p.getProperty(keys[i]);
                if(v==null) continue;
                try{settings[i]=i<3?(Boolean.parseBoolean(v)?1:0):Math.floorMod(Integer.parseInt(v),values[i].length);}
                catch(NumberFormatException ignored){}
            }
        } catch(Exception e){e.printStackTrace();}
    }
    static void save(){
        Properties p=new Properties();
        p.setProperty("language",english?"en":"ru");
        for(int i=0;i<keys.length;i++) p.setProperty(keys[i],i<3?Boolean.toString(on(i)):Integer.toString(settings[i]));
        try(var out=Files.newOutputStream(file)){p.store(out,"Player ESP");}
        catch(Exception e){e.printStackTrace();}
    }
    public static boolean on(int i){return settings[i]!=0;}
    public static boolean inRange(double squared){
        int r=32*(settings[7]+1);
        return settings[7]==4 || squared<=r*r;
    }
    public static int color(){return colors[settings[4]];}
    public Menu(){super(Component.literal("Player ESP"));}
    Component label(int i){
        return Component.literal(Lang.t(labels[i])+": "+Lang.t(values[i][settings[i]]))
            .withColor(i==4?color()&0xffffff:values[i]==toggle?(on(i)?0x80ffbf:0xff9090):0xffffff);
    }
    protected void init(){
        int w=Math.min(154,(width-12)/2),y=height/2-83;
        for(int i=0;i<keys.length;i++){
            final int k=i;
            addRenderableWidget(Button.builder(label(k),b->{
                settings[k]=(settings[k]+1)%values[k].length;
                b.setMessage(label(k));
                save();
            }).bounds(width/2+(i%2==0?-w-2:2),y+i/2*24,w,20).build());
        }
        addRenderableWidget(Button.builder(Component.literal(Lang.t("Блоки")),b->minecraft.gui.setScreen(new BlocksMenu())).bounds(width/2+2,y+120,w/2-1,20).build());
        addRenderableWidget(Button.builder(Component.literal(Lang.t("Полёт / Freecam")),b->minecraft.gui.setScreen(new Motion())).bounds(width/2-w-2,y+143,w,20).build());
        addRenderableWidget(Button.builder(Component.literal(english?"Language: English":"Язык: Русский"),b->{english=!english;save();rebuildWidgets();}).bounds(width/2+2,y+143,w,20).build());
        addRenderableWidget(Button.builder(Component.literal(Lang.t("Готово")),b->onClose()).bounds(width/2+3+w/2,y+120,w/2-1,20).build());
    }
    public boolean isPauseScreen(){return false;}
}
