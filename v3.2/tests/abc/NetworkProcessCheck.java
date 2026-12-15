package abc;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

/** Four distinct child JVMs: one authoritative TCP server and three real Net.Clients. */
public class NetworkProcessCheck {
    interface Ready {boolean test();}
    static void await(Ready ready,Net.Client c)throws Exception {
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(8);
        while(System.nanoTime()<deadline) {
            if(c!=null){c.pump();if(c.failed)throw new AssertionError(c.message);}
            if(ready.test())return;Thread.sleep(5);
        }
        throw new AssertionError("Child timed out");
    }
    static String digest(Net.Client c)throws Exception {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);
        out.writeUTF(c.match);out.writeInt(c.race.map.level);
        for(int i=0;i<4;i++){out.writeInt(c.race.characters[i]);out.writeInt(c.outfits[i]);out.writeBoolean(c.race.human[i]);}
        Net.writeState(out,c.race);out.flush();
        StringBuilder hash=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray()))hash.append(String.format(Locale.ROOT,"%02x",b&255));
        return c.race.map.level+" "+c.match+" "+hash;
    }
    static void worker(String[] args)throws Exception {
        BufferedReader commands=new BufferedReader(new InputStreamReader(System.in,StandardCharsets.UTF_8));
        if(args[0].equals("server")) {
            try(Net.Server s=new Net.Server(0)) {
                System.out.println("READY "+s.port());
                for(String command;(command=commands.readLine())!=null;) {
                    if(command.equals("QUIT"))return;
                    if(command.equals("FINISH")){synchronized(s){s.race.countdown=0;s.race.time=601;}}
                    else if(command.equals("MOVEMENT")) {
                        await(()->{synchronized(s){for(int i=0;i<3;i++)if(s.race.racers[i].travel<.05)return false;return true;}},null);
                    } else if(command.equals("PREPARE")) {
                        synchronized(s) {
                            s.race.countdown=0;s.race.untilShift=100;
                            for(int i=0;i<3;i++) {
                                Race.Pilot p=s.race.racers[i];Track.Cell from=null;
                                for(Track.Cell cell:s.race.map.cells)if(cell.next[i]!=null&&cell.next[i].room==cell.room&&!s.race.map.pits.contains(cell)&&(s.race.map.mines==null||!s.race.map.mines.armed(cell))){boolean trap=false;for(Track.Trap t:s.race.map.traps)if(t.cell==cell)trap=true;if(!trap){from=cell;break;}}
                                if(from==null)throw new AssertionError("No movement edge on map");
                                p.cell=from;p.to=null;p.progress=0;p.wx=from.x+.5;p.wy=from.y+.5;p.decisionWait=0;p.travel=0;p.immunity=2;
                            }
                        }
                    } else throw new AssertionError(command);
                    System.out.println("OK");
                }
            }
        } else {
            int port=Integer.parseInt(args[1]),who=Integer.parseInt(args[2]),outfit=Integer.parseInt(args[3]);
            try(Net.Client c=new Net.Client("127.0.0.1",port,who,outfit)) {
                await(()->c.connected&&c.lobby.count>=1,c);System.out.println("READY "+c.id);
                for(String command;(command=commands.readLine())!=null;) {
                    String[] parts=command.split(" ");
                    switch(parts[0]) {
                        case "QUIT":return;
                        case "LOBBY":int count=Integer.parseInt(parts[1]);await(()->c.lobby.count==count,c);break;
                        case "START":c.start(Integer.parseInt(parts[1]));break;
                        case "RACE":int level=Integer.parseInt(parts[1]);await(()->c.race!=null&&c.race.map.level==level,c);break;
                        case "INPUT":c.input(Integer.parseInt(parts[1]),false,false);break;
                        case "FINAL":await(()->c.race!=null&&c.race.done,c);System.out.println("STATE "+digest(c));continue;
                        default:throw new AssertionError(command);
                    }
                    System.out.println("OK");
                }
            }
        }
    }
    static final class Child implements AutoCloseable {
        final Process process;final BufferedWriter in;final BlockingQueue<String> lines=new LinkedBlockingQueue<>();final String name;
        Child(String name,String... args)throws Exception {
            this.name=name;List<String> command=new ArrayList<>();
            command.add(Paths.get(System.getProperty("java.home"),"bin","java").toString());command.add("-Djava.awt.headless=true");command.add("-cp");command.add(System.getProperty("java.class.path"));command.add(NetworkProcessCheck.class.getName());Collections.addAll(command,args);
            process=new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.INHERIT).start();
            in=new BufferedWriter(new OutputStreamWriter(process.getOutputStream(),StandardCharsets.UTF_8));
            Thread reader=new Thread(()->{try(BufferedReader out=new BufferedReader(new InputStreamReader(process.getInputStream(),StandardCharsets.UTF_8))){for(String line;(line=out.readLine())!=null;)lines.add(line);}catch(IOException e){lines.add("ERROR "+e);}},name+"-output");reader.setDaemon(true);reader.start();
        }
        String line()throws Exception {String s=lines.poll(12,TimeUnit.SECONDS);if(s==null)throw new AssertionError(name+" no reply, alive="+process.isAlive());return s;}
        String send(String command)throws Exception {in.write(command);in.newLine();in.flush();return line();}
        void ok(String command)throws Exception {String reply=send(command);if(!reply.equals("OK"))throw new AssertionError(name+": "+reply);}
        public void close()throws Exception {try{in.write("QUIT\n");in.flush();}catch(IOException ignored){}if(!process.waitFor(2,TimeUnit.SECONDS)){process.destroyForcibly();process.waitFor();}try{in.close();}catch(IOException ignored){}}
    }
    public static void main(String[] args)throws Exception {
        if(args.length>0){worker(args);return;}
        try(Child server=new Child("server","server")) {
            String ready=server.line();if(!ready.startsWith("READY "))throw new AssertionError(ready);String port=ready.substring(6);
            try(Child a=new Child("client0","client",port,"9","5")) {
                if(!a.line().equals("READY 0"))throw new AssertionError("First slot");
                try(Child b=new Child("client1","client",port,"5","4")) {
                    if(!b.line().equals("READY 1"))throw new AssertionError("Second slot");
                    try(Child c=new Child("client2","client",port,"3","3")) {
                        if(!c.line().equals("READY 2"))throw new AssertionError("Third slot");
                        for(Child client:new Child[]{a,b,c})client.ok("LOBBY 3");
                        for(int level=0;level<Track.COUNT;level++) {
                            a.ok("START "+level);
                            for(Child client:new Child[]{a,b,c})client.ok("RACE "+level);
                            server.ok("PREPARE");a.ok("INPUT 0");b.ok("INPUT 1");c.ok("INPUT 2");server.ok("MOVEMENT");
                            server.ok("FINISH");String state=a.send("FINAL");
                            if(!state.startsWith("STATE ")||!state.equals(b.send("FINAL"))||!state.equals(c.send("FINAL")))throw new AssertionError("Final state differs on map "+level);
                            for(Child client:new Child[]{a,b,c})client.ok("LOBBY 3");
                            System.out.println("OK JVM map "+(level+1)+"/"+Track.COUNT+": three independent inputs, matching terminal SHA-256: "+state.substring(state.lastIndexOf(' ')+1));
                        }
                    }
                }
            }
        }
        System.out.println("OK: 1 server JVM + 3 client JVMs, real loopback TCP, all "+Track.COUNT+" maps, equipped outfits, movement, identical final snapshots and repeated rounds.");
    }
}
