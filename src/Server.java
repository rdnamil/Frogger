import java.awt.Container;
import java.awt.Rectangle;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server implements Runnable {
    final int SERVER_PORT = 55565;

    protected Frog[] frogs;
    private Rectangle goal;
    protected Rectangle waterHazard;
    protected Log[][] logs;
    protected Car[][] cars;
    protected int score;
    protected Boolean running;
    protected Database highscores;
    protected Thread t;

    public static void main(String [] args) throws IOException {
        Server srv = new Server();
    }

    public Server() {
        frogs = new Frog[GameProperties.MAX_PLAYERS];
        for (int i = 0; i < GameProperties.MAX_PLAYERS; i++) {
            frogs[i] = new Frog(390, 720);
        }
        goal = new Rectangle(0, 0, GameProperties.SCREEN_WIDTH, 60);
        waterHazard = new Rectangle(0, 0, GameProperties.SCREEN_WIDTH, 360);
        logs = new Log[5][4];
        for (int r = 0; r < logs.length; r++) for (int c = 0; c < logs[r].length; c++) {
            logs[r][c] = new Log(
                GameProperties.SCREEN_WIDTH /3 *c +(GameProperties.SCREEN_WIDTH %120) *r,
				300 -60 *r,
				r %2 > 0? -1 : 1,
				2 +0.5 *r,
				this.frogs
            );
        }
        cars = new Car[5][4];
        for (int r = 0; r < cars.length; r++) for (int c = 0; c < cars[r].length; c++) {
			cars[r][c] = new Car(
				GameProperties.SCREEN_WIDTH /3 *c +60 *r,
				660 -60 *r,
				r %2 > 0? -1 : 1,
				2 +0.5 *r,
				(r %4) +1
			);
		}
		score = 0;
		running = false;
		highscores = new Database();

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

                            AService service = new AService(s, Server.this);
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
        this.start();
    }

    public void start() {
        Thread t = new Thread(this);
        this.running = true;
        for (Frog frog : frogs) frog.setMoving(false);
        for (Log[] row : logs) for (Log log : row) log.setMoving(true);
        for (Car[] row : cars) for (Car car : row) car.setMoving(true);
        t.start();
    }

    public void resetFrog(Frog frog) {
        frog.setX(390);
        frog.setY(720);
        frog.setDirection("UP");
        frog.setMoving(true);
    }

    public void resetFrog(int player) {
        Frog frog = frogs[player];
        frog.setX(390);
        frog.setY(720);
        frog.setDirection("UP");
        frog.setMoving(true);
    }

	@Override
	public void run() {
		while(running) {
			// for (Frog frog : frogs) frog.setHealth(1);

			// for (Car[] row : cars) for (Car car : row) if (frogger.getHitbox().intersects(car.getHitbox())) frogger.decreaseHealth();

			// for (Log[] row : logs) for (Log log : row) if (frogger.getHitbox().intersects(log.getHitbox())) frogger.increaseHealth();

			// if (frogger.getHitbox().intersects(waterHazard)) frogger.decreaseHealth();

            // if (frogger.getX() < 0 || frogger.getX() > GameProperties.SCREEN_WIDTH -frogger.getWidth()) frogger.decreaseHealth();

			for (Frog frog : frogs) {
                frog.countdown();

                if (frog.getMoving()) {
                    frog.setHealth(1);

                    for (Car[] row : cars) for (Car car : row) if (frog.getHitbox().intersects(car.getHitbox())) frog.decreaseHealth();

                    for (Log[] row : logs) for (Log log : row) if (frog.getHitbox().intersects(log.getHitbox())) frog.increaseHealth();

                    if (frog.getHitbox().intersects(waterHazard)) frog.decreaseHealth();

                    if (frog.getX() < 0 || frog.getX() > GameProperties.SCREEN_WIDTH -frog.getWidth()) frog.decreaseHealth();

                    Boolean reachedGoal = frog.getHitbox().intersects(goal);
                    Boolean isDead = frog.getHealth() == 0;
                    if (reachedGoal || isDead) {
                        if (reachedGoal) {
                            score = Math.min(9999, score +50);
                            frog.increaseHealth();
                        }
                        else {
                            score = Math.max(0, score -50);
                        }

                        frog.setMoving(false);
                    }
                }
			}

			try {
				Thread.sleep(GameProperties.SLEEP_INTERVAL);

			} catch (InterruptedException e) {
				e.printStackTrace();

			} catch (Exception e) {
				e.printStackTrace();

			} finally {

			}
		}
	}
}
