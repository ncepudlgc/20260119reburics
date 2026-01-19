package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Color;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.Card;
import clueGame.ComputerPlayer;
import clueGame.HumanPlayer;
import clueGame.Player;

public class GameSetupTests {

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
	public void testPlayers() {
		Player[] players = new Player[6];
		players[0] = new HumanPlayer("Colonel Mustard", new Color(220, 200, 0), 0, 16);
		players[1] = new ComputerPlayer("Professor Plum", new Color(204, 0, 204), 4, 0);
		players[2] = new ComputerPlayer("Miss Scarlet", new Color(255, 17, 17), 14, 0);
		players[3] = new ComputerPlayer("Mrs. Peacock", new Color(100, 100, 255), 25, 4);
		players[4] = new ComputerPlayer("Mr. Green", new Color(0, 153, 0), 25, 19);
		players[5] = new ComputerPlayer("Dr. Orchid", new Color(255, 0, 127), 16, 25);
		
		assertEquals(board.getNumPlayers(), 6);
		
		assertEquals(board.getPlayer(0).getClass(), HumanPlayer.class);
		for (int i = 1; i < 6; i ++) {
			assertEquals(board.getPlayer(i).getClass(), ComputerPlayer.class);
		}
		
		for (int i = 0; i < 6; i ++) {
			assertTrue(board.getPlayer(i).equals(players[i]));
		}	
	}
	
	@Test
	public void testCards() {
		
		assertEquals(board.getNumCards(), 21); //check we made all the cards
		
		Card[] cards = new Card[3];
		cards[0] = new Card("Tranquility Terrace", "Room");
		cards[1] = new Card("Professor Plum", "Player");
		cards[2] = new Card("Spoon", "Weapon");
		
		//Checks that each card is what it should be
		assertTrue(board.getCard(0).equals(cards[0]));
		assertTrue(board.getCard(11).equals(cards[1]));
		assertTrue(board.getCard(16).equals(cards[2]));
		
		
	}
	
	@Test
	public void testSolution() {

		//Checks that the solution is instantiated
		assertTrue(board.getSolution() != null);
		
		//check none of its cards are duplicates
		for (int i = 0; i < 6; i ++) {
			for (Card c1 : board.getPlayer(i).getCards()) {
				assertFalse(c1.equals(board.getSolution().getRoomCard()));
				assertFalse(c1.equals(board.getSolution().getPersonCard()));
				assertFalse(c1.equals(board.getSolution().getWeaponCard()));
			}
		}
	}
	
	@Test
	public void testDuplicates() {
		//check nobody has same cards
		for (int i = 0; i < 6; i ++) {
			for (int j = i+1; j < 6; j ++) {
				for (Card c1 : board.getPlayer(i).getCards()) {
					for (Card c2 : board.getPlayer(j).getCards()) {
						assertFalse(c1.equals(c2));
					}
				}
			}
		}
	}
	
	@Test
	public void testDeal() {
		int sum = 3;
		int max = board.getPlayer(0).getCards().size();
		int min = board.getPlayer(0).getCards().size();
		for (int i = 0; i < 6; i ++) { //check all 21 cards are dealt
			int size = board.getPlayer(i).getCards().size();
			sum += size;
			max = Math.max(max, size);
			min = Math.min(min, size);
		}
		assertEquals(sum, 21);
		assertTrue(max-min <= 1); //checks they all have roughly same number of cards
	}
}
