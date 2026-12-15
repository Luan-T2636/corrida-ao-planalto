package abc;
import java.awt.Graphics2D;
/** Shared route from legacy map drawing to the themed world renderer. */
final class StoryEnvironment {
 static void map(Graphics2D g,Track t,double animation){StageScenery.drawMap(g,t,animation);}
}
