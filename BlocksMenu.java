package playeresp;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import static playeresp.BlockTools.*;

public final class BlocksMenu extends Screen {
    int tab,page,rows,x,y,w;
    boolean only;
    String search="",amount="64",notice="";
    List<Block> all,results;
    Button[] buttons;
    Button prev,next;
    EditBox query,count;
    public BlocksMenu(){super(Component.literal(Lang.t("Блоки")));}
    public boolean isPauseScreen(){return false;}
    public void onClose(){minecraft.gui.setScreen(new Menu());}
    Button button(int xx,int yy,int size,String name,Runnable action){
        return addRenderableWidget(Button.builder(Component.literal(name),b->action.run()).bounds(xx,yy,size,18).build());
    }
    boolean picked(Block b){return tab==2?ghosts.containsKey(b):(tab==0?targets:ores).contains(b);}
    String shortId(Block b){return id(b).replaceFirst("^minecraft:","");}
    void filter(){
        String s=search.strip().toLowerCase(Locale.ROOT);
        results=all.stream().filter(b->(!only||picked(b))&&(id(b).contains(s)||b.getName().getString().toLowerCase(Locale.ROOT).contains(s))).toList();
        page=Math.min(page,Math.max(0,(results.size()-1)/rows));
        for(int i=0;i<rows;i++){
            int n=page*rows+i;
            Button btn=buttons[i];
            btn.setVisible(n<results.size());
            if(!btn.isVisible())continue;
            Block block=results.get(n);
            String prefix=tab==2?(picked(block)?"− ":"+ "):(picked(block)?"✓ ":"");
            String title=prefix+block.getName().getString()+" · "+shortId(block);
            btn.setMessage(Component.literal(font.plainSubstrByWidth(title,w-32)).withColor(picked(block)?0x72ffd2:0xffffff));
        }
        prev.active=page>0;next.active=(page+1)*rows<results.size();
    }
    void select(int row){
        int n=page*rows+row;
        if(n>=results.size())return;
        Block block=results.get(n);
        if(tab==2){
            if(only){ghosts.remove(block);notice=Lang.t("Фантом убран");}
            else{
                if(!amount.matches("[0-9]+")||new BigInteger(amount).signum()==0){notice=Lang.t("Введите целое число больше нуля");return;}
                ghosts.merge(block,new BigInteger(amount),BigInteger::add);
                if(!visible){visible=true;rebuildWidgets();}
                notice=Lang.t("Добавлено × ")+amount+" · "+shortId(block);
            }
        }else{
            var set=tab==0?targets:ores;
            if(!set.add(block))set.remove(block); else if(tab==1&&!highlight){highlight=true;rebuildWidgets();}
            save();
        }
        filter();
    }
    protected void init(){
        w=Math.min(326,width-10);x=(width-w)/2;
        rows=Math.max(1,Math.min(9,(height-115)/20));y=(height-110-rows*20)/2;
        all=BuiltInRegistries.BLOCK.stream().sorted(Comparator.comparing(BlockTools::id)).toList();
        String[] tabs={Lang.t("Автомайн"),Lang.t("ESP руд"),Lang.t("Фантомы")};
        for(int i=0;i<3;i++){
            int k=i;
            button(x+i*w/3,y,w/3-2,(i==tab?"• ":"")+tabs[i],()->{
                if(k==2){minecraft.gui.setScreen(new GhostMenu(this));return;} tab=k;page=0;only=false;search="";notice="";rebuildWidgets();
            });
        }
        boolean enabled=tab==0?mining:tab==1?highlight:visible;
        button(x,y+21,w/3-2,enabled?Lang.t("ВКЛ"):Lang.t("ВЫКЛ"),()->{
            if(tab==0)mining=!mining;
            else if(tab==1){highlight=!highlight;save();}
            else visible=!visible;
            rebuildWidgets();
        });
        button(x+w/3,y+21,w/3-2,only?Lang.t("Показать все"):tab==2?Lang.t("Выданные"):Lang.t("Выбранные"),()->{
            only=!only;page=0;notice="";rebuildWidgets();
        });
        if(tab==1)button(x+2*w/3,y+21,w/3,Lang.t("Радиус ")+(radius==0?"∞":radius),()->{radius=radius==16?0:radius==0?8:radius+4;save();rebuildWidgets();});
        else if(tab==0)button(x+2*w/3,y+21,w/3,Lang.t("Очистить"),()->{targets.clear();mining=false;save();rebuildWidgets();});
        else{
            count=addRenderableWidget(new EditBox(font,x+2*w/3+2,y+22,w/3-4,16,Component.literal(Lang.t("Количество"))));
            count.setMaxLength(Integer.MAX_VALUE);count.setValue(amount);count.setResponder(v->amount=v.strip());
        }
        query=addRenderableWidget(new EditBox(font,x+2,y+43,w-4,16,Component.literal(Lang.t("Поиск"))));
        query.setHint(Component.literal(Lang.t("Название или ID блока")));query.setMaxLength(160);query.setValue(search);
        buttons=new Button[rows];
        for(int i=0;i<rows;i++){int k=i;buttons[i]=button(x+20,y+62+i*20,w-20,"",()->select(k));}
        int bottom=y+63+rows*20;
        prev=button(x,bottom,32,"<",()->{page=Math.max(0,page-1);filter();});
        next=button(x+w-32,bottom,32,">",()->{page++;filter();});
        button(x+w/2-42,bottom,84,Lang.t("Назад"),this::onClose);
        if(tab!=0)button(x+35,bottom,w/2-80,Lang.t("Сброс"),()->{
            if(tab==1){ores.clear();save();}else ghosts.clear();
            notice="";filter();
        });
        query.setResponder(v->{search=v;page=0;notice="";filter();});
        filter();
    }
    public void extractRenderState(GuiGraphicsExtractor g){
        super.extractRenderState(g);
        for(int i=0;i<rows;i++){
            int n=page*rows+i;
            if(n>=results.size())break;
            Block b=results.get(n);
            var stack=icon(b);
            if(!stack.isEmpty())g.item(stack,x+1,y+63+i*20);
            if(buttons[i].isHovered())g.setTooltipForNextFrame(Component.literal(id(b)+(tab==2&&picked(b)?" × "+ghosts.get(b):"")),g.mouseX(),g.mouseY());
        }
        String tip=tab==0?Lang.t("Добыча выбранного блока под прицелом"):tab==1?Lang.t("Выберите блоки для подсветки"):only?Lang.t("Нажмите на блок, чтобы убрать его"):Lang.t("Справа вверху — количество. Нажмите блок для выдачи");
        g.text(font,font.plainSubstrByWidth(notice.isEmpty()?tip:notice,w),x,y+86+rows*20,0xffa6ffeb,true);
        g.text(font,(page+1)+"/"+Math.max(1,(results.size()+rows-1)/rows),x+w/2+46,y+68+rows*20,0xffffffff,true);
    }
}
