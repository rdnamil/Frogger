import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JLabel;

import java.awt.Container;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;


public class Client extends JFrame implements KeyListener, ActionListener {
    final static int SERVER_PORT = 55565;
    final static int CLIENT_PORT = 56676;

    protected Container content;
    private BSprite background;
    protected BSprite[] frogs;
    protected BSprite[][] logs;
    protected BSprite[][] cars;
    protected JLabel score;
    protected JButton playBtn;
    private JButton submtBtn;
    private JButton shwHsBtn;
    public Thread updateLoop;
    public int player;
    public Boolean showingControls = false;

    public static void main(String [] args) throws IOException {
        Client client = new Client();
        client.setVisible(true);
    }

    public Client() throws IOException {
        super("Frogger");
        content = getContentPane();
        setSize(GameProperties.SCREEN_WIDTH, GameProperties.SCREEN_HEIGHT);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        content.setFocusable(true);
        content.addKeyListener(this);

        background = new BSprite(0, 0, GameProperties.SCREEN_WIDTH, GameProperties.SCREEN_HEIGHT, "background.png", content);
        score = new JLabel("0000");
        score.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        score.setForeground(Color.WHITE);
        score.setLocation(0, 0);
        score.setSize(GameProperties.SCREEN_WIDTH, 20);
        content.add(score);
        content.setComponentZOrder(score, 0);

        playBtn = new JButton("PLAY");
        playBtn.setFocusable(false);
		playBtn.addActionListener(this);
        playBtn.setSize(100, 45);
        playBtn.setLocation(0, GameProperties.SCREEN_WIDTH);
        content.add(playBtn);
        content.setComponentZOrder(playBtn, 0);

        submtBtn = new JButton("SUBMIT SCORE");
        submtBtn.setFocusable(false);
        submtBtn.addActionListener(this);
        submtBtn.setSize(125, 45);
        submtBtn.setLocation(0, GameProperties.SCREEN_WIDTH);
        this.content.add(submtBtn);
        content.setComponentZOrder(submtBtn, 0);

        shwHsBtn = new JButton("VIEW SCORES");
        shwHsBtn.setFocusable(false);
        shwHsBtn.addActionListener(this);
        shwHsBtn.setSize(115, 45);
        shwHsBtn.setLocation(0, GameProperties.SCREEN_WIDTH);
        this.content.add(shwHsBtn);
        content.setComponentZOrder(shwHsBtn, 0);

        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized(this) {
                    ServerSocket client;
                    Boolean connected = false;
                    player = 0;
                    while (!connected && player <= GameProperties.MAX_PLAYERS) {
                        try {
                            client = new ServerSocket(CLIENT_PORT +player);
                            sendMessage(String.format("GET_SETUP %d\n", player));
                            connected = true;
                            while (true) {
                                Socket s;
                                try {
                                    s = client.accept();
                                    BService service = new BService(s, Client.this);
                                    Thread t2 = new Thread(service);
                                    t2.start();
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                                // System.out.println("Client connected");
                            }
                        } catch (IOException e) {
                            // e.printStackTrace();
                            player++;
                            continue;
                        }
                        // System.out.println("Waiting for server responses...");
                    }
                }
                System.out.println("Lobby is full...");
            }
        });
        t1.start();

        updateLoop = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(17);
                        sendMessage(String.format("GET_UPDATE %d\n", player));
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    private void sendMessage(String message) {
        try {
            // System.out.println(String.format("Sending message %s", message));

            Socket s = new Socket("localhost", SERVER_PORT);
            OutputStream outstream = s.getOutputStream();
            PrintWriter out = new PrintWriter(outstream);
            out.println(message);
            out.flush();
            s.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
	public void keyPressed(KeyEvent arg0) {
        switch (arg0.getKeyCode()) {
            case KeyEvent.VK_UP:
                sendMessage(String.format("MOVE %d UP\n", player));
                break;

            case KeyEvent.VK_DOWN:
                sendMessage(String.format("MOVE %d DOWN\n", player));
                break;

            case KeyEvent.VK_LEFT:
                sendMessage(String.format("MOVE %d LEFT\n", player));
                break;

            case KeyEvent.VK_RIGHT:
                sendMessage(String.format("MOVE %d RIGHT\n", player));
                break;
        }
	}

	public void showButtons() {
		playBtn.setLocation((int)(GameProperties.SCREEN_WIDTH /2 -playBtn.getSize().width /2), (int)(GameProperties.SCREEN_HEIGHT /2 -playBtn.getSize().height /2));
        content.setComponentZOrder(playBtn, 0);

        submtBtn.setLocation((int)(GameProperties.SCREEN_WIDTH /2 -submtBtn.getSize().width /2), playBtn.getLocation().y +submtBtn.getSize().height);
        content.setComponentZOrder(submtBtn, 0);

        shwHsBtn.setLocation((int)(GameProperties.SCREEN_WIDTH /2 -shwHsBtn.getSize().width /2), submtBtn.getLocation().y +shwHsBtn.getSize().height);
        content.setComponentZOrder(shwHsBtn, 0);
        showingControls = true;
	}

	public void hideButtons() {
        playBtn.setLocation(0, GameProperties.SCREEN_WIDTH); // removing then adding has inconsistent results without repaint() so move off screen for same effect
        submtBtn.setLocation(0, GameProperties.SCREEN_WIDTH);
        shwHsBtn.setLocation(0, GameProperties.SCREEN_WIDTH);
        showingControls = false;
	}

	public void displayHighscores(String[][] hscores) {
        String highscores = "HIGHSCORES\n";
        for (int i = 0; i < hscores.length; i++) highscores += String.format("%d. %s...%s\n", i +1, hscores[i][0], hscores[i][1]);

        JOptionPane.showMessageDialog(null, highscores, "Highscores", JOptionPane.DEFAULT_OPTION);
	}

	@Override
	public void keyReleased(KeyEvent arg0) {}

	@Override
	public void keyTyped(KeyEvent arg0) {}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == playBtn) {
			sendMessage(String.format("START %s\n", player));

		} else if (e.getSource() == submtBtn) {
            String username = JOptionPane.showInputDialog(null, "Please enter your name:");
            if (username != null && username.length() > 0) {
                sendMessage(String.format("SUBMIT %s\n", username));
            }

		} else if (e.getSource() == shwHsBtn) {
            sendMessage("GET_SCORES\n");

		} else System.out.println("Unkown command");
	}
}
