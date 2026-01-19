/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Holds all the information about the player.
 */

package clueGame;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import clueGame.Card.CardType;

public abstract class Player {
	private String name;
	private Color color;
	protected int row, col;
	protected double drawRow, drawCol;
	private ArrayList<Card> cards;
	private Set<Card> seenCards, inHand;
	private Random rand;
	private boolean movedBySuggestion;
	public Player(String name, Color color, int row, int col) {
		this.name = name;
		this.color = color;
		this.row = row;
		this.col = col;
		this.drawRow = row;
		this.drawCol = col;
		cards = new ArrayList<Card>();
		rand = new Random(System.nanoTime());
		seenCards = new HashSet<Card>();
		inHand = new HashSet<Card>();
		movedBySuggestion = false;
	};
	
	/*
	 * Returns a random card the player has that will disprove a suggestion
	 * If you cannot disprove it, return null
	 */
	public Card disproveSuggestion(Solution suggestion) {
		ArrayList<Card> hasCards = new ArrayList<Card>();
		for (int i = 0; i < cards.size(); i++) {
			if (cards.get(i).equals(suggestion.getRoomCard()) || 
				cards.get(i).equals(suggestion.getPersonCard()) ||
				cards.get(i).equals(suggestion.getWeaponCard())) {
				hasCards.add(cards.get(i));
			}
		}
		
		if (hasCards.size() > 1) {//if we have multiple choices, choose a random one
			return cards.get(getRandInt()%hasCards.size());
		}
		else if (hasCards.size() == 1) {//if there is only 1 card, choose that card
			return hasCards.get(0);
		}
		else {// if the size = 0 then we have no way to disprove and therefore return null
			return null;
		}
	}
	
	/*
	 * All of these methods are used for the moveBySuggestion flag.
	 * Allows us to see if we can include our current room as a valid target
	 */
	public boolean movedBySuggestion() {
		return movedBySuggestion;
	}
	
	public void updateMovedBySuggestion() {
		movedBySuggestion = true;
	}
	
	public void resetMovedBySuggestion() {
		movedBySuggestion = false;
	}
	
	/*
	 * Returns all the seen cards of a specific CardType
	 */
	public Set<Card> getSeenCardsType(CardType type){
		Set<Card> typeSeen = new HashSet<Card>();
		for (Card c : seenCards) {
			if (c.getCardType() == type) {
				typeSeen.add(c);
			}
		}
		return typeSeen;
	}
	
	public Set<Card> getHandCardsType(CardType type){
		Set<Card> typeHand = new HashSet<Card>();
		for (Card c : inHand) {
			if (c.getCardType() == type) {
				typeHand.add(c);
			}
		}
		return typeHand;
	}

	public void updateSeen(Card card) {
		if (!inHand.contains(card)) {
			seenCards.add(card);
		}
	}
	
	public void setLocation(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public void setLocation(BoardCell target) {
		this.row = target.getRow();
		this.col = target.getColumn();
	}
	
	//positive random integer
	protected int getRandInt() {
		return Math.abs(rand.nextInt());
	}
	
	public void updateHand(Card card) {
		cards.add(card);
		inHand.add(card);
	}
	
	public boolean equals(Player other) {
		return name.equals(other.getName()) && color.equals(other.getColor()) && row == other.getRow() && col == other.getCol(); 
	}
	
	public String getName() {
		return name;
	}
	
	public Color getColor() {
		return color;
	}
	
	public int getRow() {
		return row;
	}
	
	public int getCol() {
		return col;
	}

	public double getDrawRow() {
		return drawRow;
	}

	public double getDrawCol() {
		return drawCol;
	}

	public void setDrawLocation(double row, double col) {
		this.drawRow = row;
		this.drawCol = col;
	}
	
	public ArrayList<Card> getCards(){
		return cards;
	}
}
