package abc;
import java.io.*;import java.security.*;
/** Compiles against both 2.3 and the delivery: same human input, same physical result. */
public class FluidityReplay {
 public static void main(String[] args)throws Exception{
  for(int level=0;level<3;level++)for(long seed=1;seed<=20;seed++){
   Race r=new Race(level,seed,1);r.countdown=0;
   for(int id=1;id<4;id++)r.racers[id].finish=1;
   ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);
   for(int frame=0;frame<3600;frame++){
    int d=(frame/43+frame/191)%5-1;r.tick(1./120,d,false);Race.Pilot p=r.racers[0];
    out.writeDouble(p.x());out.writeDouble(p.y());out.writeDouble(r.time);out.writeDouble(r.animation);out.writeInt(r.map.phase);out.writeInt(p.falls);out.writeInt(p.checkpointIndex);out.writeDouble(p.travel);
   }
   byte[] sha=MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray());StringBuilder s=new StringBuilder();for(byte b:sha)s.append(String.format("%02x",b&255));System.out.println(level+" "+seed+" "+s);
  }
 }
}
