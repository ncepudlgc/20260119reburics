/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: The solution is a guess of a room, person, and a weapon. Anything that is a guess (accusation/suggestion) uses this.
 */

package clueGame;

public class Solution {
	Card room, person, weapon;
	
	public Solution(Card room, Card person, Card weapon) {
		this.room = room;
		this.person = person;
		this.weapon = weapon;
	}
	
	public Card getRoomCard() {
		return room;
	}
	
	public Card getPersonCard() {
		return person;
	}
	
	public Card getWeaponCard() {
		return weapon;
	}
	
	//if any card in the solution equals the testing card.
	public boolean isCardInside(Card card) {
		return room.equals(card) || person.equals(card) || weapon.equals(card);
	}
	
	public boolean equals(Solution other) {
		return room.equals(other.getRoomCard()) && person.equals(other.getPersonCard()) && weapon.equals(other.getWeaponCard());
	}
}
