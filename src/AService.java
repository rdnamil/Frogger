import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class AService implements Runnable {
    final int CLIENT_PORT = 56676;

    private Socket s;
    private Scanner in;
    private Server srv;

    public AService(Socket s, Server srv) {
        this.s = s;
        this.srv = srv;
    }

	@Override
	public void run() {
		try {
            in = new Scanner(s.getInputStream());
            processRequest();
		} catch (IOException e) {
            e.printStackTrace();
		} finally {
            try {
                s.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
		}
		System.out.println("Client disconnected");
		System.out.println("Waiting for clients to connect...");
	}

	private void sendMessage(String message) {
        try {
            Socket s2 = new Socket("localhost", CLIENT_PORT);
            OutputStream outstream = s2.getOutputStream();
            PrintWriter out = new PrintWriter(outstream);
            out.println(message);
            out.flush();
            s2.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}

	private void sendMessage(String message, int player) {
        try {
            Socket s2 = new Socket("localhost", CLIENT_PORT +player);
            OutputStream outstream = s2.getOutputStream();
            PrintWriter out = new PrintWriter(outstream);
            out.println(message);
            out.flush();
            s2.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}

	private void processRequest () throws IOException {
        while (true) {
            if (!in.hasNext()) return;
            String command = in.next();

            if (command.equals("QUIT")) return;
            executeCommand(command);
        }
	}

	private void executeCommand(String command) throws IOException {
        switch (command) {
            case "GET_SETUP":
                {
                    int player = in.nextInt();
                    sendMessage(String.format("SETUP %d %d %d %d\n", srv.logs.length, srv.logs[0].length, srv.cars.length, srv.cars[0].length), player);
                }
                break;

            case "GET_UPDATE":
                {
                    int player = in.nextInt();
                    Frog frog = srv.frogs[player];
                    frog.checkin();

                    String state = "UPDATE";

                    int clients = 0;
                    String temp = "";
                    for (Frog client : srv.frogs) {
                        if (client.getDeadMansSwitch() != 0) {
                            clients++;
                            temp += String.format(" %d %d %d %s",
                                client.getX(), client.getY(), client.getHealth(), client.getDirection()
                            );
                        }
                    }
                    state += String.format(" %d %s", clients, temp);
                    for (Log[] row : srv.logs) for (Log log : row) state += String.format(" %d %d", log.getX(), log.getY());
                    for (Car[] row : srv.cars) for (Car car : row) state += String.format(" %d %d", car.getX(), car.getY());
                    state += String.format(" %b %d\n", frog.getMoving(), srv.score);

                    sendMessage(state, player);
                }
                break;

            case "MOVE":
                {
                    int player = in.nextInt();
                    String direction = in.next();
                    Frog frog = srv.frogs[player];

                    if (frog.getMoving()) frog.move(direction);
                }
                break;

            case "START":
                {
                    int player = in.nextInt();
                    srv.resetFrog(player);
                }
                break;

            case "SUBMIT":
                String user = in.next();
                System.out.println(String.format("New highscore %d submited by %s", srv.score, user));
                srv.highscores.insertHighscore(user, srv.score);

                srv.score = 0;
                break;

            case "GET_SCORES":
                String score = String.format("RETURN_SCORES %s\n", srv.highscores.getHighscores());
                System.out.println(score);

                sendMessage(score);
                break;
        }
	}
}
