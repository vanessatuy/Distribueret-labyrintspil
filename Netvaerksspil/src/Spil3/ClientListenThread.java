package Spil3;

import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;

public class ClientListenThread extends Thread {
    BufferedReader inFromServer;
    String serverMessage;

    public ClientListenThread(BufferedReader inFromServer) {
        this.inFromServer = inFromServer;
    }

    public void run() {
        try {
            Thread.sleep(3000);

            while ((serverMessage = inFromServer.readLine()) != null) {
                //System.out.println("Fra server: " + serverMessage);

                // en spiller har placeret en bombe
                if (serverMessage.startsWith("Bombe")) {
                    //System.out.println("Modtager bombe-besked: " + serverMessage);
                    String[] parts = serverMessage.split(" ");
                    int y = Integer.parseInt(parts[2]);
                    int x = Integer.parseInt(parts[1]);
                    String direction = parts[3];

                    Platform.runLater(() -> Gui.setBombe(x, y, direction));
                    continue;
                }


                if (serverMessage.startsWith("Kiste")) {
                    String[] splitted = serverMessage.split(" ");
                    Platform.runLater(() -> Gui.setKiste(Integer.parseInt(splitted[1]), Integer.parseInt(splitted[2])));
                    continue;
                }

                // en spiller har fundet en kiste, og kisten fjernes
                if (serverMessage.startsWith("Fjern")) { // fjerner kiste
                    String[] splitted = serverMessage.split(" ");
                    Platform.runLater(() -> Gui.removeKiste(Integer.parseInt(splitted[1]), Integer.parseInt(splitted[2])));
                    continue;
                }

                if (serverMessage.startsWith("Explosion")) {
                    String[] splitted = serverMessage.split(" ");
                    Platform.runLater(() -> Gui.bombeEksplosion(Integer.parseInt(splitted[1]), Integer.parseInt(splitted[2])));
                    continue;
                } else if (serverMessage.startsWith("UpdateAlleSpillere")) { // spillernes tilstand opdateres
                    Client.klientPlayers.clear();
                    //System.out.println("ny: " + serverMessage);

                    String[] objekter = serverMessage.split("#");

                    for (String s : objekter) {
                        String[] splitted = s.split(" ");
                        String type = splitted[0];
                        //System.out.println(serverMessage + " in from server " + type);

                        pair gammel = new pair(Integer.parseInt(splitted[2]), Integer.parseInt(splitted[3]));
                        pair ny = new pair(Integer.parseInt(splitted[6]), Integer.parseInt(splitted[7]));

                        Player p1 = new Player(splitted[1], ny, splitted[4], null);
                        p1.setPoint(Integer.parseInt(splitted[5]));
                        Client.klientPlayers.add(p1);

                        String direction = splitted[4];
                        //System.out.println("Ny direction : " + direction);

                        Platform.runLater(() -> {
                            Gui.movePlayerOnScreen(gammel, ny, direction);
                            Gui.updateScoreTable();
                        });
                    }
                }
            }

        } catch (IOException | InterruptedException ex) {
            throw new RuntimeException(ex);
        }
    }
}
