package abc;
/** A real server broadcasts mine consumption and elimination to three TCP clients. */
public class NetworkVariants29 {
 public static void main(String[]args)throws Exception{
  try(Net.Server server=new Net.Server(0)){
   Net.Client a=new Net.Client("127.0.0.1",server.port(),0,0);NetworkCheck.await(()->a.connected,a);
   Net.Client b=new Net.Client("127.0.0.1",server.port(),1,0),c=new Net.Client("127.0.0.1",server.port(),3,0);
   try{NetworkCheck.await(()->a.lobby.count==3&&b.lobby.count==3&&c.lobby.count==3,a,b,c);
    for(int lv:new int[]{6,Track.COUNT-1}){a.start(lv);NetworkCheck.await(()->a.race!=null&&a.race.map.level==lv&&b.race!=null&&b.race.map.level==lv&&c.race!=null&&c.race.map.level==lv,a,b,c);
     final int mineX,mineY,cut;
     synchronized(server){Race r=server.race;r.countdown=0;
      if(lv==6){Track.Cell m=r.map.mines.all.get(0).cell;mineX=m.x;mineY=m.y;cut=-1;Race.Pilot p=r.racers[0];p.cell=m;p.to=null;p.progress=0;r.arrive(p);}
      else{mineX=mineY=-1;r.time=30;cut=r.elimination.last(r);r.elimination.tick(r);}
     }
     if(lv==6){NetworkCheck.await(()->a.race.map.mines.detonated>0&&b.race.map.mines.detonated>0&&c.race.map.mines.detonated>0,a,b,c);
      for(Net.Client client:new Net.Client[]{a,b,c})if(client.race.map.mines.armed(client.race.map.at(mineX,mineY))||client.race.racers[0].falls!=1)throw new AssertionError("Explosão e atalho divergiram no TCP");}
     else{NetworkCheck.await(()->a.race.racers[cut].eliminated&&b.race.racers[cut].eliminated&&c.race.racers[cut].eliminated,a,b,c);for(Net.Client client:new Net.Client[]{a,b,c})if(client.race.elimination.cuts!=1)throw new AssertionError("Corte divergente no TCP");}
     synchronized(server){server.race.done=true;}NetworkCheck.await(()->!a.lobby.playing,a,b,c);
    }
   }finally{a.close();b.close();c.close();}
  }System.out.println("OK: bombas consumidas, retorno ao checkpoint e eliminação compartilhados por servidor e três clientes TCP.");
 }
}
