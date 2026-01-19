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
import clueGame.Card;
import clueGame.Card.CardType;
import clueGame.ComputerPlayer;
import clueGame.HumanPlayer;
import clueGame.Player;
import clueGame.Room;
import clueGame.Solution;

public class GameSolutionTest {
	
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
	public void checkAccusation() {
		//Correct cards
		Card card1 = board.getSolution().getRoomCard();
		Card card2 = board.getSolution().getPersonCard();
		Card card3 = board.getSolution().getWeaponCard();
		//Incorrect cards
		Card card4 = new Card("Bad", "Room");
		Card card5 = new Card("Bad", "Player");
		Card card6 = new Card("Bad", "Weapon");
		
		assertTrue(board.checkAccusations(new Solution(card1, card2, card3)));
		assertFalse(board.checkAccusations(new Solution(card4, card2, card3)));
		assertFalse(board.checkAccusations(new Solution(card1, card5, card3)));
		assertFalse(board.checkAccusations(new Solution(card1, card2, card6)));
		assertFalse(board.checkAccusations(new Solution(card4, card5, card6)));
	}
	
	@Test
	public void disproveSuggestion() {
		Card card1 = new Card("Emerald Emporium", "Room");
		Card card2 = new Card("Colonel Mustard", "Player");
		Card card3 = new Card("Spoon", "Weapon");
		Card card4 = new Card("Bad", "Room");
		Card card5 = new Card("Bad", "Player");
		Card card6 = new Card("Bad", "Weapon");
		
		HumanPlayer player = new HumanPlayer("", new Color(0,0,0), 0, 0);
		player.updateHand(card1);
		player.updateHand(card2);
		player.updateHand(card3);
		
		Solution sug1 = new Solution(card1, card2, card3);
		Solution sug2 = new Solution(card4, card5, card6);
		Solution sug3 = new Solution(card5, card2, card6);
		
		int roomCount=0, personCount=0, weaponCount=0;
		for (int i = 0; i < 50; i++) {
			Card show = player.disproveSuggestion(sug1);
			if (show.getCardType() == CardType.ROOM) {
				roomCount++;
			}
			else if (show.getCardType() == CardType.PERSON) {
				personCount++;
			}
			else if (show.getCardType() == CardType.WEAPON) {
				weaponCount++;
			}
		}
		assertTrue(roomCount >= 5);
		assertTrue(personCount >= 5);
		assertTrue(weaponCount >= 5);
		
		assertEquals(player.disproveSuggestion(sug2), null);
		
		assertTrue(player.disproveSuggestion(sug3).equals(card2));
	}
	
	public void handleSuggestion() {
		Card card1 = board.getSolution().getRoomCard();
		Card card2 = board.getSolution().getPersonCard();
		Card card3 = board.getSolution().getWeaponCard();
		Solution correct = new Solution(card1, card2, card3);
		//nobody can disprove a correct suggestion
		assertTrue(board.checkSuggestion(correct,board.getPlayer(1)) == null);
		
		Card disproveCard = board.getPlayer(0).getCards().get(0);
		switch (disproveCard.getCardType()) {
		case ROOM:	 card1 = disproveCard; break;
		case PERSON: card2 = disproveCard; break;
		case WEAPON: card3 = disproveCard; break;
		}
		Solution badSolution = new Solution(card1, card2, card3);
		//check if human can disprove it
		assertTrue(board.checkSuggestion(badSolution,board.getPlayer(1)).equals(disproveCard));
		
		card1 = board.getSolution().getRoomCard();
		card2 = board.getSolution().getPersonCard();
		card3 = board.getSolution().getWeaponCard();
		disproveCard = board.getPlayer(0).getCards().get(1);
		switch (disproveCard.getCardType()) {
		case ROOM:	 card1 = disproveCard; break;
		case PERSON: card2 = disproveCard; break;
		case WEAPON: card3 = disproveCard; break;
		}
		badSolution = new Solution(card1, card2, card3);
		//check that nobody can disprove because player[1] is accuser and has the card
		assertTrue(board.checkSuggestion(badSolution,board.getPlayer(1)) == null);
		
		card1 = board.getSolution().getRoomCard();
		card2 = board.getSolution().getPersonCard();
		card3 = board.getSolution().getWeaponCard();
		Card firstDisprove = new Card("","");
		Card secondDisprove = new Card("","");;
		boolean exit = false;
		for (int i = 1; i < board.getNumPlayers() && !exit; i ++) {
			for (int j = i+1; j < board.getNumPlayers() && !exit; j ++) {
				for (int f = 0; f < 3 && !exit; f ++) {
					for (int s = 0; s < 3 && !exit; s ++) {
						firstDisprove = board.getPlayer(i).getCards().get(f);
						secondDisprove = board.getPlayer(j).getCards().get(s);
						if (firstDisprove.getCardType() != secondDisprove.getCardType()) {
							exit = true;
						}
					}
				}
			}
		} //first disprove and second disprove are now two different things that can disprove our suggestion
		switch (firstDisprove.getCardType()) {
		case ROOM:	 card1 = firstDisprove; break;
		case PERSON: card2 = firstDisprove; break;
		case WEAPON: card3 = firstDisprove; break;
		}
		switch (secondDisprove.getCardType()) {
		case ROOM:	 card1 = secondDisprove; break;
		case PERSON: card2 = secondDisprove; break;
		case WEAPON: card3 = secondDisprove; break;
		}
		badSolution = new Solution(card1, card2, card3);
		//check it can be disproved by the first on and not the second one
		assertTrue(board.checkSuggestion(badSolution,board.getPlayer(0)).equals(firstDisprove));
		assertFalse(board.checkSuggestion(badSolution,board.getPlayer(0)).equals(secondDisprove));		
	}
}
