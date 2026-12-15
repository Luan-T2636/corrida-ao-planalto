package abc;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Rendered animation demonstration, not a recording of human gameplay. */
public class AnimationPreview {
    public static void main(String[] args)throws Exception{
        Path root=Paths.get(args[0]);Files.createDirectories(root.resolve("frames"));
        System.setProperty("planalto.profile",root.resolve("preview-profile.properties").toString());
        Game game=new Game();game.setSize(Game.W,Game.H);
        for(int n=0;n<96;n++){
            double time=n/24.;BufferedImage image=new BufferedImage(1100,570,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            Game.fill(g,Game.PAPER,0,0,1100,570);Game.fill(g,Game.NAVY,0,0,1100,49);
            Game.mono(g,"CORRIDA AO PLANALTO  /  ANIMAÇÃO 2.1",35,32,17,Game.WHITE);
            Game.text(g,"Passos, direção e roupas",36,110,36,true,Game.NAVY);
            Game.text(g,"Prévia renderizada dos mesmos personagens usados no jogo.",39,144,18,false,Game.MUTED);
            for(int who=0;who<4;who++){
                int x=144+who*270;Game.fill(g,Game.WHITE,x-116,180,234,302);
                RunnerArt.Pose p=RunnerArt.Pose.preview(time,true);
                int section=n/24;p.facing=section==0?0:section==1?2:section==2?3:1;
                if(section==3){p.effort=0;p.lean=0;}
                Graphics2D body=(Graphics2D)g.create();body.translate(x,352);body.scale(170,170);
                int outfit=who==3?0:who==2&&section>=2?3:who;
                game.runnerArt.draw(body,who,outfit,p,time,section==0?1:0,0,0);body.dispose();
                Game.text(g,ElectionTheme.PEOPLE[who],x-94,457,21,true,Game.NAVY);
            }
            String[] states={"CORRENDO →  •  braços e pernas alternados","← CORRENDO  •  mudança de direção","DE COSTAS  •  orientação no labirinto","PARADO  •  sem correr no lugar"};
            Game.text(g,states[n/24],40,529,20,true,Game.BLUE);g.dispose();
            ImageIO.write(image,"png",root.resolve("frames/"+String.format("%03d",n)+".png").toFile());
        }
        for(Game.Page page:new Game.Page[]{Game.Page.HOME,Game.Page.MENU,Game.Page.WARDROBE,Game.Page.CONNECT}){
            game.page=page;game.shopOutfit=3;game.uiTime=.55;UpdateCheck.paint(game,root,page.name().toLowerCase());
        }
    }
}
