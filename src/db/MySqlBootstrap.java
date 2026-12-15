package db;
import java.io.IOException;
import java.net.*;
import java.nio.file.*;
/** Starts XAMPP MySQL automatically when this laptop is configured as the host. */
public final class MySqlBootstrap {
    // Creates my sql bootstrap with the supplied values and prepares its required state.
    private MySqlBootstrap(){}

    // Handles the start if installed operation for this class.
    public static void startIfInstalled(){
        if(!Boolean.parseBoolean(System.getProperty("db.server","true"))||open())return;
        Path exe=locate();if(exe==null)return;
        try{new ProcessBuilder(exe.toString()).directory(exe.getParent().toFile())
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();}
        catch(IOException e){System.err.println("XAMPP MySQL startup failed: "+e.getMessage());return;}
        for(int i=0;i<30;i++){if(open())return;try{Thread.sleep(1000);}catch(InterruptedException e){Thread.currentThread().interrupt();return;}}
    }

    // Handles the locate operation for this class.
    private static Path locate(){
        String custom=System.getProperty("xampp.mysql");
        if(custom!=null&&Files.isRegularFile(Paths.get(custom)))return Paths.get(custom);
        for(String root:new String[]{"C:\\xampp","D:\\xampp","C:\\XAMPP"}){
            Path p=Paths.get(root,"mysql","bin","mysqld.exe");if(Files.isRegularFile(p))return p;
        }return null;
    }

    // Handles the open operation for this class.
    private static boolean open(){
        try(Socket s=new Socket()){s.connect(new InetSocketAddress("127.0.0.1",3306),350);return true;}
        catch(IOException e){return false;}
    }
}