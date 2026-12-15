package abc;
import java.awt.*;import java.awt.image.*;import javax.imageio.ImageIO;import java.nio.file.*;
public class AnimationStore31 {
    static void ok(boolean x,String s){if(!x)throw new AssertionError(s);}
    static void save(Game game,Path p)throws Exception{BufferedImage im=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();game.paint(g);g.dispose();ImageIO.write(im,"png",p.toFile());}
    public static void main(String[] args)throws Exception{
        Path out=Paths.get(args[0]);Files.createDirectories(out);System.setProperty("planalto.profile",out.resolve("perfil-teste.properties").toString());Files.deleteIfExists(Paths.get(System.getProperty("planalto.profile")));
        Game game=new Game();game.setSize(Game.W,Game.H);game.act(2);ok(game.page==Game.Page.WARDROBE,"Loja acessível no menu");save(game,out.resolve("Loja-3.1.png"));
        game.act(106);ok(game.candidate==6,"Selecionar Dilma na loja");game.act(21);game.act(7);ok(!game.profile.owns(6,1),"Sem saldo não compra");
        game.profile.data.setProperty("coins","1000");game.act(7);ok(game.shopConfirm,"Confirmação de compra");game.act(7);ok(game.profile.owns(6,1)&&game.profile.coins()==920,"Compra desconta preço uma vez");game.act(7);ok(game.profile.outfit(6)==1&&game.profile.coins()==920,"Equipar não cobra novamente");
        Profile reloaded=new Profile(game.profile.file);ok(reloaded.owns(6,1)&&reloaded.outfit(6)==1&&reloaded.coins()==920,"Persistência da loja");
        int loaded=0;for(String key:VideoSprites.INDEX.stringPropertyNames()){
            String[] parts=key.split("\\.");VideoSprites.Clip clip=VideoSprites.clip(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]),Integer.parseInt(parts[2]));
            ok(clip.frames.length>1,"Ciclo não é imagem estática");loaded++;
        }
        ok(loaded>=3,"Inclui personagens além de Flávio e Putin");
        game.act(106);game.act(20);game.act(7);game.previewRun=true;game.uiTime=.15;save(game,out.resolve("Dilma-na-Loja-3.1.png"));
        game.start(0);game.banter.enabled=false;game.race.countdown=0;
        for(int i=0;i<35;i++)game.advance(1./60);save(game,out.resolve("Jogo-3.1.png"));
        System.out.println("AnimationStore31 OK: "+loaded+" ciclos carregados; loja compra/equipa/persiste; telas renderizadas pelo jogo.");System.exit(0);
    }
}
