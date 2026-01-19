/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 4/19/2024
 * Collaborators: None
 * Sources: None
 * Purpose: BoardPanel displays the actual visual of the board, handles mouse clicks, and creates the suggestion/accusation menu
 */

package clueGame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.TreeMap;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import clueGame.Card.CardType;;

public class BoardPanel extends JPanel{
	private Board board;
	private Dimension boardSize;
	private Timer animationTimer;
	
	public BoardPanel() {
		board = Board.getInstance();
		setBackground(Color.black);
		addMouseListener(new BoardMouseListener(this));
		
		animationTimer = new Timer(30, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				boolean moving = false;
				for (int i = 0; i < board.getNumPlayers(); i++) {
					Player p = board.getPlayer(i);
					double targetRow = p.getRow();
					double targetCol = p.getCol();
					double drawRow = p.getDrawRow();
					double drawCol = p.getDrawCol();
					
					double diffRow = targetRow - drawRow;
					double diffCol = targetCol - drawCol;
					
					if (Math.abs(diffRow) > 0.01 || Math.abs(diffCol) > 0.01) {
						// Move 20% of the way each 30ms. 
						// (1-0.2)^N = 0.01 => 0.8^N = 0.01 => N * log(0.8) = log(0.01) => N = -4.6 / -0.223 = 20.6 steps
						// 20 steps * 30ms = 600ms. 
						// Let's use 0.25 to be faster (~500ms)
						double step = 0.25;
						p.setDrawLocation(drawRow + diffRow * step, drawCol + diffCol * step);
						moving = true;
					} else {
						p.setDrawLocation(targetRow, targetCol);
					}
				}
				if (moving) {
					repaint();
				}
			}
		});
		animationTimer.start();
	}
	
	public void redraw() {
		repaint();
	}
	
	@Override
	public void paintComponent(Graphics g) {
		boardSize = new Dimension(board.getNumColumns(),board.getNumRows());
		super.paintComponent(g);
		drawGrid(g);
		drawDoors(g);
		drawText(g);
		drawPlayers(g);
	}
	
	/*
	 * Draws every player in the game
	 */
	public void drawPlayers(Graphics g) {
		TreeMap<BoardCell,Integer> playerLocations = new TreeMap<BoardCell,Integer>();
		for (int i = 0; i < board.getNumPlayers(); i ++) {
			Player p = board.getPlayer(i);
			BoardCell b = board.getCell(p.getRow(),p.getCol());
			int numPlayersOnTile = 1;
			if (playerLocations.containsKey(b)) {
				numPlayersOnTile = playerLocations.get(b) + 1; // one more player is on the tile
			}
			playerLocations.put(b,numPlayersOnTile);
			Dimension[] d = getLocation(boardSize,p.getDrawRow(),p.getDrawCol());
			int offset = (numPlayersOnTile-1)*d[1].width/3; // we must subtract 1 because there is always at least 1 player on a tile
			g.setColor(p.getColor());
			g.fillOval(d[0].width+offset,d[0].height,d[1].width,d[1].height);
			g.setColor(Color.black);
			g.drawOval(d[0].width+offset,d[0].height,d[1].width,d[1].height);
		}
	}
	
	/*
	 * Draws the tiles of the game board 
	 */
	public void drawGrid(Graphics g) {
		for (int row = 0; row < board.getNumRows(); row++) {
			for (int col = 0; col < board.getNumColumns(); col++) {
				BoardCell b = board.getCell(row, col);
				Dimension[] d = getLocation(boardSize,b.getRow(),b.getColumn());
				switch (b.getRoom().getName()){
				case "Walkway":
					double offset = 0.075;
					g.setColor(Color.yellow);
					d[0].width += d[1].width*offset;
					d[1].width *= (1-2*offset);
					d[0].height += d[1].height*offset;
					d[1].height *= (1-2*offset);
					break;
				case "Unused": g.setColor(Color.black); break;
				default: g.setColor(Color.gray); break;
				}
				if (board.isPlayerTurn()) {
					if (board.isValidMove(b) || board.isValidMove(b.getRoom().getCenterCell())) {
						g.setColor(Color.green);
					}
				}
				g.fillRect((int)d[0].getWidth(),(int)d[0].getHeight(),(int)d[1].getWidth(),(int)d[1].getHeight());
			}
		}
	}

	/*
	 * Draws the doors
	 */
	public void drawDoors(Graphics g) {
		for (int row = 0; row < board.getNumRows(); row++) {
			for (int col = 0; col < board.getNumColumns(); col++) {
				BoardCell b = board.getCell(row, col);
				Dimension[] d = getLocation(boardSize,b.getRow(),b.getColumn());
				DoorDirection doorDirection = b.getDoorDirection();
				if (doorDirection == DoorDirection.NONE) {//if there is no door -> we can exit
					continue;
				}
				g.setColor(Color.blue);
				double doorSize = 0.3;
				int[] offset = doorDirection.coordinates;
				if (offset[0] != 0) { //facing up or down
					if (offset[0] == 1) {
						d[0].height += d[1].getHeight()-1;
					}
					else {
						d[0].height -= d[1].getHeight()*doorSize-1;
					}
					g.fillRect((int)d[0].getWidth(),(int)d[0].getHeight(),(int)d[1].getWidth(),(int)(d[1].getHeight()*doorSize));
					continue;
				}
				//facing left or right
				if (offset[1] == 1) {
					d[0].width += d[1].getWidth()-1;
				}
				else {
					d[0].width -= d[1].getWidth()*doorSize-1;
				}
				g.fillRect((int)d[0].getWidth(),(int)d[0].getHeight(),(int)(d[1].getWidth()*doorSize),(int)d[1].getHeight());
			}
		}
	}
	
	/*
	 * Draws the room name inside each room
	 * Text scales based on size of room and size of panel
	 */
	public void drawText(Graphics g) {
		for (int row = 0; row < board.getNumRows(); row++) {
			for (int col = 0; col < board.getNumColumns(); col++) {
				if (!board.getCell(row, col).isLabel()) {
					continue;
				}
				Dimension[] left = getLocation(boardSize,row,col);
				Dimension[] right = getLocation(boardSize,row,col);
				Room r = board.getCell(row, col).getRoom();
				//find the end of the room
				for (;col < board.getNumColumns() && r.getName().equals(board.getCell(row, col).getRoom().getName()); col ++) {
					right = getLocation(boardSize,row,col);
				}
				//Makes it so it prints the text in the correct height and width so it doesn't go out of its row or the room
				g.setColor(Color.blue);
				int maxSize = (right[0].width + right[1].width) - left[0].width;
				int fontSize = (int)(left[1].height);
				int length = 0;
				FontMetrics fm;
				do {
					Font f = new Font("TimesRoman", Font.PLAIN, fontSize);
					g.setFont(f);
					fm = g.getFontMetrics(f);
					length = SwingUtilities.computeStringWidth(fm, r.getName());
					fontSize --; //keep decreasing the font size until it will fit properly in the space available for it
				} while (length > maxSize);// while the space it would take up is larger than max size we need to make it smaller
				g.drawString(r.getName(), (int)(left[0].getWidth()+(maxSize - length)/2), (int)(left[0].getHeight()+left[1].getHeight()));
			}
		}
	}
	
	/*
	 * Gets the location and size of the board to help with drawing functions
	 */
	public Dimension[] getLocation(Dimension boardSize, double col, double row) {
		Dimension[] arr = new Dimension[2];
		double x1 = this.getWidth() * (row)/boardSize.getHeight();
		double y1 = this.getHeight() * (col)/boardSize.getWidth();
		double x2 = this.getWidth() * (row+1.0)/boardSize.getHeight();
		double y2 = this.getHeight() * (col+1.0)/boardSize.getWidth();
		double width = x2-x1+1;
		double height = y2-y1+1;
		arr[0] = new Dimension((int)x1,(int)y1);
		arr[1] = new Dimension((int)width,(int)height);
		return arr;
	}
	
	/*
	 * Creates a menu that is both used for suggestions and accusations
	 */
	public void suggestionMenu(Board board, boolean isAccusation) {
		HumanPlayer player = (HumanPlayer)board.getPlayer(0);
		BoardCell cell = board.getCell(player.getRow(), player.getCol());
		JComboBox<String> players = new JComboBox<String>();
		JComboBox<String> weapons = new JComboBox<String>();
		JComboBox<String> rooms = new JComboBox<String>();
		// Creates JComboBoxes for players and weapons
		for (int i = 0; i < board.getNumCards(); i++) {
			if (board.getCard(i).getCardType() == CardType.PERSON) {
				players.addItem(board.getCard(i).getCardName());
			}
			if (board.getCard(i).getCardType() == CardType.WEAPON) {
				weapons.addItem(board.getCard(i).getCardName());
			}
			if (isAccusation && board.getCard(i).getCardType() == CardType.ROOM) {
				rooms.addItem(board.getCard(i).getCardName());
			}
		}
		
		// Formats the JPanel that goes into the dialog box
		JPanel suggestionPanel = new JPanel();
		suggestionPanel.setLayout(new GridLayout(3,2));
		suggestionPanel.add(new JLabel("Current"));
		if (isAccusation) // Adds a list of rooms if an accusation is being made
			suggestionPanel.add(rooms);
		else
			suggestionPanel.add(new JLabel(cell.getRoom().getName()));
		suggestionPanel.add(new JLabel("Person"));
		suggestionPanel.add(players);
		suggestionPanel.add(new JLabel("Weapon"));
		suggestionPanel.add(weapons);
		
		// Creates dialog options and dialog box
		Object[] options = {"Submit", "Cancel"};
		String title = "";
		if (isAccusation)
			title = "Make an accusation";
		else
			title = "Make a suggestion";
		
		int submitted = JOptionPane.showOptionDialog(null, suggestionPanel, title, JOptionPane.YES_NO_OPTION,
				 JOptionPane.PLAIN_MESSAGE, null, options, options[1]);
		if (submitted == JOptionPane.YES_OPTION) {
			// Handles suggestion if player pressed "Submit"
			String roomName = "";
			if (isAccusation)
				roomName = (String)rooms.getSelectedItem();
			else
				roomName = cell.getRoom().getName();
			
			Solution solution = new Solution(board.getCard(roomName),
					board.getCard((String)players.getSelectedItem()),
					board.getCard((String)weapons.getSelectedItem()));
			
			if (isAccusation) {
				board.makeAccusation(solution,player);
			}
			else {
				board.checkSuggestion(solution, player);
				board.updatePlayerMovement();
			}
		}
	}
	
	public static void main(String[] args) {
		Board board = Board.getInstance();
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();
		
		BoardPanel panel = new BoardPanel();  // create the panel
		JFrame frame = new JFrame();  // create the frame 
		// Put each panel into the frame
		frame.add(panel, BorderLayout.CENTER);
		frame.setTitle("Clue Game");
		frame.setSize(700, 700);  // size the frame
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		frame.setVisible(true); // make it visible
	}
}


