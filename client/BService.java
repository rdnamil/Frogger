import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class BService implements Runnable {
    private Socket s;
    private Scanner in;

    public BService (Socket s) {
        this.s = s;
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
        System.out.println("here");
    }
}
