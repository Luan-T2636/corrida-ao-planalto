package abc;

/** Regression: host departure, retained terminal state, and rematch under backlog. */
public class NetworkLifecycleCheck {
    public static void main(String[] args)throws Exception {
        try(Net.Server s=new Net.Server(0)) {
            Net.Client a=new Net.Client("127.0.0.1",s.port(),0,0);
            NetworkCheck.await(()->a.lobby.count==1,a);
            Net.Client b=new Net.Client("127.0.0.1",s.port(),1,0);
            NetworkCheck.await(()->b.lobby.count==2,a,b);
            Net.Client c=new Net.Client("127.0.0.1",s.port(),2,0);
            try {
                NetworkCheck.await(()->c.lobby.count==3,a,b,c);
                a.close();NetworkCheck.await(()->b.lobby.count==2,b,c);
                b.start(0);
                NetworkCheck.await(()->b.race!=null&&c.race!=null,b,c);
                String old=b.match;
                // Hold a client unpumped while the server reaches its normal time limit.
                synchronized(s){s.race.time=601;}
                NetworkCheck.await(()->b.race.done&&!b.lobby.playing,b);
                if(!b.race.done)throw new AssertionError("Terminal snapshot lost");
                // The delayed client must expose the old result to Game before the rematch.
                b.start(1);
                NetworkCheck.await(()->!b.match.equals(old)&&b.race.map.level==1,b);
                NetworkCheck.await(()->c.race.done,c);
                if(!c.match.equals(old))throw new AssertionError("Delayed result skipped before rematch");
                NetworkCheck.await(()->c.race.map.level==1,b,c);
                if(b.race.done||c.race.done)throw new AssertionError("Old terminal state applied to rematch");
                c.close();NetworkCheck.await(()->b.lobby.count==1,b);
                synchronized(s){s.race.time=601;}
                NetworkCheck.await(()->b.race.done&&!b.lobby.playing,b);
                String previous=b.match;b.start(2);Thread.sleep(350);b.pump();
                if(!b.match.equals(previous))throw new AssertionError("Single player started a race");
            } finally {a.close();b.close();c.close();}
        }
        System.out.println("OK: host departure, terminal delivery, rematch and minimum two players.");
    }
}
