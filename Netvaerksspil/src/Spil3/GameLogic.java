package Spil3;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TimerTask;


public class GameLogic {
    public static List<Player> players = new ArrayList<>();
    public static int kisteCount = 0;

    public synchronized static Player makePlayer(String name, DataOutputStream klientoutput) {
        pair p = getRandomFreePosition();
        Player me = new Player(name, p, "up", klientoutput);
        String s = "Nyspiller" + " " + name + " " + p.getX() + " " + p.getY() + " " + "up" + " " + klientoutput;

        players.add(me);
        updateAlleSpillere(p, p);
        //System.out.println("Players: " + players);
        return me;
    }

    // finds a random new position which is not wall
    // and not occupied by other players
    public static pair getRandomFreePosition() {
        int x = 1;
        int y = 1;
        boolean foundfreepos = false;
        while (!foundfreepos) {
            Random r = new Random();
            x = Math.abs(r.nextInt() % 18) + 1;
            y = Math.abs(r.nextInt() % 18) + 1;
            if (Generel.board[y].charAt(x) == ' ') { // er det gulv ?
                foundfreepos = true;
                for (Player p : players) {
                    if (p.getXpos() == x && p.getYpos() == y) //pladsen optaget af en anden
                        foundfreepos = false;
                }

            }
        }
        pair p = new pair(x, y);
        return p;
    }

    public synchronized static void updatePlayer(Player me, int delta_x, int delta_y, String direction) throws IOException {
        me.direction = direction;

        int oldX = me.getXpos();
        int oldY = me.getYpos();
        int newX = oldX + delta_x;
        int newY = oldY + delta_y;

        // Tjek feltet spilleren er på vej ind i
        char felt = Generel.board[newY].charAt(newX);
        //System.out.println("Spiller forsøger at gå ind på (" + newX + ", " + newY + ") med felt: " + felt);

        if (felt == 'w') {
            me.addPoints(-1);
            updateAlleSpillere(me.location, me.location);
            return;
        }

        // Kollision med anden spiller
        Player p = getPlayerAt(newX, newY);
        if (p != null) {
            me.addPoints(10);
            p.addPoints(-10); // update the other player
            pair nyPos = getRandomFreePosition();
            p.setLocation(nyPos);
            //System.out.println("Kollision! " + me.name + " rammer " + p.name);
        } else {
            me.addPoints(1);
        }

        // Flyt spiller
        pair oldpos = me.getLocation();
        pair newpos = new pair(newX, newY);
        me.setLocation(newpos);

        if (felt == 'k') {
            //System.out.println("Kiste fundet!");
            me.addPoints(50);
            Generel.board[newY].setCharAt(newX, ' ');
            kisteCount--;

            for (Player player : players) {
                player.klientoutput.writeBytes("Fjern" + " " + newX + " " + newY + "\n");
            }
        }

        updateAlleSpillere(newpos, oldpos); // spillernes får besked om at gui skal opdateres

    }

    public static Player getPlayerAt(int x, int y) {
        for (Player p : players) {
            if (p.getXpos() == x && p.getYpos() == y) {
                return p;
            }
        }
        return null;
    }

    // kister placeres tilfældigt hver 4. sekund (maks 5)
    public synchronized static void placerKiste() throws IOException {
        new java.util.Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (kisteCount < 5) {
                    pair pos = getRandomFreePosition();
                    if (Generel.board[pos.getY()].charAt(pos.getX()) == ' ') {
                        Generel.board[pos.getY()].setCharAt(pos.getX(), 'k');
                        //System.out.println("Kiste placeret på række " + pos.getY() + " kolonne: " + pos.getX());

                        for (Player p : players) {
                            try {
                                p.klientoutput.writeBytes("Kiste" + " " + pos.getX() + " " + pos.getY() + "\n");
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                        kisteCount++;
                    }
                }
            }
            // placer kiste her
        }, 1000, 4000);

    }

    // spillerens direction bestemmer hvor bomben placeres (den placeres foran den spiller, der placerer den)
    // bomben eksploderer efter 1,5 sekund
    public synchronized static void placerBombe(String navn) throws IOException {
        System.out.println(navn + " har placeret en bombe");
        for (Player p : players) {
            if (p.name.equals(navn)) {
                String direction = p.getDirection();
                int x = p.getXpos();
                int y = p.getYpos();

                // bombens position bestemmes
                if (direction.equals("right")) {
                    x++;
                } else if (direction.equals("left")) {
                    x--;
                } else if (direction.equals("up")) {
                    y--;
                } else if (direction.equals("down")) {
                    y++;
                }

                // tjekker om det er udenfor labyrinten
                if (x < 0 || x >= 20 || y < 0 || y >= 20) {
                    //System.out.println("Ugyldig position: " + x + "," + y);
                    return;
                }

                boolean optaget = false;
                for (Player player : players) {
                    if (player.getXpos() == x && player.getYpos() == y) {
                        optaget = true;
                        break;
                    }
                }

                char felt = Generel.board[y].charAt(x);
                if (felt == 'w' || felt == 'k' || optaget) { // bomber kan ikke placeres direkte på en spiller, mur eller en kiste
                    //System.out.println("Feltet er blokeret: " + felt);
                    return;
                }

                Generel.board[y].setCharAt(x, 'b');
                //System.out.println("bomben er placeret ved" + Generel.board[y].charAt(x));
                for (Player pp : players) {
                    String s = "Bombe" + " " + x + " " + y + " " + direction;
                    pp.klientoutput.writeBytes(s + "\n");
                }

                int bx = x;
                int by = y;
                new java.util.Timer().schedule(new TimerTask() {
                    @Override
                    public void run() {
                        try {
                            updateExplosion(bx, by);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }, 1500);

            }
        }
    }

    // hvis en spiller står på bomben, når den eksploderer mister spilleren 200 point (100, hvis spilleren rammes af sideeksplosionen)
    public synchronized static void updateExplosion(int x, int y) throws IOException {
        Generel.board[y].setCharAt(x, ' ');

        for (Player pp : players) {
            pp.klientoutput.writeBytes("Explosion" + " " + x + " " + y + "\n");

            if (pp.getYpos() == y && pp.getXpos() == x) {
                pp.addPoints(-200);
            } else {
                int playerX = pp.getXpos();
                int playerY = pp.getYpos();

                if ((playerX == x && (playerY == y + 1 || playerY == y - 1)) ||
                        (playerY == y && (playerX == x + 1 || playerX == x - 1))) {
                    pp.addPoints(-100);
                }
            }
            updateAlleSpillere(pp.getLocation(), pp.getLocation());
        }
    }

    // alle spillers navn, gamle pos, direction, point og nye pos sendes til klienterne
    public synchronized static void updateAlleSpillere(pair ny, pair gammel) {
        //System.err.println("Test fra updateAlleSpillere " + players.size());
        StringBuilder s = new StringBuilder();

        try {
            for (Player pp : players) {
                s.append("UpdateAlleSpillere").append(" ").append(pp.getName()).append(" ").
                        append(gammel.getX()).append(" ").append(gammel.getY()).append(" ").
                        append(pp.getDirection()).append(" ").append(pp.getPoint()).append(" ").
                        append(ny.getX()).append(" ").append(ny.getY()).append("#");
            }

            for (Player pp : players) {
                pp.klientoutput.writeBytes(s.toString() + '\n');
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
