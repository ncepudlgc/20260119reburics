/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 3/2/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Tells you which way the door is facing
 */

package clueGame;

public enum DoorDirection {
	UP(new int[] {-1,0}), DOWN(new int[] {1,0}), LEFT(new int[] {0,-1}), RIGHT(new int[] {0,1}), NONE(new int[] {0,0});
	public final int[] coordinates;
	private DoorDirection(int[] ccoordinates) {
		this.coordinates = ccoordinates;
	}
}
