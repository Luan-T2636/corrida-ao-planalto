package abc;

import java.io.*;
import java.net.Socket;
import java.util.*;

public class NetworkRosterCheck {
    public static void main(String[] args)throws Exception{
        try(Net.Server server=new Net.Server(0)){
            Net.Client forbidden=new Net.Client("127.0.0.1",server.port(),4,0);
            try{NetworkCheck.await(()->forbidden.failed,forbidden);if(!forbidden.message.contains("inválida"))throw new AssertionError("Apresentador não pode entrar na corrida");}finally{forbidden.close();}
            Net.Client a=new Net.Client("127.0.0.1",server.port(),9,0);
            NetworkCheck.await(()->a.connected&&a.lobby.count==1,a);
            Net.Client b=new Net.Client("127.0.0.1",server.port(),5,0),c=new Net.Client("127.0.0.1",server.port(),3,0);
            try{
                NetworkCheck.await(()->a.lobby.count==3&&b.lobby.count==3&&c.lobby.count==3,a,b,c);
                a.start(0);NetworkCheck.await(()->a.race!=null&&b.race!=null&&c.race!=null,a,b,c);
                if(a.race.characters[0]!=9||a.race.characters[b.id]!=5||a.race.characters[c.id]!=3)throw new AssertionError("Extended roster lost on the network");
                Set<Integer> cast=new HashSet<>();for(int who:a.race.characters)cast.add(who);
                if(cast.size()!=4||a.race.human[3])throw new AssertionError("Fourth bot duplicates a selected character");
                synchronized(server){server.race.map.traps.get(0).trigger();}
                NetworkCheck.await(()->a.race.map.traps.get(0).revealed&&b.race.map.traps.get(0).revealed&&c.race.map.traps.get(0).revealed,a,b,c);
                synchronized(server){server.race.map.traps.get(0).tick(4.1);}
                NetworkCheck.await(()->!a.race.map.traps.get(0).revealed&&!b.race.map.traps.get(0).revealed&&!c.race.map.traps.get(0).revealed,a,b,c);
                try(Socket old=new Socket("127.0.0.1",server.port())){
                    old.setSoTimeout(3000);DataOutputStream out=new DataOutputStream(old.getOutputStream());DataInputStream in=new DataInputStream(old.getInputStream());
                    out.writeUTF("PLANALTO-2.0");out.writeInt(0);out.writeInt(0);out.flush();
                    if(in.readInt()!=-1||!in.readUTF().contains("3.1"))throw new AssertionError("Old version not rejected with upgrade instruction");
                }
            }finally{a.close();b.close();c.close();}
        }
        System.out.println("OK: Xi, Trump e Renan em três clientes TCP; bot distinto; revelação e ocultação sincronizadas; versão antiga rejeitada.");
    }
}
