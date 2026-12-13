public class Log extends ASprite implements Runnable {
    private int dir;
    private Frog[] frogs;
    private double speed;

    private Thread t;

    public int getDir() {
		return dir;
	}

	public void setDir(int dir) {
		this.dir = dir;
	}

	public Frog[] getFrogs() {
		return frogs;
	}

	public void setFrogs(Frog[] frogs) {
		this.frogs = frogs;
	}

	public void setMoving(Boolean moving) {
		this.moving = moving;
		t = new Thread(this, "Log");
		t.start();
	}

	public Log(Frog[] frogs) {
        super(0, 0, 150, 60);
        this.dir = 1;
		this.speed = 2;
        this.frogs = frogs;
    }

    public Log(int x, int y, int dir, double speed, Frog[] frogs) {
        super(x, y, 150, 60);
        this.dir = dir;
		this.speed = speed;
        this.frogs = frogs;
    }

	@Override
	public void run() {
		while(moving) {
			int vel = (int)(speed *dir);
            int pos = x +vel;

            if (pos > GameProperties.SCREEN_WIDTH +width) setX(-width);
            else if (pos < -width) setX(GameProperties.SCREEN_WIDTH +width);
            else setX(pos);

            for (Frog frog : frogs) if (hitbox.intersects(frog.getHitbox()) && frog.getMoving()) frog.setX(frog.getX() +vel);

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
