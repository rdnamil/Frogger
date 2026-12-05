import javax.swing.ImageIcon;
import javax.swing.JLabel;
import java.awt.Container;

public class BSprite {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected String src;
    protected JLabel lbl;
    protected Boolean moving;
    protected Container content;

	public int getX() {
		return x;
	}

	public void setX(int x) {
		this.x = x;
		this.lbl.setLocation(this.x, this.y);
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
		this.lbl.setLocation(this.x, this.y);
	}

	public void setLocation(int x, int y) {
        this.lbl.setLocation(x, y);
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public String getSrc() {
		return src;
	}

	public void setSrc(String src) {
		this.src = src;
		this.lbl.setIcon(new ImageIcon(getClass().getResource("assets/" +this.src)));
	}

	public JLabel getLbl() {
		return lbl;
	}

	public void setLbl(JLabel lbl) {
		this.lbl = lbl;
	}

	public Boolean getMoving() {
		return moving;
	}

	public void setMoving(Boolean moving) {
		this.moving = moving;
	}

	public BSprite(Container content) {
        super();
        this.x = 0;
        this.y = 0;
        this.width = 0;
        this.height = 0;
        this.src = "";
        this.lbl = new JLabel();
        this.moving = false;
        this.content = content;
        this.content.setComponentZOrder(this.lbl, 0);
        this.content.add(this.lbl);
	}

	public BSprite(int x, int y, int width, int height, String src, Container content) {
        super();
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.src = src;
        this.lbl = new JLabel();
        this.lbl.setIcon(new ImageIcon(getClass().getResource("assets/" +this.src)));
        this.lbl.setSize(this.width, this.height);
        this.lbl.setLocation(this.x, this.y);
        this.content = content;
        this.content.add(this.lbl);
        this.content.setComponentZOrder(this.lbl, 0);
        this.moving = false;
	}
}