class BoardMouseListener implements MouseListener{
	
	private JPanel panel;
	
	public BoardMouseListener(JPanel panel) {
		this.panel = panel;
	}
	
	@Override
	public void mouseClicked(MouseEvent e) {
	}

	/*
	 * Moves the player if they click on a valid target during their turn
	 * Creates a pop-up menu if a non-valid target is selected
	 */
	@Override
	public void mousePressed(MouseEvent e) {
		Board board = Board.getInstance();
		if (!board.isPlayerTurn() || !board.getPlayerMoveFlag()) {//Not your turn or the player has already moved
			return;
		}
		HumanPlayer player = (HumanPlayer)board.getPlayer(0);
		Point mouseClickLocation = e.getPoint();
		Dimension screenSize = panel.getSize();
		int col = (int)(board.getNumColumns()*((double)mouseClickLocation.x)/((double)screenSize.getWidth()));
		int row = (int)(board.getNumRows()*((double)mouseClickLocation.y)/((double)screenSize.getHeight()));
		if (Math.min(Math.max(col,0),board.getNumColumns()-1) != col || Math.min(Math.max(row,0),board.getNumRows()-1) != row) {
			return; //Out of bounds click
		}
		BoardCell b = board.getCell(row, col);
		if (b.isRoom()) {
			b = b.getRoom().getCenterCell();
		}
		if (!board.isValidMove(b)) {
			JFrame error = new JFrame();
			String errorMessage = "Invalid move. Please select a green square";
			JOptionPane.showMessageDialog(error, errorMessage);
			error.setTitle("Invalid Move");
			return;
		}
		// Updates player location and flags that they have moved
		board.setPlayerMoveFlag();
		board.getPlayer(0).setLocation(b.getRow(),b.getColumn());
		board.updatePlayerMovement();
		
		// Checks if player is in room and does suggestion
		BoardCell cell = board.getCell(player.getRow(), player.getCol());
		if (cell.isRoomCenter()){
			board.makeSuggestionMenu(false);
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}
}