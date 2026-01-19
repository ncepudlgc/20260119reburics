/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Card holds the important information for each card
 */
package clueGame;

import java.util.Objects;

public class Card {
	@Override
	public int hashCode() {
		return Objects.hash(cardName);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Card other = (Card) obj;
		return Objects.equals(cardName, other.cardName);
	}

	public enum CardType {ROOM, WEAPON, PERSON};
	private String cardName;
	private CardType cardType;
	
	public Card(String name, String type) {
		cardName = name;
		if (type.equals("Room"))
			cardType = CardType.ROOM;
		else if (type.equals("Weapon"))
			cardType = CardType.WEAPON;
		else 
			cardType = CardType.PERSON;
	}
	
	public boolean equals(Card other) {
		return cardName.equals(other.getCardName()) && cardType == other.getCardType();
	}
	
	public String getCardName() {
		return cardName;
	}
	
	public CardType getCardType() {
		return cardType;
	}
}
