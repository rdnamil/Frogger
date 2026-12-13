import java.util.Arrays;
import java.util.List;

public class Frog extends ASprite {
    private int health;
    private String direction;
    private int deadMansSwitch;

	public int getHealth() {
		return health;
	}

	public void setHealth(int health) {
		this.health = health;
	}

	public String getDirection() {
		return direction;
	}

	public void setDirection(String direction) {
		String [] accepted = {"UP", "DOWN", "LEFT", "RIGHT"};
		if (Arrays.asList(accepted).contains(direction)) this.direction = direction;
	}

	public int getDeadMansSwitch() {
		return this.deadMansSwitch;
	}

	public void countdown() {
		this.deadMansSwitch = Math.max(0, this.deadMansSwitch -1);
	}

	public void checkin() {
		this.deadMansSwitch = (int)(1000 /GameProperties.SLEEP_INTERVAL);
	}

	public Frog() {
        super(0, 0, 60, 60);
        this.health = 1;
        this.direction = "UP";
        this.deadMansSwitch = 0;
    }

    public Frog(int x, int y) {
        super(x, y, 60, 60);
        this.health = 1;
        this.direction = "UP";
        this.deadMansSwitch = 0;
    }

    public void increaseHealth() {
		this.health++;
    }

    public void decreaseHealth() {
		this.health--;
    }

    public void move(String direction) {
		switch (direction) {
			case "UP":
				this.setY(Math.max(0, this.y -GameProperties.CHARACTER_STEP));
				break;
			case "DOWN":
				this.setY(Math.min(GameProperties.SCREEN_HEIGHT -this.height, this.y +GameProperties.CHARACTER_STEP));
				break;
			case "LEFT":
				this.setX(Math.max(0, this.x -GameProperties.CHARACTER_STEP));
				break;
			case "RIGHT":
				this.setX(Math.min(GameProperties.SCREEN_WIDTH -this.width, this.x +GameProperties.CHARACTER_STEP));
				break;
		}
		setDirection(direction);
    }
}
