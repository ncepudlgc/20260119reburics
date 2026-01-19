/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 3/2/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Acts as a room. Contains inforation for what the center and label locations are
 */

package clueGame;

public class Room {
	private String name;
	private BoardCell centerCell;
	private BoardCell labelCell;
	
	public Room(String name) {
		this.name = name;
	}
	
	public void setCenterCell(BoardCell center) {
		center.setRoomCenter();
		centerCell = center;
	}
	
	public void setLabelCell(BoardCell label) {
		label.setRoomLabel();
		labelCell = label;
	}
	
	public BoardCell getCenterCell() {
		return centerCell;
	}
	
	public BoardCell getLabelCell() {
		return labelCell;
	}
	
	public String getName() {
		return name;
	}
}
