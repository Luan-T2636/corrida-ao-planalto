package abc;

import java.io.*;
import java.util.*;

public class NetworkCheck {
    static int checks;
    static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    interface Condition{boolean test();}
    static void await(Condition condition,Net.Client... clients)throws Exception{
        long deadline=System.currentTimeMillis()+6000;
        while(System.currentTimeMillis()<deadline){for(Net.Client c:clients)c.pump();if(condition.test())return;Thread.sleep(5);}
        for(Net.Client c:clients)System.out.println(c.id+" "+c.message+" "+c.connected);
        throw new AssertionError("Timed out");
    }
    static byte[] state(Race r)throws Exception{ByteArrayOutputStream bytes=new ByteArrayOutputStream();Net.writeState(new DataOutputStream(bytes),r);return bytes.toByteArray();}
    public static void main(String[] args)throws Exception{
        try(Net.Server server=new Net.Server(0)){
            Net.Client host=new Net.Client("127.0.0.1",server.port(),0,1);
            await(()->host.connected&&host.lobby.count==1,host);
            Net.Client guest=new Net.Client("127.0.0.1",server.port(),1,2);
            Net.Client third=new Net.Client("127.0.0.1",server.port(),2,3);
            try{
                await(()->host.lobby.count==3&&guest.lobby.count==3&&third.lobby.count==3,host,guest,third);
                check(host.id==0&&guest.id!=host.id&&third.id!=guest.id,"Distinct client slots");
                for(int level=0;level<Track.COUNT;level++){
                    final int track=level;host.start(level);
                    await(()->host.race!=null&&host.race.map.level==track&&guest.race!=null&&guest.race.map.level==track&&third.race!=null&&third.race.map.level==track,host,guest,third);
                    check(host.match.equals(guest.match)&&guest.match.equals(third.match),"Shared match identity");
                    check(Arrays.equals(host.race.characters,guest.race.characters)&&Arrays.equals(host.outfits,third.outfits),"Shared characters and purchased outfits");
                    check(host.race.human[0]&&host.race.human[1]&&host.race.human[2]&&!host.race.human[3],"Three humans, Renan bot");
                    synchronized(server){
                        server.race.countdown=0;
                        if(server.race.map.challenge!=null){
                            server.race.map.challenge.toggled[0]=true;
                            server.race.map.challenge.leverReady[0]=8.4;
                            for(StageRules.Feature f:server.race.map.challenge.features)if(f.kind==StageRules.Kind.CRUMBLE)f.triggered=.12;
                        }
                    }
                    int equal=0;long deadline=System.currentTimeMillis()+1700;
                    while(System.currentTimeMillis()<deadline){
                        host.input(0,false,false);guest.input(1,false,false);third.input(3,false,false);
                        host.pump();guest.pump();third.pump();
                        if(host.race.time>0&&host.race.time==guest.race.time&&guest.race.time==third.race.time){
                            check(Arrays.equals(state(host.race),state(guest.race))&&Arrays.equals(state(guest.race),state(third.race)),"Identical broadcast snapshots");equal++;
                        }
                        Thread.sleep(5);
                    }
                    check(equal>10,"Real TCP broadcast sampled repeatedly on each track");
                    double oldTravel=guest.race.racers[guest.id].travel;
                    synchronized(server){
                        Race r=server.race;Race.Pilot p=r.racers[guest.id];
                        Track.Room room=r.map.rooms.get(0);Track.Cell from=null;int dir=-1;
                        outer:for(Track.Cell[] row:room.tile)for(Track.Cell cell:row)for(int d=0;d<4;d++)if(cell.next[d]!=null&&cell.next[d].room==room){from=cell;dir=d;break outer;}
                        p.cell=from;p.to=null;p.progress=0;p.wx=from.x+.5;p.wy=from.y+.5;p.decisionWait=0;
                        guest.input(dir,false,false);
                    }
                    await(()->guest.race.racers[guest.id].travel>oldTravel,host,guest,third);
                    check(guest.race.racers[guest.id].walking||guest.race.racers[guest.id].travel>oldTravel,"Guest commands move guest, not host");
                    synchronized(server){server.race.done=true;}
                    await(()->!host.lobby.playing,host,guest,third);
                }
                int vacated=third.id;third.close();await(()->host.lobby.count==2,host,guest);
                final String previous=host.match;host.start(0);await(()->!host.match.equals(previous),host,guest);
                check(host.race.human[host.id]&&host.race.human[guest.id]&&!host.race.human[vacated]&&!host.race.human[3],"Two-player room fills the actual disconnected slot with bot");
                Net.Client late=new Net.Client("127.0.0.1",server.port(),2,0);try{await(()->late.failed,late);check(!late.connected,"Late join rejected during active race");}finally{late.close();}
            }finally{host.close();guest.close();third.close();}
        }
        System.out.println("OK: "+checks+" verificações TCP com servidor e três clientes reais, 15 pistas e saída de jogador.");
    }
}
