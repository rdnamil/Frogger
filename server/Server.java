import java.awt.Container;
import java.awt.Rectangle;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server implements Runnable {
    final int SERVER_PORT = 55565;

    protected Frog frogger;
    private Rectangle goal;
    protected Rectangle waterHazard;
    protected Log[][] logs;
    protected Car[][] cars;
    protected int score;
    protected Boolean running;
    protected Thread t;

    public static void main(String [] args) throws IOException {
        Server srv = new Server();
    }

    public Server() {
        frogger = new Frog(390, 720);
        goal = new Rectangle(0, 0, GAME_PROPERTIES.SCREEN_WIDTH, 60);
        waterHazard = new Rectangle(0, 0, GAME_PROPERTIES.SCREEN_WIDTH, 360);
        logs = new Log[5][4];
        for (int r = 0; r < logs.length; r++) for (int c = 0; c < logs[r].length; c++) {
            logs[r][c] = new Log(
                GAME_PROPERTIES.SCREEN_WIDTH /3 *c +(GAME_PROPERTIES.SCREEN_WIDTH %120) *r,
				300 -60 *r,
				r %2 > 0? -1 : 1,
				2 +0.5 *r,
				this.frogger
            );
        }
        cars = new Car[5][4];
        for (int r = 0; r < cars.length; r++) for (int c = 0; c < cars[r].length; c++) {
			cars[r][c] = new Car(
				GAME_PROPERTIES.SCREEN_WIDTH /3 *c +60 *r,
				660 -60 *r,
				r %2 > 0? -1 : 1,
				2 +0.5 *r,
				(r %4) +1
			);
		}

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
    }

    public void start() {
        Thread t = new Thread(this);
        this.running = true;
        this.frogger.setMoving(true);
        for (Log[] row : logs) for (Log log : row) log.setMoving(true);
        for (Car[] row : cars) for (Car car : row) car.setMoving(true);
        t.start();
    }

    public void stop() {
        this.running = false;
        this.frogger.setMoving(false);
        for (Log[] row : logs) for (Log log : row) log.setMoving(false);
        for (Car[] row : cars) for (Car car : row) car.setMoving(false);
    }

    public void resetFrogger() {
		try {
			this.frogger.setMoving(false);
			Thread.sleep(1000);

		} catch (InterruptedException e) {
			this.frogger.setMoving(true);
			e.printStackTrace();

		} catch (Exception e) {
			this.frogger.setMoving(true);
			e.printStackTrace();

		} finally {
			this.frogger.setMoving(true);
			this.frogger.setX(390);
			this.frogger.setY(720);
			this.frogger.setDirection("UP");
		}
	}

	@Override
	public void run() {
		while(running) {
			frogger.setHealth(1);

			for (Car[] row : cars) for (Car car : row) if (frogger.getHitbox().intersects(car.getHitbox())) frogger.decreaseHealth();

			for (Log[] row : logs) for (Log log : row) if (frogger.getHitbox().intersects(log.getHitbox())) frogger.increaseHealth();

			if (frogger.getHitbox().intersects(waterHazard)) frogger.decreaseHealth();

			if (frogger.getX() < 0 || frogger.getX() > GAME_PROPERTIES.SCREEN_WIDTH -frogger.getWidth()) frogger.decreaseHealth();

			Boolean reachedGoal = frogger.getHitbox().intersects(goal);
			Boolean isDead = frogger.getHealth() == 0;
			if (reachedGoal || isDead) {
                if (reachedGoal) {
                    frogger.increaseHealth();
                    score = Math.min(9999, score +50);

                } else score = Math.max(0, score -50);

                resetFrogger();
				// stop();
			}

			try {
				Thread.sleep(17);

			} catch (InterruptedException e) {
				e.printStackTrace();

			} catch (Exception e) {
				e.printStackTrace();

			} finally {

			}
		}
	}
}
