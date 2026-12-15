package abc;

/** Optional dedicated launcher, preserving the professor's server + clients workflow. */
public final class GameServer {
    public static void main(String[] args)throws Exception{
        int port=args.length>0?Integer.parseInt(args[0]):Net.PORT;
        Net.Server server=new Net.Server(port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::close));
        System.out.println("Corrida ao Planalto 2.2 | TCP "+server.port()+" | até 3 pessoas e um bot");
        while(!server.closed)Thread.sleep(500);
    }
}
