package ui;

import client.AdminClient;
import model.Certificate;
import java.util.*;

public class AdminUI {
    public static void main(String[] args){
        AdminClient admin=new AdminClient("localhost",5050);
        Scanner sc=new Scanner(System.in);
        while(true){
            System.out.println("\n1.List Pending\n2.Approve Request\n3.Exit");
            switch(sc.nextLine()){
                case "1":
                    List<Certificate> list=admin.listPending();
                    if(list==null||list.isEmpty()) System.out.println("No pending requests.");
                    else list.forEach(System.out::println);
                    break;
                case "2":
                    System.out.print("Enter Request ID: ");
                    String code=admin.approve(Integer.parseInt(sc.nextLine()));
                    System.out.println("Code: "+code);
                    break;
                case "3": System.exit(0);
            }
        }
    }
}
