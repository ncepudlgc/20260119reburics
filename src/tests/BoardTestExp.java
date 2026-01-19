/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 2/26/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Test the board and cell to make sure they work appropriately
 */

/*
Class BoardTestsExp (in tests) - JUnit test class. Includes:
@BeforeEach method to set up your BoardExp.
Methods to test the creation of adjacency lists for a 4x4 board, including:
top left corner (i.e., location [0][0])
bottom right corner (i.e., location [3][3])
a right edge (e.g., location [1][3])
a left edge (e.g., location [3][0])
Methods to test target creation on a 4x4 board (see examples below)
Test for behavior on empty 4x4 board.
Test for behavior with at least one cell being flagged as occupied.  A player cannot move into an occupied cell.
Test for behavior with at least one cell being flagged as a room.   A player used up all movement points upon entering a room.
*/

package tests;

import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.Set;
import experiment.TestBoard;
import experiment.TestBoardCell;

public class BoardTestExp {
	public TestBoard board;
	/*
	 * Sets up the board
	 */
	@BeforeEach
	public void setUp() {
		board = new TestBoard();
	}
	
	/*
	 * Tests adjacent tiles for various tiles
	 */
	@Test
	public void testAdjacency() {
		TestBoardCell cell = board.getCell(0,0);	//Test top left tile
		Set<TestBoardCell> testList = cell.getAdjList();
		Assert.assertTrue(testList.contains(board.getCell(1, 0)));
		Assert.assertTrue(testList.contains(board.getCell(0, 1)));
		Assert.assertEquals(2, testList.size());
		
		cell = board.getCell(1, 1);	//Test a middle tile
		testList = cell.getAdjList();
		Assert.assertTrue(testList.contains(board.getCell(1, 0)));
		Assert.assertTrue(testList.contains(board.getCell(0, 1)));
		Assert.assertTrue(testList.contains(board.getCell(1, 2)));
		Assert.assertTrue(testList.contains(board.getCell(2, 1)));
		Assert.assertEquals(4, testList.size());
		
		cell = board.getCell(2, 0);	//Test vertical edge
		testList = cell.getAdjList();
		Assert.assertTrue(testList.contains(board.getCell(1, 0)));
		Assert.assertTrue(testList.contains(board.getCell(2, 1)));
		Assert.assertTrue(testList.contains(board.getCell(3, 0)));
		
		cell = board.getCell(0, 2);	//Test horizontal edge
		testList = cell.getAdjList();
		Assert.assertTrue(testList.contains(board.getCell(1, 2)));
		Assert.assertTrue(testList.contains(board.getCell(0, 1)));
		Assert.assertTrue(testList.contains(board.getCell(0, 3)));
		
		cell = board.getCell(3, 3);	//Test bottom right tile
		testList = cell.getAdjList();
		Assert.assertTrue(testList.contains(board.getCell(2, 3)));
		Assert.assertTrue(testList.contains(board.getCell(3, 2)));
		Assert.assertEquals(2, testList.size());
	}
	
	/*
	 * Tests targets using different rolls and tiles
	 */
	@Test
	public void testTargetsNormal() {
		TestBoardCell cell = board.getCell(0, 0);	//Tests rolling a 3 on top left tile
		board.calcTargets(cell, 3);
		Set<TestBoardCell> targets = board.getTargets();
		Assert.assertEquals(6, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(3, 0)));
		Assert.assertTrue(targets.contains(board.getCell(2, 1)));
		Assert.assertTrue(targets.contains(board.getCell(1, 2)));
		Assert.assertTrue(targets.contains(board.getCell(0, 1)));
		Assert.assertTrue(targets.contains(board.getCell(1, 0)));
		Assert.assertTrue(targets.contains(board.getCell(0, 3)));
		
		cell = board.getCell(1,1);	//Tests rolling a 2 on a middle tile
		board.calcTargets(cell, 2);
		targets = board.getTargets();
		Assert.assertEquals(6, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0, 0)));
		Assert.assertTrue(targets.contains(board.getCell(2, 0)));
		Assert.assertTrue(targets.contains(board.getCell(0, 2)));
		Assert.assertTrue(targets.contains(board.getCell(2, 2)));
		Assert.assertTrue(targets.contains(board.getCell(3, 1)));
		Assert.assertTrue(targets.contains(board.getCell(1, 3)));
		
		cell = board.getCell(2,2);	//Tests rolling a 6 on a middle tile
		board.calcTargets(cell, 6);
		targets = board.getTargets();
		Assert.assertEquals(7, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0, 0)));
		Assert.assertTrue(targets.contains(board.getCell(2, 0)));
		Assert.assertTrue(targets.contains(board.getCell(0, 2)));
		Assert.assertTrue(targets.contains(board.getCell(1, 1)));
		Assert.assertTrue(targets.contains(board.getCell(3, 1)));
		Assert.assertTrue(targets.contains(board.getCell(1, 3)));
		Assert.assertTrue(targets.contains(board.getCell(3, 3)));
		
		board.getCell(2, 1).setRoom(true);	//Same as last test but with a room and obstacle
		board.getCell(0, 2).setOccupied(true);
		board.calcTargets(cell, 6);
		targets = board.getTargets();
		Assert.assertEquals(5, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(2, 1)));
		Assert.assertFalse(targets.contains(board.getCell(0, 2)));
		Assert.assertFalse(targets.contains(board.getCell(1, 3)));
		Assert.assertFalse(targets.contains(board.getCell(3, 3)));
		
		board.calcTargets(cell, 1);	//Tests rolling a 1 on a middle tile
		Assert.assertEquals(board.getTargets(), cell.getAdjList());
	}
	
}
