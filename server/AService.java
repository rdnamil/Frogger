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
    private Boolean connected;

    public AService(Socket s, Server srv) {
        this.s = s;
        this.srv = srv;
        connected = true;
    }

	@Override
	public void run() {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Socket s = new Socket("localhost", CLIENT_PORT);
                    OutputStream outstream = s.getOutputStream();
                    PrintWriter out = new PrintWriter(outstream);

                    while (connected) {
                        out.println("TEST");
                        out.flush();
                        // System.out.println("here");

                        Thread.sleep(1000);
                    }
                } catch (IOException e) {

                } catch (InterruptedException e) {

                } finally {

                }
            }
        });
        t.start();

		try {
            in = new Scanner(s.getInputStream());
            processRequest();
		} catch (IOException e) {
            e.printStackTrace();
		} finally {
            try {
                s.close();
                connected = false;
            } catch (IOException e) {
                e.printStackTrace();
            }
		}
		System.out.println("Client disconnected");
		System.out.println("Waiting for clients to connect...");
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
        }
	}
}
