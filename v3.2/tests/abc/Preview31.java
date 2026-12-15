package abc;
import java.awt.*;import java.awt.event.KeyEvent;import java.awt.image.*;import java.nio.file.*;import javax.imageio.ImageIO;
/** Scripted inputs and real simulation/rendering; no generated screenshots. */
public class Preview31 {
    static void save(Game game,Path path)throws Exception{BufferedImage im=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();game.paint(g);g.dispose();ImageIO.write(im,"png",path.toFile());}
    public static void main(String[] args)throws Exception{
        Path out=Paths.get(args[0]);Files.createDirectories(out.resolve("frames"));System.setProperty("planalto.profile",out.resolve("perfil-preview.properties").toString());System.setProperty("planalto.testMode","true");
        Game game=new Game();game.setSize(Game.W,Game.H);game.act(2);game.act(106);game.act(20);game.act(7);game.previewRun=true;game.uiTime=.12;save(game,out.resolve("Loja-Dilma-3.1.png"));
        game.act(109);game.act(21);game.act(7);game.uiTime=.2;save(game,out.resolve("Loja-Xi-3.1.png"));
        game.profile.choose(6);game.seeds[0]=91;game.start(0);game.banter.enabled=false;game.race.countdown=0;
        int[] cast={6,9,7,8};int[] clothes={0,1,1,1};System.arraycopy(cast,0,game.race.characters,0,4);System.arraycopy(clothes,0,game.outfits,0,4);
        for(int frame=0;frame<84;frame++){
            game.held.clear();game.held.add(frame%36<10?KeyEvent.VK_DOWN:frame%36<28?KeyEvent.VK_RIGHT:KeyEvent.VK_UP);
            game.advance(1./12);save(game,out.resolve("frames").resolve(String.format(java.util.Locale.ROOT,"%03d.png",frame)));
        }
        save(game,out.resolve("Corrida-3.1.png"));game.disconnect();System.out.println("Preview31: 84 quadros do renderizador real com entradas roteirizadas, loja e simulação.");System.exit(0);
    }
}
