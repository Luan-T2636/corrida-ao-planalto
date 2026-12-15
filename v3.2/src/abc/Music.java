package abc;
import javax.sound.sampled.*;import java.awt.GraphicsEnvironment;
/** Original local instrumental loops; missing audio hardware never blocks a race. */
final class Music {
 boolean enabled=true,available=!GraphicsEnvironment.isHeadless(),alert;Clip loop,warning;int level=-1;
 void toggle(){enabled=!enabled;if(!enabled)stop();}
 Clip open(String file)throws Exception{java.net.URL u=Music.class.getResource("/music/"+file+".wav");if(u==null)throw new java.io.IOException("Trilha ausente");try(AudioInputStream in=AudioSystem.getAudioInputStream(u)){Clip clip=AudioSystem.getClip();clip.open(in);if(clip.isControlSupported(FloatControl.Type.MASTER_GAIN))((FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN)).setValue(file.equals("alerta")?-4f:-10f);return clip;}}
 void stop(){if(loop!=null)loop.stop();if(warning!=null)warning.stop();alert=false;}
 void update(Race race){if(!available)return;int selected=race!=null&&race.map.staticVariant()?race.map.level:-1;
  if(!enabled||selected<0||race.done){stop();return;}
  try{
   if(level!=selected||loop==null){stop();if(loop!=null)loop.close();if(warning!=null)warning.close();loop=open(selected==8?"casa-branca":selected==14?"praca":"selva");warning=open("alerta");level=selected;alert=false;}
   boolean next=race.elimination!=null&&race.elimination.warning(race)||race.security!=null&&race.security.chasing(-1)>0;
   if(!loop.isRunning())loop.loop(Clip.LOOP_CONTINUOUSLY);
   if(next&&!alert){warning.setFramePosition(0);if(race.security!=null)warning.start();else warning.loop(Clip.LOOP_CONTINUOUSLY);}else if(!next)warning.stop();alert=next;
  }catch(Exception ex){available=false;stop();System.err.println("Áudio indisponível neste dispositivo: "+ex.getClass().getSimpleName());}
 }
}
