/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: This displays all the cards that we know for a specific player
 */

package clueGame;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;

import clueGame.Card.CardType;

public class KnownCardPanel extends JPanel {

	public KnownCardPanel(Player player)  {
		createPanel(player);
	}
	
	public void redrawPanel(Player player) {
		this.removeAll();
		createPanel(player);
		revalidate();
	}
	
	/**
	 * Creates the panel. Moved to separate function so that redrawWorks better.
	 */
	private void createPanel(Player player) {
		Board board = Board.getInstance();
		setLayout(new GridLayout(1,0));
		JPanel panel = new JPanel();
		panel.setPreferredSize(new Dimension(220,750));
		panel.setLayout(new GridLayout(3,0));
		panel.setBorder(new TitledBorder (new EtchedBorder(), "Known Cards"));
		panel.add(createCardTypePanel("People",CardType.PERSON,player,board));
		panel.add(createCardTypePanel("Rooms",CardType.ROOM,player,board));
		panel.add(createCardTypePanel("Weapons",CardType.WEAPON,player,board));
		add(panel);
		
	}
	
	
	/*
	 * Creates 1/3 of the the panel. Specifies for each of the different types: room, player, weapon
	 */
	private JPanel createCardTypePanel(String cardType, CardType type, Player player, Board board) {
		Set<Card> inHandCards = player.getHandCardsType(type);
		Set<Card> seenCards = player.getSeenCardsType(type);
		
		JPanel panel = new JPanel();
		panel.setBorder(new TitledBorder (new EtchedBorder(), cardType));
		panel.setLayout(new GridLayout(0,1));
		JLabel inHand = new JLabel("In Hand:");
		inHand.setVerticalAlignment(SwingConstants.BOTTOM);
		panel.add(inHand);
		
		//does the top half with the cards in the hand.
		for (Card c : inHandCards) {
			JTextField inHandText = new JTextField(c.getCardName(),1);
			inHandText.setEditable(false);
			panel.add(inHandText);
		}
		if (inHandCards.size() == 0) {
			JTextField inHandText = new JTextField("None",1);
			inHandText.setEditable(false);
			panel.add(inHandText);
		}
		
		JLabel seen = new JLabel("Seen:");
		seen.setVerticalAlignment(SwingConstants.BOTTOM);
		panel.add(seen);

		//does the bottom half with the cards the player has seen.
		for (Card c : seenCards) {
			JTextField seenText = new JTextField(c.getCardName(),1);
			seenText.setEditable(false);
			seenText.setBackground(board.getPlayerWithCard(c).getColor());
			panel.add(seenText);
		}
		if (seenCards.size() == 0) {
			JTextField seenText = new JTextField("None",1);
			seenText.setEditable(false);
			panel.add(seenText);
		}
		
		return panel;
	}

	
	
	/**
	 * Main to test the panel
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		Board board = Board.getInstance();
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();
		Player player = board.getPlayer(0);
		
		KnownCardPanel panel = new KnownCardPanel(player);  // create the panel
		JFrame frame = new JFrame();  // create the frame 
		frame.setContentPane(panel); // put the panel in the frame
		frame.setSize(180, 750);  // size the frame
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		frame.setVisible(true); // make it visible
		
		for (int i = 0; i < 12; i ++) {
			player.updateSeen(board.getRandomCard(i));
		}
		
		panel.redrawPanel(player);
	}
}
