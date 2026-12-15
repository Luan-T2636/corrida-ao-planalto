package abc;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Local prototype progress. Purchases are persisted before the UI reports success. */
final class Profile {
    final Path file;
    final Properties data=new Properties();
    String message="";
    Profile(){this(Paths.get(System.getProperty("planalto.profile",
        Paths.get(System.getProperty("user.home"),".corrida-ao-planalto","perfil.properties").toString())));}
    Profile(Path file){
        this.file=file;
        if(Files.isRegularFile(file))try(InputStream in=Files.newInputStream(file)){data.load(in);}
        catch(IOException e){message="Não foi possível ler o perfil salvo.";}
        if(!data.isEmpty()&&!"2.5".equals(data.getProperty("catalog"))){
            Properties next=copy();
            for(int who=0;who<10;who++)if(Outfits.count(who)==5&&Boolean.parseBoolean(data.getProperty("owned."+who+".5","false"))){
                next.setProperty("owned."+who+".4","true");
                if("5".equals(data.getProperty("outfit."+who)))next.setProperty("outfit."+who,"4");
            }
            next.setProperty("catalog","2.5");commit(next);
        }
    }
    int number(String key,int fallback,int max){
        try{return Math.max(0,Math.min(max,Integer.parseInt(data.getProperty(key,""+fallback))));}
        catch(NumberFormatException e){return fallback;}
    }
    int coins(){return number("coins",0,100000000);}
    int character(){int who=number("character",0,ElectionTheme.PEOPLE.length-1);return ElectionTheme.catalogCharacter(who)?who:0;}
    int racingCharacter(){int who=character();return ElectionTheme.playable(who)?who:number("lastRacer",0,9)==4?0:number("lastRacer",0,9);}
    int outfit(int who){int n=number("outfit."+who,0,Outfits.count(who)-1);return owns(who,n)?n:0;}
    boolean owns(int who,int item){return Outfits.valid(who,item)&&(Boolean.getBoolean("planalto.testMode")||item==0||Boolean.parseBoolean(data.getProperty("owned."+who+"."+item,"false")));}
    boolean choose(int who){
        if(!ElectionTheme.catalogCharacter(who))return false;
        Properties next=copy();next.setProperty("character",""+who);if(ElectionTheme.playable(who))next.setProperty("lastRacer",""+who);return commit(next);
    }
    boolean purchaseOrEquip(int who,int item){
        return transact(who,item,true);
    }
    boolean purchase(int who,int item){
        return transact(who,item,false);
    }
    private boolean transact(int who,int item,boolean equip){
        if(!ElectionTheme.catalogCharacter(who)||!Outfits.valid(who,item))return false;
        int price=Outfits.price(who,item);
        Properties next=copy();
        if(!owns(who,item)){
            if(coins()<price){message="Faltam "+(price-coins())+" moedas para esta roupa.";return false;}
            next.setProperty("coins",""+(coins()-price));
            next.setProperty("owned."+who+"."+item,"true");
        }
        if(equip){next.setProperty("outfit."+who,""+item);next.setProperty("character",""+who);}
        if(!commit(next))return false;
        message=equip?"Roupa equipada em "+ElectionTheme.PEOPLE[who]+".":"Compra concluída! Sua roupa está no guarda-roupa.";return true;
    }
    static int prize(int place){return place==1?120:place==2?80:place==3?50:place==4?30:0;}
    int award(String match,int place){
        int amount=prize(place);
        if(amount==0||match==null||data.containsKey("reward."+match))return 0;
        Properties next=copy();next.setProperty("coins",""+Math.min(100000000L,(long)coins()+amount));
        next.setProperty("reward."+match,""+amount);
        return commit(next)?amount:0;
    }
    boolean saveStory(int chapter,int unlocked,long seed,int[] cast,int scene,int winner){
        Properties next=copy();next.setProperty("story.pending",""+scene);next.setProperty("story.winner",""+winner);next.setProperty("story.chapter",""+chapter);next.setProperty("story.unlocked",""+unlocked);next.setProperty("story.seed",""+seed);
        for(int i=0;i<4;i++)next.setProperty("story.cast."+i,""+cast[i]);return commit(next);
    }
    private Properties copy(){Properties next=new Properties();next.putAll(data);return next;}
    private boolean commit(Properties next){
        Path tmp=null;
        try{
            Path parent=file.toAbsolutePath().getParent();Files.createDirectories(parent);
            tmp=Files.createTempFile(parent,"perfil-",".tmp");
            try(OutputStream out=Files.newOutputStream(tmp)){next.store(out,"Corrida ao Planalto - moedas e roupas");}
            try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
            data.clear();data.putAll(next);message="";return true;
        }catch(IOException e){message="Não foi possível salvar o progresso. A alteração não foi aplicada.";return false;}
        finally{if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}}
    }
}
