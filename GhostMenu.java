package playeresp;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import static playeresp.BlockTools.*;

public final class GhostMenu extends Screen {
    private final Screen parent;
    private static final int MINT=0xff72f1cf, MUTED=0xffb4c3db;
    private int x,y,cols,rows,side,page;
    private boolean issued,confirm;
    private String query="",amount="64",status="";
    private List<Block> catalog,results;
    private Block selected;
    private Button[] cells;
    private Button build,prev,next,remove,give,show,clear,filter;
    private EditBox quantity;

    public GhostMenu(Screen parent){
        super(Component.literal(Lang.t("Фантомные блоки")));
        this.parent=parent;
    }
    public boolean isPauseScreen(){return false;}
    public void onClose(){
        if(parent instanceof InventoryScreen && minecraft.player!=null)
            minecraft.gui.setScreen(new InventoryScreen(minecraft.player));
        else minecraft.gui.setScreen(parent);
    }
    private Component text(String s){return Component.literal(s);}
    private Button button(int a,int b,int w,String label,Runnable click){
        return addRenderableWidget(Button.builder(text(label),btn->click.run()).bounds(a,b,w,18).build());
    }
    private int pages(){return Math.max(1,(results.size()+cells.length-1)/cells.length);}
    private Block cell(int i){
        int n=page*cells.length+i;
        return n<results.size()?results.get(n):null;
    }
    private void refresh(){
        String s=query.strip().toLowerCase(Locale.ROOT);
        results=catalog.stream().filter(b->(!issued||ghosts.containsKey(b)) &&
            (id(b).contains(s)||b.getName().getString().toLowerCase(Locale.ROOT).contains(s))).toList();
        page=Math.min(Math.max(0,page),pages()-1);
        if(selected==null||!results.contains(selected))selected=results.isEmpty()?null:results.getFirst();
        update();
    }
    private void update(){
        for(int i=0;i<cells.length;i++)cells[i].setVisible(cell(i)!=null);
        prev.active=page>0;next.active=page+1<pages();
        give.active=selected!=null;
        remove.active=ghosts.containsKey(selected);
        clear.active=!ghosts.isEmpty()||!Placement.placed.isEmpty();
        build.active=selected!=null && selected.defaultBlockState().getRenderShape()!=net.minecraft.world.level.block.RenderShape.INVISIBLE && (ghosts.containsKey(selected)||!Placement.placed.isEmpty());
        clear.setMessage(text(confirm?Lang.t("Точно?"):Lang.t("Сброс")));
        filter.setMessage(text(issued?Lang.t("Все блоки"):Lang.t("Выдано: ")+ghosts.size()));
        show.setMessage(text(visible?Lang.t("Видны"):Lang.t("Скрыты")));
    }
    private void changePage(int delta){
        page=Math.clamp(page+delta,0,pages()-1);
        confirm=false;update();
    }
    private void issue(){
        if(selected==null)return;
        if(!amount.matches("[0-9]+")||new BigInteger(amount).signum()==0){
            status=Lang.t("Нужно целое число больше нуля");return;
        }
        ghosts.merge(selected,new BigInteger(amount),BigInteger::add);
        visible=true;confirm=false;
        int free=0;
        for(int i=0;i<36;i++)if(minecraft.player.getInventory().getItem(i).isEmpty())free++;
        status=free<ghosts.size()?Lang.t("Не хватает свободных ячеек. См. «Выдано»"):Lang.t("Добавлено × ")+amount+" · "+selected.getName().getString();
        update();
    }
    protected void init(){
        cols=Math.clamp((width-138)/22,4,12);
        rows=Math.clamp((height-78)/22,4,8);
        x=(width-cols*22-132)/2;y=(height-Math.max(166,rows*22+76))/2;
        side=x+cols*22+8;
        int bottom=y+44+rows*22;
        catalog=BuiltInRegistries.BLOCK.stream().sorted(Comparator.comparing(BlockTools::id)).toList();
        var search=addRenderableWidget(new EditBox(font,x+1,y+21,cols*22-3,17,text(Lang.t("Поиск"))));
        search.setMaxLength(160);search.setHint(text(Lang.t("Поиск по названию или ID")));search.setValue(query);
        search.setResponder(v->{query=v;page=0;confirm=false;status="";refresh();});
        filter=button(side,y,78,"",()->{issued=!issued;page=0;confirm=false;status="";search.setValue("");query="";refresh();});
        show=button(side+80,y,44,"",()->{visible=!visible;confirm=false;update();});
        cells=new Button[cols*rows];
        for(int i=0;i<cells.length;i++){
            int n=i;
            cells[i]=button(x+22*(i%cols),y+42+22*(i/cols),20,"",()->{
                selected=cell(n);status="";confirm=false;update();
            });
        }
        quantity=addRenderableWidget(new EditBox(font,side+1,y+61,122,16,text(Lang.t("Количество"))));
        quantity.setMaxLength(Integer.MAX_VALUE);quantity.setValue(amount);quantity.setHint(text(Lang.t("Количество")));
        quantity.setResponder(v->{amount=v.strip();confirm=false;status="";update();});
        String[] preset={"1","16","64","1024"};
        for(int i=0;i<preset.length;i++){
            String val=preset[i];
            button(side+i*31,y+80,30,val,()->quantity.setValue(val));
        }
        give=button(side,y+101,61,Lang.t("Выдать"),this::issue);
        build=button(side+63,y+101,61,Lang.t("Ставить"),()->{
            visible=true;Placement.brush=selected;minecraft.gui.setScreen(null);
        });
        give.setMessage(Component.literal(Lang.t("+ Выдать")).withColor(0x72f1cf));
        remove=button(side,y+122,61,Lang.t("Убрать"),()->{
            ghosts.remove(selected);confirm=false;status=Lang.t("Блок убран");refresh();
        });
        clear=button(side+63,y+122,61,"",()->{
            if(confirm){Placement.clear();ghosts.clear();status=Lang.t("Фантомы очищены");confirm=false;refresh();}
            else{confirm=true;update();}
        });
        prev=button(x,bottom,26,"<",()->changePage(-1));
        next=button(side-36,bottom,26,">",()->changePage(1));
        button(side,Math.max(bottom,y+143),124,Lang.t("Назад"),this::onClose);
        refresh();
    }
    public boolean mouseScrolled(double mx,double my,double dx,double dy){
        if(mx>=x&&mx<side&&my>=y+40&&my<y+43+rows*22&&dy!=0){
            changePage(dy>0?-1:1);return true;
        }
        return super.mouseScrolled(mx,my,dx,dy);
    }
    private void drawIcon(GuiGraphicsExtractor g,Block b,int a,int c){
        var stack=icon(b);
        if(stack.isEmpty())g.text(font,"?",a+5,c+4,MINT,true);
        else g.item(stack,a,c);
    }
    public void extractRenderState(GuiGraphicsExtractor g){
        int bottom=y+44+rows*22;
        g.fill(x-5,y-5,side+129,Math.max(bottom+33,y+164),0xf0101724);
        g.fill(x-5,y-5,side+129,y-3,MINT);
        g.fill(side-5,y,side-4,bottom+17,0xff354560);
        g.text(font,Lang.t("Фантомные блоки"),x+2,y+5,MINT,true);
        for(int i=0;i<cells.length;i++){
            Block b=cell(i);
            if(b!=null&&b==selected)g.fill(cells[i].getX()-1,cells[i].getY()-1,cells[i].getX()+21,cells[i].getY()+19,MINT);
        }
        super.extractRenderState(g);
        for(int i=0;i<cells.length;i++){
            Block b=cell(i);if(b==null)continue;
            int a=cells[i].getX(),c=cells[i].getY();
            drawIcon(g,b,a+2,c+1);
            if(ghosts.containsKey(b))g.fill(a+16,c,a+20,c+4,MINT);
            if(cells[i].isHovered())g.setTooltipForNextFrame(text(b.getName().getString()+" · "+id(b)+
                (ghosts.containsKey(b)?" × "+ghosts.get(b):"")),g.mouseX(),g.mouseY());
        }
        if(selected!=null){
            drawIcon(g,selected,side+1,y+23);
            g.text(font,font.plainSubstrByWidth(selected.getName().getString(),102),side+21,y+22,0xffffffff,true);
            g.text(font,font.plainSubstrByWidth(Lang.t("Выдано: ")+ghosts.getOrDefault(selected,BigInteger.ZERO),102),side+21,y+33,MINT,true);
        }else g.text(font,issued?Lang.t("Список пуст"):Lang.t("Нет совпадений"),x+4,y+50,MUTED,true);
        g.text(font,Lang.t("Количество"),side+1,y+49,MUTED,true);
        String label=(page+1)+" / "+pages();
        g.text(font,label,x+(cols*22-font.width(label))/2,bottom+5,MUTED,true);
        String hint=status.isEmpty()?Lang.t("Только у вас · до смены мира"):status;
        g.text(font,font.plainSubstrByWidth(hint,cols*22+3),x,bottom+21,MUTED,true);
    }
}
