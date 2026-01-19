/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 2/26/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Creates a new test board so you can find where you can move to/ play game
 */

/*
Class TestBoard (in experiment package) - contains our board. The class will include the following public methods:
A constructor probably empty.
void calcTargets( TestBoardCell startCell, int pathlength) – calculates legal targets for a move from startCell of length pathlength.
TestBoardCell getCell( int row, int col ) – returns the cell from the board at row, col.
Set<TestBoardCell> getTargets() – gets the targets last created by calcTargets()
*/

package experiment;

import java.util.Iterator;
import java.math.*;
import java.util.Set;
import java.util.TreeSet;

public class TestBoard {
	public Set<TestBoardCell> targets;
	private TestBoardCell[][] board;
	final static int COLS = 4;
	final static int ROWS = 4;
	public TestBoard() {
		board = new TestBoardCell[4][4];
		for(int x = 0; x < ROWS; x ++) {
			for (int y = 0; y < COLS; y ++) {
				board[x][y] = new TestBoardCell(x,y);
			}
		}
		for(int x = 0; x < 4; x ++) {
			for (int y = 0; y < 4; y ++) {
				//adds the adjacency in each cardinal axis.
				//The addAdjacency checks if its adding itself and doesn't add it in that case
				//the min and max are used to limit it between 0 and number of rows/collumns
				board[x][y].addAdjacency(board[Math.min(x+1, ROWS-1)][y]);
				board[x][y].addAdjacency(board[Math.max(x-1, 0)][y]);
				board[x][y].addAdjacency(board[x][Math.min(y+1, COLS-1)]);
				board[x][y].addAdjacency(board[x][Math.max(y-1, 0)]);
			}
		}
	}
	public void calcTargets(TestBoardCell startCell, int pathlength) {
		targets = new TreeSet<TestBoardCell>();
		//generate new treeset before recursively finding everything
		calcTargetsRec(startCell, pathlength);
	}
	private void calcTargetsRec(TestBoardCell startCell, int pathlength) {
		if (pathlength == 0 || startCell.isRoom()) {
			targets.add(startCell);
			return;
		}
		//flag is just used to see if we have visited it already in the recursive algorithm ie is it in the path to itself
		startCell.flag = true;
		Iterator<TestBoardCell> itr = startCell.getAdjList().iterator();
		while (itr.hasNext()) {
			TestBoardCell next = itr.next();
			if (!next.flag && !next.amOccupied()) {
				calcTargetsRec(next, pathlength-1);
			}
		}
		startCell.flag = false;
	}
	public TestBoardCell getCell( int row, int col ) {
		return board[row][col];
	}
	public Set<TestBoardCell> getTargets(){
		return targets;
	}
}
