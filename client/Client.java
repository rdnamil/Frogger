import javax.swing.JFrame;
import javax.swing.JOptionPane;

import java.awt.Container;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Client extends JFrame implements KeyListener {
    final static int SERVER_PORT = 55565;
    final static int CLIENT_PORT = 56676;

    private Container content;
    private BSprite background;

    public PrintWriter out;
    public Boolean running = true;

    public static void main(String [] args) throws IOException {
        Client client = new Client();
        client.setVisible(true);
    }

    public Client() throws IOException {
        super("Frogger");
        this.content = getContentPane();
        setSize(GameProperties.SCREEN_WIDTH, GameProperties.SCREEN_HEIGHT);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.content.setFocusable(true);
        this.content.addKeyListener(this);

        background = new BSprite(0, 0, GameProperties.SCREEN_WIDTH, GameProperties.SCREEN_HEIGHT, "background.png", this.content);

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

        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Socket s = new Socket("localhost", SERVER_PORT);
                    OutputStream outstream = s.getOutputStream();
                    out = new PrintWriter(outstream);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
        t2.start();
    }

    @Override
	public void keyPressed(KeyEvent arg0) {
        switch (arg0.getKeyCode()) {
            case KeyEvent.VK_UP:
                out.println("MOVE UP\n");
                out.flush();
                break;
            case KeyEvent.VK_DOWN:
                out.println("MOVE DOWN\n");
                out.flush();
                break;
            case KeyEvent.VK_LEFT:
                out.println("MOVE LEFT\n");
                out.flush();
                break;
            case KeyEvent.VK_RIGHT:
                out.println("MOVE RIGHT\n");
                out.flush();
                break;
        }
	}

	@Override
	public void keyReleased(KeyEvent arg0) {}

	@Override
	public void keyTyped(KeyEvent arg0) {}
}
