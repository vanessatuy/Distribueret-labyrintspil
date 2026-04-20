package Spil3;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class Gui extends Application {

    public static final int size = 30;
    public static final int scene_height = size * 20 + 50;
    public static final int scene_width = size * 20 + 200;

    public static Image image_floor;
    public static Image image_wall;
    public static Image hero_right, hero_left, hero_up, hero_down;
    public static Image image_kiste;
    public static Image image_bombe, image_bombeHøjre, image_bombeVenstre, image_bombeOp, image_bombeNed, image_bombeEksplosion, image_bombeBrændt;


    private static Label[][] fields;
    private static TextArea scoreList;


    // -------------------------------------------
    // | Maze: (0,0)              | Score: (1,0) |
    // |-----------------------------------------|
    // | boardGrid (0,1)          | scorelist    |
    // |                          | (1,1)        |
    // -------------------------------------------

    @Override
    public void start(Stage primaryStage) {
        try {


            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(0, 10, 0, 10));

            Text mazeLabel = new Text("Maze:");
            mazeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

            Text scoreLabel = new Text("Score:");
            scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

            scoreList = new TextArea();

            GridPane boardGrid = new GridPane();

            image_wall = new Image(getClass().getResourceAsStream("Image/wall4.png"), size, size, false, false);
            image_floor = new Image(getClass().getResourceAsStream("Image/floor1.png"), size, size, false, false);

            image_kiste = new Image(getClass().getResourceAsStream("Image/skattekiste.png"), size, size, false, false);

            image_bombe = new Image(getClass().getResourceAsStream("Image/bombe.png"), size, size, false, false);
            image_bombeEksplosion = new Image(getClass().getResourceAsStream("Image/bombeEksplosion.png"), size, size, false, false);
            image_bombeNed = new Image(getClass().getResourceAsStream("Image/bombeNed.png"), size, size, false, false);
            image_bombeOp = new Image(getClass().getResourceAsStream("Image/bombeOp.png"), size, size, false, false);
            image_bombeVenstre = new Image(getClass().getResourceAsStream("Image/bombeVenstre.png"), size, size, false, false);
            image_bombeHøjre = new Image(getClass().getResourceAsStream("Image/bombeHøjre.png"), size, size, false, false);
            image_bombeBrændt = new Image(getClass().getResourceAsStream("Image/bombeBrændt.png"), size, size, false, false);


            hero_right = new Image(getClass().getResourceAsStream("Image/heroRight.png"), size, size, false, false);
            hero_left = new Image(getClass().getResourceAsStream("Image/heroLeft.png"), size, size, false, false);
            hero_up = new Image(getClass().getResourceAsStream("Image/heroUp.png"), size, size, false, false);
            hero_down = new Image(getClass().getResourceAsStream("Image/heroDown.png"), size, size, false, false);

            fields = new Label[20][20];
            for (int j = 0; j < 20; j++) {
                for (int i = 0; i < 20; i++) {
                    switch (Generel.board[j].charAt(i)) {
                        case 'w':
                            fields[i][j] = new Label("", new ImageView(image_wall));
                            break;
                        case ' ':
                            fields[i][j] = new Label("", new ImageView(image_floor));
                            break;
                        default:
                            throw new Exception("Illegal field value: " + Generel.board[j].charAt(i));
                    }
                    boardGrid.add(fields[i][j], i, j);
                }
            }
            scoreList.setEditable(false);


            grid.add(mazeLabel, 0, 0);
            grid.add(scoreLabel, 1, 0);
            grid.add(boardGrid, 0, 1);
            grid.add(scoreList, 1, 1);

            Scene scene = new Scene(grid, scene_width, scene_height);
            primaryStage.setScene(scene);
            primaryStage.show();

            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                switch (event.getCode()) {
                    case KeyCode.SPACE:
                        try {
                            Client.outToServer.writeBytes("bombe" + "\n");
                            //System.out.println("Der er trykket mellemrum");
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        break;


                }
            });

            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                switch (event.getCode()) {
                    case UP:
                        playerMoved(0, -1, "up");
                        break;
                    case DOWN:
                        playerMoved(0, +1, "down");
                        break;
                    case LEFT:
                        playerMoved(-1, 0, "left");
                        break;
                    case RIGHT:
                        playerMoved(+1, 0, "right");
                        break;
                    case ESCAPE:
                        System.exit(0);
                    default:
                        break;
                }
            });
            scoreList.setText(getScoreList());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void removePlayerOnScreen(pair oldpos) {
        Platform.runLater(() -> {
            fields[oldpos.getX()][oldpos.getY()].setGraphic(new ImageView(image_floor));
        });
    }

    public static void placePlayerOnScreen(pair newpos, String direction) {
        Platform.runLater(() -> {
            //System.out.println("Player on screen tjek" + newpos + " " + direction);
            int newx = newpos.getX();
            int newy = newpos.getY();
            if (direction.equals("right")) {
                fields[newx][newy].setGraphic(new ImageView(hero_right));
            }
            ;
            if (direction.equals("left")) {
                fields[newx][newy].setGraphic(new ImageView(hero_left));
            }
            ;
            if (direction.equals("up")) {
                fields[newx][newy].setGraphic(new ImageView(hero_up));
            }
            ;
            if (direction.equals("down")) {
                fields[newx][newy].setGraphic(new ImageView(hero_down));
            }
            ;
        });
    }

    public static void movePlayerOnScreen(pair oldpos, pair newpos, String direction) {
        removePlayerOnScreen(oldpos);
        placePlayerOnScreen(newpos, direction);
    }


    public static void updateScoreTable() {
        Platform.runLater(() -> {
            scoreList.setText(getScoreList());
        });
    }

    public void playerMoved(int delta_x, int delta_y, String direction) {
        String s = delta_x + " " + delta_y + " " + direction;
        try {
            Client.outToServer.writeBytes(s + '\n');
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //System.out.println("score tjeeek");
        updateScoreTable();
    }

    public static String getScoreList() {
        StringBuffer b = new StringBuffer(100);
        //System.out.println("Antal spillere: " + Client.klientPlayers.size());

        // lokal kopi
        List<Player> players;
        synchronized (Client.klientPlayers) {
            players = new ArrayList<>(Client.klientPlayers);
        }

        for (Player p : players) {
            //System.out.println("point:  " + p.getPoint() + "navn: " + p.getName());
            b.append(p.getName()).append(" ").append(p.getPoint()).append("\n");
        }
        return b.toString();
    }


    public static void setBombe(int x, int y, String direction) {
        Generel.board[y].setCharAt(x, 'b');
        Gui.fields[x][y].setGraphic(new ImageView(Gui.image_bombe));
    }


    // gemmer felter, så kister/vægge ikke forsvinder efter eksplosioner
    public static char explosionUp, explosionDown, explosionLeft, explosionRight;

    // viser bombeeksplosion
    public static void bombeEksplosion(int x, int y) {
        //System.out.println("YOOOO EKSPLOSION");

        Gui.fields[x][y].setGraphic(new ImageView(Gui.image_bombeEksplosion));

        explosionUp = Generel.board[y - 1].charAt(x);
        if (explosionUp != 'w') {
            Gui.fields[x][y - 1].setGraphic(new ImageView(Gui.image_bombeOp));
        }

        explosionDown = Generel.board[y + 1].charAt(x);
        if (explosionDown != 'w') {
            Gui.fields[x][y + 1].setGraphic(new ImageView(Gui.image_bombeNed));
        }

        explosionLeft = Generel.board[y].charAt(x - 1);
        if (explosionLeft != 'w') {
            Gui.fields[x - 1][y].setGraphic(new ImageView(Gui.image_bombeVenstre));
        }

        explosionRight = Generel.board[y].charAt(x + 1);
        if (explosionRight != 'w') {
            Gui.fields[x + 1][y].setGraphic(new ImageView(Gui.image_bombeHøjre));
        }

        PauseTransition eksplosionSlut = new PauseTransition(Duration.seconds(2)); // bombeeksplosion varer i 2 sek
        eksplosionSlut.setOnFinished(event -> {
            //System.out.println("YOOOO EKSPLOSION");
            Generel.board[y].setCharAt(x, ' ');
            Gui.fields[x][y].setGraphic(new ImageView(Gui.image_bombeEksplosion));

            // 'nulstiller' bombeksplosionsbilleder
            if (explosionUp == 'w') {
                //System.out.println("Felt opad var: " + explosionUp);
                Gui.fields[x][y - 1].setGraphic(new ImageView(Gui.image_wall));
            } else if (explosionUp == 'k') {
                //System.out.println("Felt opad var: " + explosionUp);
                Gui.fields[x][y - 1].setGraphic(new ImageView(Gui.image_kiste));
            } else {
                //System.out.println("Felt opad var: " + explosionUp);
                Gui.fields[x][y - 1].setGraphic(new ImageView(Gui.image_floor));
            }

            if (explosionDown == 'w') {
                Gui.fields[x][y + 1].setGraphic(new ImageView(Gui.image_wall));
            } else if (explosionDown == 'k') {
                Gui.fields[x][y + 1].setGraphic(new ImageView(Gui.image_kiste));
            } else {
                Gui.fields[x][y + 1].setGraphic(new ImageView(Gui.image_floor));
            }

            if (explosionLeft == 'w') {
                Gui.fields[x - 1][y].setGraphic(new ImageView(Gui.image_wall));
            } else if (explosionLeft == 'k') {
                Gui.fields[x - 1][y].setGraphic(new ImageView(Gui.image_kiste));
            } else {
                Gui.fields[x - 1][y].setGraphic(new ImageView(Gui.image_floor));
            }

            if (explosionRight == 'w') {
                Gui.fields[x + 1][y].setGraphic(new ImageView(Gui.image_wall));
            } else if (explosionRight == 'k') {
                Gui.fields[x + 1][y].setGraphic(new ImageView(Gui.image_kiste));
            } else {
                Gui.fields[x + 1][y].setGraphic(new ImageView(Gui.image_floor));
            }

            Gui.fields[x][y].setGraphic(new ImageView(Gui.image_floor));

        });
        eksplosionSlut.play();

    }

    public static void removeKiste(int x, int y) {
        Generel.board[x].setCharAt(y, ' ');
        Platform.runLater(() -> {
            fields[x][y].setGraphic(new ImageView(Gui.image_floor));
        });
    }

    public static void setKiste(int x, int y) {
        Generel.board[y].setCharAt(x, 'k');
        Gui.fields[x][y].setGraphic(new ImageView((Gui.image_kiste)));
    }


}

