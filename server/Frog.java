import java.util.Arrays;
import java.util.List;

public class Frog extends Sprite {
    private int health;
    private String direction;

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

	public Frog() {
        super(0, 0, 60, 60);
        this.health = 1;
        this.direction = "UP";
    }

    public Frog(int x, int y) {
        super(x, y, 60, 60);
        this.health = 1;
        this.direction = "UP";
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
				this.setY(Math.max(0, this.y -GAME_PROPERTIES.CHARACTER_STEP));
				break;
			case "DOWN":
				this.setY(Math.min(GAME_PROPERTIES.SCREEN_HEIGHT -this.height, this.y +GAME_PROPERTIES.CHARACTER_STEP));
				break;
			case "LEFT":
				this.setX(Math.max(0, this.x -GAME_PROPERTIES.CHARACTER_STEP));
				break;
			case "RIGHT":
				this.setX(Math.min(GAME_PROPERTIES.SCREEN_WIDTH -this.width, this.x +GAME_PROPERTIES.CHARACTER_STEP));
				break;
		}
		setDirection(direction);
    }
}
