/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Displays the game controls and information that is returned from suggestions.
 */

package clueGame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;

import clueGame.Card.CardType;

public class GameControlPanel extends JPanel implements ActionListener {
	private JTextField diceRoll, person, guess, guessResult;
	private JButton next, accusation;
	
	/**
	 * Constructor for the panel, it does 90% of the work
	 */
	public GameControlPanel()  {
		setLayout(new GridLayout(2,0));
		setPreferredSize(new Dimension(750,180));
		add(createTopPannel());
		add(createGuessPanel());	
	}
	
	/*
	 * Sets up the top row with the turn, roll, and the two buttons
	*/
	private JPanel createTopPannel() {
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(1,4));
		panel.add(createTurnPanel());
		panel.add(createDicePanel());
		next = new JButton("NEXT!");
		accusation = new JButton("Make Accusation");
		next.addActionListener(this);
		accusation.addActionListener(this);
		panel.add(accusation);
		panel.add(next);
		return panel;
	}
	
	/*
	 * Setup the turn box to tell who it is. Defaults as blank. Will be filled later.
	 */
	private JPanel createTurnPanel() {
	 	JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(2,1));
		JLabel label = new JLabel("Whose turn?",SwingConstants.CENTER);
		label.setVerticalAlignment(SwingConstants.BOTTOM);
		panel.add(label);
		
		person = new JTextField();
		person.setEditable(false);
		panel.add(person);
		return panel;
	}
	
	
	/*
	 * Creates a blank space to show what you rolled on the dice
	 */
	private JPanel createDicePanel() {
	 	JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(1,2));
		
	 	JPanel p = new JPanel();
		
		JLabel label = new JLabel("Roll: ",SwingConstants.RIGHT);
		label.setVerticalAlignment(SwingConstants.TOP);
		panel.add(label);
		
		diceRoll = new JTextField("",1);
		diceRoll.setEditable(false);
		diceRoll.setPreferredSize(new Dimension(20,50));
		diceRoll.setAlignmentY(TOP_ALIGNMENT);

		p.add(label);
		p.add(diceRoll);
		
		panel.add(p,BorderLayout.NORTH);
		
		return panel;
	}
	
	private JPanel createGuessPanel() {
	 	JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(0,2));
		guess = new JTextField(20);
		guessResult = new JTextField(20);
		panel.add(createBoarderedTextFeild("Guess",guess));
		panel.add(createBoarderedTextFeild("Guess Result",guessResult));
		return panel;
	}
	
	/*
	 * allows for arbitrary creation of text field as code was repeated multiple times in this class.
	 */
	private JPanel createBoarderedTextFeild(String name, JTextField text) {
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(1,0));
		panel.setBorder(new TitledBorder (new EtchedBorder(), name));
		text.setEditable(false);
		panel.add(text);
		return panel;
	}
	
	/*
	 * Sets the player name and then colors the box ourselves.
	 */
	public void setTurn(Player player, int num) {
		diceRoll.setText(num + "");
		person.setBackground(player.getColor());
		person.setText(player.getName());
	}
	
	public void setGuess(String string) {
		guess.setText(string);
	}
	
	public void setGuessResult(String result) {
		guessResult.setText(result);
	}
	
	public JTextField getGuessBox() {
		return guess;
	}
	
	public JTextField getGuessResultBox() {
		return guessResult;
	}
	
	/**
	 * Main to test the panel
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		GameControlPanel panel = new GameControlPanel();  // create the panel
		JFrame frame = new JFrame();  // create the frame 
		frame.setContentPane(panel); // put the panel in the frame
		frame.setSize(750, 180);  // size the frame
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		frame.setVisible(true); // make it visible
		
		// test filling in the data
		panel.setTurn(new ComputerPlayer( "Col. Mustard", Color.orange, 0, 0), 5);
		panel.setGuess( "I have no guess!");
		panel.setGuessResult( "So you have nothing?");
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Board board = Board.getInstance();
		if (e.getSource() == next) { //if the next button
			board.next(); //handling for whether it can actually be hit is handled internally.
		}
		else if (e.getSource() == accusation) { //if its the accusation button
			if (board.isPlayerTurn() && board.getPlayerMoveFlag()) {//Its the players turn and they haven't moved yet
				board.makeSuggestionMenu(true);
			}
			else { //display error message when you click at the wrong time
				JFrame makeAccusationError = new JFrame();
				String message = "You can only use this button at the start of your turn!";
				makeAccusationError.setTitle("Cannot use now");
				JOptionPane.showMessageDialog(makeAccusationError, message);
			}
		}
	}
}