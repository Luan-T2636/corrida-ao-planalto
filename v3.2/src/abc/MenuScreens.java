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
        game.mast(g,"VERSÃO 3.2   /   SÁTIRA");coins(g,1104,73);
        Game.mono(g,"CADA VIRADA MUDA A DISPUTA",61,105,16,Game.MUTED);
        Game.text(g,"CORRIDA AO",56,188,64,true,Game.NAVY);Game.text(g,"PLANALTO",55,264,82,true,Game.NAVY);
        Game.text(g,"Escolha seu candidato. Descubra o caminho.",61,312,22,false,Game.MUTED);
        Game.text(g,"Encontre a saída antes dos rivais. Cada virada conta.",61,343,19,false,Game.MUTED);
        button(g,"JOGAR SOLO","História com 15 capítulos ou Arcade livre",60,389,489,80,true);
        button(g,"MULTIPLAYER","Crie uma partida ou conecte-se aos amigos",60,485,489,80,false);
        button(g,"LOJA E PERSONAGENS","Comprar, equipar e experimentar os figurinos",60,581,489,80,false);
        g.setColor(new Color(215,221,192));g.fill(new Ellipse2D.Double(634,367,665,209));
        g.setColor(Game.LINE);g.setStroke(new BasicStroke(3));g.draw(new Ellipse2D.Double(654,400,625,159));
        runner(g,(game.candidate+1)%3,0,780,469,170,true);
        runner(g,(game.candidate+2)%3,0,1170,464,170,true);
        runner(g,game.candidate,game.profile.outfit(game.candidate),983,449,270,true);
        ElectionTheme.name(g,game.candidate,842,635,27,true,Game.NAVY);
        Game.text(g,Outfits.name(game.candidate,game.profile.outfit(game.candidate)),842,665,17,false,Game.MUTED);
        Game.text(g,"Falas e situações fictícias. Caricaturas criadas para uma sátira.",61,728,15,false,Game.MUTED);
    }
    void tracks(Graphics2D g){
        game.mast(g,"VERSÃO 3.2   /   15 PISTAS");coins(g,1104,64);
        Game.text(g,"Escolha a pista",42,115,40,true,Game.NAVY);
        for(int i=0;i<Track.COUNT;i++){
            int x=42+i%4*326,y=151+i/4*123;boolean active=game.selection==i;
            g.setColor(active?Game.ORANGE:Game.LINE);g.fillRoundRect(x,y,302,109,14,14);
            g.setColor(active?Game.CREAM:Game.WHITE);g.fillRoundRect(x+2,y+2,298,105,12,12);
            Game.mono(g,String.format(java.util.Locale.ROOT,"%02d",i+1),x+12,y+24,14,Game.MUTED);
            Game.text(g,Track.NAMES[i],x+46,y+24,17,true,Game.NAVY);
            Graphics2D mini=(Graphics2D)g.create();mini.clipRect(x+12,y+35,278,60);mini.translate(x+12,y+35);
            double scale=278./game.previews[i].width;mini.scale(scale,scale);Game.drawMap(mini,game.previews[i],-1,.11);
            if(game.previews[i].challenge!=null)game.previews[i].challenge.draw(mini,game.uiTime);mini.dispose();
            Game.text(g,i<3?"LABIRINTO ORIGINAL":"NOVA FASE • DISPONÍVEL",x+12,y+100,10,true,active?Game.NAVY:Game.MUTED);
            game.hits.add(new Rectangle(x,y,302,109));
        }
        button(g,"JOGAR  →","",1025,661,289,55,true);
        button(g,"← Menu","",43,661,185,55,false);button(g,"Trocar corredor","",246,661,270,55,false);
        game.hits.add(new Rectangle());
        Game.text(g,Game.DESC[game.selection],44,745,16,false,Game.MUTED);
    }
    void characters(Graphics2D g){
        game.mast(g,"ESCOLHA DO CORREDOR");Game.text(g,"Quem vai correr?",43,118,42,true,Game.NAVY);
        for(int i=0;i<ElectionTheme.PLAYABLE.length;i++){
            int who=ElectionTheme.PLAYABLE[i],x=44+(i%3)*435,y=154+(i/3)*155;boolean selected=who==game.profile.racingCharacter();
            g.setColor(selected?Game.CREAM:Game.WHITE);g.fillRoundRect(x,y,403,140,16,16);g.setColor(selected?Game.ORANGE:Game.LINE);g.setStroke(new BasicStroke(2));g.drawRoundRect(x,y,403,140,16,16);
            ReferenceArt.fit(g,ReferenceArt.sprite(who,game.profile.outfit(who)),x+12,y+6,110,128);
            ElectionTheme.name(g,who,x+132,y+47,18,true,Game.NAVY);Game.text(g,Outfits.name(who,game.profile.outfit(who)),x+132,y+78,16,false,Game.MUTED);Game.text(g,selected?"SELECIONADO":"ESCOLHER",x+132,y+111,14,true,Game.BLUE);
            game.hits.add(new Rectangle(x,y,403,140));
        }
        Game.text(g,"Alexandre apresenta a história com a toga preta. Os demais personagens disputam as corridas.",44,647,18,false,Game.MUTED);
        button(g,"VOLTAR","",44,684,230,50,true);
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
        button(g,"Trocar corredor","",960,634,353,55,false);
        Game.text(g,"Corredor: "+ElectionTheme.PEOPLE[game.profile.racingCharacter()],697,450,18,true,Game.NAVY);
        if(!game.networkMessage.isEmpty())Game.text(g,game.networkMessage,46,617,17,true,Game.BLUE);
    }
    void lobby(Graphics2D g){
        game.mast(g,"MULTIPLAYER   /   15 PISTAS");Net.Client net=game.net;
        Game.text(g,"Sala de corrida",43,110,40,true,Game.NAVY);
        Game.text(g,net==null?"Preparando conexão...":net.message,46,148,17,false,Game.MUTED);
        Game.text(g,game.networkAddress,46,180,17,true,Game.BLUE);
        Net.Lobby lobby=net==null?new Net.Lobby():net.lobby;
        boolean[] used=new boolean[ElectionTheme.PEOPLE.length];for(int i=0;i<3;i++)if(lobby.occupied[i])used[lobby.characters[i]]=true;
        for(int i=0;i<4;i++){
            int x=44+i*328;g.setColor(Game.WHITE);g.fillRoundRect(x,207,306,200,17,17);
            if(i==3||lobby.occupied[i]){int who=i==3?ElectionTheme.freeCharacter(used,true):lobby.characters[i];
                runner(g,who,i==3?0:lobby.outfits[i],x+75,330,132,false);
                ElectionTheme.name(g,who,x+146,272,16,true,Game.NAVY);
                Game.text(g,i==3?"BOT":i==lobby.hostId?"ANFITRIÃO":net!=null&&net.id==i?"VOCÊ":"CONECTADO",x+146,304,13,true,Game.BLUE);
            }else Game.text(g,"Aguardando jogador",x+24,306,22,true,Game.MUTED);
        }
        boolean host=net!=null&&net.isHost();
        button(g,host?"INICIAR CORRIDA  →":"AGUARDANDO ANFITRIÃO","",970,662,342,55,host);
        int picked=host?game.selection:lobby.level;
        for(int i=0;i<Track.COUNT;i++){
            button(g,(picked==i?"✓ ":"")+String.format(java.util.Locale.ROOT,"%02d ",i+1)+Track.NAMES[i],"",44+i%4*326,428+i/4*51,307,44,false);
        }
        button(g,"SAIR DA SALA","",44,662,240,55,false);
        Game.text(g,host?lobby.count<2?"Aguarde pelo menos mais um jogador.":"Selecione uma das 15 pistas e inicie.":"O anfitrião escolhe a pista e inicia.",320,696,17,false,Game.MUTED);
    }
}
