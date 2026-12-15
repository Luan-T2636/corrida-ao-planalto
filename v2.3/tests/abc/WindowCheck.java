package abc;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Real Swing window and OS mouse/keyboard smoke test on a graphical display. */
public class WindowCheck {
    static Game game;static JFrame frame;static Robot robot;
    static void check(boolean yes,String message){if(!yes)throw new AssertionError(message);}
    static void click(int id)throws Exception{
        final Point[] target={null};
        SwingUtilities.invokeAndWait(()->{
            Rectangle r=game.hits.get(id);Point p=game.getLocationOnScreen();double s=game.scale();
            target[0]=new Point(p.x+(int)((game.getWidth()-Game.W*s)/2+(r.x+r.width*.5)*s),p.y+(int)((game.getHeight()-Game.H*s)/2+(r.y+r.height*.5)*s));
        });
        robot.mouseMove(target[0].x,target[0].y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);robot.waitForIdle();robot.delay(180);
    }
    public static void main(String[] args)throws Exception{
        Path dir=Paths.get(args[0]);Files.createDirectories(dir);System.setProperty("planalto.profile",dir.resolve("window-profile.properties").toString());
        Game.main(new String[0]);
        try{
            for(int i=0;i<100&&frame==null;i++){
                SwingUtilities.invokeAndWait(()->{for(Window w:Window.getWindows())if(w instanceof JFrame&&w.isVisible()){frame=(JFrame)w;game=(Game)frame.getContentPane();}});
                Thread.sleep(30);
            }
            check(frame!=null,"Game window opened");robot=new Robot();robot.setAutoDelay(35);robot.delay(400);
            check(frame.getTitle().contains("2.2"),"Correct window version");
            click(2);check(game.page==Game.Page.WARDROBE,"Mouse opens store");
            click(17);check(game.page==Game.Page.CHARACTERS,"Mouse opens roster");
            ImageIO.write(robot.createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize())),"png",dir.resolve("01-janela-personagens.png").toFile());
            click(8);check(game.candidate==9&&game.page==Game.Page.WARDROBE,"Mouse selects Xi Jinping");
            click(9);click(0);click(3);check(game.page==Game.Page.RACE&&game.race.characters[0]==9,"Mouse starts race with Xi");
            robot.delay(3200);double before=game.race.racers[0].travel;
            int direction=0;Track.Cell start=game.race.racers[0].cell;for(int d=0;d<4;d++)if(start.next[d]!=null){direction=d;break;}
            int key=new int[]{KeyEvent.VK_RIGHT,KeyEvent.VK_DOWN,KeyEvent.VK_LEFT,KeyEvent.VK_UP}[direction];
            robot.keyPress(key);robot.delay(250);robot.keyRelease(key);robot.waitForIdle();
            check(game.race.racers[0].travel>before,"Keyboard moves player in real window");
            ImageIO.write(robot.createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize())),"png",dir.resolve("02-janela-corrida.png").toFile());
            robot.keyPress(KeyEvent.VK_P);robot.keyRelease(KeyEvent.VK_P);robot.delay(180);check(game.page==Game.Page.PAUSE,"Keyboard pauses");
            robot.keyPress(KeyEvent.VK_P);robot.keyRelease(KeyEvent.VK_P);robot.delay(180);check(game.page==Game.Page.RACE,"Keyboard resumes");
            System.out.println("OK: janela Swing 2.2, mouse na loja e na seleção, Xi na corrida, movimento por teclado e pausa.");
        }catch(Throwable failure){failure.printStackTrace();System.exit(1);}
        finally{SwingUtilities.invokeAndWait(()->{if(game!=null)game.disconnect();if(frame!=null)frame.dispose();});}
        System.exit(0);
    }
}
