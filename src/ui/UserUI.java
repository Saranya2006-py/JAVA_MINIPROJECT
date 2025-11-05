package ui;

import client.UserClient;
import java.util.Scanner;

public class UserUI {
    public static void main(String[] args){
        UserClient client=new UserClient("localhost",5050);
        Scanner sc=new Scanner(System.in);
        while(true){
            System.out.println("\n1.Request Certificate\n2.Verify Certificate\n3.Exit");
            switch(sc.nextLine()){
                case "1":
                    System.out.print("User ID: "); String u=sc.nextLine();
                    System.out.print("Certificate Name: "); String c=sc.nextLine();
                    System.out.println(client.submit(u,c)?"Request Submitted":"Failed");
                    break;
                case "2":
                    System.out.print("Enter Verification Code: ");
                    System.out.println("Result: "+client.verify(sc.nextLine()));
                    break;
                case "3": System.exit(0);
            }
        }
    }
}
