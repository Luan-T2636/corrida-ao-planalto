package abc;

import java.io.*;
import java.net.*;
import java.util.*;

/** Exhaustive legal character/outfit handshakes, rejection and disconnect handling. */
public class NetworkSelectionsCheck {
    static void reject(int port,String protocol,int character,int outfit,String expected)throws Exception {
        try(Socket socket=new Socket("127.0.0.1",port)) {
            socket.setSoTimeout(3000);
            DataOutputStream out=new DataOutputStream(socket.getOutputStream());
            DataInputStream in=new DataInputStream(socket.getInputStream());
            out.writeUTF(protocol);out.writeInt(character);out.writeInt(outfit);out.flush();
            if(in.readInt()!=-1||!in.readUTF().contains(expected))throw new AssertionError("Handshake accepted: "+protocol+" "+character+"/"+outfit);
        }
    }
    public static void main(String[] args)throws Exception {
        int combinations=0;
        try(Net.Server s=new Net.Server(0)) {
            reject(s.port(),"PLANALTO-3.0",0,0,"3.1");
            for(int who:new int[]{-1,4,10,Integer.MAX_VALUE})reject(s.port(),Net.PROTOCOL,who,0,"inválida");
            for(int who:ElectionTheme.PLAYABLE) {
                reject(s.port(),Net.PROTOCOL,who,-1,"inválida");
                reject(s.port(),Net.PROTOCOL,who,Outfits.count(who),"inválida");
                for(int outfit=0;outfit<Outfits.count(who);outfit++) {
                    final int character=who,clothing=outfit;
                    Net.Client a=new Net.Client("127.0.0.1",s.port(),who,outfit);
                    try {
                        NetworkCheck.await(()->a.lobby.count==1,a);
                        if(a.lobby.characters[a.id]!=character||a.lobby.outfits[a.id]!=clothing)throw new AssertionError("Selection lost: "+who+"/"+outfit);
                        combinations++;
                    } finally {a.close();}
                    long deadline=System.currentTimeMillis()+3000;
                    while(s.count()!=0&&System.currentTimeMillis()<deadline)Thread.sleep(5);
                    if(s.count()!=0)throw new AssertionError("Slot not released");
                }
            }
            Net.Client a=new Net.Client("127.0.0.1",s.port(),9,5);
            NetworkCheck.await(()->a.lobby.count==1,a);
            Net.Client b=new Net.Client("127.0.0.1",s.port(),9,5);
            NetworkCheck.await(()->b.lobby.count==2,a,b);
            Net.Client c=new Net.Client("127.0.0.1",s.port(),9,5);
            try {
                NetworkCheck.await(()->c.lobby.count==3,a,b,c);
                Set<Integer> used=new HashSet<>();for(int i=0;i<3;i++)used.add(c.lobby.characters[i]);
                if(used.size()!=3||c.lobby.outfits[b.id]!=0||c.lobby.outfits[c.id]!=0)throw new AssertionError("Duplicate reassignment invalid");
                reject(s.port(),Net.PROTOCOL,0,0,"cheia");
                b.start(2);Thread.sleep(200);a.pump();if(a.race!=null)throw new AssertionError("Guest started round");
                a.start(0);NetworkCheck.await(()->a.race!=null&&b.race!=null&&c.race!=null,a,b,c);
                int slot=c.id;c.close();NetworkCheck.await(()->!a.race.human[slot]&&!b.race.human[slot],a,b);
                reject(s.port(),Net.PROTOCOL,0,0,"começou");
                s.close();NetworkCheck.await(()->a.failed&&b.failed,a,b);
            } finally {a.close();b.close();c.close();}
        }
        for(int length:new int[]{-1,0,3,Net.MAX_FRAME+1}) {
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();new DataOutputStream(bytes).writeInt(length);
            try {Net.receive(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));throw new AssertionError("Invalid frame accepted");}
            catch(IOException expected) {}
        }
        System.out.println("OK: all "+combinations+" legal character/outfit selections, invalid selections, duplicate candidates, full room, guest cannot start, late join, bot takeover, shutdown and frame limits.");
    }
}
