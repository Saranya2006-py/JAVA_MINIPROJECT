package client;

import java.io.*;
import java.net.Socket;
import java.util.List;
import model.Certificate;

public class AdminClient {
    private final String host;
    private final int port;
    public AdminClient(String h,int p){host=h;port=p;}

    @SuppressWarnings("unchecked")
    public List<Certificate> listPending(){
        try(Socket s=new Socket(host,port);
            ObjectOutputStream out=new ObjectOutputStream(s.getOutputStream());
            ObjectInputStream in=new ObjectInputStream(s.getInputStream())){
            out.writeObject("LIST");
            return (List<Certificate>)in.readObject();
        }catch(Exception e){ e.printStackTrace(); return null;}
    }

    public String approve(int id){
        try(Socket s=new Socket(host,port);
            ObjectOutputStream out=new ObjectOutputStream(s.getOutputStream());
            ObjectInputStream in=new ObjectInputStream(s.getInputStream())){
            out.writeObject("APPROVE");
            out.writeObject(id);
            return in.readObject().toString();
        }catch(Exception e){ e.printStackTrace(); return "ERROR";}
    }
}
