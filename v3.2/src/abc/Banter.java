package abc;

import java.net.URL;
import java.io.File;
import java.util.Random;
import javax.sound.sampled.*;

/** Fictional dialogue observes race events without changing the simulation. */
final class Banter {
    static final String[][] BEHIND={
        {"Companheiro, esse atalho não estava no combinado!","Ah, tá roubando... minha posição!","Espera aí: ainda tem muita corrida pela frente!"},
        {"Isso aí é corrida ou pegadinha, pô?","Ah, tá roubando... minha posição!","Passou de mim? Eu volto na próxima curva!"},
        {"Calma. Preciso administrar a ansiedade... e achar a saída.","Minha mente está no pódio. Meu corpo ficou lá atrás.","Vou ressignificar essa ultrapassagem. Depois eu alcanço."},
        {"Eu tinha um plano. A parede discordou.","Anota aí: esse atalho entrou no meu próximo plano.","Estou atrás por estratégia. Só falta descobrir qual."},
        {"A disputa continua no próximo corredor."},
        {"Esse atalho vai ser enorme. Assim que eu encontrar.","A melhor curva da corrida ainda está por vir!"},
        {"Atrás da curva tem outra curva. E eu vou passar pelas duas!","Vamos dobrar a meta... de achar a saída!"},
        {"Eu estava seguindo o mapa. O mapa mudou de ideia.","Na próxima reta eu recupero essa posição!"},
        {"A estratégia era simples. O labirinto complicou.","Vou reorganizar a rota e alcançar vocês."},
        {"Planejei três curvas à frente. Esqueci desta aqui.","Paciência. Cada corredor é um novo caminho."}
    };
    static final String[][] FALL={
        {"Esse piso me pegou de surpresa, companheiro!","Vou voltar ao checkpoint e reorganizar a campanha."},
        {"Pô! Agora até o chão resolveu me derrubar?","Eu vi essa armadilha. Vi tarde, mas vi!"},
        {"Respira. O checkpoint também é uma oportunidade.","Não perdi o caminho. Ganhei uma pausa para refletir."},
        {"O plano B era não cair. Vamos ao plano C.","Voltei ao começo desse trecho. É uma revisão estratégica."},
        {"Retorno autorizado ao checkpoint."},
        {"Esse buraco não estava no meu grande plano!","Vou voltar ao checkpoint com uma rota melhor."},
        {"O chão abriu uma oportunidade. Não era essa que eu queria!","Agora eu sei onde não pisar."},
        {"Esse espinho apareceu sem marcar hora!","Recalculando a campanha e o caminho."},
        {"O plano não previa esse buraco.","Recuar ao checkpoint também faz parte da corrida."},
        {"Um passo de cada vez. Menos naquele quadrado.","Aprendi o desvio. Agora vamos tentar outra vez."}
    };
    static final String[][] MOTION={
        {"Determino a virada do percurso!","Fica suspenso o caminho reto!","Atenção: novo entendimento dos corredores!"},
        {"O cenário segue em movimento. Não cabe ficar parado!","A esteira não espera o fim do discurso!"},
        {"Recurso recebido. Módulos reposicionados!","Defiro a troca. O atalho fica por sua conta!","Nova decisão: invertam os setores!"}
    };
    String line="",event="start";
    int speaker=4,voiceIndex;
    double until,nextAt,nextMotion;
    boolean enabled=true;
    private final int[] falls=new int[4],ranks=new int[4];
    private double previousAnimation=-1;
    private boolean ended;
    private Random random=new Random(67);
    private Clip clip;
    private int viewer;
    void reset(Race r){
        reset(r,0);
    }
    void reset(Race r,int viewer){
        this.viewer=viewer;
        closeClip();random=new Random(67+r.map.level);ended=false;previousAnimation=-1;
        for(int i=0;i<4;i++){falls[i]=r.racers[i].falls;ranks[i]=i;}
        Race.Pilot[] order=r.standings();for(int i=0;i<order.length;i++)ranks[order[i].id]=i;
        nextMotion=12;nextAt=0;
        say(r,r.characters[viewer],"start",0,"A corrida começou. Agora é encontrar o caminho!");
    }
    void toggle(){enabled=!enabled;closeClip();}
    boolean visible(Race r){return enabled&&!line.isEmpty()&&r.time<until;}
    void update(Race r){
        Race.Pilot[] order=r.standings();
        boolean moving=r.animation>=0&&previousAnimation<0;
        if(r.racers[viewer].finish>=0&&!ended){
            ended=true;
            say(r,r.characters[viewer],"finish",r.racers[viewer].place==1?0:1,
                r.racers[viewer].place==1?"Cheguei! A campanha agora é pelo próximo labirinto!":"Cheguei. Vou pedir a recontagem... das curvas!");
        }else if(enabled&&r.countdown<=0&&r.time>=nextAt){
            int fallen=-1,overtaken=-1;
            for(int i=0;i<4;i++)if(r.racers[i].falls>falls[i]){fallen=i;break;}
            for(int i=0;i<order.length;i++)if(i>ranks[order[i].id]&&order[i].finish<0&&!order[i].eliminated)overtaken=order[i].id;
            if(fallen>=0&&r.security!=null)pick(r,r.characters[fallen],"capture",new String[]{"Meu nome estava na lista! Em alguma lista...", "Acesso negado? Vou tentar a outra entrada!"});
            else if(fallen>=0)pick(r,r.characters[fallen],r.map.mines!=null?"mine":"fall",r.map.mines!=null?new String[]{"Explodiu! Agora esse caminho está livre para todo mundo.","De volta ao checkpoint. Vou lembrar dessa bifurcação!"}:FALL[r.characters[fallen]]);
            else if((moving||r.map.level==1)&&r.time>=nextMotion){pick(r,r.characters[viewer],"motion"+r.map.level,new String[]{"O caminho virou. Minha posição também?","Até o corredor mudou de ideia!"});nextMotion=r.time+18;}
            else if(overtaken>=0)pick(r,r.characters[overtaken],"behind",BEHIND[r.characters[overtaken]]);
            else if(r.time>=nextAt+9){
                int last=order[order.length-1].id;
                if(r.racers[last].finish<0&&!r.racers[last].eliminated)pick(r,r.characters[last],"behind",BEHIND[r.characters[last]]);
            }
        }
        for(int i=0;i<4;i++)falls[i]=r.racers[i].falls;
        for(int i=0;i<order.length;i++)ranks[order[i].id]=i;
        previousAnimation=r.animation;
    }
    private void pick(Race r,int who,String kind,String[] choices){int n=random.nextInt(choices.length);say(r,who,kind,n,choices[n]);}
    void say(Race r,int who,String kind,int n,String message){
        speaker=who;event=kind;voiceIndex=n;line=message;until=r.time+5.8;nextAt=r.time+8;
        if(enabled)playOptionalVoice();
    }
    private void closeClip(){if(clip!=null){clip.stop();clip.close();clip=null;}}
    void pause(){closeClip();}
    private void playOptionalVoice(){
        closeClip();String name="vozes/"+speaker+"-"+event+"-"+voiceIndex+".wav";
        URL url=Banter.class.getResource("/"+name);
        try{
            if(url==null){File file=new File("resources",name);if(!file.isFile())return;url=file.toURI().toURL();}
            try(AudioInputStream input=AudioSystem.getAudioInputStream(url)){
                clip=AudioSystem.getClip();clip.open(input);clip.start();
            }
        }catch(Exception ignored){closeClip();} // Captions still work without a device or voice pack.
    }
}
