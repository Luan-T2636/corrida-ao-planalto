package abc;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import static abc.Track.*;

/** Offline desktop game. The drawing and collision model share the same cells. */
public final class Game extends JPanel {
    static final int W=1360,H=760;
    static final Color PAPER=color("F3F0E3"),NAVY=color("173E36"),ORANGE=color("D6A33E"),MUTED=color("637361"),
        LINE=color("D1D4C3"),WHITE=Color.WHITE,CREAM=color("F8E7B7"),BLUE=color("287B66");
    static final String[] DESC={"O núcleo abre caminhos. O chão pode surpreender.","Observe as aberturas e escape antes do fundo da esteira.","Escolha o encaixe: use E sobre uma placa para antecipar a troca.",
        "Espere a ponte ou procure outra passagem.","Leia o ritmo das paredes e use os abrigos.","Controle a direção contra o vento e use os muros.","Bombas ocultas: memorizar a rota e abrir atalhos para todos.",
        "Aprenda os pares A, B e C para ganhar caminho.","Evite as patrulhas. Capturado ou caiu: volta à largada.","Embarque na plataforma. Solte a direção até a estação.","Antecipe a curva. Solte a direção para reduzir a velocidade.",
        "Observe a barra e escolha o momento de cruzar.","Três caminhos combinam desafios que você já aprendeu.","Espere as bagagens móveis cruzarem.","O último é eliminado quando a contagem termina."};
    enum Page { STORY_MENU, CINEMA, HOME, MENU, WARDROBE, CHARACTERS, CONNECT, LOBBY, RACE, PAUSE, RESULT, FINAL }
    Page page=Page.HOME,rosterReturn=Page.STORY_MENU;
    final ElectionTheme theme=new ElectionTheme();
    final Banter banter=new Banter();
    final Profile profile=new Profile();
    final RunnerArt runnerArt=new RunnerArt();
    final Music music=new Music();
    final RunnerArt.Pose[] poses={new RunnerArt.Pose(),new RunnerArt.Pose(),new RunnerArt.Pose(),new RunnerArt.Pose()};
    final MenuScreens screens=new MenuScreens(this);
    final Story story=new Story(this);
    final int[] outfits=new int[4];
    int shopOutfit; boolean previewRun,shopConfirm,shopOwnedOnly; double shopFlash;
    int viewer,reward,connectionAttempt;
    double uiTime;
    boolean editingHost,selectHost,swapPending;
    String hostText="127.0.0.1:12345",networkMessage="",networkAddress="",matchId="";
    volatile Net.Client net;
    volatile Net.Server hosted;
    final BufferedImage rocket=image("foguete");
    final long[] seeds=new long[Track.COUNT];final int[] places=new int[Track.COUNT];final double[] times=new double[Track.COUNT];
    final LinkedHashSet<Integer> held=new LinkedHashSet<>();
    Race race;
    int selection,candidate,hover=-1;boolean pulse;
    long last;
    final java.util.List<Rectangle> hits=new ArrayList<>();
    static Color color(String s){return Color.decode("#"+s);}
    static BufferedImage image(String s){
        String name="arcade/"+s+".png";
        URL packed=Game.class.getResource("/"+name);
        try{
            if(packed!=null)return ImageIO.read(packed);
            for(String root:new String[]{"resources","Labirinto-ABC-Solo/resources"}){
                File file=new File(root,name);
                if(file.isFile())return ImageIO.read(file);
            }
            throw new IOException("Imagem ausente: "+name);
        }catch(IOException e){throw new IllegalStateException("Falha ao carregar "+name,e);}
    }
    Game(){
        setPreferredSize(new Dimension(W,H));setFocusable(true);setBackground(PAPER);
        candidate=profile.racingCharacter();newCup();
        addKeyListener(new KeyAdapter(){
            public void keyReleased(KeyEvent e){held.remove(e.getKeyCode());}
            public void keyTyped(KeyEvent e){
                char ch=e.getKeyChar();
                if(page==Page.CONNECT&&editingHost&&ch>=32&&ch<127&&!e.isControlDown()&&hostText.length()<80){
                    if(selectHost){hostText="";selectHost=false;}hostText+=ch;
                }
            }
            public void keyPressed(KeyEvent e){
                int k=e.getKeyCode();
                if(page==Page.CINEMA){story.key(k);return;}
                if(page==Page.STORY_MENU){if(k==KeyEvent.VK_ESCAPE)menu();else if(k==KeyEvent.VK_ENTER)story.resume();return;}
                if(page==Page.CONNECT&&editingHost){
                    if(k==KeyEvent.VK_A&&e.isControlDown()){selectHost=true;return;}
                    if(k==KeyEvent.VK_BACK_SPACE){hostText=selectHost?"":hostText.isEmpty()?"":hostText.substring(0,hostText.length()-1);selectHost=false;return;}
                    if(k==KeyEvent.VK_ENTER){connect(false);return;}
                }
                if(!held.add(k))return;
                if(page==Page.RACE){
                    if(k==KeyEvent.VK_SPACE)pulse=true;
                    if(k==KeyEvent.VK_E){if(net!=null)swapPending=true;else race.requestSwap(0);}
                    if(k==KeyEvent.VK_B)banter.toggle();
                    if(k==KeyEvent.VK_M)music.toggle();
                    if(k==KeyEvent.VK_R&&net==null){if(story.active)story.startChapter();else start(race.map.level);}
                    if(k==KeyEvent.VK_ESCAPE||k==KeyEvent.VK_P)change(Page.PAUSE);
                }else if(page==Page.HOME){if(k==KeyEvent.VK_ENTER)change(Page.MENU);}
                else if(page==Page.MENU){
                    if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_9)selection=k-KeyEvent.VK_1;
                    else if(k==KeyEvent.VK_RIGHT)selection=(selection+1)%Track.COUNT;
                    else if(k==KeyEvent.VK_LEFT)selection=(selection+Track.COUNT-1)%Track.COUNT;
                    else if(k==KeyEvent.VK_DOWN)selection=(selection+4)%Track.COUNT;
                    else if(k==KeyEvent.VK_UP)selection=(selection+Track.COUNT-4)%Track.COUNT;
                    else if(k==KeyEvent.VK_ENTER)start(selection);
                    else if(k==KeyEvent.VK_ESCAPE)menu();
                }else if(page==Page.PAUSE&&(k==KeyEvent.VK_ENTER||k==KeyEvent.VK_ESCAPE||k==KeyEvent.VK_P))change(Page.RACE);
                else if(page==Page.RESULT&&k==KeyEvent.VK_ENTER)act(0);
                else if(page==Page.CHARACTERS&&k==KeyEvent.VK_ESCAPE)change(rosterReturn);
                else if(k==KeyEvent.VK_ESCAPE)menu();
            }
        });
        MouseAdapter mouse=new MouseAdapter(){
            public void mouseMoved(MouseEvent e){hover=hit(e);setCursor(Cursor.getPredefinedCursor(hover<0?Cursor.DEFAULT_CURSOR:Cursor.HAND_CURSOR));}
            public void mousePressed(MouseEvent e){requestFocusInWindow();int id=hit(e);if(id>=0)act(id);}
        };addMouseListener(mouse);addMouseMotionListener(mouse);
        addFocusListener(new FocusAdapter(){public void focusLost(FocusEvent e){held.clear();if(page==Page.RACE&&net==null)change(Page.PAUSE);}});
    }
    void newCup(){Random random=new Random();for(int i=0;i<Track.COUNT;i++){seeds[i]=random.nextLong();previews[i]=Track.playable(i,seeds[i]);}Arrays.fill(places,0);Arrays.fill(times,0);}
    void change(Page p){page=p;pulse=false;swapPending=false;held.clear();hits.clear();hover=-1;if(p!=Page.RACE)banter.pause();}
    void start(int level){
        disconnect();selection=level;viewer=0;candidate=profile.racingCharacter();
        race=new Race(level,seeds[level],candidate);Arrays.fill(outfits,0);outfits[0]=profile.outfit(candidate);
        matchId=UUID.randomUUID().toString();reward=0;resetPoses();change(Page.RACE);banter.reset(race,viewer);
    }
    private void resetPoses(){for(int i=0;i<4;i++)poses[i]=new RunnerArt.Pose();}
    void menu(){story.active=false;disconnect();candidate=profile.racingCharacter();change(Page.HOME);}
    void disconnect(){connectionAttempt++;Net.Client c=net;net=null;if(c!=null)c.close();Net.Server server=hosted;hosted=null;if(server!=null)server.close();}
    void connect(boolean create){
        disconnect();final int attempt=connectionAttempt;final String address=hostText.trim();
        final int who=profile.racingCharacter(),outfit=profile.outfit(who);networkMessage="";editingHost=false;change(Page.LOBBY);
        Thread thread=new Thread(()->{
            Net.Server server=null;Net.Client client=null;
            try{
                int port=Net.PORT;String host=address;int colon=address.lastIndexOf(':');
                if(colon>=0){host=address.substring(0,colon);port=Integer.parseInt(address.substring(colon+1));}
                if(port<1||port>65535||host.isEmpty())throw new IllegalArgumentException("Informe um endereço válido.");
                if(create){server=new Net.Server(port);host="127.0.0.1";}
                client=new Net.Client(host,port,who,outfit);
                String label=create?"Servidor: "+localAddress()+":"+port:"Servidor: "+host+":"+port;
                final Net.Server readyServer=server;final Net.Client readyClient=client;
                SwingUtilities.invokeLater(()->{if(connectionAttempt!=attempt){readyClient.close();if(readyServer!=null)readyServer.close();return;}
                    hosted=readyServer;net=readyClient;networkAddress=label;});
            }catch(Exception e){if(client!=null)client.close();if(server!=null)server.close();final String error=e.getMessage();
                SwingUtilities.invokeLater(()->{if(connectionAttempt==attempt){networkMessage="Não foi possível conectar: "+error;change(Page.CONNECT);}});
            }
        },"Preparar-sala");thread.setDaemon(true);thread.start();
    }
    private static String localAddress(){
        try{Enumeration<java.net.NetworkInterface> all=java.net.NetworkInterface.getNetworkInterfaces();
            while(all.hasMoreElements()){java.net.NetworkInterface n=all.nextElement();if(!n.isUp()||n.isLoopback())continue;
                Enumeration<java.net.InetAddress> addresses=n.getInetAddresses();while(addresses.hasMoreElements()){java.net.InetAddress a=addresses.nextElement();if(a instanceof java.net.Inet4Address&&!a.isLoopbackAddress())return a.getHostAddress();}}
        }catch(Exception ignored){}return "127.0.0.1";
    }
    void act(int id){
        switch(page){
            case STORY_MENU:story.menuAction(id);break;
            case CINEMA:story.action(id);break;
            case HOME: if(id==0){story.active=false;change(Page.STORY_MENU);}else if(id==1)change(Page.CONNECT);else if(id==2){candidate=profile.racingCharacter();shopOutfit=profile.outfit(candidate);change(Page.WARDROBE);}break;
            case MENU: if(id>=0&&id<Track.COUNT)selection=id;else if(id==Track.COUNT)start(selection);else if(id==Track.COUNT+1)menu();else if(id==Track.COUNT+2){rosterReturn=Page.MENU;change(Page.CHARACTERS);}else if(id==Track.COUNT+3){rosterReturn=Page.MENU;change(Page.CHARACTERS);}break;
            case WARDROBE:
                if(id>=100&&id<110){int who=id-100;if(profile.choose(who)){candidate=who;shopOutfit=profile.outfit(who);shopConfirm=false;previewRun=false;}}
                else if(id>=20&&id<26&&Outfits.valid(candidate,id-20)){
                    if(!shopOwnedOnly||profile.owns(candidate,id-20)){shopOutfit=id-20;shopConfirm=false;previewRun=false;profile.message="";}
                }
                else if(id==7){
                    int price=Outfits.price(candidate,shopOutfit);
                    if(profile.owns(candidate,shopOutfit)){profile.purchaseOrEquip(candidate,shopOutfit);shopConfirm=false;}
                    else if(profile.coins()<price){shopConfirm=false;profile.message="Faltam "+(price-profile.coins())+" moedas para esta roupa.";}
                    else if(!shopConfirm){shopConfirm=true;profile.message="";}
                    else{shopConfirm=false;if(profile.purchase(candidate,shopOutfit))shopFlash=1.1;}
                }
                else if(id==8)previewRun=!previewRun;
                else if(id==9)menu();
                else if(id==14){shopOwnedOnly=false;shopConfirm=false;}
                else if(id==15){shopOwnedOnly=true;shopConfirm=false;shopOutfit=profile.outfit(candidate);profile.message="";}
                else if(id==16){shopConfirm=false;profile.message="Compra cancelada. Seu saldo foi mantido.";}
                else if(id==17)change(Page.STORY_MENU);
                else if(id==18||id==19){int who=(candidate+(id==19?1:9))%10;if(profile.choose(who)){candidate=who;shopOutfit=profile.outfit(who);shopConfirm=false;previewRun=false;}}
                break;
            case CHARACTERS:
                if(id>=0&&id<ElectionTheme.PLAYABLE.length){
                    int who=ElectionTheme.PLAYABLE[id];
                    if(profile.choose(who)){candidate=who;change(rosterReturn);}
                }else if(id==ElectionTheme.PLAYABLE.length)change(rosterReturn);
                break;
            case CONNECT: if(id==0)connect(true);else if(id==1)connect(false);else if(id==2){editingHost=true;selectHost=true;}else if(id==3)menu();else if(id==4){rosterReturn=Page.CONNECT;change(Page.CHARACTERS);}break;
            case LOBBY: if(id==0&&net!=null&&net.isHost())net.start(selection);else if(id>=1&&id<=Track.COUNT&&net!=null&&net.isHost())selection=id-1;else if(id==Track.COUNT+1)menu();break;
            case RACE: change(Page.PAUSE);break;
            case PAUSE: if(story.active&&id==1){story.startChapter();break;}if(id==0)change(Page.RACE);else if(net!=null)menu();else if(id==1)start(race.map.level);else menu();break;
            case RESULT:
                if(net==null&&id==0&&(race.racers[viewer].eliminated||race.elimination!=null&&race.racers[viewer].finish<0)){if(story.active)story.startChapter();else start(race.map.level);break;}
                if(story.active){if(id==0)story.complete();else if(id==1)story.startChapter();else menu();break;}
                if(net!=null){if(id==0)change(Page.LOBBY);else menu();}
                else if(id==1)start(race.map.level);else if(id==2)menu();else if(race.map.level<Track.COUNT-1)start(race.map.level+1);else change(Page.FINAL);break;
            case FINAL: newCup();menu();break;
        }
    }
    int hit(MouseEvent e){
        double s=scale();int x=(int)((e.getX()-(getWidth()-W*s)/2)/s),y=(int)((e.getY()-(getHeight()-H*s)/2)/s);
        for(int i=0;i<hits.size();i++)if(hits.get(i).contains(x,y))return i;return -1;
    }
    double scale(){return Math.min(getWidth()/(double)W,getHeight()/(double)H);}
    int direction(){
        int d=-1;for(int k:held){switch(k){
            case KeyEvent.VK_D: case KeyEvent.VK_RIGHT: d=0; break;case KeyEvent.VK_S: case KeyEvent.VK_DOWN: d=1; break;
            case KeyEvent.VK_A: case KeyEvent.VK_LEFT: d=2; break;case KeyEvent.VK_W: case KeyEvent.VK_UP: d=3; break;
        }}return d;
    }
    void advance(double dt){
        uiTime+=dt;
        if(page==Page.CINEMA)story.advance(dt);
        Net.Client client=net;
        if(client!=null){
            client.pump();
            if(client.race!=null&&client.race!=race){race=client.race;viewer=client.id;selection=race.map.level;matchId=client.match;reward=0;
                System.arraycopy(client.outfits,0,outfits,0,4);resetPoses();change(Page.RACE);banter.reset(race,viewer);}
            if(client.failed&&page!=Page.RESULT){networkMessage=client.message;disconnect();change(Page.CONNECT);return;}
            client.input(page==Page.RACE?direction():-1,page==Page.RACE&&pulse,page==Page.RACE&&swapPending);pulse=false;swapPending=false;
        }
        if(page==Page.RACE){
            if(client==null){int dir=direction();double left=dt;while(left>0){double part=Math.min(left,.01);race.tick(part,dir,pulse);pulse=false;left-=part;}}
            banter.update(race);
            Race.Pilot me=race.racers[viewer];
            if(me.finish>=0||me.eliminated||race.done){int lv=race.map.level;places[lv]=me.place;times[lv]=me.finish>=0?me.finish:race.time;
                reward=me.finish>=0?profile.award(matchId,me.place):0;change(Page.RESULT);}
        }
        if(race!=null)for(int i=0;i<4;i++)poses[i].update(race,race.racers[i],dt);
        music.update(page==Page.RACE?race:null);
    }
    void loop(){
        last=System.nanoTime();new javax.swing.Timer(16,e->{long now=System.nanoTime();double dt=Math.min(.08,(now-last)/1e9);last=now;advance(dt);repaint();}).start();
    }
    static void text(Graphics2D g,String s,double x,double y,int size,boolean bold,Color c){
        g.setColor(c);g.setFont(new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size));g.drawString(s,(float)x,(float)y);
    }
    static void mono(Graphics2D g,String s,int x,int y,int size,Color c){
        g.setColor(c);g.setFont(new Font("Monospaced",Font.BOLD,size));g.drawString(s,x,y);
    }
    static void fill(Graphics2D g,Color c,int x,int y,int w,int h){g.setColor(c);g.fillRect(x,y,w,h);}
    static void line(Graphics2D g,Color c,int x,int y,int a,int b,int thickness){
        g.setColor(c);g.setStroke(new BasicStroke(thickness,BasicStroke.CAP_SQUARE,BasicStroke.JOIN_MITER));g.drawLine(x,y,a,b);
    }
    void button(Graphics2D g,String s,int x,int y,int w,boolean main){
        int id=hits.size();hits.add(new Rectangle(x,y,w,42));fill(g,hover==id?BLUE:main?NAVY:WHITE,x,y,w,42);
        text(g,s,x+16,y+27,15,true,main||hover==id?WHITE:NAVY);
    }
    protected void paintComponent(Graphics graphics){
        super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();double s=scale();
        g.translate((getWidth()-s*W)/2,(getHeight()-s*H)/2);g.scale(s,s);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        hits.clear();fill(g,PAPER,0,0,W,H);
        if(page==Page.STORY_MENU)story.drawMenu(g);
        else if(page==Page.CINEMA)story.draw(g);
        else if(page==Page.HOME)screens.home(g);
        else if(page==Page.MENU)screens.tracks(g);
        else if(page==Page.WARDROBE)new PhotoWardrobe(this).draw(g);
        else if(page==Page.CHARACTERS)screens.characters(g);
        else if(page==Page.CONNECT)screens.connect(g);
        else if(page==Page.LOBBY)screens.lobby(g);
        else if(page==Page.FINAL)finalPage(g);
        else{board(g);if(page==Page.RESULT||page==Page.PAUSE)overlay(g);}
        g.dispose();
    }
    void mast(Graphics2D g,String right){
        fill(g,NAVY,0,0,W,48);fill(g,ORANGE,40,15,17,17);mono(g,"CORRIDA AO PLANALTO",70,31,17,WHITE);
        mono(g,right,985,31,14,WHITE);
    }
    final Track[] previews=new Track[Track.COUNT];
    void controls(Graphics2D g){
        text(g,"WASD / Setas   mover",42,686,18,true,NAVY);text(g,"Espaço   sabotar rival próximo",330,686,18,true,NAVY);
        text(g,"Esc / P   pausar",755,686,18,true,NAVY);
        text(g,"B   ligar / desligar falas",1000,686,18,true,NAVY);
    }
    static void transform(Graphics2D g,Track t,Room r,double a){
        if(a<0||r.label.isEmpty())return;
        double f=a*a*(3-2*a);
        if(t.level==0){g.rotate(f*Math.PI/2,r.x+r.w*.5,r.y+r.h*.5);}
        else{
            int shift=t.offset(r,t.phase+1)-t.offset(r,t.phase);
            g.translate(0,f*shift);

        }
    }
    static void drawMap(Graphics2D g,Track t,double a,double thick){
        if(t.environment>=0){StoryEnvironment.map(g,t,a);return;}
        if(t.challenge!=null){StageRules.base(g,t);return;}
        if(t.level==1){
            Graphics2D belt=(Graphics2D)g.create();
            belt.clip(new Rectangle2D.Double(0,0,t.width,t.height));
            ElectionTheme.floor(belt,0,0,t.width,t.height,false);
            for(Room r:t.rooms)if(!r.label.isEmpty()){
                ElectionTheme.floor(belt,r.x,0,r.w,r.h,true);
                for(double y=t.slide%2;y<r.h;y+=2){
                    belt.setColor(ORANGE);belt.setStroke(new BasicStroke(.035f));
                    belt.draw(new Line2D.Double(r.x+.15,y,r.x+.3,y+.15));
                    belt.draw(new Line2D.Double(r.x+.3,y+.15,r.x+.45,y));
                }
                belt.setColor(color("DF5363"));belt.setStroke(new BasicStroke(.045f));
                belt.draw(new Line2D.Double(r.x+.05,t.height-.1,r.x+r.w-.05,t.height-.1));
            }
            for(Rectangle2D.Double wall:t.walls()){
                belt.setColor(ElectionTheme.HEDGE);
                for(Room r:t.rooms)if(!r.label.isEmpty()&&wall.getCenterX()>=r.x&&wall.getCenterX()<=r.x+r.w)belt.setColor(ElectionTheme.GOLD);
                belt.fill(wall);
            }
            belt.dispose();return;
        }
        fill(g,LINE,0,0,t.width,t.height);
        for(Room r:t.rooms){
            Graphics2D z=(Graphics2D)g.create();transform(z,t,r,a);
            int y=r.y+t.offset(r,t.phase);
            ElectionTheme.floor(z,r.x,y,r.w,r.h,!r.label.isEmpty());
            for(Cell[] row:r.tile)for(Cell c:row){
                int x=c.x,b=c.y;
                boolean moving=!r.label.isEmpty();
                if(c.next[0]==null)ElectionTheme.wall(z,moving,x+1,b,x+1,b+1,thick);
                if(c.next[1]==null)ElectionTheme.wall(z,moving,x,b+1,x+1,b+1,thick);
                if(c.next[2]==null)ElectionTheme.wall(z,moving,x,b,x,b+1,thick);
                if(c.next[3]==null)ElectionTheme.wall(z,moving,x,b,x+1,b,thick);
            }
            if(!r.label.isEmpty()){
                z.setColor(ORANGE);z.setStroke(new BasicStroke(.035f));z.draw(new Rectangle2D.Double(r.x+.025,y+.025,r.w-.05,r.h-.05));
            }
            z.dispose();
        }
    }
    static String clock(double t){int n=(int)t;return String.format(Locale.ROOT,"%d:%02d",n/60,n%60);}
    void board(Graphics2D g){
        Track t=race.map;int lv=t.level;mast(g,net==null?(story.active?"HISTÓRIA  /  FORA DA AGENDA":"ARCADE  /  VOCÊ + 3 BOTS"):"MULTIPLAYER   /   CONECTADO");
        boolean scenic=t.staticVariant();
        mono(g,String.format(Locale.ROOT,story.active?"CAPÍTULO %02d / %02d":"PISTA  %02d / %02d",story.active?story.chapter+1:lv+1,Track.COUNT),40,scenic?70:85,scenic?11:16,MUTED);
        text(g,scenic?NAMES[lv]:story.active?StoryData.TITLES[story.chapter]:ElectionTheme.STAGES[lv],39,scenic?99:134,scenic?28:36,true,NAVY);if(!scenic)text(g,story.active?StoryData.GOALS[story.chapter]:NAMES[lv]+" • "+DESC[lv],42,166,15,false,MUTED);
        String motion=scenic?(race.security!=null?HouseScene.status(race,viewer):ModernScenes.status(race)):t.challenge!=null?StageScenery.motion(t):lv==1?"Esteiras em movimento":race.animation>=0?Track.ACTION[lv]:String.format(Locale.ROOT,"Mudança em %.1f s",Math.max(0,race.untilShift));
        if(!scenic){if(!story.active)mono(g,"ARC",844,112,18,NAVY);else mono(g,"C"+String.format(Locale.ROOT,"%02d",story.chapter+1),844,112,22,NAVY);}
        fill(g,race.security!=null&&race.security.chasing(viewer)>0?color("E6B45D"):race.elimination!=null&&race.elimination.warning(race)?color("D9A253"):race.untilShift<=1.7?ORANGE:CREAM,scenic?830:916,scenic?59:79,scenic?324:238,49);text(g,motion,scenic?842:927,scenic?89:110,scenic?16:18,true,NAVY);
        button(g,net==null?"Pausar  Ⅱ":"Opções",1172,scenic?63:83,144,true);
        if(race.security!=null)text(g,"Ciclos de 2 s • "+race.security.captures+" capturas",842,104,10,false,NAVY);
        if(net!=null){
            double first=Double.POSITIVE_INFINITY;for(Race.Pilot p:race.racers)if(p.finish>=0)first=Math.min(first,p.finish);
            if(first<Double.POSITIVE_INFINITY)text(g,"Chegada encerra em "+(int)Math.ceil(Math.max(0,45-(race.time-first)))+" s",978,165,16,true,BLUE);
        }
        double k=Math.min(48,430.0/(t.height+.8)),viewWidth=1248/k;
        // Fit both edges with margin. Movement changes horizontal framing only.
        double camera=Math.max(0,Math.min(t.width+3.8-viewWidth,race.screenX(race.racers[viewer])-viewWidth*.42));
        double top=scenic?115:191;
        double ox=56-camera*k,oy=scenic?top+100:191+(430-t.height*k)/2;
        // HUD remains fixed; only the track scrolls.
        Shape oldClip=g.getClip();g.clip(new Rectangle2D.Double(56,top,1248,scenic?512:430));
        if(scenic)ModernScenes.backdrop(g,t,56,115,1248,100,camera,race.time);
        Graphics2D field=(Graphics2D)g.create();field.translate(ox,oy);field.scale(k,k);
        field.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if(!scenic)StageScenery.ground(field,t,race.time);
        drawMap(field,t,race.animation,.077);
        if(t.challenge!=null)t.challenge.draw(field,race.time);
        StageScenery.finish(field,t);
        Cell goal=t.goal;
        for(int i=0;i<2;i++)for(int j=0;j<t.height*4;j++){
            field.setColor((i+j)%2==0?NAVY:WHITE);field.fill(new Rectangle2D.Double(goal.x+.69+i*.125,j*.25,.126,.251));
        }
        for(Trap trap:t.traps){if(race.security!=null)HouseScene.hole(field,trap);else drawTrap(field,trap);}
        if(race.security!=null)HouseScene.vision(field,race);
        for(Cell pad:t.switches){
            field.setColor(race.canSwap(race.racers[viewer])?ORANGE:color("D9AE28"));
            field.fill(new RoundRectangle2D.Double(pad.x+.15,pad.y+.15,.7,.7,.12,.12));
            field.setColor(NAVY);field.setStroke(new BasicStroke(.04f));
            field.draw(new RoundRectangle2D.Double(pad.x+.15,pad.y+.15,.7,.7,.12,.12));
            StageScenery.console(field,pad.x,pad.y,race.canSwap(race.racers[viewer]));
            text(field,"E",pad.x+.33,pad.y+.89,1,true,NAVY);
        }
        for(int i=0;i<t.sensors.size();i++){
            Sensor sensor=t.sensors.get(i);Room area=sensor.room;
            boolean saved=race.racers[viewer].checkpointIndex>=i;
            StageScenery.checkpoint(field,t,sensor,saved);
        }
        if(race.itemCooldown<=0&&t.mines==null&&race.security==null)item(field,rocket,t.rocket,.83);
        ModernScenes.props(field,race);
        for(int i:new int[]{3,2,1,0}){
            Race.Pilot p=race.racers[i];if(p.eliminated||p.finish>=0&&i!=viewer)continue;
            Graphics2D z=(Graphics2D)field.create();transform(z,t,p.cell.room,race.animation);
            z.translate(p.x(),p.y());
            if(lv==0&&race.animation>=0&&!p.cell.room.label.isEmpty()){
                double a=race.animation;z.rotate(-a*a*(3-2*a)*Math.PI/2);
            }
            if(i==viewer){z.setColor(new Color(255,250,214,210));z.setStroke(new BasicStroke(.035f));z.draw(new Ellipse2D.Double(-.29,.29,.58,.17));}
            if(p.immunity>0&&((int)(race.time*18)%2==0))z.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,.28f));
            if(race.elimination!=null&&race.elimination.warning(race)&&race.elimination.last(race)==i){z.setColor(new Color(203,63,42));z.setStroke(new BasicStroke(.055f));z.draw(new Ellipse2D.Double(-.31,.29,.62,.18));}
            runnerArt.draw(z,race.characters[i],outfits[i],poses[i],race.time,p.boost,p.slow,p.returnFlash);
            z.dispose();
        }
        if(race.security!=null){HouseScene.actors(field,race);Race.Pilot local=race.racers[viewer];StageScenery.label(field,"VOCÊ",local.x()-.25,local.y()-.86,.18,ORANGE);}
        ModernScenes.effects(field,race);
        field.dispose();g.setClip(oldClip);
        if(!scenic&&camera<.1)mono(g,"LARGADA",56,184,13,MUTED);
        if(!scenic&&camera+viewWidth>=t.width-.1)mono(g,"CHEGADA",1240,184,13,MUTED);
        for(int i=0;i<race.racers.length;i++){
            if(i==viewer)continue;
            Race.Pilot p=race.racers[i];
            if(p.finish>=0||p.eliminated)continue;
            double screenX=ox+race.screenX(p)*k,screenY=oy+race.screenY(p)*k;
            if(screenX>=68&&screenX<=1292&&screenY>=202&&screenY<=609)continue;
            boolean ahead=screenX>1292;int x=ahead?1246:60,y=207+i*45;
            Color c=ElectionTheme.ACCENTS[race.characters[i]];
            g.setColor(c);g.fillRoundRect(x,y,48,38,8,8);
            String arrow=screenX<68?"←":ahead?"→":screenY<202?"↑":"↓";
            theme.person(g,race.characters[i],x+1,y+1,28,34);text(g,arrow,x+30,y+25,16,true,WHITE);
        }
        if(race.countdown>0){
            fill(g,NAVY,503,357,354,78);text(g,"Largada em "+(int)Math.ceil(race.countdown),548,409,36,true,WHITE);
        }
        line(g,LINE,42,636,1317,636,1);
        Race.Pilot[] ranking=race.standings();
        for(int rank=0;rank<ranking.length;rank++){
            int i=ranking[rank].id,x=40+rank*215;
            boolean risk=race.elimination!=null&&race.elimination.warning(race)&&race.elimination.last(race)==i;
            if(i==viewer||risk)fill(g,risk?color("F2C6A6"):CREAM,x-4,642,211,48);
            theme.person(g,race.characters[i],x,644,39,39);
            text(g,(ranking[rank].eliminated?"FORA":risk?"EM RISCO":(rank+1)+"º")+(i==viewer?" ★":""),x+43,655,11,true,NAVY);
            ElectionTheme.name(g,race.characters[i],x+43,678,12,true,NAVY);
        }
        mono(g,clock(race.time),928,672,18,NAVY);
        text(g,race.racers[viewer].cooldown>0?"Sabotagem em recarga":"Espaço • sabotagem pronta",1050,672,15,true,BLUE);
        if(banter.visible(race))dialogue(g);
        else text(g,t.staticVariant()?ModernScenes.help(race)+"  •  WASD mover  •  Espaço sabotar  •  M música  •  P pausa":t.challenge!=null?t.challenge.status(race)+"  •  WASD mover  •  Espaço sabotar  •  E alavanca  •  P pausa":StageScenery.help(t),43,727,15,false,MUTED);
    }
    void dialogue(Graphics2D g){
        Color accent=ElectionTheme.ACCENTS[banter.speaker];
        g.setColor(WHITE);g.fillRoundRect(42,697,1274,55,12,12);
        fill(g,accent,42,705,4,38);theme.person(g,banter.speaker,49,696,54,54);
        ElectionTheme.name(g,banter.speaker,112,715,11,true,accent);
        text(g,banter.line,112,739,18,true,NAVY);
    }
    static void drawTrap(Graphics2D g,Trap trap){
        if(!trap.revealed&&!trap.hint)return;
        double x=trap.cell.x,y=trap.cell.y;
        if(trap.kind==Trap.Kind.WALL_SPIKES){
            Graphics2D z=(Graphics2D)g.create();z.translate(x+.5,y+.5);z.rotate(trap.side*Math.PI/2);
            z.setColor(color("68756C"));z.fill(new Rectangle2D.Double(.43,-.39,.12,.78));
            for(int i=0;i<3;i++){
                double b=-.36+i*.25;
                Path2D spike=new Path2D.Double();spike.moveTo(.46,b);spike.lineTo(-.31,b+.11);spike.lineTo(.46,b+.22);spike.closePath();
                z.setColor(color("F7F4EA"));z.fill(spike);z.setColor(NAVY);z.setStroke(new BasicStroke(.026f));z.draw(spike);
            }
            z.dispose();
        }else if(trap.revealed){
            g.setColor(color("8B765C"));g.fill(new Ellipse2D.Double(x+.07,y+.08,.86,.84));
            g.setColor(color("302B26"));g.fill(new Ellipse2D.Double(x+.11,y+.10,.78,.76));
            g.setColor(color("111B19"));g.fill(new Ellipse2D.Double(x+.17,y+.18,.66,.64));
        }else{
            g.setColor(color("AAA08B"));g.setStroke(new BasicStroke(.025f));
            for(int i=0;i<3;i++)g.draw(new Line2D.Double(x+.24+i*.18,y+.62,x+.34+i*.18,y+.4));
        }
    }
    static void item(Graphics2D g,BufferedImage img,Cell c,double size){
        AffineTransform t=AffineTransform.getTranslateInstance(c.x+.5-size/2,c.y+.5-size/2);
        t.scale(size/img.getWidth(),size/img.getHeight());g.drawImage(img,t,null);
    }
    void overlay(Graphics2D g){
        hits.clear();fill(g,new Color(6,30,42,155),0,0,W,H);
        fill(g,PAPER,309,190,742,365);fill(g,ORANGE,309,190,742,6);
        boolean result=page==Page.RESULT;Race.Pilot me=race.racers[viewer];boolean lost=me.eliminated||race.elimination!=null&&race.elimination.winner>=0&&race.elimination.winner!=viewer;
        mono(g,String.format(Locale.ROOT,"PISTA %02d / ",race.map.level+1)+NAMES[race.map.level].toUpperCase(Locale.ROOT),340,238,16,MUTED);
        text(g,result?(me.eliminated?"ELIMINADO":lost?ElectionTheme.shortName(race.characters[race.elimination.winner])+" venceu a corrida":me.place>0?"Você chegou em "+me.place+"º lugar":"Tempo de corrida encerrado"):net==null?"Corrida pausada":"Opções da partida",339,305,38,true,NAVY);
        text(g,result?"Tempo: "+clock(times[race.map.level])+"   •   +"+reward+" moedas   •   Saldo: "+profile.coins():net==null?"Continue quando estiver pronto.":"Os outros jogadores continuam correndo enquanto você está aqui.",341,354,18,false,MUTED);
        if(result&&!profile.message.isEmpty())text(g,profile.message,341,385,15,true,BLUE);
        if(result&&net!=null&&net.failed)text(g,"O servidor encerrou a conexão."+(profile.data.containsKey("reward."+matchId)?" Seu prêmio ficou salvo.":""),341,411,16,true,BLUE);
        if(net!=null){
            button(g,result?"Voltar à sala":"Continuar  →",341,452,260,true);
            button(g,"Sair para o menu",620,452,245,false);
        }else{
            button(g,result?(lost?"Repetir esta fase  →":story.active?"Continuar história  →":race.map.level<Track.COUNT-1?"Próxima pista  →":"Ver resultado  →"):"Continuar  →",341,452,232,true);
            button(g,"Repetir pista",589,452,190,false);button(g,"Menu",795,452,185,false);
        }
        if(result)text(g,"As moedas e as roupas ficam salvas neste computador.",342,525,15,false,MUTED);
    }
    void finalPage(Graphics2D g){
        mast(g,"CORRIDA SOLO   /   RESULTADO");text(g,"Fim da campanha",42,147,55,true,NAVY);
        for(int i=0;i<Track.COUNT;i++){int y=198+i*29;
            line(g,LINE,43,y-22,1313,y-22,1);
            mono(g,String.format(Locale.ROOT,"PISTA %02d",i+1),45,y+4,15,MUTED);text(g,NAMES[i],220,y+4,20,true,NAVY);
            text(g,places[i]==0?"—":places[i]+"º lugar",1000,y+4,18,true,NAVY);
            mono(g,places[i]==0?"—":clock(times[i]),1190,y+4,17,MUTED);
        }
        button(g,"Novo circuito  →",44,677,225,true);
    }
    public static void main(String[] args){
        String join=null;int who=-1;
        for(String arg:args){
            if(arg.equals("--test-mode"))System.setProperty("planalto.testMode","true");
            if(arg.startsWith("--profile="))System.setProperty("planalto.profile",arg.substring(arg.indexOf('=')+1));
            else if(arg.startsWith("--join="))join=arg.substring(arg.indexOf('=')+1);
            else if(arg.startsWith("--character="))who=Integer.parseInt(arg.substring(arg.indexOf('=')+1));
        }
        final String destination=join;final int chosen=who;
        SwingUtilities.invokeLater(()->{JFrame w=new JFrame("Corrida ao Planalto • 3.2 • Casa Branca • Perseguição • Teste livre");Game game=new Game();
            if(ElectionTheme.playable(chosen)){game.profile.choose(chosen);game.candidate=game.profile.character();}
            w.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){game.disconnect();}});w.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);w.setContentPane(game);w.pack();
            Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
            double size=Math.min(1,Math.min(screen.width*.96/W,(screen.height-85.)/H));
            game.setPreferredSize(new Dimension((int)(W*size),(int)(H*size)));w.pack();
            w.setLocationRelativeTo(null);w.setVisible(true);game.requestFocusInWindow();game.loop();
            if(destination!=null){game.hostText=destination;game.connect(false);}
        });
    }
}
