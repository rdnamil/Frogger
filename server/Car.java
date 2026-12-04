public class Car extends Sprite implements Runnable {
    private int dir;
    private double speed;

    private Thread t;

    public int getDir() {
		return dir;
	}

	public void setDir(int dir) {
		this.dir = dir;
	}

	public void setMoving(Boolean moving) {
		this.moving = moving;
		t = new Thread(this);
		t.start();
	}

	public Car() {
        super(0, 0, 60, 60);
        this.dir = 1;
        this.speed = 5;
    }

    public Car(int x, int y, int dir, double speed, int car) {
        super(x, y, 60, 60);
        this.dir = dir;
        this.speed = speed;
    }

	@Override
	public void run() {
		while(moving) {
			int vel = (int)(speed *dir);
            int pos = x +vel;

            if (pos > GAME_PROPERTIES.SCREEN_WIDTH +width) setX(-width);
            else if (pos < -width) setX(GAME_PROPERTIES.SCREEN_WIDTH +width);
            else setX(pos);

			try {
				Thread.sleep(500);

			} catch (InterruptedException e) {
				e.printStackTrace();

			} catch (Exception e) {
				e.printStackTrace();

			} finally {

			}
		}
	}
}
