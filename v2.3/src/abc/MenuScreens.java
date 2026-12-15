package abc;

import java.awt.*;
import java.awt.geom.*;

/** Menus and wardrobe use the same articulated artwork as the race. */
final class MenuScreens {
    private final Game game;
    MenuScreens(Game game){this.game=game;}
    void button(Graphics2D g,String title,String subtitle,int x,int y,int w,int h,boolean main){
        int id=game.hits.size();game.hits.add(new Rectangle(x,y,w,h));boolean over=game.hover==id;
        g.setColor(over?Game.BLUE:main?Game.NAVY:Color.WHITE);g.fillRoundRect(x,y,w,h,16,16);
        g.setColor(main||over?Game.WHITE:Game.NAVY);Game.text(g,title,x+22,y+(subtitle.isEmpty()?h/2+7:30),h>60?23:17,true,g.getColor());
        if(!subtitle.isEmpty())Game.text(g,subtitle,x+22,y+h-17,14,false,main||over?new Color(216,228,214):Game.MUTED);
    }
    void coins(Graphics2D g,int x,int y){
        g.setColor(Game.CREAM);g.fillRoundRect(x,y,205,44,22,22);g.setColor(Game.ORANGE);g.fillOval(x+12,y+10,24,24);
        Game.text(g,"C",x+18,y+28,15,true,Game.NAVY);Game.text(g,""+game.profile.coins()+" moedas",x+47,y+29,17,true,Game.NAVY);
    }
    void runner(Graphics2D g,int who,int outfit,double x,double y,double size,boolean run){
        Graphics2D z=(Graphics2D)g.create();z.translate(x,y);z.scale(size,size);
        game.runnerArt.draw(z,who,outfit,RunnerArt.Pose.preview(game.uiTime,run),game.uiTime,0,0,0);z.dispose();
    }
    void home(Graphics2D g){
        game.mast(g,"VERSÃO 2.3   /   SÁTIRA");coins(g,1104,73);
        Game.mono(g,"CADA VIRADA MUDA A DISPUTA",61,105,16,Game.MUTED);
        Game.text(g,"CORRIDA AO",56,188,64,true,Game.NAVY);Game.text(g,"PLANALTO",55,264,82,true,Game.NAVY);
        Game.text(g,"Escolha seu candidato. Descubra o caminho.",61,312,22,false,Game.MUTED);
        Game.text(g,"Ganhe moedas e entre na pista com o seu estilo.",61,343,19,false,Game.MUTED);
        button(g,"JOGAR SOLO","Você contra três bots • três pistas em movimento",60,389,489,80,true);
        button(g,"MULTIPLAYER","Crie uma partida ou conecte-se aos amigos",60,485,489,80,false);
        button(g,"PERSONALIZAÇÃO","Escolha seu personagem e visite o guarda-roupa",60,581,489,80,false);
        g.setColor(new Color(215,221,192));g.fill(new Ellipse2D.Double(634,367,665,209));
        g.setColor(Game.LINE);g.setStroke(new BasicStroke(3));g.draw(new Ellipse2D.Double(654,400,625,159));
        runner(g,(game.candidate+1)%3,0,780,469,170,true);
        runner(g,(game.candidate+2)%3,0,1170,464,170,true);
        runner(g,game.candidate,game.profile.outfit(game.candidate),983,449,270,true);
        ElectionTheme.name(g,game.candidate,842,635,27,true,Game.NAVY);
        Game.text(g,Profile.OUTFITS[game.profile.outfit(game.candidate)],842,665,17,false,Game.MUTED);
        Game.text(g,"Falas e situações fictícias. Caricaturas criadas para uma sátira.",61,728,15,false,Game.MUTED);
    }
    void tracks(Graphics2D g){
        game.mast(g,"CLÁSSICO   /   VOCÊ + 3 BOTS");coins(g,1104,72);
        Game.text(g,"Escolha a pista",42,135,45,true,Game.NAVY);
        Game.text(g,"Seu personagem:",45,174,19,false,Game.MUTED);
        ElectionTheme.name(g,game.candidate,208,174,19,true,Game.NAVY);
        for(int i=0;i<3;i++){
            int x=42+i*430;boolean active=game.selection==i;g.setColor(active?Game.NAVY:Game.LINE);g.fillRoundRect(x,216,414,325,18,18);
            g.setColor(active?Game.CREAM:Game.WHITE);g.fillRoundRect(x+2,218,410,321,16,16);
            Game.mono(g,"0"+(i+1)+" / "+Track.NAMES[i].toUpperCase(),x+18,251,14,Game.NAVY);
            Graphics2D mini=(Graphics2D)g.create();mini.translate(x+18,280);double scale=378./game.previews[i].width;mini.scale(scale,scale);
            Game.drawMap(mini,game.previews[i],-1,.11);mini.dispose();
            Game.text(g,ElectionTheme.STAGES[i],x+18,473,25,true,Game.NAVY);
            Game.text(g,new String[]{"Espinhos, desvios e viradas de 90°.","Observe as saídas antes de descer.","Use E na urna para antecipar a troca."}[i],x+18,508,17,false,Game.MUTED);
            game.hits.add(new Rectangle(x,216,414,325));
        }
        button(g,"JOGAR  →","",1025,595,289,58,true);
        button(g,"← Menu","",43,595,185,58,false);
        button(g,"Personalização","",246,595,243,58,false);
        Game.text(g,"WASD / Setas mover   •   Espaço sabotar   •   E trocar módulos   •   P pausar",44,718,17,false,Game.MUTED);
    }
    void characters(Graphics2D g){
        game.mast(g,"PERSONAGENS   /   9 OPÇÕES");
        Game.text(g,"Escolha quem entra na disputa",43,111,38,true,Game.NAVY);
        Game.text(g,"Os mesmos personagens estão disponíveis no solo e no multiplayer.",46,146,18,false,Game.MUTED);
        for(int index=0;index<ElectionTheme.PLAYABLE.length;index++){
            int who=ElectionTheme.PLAYABLE[index],x=44+index%3*430,y=178+index/3*157;
            boolean selected=who==game.candidate;
            g.setColor(selected?Game.ORANGE:Game.LINE);g.fillRoundRect(x,y,412,144,16,16);
            g.setColor(selected?Game.CREAM:Game.WHITE);g.fillRoundRect(x+2,y+2,408,140,14,14);
            runner(g,who,game.profile.outfit(who),x+66,y+104,112,false);
            ElectionTheme.name(g,who,x+132,y+46,20,true,Game.NAVY);
            Game.text(g,ElectionTheme.COUNTRIES[who],x+132,y+77,15,false,Game.MUTED);
            Game.text(g,selected?"SELECIONADO":"ESCOLHER  →",x+132,y+114,14,true,selected?Game.NAVY:Game.BLUE);
            game.hits.add(new Rectangle(x,y,412,144));
        }
        button(g,"← Voltar à loja","",44,670,243,47,false);
        Game.text(g,"Roupas e moedas já adquiridas continuam no seu perfil.",321,702,17,false,Game.MUTED);
        if(!game.profile.message.isEmpty())Game.text(g,game.profile.message,46,746,15,true,Game.BLUE);
    }
    // Stable action IDs keep filtered inventory and UI actions in sync.
    private void shopHit(int id,int x,int y,int w,int h){game.hits.set(id,new Rectangle(x,y,w,h));}
    private void shopControl(Graphics2D g,int id,String title,int x,int y,int w,int h,boolean selected){
        shopHit(id,x,y,w,h);boolean over=game.hover==id;
        g.setColor(over?Game.BLUE:selected?Game.NAVY:Game.WHITE);g.fillRoundRect(x,y,w,h,12,12);
        Game.text(g,title,x+14,y+h/2+6,16,true,selected||over?Game.WHITE:Game.NAVY);
    }
    void wardrobe(Graphics2D g){
        for(int i=0;i<18+ElectionTheme.PLAYABLE.length;i++)game.hits.add(new Rectangle());
        game.mast(g,"LOJA  /  PROVADOR");coins(g,1104,66);
        Game.text(g,"Seu personagem. Seu estilo.",44,112,34,true,Game.NAVY);
        Game.text(g,"Escolha uma roupa, experimente e equipe.",46,140,17,false,Game.MUTED);
        // All nine racing characters stay visible; the announcer remains on the track.
        for(int i=0;i<ElectionTheme.PLAYABLE.length;i++){
            int who=ElectionTheme.PLAYABLE[i],x=44+i*142,y=160;boolean selected=who==game.candidate;
            g.setColor(selected?Game.ORANGE:Game.LINE);g.fillRoundRect(x,y,134,113,14,14);
            g.setColor(selected?Game.CREAM:Game.WHITE);g.fillRoundRect(x+2,y+2,130,109,12,12);
            game.theme.person(g,who,x+34,y+7,66,69);
            String label=ElectionTheme.shortName(who);int size=who==1?13:15;
            ElectionTheme.flag(g,who,x+8,y+88,11);
            Game.text(g,label,x+30,y+99,size,true,Game.NAVY);
            shopHit(18+i,x,y,134,113);
        }
        Game.text(g,"Provador",44,306,22,true,Game.NAVY);
        Game.text(g,"Roupas",400,306,22,true,Game.NAVY);
        shopControl(g,14,"Loja",567,284,125,32,!game.shopOwnedOnly);
        shopControl(g,15,"Minhas roupas",702,284,208,32,game.shopOwnedOnly);
        g.setColor(Game.LINE);g.fillRoundRect(44,321,329,335,18,18);
        g.setColor(new Color(250,248,237));g.fillRoundRect(46,323,325,331,16,16);
        g.setPaint(new GradientPaint(76,354,Game.CREAM,330,615,new Color(229,234,211)));
        g.fill(new Ellipse2D.Double(73,352,270,270));
        g.setColor(new Color(40,64,42,35));g.fillOval(108,579,206,34);
        RunnerArt.Pose pose=RunnerArt.Pose.preview(game.uiTime,game.previewRun);pose.facing=game.previewDirection;
        Graphics2D body=(Graphics2D)g.create();body.translate(208,512);body.scale(218,218);
        game.runnerArt.draw(body,game.candidate,game.shopOutfit,pose,game.uiTime,0,0,0);body.dispose();
        if(game.shopFlash>0)Game.text(g,"NOVA ROUPA!",123,350,18,true,Game.BLUE);
        ElectionTheme.name(g,game.candidate,65,636,21,true,Game.NAVY);
        shopControl(g,8,game.previewRun?"Ⅱ Parar":"▶ Correr",44,669,156,38,false);
        shopControl(g,9,"← Menu",211,669,162,38,false);
        String[] directions={"Dir.","Frente","Esq.","Costas"};
        for(int i=0;i<4;i++)shopControl(g,10+i,directions[i],44+i*84,715,78,32,game.previewDirection==i);
        int shown=0;
        for(int item=0;item<Profile.OUTFITS.length;item++){
            boolean owned=game.profile.owns(game.candidate,item);if(game.shopOwnedOnly&&!owned)continue;
            int x=400+shown%2*265,y=328+shown/2*168;shown++;boolean selected=game.shopOutfit==item;
            g.setColor(selected?Game.ORANGE:Game.LINE);g.fillRoundRect(x,y,252,156,14,14);
            g.setColor(selected?new Color(255,245,211):Game.WHITE);g.fillRoundRect(x+2,y+2,248,152,12,12);
            runner(g,game.candidate,item,x+51,y+103,103,false);
            Game.text(g,Profile.OUTFITS[item],x+103,y+36,15,true,Game.NAVY);
            String state=item==game.profile.outfit(game.candidate)?"EQUIPADO":owned?"ADQUIRIDO":Profile.PRICES[item]+" moedas";
            Game.text(g,state,x+103,y+67,13,true,owned?Game.BLUE:Game.MUTED);
            Game.text(g,selected?"EM PRÉVIA":"Experimentar",x+103,y+109,13,true,Game.MUTED);
            shopHit(item+3,x,y,252,156);
        }
        if(game.shopOwnedOnly&&shown==1){
            Game.text(g,"Seu guarda-roupa começa aqui.",400,533,19,true,Game.NAVY);
            Game.text(g,"Visite a Loja para experimentar outros visuais.",400,562,16,false,Game.MUTED);
        }
        g.setColor(Game.LINE);g.fillRoundRect(952,321,364,335,18,18);
        g.setColor(Game.WHITE);g.fillRoundRect(954,323,360,331,16,16);
        int item=game.shopOutfit,price=Profile.PRICES[item],balance=game.profile.coins();
        boolean owned=game.profile.owns(game.candidate,item),equipped=game.profile.outfit(game.candidate)==item;
        Game.text(g,game.shopConfirm?"Confirmar compra":"Item selecionado",973,355,19,true,Game.NAVY);
        Game.text(g,Profile.OUTFITS[item],973,390,25,true,Game.NAVY);
        Game.text(g,new String[]{"O visual original do personagem.","Um estilo leve para a disputa.","Elegância para chegar ao Planalto.","Um visual descontraído de verão."}[item],973,419,16,false,Game.MUTED);
        Game.fill(g,Game.LINE,973,436,321,1);
        Game.text(g,owned?"Esta roupa já é sua":"Preço: "+price+" moedas",973,468,21,true,Game.NAVY);
        String detail=owned?(equipped?"Pronta para a próxima corrida":"Equipe para usar na corrida"):balance>=price?"Após a compra: "+(balance-price)+" moedas":"Faltam "+(price-balance)+" moedas";
        Game.text(g,detail,973,495,16,false,Game.MUTED);
        String action=owned?(equipped?"ROUPA EQUIPADA":"EQUIPAR ROUPA"):game.shopConfirm?"CONFIRMAR COMPRA":balance<price?"SALDO INSUFICIENTE":"REVISAR COMPRA";
        // Review and confirmation occupy distinct positions to avoid accidental double purchases.
        shopControl(g,7,action,973,game.shopConfirm?559:515,321,43,true);
        if(game.shopConfirm)shopControl(g,16,"Cancelar",973,611,321,30,false);
        else Game.text(g,"Selecionar uma roupa permite experimentá-la.",973,619,14,false,Game.MUTED);
        if(!game.profile.message.isEmpty()){
            String msg=game.profile.message;
            if(msg.length()>65){int cut=msg.lastIndexOf(' ',65);Game.text(g,msg.substring(0,cut),400,686,15,true,Game.BLUE);Game.text(g,msg.substring(cut+1),400,708,15,true,Game.BLUE);}
            else Game.text(g,msg,400,686,15,true,Game.BLUE);
        }
        Game.text(g,"Ganhe moedas nas corridas: 1º 120  •  2º 80  •  3º 50  •  4º 30",400,740,16,false,Game.MUTED);
    }
    void connect(Graphics2D g){
        game.mast(g,"MULTIPLAYER   /   CONEXÃO");coins(g,1104,73);
        Game.text(g,"Uma pista. A mesma disputa.",44,142,46,true,Game.NAVY);
        Game.text(g,"Até três pessoas conectadas. O quarto corredor é um bot.",47,184,21,false,Game.MUTED);
        g.setColor(Game.CREAM);g.fillRoundRect(44,240,590,348,22,22);g.setColor(Game.WHITE);g.fillRoundRect(664,240,649,348,22,22);
        Game.text(g,"CRIAR PARTIDA",73,294,28,true,Game.NAVY);
        Game.text(g,"Este computador será o servidor e também jogará.",74,336,18,false,Game.MUTED);
        Game.text(g,"Os amigos entram usando o seu endereço de rede.",74,365,18,false,Game.MUTED);
        button(g,"CRIAR SALA  →","",75,486,527,64,true);
        Game.text(g,"ENTRAR EM PARTIDA",695,294,28,true,Game.NAVY);
        Game.text(g,"Endereço do servidor (IP:porta)",697,337,18,false,Game.MUTED);
        g.setColor(game.editingHost?Game.CREAM:new Color(240,241,230));g.fillRoundRect(696,357,584,58,10,10);
        Game.mono(g,game.hostText+(game.editingHost&&((int)(game.uiTime*2)%2==0)?"│":""),712,394,22,Game.NAVY);
        button(g,"ENTRAR  →","",696,486,584,64,false);
        game.hits.add(new Rectangle(696,357,584,58));
        button(g,"← Menu","",44,634,205,55,false);
        Game.text(g,"Na mesma rede: use o IP de quem criou a sala. No mesmo PC: 127.0.0.1:12345.",46,721,17,false,Game.MUTED);
        if(!game.networkMessage.isEmpty())Game.text(g,game.networkMessage,46,617,17,true,Game.BLUE);
    }
    void lobby(Graphics2D g){
        game.mast(g,"MULTIPLAYER   /   SALA");Net.Client net=game.net;
        Game.text(g,"Sala de corrida",43,132,46,true,Game.NAVY);
        Game.text(g,net==null?"Preparando conexão...":net.message,46,171,18,false,Game.MUTED);
        Game.text(g,game.networkAddress,46,207,20,true,Game.BLUE);
        Net.Lobby lobby=net==null?new Net.Lobby():net.lobby;
        for(int i=0;i<3;i++){
            int x=44+i*328;g.setColor(Game.WHITE);g.fillRoundRect(x,246,306,287,20,20);
            if(lobby.occupied[i]){
                runner(g,lobby.characters[i],lobby.outfits[i],x+153,409,165,true);
                ElectionTheme.name(g,lobby.characters[i],x+18,490,20,true,Game.NAVY);
                Game.text(g,i==0?"ANFITRIÃO":net!=null&&i==net.id?"VOCÊ":"CONECTADO",x+26,518,14,true,Game.BLUE);
            }else{Game.text(g,"Aguardando jogador",x+31,385,22,true,Game.MUTED);Game.text(g,"A vaga será um bot se começar com dois.",x+20,423,13,false,Game.MUTED);}
        }
        boolean[] used=new boolean[ElectionTheme.PEOPLE.length];
        for(int i=0;i<3;i++)if(lobby.occupied[i])used[lobby.characters[i]]=true;
        int bot=ElectionTheme.freeCharacter(used,true);
        runner(g,bot,0,1182,403,154,false);ElectionTheme.name(g,bot,1035,490,20,true,Game.NAVY);Game.text(g,"BOT",1150,518,14,true,Game.MUTED);
        boolean host=net!=null&&net.id==0;
        button(g,host?"INICIAR CORRIDA  →":"AGUARDANDO ANFITRIÃO","",971,641,341,57,host);
        for(int i=0;i<3;i++)button(g,(game.selection==i?"✓ ":"")+Track.NAMES[i],"",44+i*299,562,282,50,false);
        button(g,"SAIR DA SALA","",44,641,240,57,false);
        Game.text(g,host?lobby.count<2?"Aguarde pelo menos mais um jogador.":lobby.playing?"A corrida anterior ainda está terminando.":"Escolha a pista. Todos prontos? Inicie a corrida.":"O anfitrião escolhe a pista e inicia.",320,677,17,false,Game.MUTED);
    }
}
