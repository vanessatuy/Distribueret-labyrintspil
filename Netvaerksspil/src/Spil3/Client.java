package Spil3;

import javafx.application.Application;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.ArrayList;

public class Client {

    public static DataOutputStream outToServer;
    public static ArrayList<Player> klientPlayers = new ArrayList<>();
    public static String klientNavn;


    public static void main(String[] args) throws Exception {
        BufferedReader inFromUser = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Indtast spillernavn");
        klientNavn = inFromUser.readLine();

        //192.168.1.2
        Socket clientSocket = new Socket("localhost", 6789);
        outToServer = new DataOutputStream(clientSocket.getOutputStream());
        BufferedReader inFromServer = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        outToServer.writeBytes(klientNavn + '\n');

        String fromServer = inFromServer.readLine();

        if (fromServer.startsWith("Afvist")) {
            System.out.println("Der er ikke plads til flere spillere");
            clientSocket.close();
            return;
        }

        ClientListenThread l1 = new ClientListenThread(inFromServer);
        l1.start();


        Application.launch(Gui.class);


    }
}