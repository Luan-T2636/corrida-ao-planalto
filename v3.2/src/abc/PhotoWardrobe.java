package abc;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** Interactive version of the approved 1536 x 864 store, using its source art. */
final class PhotoWardrobe {
    private final Game game;
    private static final int[] CARD_X={70,219,367,509,651,798,939,1080,1221,1357};
    private static final int[] CARD_W={141,142,138,138,144,137,137,138,132,121};
    private static final Color PAPER=new Color(245,243,229),DARK=new Color(20,65,53),GOLD=new Color(212,161,47);
    PhotoWardrobe(Game game){this.game=game;}
    private void hit(int id,int x,int y,int w,int h){
        double sx=Game.W/1536.,sy=Game.H/864.;
        game.hits.set(id,new Rectangle((int)Math.round(x*sx),(int)Math.round(y*sy),(int)Math.round(w*sx),(int)Math.round(h*sy)));
    }
    private void text(Graphics2D g,String value,int x,int y,int size,boolean bold){
        g.setColor(DARK);g.setFont(new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size));g.drawString(value,x,y);
    }
    private void fitText(Graphics2D g,String value,int x,int y,int width,int size){
        while(size>12){g.setFont(new Font("SansSerif",Font.BOLD,size));if(g.getFontMetrics().stringWidth(value)<=width)break;size--;}
        text(g,value,x,y,size,true);
    }
    private void wrap(Graphics2D g,String value,int x,int y,int width,int size){
        g.setFont(new Font("SansSerif",Font.PLAIN,size));String line="";int row=0;
        for(String word:value.split(" ")){String next=line.isEmpty()?word:line+" "+word;
            if(!line.isEmpty()&&g.getFontMetrics().stringWidth(next)>width){text(g,line,x,y+row++*(size+4),size,false);line=word;}else line=next;
        }
        if(!line.isEmpty())text(g,line,x,y+row*(size+4),size,false);
    }
    private void box(Graphics2D g,int x,int y,int w,int h,boolean selected){
        g.setColor(selected?new Color(255,235,180):new Color(255,255,251));g.fillRoundRect(x,y,w,h,16,16);
        g.setColor(selected?GOLD:new Color(210,211,193));g.setStroke(new BasicStroke(selected?2.5f:2));g.drawRoundRect(x,y,w,h,16,16);
    }
    private void button(Graphics2D g,String label,int id,int x,int y,int w,int h,boolean filled){
        g.setColor(filled?DARK:new Color(255,255,251));g.fillRoundRect(x,y,w,h,12,12);
        g.setColor(DARK);g.setStroke(new BasicStroke(2));g.drawRoundRect(x,y,w,h,12,12);
        g.setColor(filled?Color.WHITE:DARK);g.setFont(new Font("SansSerif",Font.BOLD,21));
        g.drawString(label,x+(w-g.getFontMetrics().stringWidth(label))/2,y+h/2+8);hit(id,x,y,w,h);
    }
    private void figure(Graphics2D g,int who,int item,int x,int y,int w,int h){ReferenceArt.fit(g,ReferenceArt.sprite(who,item),x,y,w,h);}
    private void portraitCard(Graphics2D g,int who,boolean selected){
        int x=CARD_X[who],w=CARD_W[who];
        box(g,x,128,w,139,selected);ReferenceArt.fit(g,ReferenceArt.portrait(who),x+14,137,w-28,92);
        ElectionTheme.flag(g,who,x+18,235,15);text(g,ElectionTheme.shortName(who),x+47,249,who==1||who==4?17:19,true);
        if(selected){g.setColor(GOLD);g.fillRoundRect(x+29,257,79,4,4,4);}
    }
    void draw(Graphics2D original){
        for(int i=0;i<110;i++)game.hits.add(new Rectangle());
        Graphics2D g=(Graphics2D)original.create();g.scale(Game.W/1536.,Game.H/864.);
        g.drawImage(ReferenceArt.SHOP,0,0,1536,864,null);
        int who=game.candidate,item=game.shopOutfit;
        // The original Bolsonaro card, headings, background and footer artwork stay intact.
        for(int i=0;i<10;i++)hit(100+i,CARD_X[i],128,CARD_W[i],139);
        hit(18,24,171,35,45);hit(19,1490,171,35,45);
        if(who!=1){portraitCard(g,1,false);portraitCard(g,who,true);}
        if(game.profile.coins()!=480){
            g.setColor(new Color(252,231,180));g.fillRoundRect(911,73,148,39,12,12);
            fitText(g,game.profile.coins()+" moedas",918,101,139,25);
        }
        hit(14,1087,69,142,46);hit(15,1246,69,247,46);
        if(game.shopOwnedOnly){button(g,"LOJA",14,1087,69,142,46,false);button(g,"MEU GUARDA-ROUPA",15,1246,69,247,46,true);}
        if(who!=1||item!=3||game.previewRun){
            g.setColor(PAPER);g.fillRect(44,294,426,10);g.fillRoundRect(40,301,435,449,17,17);
            g.setColor(new Color(218,222,198));g.fill(new Ellipse2D.Double(70,351,387,363));
            if(game.previewRun){Graphics2D z=(Graphics2D)g.create();z.translate(257,591);z.scale(363,363);
                RunnerArt.Pose pose=RunnerArt.Pose.preview(game.uiTime,true);
                pose.facing=1;
                game.runnerArt.draw(z,who,item,pose,game.uiTime,0,0,0);z.dispose();
            }else figure(g,who,item,111,302,309,442);
            g.setColor(DARK);g.fillRoundRect(48,306,157,35,10,10);g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,19));g.drawString("PRÉVIA VISUAL",57,331);
        }
        int[] order=who==1?new int[]{0,4,1,3,5,2}:new int[]{0,1,2,3,4,5};int shown=0;
        // Reuse all six original Bolsonaro cards when their state matches the reference.
        for(int slot:order){
            if(!Outfits.valid(who,slot))continue;
            if(game.shopOwnedOnly&&!game.profile.owns(who,slot))continue;
            int x=490+(shown%3)*337,y=301+(shown/3)*221;shown++;
            boolean selected=item==slot,owned=game.profile.owns(who,slot),equipped=game.profile.outfit(who)==slot;
            boolean sourceCard=who==1&&!game.shopOwnedOnly&&((slot==3&&selected)||(slot!=3&&!selected));
            if(!sourceCard){
                box(g,x,y,322,208,selected);figure(g,who,slot,x+10,y+7,142,192);
                int size=Outfits.name(who,slot).length()>15?22:26;
                fitText(g,Outfits.name(who,slot),x+157,y+46,158,size);
                g.setColor(new Color(255,238,197));g.fillRoundRect(x+157,y+68,152,34,22,22);
                text(g,owned?equipped?"EQUIPADO":"ADQUIRIDO":Outfits.price(who,slot)+" moedas",x+165,y+92,owned?16:19,true);
                wrap(g,Outfits.description(who,slot),x+158,y+127,152,19);
            }else{
                if(slot==0&&!equipped||slot!=0&&owned){
                    g.setColor(owned?new Color(219,239,219):new Color(255,239,203));g.fillRoundRect(x+159,y+66,150,35,20,20);
                    text(g,equipped?"EQUIPADO":owned?"ADQUIRIDO":"GRÁTIS",x+167,y+91,16,true);
                }
            }
            hit(20+slot,x,y,322,208);
        }
        // Hide unused catalogue spaces, including unowned items in inventory mode.
        while(shown<6){int x=490+shown%3*337,y=301+shown/3*221;g.setColor(PAPER);g.fillRoundRect(x,y,322,208,14,14);shown++;}
        if(game.shopOwnedOnly){
            g.setColor(new Color(248,245,230));g.fillRoundRect(493,746,1000,20,8,8);text(g,"Somente figurinos adquiridos. Comprar e equipar são ações separadas.",505,762,16,false);
        }
        box(g,337,770,871,80,false);ReferenceArt.fit(g,ReferenceArt.portrait(who),352,778,73,63);
        fitText(g,Outfits.name(who,item).toUpperCase(java.util.Locale.ROOT),455,820,169,24);
        boolean owned=game.profile.owns(who,item),equipped=game.profile.outfit(who)==item;
        g.setColor(new Color(255,232,178));g.fillRoundRect(636,788,177,44,30,30);
        text(g,owned?equipped?"EQUIPADO":"ADQUIRIDO":Outfits.price(who,item)+" moedas",650,819,owned?17:22,true);
        button(g,owned?equipped?"EQUIPADO":"EQUIPAR":"COMPRAR",7,846,789,162,42,true);
        button(g,game.previewRun?"PARAR PRÉVIA":"EXPERIMENTAR",8,1023,789,170,42,false);
        hit(9,25,787,172,52);hit(17,1306,786,205,56);
        if(Boolean.getBoolean("planalto.testMode")){
            g.setColor(PAPER);g.fillRoundRect(493,744,1003,23,8,8);
            text(g,"MODO TESTE: figurinos liberados. Movimento original em todos os personagens.",502,761,16,true);
        }
        if(!game.profile.message.isEmpty()){
            g.setColor(new Color(245,243,229));g.fillRoundRect(493,744,1003,23,8,8);text(g,game.profile.message,502,761,16,true);
        }
        if(game.shopConfirm){
            g.setColor(new Color(6,28,22,155));g.fillRect(0,0,1536,864);box(g,490,329,588,268,false);
            text(g,"Confirmar compra",523,374,29,true);text(g,Outfits.name(who,item),523,414,25,true);
            text(g,"Preço: "+Outfits.price(who,item)+" moedas",523,451,21,false);
            text(g,"Saldo depois: "+(game.profile.coins()-Outfits.price(who,item)),523,482,21,false);
            for(int i=0;i<game.hits.size();i++)game.hits.set(i,new Rectangle());
            button(g,"CONFIRMAR",7,523,522,246,49,true);button(g,"CANCELAR",16,792,522,246,49,false);
        }
        g.dispose();
    }
}
