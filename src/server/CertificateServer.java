package server;

import dao.CertificateDAO;
import java.io.*;
import java.net.*;

public class CertificateServer {
    public static void main(String[] args) {
        int port = 5050;
        System.out.println("Certificate Server running on port " + port + "...");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                try (Socket s = serverSocket.accept();
                     ObjectInputStream in = new ObjectInputStream(s.getInputStream());
                     ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream())) {

                    String cmd = (String) in.readObject();
                    switch (cmd) {
                        case "SUBMIT":
                            String uid = (String) in.readObject();
                            String cname = (String) in.readObject();
                            out.writeObject(CertificateDAO.submitRequest(uid, cname) ? "OK" : "ERROR");
                            break;
                        case "LIST":
                            out.writeObject(CertificateDAO.listPending());
                            break;
                        case "APPROVE":
                            int id = (Integer) in.readObject();
                            String code = CertificateDAO.approveRequest(id);
                            out.writeObject(code == null ? "ERROR" : code);
                            break;
                        case "VERIFY":
                            String vcode = (String) in.readObject();
                            out.writeObject(CertificateDAO.verifyCode(vcode) ? "VALID" : "INVALID");
                            break;
                        default:
                            out.writeObject("UNKNOWN");
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
}
