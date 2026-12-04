import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Client {
    final static int SERVER_PORT = 55565;
    final static int CLIENT_PORT = 56676;

    public static void main(String [] args) throws IOException {

        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized(this) {
                    ServerSocket client;
                    try {
                        client = new ServerSocket(CLIENT_PORT);
                        System.out.println("Waiting for server responses...");
                        while (true) {
                            Socket s = client.accept();
                            System.out.println("Client connected");

                            BService service = new BService(s);
                            Thread t2 = new Thread(service);
                            t2.start();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
        t1.start();

        Socket s = new Socket("localhost", SERVER_PORT);
        OutputStream outstream = s.getOutputStream();
        PrintWriter out = new PrintWriter(outstream);

        String command = "MOVE UP\n";
        out.println(command);
        out.flush();
        s.close();
    }
}
