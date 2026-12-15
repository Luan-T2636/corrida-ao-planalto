package abc;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** TCP server owns the simulation. Clients send inputs and receive full snapshots. */
final class Net {
    static final int PORT=12345,MAX_FRAME=262144;
    // 3.1 adds elected hostId, match-tagged snapshots, and non-droppable terminal frames.
    // Server frames: 0 message, 1 lobby, 2 new round, 3 replaceable state, 4 final state.
    static final String PROTOCOL="PLANALTO-3.1";
    interface Writer {void write(DataOutputStream out)throws IOException;}
    static byte[] packet(int type,Writer writer){
        try{ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);out.writeInt(type);writer.write(out);out.flush();return bytes.toByteArray();}
        catch(IOException impossible){throw new IllegalStateException(impossible);}
    }
    static void send(DataOutputStream out,byte[] bytes)throws IOException{out.writeInt(bytes.length);out.write(bytes);out.flush();}
    static byte[] receive(DataInputStream in)throws IOException{
        int length=in.readInt();if(length<4||length>MAX_FRAME)throw new IOException("Mensagem de rede inválida.");
        byte[] bytes=new byte[length];in.readFully(bytes);return bytes;
    }
    static final class Lobby {
        final boolean[] occupied=new boolean[3];final int[] characters=new int[3],outfits=new int[3];
        int count,level,hostId=-1;boolean playing;
    }
    static final class Client implements AutoCloseable {
        volatile boolean connected,closed,failed;
        volatile String message="Conectando...";
        volatile int direction=-1,startLevel=-1;
        final AtomicBoolean pulse=new AtomicBoolean(),swap=new AtomicBoolean();
        final ArrayDeque<byte[]> incoming=new ArrayDeque<>();
        volatile Socket socket;
        int id=-1;Race race;Lobby lobby=new Lobby();String match="";
        int[] outfits=new int[4];
        Client(String host,int port,int character,int outfit){
            Thread thread=new Thread(()->connect(host,port,character,outfit),"Conexao-Planalto");thread.setDaemon(true);thread.start();
        }
        private void connect(String host,int port,int character,int outfit){
            try{
                Socket s=new Socket();socket=s;s.connect(new InetSocketAddress(host,port),4000);s.setTcpNoDelay(true);s.setSoTimeout(15000);
                DataOutputStream out=new DataOutputStream(s.getOutputStream());DataInputStream in=new DataInputStream(s.getInputStream());
                out.writeUTF(PROTOCOL);out.writeInt(character);out.writeInt(outfit);out.flush();
                int slot=in.readInt();String reply=in.readUTF();
                if(slot<0)throw new IOException(reply);
                id=slot;connected=true;message=reply;
                Thread writer=new Thread(()->writeInputs(out),"Comandos-Planalto");writer.setDaemon(true);writer.start();
                while(!closed){byte[] bytes=receive(in);synchronized(incoming){
                    if(incoming.size()>6){Iterator<byte[]> it=incoming.iterator();while(it.hasNext())if(it.next()[3]==3)it.remove();}
                    incoming.add(bytes);
                }}
            }catch(IOException e){if(!closed)message="Conexão encerrada: "+(e.getMessage()==null?"servidor indisponível":e.getMessage());}
            finally{connected=false;if(!closed)failed=true;closeSocket();}
        }
        private void writeInputs(DataOutputStream out){
            try{while(connected&&!closed){
                int level=startLevel;if(level>=0){startLevel=-1;out.writeInt(2);out.writeInt(level);}
                out.writeInt(1);out.writeInt(direction);out.writeInt((pulse.getAndSet(false)?1:0)|(swap.getAndSet(false)?2:0));out.flush();
                Thread.sleep(16);
            }}catch(IOException e){if(!closed){message="Falha ao enviar comandos.";connected=false;closeSocket();}}
            catch(InterruptedException e){Thread.currentThread().interrupt();}
        }
        void input(int dir,boolean sabotage,boolean change){direction=dir;if(sabotage)pulse.set(true);if(change)swap.set(true);}
        boolean isHost(){return connected&&id==lobby.hostId;}
        void start(int level){if(isHost()&&level>=0&&level<Track.COUNT)startLevel=level;}
        void pump(){
            try{while(true){byte[] bytes;synchronized(incoming){bytes=incoming.poll();}if(bytes==null)return;
                DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));int type=in.readInt();
                if(type==0){message=in.readUTF();}
                else if(type==1){
                    Lobby l=new Lobby();l.count=in.readInt();l.level=in.readInt();l.playing=in.readBoolean();l.hostId=in.readInt();
                    for(int i=0;i<3;i++){l.occupied[i]=in.readBoolean();l.characters[i]=in.readInt();l.outfits[i]=in.readInt();}lobby=l;
                }else if(type==2){
                    String nextMatch=in.readUTF();int level=in.readInt();long seed=in.readLong();
                    if(level<0||level>=Track.COUNT)throw new IOException("Pista inválida.");
                    Race next=new Race(level,seed);next.network=true;
                    int[] clothes=new int[4];
                    for(int i=0;i<4;i++){next.characters[i]=in.readInt();clothes[i]=in.readInt();next.human[i]=in.readBoolean();
                        if(!ElectionTheme.playable(next.characters[i])||clothes[i]<0||!Outfits.valid(next.characters[i],clothes[i]))throw new IOException("Personagem inválido.");}
                    match=nextMatch;outfits=clothes;race=next;
                }else if(type==3||type==4){String stateMatch=in.readUTF();if(race!=null&&match.equals(stateMatch)){readState(in,race);if(type==4)return; /* Let Game process this result before a queued rematch. */}}
                else throw new IOException("Protocolo incompatível.");
            }}catch(IOException|RuntimeException e){message="Dados de rede incompatíveis.";failed=true;close();}
        }
        private void closeSocket(){Socket s=socket;if(s!=null)try{s.close();}catch(IOException ignored){}}
        public void close(){closed=true;connected=false;closeSocket();}
    }
    static final class Server implements AutoCloseable {
        final ServerSocket listener;
        final Peer[] peers=new Peer[3];
        volatile boolean closed;final AtomicReference<StartRequest> request=new AtomicReference<>();
        Race race;String match="";long seed;int level;
        int[] clothes=new int[4];double firstFinish=-1;
        private int lobbyClock;
        Server(int port)throws IOException{
            listener=new ServerSocket();listener.setReuseAddress(true);listener.bind(new InetSocketAddress(port));listener.setSoTimeout(500);
            Thread accept=new Thread(this::accept,"Salas-Planalto");accept.setDaemon(true);accept.start();
            Thread simulation=new Thread(this::run,"Servidor-Planalto");simulation.setDaemon(true);simulation.start();
        }
        static final class StartRequest {
            final Peer peer;final int level;
            StartRequest(Peer peer,int level){this.peer=peer;this.level=level;}
        }
        synchronized int hostId(){for(int i=0;i<3;i++)if(peers[i]!=null&&peers[i].alive)return i;return -1;}
        int port(){return listener.getLocalPort();}
        private void accept(){
            while(!closed)try{
                Socket socket=listener.accept();socket.setTcpNoDelay(true);socket.setSoTimeout(5000);
                Thread join=new Thread(()->join(socket),"Entrada-Planalto");join.setDaemon(true);join.start();
            }catch(SocketTimeoutException ignored){}catch(IOException e){if(!closed)close();}
        }
        private void join(Socket socket){
            try{
                DataInputStream in=new DataInputStream(socket.getInputStream());DataOutputStream out=new DataOutputStream(socket.getOutputStream());
                String protocol=in.readUTF();int character=in.readInt(),outfit=in.readInt();
                synchronized(this){
                    int slot=-1;for(int i=0;i<3;i++)if(peers[i]==null||!peers[i].alive){slot=i;break;}
                    String error=!PROTOCOL.equals(protocol)?"Use o protocolo 3.1 em todos os computadores (recompile os mesmos fontes).":race!=null&&!race.done?"A partida já começou. Aguarde a próxima.":slot<0?"A sala está cheia.":!ElectionTheme.playable(character)||outfit<0||!Outfits.valid(character,outfit)?"Seleção inválida.":null;
                    if(error!=null){out.writeInt(-1);out.writeUTF(error);out.flush();socket.close();return;}
                    boolean[] used=new boolean[ElectionTheme.PEOPLE.length];for(Peer p:peers)if(p!=null&&p.alive)used[p.character]=true;
                    boolean reassigned=used[character];if(reassigned){character=ElectionTheme.freeCharacter(used,false);outfit=0;}
                    out.writeInt(slot);out.writeUTF(reassigned?"Candidato ocupado. Você entrou como "+ElectionTheme.PEOPLE[character]+" (roupa original).":"Conectado à sala.");out.flush();
                    Peer peer=new Peer(this,socket,in,out,slot,character,outfit);peers[slot]=peer;socket.setSoTimeout(15000);peer.start();
                }
            }catch(IOException e){try{socket.close();}catch(IOException ignored){}}
        }
        synchronized int count(){int n=0;for(Peer p:peers)if(p!=null&&p.alive)n++;return n;}
        synchronized void begin(int track){
            if(track<0||track>=Track.COUNT)return;
            if(count()<2){broadcast(packet(0,out->out.writeUTF("Aguarde pelo menos mais um jogador.")),false);return;}
            if(race!=null&&!race.done)return;
            level=track;seed=new Random().nextLong();match=UUID.randomUUID().toString();firstFinish=-1;
            race=new Race(level,seed);race.network=true;boolean[] used=new boolean[ElectionTheme.PEOPLE.length];
            for(int i=0;i<3;i++)if(peers[i]!=null&&peers[i].alive){race.characters[i]=peers[i].character;race.human[i]=true;clothes[i]=peers[i].outfit;used[race.characters[i]]=true;}
            else race.human[i]=false;
            int fourth=ElectionTheme.freeCharacter(used,true);used[fourth]=true;
            for(int i=0;i<3;i++)if(!race.human[i]){race.characters[i]=ElectionTheme.freeCharacter(used,false);used[race.characters[i]]=true;clothes[i]=0;}
            race.characters[3]=fourth;race.human[3]=false;clothes[3]=0;
            byte[] round=packet(2,out->{out.writeUTF(match);out.writeInt(level);out.writeLong(seed);
                for(int i=0;i<4;i++){out.writeInt(race.characters[i]);out.writeInt(clothes[i]);out.writeBoolean(race.human[i]);}});
            for(Peer p:peers)if(p!=null&&p.alive){synchronized(p){p.snapshot.set(null);p.control.add(round);}p.direction=-1;p.pulse.set(false);p.swap.set(false);}
        }
        private void run(){
            long next=System.nanoTime();
            while(!closed){
                synchronized(this){
                    StartRequest start=request.getAndSet(null);if(start!=null&&start.peer.alive&&peers[start.peer.id]==start.peer&&start.peer.id==hostId())begin(start.level);
                    if(race!=null&&!race.done){
                        int[] dirs={-1,-1,-1,-1};boolean[] pulses=new boolean[4];int humans=0,completed=0;
                        for(int i=0;i<3;i++)if(race.human[i]){
                            Peer peer=peers[i];if(peer==null||!peer.alive){race.human[i]=false;continue;}
                            humans++;dirs[i]=peer.direction;pulses[i]=peer.pulse.getAndSet(false);if(peer.swap.getAndSet(false))race.requestSwap(i);
                            if(race.racers[i].finish>=0||race.racers[i].eliminated)completed++;
                        }
                        race.tickAll(1./60,dirs,pulses);
                        if(race.finished>0&&firstFinish<0)firstFinish=race.time;
                        if(humans==0||completed==humans||race.time>600||firstFinish>=0&&race.time-firstFinish>45)race.done=true;
                        byte[] state=packet(race.done?4:3,out->{out.writeUTF(match);writeState(out,race);});broadcast(state,!race.done);
                    }
                    if(++lobbyClock%15==0)broadcast(lobbyPacket(),false);
                }
                next+=16666667L;long wait=next-System.nanoTime();
                if(wait>0)try{Thread.sleep(wait/1000000L,(int)(wait%1000000L));}catch(InterruptedException e){Thread.currentThread().interrupt();break;}
                else if(wait<-100000000L)next=System.nanoTime();
            }
        }
        private byte[] lobbyPacket(){return packet(1,out->{out.writeInt(count());out.writeInt(level);out.writeBoolean(race!=null&&!race.done);out.writeInt(hostId());
            for(int i=0;i<3;i++){Peer p=peers[i];boolean yes=p!=null&&p.alive;out.writeBoolean(yes);out.writeInt(yes?p.character:i);out.writeInt(yes?p.outfit:0);}});}
        private void broadcast(byte[] data,boolean snapshot){for(Peer p:peers)if(p!=null&&p.alive){synchronized(p){if(snapshot)p.snapshot.set(data);else {if(data[3]==4)p.snapshot.set(null);p.control.add(data);}}}}
        public synchronized void close(){closed=true;try{listener.close();}catch(IOException ignored){}for(Peer p:peers)if(p!=null)p.close();}
    }
    static final class Peer {
        final Server server;final Socket socket;final DataInputStream in;final DataOutputStream out;
        final int id,character,outfit;volatile boolean alive=true;volatile int direction=-1;final AtomicReference<byte[]> snapshot=new AtomicReference<>();
        final AtomicBoolean pulse=new AtomicBoolean(),swap=new AtomicBoolean();
        final ConcurrentLinkedQueue<byte[]> control=new ConcurrentLinkedQueue<>();
        Peer(Server server,Socket socket,DataInputStream in,DataOutputStream out,int id,int character,int outfit){this.server=server;this.socket=socket;this.in=in;this.out=out;this.id=id;this.character=character;this.outfit=outfit;}
        void start(){
            Thread reader=new Thread(()->{try{while(alive){int type=in.readInt();
                if(type==1){int d=in.readInt(),flags=in.readInt();if(d< -1||d>3||(flags&~3)!=0)throw new IOException("Comando inválido");direction=d;if((flags&1)!=0)pulse.set(true);if((flags&2)!=0)swap.set(true);}
                else if(type==2){int level=in.readInt();synchronized(server){if(id==server.hostId()&&level>=0&&level<Track.COUNT)server.request.set(new Server.StartRequest(this,level));}}
                else throw new IOException("Comando desconhecido");
            }}catch(IOException e){close();}},"Jogador-"+id);reader.setDaemon(true);reader.start();
            Thread writer=new Thread(()->{try{while(alive){byte[] bytes;synchronized(this){bytes=control.poll();if(bytes==null)bytes=snapshot.getAndSet(null);}
                if(bytes!=null)send(out,bytes);else Thread.sleep(3);
            }}catch(IOException e){close();}catch(InterruptedException e){Thread.currentThread().interrupt();close();}},"Estado-"+id);writer.setDaemon(true);writer.start();
        }
        void close(){alive=false;try{socket.close();}catch(IOException ignored){}}
    }
    private static int cell(Race r,Track.Cell c){return c==null?-1:r.map.cells.indexOf(c);}
    private static Track.Cell cell(Race r,int index)throws IOException{if(index== -1)return null;if(index<0||index>=r.map.cells.size())throw new IOException("Célula inválida");return r.map.cells.get(index);}
    static void writeState(DataOutputStream out,Race r)throws IOException{
        out.writeInt(r.map.phase);out.writeDouble(r.map.slide);out.writeDouble(r.time);out.writeDouble(r.untilShift);out.writeDouble(r.animation);
        out.writeDouble(r.itemCooldown);out.writeDouble(r.countdown);out.writeDouble(r.swapCooldown);out.writeInt(r.finished);out.writeBoolean(r.done);
        out.writeInt(r.map.traps.size());for(Track.Trap t:r.map.traps){out.writeBoolean(t.revealed);out.writeDouble(t.active);}
        for(Race.Pilot p:r.racers){
            out.writeInt(cell(r,p.cell));out.writeInt(cell(r,p.to));out.writeInt(cell(r,p.checkpoint));
            for(double n:new double[]{p.progress,p.speed,p.boost,p.slow,p.cooldown,p.finish,p.wx,p.wy,p.immunity,p.returnFlash,p.travel,p.vx,p.vy,p.portalLock})out.writeDouble(n);
            out.writeInt(p.place);out.writeInt(p.checkpointIndex);out.writeInt(p.falls);out.writeInt(p.facing);out.writeBoolean(p.walking);out.writeBoolean(r.human[p.id]);out.writeBoolean(p.eliminated);out.writeDouble(p.eliminatedAt);
        }
        if(r.map.challenge!=null)r.map.challenge.write(out);
        if(r.map.mines!=null)r.map.mines.write(out);if(r.elimination!=null)r.elimination.write(out);if(r.security!=null)r.security.write(out);
        out.writeInt(r.blasts.size());for(Race.Blast b:r.blasts){out.writeDouble(b.x);out.writeDouble(b.y);out.writeDouble(b.born);out.writeInt(b.pilot);out.writeBoolean(b.cut);}
    }
    static void readState(DataInputStream in,Race r)throws IOException{
        int phase=in.readInt();double slide=in.readDouble();if(r.map.phase!=phase)r.map.rebuild(phase);if(r.map.level==1)r.map.slideTo(slide);
        r.time=in.readDouble();r.untilShift=in.readDouble();r.animation=in.readDouble();r.itemCooldown=in.readDouble();r.countdown=in.readDouble();r.swapCooldown=in.readDouble();r.finished=in.readInt();r.done=in.readBoolean();
        int traps=in.readInt();if(traps!=r.map.traps.size())throw new IOException("Mapa incompatível");for(Track.Trap t:r.map.traps){t.revealed=in.readBoolean();t.active=in.readDouble();}
        for(Race.Pilot p:r.racers){
            p.cell=cell(r,in.readInt());p.to=cell(r,in.readInt());p.checkpoint=cell(r,in.readInt());if(p.cell==null||p.checkpoint==null)throw new IOException("Piloto inválido");
            p.progress=in.readDouble();p.speed=in.readDouble();p.boost=in.readDouble();p.slow=in.readDouble();p.cooldown=in.readDouble();p.finish=in.readDouble();p.wx=in.readDouble();p.wy=in.readDouble();p.immunity=in.readDouble();p.returnFlash=in.readDouble();p.travel=in.readDouble();p.vx=in.readDouble();p.vy=in.readDouble();p.portalLock=in.readDouble();
            p.place=in.readInt();p.checkpointIndex=in.readInt();p.falls=in.readInt();p.facing=in.readInt();p.walking=in.readBoolean();r.human[p.id]=in.readBoolean();p.eliminated=in.readBoolean();p.eliminatedAt=in.readDouble();
        }
        if(r.map.challenge!=null)r.map.challenge.read(in);
        if(r.map.mines!=null)r.map.mines.read(in);if(r.elimination!=null)r.elimination.read(in);if(r.security!=null)r.security.read(in);
        int effects=in.readInt();if(effects<0||effects>64)throw new IOException("Efeitos incompatíveis");r.blasts.clear();
        for(int i=0;i<effects;i++)r.blasts.add(new Race.Blast(in.readDouble(),in.readDouble(),in.readDouble(),in.readInt(),in.readBoolean()));
    }
}
