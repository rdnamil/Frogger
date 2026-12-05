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

                    String command = String.format("SETUP %d %d %d %d\n", srv.logs.length, srv.logs[0].length, srv.cars.length, srv.cars[0].length);

                    out.print(command);
                    out.flush();

                    while (connected) {
                        command = "UPDATE";
                        for (Log[] row : srv.logs) for (Log log : row) command += String.format(" %d %d", log.getX(), log.getY());
                        for (Car[] row : srv.cars) for (Car car : row) command += String.format(" %d %d", car.getX(), car.getY());
                        command += String.format(" %d %d %d %s %d %b\n",
                            srv.frogger.getX(), srv.frogger.getY(), srv.frogger.getHealth(), srv.frogger.getDirection(), srv.score, srv.running
                        );

                        out.print(command);
                        out.flush();

                        Thread.sleep(17);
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
            case "MOVE": if (srv.frogger.getMoving()) {
                String direction = in.next();

                System.out.printf("FROGGER MOVES %s\n", direction);
                srv.frogger.move(direction);
            }
            break;
            case "START":
                srv.start();
                break;
            case "STOP":
                srv.stop();
                break;
        }
	}
}
