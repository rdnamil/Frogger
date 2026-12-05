import java.awt.Rectangle;

public class ASprite {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected Rectangle hitbox;
    protected Boolean moving;

	public int getX() {
		return x;
	}

	public void setX(int x) {
		this.x = x;
		this.hitbox.x = x;
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
		this.hitbox.y = y;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
		this.hitbox.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
        this.hitbox.height = height;
	}

	public Rectangle getHitbox() {
		return hitbox;
	}

	public void setHitbox(Rectangle hitbox) {
		this.hitbox = hitbox;
	}

	public Boolean getMoving() {
		return moving;
	}

	public void setMoving(Boolean moving) {
		this.moving = moving;
	}

	public ASprite() {
        super();
        this.x = 0;
        this.y = 0;
        this.width = 0;
        this.height = 0;
        this.hitbox = new Rectangle(x, y, width, height);
        this.moving = false;
	}

	public ASprite(int x, int y, int width, int height) {
        super();
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
		this.hitbox = new Rectangle(this.x, this.y, this.width, this.height);
        this.moving = false;
	}
}
