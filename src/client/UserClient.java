package client;

import java.io.*;
import java.net.Socket;

public class UserClient {
    private final String host;
    private final int port;
    public UserClient(String h, int p){ host=h; port=p; }

    public boolean submit(String uid, String cname){
        try(Socket s=new Socket(host,port);
            ObjectOutputStream out=new ObjectOutputStream(s.getOutputStream());
            ObjectInputStream in=new ObjectInputStream(s.getInputStream())){
            out.writeObject("SUBMIT");
            out.writeObject(uid);
            out.writeObject(cname);
            return "OK".equals(in.readObject());
        }catch(Exception e){ e.printStackTrace(); return false;}
    }

    public String verify(String code){
        try(Socket s=new Socket(host,port);
            ObjectOutputStream out=new ObjectOutputStream(s.getOutputStream());
            ObjectInputStream in=new ObjectInputStream(s.getInputStream())){
            out.writeObject("VERIFY");
            out.writeObject(code);
            return in.readObject().toString();
        }catch(Exception e){ e.printStackTrace(); return "ERROR";}
    }
}
