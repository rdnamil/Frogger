import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class BService implements Runnable {
    private Socket s;
    private Scanner in;
    private Client client;

    public BService (Socket s, Client client) {
        this.s = s;
        this.client = client;
    }

    @Override
    public void run() {
        try {
            in = new Scanner(s.getInputStream());
            proccessRequest();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                s.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void proccessRequest() throws IOException {
        while (true) {
            if (!in.hasNext()) return;
            String command = in.next();

            if (command.equals("QUIT")) return;
            else executeCommand(command);
        }
    }

    public void executeCommand(String command) throws IOException {
        switch (command) {
            case "SETUP":
                {
                    System.out.println("Setting up game area...");

                    int logRows = in.nextInt();
                    int logCols = in.nextInt();
                    client.logs = new BSprite[logRows][logCols];
                    for (int r = 0; r < logRows; r++) for (int c = 0; c < logCols; c++) {
                        client.logs[r][c] = new BSprite(0, 0, 150, 60, "log.png", client.content);
                    }

                    int carRows = in.nextInt();
                    int carCols = in.nextInt();
                    client.cars = new BSprite[carRows][carCols];
                    for (int r = 0; r < carRows; r++) for (int c = 0; c < carCols; c++) {
                        client.cars[r][c] = new BSprite(0, 0, 150, 60, String.format("car_%02d.png", r %4 +1), client.content);
                    }

                    client.frogs = new BSprite[GameProperties.MAX_PLAYERS];
                    for (int i = 0; i < client.frogs.length; i++) {
                        client.frogs[i] = new BSprite(0, 0, 60, 60, "frog_up.png", client.content);
                    }

                    client.updateLoop.start();
                }
                break;

            case "UPDATE":
                {
                    // System.out.println("Updating view...");
                    int frogs = in.nextInt();
                    for (int i = 0; i < client.frogs.length; i++) {
                        BSprite frog = client.frogs[i];

                        if (i < frogs) {
                            frog.setLocation(in.nextInt(), in.nextInt());

                            Boolean isAlive = in.nextInt() > 0;
                            String dir = in.next();
                            frog.setSrc(String.format("frog_%s.png", isAlive? dir.toLowerCase() : "dead"));
                        } else frog.setLocation(GameProperties.SCREEN_WIDTH ,GameProperties.SCREEN_HEIGHT);
                    }
                    for (BSprite[] row : client.logs) for (BSprite log : row) log.setLocation(in.nextInt(), in.nextInt());
                    for (BSprite[] row : client.cars) for (BSprite car : row) car.setLocation(in.nextInt(), in.nextInt());

                    Boolean isMoving = in.nextBoolean();
                    if (isMoving && client.showingControls) client.hideButtons();
                    else if (!isMoving && !client.showingControls) client.showButtons();
                    client.score.setText(String.format("%04d", in.nextInt()));
                }
                break;

            case "RETURN_SCORES":
                class Score {
                    public String name;
                    public int score;
                }

                String[][] hscores = new String[in.nextInt()][2];

                for (String[] hscore : hscores) {
                    hscore[0] = String.format("%.3s", in.next());
                    hscore[1] = String.format("%04d", in.nextInt());
                }

                client.displayHighscores(hscores);
                break;
        }
    }
}
