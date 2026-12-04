import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String [] args) throws IOException {
        final int SERVER_PORT = 55565;

        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized(this) {
                    ServerSocket server;
                    try {
                        server = new ServerSocket(SERVER_PORT);
                        System.out.println("Waiting for clients to connect...");
                        while (true) {
                            Socket s = server.accept();
                            System.out.println("Client connected");

                            Service service = new Service(s);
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

        Thread t3 = new Thread(new Runnable() {

			@Override
			public void run() {

			}
        });
        t3.start();
    }
}
