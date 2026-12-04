import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class AService implements Runnable {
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
	}

	public void processRequest () throws IOException {
        while (true) {
            if (!in.hasNext()) return;
            String command = in.next();

            if (command.equals("QUIT")) return;
            executeCommand(command);
        }
	}

	public void executeCommand(String command) throws IOException {
        switch (command) {
            case "MOVE": {
                String direction = in.next();

                System.out.printf("FROGGER MOVES %s\n", direction);
                srv.frogger.move(direction);
            }
            case "START":
                srv.start();
                break;
            case "STOP":
                srv.stop();
                break;
            case "GET_UPDATE":
                String update = "UPDATE";
                break;
        }
	}
}
