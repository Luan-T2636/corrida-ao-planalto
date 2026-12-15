package abc;
import java.util.*;import java.io.*;import static abc.Track.*;
/** Mines occupy existing cells; consuming one changes shared state, never the maze walls. */
final class MineField {
 static final class Mine {final Cell cell;boolean armed=true;Mine(Cell c){cell=c;}}
 final List<Mine> all=new ArrayList<>();final Map<Cell,Mine> index=new IdentityHashMap<>();
 final Set<Cell> safe=new LinkedHashSet<>();
 int detonated;
 MineField(Track map,long seed){
  safe.addAll(map.path(map.start[0],map.goal,null));
  // The four starts already have a connected vertical corridor in the approved map.
  for(Cell c:map.cells)if(c.x==0)safe.add(c);
  Random random=new Random(seed^0xB04BA29L);
  for(Cell c:map.cells){
   if(safe.contains(c))continue;
   boolean frontier=false;for(Cell n:c.next)if(n!=null&&safe.contains(n))frontier=true;
   if(frontier||random.nextDouble()<.32){Mine m=new Mine(c);all.add(m);index.put(c,m);}
  }
 }
 boolean trigger(Cell cell){Mine m=index.get(cell);if(m==null||!m.armed)return false;m.armed=false;detonated++;return true;}
 boolean armed(Cell cell){Mine m=index.get(cell);return m!=null&&m.armed;}
 void write(DataOutputStream out)throws IOException{out.writeInt(all.size());out.writeInt(detonated);for(Mine m:all)out.writeBoolean(m.armed);}
 void read(DataInputStream in)throws IOException{if(in.readInt()!=all.size())throw new IOException("Campo minado incompatível");detonated=in.readInt();for(Mine m:all)m.armed=in.readBoolean();}
}
