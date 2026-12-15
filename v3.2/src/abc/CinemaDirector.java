package abc;

import java.awt.*;
import java.awt.geom.*;

/** Cinematic staging uses the same props/materials as the racing course.
 * Story beats select shots, travel inserts and locations, rather than stretching a concept sheet. */
final class CinemaDirector {
    static Color c(String s){return Game.color(s);}
    static void prop(Graphics2D g,int image,double x,double y,double size){StageScenery.sprite(g,image,x,y,size,size);}
    static void word(Graphics2D g,String s,int x,int y,int size,Color color){Game.text(g,s,x,y,size,true,color);}
    static void draw(Graphics2D original,Story story){
        Graphics2D g=(Graphics2D)original.create();g.clipRect(42,128,1276,374);
        int scene=story.scene,shot=story.shot,ch=scene==0?0:Math.min(14,scene-1),env=StoryData.ENV[ch];
        if(scene==1&&shot>=2||scene==2)env=1;
        if(scene==2&&shot==3||scene==3&&shot<2)env=2;
        if(scene==3&&shot==3)env=3;
        if(scene==9&&shot>=3)env=5;
        if(scene==12&&shot==3)env=1;
        if(scene==13&&shot>=1)env=0;
        if(scene==14)env=1;
        double time=story.g.uiTime;double drift=Math.sin(time*.20)*5;
        g.translate(drift,0);
        g.setPaint(new GradientPaint(0,128,c("A3CDCF"),0,370,c("EDF0D4")));g.fillRect(35,128,1295,374);
        boolean garden=env==5&&(scene==10&&shot>=2||scene==11&&shot==0);
        boolean tech=env==5&&(scene==11&&shot>=1||scene==12&&shot<2);
        if(env==0)street(g,ch==13,time);
        else if(env==1)palace(g,false,scene==12,time);
        else if(env==2)airport(g,time);
        else if(env==3)cabin(g,scene==5,time);
        else if(env==4)jungle(g,scene>=8,time);
        else if(env==5&&garden)garden(g,time);
        else if(env==5&&tech)exhibition(g,time);
        else palace(g,true,false,time);
        if(scene==3&&shot==2||scene==6||scene==12&&shot==2)plane(g,scene==6,time);
        if(scene==0&&shot==1||scene==5&&shot==1||scene==9&&shot==2)travel(g,scene==5);
        if(scene==1&&shot==1||scene==12&&shot==1||scene==13&&shot==2||scene==15&&shot==2)credential(g,scene);
        if(scene==2&&shot==2||scene==14&&shot==2||scene==15&&shot==0)trophy(g,story,scene==15);
        if(scene==4&&shot==0){prop(g,9,945,228,160);word(g,"PASTAS DO CIRCUITO",948,232,14,Game.NAVY);}
        if(scene==9&&shot==0)prop(g,21,960,190,200);
        if(scene==9&&shot==1)prop(g,23,1030+Math.sin(time*.2)*28,355,170);
        // Foreground light unifies the full-size approved figures with the environment.
        g.setPaint(new GradientPaint(0,430,new Color(243,240,227,0),0,502,new Color(243,240,227,160)));g.fillRect(42,430,1276,72);
        g.dispose();
    }
    static void pavedFloor(Graphics2D g,Color color){
        g.setColor(color);g.fillRect(40,350,1285,160);g.setColor(new Color(50,75,57,28));g.setStroke(new BasicStroke(1));
        for(int y=365;y<510;y+=27)g.drawLine(40,y,1325,y);
        for(int x=45;x<1330;x+=80)g.drawLine(x,350,x-75,510);
    }
    static void street(Graphics2D g,boolean night,double time){
        if(night){g.setPaint(new GradientPaint(0,128,c("465C77"),0,360,c("C3C79B")));g.fillRect(40,128,1290,280);}
        for(int i=0;i<7;i++){int x=55+i*190;prop(g,i%3==0?0:i%3==1?1:3,x,160,190);}
        pavedFloor(g,c("A8B1A7"));g.setColor(c("68797D"));g.fillRect(40,387,1285,80);
        g.setColor(c("E9D27F"));for(int x=60;x<1320;x+=110)g.fillRect(x,425,60,4);
        for(int x=65;x<1300;x+=340){prop(g,2,x,320,105);prop(g,5,x+225,214,150);}
        g.setColor(c("D7B24C"));Path2D banner=new Path2D.Double();banner.moveTo(180,156);banner.curveTo(600,203,930,203,1200,156);banner.lineTo(1198,183);banner.curveTo(850,222,450,214,180,183);banner.closePath();g.fill(banner);
        word(g,"GRANDE CIRCUITO DO PLANALTO",438,197,19,Game.NAVY);
        if(night){g.setColor(new Color(255,229,148,42));for(int x=65;x<1300;x+=340)g.fill(new Ellipse2D.Double(x+200,250,130,130));}
    }
    static void palace(Graphics2D g,boolean international,boolean rain,double time){
        Color wall=c("F8F5E8");g.setColor(c("D8DEC9"));g.fillRect(40,166,1290,270);
        g.setColor(wall);g.fillRoundRect(160,158,1040,235,18,18);g.setColor(c("7899A3"));g.fillRect(180,205,1000,145);
        g.setColor(c("E5E6D6"));g.fillRect(144,194,1073,16);g.fillRect(145,350,1070,17);
        if(international){
            g.setColor(wall);Path2D roof=new Path2D.Double();roof.moveTo(510,191);roof.lineTo(680,132);roof.lineTo(850,191);roof.closePath();g.fill(roof);
            for(int x=205;x<1180;x+=93){g.setColor(c("E0DFCF"));g.fillRoundRect(x,209,26,142,8,8);g.setColor(Color.WHITE);g.fillRect(x+3,212,9,136);}
        }else for(int x=200;x<1180;x+=133){prop(g,6,x,190,160);}
        pavedFloor(g,rain?c("A8BEBD"):c("E7DEC9"));
        prop(g,7,115,285,145);prop(g,7,1110,285,145);prop(g,international?9:7,890,250,125);
        word(g,international?"ENCONTRO INTERNACIONAL":"PALÁCIO DO PLANALTO",515,184,18,Game.NAVY);
        if(rain){g.setColor(new Color(239,251,250,110));for(int i=0;i<45;i++){int x=45+i*28,y=128+(int)((time*170+i*17)%200);g.drawLine(x,y,x-6,y+18);}}
    }
    static void airport(Graphics2D g,double time){
        g.setColor(c("D9E5E4"));g.fillRect(40,140,1290,240);g.setColor(c("A2C8D3"));g.fillRect(70,160,1220,130);
        for(int x=70;x<1300;x+=123){g.setColor(c("657F8C"));g.fillRect(x,156,7,140);}
        g.setColor(c("D4DED7"));g.fillRect(45,270,1280,80);pavedFloor(g,c("C9D4CF"));
        for(int i=0;i<4;i++){int x=140+i*280;g.setColor(Game.NAVY);g.fillRoundRect(x,169,180,42,10,10);word(g,"PORTÃO "+(i+1),x+27,198,19,Game.WHITE);prop(g,i%2==0?15:17,x+15,265,145);}
        prop(g,14,1040,340,100);prop(g,16,80,335,155);
    }
    static void cabin(Graphics2D g,boolean turbulence,double time){
        g.setColor(c("D6E1E3"));g.fillRoundRect(55,143,1250,350,110,110);g.setColor(c("A0C5D6"));
        for(int i=0;i<10;i++){int x=105+i*120;g.fillRoundRect(x,176,62,47,22,22);g.setColor(new Color(245,251,246,170));g.fillRoundRect(x+5,182,52,33,16,16);g.setColor(c("A0C5D6"));}
        g.setColor(c("718B9A"));g.fillRect(85,241,1190,8);g.setColor(c("BDC8C7"));g.fillRect(70,341,1220,152);
        for(int i=0;i<7;i++)prop(g,12,100+i*170,236,142);
        prop(g,13,1030+(turbulence?Math.sin(time*2)*12:0),308,138);prop(g,14,120,361,100);
        g.setColor(c("D7B966"));g.fillRect(70,458,1220,3);
        word(g,turbulence?"CABINE • SIGAM A EQUIPE":"A BORDO • SERVIÇO DO CIRCUITO",467,166,17,Game.NAVY);
    }
    static void jungle(Graphics2D g,boolean river,double time){
        g.setPaint(new GradientPaint(0,128,c("A5C7AB"),0,320,c("6F9D81")));g.fillRect(40,128,1290,370);
        for(int i=0;i<9;i++)prop(g,i%2==0?18:19,25+i*160,140,205);
        g.setColor(c("3D8F92"));g.fillRect(40,328,1290,170);
        g.setColor(new Color(206,236,211,125));for(int i=0;i<14;i++){int x=50+i*100,y=360+(i%3)*42;g.drawArc(x+(int)(Math.sin(time+i)*5),y,65,8,0,180);}
        if(river){prop(g,20,400,302,260);prop(g,23,780+Math.sin(time*.5)*15,335,185);prop(g,21,1050,220,190);}
        else {g.setColor(c("B9925D"));g.fillRect(40,385,1290,74);for(int x=55;x<1330;x+=27){g.setColor(c("7F603D"));g.drawLine(x,386,x,460);}prop(g,22,80,353,100);prop(g,19,1160,300,150);}
    }
    static void garden(Graphics2D g,double time){
        palace(g,true,false,time);g.setColor(c("9FB986"));g.fillRect(40,290,1290,205);pavedFloor(g,c("D7CCAC"));
        for(int x=75;x<1280;x+=210){prop(g,3,x,245,140);prop(g,4,x+65,325,95);}
        g.setColor(c("B6C7B5"));g.fillOval(596,310,175,58);g.setColor(c("6BA1AD"));g.fillOval(607,316,153,39);g.setColor(c("F3F2DA"));g.fillRect(673,282,14,55);g.fillOval(652,276,55,15);
    }
    static void exhibition(Graphics2D g,double time){
        g.setColor(c("D6E0DC"));g.fillRect(45,140,1280,350);pavedFloor(g,c("D9E5DF"));
        Color[] colors={c("4C9CB4"),c("A676B1"),c("D2AE5A")};for(int i=0;i<3;i++){int x=200+i*370;g.setColor(c("556D75"));g.fillRoundRect(x,174,200,195,22,22);g.setColor(colors[i]);g.fillRoundRect(x+12,184,176,175,18,18);g.setColor(c("C9D8D3"));g.fillRoundRect(x+24,196,152,151,12,12);word(g,new String[]{"A","B","C"}[i],x+79,281,62,colors[i]);prop(g,15,x+80,332,95);}
        word(g,"PAVILHÃO • ACESSOS EMPARELHADOS",430,160,20,Game.NAVY);
    }
    static void plane(Graphics2D g,boolean landed,double time){
        g.setPaint(new GradientPaint(0,128,landed?c("8BAF83"):c("8BB6CB"),0,410,c("D6E1C9")));g.fillRect(40,128,1290,260);
        if(landed){for(int i=0;i<7;i++)prop(g,19,30+i*190,140,180);g.setColor(c("788B82"));g.fillRect(40,324,1290,55);}
        Graphics2D p=(Graphics2D)g.create();p.translate(320,230+(landed?15:Math.sin(time)*5));
        p.setColor(c("486E80"));Path2D wing=new Path2D.Double();wing.moveTo(300,5);wing.lineTo(440,-65);wing.lineTo(480,-65);wing.lineTo(430,18);wing.closePath();p.fill(wing);
        p.setColor(c("F3F5EB"));p.fillRoundRect(0,0,780,82,82,82);p.setColor(c("2F7668"));p.fillRoundRect(35,48,640,11,11,11);
        p.setColor(c("486E80"));for(int i=0;i<15;i++)p.fillRoundRect(100+i*35,24,17,17,7,7);
        Path2D tail=new Path2D.Double();tail.moveTo(700,10);tail.lineTo(725,-54);tail.lineTo(761,-54);tail.lineTo(769,40);tail.closePath();p.setColor(c("387B58"));p.fill(tail);
        p.setColor(c("D3D9D5"));p.fillOval(330,59,90,33);p.fillOval(500,59,90,33);p.setColor(c("3D5863"));p.fillOval(335,65,14,20);p.fillOval(505,65,14,20);
        p.dispose();pavedFloor(g,landed?c("A6AD98"):c("C4D6D8"));
        if(landed)word(g,"PISTA DE APOIO • TODOS NO SOLO",440,167,22,Game.NAVY);
    }
    static void travel(Graphics2D g,boolean detour){
        g.setColor(new Color(248,245,225,245));g.fillRoundRect(340,178,690,153,18,18);
        g.setColor(c("D5AD55"));g.setStroke(new BasicStroke(4));g.drawLine(440,240,700,240);g.drawLine(700,240,940,240);
        for(int x:new int[]{440,700,940}){g.setColor(c("467B5D"));g.fillOval(x-10,230,20,20);}
        word(g,"BRASÍLIA",380,212,18,Game.NAVY);word(g,detour?"PISTA DE APOIO":"ENCONTRO",630,281,18,Game.NAVY);word(g,detour?"DESVIO":"PLANALTO",855,212,18,Game.NAVY);
        if(detour)prop(g,19,677,179,60);
    }
    static void credential(Graphics2D g,int scene){
        Graphics2D z=(Graphics2D)g.create();z.translate(1025,175);z.rotate(.08);z.setColor(c("F7EDD0"));z.fillRoundRect(0,0,210,205,15,15);z.setColor(c("D5B368"));z.setStroke(new BasicStroke(3));z.drawRoundRect(0,0,210,205,15,15);word(z,"CIRCUITO",25,32,21,Game.NAVY);
        int count=scene==1?1:scene<13?10:15;for(int i=0;i<15;i++){z.setColor(i<count?c("5D926D"):c("D7CCAC"));z.fillOval(25+(i%5)*35,52+(i/5)*39,23,23);}word(z,"CREDENCIAL",27,186,17,Game.NAVY);z.dispose();
    }
    static void trophy(Graphics2D g,Story story,boolean finalResult){
        prop(g,8,1005,160,218);if(finalResult){g.setColor(new Color(249,239,200,240));g.fillRoundRect(945,355,313,55,12,12);String name=ElectionTheme.shortName(story.winner);word(g,name+" • 1º lugar",967,388,22,Game.NAVY);}
    }
}
