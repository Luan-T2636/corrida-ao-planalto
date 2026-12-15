package abc;

import java.util.*;

/** Cells keep their identity while a whole section changes position. */
final class Track {
    static final String[] NAMES={"Núcleo giratório","Faixas deslizantes","Troca de módulos",
        "Ponte da Virada","Galeria das Prensas","Praça dos Ventos","Campo Minado","Labirinto dos Portais",
        "Casa Branca — Acesso vigiado","Corredor dos Vagões","Avenida Escorregadia","Jardim dos Varredores","Grande Final do Planalto","Cargas em trânsito","Praça da Disputa"};
    static final int COUNT=NAMES.length;
    StageRules challenge;
    MineField mines;
    boolean staticVariant(){return level==6||level==8||level==14;}
    int environment=-1,chapter=-1;
    StageScenery scenery;
    static final String[] ACTION={"Rotação de 90°","Deslizamento","Troca de setores","Pontes alternadas","Prensas","Vento","Piso frágil","Portais","Alavancas","Vagões","Gelo","Varredores","Final","Bagagens móveis","Holofotes"};
    static final int[] DX={1,0,-1,0}, DY={0,1,0,-1};
    final int level; int height, width;
    final List<Room> rooms=new ArrayList<>();
    final List<Cell> cells=new ArrayList<>();
    final Cell[] start=new Cell[4];
    Cell goal, rocket, pit;
    Cell[][] grid;
    int phase;
    double slide;
    final List<Cell> pits=new ArrayList<>();
    final List<Sensor> sensors=new ArrayList<>();
    final List<Trap> traps=new ArrayList<>();
    final List<Cell> switches=new ArrayList<>();
    static final class Sensor {
        final Room room;
        final int column;
        Sensor(Room room,int column){this.room=room;this.column=column;}
        double x(){return room.x+column;}
    }
    static final class Trap {
        enum Kind { HOLE, WALL_SPIKES }
        final Cell cell;
        final Kind kind;
        final int side;
        final boolean hint;
        boolean revealed;
        double active;
        Trap(Cell cell,Kind kind,int side){this.cell=cell;this.kind=kind;this.side=side;hint=kind==Kind.HOLE;}
        void trigger(){revealed=true;active=4;}
        void tick(double dt){active=Math.max(0,active-dt);revealed=active>0;}
    }
    static final class Cell {
        final Room room; final int u,v;
        final boolean[] inside=new boolean[4], port=new boolean[4];
        final Cell[] next=new Cell[4];
        int x,y;
        Cell(Room room,int u,int v){this.room=room;this.u=u;this.v=v;}
    }
    static final class Room {
        int x; final int y,w,h; final String label; final Cell[][] tile;
        Room(int x,int y,int w,int h,String label){
            this.x=x;this.y=y;this.w=w;this.h=h;this.label=label;tile=new Cell[h][w];
        }
    }
    Track(int level,long seed){this(level,seed,true);}
    private Track(int level,long seed,boolean expanded){
        if(level<0||level>=COUNT)throw new IllegalArgumentException("Pista inválida");
        this.level=level;
        if(staticVariant()){buildRaceVariant(seed);return;}
        if(level>=3){buildChallenge(seed);return;}
        height=level==0?7:8; width=level==0?23:24;
        Random rng=new Random(seed);
        Room left, right;
        if(level==0){
            left=room(0,0,8,7,"",rng);
            Room core=room(8,0,7,7,"A",rng);
            right=room(15,0,8,7,"",rng);
            // Each face has a different entry. Rotation brings another face into play.
            port(core,2,0,3);port(core,4,6,1);port(core,0,1,2);port(core,6,3,0);
            edge(left,0);edge(right,2);
        }else if(level==1){
            left=room(0,0,4,8,"",rng);Room a=room(4,0,5,8,"A",rng);
            Room middle=room(9,0,6,8,"",rng);Room b=room(15,0,5,8,"B",rng);
            right=room(20,0,4,8,"",rng);
            edge(left,0);edge(middle,0);edge(middle,2);edge(right,2);
            for(Room r:new Room[]{a,b}){
                for(int y:new int[]{1,2,5,6}){port(r,0,y,2);port(r,4,y,0);}
                // Connect each pair of opening cells into a wider doorway.
                for(int x:new int[]{0,4})for(int y:new int[]{1,5}){
                    r.tile[y][x].inside[1]=true;r.tile[y+1][x].inside[3]=true;
                }
                // Two short zigzag routes guarantee a traversable moving section.
                // Side branches from the generated maze remain available to explore.
                for(int y:new int[]{1,5}){
                    for(int x=0;x<4;x++){
                        int row=y+((x==1||x==2)?1:0);
                        r.tile[row][x].inside[0]=true;r.tile[row][x+1].inside[2]=true;
                    }
                    for(int x:new int[]{1,3}){
                        r.tile[y][x].inside[1]=true;r.tile[y+1][x].inside[3]=true;
                    }
                }
            }
            sensors.add(new Sensor(middle,middle.w-1));
        }else{
            left=room(0,0,8,8,"",rng);
            Room a=room(8,0,4,4,"A",rng), b=room(12,0,4,4,"B",rng);
            Room c=room(8,4,4,4,"C",rng), d=room(12,4,4,4,"D",rng);
            right=room(16,0,8,8,"",rng);
            for(Room r:new Room[]{a,b,c,d}){port(r,2,0,3);port(r,2,3,1);}
            port(a,0,1,2);port(c,0,2,2);port(b,3,1,0);port(d,3,2,0);
            port(a,3,1,0);port(c,3,2,0);port(b,0,1,2);port(d,0,1,2);
            for(int y=0;y<4;y++){port(left,7,y,0);port(right,0,y+4,2);}
        }
        for(int i=0;i<start.length;i++)start[i]=left.tile[height/2+(i==1?-1:i==2?1:i==3?2:0)][0];
        sensors.add(0,new Sensor(left,left.w-1));
        for(int y=height/2-1;y<=height/2;y++){left.tile[y][0].inside[1]=true;left.tile[y+1][0].inside[3]=true;}
        goal=right.tile[height/2][right.w-1];
        rebuild(0);
        // The three mechanics place collectibles in fixed corridors on the racing line.
        List<Cell> route=path(start[0],goal,null);
        rocket=route.stream().filter(c->c.room==left && c.x>=2).findFirst().orElse(route.get(2));
        Set<Cell> line=new HashSet<>(route);
        pit=cells.stream().filter(c->c.room==right&&c.u>0&&!line.contains(c)&&degree(c)==1)
            .min(Comparator.comparingInt(c->Math.abs(c.x-goal.x)+Math.abs(c.y-goal.y))).orElse(null);
        if(pit!=null)pits.add(pit);
        List<Cell> candidates=new ArrayList<>(cells);Collections.shuffle(candidates,rng);
        for(Cell c:candidates){
            if(pits.size()>=4)break;
            if(!c.room.label.isEmpty()||c==goal||c==rocket||c.u<1||c.u>=c.room.w-1||line.contains(c)||pits.contains(c))continue;
            boolean clear=true;
            for(Cell other:pits)if(Math.abs(c.x-other.x)+Math.abs(c.y-other.y)<3)clear=false;
            if(clear&&degree(c)==1)pits.add(c);
        }
        if(expanded)expand(seed);
    }
    // Extend the approved rooms without recarving their original cells.
    // The core stays square; each module pair and belt fill the whole height.
    private void expand(long seed){
        Track tail=new Track(level,seed+7919,false);
        List<Room> first=new ArrayList<>(rooms),second=new ArrayList<>(tail.rooms);
        List<Cell> oldPits=new ArrayList<>(pits);oldPits.addAll(tail.pits);
        Cell[] oldStart=start.clone();Cell oldRocket=rocket,oldGoal=tail.goal;
        Map<Cell,Cell> copies=new IdentityHashMap<>();
        rooms.clear();cells.clear();sensors.clear();pits.clear();height+=4;
        Random rng=new Random(seed^0x14327L);int base=0;
        for(List<Room> section:Arrays.asList(first,second)){
            Map<Room,Room> grown=new IdentityHashMap<>();
            int movingExtra=level==0||level==2?4:0;
            int oldEnd=0;
            for(Room r:section){
                int x=r.x+base;
                if(level==0&&r.x>=15)x+=movingExtra;
                if(level==2&&r.x>=12)x+=2;
                if(level==2&&r.x>=16)x+=2;
                int w=r.w+(r.label.isEmpty()||level==1?0:level==0?4:2);
                int h=r.label.isEmpty()||level!=2?height:height/2;
                int y=level==2&&!r.label.isEmpty()&&r.y>0?height/2:0;
                Room n=grow(r,x,y,w,h,copies,rng);grown.put(r,n);
                oldEnd=Math.max(oldEnd,r.x+r.w);
            }
            Room entry=grown.get(section.get(0));
            Room exit=null;
            for(Room r:section)if(r.label.isEmpty()){
                Room n=grown.get(r);if(exit==null||n.x>exit.x)exit=n;
            }
            for(Room n:grown.values()){
                if(n.label.isEmpty()){
                    if(n.x>base)edge(n,2);
                    if(n!=exit)edge(n,0);
                }
                if(level==1&&!n.label.isEmpty())beltOpenings(n);
            }
            sensors.add(new Sensor(entry,entry.w-1));
            if(level==1){
                for(Room n:rooms)if(n.x>=base&&n!=entry&&n!=exit&&n.label.isEmpty())
                    sensors.add(new Sensor(n,n.w-1));
            }
            if(level==2){
                Cell pad=entry.tile[entry.h/2][entry.w-1];switches.add(pad);
            }
            if(base>0){
                Room previous=null;
                for(Room n:rooms)if(n.label.isEmpty()&&n.x+n.w==base)previous=n;
                edge(previous,0);edge(entry,2);
            }
            base+=oldEnd+movingExtra;
        }
        width=base;
        for(int i=0;i<start.length;i++)start[i]=copies.get(oldStart[i]);
        rocket=copies.get(oldRocket);goal=copies.get(oldGoal);
        for(Cell c:oldPits)pits.add(copies.get(c));
        pit=pits.isEmpty()?null:pits.get(0);
        rebuild(0);
        placeTraps(seed);
        sensors.sort(Comparator.comparingDouble(Sensor::x));
    }
    private Room grow(Room old,int x,int y,int w,int h,Map<Cell,Cell> copies,Random rng){
        Room n=new Room(x,y,w,h,old.label);rooms.add(n);
        Set<Cell> seen=new HashSet<>();
        for(int v=0;v<h;v++)for(int u=0;u<w;u++){
            Cell c=new Cell(n,u,v);n.tile[v][u]=c;cells.add(c);
            if(v<old.h&&u<old.w){
                Cell source=old.tile[v][u];copies.put(source,c);seen.add(c);
                System.arraycopy(source.inside,0,c.inside,0,4);
            }
        }
        for(Cell[] row:old.tile)for(Cell c:row)for(int d=0;d<4;d++)if(c.port[d]){
            int u=d==0?w-1:c.u,v=d==1?h-1:c.v;port(n,u,v,d);
        }
        Cell anchor=n.tile[old.h-1][old.w-1];
        carve(n,anchor,seen,rng);
        return n;
    }
    private static void beltOpenings(Room r){
        for(int y=1;y+1<r.h;y+=4){
            for(int x:new int[]{0,r.w-1}){
                port(r,x,y, x==0?2:0);port(r,x,y+1,x==0?2:0);
                r.tile[y][x].inside[1]=true;r.tile[y+1][x].inside[3]=true;
            }
            for(int x=0;x<r.w-1;x++){
                int row=y+((x==1||x==2)?1:0);
                r.tile[row][x].inside[0]=true;r.tile[row][x+1].inside[2]=true;
            }
            for(int x:new int[]{1,r.w-2}){
                r.tile[y][x].inside[1]=true;r.tile[y+1][x].inside[3]=true;
            }
        }
    }
    private void placeTraps(long seed){
        traps.clear();pits.clear();
        List<Cell> route=path(start[0],goal,null),candidates=new ArrayList<>(cells);
        Collections.shuffle(candidates,new Random(seed^0x5A17L));
        Set<Cell> racingLine=new HashSet<>(route);
        // Prioritise the approach and the exit of challenges, with space to detour.
        candidates.sort(Comparator.comparingInt(c->racingLine.contains(c)?0:1));
        Map<Room,Integer> count=new IdentityHashMap<>();
        for(Cell c:candidates){
            if(traps.size()>=12)break;
            if(!c.room.label.isEmpty()||c.u<1||c.u>=c.room.w-1||c.v<1||c.v>=c.room.h-1||c==rocket||c==goal||degree(c)<2)continue;
            if(count.getOrDefault(c.room,0)>=3)continue;
            boolean clear=true;
            for(Sensor sensor:sensors)if(sensor.room==c.room&&Math.abs(c.u-sensor.column)<2)clear=false;
            for(Cell s:start)if(Math.abs(c.x-s.x)+Math.abs(c.y-s.y)<4)clear=false;
            for(Trap trap:traps)if(Math.abs(c.x-trap.cell.x)+Math.abs(c.y-trap.cell.y)<4)clear=false;
            if(!clear)continue;
            int side=-1;for(int d=0;d<4;d++)if(!c.inside[d]&&!c.port[d]){side=d;break;}
            Trap.Kind kind=traps.size()%2==0?Trap.Kind.HOLE:Trap.Kind.WALL_SPIKES;
            if(kind==Trap.Kind.WALL_SPIKES&&side<0)continue;
            traps.add(new Trap(c,kind,side));if(kind==Trap.Kind.HOLE)pits.add(c);
            count.put(c.room,count.getOrDefault(c.room,0)+1);
            // An eight-cell ring bypasses the lethal square without changing it.
            for(int v=c.v-1;v<=c.v+1;v++)for(int u=c.u-1;u<=c.u+1;u++){
                if(u==c.u&&v==c.v)continue;
                Cell a=c.room.tile[v][u];
                for(int d=0;d<2;d++){
                    int nx=u+DX[d],ny=v+DY[d];
                    if(nx>c.u+1||ny>c.v+1||(nx==c.u&&ny==c.v))continue;
                    Cell b=c.room.tile[ny][nx];a.inside[d]=true;b.inside[(d+2)%4]=true;
                }
            }
        }
        pit=pits.isEmpty()?null:pits.get(0);
        // Checkpoints remain before moving sections; no new save at their exits.
        rebuild(phase);
    }
    static Track playable(int level,long seed){
        Track t=new Track(level,seed);
        while(level<3&&t.pit==null)t=new Track(level,++seed);
        StageScenery.defaults(t);return t;
    }
    // Keep the approved, expanded labyrinth graph; these variants add their own rules.
    private void buildRaceVariant(long seed){
        Track base=new Track(0,seed);while(base.pit==null)base=new Track(0,++seed);
        width=base.width;height=base.height;
        Map<Room,Room> areas=new IdentityHashMap<>();Map<Cell,Cell> copies=new IdentityHashMap<>();
        for(Room old:base.rooms){Room n=new Room(old.x,old.y,old.w,old.h,"");rooms.add(n);areas.put(old,n);
            for(int y=0;y<old.h;y++)for(int x=0;x<old.w;x++){
                Cell from=old.tile[y][x],c=new Cell(n,x,y);n.tile[y][x]=c;cells.add(c);copies.put(from,c);
                System.arraycopy(from.inside,0,c.inside,0,4);System.arraycopy(from.port,0,c.port,0,4);
            }
        }
        for(int i=0;i<4;i++)start[i]=copies.get(base.start[i]);goal=copies.get(base.goal);rocket=copies.get(base.rocket);
        for(Sensor sensor:base.sensors)sensors.add(new Sensor(areas.get(sensor.room),sensor.column));
        rebuild(0);if(level==6)mines=new MineField(this,seed);
        if(level==8){
            sensors.clear();Set<Cell> safe=new HashSet<>(path(start[0],goal,null));
            for(int x:new int[]{13,29,44}){
                Cell best=null;double score=Double.POSITIVE_INFINITY;
                for(Cell c:cells)if(!safe.contains(c)&&c.x>5&&c.x<width-3&&!pits.contains(c)&&degree(c)==1){
                    double d=Math.abs(c.x-x)*3+Math.abs(c.y-height*.5);if(d<score){score=d;best=c;}
                }
                if(best!=null){pits.add(best);traps.add(new Trap(best,Trap.Kind.HOLE,0));}
            }
            pit=pits.isEmpty()?null:pits.get(0);
        }
    }
    private void buildChallenge(long seed){
        width=78;height=12;grid=new Cell[height][width];
        int[] xs={0,6,28,50,72},ws={6,22,22,22,6};
        for(int i=0;i<xs.length;i++){
            Room r=new Room(xs[i],0,ws[i],height,"");rooms.add(r);
            for(int v=0;v<height;v++)for(int u=0;u<r.w;u++){
                Cell c=new Cell(r,u,v);c.x=r.x+u;c.y=v;r.tile[v][u]=c;grid[v][c.x]=c;cells.add(c);
            }
        }
        for(int y:new int[]{2,5,8,10})for(int x=0;x<width-1;x++)join(at(x,y),at(x+1,y));
        Random random=new Random(seed^0x4E45574CL);
        for(int base:new int[]{7,20,27,29,42,49,51,64,71}){
            int x=base==20||base==42||base==64?base+random.nextInt(2):base;
            for(int y=2;y<10;y++)join(at(x,y),at(x,y+1));
        }
        // Start/finish plazas are separate from the challenges.
        for(int x=0;x<6;x++)for(int y=0;y<height;y++){
            if(x+1<6)join(at(x,y),at(x+1,y));if(y+1<height)join(at(x,y),at(x,y+1));
            int xx=width-1-x;if(x+1<6)join(at(xx,y),at(xx-1,y));if(y+1<height)join(at(xx,y),at(xx,y+1));
        }
        if(level==11||level==12){
            for(int group=level==12?2:0;group<3;group++)for(int x=16+group*22;x<=20+group*22;x++)for(int y=1;y<10;y++){
                join(at(x,y),at(x,y+1));if(x<20+group*22)join(at(x,y),at(x+1,y));
            }
        }
        if(level==10||level==12){
            for(int group=level==12?1:0;group<(level==12?2:3);group++){
                int b=8+group*22;
                for(int y:new int[]{2,5,8}){
                    for(int x=b+5;x<b+11;x++){
                        separate(at(x,y),at(x+1,y));join(at(x,y+1),at(x+1,y+1));
                    }
                    join(at(b+5,y),at(b+5,y+1));join(at(b+11,y+1),at(b+11,y));
                }
            }
        }
        for(int i=0;i<4;i++)start[i]=at(0,4+i);
        goal=at(width-1,5);rocket=at(3,5);
        for(int i=0;i<3;i++)sensors.add(new Sensor(rooms.get(i),rooms.get(i).w-2));
        rebuild(0);challenge=new StageRules(this);
    }
    private void separate(Cell a,Cell b){
        int d=b.x>a.x?0:b.x<a.x?2:b.y>a.y?1:3;
        if(a.room==b.room){a.inside[d]=false;b.inside[(d+2)%4]=false;}
        else {a.port[d]=false;b.port[(d+2)%4]=false;}
    }
    private void join(Cell a,Cell b){
        if(a==null||b==null)return;
        int d=b.x>a.x?0:b.x<a.x?2:b.y>a.y?1:3;
        if(a.room==b.room){a.inside[d]=true;b.inside[(d+2)%4]=true;}
        else {a.port[d]=true;b.port[(d+2)%4]=true;}
    }
    private Room room(int x,int y,int w,int h,String label,Random rng){
        Room r=new Room(x,y,w,h,label);rooms.add(r);
        for(int v=0;v<h;v++)for(int u=0;u<w;u++){Cell c=new Cell(r,u,v);r.tile[v][u]=c;cells.add(c);}
        carve(r,r.tile[rng.nextInt(h)][rng.nextInt(w)],new HashSet<>(),rng);
        return r;
    }
    private void carve(Room r,Cell c,Set<Cell> seen,Random rng){
        seen.add(c);List<Integer> dirs=new ArrayList<>(Arrays.asList(0,1,2,3));Collections.shuffle(dirs,rng);
        for(int d:dirs){int x=c.u+DX[d],y=c.v+DY[d];
            if(x<0||x>=r.w||y<0||y>=r.h||seen.contains(r.tile[y][x]))continue;
            Cell n=r.tile[y][x];c.inside[d]=true;n.inside[(d+2)%4]=true;carve(r,n,seen,rng);
        }
    }
    private static void port(Room r,int x,int y,int d){r.tile[y][x].port[d]=true;}
    private static void edge(Room r,int d){for(int y=0;y<r.h;y++)port(r,d==0?r.w-1:0,y,d);}
    int turn(Room r,int p){return level==0&&!r.label.isEmpty()?p%4:0;}
    int offset(Room r,int p){
        if(r.label.isEmpty()||level==0)return 0;
        if(level==1)return 0;
        boolean left=r.label.equals("A")||r.label.equals("C");
        boolean swapped=left?(p%4==1||p%4==2):p%4>=2;
        return swapped?(r.y==0?r.h:-r.h):0;
    }
    void rebuild(int p){
        phase=p;grid=new Cell[height][width];
        for(Cell c:cells){
            int x=c.u,y=c.v;
            for(int t=0;t<turn(c.room,p);t++){int old=x;x=c.room.h-1-y;y=old;}
            c.x=c.room.x+x;c.y=c.room.y+offset(c.room,p)+y;grid[c.y][c.x]=c;
        }
        for(Cell c:cells)for(int d=0;d<4;d++){
            Cell n=at(c.x+DX[d],c.y+DY[d]);int local=(d-turn(c.room,p)+4)%4;
            boolean open=n!=null&&(c.room==n.room?c.inside[local]:
                c.port[local]&&n.port[(d+6-turn(n.room,p))%4]);
            c.next[d]=open?n:null;
        }
    }
    Cell at(int x,int y){return x>=0&&y>=0&&x<width&&y<height?grid[y][x]:null;}
    double cellY(Cell c){return level==1&&!c.room.label.isEmpty()?c.room.y+(c.v+slide)%c.room.h:c.y;}
    Cell locate(double x,double y){
        for(Room r:rooms)if(x>=r.x&&x<r.x+r.w&&y>=r.y&&y<r.y+r.h){
            double local=y-r.y-(r.label.isEmpty()?0:slide);
            int v=(int)Math.floor((local%r.h+r.h)%r.h);
            return r.tile[v][(int)x-r.x];
        }
        return null;
    }
    void slideTo(double value){
        slide=(value%height+height)%height;
        for(Cell c:cells)for(int d=0;d<4;d++){
            int u=c.u+DX[d],v=c.v+DY[d];
            if(u>=0&&u<c.room.w&&v>=0&&v<c.room.h)c.next[d]=c.inside[d]?c.room.tile[v][u]:null;
            else{
                c.next[d]=null;
                if(c.room.label.isEmpty()&&d%2==1){
                    Cell n=at(c.x+DX[d],c.y+DY[d]);
                    if(n!=null&&c.port[d]&&n.port[(d+2)%4])c.next[d]=n;
                    continue;
                }
                double y=cellY(c)+.5;
                if(!c.port[d]||d%2!=0||y<0||y>=height)continue;
                Cell n=locate(c.x+.5+DX[d],y);
                if(n!=null&&n.room!=c.room&&n.port[(d+2)%4]&&Math.abs(cellY(n)-cellY(c))<.32)c.next[d]=n;
            }
        }
    }
    List<java.awt.geom.Rectangle2D.Double> walls(){
        return walls(false);
    }
    List<java.awt.geom.Rectangle2D.Double> walls(boolean movingOnly){
        List<java.awt.geom.Rectangle2D.Double> result=new ArrayList<>();
        double half=.077/2;
        for(Cell c:cells)for(int d=0;d<4;d++){
            if(movingOnly&&c.room.label.isEmpty())continue;
            if(c.inside[d]||c.port[d])continue;
            double x=c.x,y=c.room.y+c.v+(c.room.label.isEmpty()?0:slide);
            for(int repeat=-1;repeat<=0;repeat++){
                if(c.room.label.isEmpty()&&repeat<0)continue;
                double b=y+repeat*c.room.h;
                if(b+1<c.room.y||b>c.room.y+c.room.h)continue;
                double wx=x+(d==0?1:0),wy=b+(d==1?1:0);
                result.add(new java.awt.geom.Rectangle2D.Double(wx-half,wy-half,d%2==0?2*half:1+2*half,d%2==0?1+2*half:2*half));
            }
        }
        return result;
    }
    static int degree(Cell c){int n=0;for(Cell v:c.next)if(v!=null)n++;return n;}
    static List<Cell> path(Cell from,Cell to,Cell avoid){
        Map<Cell,Cell> prev=new HashMap<>();ArrayDeque<Cell> q=new ArrayDeque<>();q.add(from);prev.put(from,null);
        while(!q.isEmpty()){
            Cell c=q.remove();
            if(c==to){LinkedList<Cell> route=new LinkedList<>();while(c!=null){route.addFirst(c);c=prev.get(c);}return route;}
            for(Cell n:c.next)if(n!=null&&n!=avoid&&!prev.containsKey(n)){prev.put(n,c);q.add(n);}
        }
        return Collections.emptyList();
    }
}
