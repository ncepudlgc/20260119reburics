/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: ComputerPlayer handles all of the logic needed for turns done by the computer
 */
package clueGame;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;

public class ComputerPlayer extends Player {
	private Set<Card> unseenPerson,unseenWeapons,unseenRoom;
	Solution correctGuess;

	public ComputerPlayer(String name, Color color, int row, int col) {
		super(name, color, row, col);
		unseenPerson = new HashSet<Card>();
		unseenWeapons = new HashSet<Card>();
		unseenRoom = new HashSet<Card>();
		correctGuess = null;
	}
	
	@Override
	public void updateHand(Card card) {
		super.updateHand(card);
		updateSeen(card);
	}

	@Override
	public void updateSeen(Card card) {
		super.updateSeen(card);
		switch (card.getCardType()) {
		case PERSON: unseenPerson.remove(card); break;
		case WEAPON: unseenWeapons.remove(card); break;
		case ROOM: unseenRoom.remove(card); break;
		}
	}

	public void loadCard(Card card) {
		switch (card.getCardType()) {
		case PERSON: unseenPerson.add(card); break;
		case WEAPON: unseenWeapons.add(card); break;
		case ROOM: unseenRoom.add(card); break;
		}
	}
	
	/*
	 * Creates a suggestion by randomly picking cards that they haven't seen yet
	 */
	public Solution makeSugestion(Card room) {
		Iterator<Card> people = unseenPerson.iterator();
		Iterator<Card> weapons = unseenWeapons.iterator();

		Card person = people.next();
		int randP = getRandInt()%unseenPerson.size();
		for (int i = 0; i < randP; i ++) {
			person = people.next();
		}
		Card weapon = weapons.next();
		int randW = getRandInt()%unseenWeapons.size();
		for (int i = 0; i < randW; i ++) {
			weapon = weapons.next();
		}
		return new Solution(room,person,weapon);
	}
	
	/*
	 * Does everything a player can do in a turn (Make an accusation if possible, move, make a suggestion)
	 */
	public void doTurn() {
		Board board = Board.getInstance();
		if (correctGuess != null) { // Makes accusation if the player knows what the game solution is 
			board.makeAccusation(correctGuess,this);
			return;
		}
		if (unseenPerson.size()*unseenWeapons.size()*unseenRoom.size() <= 1) { // the make accusation if the probability we get it right is high
			int randomIndex = getRandInt()%unseenRoom.size();
			Iterator<Card> randomRoomCardIterator = unseenRoom.iterator();
			Card randomRoom = randomRoomCardIterator.next();
			for (int i = 0; i < randomIndex; i ++) {
				randomRoom = randomRoomCardIterator.next();
			}
			board.makeAccusation(makeSugestion(randomRoom),this);
			return;
		}
		board.getCell(row, col).setOccupied(false);
		setLocation(selectTarget());
		if (board.getRoomFromLocation(row, col).getName().equals("Walkway")) { // Ends turn if player ends up in walkway
			board.getCell(row, col).setOccupied(true);
			return;
		}
		// Make suggestion if turn ends in room
		Solution guess = makeSugestion(board.getCard(board.getRoomFromLocation(row, col).getName()));
		Card answer = board.checkSuggestion(guess, this);
		if (answer == null) { //The only time this happens is when we have made an accusation that nobody can disprove
			correctGuess = guess; //The ai would only make this suggestion once it found the answer
		}
	}

	/*
	 * Randomly chooses between valid targets or enters room they have not seen the card for yet
	 */
	public BoardCell selectTarget() {
		Board board = Board.getInstance();
		
		ArrayList<BoardCell> targets = new ArrayList<BoardCell>();
		Iterator<BoardCell> cells = board.getTargets().iterator();
		while (cells.hasNext()) {
			targets.add(cells.next());
		}
		ArrayList<Room> rooms = new ArrayList<Room>();
		for (BoardCell cell: targets) {
			if (cell.isRoom()) { // Adds cell to room list if it is a room
				Room room = board.getRoom(cell);
				Card roomCard = board.getCard(room.getName());
				if (unseenRoom.contains(roomCard))
					rooms.add(room);
			}
		}
		BoardCell cell = null;
		// Decides whether the player should go to only room available, a random room, or a random walkway tile
		if (rooms.size() == 1) {
			cell = rooms.get(0).getCenterCell();
		}
		else if (rooms.size() > 1) {
				int randR = getRandInt()%rooms.size();
				cell = rooms.get(randR).getCenterCell();
		}
		else {
			int randR = getRandInt()%targets.size();
			cell = targets.get(randR);
		}
		
		return cell;
	}
}
