package abc;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.*;

/** Solo campaign controller. Racing and network simulation remain independent. */
final class Story {
 static final boolean TEST_ALL_CHAPTERS=true;
 final Game g; boolean active,paused; int chapter,unlocked,scene,shot,winner,captionSize=25;double elapsed;
 long seed;int[] cast=new int[4];
 Story(Game g){this.g=g;chapter=g.profile.number("story.chapter",0,15);unlocked=g.profile.number("story.unlocked",0,14);try{scene=Math.max(-1,Math.min(15,Integer.parseInt(g.profile.data.getProperty("story.pending","0"))));}catch(Exception e){scene=0;}winner=g.profile.number("story.winner",0,9);
  try{seed=Long.parseLong(g.profile.data.getProperty("story.seed","0"));}catch(Exception e){seed=0;}
  boolean[] used=new boolean[10];boolean migrated=false;
  int oldWinner=winner;for(int i=0;i<4;i++){cast[i]=g.profile.number("story.cast."+i,i,9);if(ElectionTheme.playable(cast[i])&&!used[cast[i]])used[cast[i]]=true;else cast[i]=-1;}
  for(int i=0;i<4;i++)if(cast[i]<0){int who=i==0?g.profile.racingCharacter():ElectionTheme.freeCharacter(used,false);if(used[who])who=ElectionTheme.freeCharacter(used,false);cast[i]=who;used[who]=true;if(oldWinner==4)winner=who;migrated=true;}
  if(migrated&&seed!=0)save();
 }
 boolean save(){return g.profile.saveStory(chapter,unlocked,seed,cast,scene,winner);}
 void fresh(){seed=new Random().nextLong();if(seed==0)seed=1;cast=new Race(0,seed,g.profile.racingCharacter()).characters.clone();chapter=unlocked=scene=0;winner=cast[0];if(save())cinema(0);}
 void resume(){if(seed==0){fresh();return;}active=true;if(scene>=0)cinema(scene);else if(chapter<15)startChapter();else cinema(15);}
 void cinema(int n){active=true;scene=n;shot=0;elapsed=0;paused=false;g.change(Game.Page.CINEMA);}
 void startChapter(){if(chapter>=15){cinema(15);return;}active=true;scene=-1;if(!save()){g.change(Game.Page.STORY_MENU);return;}
  int lv=StoryData.LEVELS[chapter];g.start(lv);active=true;
  g.race=new Race(lv,seed+chapter*7919L,cast[0]);System.arraycopy(cast,0,g.race.characters,0,4);StageScenery.apply(g.race.map,chapter);
  Arrays.fill(g.outfits,0);g.outfits[0]=g.profile.outfit(cast[0]);g.banter.reset(g.race,0);
 }
 void complete(){if(g.race.racers[0].finish<0){startChapter();return;}
  Race.Pilot[] ranking=g.race.standings();winner=g.race.characters[ranking[0].id];
  int old=chapter,oldUnlocked=unlocked;chapter++;unlocked=Math.min(14,Math.max(unlocked,chapter));scene=chapter;
  if(!save()){chapter=old;unlocked=oldUnlocked;return;}cinema(scene);
 }
 void endScene(){int pending=scene;scene=-1;if(!save()){scene=pending;shot=StoryData.LINES[scene].length-1;elapsed=0;paused=true;return;}if(chapter>=15){active=false;g.change(Game.Page.STORY_MENU);}else startChapter();}
 void advance(double dt){if(paused)return;elapsed+=dt;if(elapsed>=StoryData.DURATIONS[scene][shot])nextShot();}
 void nextShot(){elapsed=0;shot++;if(shot>=StoryData.LINES[scene].length)endScene();}
 void action(int id){if(id==0)paused=!paused;else if(id==1)nextShot();else if(id==2)endScene();else if(id==3){save();g.menu();}else if(id==4)captionSize=Math.min(30,captionSize+2);else if(id==5)captionSize=Math.max(18,captionSize-2);}
 void key(int key){if(key==KeyEvent.VK_SPACE||key==KeyEvent.VK_P)paused=!paused;else if(key==KeyEvent.VK_ENTER||key==KeyEvent.VK_RIGHT)nextShot();else if(key==KeyEvent.VK_ESCAPE)paused=true;else if(key==KeyEvent.VK_S)endScene();}
 void menuAction(int id){if(id==0)resume();else if(id==1){if(seed==0||GraphicsEnvironment.isHeadless()||javax.swing.JOptionPane.showConfirmDialog(g,"Reiniciar somente os capítulos? Moedas e roupas serão mantidas.","Nova história",javax.swing.JOptionPane.YES_NO_OPTION)==0)fresh();}
  else if(id==2){active=false;g.change(Game.Page.MENU);}else if(id==3)g.menu();else if(id==19){g.rosterReturn=Game.Page.STORY_MENU;g.change(Game.Page.CHARACTERS);}else if(id>=4&&id<19&&(TEST_ALL_CHAPTERS||id-4<=unlocked)){
   if(seed==0){seed=new Random().nextLong();if(seed==0)seed=1;cast=new Race(0,seed,g.profile.racingCharacter()).characters.clone();winner=cast[0];}
   chapter=id-4;scene=-1;startChapter();}}
 void drawMenu(Graphics2D z){g.mast(z,"VERSÃO 3.2  /  SOLO");Game.text(z,"Fora da agenda",42,112,44,true,Game.NAVY);
  Game.text(z,"TESTE: TODAS AS FASES LIBERADAS • História: "+ElectionTheme.PEOPLE[seed==0?g.profile.racingCharacter():cast[0]]+" • Novo jogo e Arcade: "+ElectionTheme.PEOPLE[g.profile.racingCharacter()]+"",44,145,19,false,Game.MUTED);
  g.button(z,seed==0?"COMEÇAR HISTÓRIA":"CONTINUAR",43,170,275,true);g.button(z,"NOVA CAMPANHA",335,170,270,false);g.button(z,"ARCADE LIVRE",622,170,260,false);g.button(z,"MENU",900,170,220,false);
  for(int i=0;i<15;i++){int x=43+(i%4)*326,y=238+(i/4)*104;boolean open=TEST_ALL_CHAPTERS||seed!=0&&i<=unlocked;
   Game.fill(z,open?Game.WHITE:Game.LINE,x,y,307,89);Game.text(z,String.format(Locale.ROOT,"%02d  %s",i+1,open?"TESTE LIVRE":"BLOQUEADO"),x+12,y+24,12,true,open?Game.BLUE:Game.MUTED);
   wrap(z,StoryData.TITLES[i],x+12,y+48,280,18,18,Game.NAVY);g.hits.add(new Rectangle(x,y,307,89));}
  g.button(z,"CORREDOR",1136,170,182,false);
  Game.text(z,chapter>=15?"História concluída. Repita capítulos ou busque a faixa na final.":"O progresso salva entre capítulos. Sair durante uma corrida reinicia esse capítulo.",44,700,17,false,Game.MUTED);
  if(!g.profile.message.isEmpty())Game.text(z,g.profile.message,44,733,16,true,Game.BLUE);
 }
 String dialogue(){String s=StoryData.LINES[scene][shot];if(scene==15&&shot==1)s=winner==cast[0]?"P: Deu trabalho achar a saída. Mas achei.":"P: Hoje a faixa foi por outro caminho. Eu volto para buscar.";
  s=s.replace("CENTRAL:","Alexandre:").replace("CENTRAL, pelo comunicador:","Alexandre, pelo comunicador:");
  s=s.replace("{NOME_DO_VENCEDOR}",ElectionTheme.PEOPLE[winner]);for(int i=3;i>=0;i--)s=s.replace(i==0?"P:":"R"+i+":",ElectionTheme.shortName(cast[i])+":");return s;
 }
 void draw(Graphics2D z){int c=scene==0?0:Math.min(14,scene-1);g.mast(z,"HISTÓRIA   /   CENA "+String.format(Locale.ROOT,"%02d",scene));
  Game.text(z,scene==0?"A faixa e o convite":StoryData.TITLES[c],44,106,32,true,Game.NAVY);
  CinemaDirector.draw(z,this);
  int lead=0;for(int i=0;i<4;i++)if(cast[i]==winner)lead=i;
  for(int i=0;i<4;i++){double x=300+i*250+Math.sin(g.uiTime*1.2+i)*5-110*Math.max(0,1-elapsed/2.5);double y=384+Math.sin(g.uiTime*2+i)*2;
   if(scene==15&&shot==0){x=i==lead?680:new int[]{200,1005,1190}[i<lead?i:i-1];y=i==lead?390:370;}
   g.screens.runner(z,cast[i],i==0?g.profile.outfit(cast[0]):0,x,y,scene==15&&shot==0&&i==lead?185:shot%3==1&&i==0?174:150,elapsed<2.5);
   ElectionTheme.name(z,cast[i],(int)x-60,488,16,true,Game.NAVY);}
  Game.fill(z,Game.NAVY,42,518,1276,139);
  boolean presenter=dialogue().startsWith("Alexandre");
  if(presenter){ReferenceArt.fit(z,ReferenceArt.sprite(4,0),58,526,87,122);}
  wrap(z,dialogue(),presenter?159:65,552,presenter?1135:1220,captionSize,captionSize+4,Game.WHITE);
  Game.text(z,(shot+1)+" / "+StoryData.LINES[scene].length+(paused?"  •  PAUSADO":"  •  Legendas ativadas"),44,688,15,true,Game.MUTED);
  g.button(z,paused?"RETOMAR":"PAUSAR",43,705,210,true);g.button(z,"PRÓXIMO PLANO",270,705,270,false);g.button(z,"PULAR CENA",557,705,240,false);g.button(z,"SALVAR E MENU",814,705,260,false);g.button(z,"A+",1091,705,95,false);g.button(z,"A-",1203,705,95,false);
 }
 static void wrap(Graphics2D z,String s,int x,int y,int width,int size,int line,Color color){z.setFont(new Font("SansSerif",Font.PLAIN,size));String row="";for(String word:s.split(" ")){if(z.getFontMetrics().stringWidth(row+word)>width&&!row.isEmpty()){Game.text(z,row,x,y,size,false,color);row="";y+=line;}row+=word+" ";}if(!row.isEmpty())Game.text(z,row,x,y,size,false,color);}
}
