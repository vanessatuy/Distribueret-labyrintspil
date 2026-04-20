package Spil3;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.Socket;

public class ServerThread extends Thread {
    Socket connSocket;
    public Player me = null;
    public static DataOutputStream outToClient;


    public ServerThread(Socket connSocket) {
        this.connSocket = connSocket;
    }

    public void run() {

        try {
            BufferedReader inFromClient = new BufferedReader(new InputStreamReader(connSocket.getInputStream()));
            outToClient = new DataOutputStream(connSocket.getOutputStream());

            String clientSentence = inFromClient.readLine();
            System.out.println(clientSentence);

            // der kan max være 10 spiller
            if (GameLogic.players.size() >= 10) {
                outToClient.writeBytes("Afvist + \n");
                //System.out.println("En klient blev afvist");
                connSocket.close();
                return;
            }

            me = GameLogic.makePlayer(clientSentence, outToClient);

            //placerkiste metoden skal kun kaldes ind gang så der ikke bliver placeret kister af flere omgange
            if (GameLogic.players.size() <= 1) {
                GameLogic.placerKiste();
            } else {
                // Send alle kister igen til den nye spiller
                for (int y = 0; y < 20; y++) {
                    for (int x = 0; x < 20; x++) {
                        if (Generel.board[y].charAt(x) == 'k') {//k = kiste på general.board
                            outToClient.writeBytes("Kiste" + " " + x + " " + y + "\n");
                        }
                    }

                }
            }

            while (true) {
                clientSentence = inFromClient.readLine();
                //System.out.println("Modtaget fra klient: " + clientSentence);

                String[] splitted = clientSentence.split(" ");

                if (clientSentence.equals("bombe")) { // spiller har placeret bombe
                    GameLogic.placerBombe(me.name);
                    continue;
                }

                GameLogic.updatePlayer(me, Integer.parseInt(splitted[0]), Integer.parseInt(splitted[1]), splitted[2]);
                //System.out.println("Spilleren har flyttet sig til:  " + splitted);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
