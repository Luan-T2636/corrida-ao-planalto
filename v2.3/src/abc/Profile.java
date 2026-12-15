package abc;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Local prototype progress. Purchases are persisted before the UI reports success. */
final class Profile {
    static final String[] OUTFITS={"Original","Camisa casual","Paletó de gala","Roupa de praia"};
    static final int[] PRICES={0,80,120,180};
    final Path file;
    final Properties data=new Properties();
    String message="";
    Profile(){this(Paths.get(System.getProperty("planalto.profile",
        Paths.get(System.getProperty("user.home"),".corrida-ao-planalto","perfil.properties").toString())));}
    Profile(Path file){
        this.file=file;
        if(Files.isRegularFile(file))try(InputStream in=Files.newInputStream(file)){data.load(in);}
        catch(IOException e){message="Não foi possível ler o perfil salvo.";}
    }
    int number(String key,int fallback,int max){
        try{return Math.max(0,Math.min(max,Integer.parseInt(data.getProperty(key,""+fallback))));}
        catch(NumberFormatException e){return fallback;}
    }
    int coins(){return number("coins",0,100000000);}
    int character(){int who=number("character",0,ElectionTheme.PEOPLE.length-1);return ElectionTheme.playable(who)?who:0;}
    int outfit(int who){int n=number("outfit."+who,0,3);return owns(who,n)?n:0;}
    boolean owns(int who,int item){return item==0||Boolean.parseBoolean(data.getProperty("owned."+who+"."+item,"false"));}
    boolean choose(int who){
        if(!ElectionTheme.playable(who))return false;
        Properties next=copy();next.setProperty("character",""+who);return commit(next);
    }
    boolean purchaseOrEquip(int who,int item){
        return transact(who,item,true);
    }
    boolean purchase(int who,int item){
        return transact(who,item,false);
    }
    private boolean transact(int who,int item,boolean equip){
        if(!ElectionTheme.playable(who)||item<0||item>=PRICES.length)return false;
        Properties next=copy();
        if(!owns(who,item)){
            if(coins()<PRICES[item]){message="Faltam "+(PRICES[item]-coins())+" moedas para esta roupa.";return false;}
            next.setProperty("coins",""+(coins()-PRICES[item]));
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
