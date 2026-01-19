/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: ClueGame creates the board and combines every panel into one JFrame
 **/
package clueGame;

import java.awt.BorderLayout;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class ClueGame extends JPanel{
	public static ClueGame instance;
	private JFrame frame;
	
	public ClueGame() {
		Board board = Board.getInstance();
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();
		BoardPanel boardPanel = new BoardPanel();  // create the panel
		GameControlPanel controlPanel = new GameControlPanel();  // create the panel
		KnownCardPanel cardPanel = new KnownCardPanel(board.getPlayer(0));  // create the panel
		board.loadPanels(boardPanel,controlPanel,cardPanel);
		frame = new JFrame();  // create the frame
		frame.getContentPane().add(cardPanel,BorderLayout.EAST);
		frame.getContentPane().add(controlPanel,BorderLayout.SOUTH);
		frame.getContentPane().add(boardPanel,BorderLayout.CENTER);
		frame.setSize(900, 900);  // size the frame
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		frame.setVisible(true); // make it visible
		frame.setTitle("ClueGame");
		board.initBoardDisplay();
		
		JFrame welcomeToClue = new JFrame();
		String message = "You are " + board.getPlayer(0).getName() + ".\nCan you find the solution\nbefore the computer players?";
		JOptionPane.showMessageDialog(welcomeToClue, message);
		welcomeToClue.setTitle("Welcome to Clue");
	}
	
	
	public static void main(String[] args) {
		instance = new ClueGame();
	}
	
	public void closeFrame() {
		frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
	}
}
