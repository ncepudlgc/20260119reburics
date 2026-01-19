package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.BoardCell;
import clueGame.Card;
import clueGame.Card.CardType;
import clueGame.ComputerPlayer;
import clueGame.HumanPlayer;
import clueGame.Player;
import clueGame.Room;
import clueGame.Solution;

public class ComputerAITest {
	
	private static Board board;

	@BeforeAll
	public static void setUp() {
		// Board is singleton, get the only instance
		board = Board.getInstance();
		// set the file names to use my config files
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		// Initialize will load BOTH config files
		board.initialize();
	}
	
	@Test
	public void selectTargets() {
		ComputerPlayer p1 = (ComputerPlayer)board.getPlayer(1);
		p1.setLocation(15, 19);
		
		int cell1 = 0, cell2 = 0, cell3 = 0, cell4 = 0;
		BoardCell cell;
		board.calcTargets(board.getCell(p1.getRow(), p1.getCol()),1);
		for (int i = 0; i < 30; i++) {
			cell = p1.selectTarget();
			if (cell.equals(board.getCell(15, 18))) {
				cell1++;
			}
			else if (cell.equals(board.getCell(14,19))){
				cell2++;
			}
			else if (cell.equals(board.getCell(15, 20))) {
				cell3++;
			}
			else if (cell.equals(board.getCell(16, 19))) {
				cell4++;
			}
		}
		//Checks that it randomly goes to each cell except cell4 (room cell)
		assertTrue(cell1 >= 5);
		assertTrue(cell2 >= 5);
		assertTrue(cell3 >= 5);
		assertTrue(cell4 == 0);
		
		//Checks that player goes into room when able to
		p1.setLocation(4, 8);
		p1.loadCard(board.getCard("Serenity Suite"));
		p1.loadCard(board.getCard("Tranquility Terrace"));
		board.calcTargets(board.getCell(p1.getRow(), p1.getCol()),2);
		cell = p1.selectTarget();
		assertTrue(cell.equals(board.getCell(2, 12)));
		
		int room1 = 0, room2 = 0;
		board.calcTargets(board.getCell(p1.getRow(), p1.getCol()),3);
		for (int i = 0; i < 20; i++) {
			if (i == 5) {
				p1.updateSeen(board.getCard("Serenity Suite"));
			}
			cell = p1.selectTarget();
			if (cell.equals(board.getCell(2, 12))) {
				room1++;
			}
			if (cell.equals(board.getCell(2, 3))) {
				room2++;
			}
		}
		//Checks random room assignment and that player goes to unseen room
		assertTrue(room1 <= 5);
		assertTrue(room2 >= 10);
	}
	
	@Test
	public void createSuggestion() {
		Solution correctSolution = board.getSolution();
		// if the player sees literally every other card then solution -> do they get the right answer
		ComputerPlayer p1 = (ComputerPlayer)board.getPlayer(1);
		for (int i = 0; i < board.getNumCards(); i ++) {
			Card c = board.getCard(i);
			if (!board.getSolution().isCardInside(c))
				p1.updateSeen(c);
		}
		assertTrue(p1.makeSugestion(correctSolution.getRoomCard()).equals(correctSolution));
		
		//check we chose a random combination of weapon and person
		Map<Card, Integer> selection = new HashMap<Card, Integer>();
		ComputerPlayer p2 = (ComputerPlayer)board.getPlayer(2);
		for (int i = 0; i < 1000; i ++) {
			Solution temp = p2.makeSugestion(null);
			if (!selection.containsKey(temp.getPersonCard())) {
				selection.put(temp.getPersonCard(), 0);
			}
			selection.put(temp.getPersonCard(), selection.get(temp.getPersonCard())+1);
			if (!selection.containsKey(temp.getWeaponCard())) {
				selection.put(temp.getWeaponCard(), 0);
			}
			selection.put(temp.getWeaponCard(), selection.get(temp.getWeaponCard())+1);
		}
		
		for (int i = 0; i < board.getNumCards(); i ++) {
			if (board.getCard(i).getCardType() != Card.CardType.ROOM && p2.disproveSuggestion(new Solution(correctSolution.getRoomCard(),board.getCard(i),board.getCard(i))) == null) {
				assertTrue(selection.get(board.getCard(i)) > 5);
			}
		}
		
		ComputerPlayer p3 = (ComputerPlayer)board.getPlayer(3);
		int[] rows = {2,3,9,10,16,18,22,23,23};
		int[] cols = {12,22,3,22,2,22,12,1,22};
		//Test that the player's guess is in the correct room for every room
		for (int i = 0; i < 9; i ++) { 
			p3.setLocation(rows[i],cols[i]);
			Card c = new Card(board.getRoomFromLocation(p3.getRow(),p3.getCol()).getName(),"Room");
			assertTrue(board.getComputerSuggestion(3).getRoomCard().equals(c));
		}
	}
}
