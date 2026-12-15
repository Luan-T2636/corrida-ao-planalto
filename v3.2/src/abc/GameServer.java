package abc;

import java.net.*;
import java.util.*;

/** Dedicated TCP launcher: one server process and two or three player computers. */
public final class GameServer {
    public static void main(String[] args)throws Exception {
        final int port;
        try {
            if(args.length>1)throw new IllegalArgumentException();
            port=args.length==0?Net.PORT:Integer.parseInt(args[0]);
            if(port<1||port>65535)throw new IllegalArgumentException();
        } catch(IllegalArgumentException e) {
            System.err.println("Uso: abc.GameServer [porta TCP de 1 a 65535]. Padrão: "+Net.PORT);
            System.exit(1);return;
        }
        final Net.Server server;
        try {server=new Net.Server(port);}
        catch(java.io.IOException e) {
            System.err.println("Não foi possível abrir a porta TCP "+port+": "+e.getMessage());
            System.err.println("Feche outro servidor nesta porta ou escolha outra porta.");
            System.exit(1);return;
        }
        Runtime.getRuntime().addShutdownHook(new Thread(server::close));
        System.out.println("Corrida ao Planalto | protocolo "+Net.PROTOCOL+" | TCP "+server.port());
        System.out.println("Servidor dedicado: não ocupa vaga. Conecte 2 ou 3 jogadores; as outras vagas são bots.");
        System.out.println("Neste computador: 127.0.0.1:"+server.port());
        printAddresses(server.port());
        System.out.println("Nos outros PCs, use um dos IPv4 LAN acima, nunca 127.0.0.1.");
        System.out.println("Mesma rede Wi-Fi/cabo; permita Java/TCP "+server.port()+" no firewall da rede privada.");
        System.out.println("Abra 2-JOGADOR.bat e informe IP:porta. O primeiro jogador escolhe a pista e inicia.");
        System.out.println("Se ele sair, o jogador conectado de menor vaga assume. Ctrl+C encerra o servidor.");
        while(!server.closed)Thread.sleep(500);
    }
    static void printAddresses(int port) {
        boolean found=false;
        try {
            Enumeration<NetworkInterface> interfaces=NetworkInterface.getNetworkInterfaces();
            while(interfaces!=null&&interfaces.hasMoreElements()) {
                NetworkInterface n=interfaces.nextElement();if(!n.isUp()||n.isLoopback())continue;
                Enumeration<InetAddress> addresses=n.getInetAddresses();
                while(addresses.hasMoreElements()) {
                    InetAddress a=addresses.nextElement();
                    if(a instanceof Inet4Address&&!a.isLoopbackAddress()&&!a.isLinkLocalAddress()) {
                        System.out.println("IPv4 LAN ["+n.getDisplayName()+"]: "+a.getHostAddress()+":"+port);found=true;
                    }
                }
            }
        } catch(SocketException e) {System.out.println("Não foi possível listar os endereços: "+e.getMessage());}
        if(!found)System.out.println("Nenhum IPv4 LAN ativo. Conecte a rede e consulte ipconfig no Windows.");
    }
}
