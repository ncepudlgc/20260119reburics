/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 2/26/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Stub for the board cell. Keeps track of its neighbors (ie where it can move)
 */

/*
Class TestBoardCell (in experiment package)- represents one cell in your grid. The class will include the following public methods:
A constructor that has passed into it the row and column for that cell.
A setter to add a cell to this cells adjacency list, void addAdjacency( TestBoardCell cell ).
Set<TestBoardCell> getAdjList() – returns the adjacency list for the cell
A setter (and perhaps a getter) for indicating a cell is part of a room (void setRoom(boolean) and perhaps boolean isRoom()).
A setter and perhaps a getter for indicating a cell is occupied by another player (void setOccupied(boolean), boolean getOccupied()).
 */

package experiment;

import java.util.TreeSet;
import java.util.Objects;
import java.util.Set;

public class TestBoardCell implements Comparable<TestBoardCell> {
	private Set<TestBoardCell> adjList;
	private int row, col;
	private boolean room, occupied;
	public boolean flag;
	public TestBoardCell(int row, int col) {
		this.row = row;
		this.col = col;
		occupied = false;
		room = false;
		flag = false;
		adjList = new TreeSet<TestBoardCell>();
	}
	void addAdjacency(TestBoardCell cell) {
		if (this == cell) {
			return;
		}
		adjList.add(cell);
	}
	public Set<TestBoardCell> getAdjList(){
		return adjList;
	}
	public boolean isRoom() {
		return room;
	}
	public void setRoom(boolean room) {
		this.room = room;
	}
	public boolean amOccupied() {
		return occupied;
	}
	public void setOccupied(boolean occupied) {
		this.occupied = occupied;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TestBoardCell other = (TestBoardCell) obj;
		return col == other.col && row == other.row;
	}
	@Override
	public int compareTo(TestBoardCell o) {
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
		return "TestBoardCell [row=" + row + ", col=" + col + "]";
	}
	
}
