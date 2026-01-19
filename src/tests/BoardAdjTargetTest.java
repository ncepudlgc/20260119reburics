/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 3/3/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Test cell adjacencies to make sure they are correct
 */

package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Iterator;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.BoardCell;

public class BoardAdjTargetTest {
	private static Board board;
	
	//Sets up the board
	@BeforeAll
	public static void setUp() {
		// Board is singleton, get the only instance
		board = Board.getInstance();
		// set the file names to use my config files
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");		
		// Initialize will load config files 
		board.initialize();
	}
	
	// Test a variety of walkway scenarios
	// These tests are BROWN on the planning spreadsheet
	@Test
	public void testAdjacencyWalkways()
	{
		// Tests adjacency with only walkways
		Set<BoardCell> testList = board.getAdjList(12, 7);
		assertEquals(4, testList.size());
		assertTrue(testList.contains(board.getCell(12, 6)));
		assertTrue(testList.contains(board.getCell(11, 7)));
		assertTrue(testList.contains(board.getCell(13, 7)));
		assertTrue(testList.contains(board.getCell(12, 8)));
		
		// Tests next to room but not on door
		testList = board.getAdjList(5, 15);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(5, 14)));
		assertTrue(testList.contains(board.getCell(5, 16)));
		assertTrue(testList.contains(board.getCell(6, 15)));

		// Tests adjacent to edge, closet, and room
		testList = board.getAdjList(25, 21);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(25, 20)));
	}
	
	// Ensure that player does not move around within room
	// These cells are ORANGE on the planning spreadsheet
	@Test
	public void testAdjacenciesRooms()
	{
		// First, the Chamber that has two doors and a secret room
		Set<BoardCell> testList = board.getAdjList(3, 22);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(6, 20)));
		assertTrue(testList.contains(board.getCell(4, 18)));
		assertTrue(testList.contains(board.getCell(23, 1)));
		
		// Tests the Oasis
		testList = board.getAdjList(16, 2);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(16, 5)));
		
		// Tests the Manor door
		testList = board.getAdjList(22, 12);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(23, 5)));
		assertTrue(testList.contains(board.getCell(19, 12)));
		assertTrue(testList.contains(board.getCell(23, 18)));
	}
	
	// Ensure door locations include their rooms and also additional walkways
	// These cells are ORANGE on the planning spreadsheet
	@Test
	public void testAdjacencyDoor()
	{
		Set<BoardCell> testList = board.getAdjList(5, 13);
		assertEquals(4, testList.size());
		assertTrue(testList.contains(board.getCell(5, 12)));
		assertTrue(testList.contains(board.getCell(5, 14)));
		assertTrue(testList.contains(board.getCell(6, 13)));
		assertTrue(testList.contains(board.getCell(2, 12)));
		
		testList = board.getAdjList(20, 22);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(18, 22)));
		assertTrue(testList.contains(board.getCell(20, 21)));
		assertTrue(testList.contains(board.getCell(20, 23)));
	}
	
	// Ensure room cells don't have adjacent tiles
	@Test
	public void testAdjacencyOtherRoomTiles() 
	{
		Set<BoardCell> testList = board.getAdjList(9, 5);
		assertEquals(0, testList.size());
		
		testList = board.getAdjList(11, 22);
		assertEquals(0, testList.size());
		
		testList = board.getAdjList(23, 17);
		assertEquals(0, testList.size());
	}
	
	// Tests targets for the Emerald Emporium
	// These cells are BLUE on the planning spreadsheet
	@Test
	public void testTargetsEmporium() {
		//Roll a 1
		board.calcTargets(board.getCell(9, 3), 1);
		Set<BoardCell> targets = board.getTargets();
		assertEquals(2, targets.size());
		assertTrue(targets.contains(board.getCell(12, 5)));
		assertTrue(targets.contains(board.getCell(5, 5)));
		
		//Roll a 3
		board.calcTargets(board.getCell(9, 3), 3);
		targets = board.getTargets();
		assertEquals(8, targets.size());
		assertTrue(targets.contains(board.getCell(2, 3)));
		assertTrue(targets.contains(board.getCell(5, 7)));
		assertTrue(targets.contains(board.getCell(13, 4)));
		assertTrue(targets.contains(board.getCell(12, 7)));
		
		//Roll a 6
		board.calcTargets(board.getCell(9, 3), 6);
		targets = board.getTargets();
		assertEquals(29, targets.size());
		assertTrue(targets.contains(board.getCell(2, 3)));
		assertTrue(targets.contains(board.getCell(5, 0)));
		assertTrue(targets.contains(board.getCell(4, 9)));
		assertTrue(targets.contains(board.getCell(13, 1)));
		assertTrue(targets.contains(board.getCell(14, 8)));
	}
	
	// Tests targets for the Enchanted Garden Retreat
	// These cells are BLUE on the planning spreadsheet
	@Test
	public void testTargetsRetreat() {
		//Roll a 1
		board.calcTargets(board.getCell(24,22), 1);
		Set<BoardCell> targets = board.getTargets();
		assertEquals(2, targets.size());
		assertTrue(targets.contains(board.getCell(2, 3)));
		assertTrue(targets.contains(board.getCell(21, 19)));
			
		//Roll a 2
		board.calcTargets(board.getCell(24, 22), 2);
		targets = board.getTargets();
		assertEquals(4, targets.size());
		assertTrue(targets.contains(board.getCell(2, 3)));
		assertTrue(targets.contains(board.getCell(21, 18)));
		assertTrue(targets.contains(board.getCell(20, 19)));
		assertTrue(targets.contains(board.getCell(22, 19)));
			
		//Roll a 4
		board.calcTargets(board.getCell(24, 22), 4);
		targets = board.getTargets();
		assertEquals(10, targets.size());
		assertTrue(targets.contains(board.getCell(2, 3)));
		assertTrue(targets.contains(board.getCell(20, 21)));
		assertTrue(targets.contains(board.getCell(20, 17)));
		assertTrue(targets.contains(board.getCell(23, 18)));
		assertTrue(targets.contains(board.getCell(21, 18)));
	}
	
	// Tests targets for walkway spaces
	// These cells are BLUE on the planning spreadsheet
	@Test
	public void testTargetsInWalkway1() {
		// Roll a 1
		board.calcTargets(board.getCell(21, 6), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(3, targets.size());
		assertTrue(targets.contains(board.getCell(21, 5)));
		assertTrue(targets.contains(board.getCell(21, 7)));
		assertTrue(targets.contains(board.getCell(20, 6)));	
		
		// Roll a 3
		board.calcTargets(board.getCell(21, 6), 3);
		targets= board.getTargets();
		assertEquals(10, targets.size());
		assertTrue(targets.contains(board.getCell(21, 7)));
		assertTrue(targets.contains(board.getCell(18, 6)));
		assertTrue(targets.contains(board.getCell(23, 5)));
		assertTrue(targets.contains(board.getCell(21, 5)));
		
		// Roll a 4
		board.calcTargets(board.getCell(21, 6), 4);
		targets= board.getTargets();
		assertEquals(15, targets.size());
		assertTrue(targets.contains(board.getCell(22, 12)));
		assertTrue(targets.contains(board.getCell(17, 6)));
		assertTrue(targets.contains(board.getCell(23, 4)));	
		assertTrue(targets.contains(board.getCell(20, 3)));	
	}
	
	// Tests targets for walkway spaces
	// These cells are BLUE on the planning spreadsheet
	@Test
	public void testTargetsInWalkway2() {
		// Roll a 1
		board.calcTargets(board.getCell(14, 17), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(4, targets.size());
		assertTrue(targets.contains(board.getCell(14, 16)));
		assertTrue(targets.contains(board.getCell(14, 18)));
		assertTrue(targets.contains(board.getCell(13, 17)));
		assertTrue(targets.contains(board.getCell(15, 17)));
			
		// Roll a 2
		board.calcTargets(board.getCell(14, 17), 2);
		targets= board.getTargets();
		assertEquals(8, targets.size());
		assertTrue(targets.contains(board.getCell(12, 17)));
		assertTrue(targets.contains(board.getCell(13, 18)));
		assertTrue(targets.contains(board.getCell(14, 15)));
		assertTrue(targets.contains(board.getCell(16, 17)));
			
		// Roll a 4
		board.calcTargets(board.getCell(14, 17), 4);
		targets= board.getTargets();
		assertEquals(19, targets.size());
		assertTrue(targets.contains(board.getCell(18, 22)));
		assertTrue(targets.contains(board.getCell(18, 17)));
		assertTrue(targets.contains(board.getCell(14, 15)));	
		assertTrue(targets.contains(board.getCell(11, 16)));	
	}
	
	// Test to make sure occupied locations do not cause problems
	// These cells are PINK on the planning spreadsheet
	@Test
	public void testTargetsOccupied() {
		// Test a roll of 2 blocked directly to the right
		board.getCell(19, 17).setOccupied(true);
		board.calcTargets(board.getCell(19, 16), 2);
		board.getCell(19, 17).setOccupied(false);
		Set<BoardCell> targets = board.getTargets();
		assertEquals(7, targets.size());
		assertTrue(targets.contains(board.getCell(20, 15)));
		assertTrue(targets.contains(board.getCell(21, 16)));
		assertTrue(targets.contains(board.getCell(17, 16)));	
		assertFalse(targets.contains(board.getCell(19, 18)));
	
		// Test that we can get into a room, even if flagged as occupied
		board.getCell(23, 1).setOccupied(true);
		board.calcTargets(board.getCell(20, 4), 2);
		board.getCell(23, 1).setOccupied(false);
		targets= board.getTargets();
		assertEquals(7, targets.size());
		assertTrue(targets.contains(board.getCell(23, 1)));	
		assertTrue(targets.contains(board.getCell(19, 5)));	
		assertTrue(targets.contains(board.getCell(22, 4)));	
		
		// Test leaving a room with a blocked doorway
		board.getCell(9, 18).setOccupied(true);
		board.calcTargets(board.getCell(10, 22), 3);
		board.getCell(9, 18).setOccupied(false);
		targets= board.getTargets();
		assertEquals(8, targets.size());
		assertTrue(targets.contains(board.getCell(10, 16)));
		assertTrue(targets.contains(board.getCell(13, 21)));	
		assertTrue(targets.contains(board.getCell(14, 24)));
		assertFalse(targets.contains(board.getCell(8, 17)));
	}
}
