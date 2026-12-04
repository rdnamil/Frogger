import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Client implements KeyListener {
    final static int SERVER_PORT = 55565;
    final static int CLIENT_PORT = 56676;

    public PrintWriter out;
    public Boolean running = true;

    public static void main(String [] args) throws IOException {
        Client client = new Client();
    }

    public Client() throws IOException {
        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized(this) {
                    ServerSocket client;
                    try {
                        client = new ServerSocket(CLIENT_PORT);
                        while (true) {
                            Socket s;
                            try {
                                s = client.accept();
                                BService service = new BService(s);
                                Thread t2 = new Thread(service);
                                t2.start();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            System.out.println("Client connected");
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    System.out.println("Waiting for server responses...");
                }
            }
        });
        t1.start();

        Socket s = new Socket("localhost", SERVER_PORT);
        OutputStream outstream = s.getOutputStream();
        out = new PrintWriter(outstream);

        while (running) {
            try {
                Thread.sleep(5000);
                String command = "MOVE UP\n";
                out.println(command);
                out.flush();
            } catch (InterruptedException e) {
            }
        }

        s.close();
    }

    @Override
	public void keyPressed(KeyEvent arg0) {
        switch (arg0.getKeyCode()) {
            case KeyEvent.VK_UP:

                break;
            case KeyEvent.VK_DOWN:

                break;
            case KeyEvent.VK_LEFT:

                break;
            case KeyEvent.VK_RIGHT:

                break;
        }
	}

	@Override
	public void keyReleased(KeyEvent arg0) {}

	@Override
	public void keyTyped(KeyEvent arg0) {}
}
