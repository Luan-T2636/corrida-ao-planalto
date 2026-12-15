package abc;
public class HouseNetworkCheck {
 public static void main(String[]args)throws Exception{
  try(Net.Server server=new Net.Server(0)){
   Net.Client a=new Net.Client("127.0.0.1",server.port(),1,0);NetworkCheck.await(()->a.connected,a);Net.Client b=new Net.Client("127.0.0.1",server.port(),0,0),c=new Net.Client("127.0.0.1",server.port(),3,0);
   try{NetworkCheck.await(()->a.lobby.count==3&&b.lobby.count==3&&c.lobby.count==3,a,b,c);a.start(8);NetworkCheck.await(()->a.race!=null&&b.race!=null&&c.race!=null,a,b,c);
    synchronized(server){Race r=server.race;r.countdown=0;Security s=r.security;HouseCheck.here(r.racers[b.id],r.map.at(20,5));HouseCheck.guard(s.guards[0],r.map.at(18,5));HouseCheck.guard(s.guards[1],r.map.at(19,6));s.pursue(s.guards[0],b.id);s.pursue(s.guards[1],b.id);s.cameras[0].alertUntil=3;}
    NetworkCheck.await(()->a.race.security.chasing(b.id)>=2&&b.race.security.chasing(b.id)>=2&&c.race.security.chasing(b.id)>=2,a,b,c);
    synchronized(server){Race r=server.race;Security.Guard g=r.security.guards[0];HouseCheck.guard(g,r.racers[b.id].cell);r.security.contact(g);}
    NetworkCheck.await(()->a.race.racers[b.id].falls>0&&b.race.racers[b.id].falls>0&&c.race.racers[b.id].falls>0,a,b,c);
    for(Net.Client client:new Net.Client[]{a,b,c}){Race r=client.race;if(r.racers[b.id].checkpoint!=r.map.start[b.id]||r.racers[b.id].finish>=0||r.security.captures<1||!r.map.sensors.isEmpty())throw new AssertionError("Retorno ou captura divergentes na rede");}
   }finally{a.close();b.close();c.close();}
  }System.out.println("OK: Casa Branca com servidor e três clientes TCP; dois perseguidores, câmera, captura e retorno à largada sincronizados.");
 }
}
