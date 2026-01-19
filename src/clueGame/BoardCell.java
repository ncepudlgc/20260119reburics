/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 3/2/2024
 * Collaborators: None
 * Sources: None
 * Purpose: BoardCell makes up the gameboard. Has information about its neighbors and its room
 */

package clueGame;

import java.util.TreeSet;
import java.util.Set;

public class BoardCell implements Comparable<BoardCell>{
	private Set<BoardCell> adjList;
	private int row, col;
	private char initial, secretPassage;
	private DoorDirection doorDirection;
	private boolean roomLabel, roomCenter, occupied, isSecretPassage;
	private Room room;
	public boolean flag;
	
	public BoardCell(int row, int col) {
		this.row = row;
		this.col = col;
		adjList = new TreeSet<BoardCell>();
		doorDirection = DoorDirection.NONE;
		roomLabel = false;
		roomCenter = false;
		occupied = false;
		isSecretPassage = false;
	}
	
	/*
	 * Fills the adjacency list with the cell put in as the parameter
	 */
	void addAdjacency(BoardCell cell) {
		if (this == cell) {
			return;
		}
		//we add edges if both are walkways
		if (this.initial == 'W' && cell.initial == 'W') {
			adjList.add(cell);
			return;
		}
		else if (this.initial != cell.initial) { //they are in seperate rooms
			if (this.isDoorway() && cell.isRoomCenter()) { // we only add if its a doorway -> pointing to center
				adjList.add(cell);
				return;
			}
			if (cell.isDoorway() && this.isRoomCenter()) {
				adjList.add(cell);
				return;
			}
			if (cell.isRoomCenter() && this.isRoomCenter()) { //This is adding secret passages
				adjList.add(cell);
				return;
			}
		}
	}
	
	public void setSecretPassage(char key) {
		secretPassage = key;
		isSecretPassage = true;
	}
	
	public char getSecretPassage() {
		return secretPassage;
	}
	
	public boolean isSecretPassage() {
		return isSecretPassage;
	}
	
	public void setDoorDirection(char dir) {
		switch (dir) {
		case '^':
			doorDirection = DoorDirection.UP;
			break;
		case 'v':
			doorDirection = DoorDirection.DOWN;
			break;
		case '<':
			doorDirection = DoorDirection.LEFT;
			break;
		case '>':
			doorDirection = DoorDirection.RIGHT;
			break;
		}
	}
	
	public void setRoomLabel() {
		roomLabel = true;
	}
	
	public void setRoomCenter() {
		roomCenter = true;
	}
	
	public char getInitial() {
		return initial;
	}
	
	public void setInitial(char i) {
		initial = i;
	}
	
	public boolean isLabel() {
		return roomLabel;
	}
	
	public boolean isRoomCenter() {
		return roomCenter;
	}
	
	public boolean isDoorway() {
		return doorDirection != DoorDirection.NONE;
	}
	
	public DoorDirection getDoorDirection() {
		return doorDirection;
	}
	
	public Set<BoardCell> getAdjList(){
		return adjList;
	}
	public boolean isRoom() {
		return !(room.getName().equals("Unused") || room.getName().equals("Walkway"));
	}
	public Room getRoom() {
		return room;
	}
	public void setRoom(Room room) {
		this.room = room;
	}
	public boolean amOccupied() {
		return occupied;
	}
	public void setOccupied(boolean occupied) {
		this.occupied = occupied;
	}
	public int getRow() {
		return row;
	}
	public int getColumn() {
		return col;
	}
	
	// Functions for the comparable interface
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BoardCell other = (BoardCell) obj;
		return col == other.col && row == other.row;
	}
	@Override
	public int compareTo(BoardCell o) {
		// TODO Auto-generated method stub
		if (o.row == row) {
			if (o.col == col) {
				return 0;
			}
			if (col > o.col) {
				return 1;
			}
			return -1;
		}
		if (row > o.row) {
			return 1;
		}
		return -1;
	}
	
	@Override
	public String toString() {
		return "BoardCell [row=" + row + ", col=" + col + "]";
	}
}
