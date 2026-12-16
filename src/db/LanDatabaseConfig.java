package db;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
/** Finds the shared MySQL server on a local IPv4 /24 and persists its address. */
public final class LanDatabaseConfig {
    private static final Path FILE=Paths.get(System.getProperty("user.home"),".pharmastock","server_ip.properties");
    private static volatile String host;
    // Creates lan database config with the supplied values and prepares its required state.
    private LanDatabaseConfig(){}

    // Returns the current host value.
    public static String getHost(){
        if(host!=null)return host;
        String override=System.getProperty("db.host");
        if(override!=null&&!override.isBlank())return host=override.trim();
        // The host laptop should use its own XAMPP instance without scanning the LAN.
        if(Boolean.parseBoolean(System.getProperty("db.server","true"))&&reachable("127.0.0.1"))
            return host="127.0.0.1";
        Properties p=new Properties();
        if(Files.isRegularFile(FILE))try(InputStream in=Files.newInputStream(FILE)){
            p.load(in);String saved=p.getProperty("server_ip","");
            
            if(!saved.isBlank()&&reachable(saved.trim()))return host=saved.trim();
        }catch(IOException ignored){}
        String found=discover();
        if(found!=null)save(found);
        return found==null?"127.0.0.1":(host=found);
    }

    // Saves the supplied values to the configured data store.
    public static synchronized void save(String address){
        try{Files.createDirectories(FILE.getParent());Properties p=new Properties();p.setProperty("server_ip",address);
            try(OutputStream out=Files.newOutputStream(FILE)){p.store(out,"PharmaStock LAN server");}host=address;
        }catch(IOException e){throw new IllegalStateException("Cannot save server_ip.properties",e);}
    }

    // Handles the discover operation for this class.
    public static String discover(){
        ExecutorService pool=Executors.newFixedThreadPool(64);
        CompletionService<String> cs=new ExecutorCompletionService<>(pool);int count=0;
        try{
            Enumeration<NetworkInterface> all=NetworkInterface.getNetworkInterfaces();
            while(all.hasMoreElements()){
                NetworkInterface ni=all.nextElement();if(!ni.isUp()||ni.isLoopback())continue;
                for(InterfaceAddress ia:ni.getInterfaceAddresses()){
                    InetAddress a=ia.getAddress();
                    if (a.isLoopbackAddress() || !(a instanceof Inet4Address)) continue;
                    byte[] b=a.getAddress();String prefix=(b[0]&255)+"."+(b[1]&255)+"."+(b[2]&255)+".";
                    int own=b[3]&255;
                    for(int n=1;n<255;n++){if(n==own)continue;String candidate=prefix+n;
                        cs.submit(()->reachable(candidate)?candidate:null);count++;}
                }
            }
            for(int i=0;i<count;i++){Future<String> f=cs.poll(2500,TimeUnit.MILLISECONDS);if(f==null)break;
                String found=f.get();if(found!=null)return found;}
        }catch(Exception ignored){}finally{pool.shutdownNow();}
        return null;
    }

    // Handles the reachable operation for this class.
    private static boolean reachable(String ip){
        try(Socket s=new Socket()){s.connect(new InetSocketAddress(ip,3306),300);return true;}
        catch(IOException e){return false;}
    }
}