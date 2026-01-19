/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 3/2/2024
 * Collaborators: None
 * Sources: None
 * Purpose: Contains all information on board-state. Calculated where you can go from a given location. Generates a board based on input files
 */

package clueGame;

import java.util.ArrayList;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import clueGame.Card.CardType;

import java.awt.Color;
import java.io.*;

public class Board {
	private Set<BoardCell> targets;
	private Set<String> skipPlayers;
	private ArrayList<Player> players;
	private ArrayList<Room> rooms;
	private ArrayList<Card> deck, playerCards, weaponCards, roomCards, randomCards;
	private Random rand;
	private Solution solution;
	private BoardCell[][] grid;
	private int numRows;
	private int numColumns;
	private String layoutConfigFile;
	private String setupConfigFile;
	private Map<Character, Room> roomMap;
	private static Board theInstance = new Board();
	private int turn, roll;
	private BoardPanel boardPanel;
	private GameControlPanel controlPanel;
	private KnownCardPanel cardPanel;
	private boolean playerMoveFlag;
	
	private Board() {
		super();
	}
	
    /*
     * initialize the board (since we are using singleton pattern)
     */
    public void initialize ()
    {	
    	rand = new Random(System.nanoTime());
    	//Need to run with grabbing data out of the xml file
		try {
			loadSetupConfig();
			loadLayoutConfig();
		} catch (FileNotFoundException | BadConfigFormatException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		calcAdjacencies();
		dealCards();
		turn = 0;
    }
    
    /*
     * Makes the solution, shuffles, then deals cards out to each player
     */
    public void dealCards() {
    	deck = new ArrayList<Card>();
    	for (Card c : roomCards) //puts all cards in the deck in a specific order
    		deck.add(c);
    	for (Card c : playerCards)
    		deck.add(c);
    	for (Card c : weaponCards)
    		deck.add(c);
    	
    	for (Card c: deck)
    		for (int i = 1; i < players.size(); i ++)
    			((ComputerPlayer)players.get(i)).loadCard(c);
    			
    	
    	shuffleCards(roomCards);
    	shuffleCards(playerCards);
    	shuffleCards(weaponCards);
    	
    	solution = setSolution(roomCards.get(0), playerCards.get(0), weaponCards.get(0));
    	
    	// Puts all cards into one deck of shuffled cards
    	randomCards = new ArrayList<Card>();
    	for (int i = 1; i < roomCards.size(); i ++)
    		randomCards.add(roomCards.get(i));
    	for (int i = 1; i < playerCards.size(); i ++)
    		randomCards.add(playerCards.get(i));
    	for (int i = 1; i < weaponCards.size(); i ++)
    		randomCards.add(weaponCards.get(i));
    	shuffleCards(randomCards);
    	
    	int index = 0;
    	int numCards = randomCards.size()/players.size();
    	int extraCards = randomCards.size()%players.size();
    	
    	//Distributes the cards to each player
    	for (Player p : players) {
    		for (int i = 0; i < numCards; i ++) {
        		p.updateHand(randomCards.get(index));
        		index ++;
    		}
    		if (extraCards != 0) { //the first players get an extra card -> we use everything up
    			extraCards --;
        		p.updateHand(randomCards.get(index));
        		index ++;
    		}
    	}
    	shuffleCards(randomCards);
    }
    
    public void shuffleCards(ArrayList<Card> d) {
    	for (int i = 0; i < d.size()-1; i ++) {
    		int randIndex = Math.abs(rand.nextInt()) % (d.size()-i);
    		Card temp = d.get(randIndex);
    		d.set(randIndex, d.get(d.size()-i-1)); //swap the final index for the random one
    		d.set(d.size()-i-1, temp);
    	}
    }
    
    /*
     * Loads the setup file, which fills the roomMap map
     * Throws an exception if the format of the setup file is incorrect
     */
    public void loadSetupConfig() throws FileNotFoundException, BadConfigFormatException  {
    	roomMap = new HashMap<Character, Room>();
    	players = new ArrayList<Player>();
    	playerCards = new ArrayList<Card>();
    	weaponCards = new ArrayList<Card>();
    	roomCards = new ArrayList<Card>();
    	rooms = new ArrayList<Room>();
    	skipPlayers = new HashSet<String>();
    	FileReader setupFile = new FileReader(setupConfigFile);
    	Scanner setup = new Scanner(setupFile);
		while (setup.hasNext()) {
			String line = setup.nextLine();
			if(line.substring(0, 2).equals("//")) { //comment -> can skip this line
				continue;
			}
			String[] arr = line.split(", ");
			switch(arr[0]) {
			case "Player":
				if (arr.length != 4) {
					if (line.length() - line.replace(",", "").length() != 7) {//there are less than 7 commas on a line
		    			throw new BadConfigFormatException(
		    					"Error in loading setup config. Player line must have 7 \',\'"
		    					);	
					}
	    			throw new BadConfigFormatException( //wrong format with the current file but has 7 commas
	    					"Error in loading setup config. All inputs must be seperated by \", \"."
	    					);
				}
				int[] colors = splitString(arr[2],3);
				int[] position = splitString(arr[3],2);
				if (players.size() == 0) {	//Makes the first player in setup file the human player
					players.add(new HumanPlayer(arr[1], new Color(colors[0],colors[1],colors[2]), position[0], position[1]));
				}
				else {	//Makes all other players Computer players
					players.add(new ComputerPlayer(arr[1], new Color(colors[0],colors[1],colors[2]), position[0], position[1]));
				}
				playerCards.add(new Card(arr[1], arr[0]));
				break;
			case "Room":
			case "Space":
				if (arr.length != 3) {
					if (line.length() - line.replace(",", "").length() != 3) {//there are less than 3 commas on a line
		    			throw new BadConfigFormatException(
		    					"Error in loading setup config. Each line must have 3 \',\'"
		    					);	
					}
	    			throw new BadConfigFormatException( //wrong format with the current file but has 3 commas
	    					"Error in loading setup config. All inputs must be seperated by \", \"."
	    					);	
				}
				Room r = new Room(arr[1]); // arr[1] is the room name
				rooms.add(r);
				roomMap.put(arr[2].charAt(0), r); //maps the key to the room
				if (arr[0].equals("Room")) {
					roomCards.add(new Card(arr[1], arr[0]));	//Adds a card if room
				}
				break;
			case "Weapon":
				if (arr.length != 2) {
					if (line.length() - line.replace(",", "").length() != 1) {//there are less than 1 comma on a line
		    			throw new BadConfigFormatException(
		    					"Error in loading setup config. Each line must have 1 \',\'"
		    					);	
					}
	    			throw new BadConfigFormatException( //wrong format with the current file but has 1 comma
	    					"Error in loading setup config. All inputs must be seperated by \", \"."
	    					);
				}
				weaponCards.add(new Card(arr[1], arr[0]));
				break;
			default:
				throw new BadConfigFormatException(
    				"Error in loading setup config. Missing or mispelled word in front of information.\n" +
    				arr[0] + " - Should be \"Room\" or \"Space\" or \"Player\""
    				);
			}
		}
		setup.close();
    }
    
    /*
     * Splits color values and location coordinates into usable ints
     */
    private int[] splitString(String str, int numVals) throws BadConfigFormatException {
		if (str.charAt(0) != '(' || str.charAt(str.length()-1) != ')') { //not formatted with parenthesis properly
			throw new BadConfigFormatException(
					"Doesn't start or end with parenthesis"
				);
		}
		// Separates values and puts them into an array
		str = str.substring(1,str.length()-1);
		String[] val = str.split(",");
		if (val.length != numVals) {
			throw new BadConfigFormatException(
					"Wrong number of vals: " + val.length + "\nExpected number: " + numVals
				);
		}
		int[] arr = new int[numVals];
		for (int i = 0; i < numVals; i ++) {
			try {
				arr[i] = Integer.parseInt(val[i]);
			}
			catch (Exception e) {
				throw new BadConfigFormatException(
						"Wrong format inside paranthesis. Must be an int"
					);
			}
		}
		return arr;
    }
    
    /*
     * Instantiates the numRows and numCols variables and each boardCell on the board by loading in and using the layout file
     * Sets door, room label, room center, and secret passage tiles 
     * Throws an exception if the length of the rows are inconsistent and if there is a room that is not in the roomMap
     */
    public void loadLayoutConfig() throws FileNotFoundException, BadConfigFormatException {
    	FileReader layoutFile = new FileReader(layoutConfigFile);
    	Scanner layout = new Scanner(layoutFile);
    	ArrayList<String[]> layoutList = new ArrayList<String[]>();
    	numRows = 0;
    	while (layout.hasNext()) {
			String[] arr = layout.nextLine().split(","); //make into array
			layoutList.add(arr);
			if (numRows == 0) {
				numColumns = arr.length;
			}
    		numRows ++;
    		if (numColumns != arr.length) {
    			throw new BadConfigFormatException(
    					"Error with layout config file. Wrong number of collumns on row: " + numRows
    					);
    		}
    	}
		layout.close();
		
    	grid = new BoardCell[numRows][numColumns];
		for(int row = 0; row < numRows; row ++) {
			for (int col = 0; col < numColumns; col ++) {
				grid[row][col] = new BoardCell(row,col); //instantiate all BoardCells on the board
			}
		}

		for(int row = 0; row < numRows; row ++) {
			for (int col = 0; col < numColumns; col ++) {
				String roomInfo = layoutList.get(row)[col];
				if (!roomMap.containsKey(roomInfo.charAt(0))) { //issue with a room that doesn't exist
	    			throw new BadConfigFormatException(
	    					"Error with layout config file. Calls for key that doesn't exist. Cannot resolve meaning of " + roomInfo
	    					);
				}
				if (roomInfo.length() > 2) {
	    			throw new BadConfigFormatException("Error with layout config file. Too much information @ " + row + " " + col);
				}
				grid[row][col].setInitial(roomInfo.charAt(0)); //Set the initial to the first char for all places on the board
				Room r = roomMap.get(grid[row][col].getInitial());
				grid[row][col].setRoom(r);
				switch (roomInfo.charAt(0)) {//its not unused
					case 'X': 
						if (roomInfo.length() > 1) {
							throw new  BadConfigFormatException( //extra data with a skipped tile -> problem with format
			    					"Error with layout config file. Incompatible format @ " +
			    					row + " " + col + ". Cannot have \'X\' followed by another character."
			    	    			);
						}
						break; //unused -> no more checks required
					case 'W':
						if (roomInfo.length() > 1) { //door
							grid[row][col].setDoorDirection(roomInfo.charAt(1));
						}
						break;
					default:
						if (roomInfo.length() > 1) { //there is more information than just the room
							switch (layoutList.get(row)[col].charAt(1)) {
							case '#': //This means there is a label
								r.setLabelCell(grid[row][col]);
								break;
							case '*': //Center tile
								r.setCenterCell(grid[row][col]);
								break;
							default: //Secret passage -> its a tile to another one
								if (!roomMap.containsKey(roomInfo.charAt(1))) { //If its not a secret passage to recognized room throw exception
									throw new BadConfigFormatException(
					    					"Error with layout config file. unrecognized character or key @ " + 
					    					row + ", " + col + " : " + layoutList.get(row)[col].charAt(1)
					    					);
								}
								if (roomInfo.charAt(0) == roomInfo.charAt(1)) { //if its a secret passage to its own room -> throw error
									throw new BadConfigFormatException(
					    					"Error with layout config file. Calls for secret passage to the same room @ " + 
							    			row + " " + col
					    					);
								}
								grid[row][col].setSecretPassage(roomInfo.charAt(1));
								break;
							}
						}
						break;
				}
			}
		}
    }
    
    /*
     * Calls the boardCell addAdjacency function for each cell on the board
     * Includes special cases for secret passages and doors to ensure they work
     */
    public void calcAdjacencies() {
    	for(int row = 0; row < numRows; row ++) {
			for (int col = 0; col < numColumns; col ++) {
				if (grid[row][col].isSecretPassage()) {
					//adding secret passages.
					BoardCell r1 = roomMap.get(grid[row][col].getInitial()).getCenterCell();
					BoardCell r2 = roomMap.get(grid[row][col].getSecretPassage()).getCenterCell();
					r1.addAdjacency(r2);
				}
				if (grid[row][col].getInitial() == 'W') {
					//for all walkways add the cardinal directions
					grid[row][col].addAdjacency(grid[Math.min(row+1, numRows-1)][col]);
					grid[row][col].addAdjacency(grid[Math.max(row-1, 0)][col]);
					grid[row][col].addAdjacency(grid[row][Math.min(col+1, numColumns-1)]);
					grid[row][col].addAdjacency(grid[row][Math.max(col-1, 0)]);
					if (grid[row][col].isDoorway()) {
						DoorDirection d = grid[row][col].getDoorDirection();
						//gets the room the door is pointing to
						char key = grid[row+d.coordinates[0]][col+d.coordinates[1]].getInitial();
						BoardCell center = getRoom(key).getCenterCell();
						grid[row][col].addAdjacency(center); //adds the adjacency for doors
						center.addAdjacency(grid[row][col]);
					}
				}
			}
		}
    }
    
    public void loadPanels(BoardPanel boardPanel,GameControlPanel controlPanel,KnownCardPanel cardPanel){
		this.boardPanel = boardPanel;
		this.controlPanel = controlPanel;
		this.cardPanel = cardPanel;
    }
    
    /*
     * Initializes the board state to be the first turn
     */
    public void initBoardDisplay() {
    	turn = -1;
    	next();
    }
    
    public void next() {
    	if (isPlayerTurn() && playerMoveFlag) { //if its the players turn and they haven't moved -> we cannot end turn
    		return;
    	}
    	turn ++;
    	while (skipPlayers.contains(getCurrentTurnPlayer().getName())) { //Goes to next turn if a computer player is out of the game
        	turn ++;
    	}
    	// Rolls and updates control panel
    	roll = rand.nextInt();
    	roll = 1 + Math.abs(rand.nextInt())%6;
    	controlPanel.setGuess( "I have no guess!");
    	controlPanel.getGuessBox().setBackground(Color.WHITE);
    	controlPanel.setGuessResult( "So you have nothing?");
    	controlPanel.getGuessResultBox().setBackground(Color.WHITE);
    	calcTargets(getCurrentTurnPlayer(),roll);
    	
    	if (getCurrentTurnPlayer().movedBySuggestion()) { //Shows current room as target if player was moved there by suggestion
    		targets.add(getCell(getCurrentTurnPlayer().row,getCurrentTurnPlayer().col));
    		getCurrentTurnPlayer().resetMovedBySuggestion();
    	}
    	
    	if (!isPlayerTurn()) { //Automatically goes through the computer player's turn 
    		((ComputerPlayer)getCurrentTurnPlayer()).doTurn();
    	}
    	else {
        	playerMoveFlag = true;
    	}
    	// Redraw panels
    	boardPanel.redraw();
    	controlPanel.setTurn(getCurrentTurnPlayer(), roll);
    	cardPanel.redrawPanel(players.get(0));
    }

    /*
     * Displays a pop-up window if a player makes an incorrect or correct accusation
     */
    public void makeAccusation(Solution accusation, Player accuser) {
		JFrame accusationFrame = new JFrame();
		String message = accuser.getName();
		boolean gameOver = false;
    	
		//TODO: Do we need to have it display the accusation?
		controlPanel.setGuess( accusation.getPersonCard().getCardName() + ", " + accusation.getRoomCard().getCardName() + ", " + accusation.getWeaponCard().getCardName());
		
    	if (checkAccusations(accusation)) { //they won
    		message = message + " won!";
    		accusationFrame.setTitle("Game Won");
    		gameOver = true;
    	}
    	else {
    		//append player to the skip turn set
        	skipPlayers.add(accuser.getName());
    		message = message + " accused wrong!";
    		accusationFrame.setTitle(accuser.getName() + " is out");
        	if (accuser.getClass() == HumanPlayer.class) { //if a human. end game
        		accusationFrame.setTitle("Game Over");
        		message = message + "\nThe game is over";
        		gameOver = true;
        	}
    		
    	}
		JOptionPane.showMessageDialog(accusationFrame, message);
		if (gameOver) {
			ClueGame.instance.closeFrame();
		}
    }
    
    /*
	 * Creates a suggestion and goes through each player after the accuser and checks if they have at least one card
	 */
	public Card checkSuggestion(Solution suggestion, Player accuser) {
		if (controlPanel != null) { // Updates control panel if it exists
	    	controlPanel.setGuess( suggestion.getPersonCard().getCardName() + ", " + suggestion.getRoomCard().getCardName() + ", " + suggestion.getWeaponCard().getCardName());
		}
		// Moves the player that is being accused to the room of the accuser if they are different players
		Player accused = getPlayerFromCard(suggestion.getPersonCard());
		if (accused != null && !accused.getName().equals(accuser.getName())) {
			accused.updateMovedBySuggestion();
			accused.setLocation(getRoomFromCard(suggestion.getRoomCard()).getCenterCell());
		}
		controlPanel.getGuessBox().setBackground(accuser.getColor()); //Changes color of guess box to the accuser player's color
		int playerIndex = 0;
		for (int i = 0; i < getNumPlayers(); i ++) { // Gets the index of the player making the accusation
			if (accuser.getName().equals(players.get(i).getName())){
				playerIndex = i;
				break;
			}
		}
		// Iterates through each player to see if they have a card in the suggestion
		for (int i = (playerIndex+1)%getNumPlayers(); i != playerIndex; i = (i + 1)%getNumPlayers()) {
			Player p = players.get(i);
			Card c = p.disproveSuggestion(suggestion);
			if (c != null) {
				//only the player that makes the suggestion gets to see the disproved
				players.get(playerIndex).updateSeen(c);
				if (playerIndex == 0) {
					// Tells player what card disproved suggestion when they are the accuser
					controlPanel.setGuessResult("Guess Disproved by " + p.getName() + " with " + c.getCardName() + " card");
			    	cardPanel.redrawPanel(players.get(0));
				}
				else {
					controlPanel.setGuessResult( "Guess Disproved by " + p.getName());
				}
				controlPanel.getGuessResultBox().setBackground(p.getColor());
				return c;
			}
		}
		controlPanel.setGuessResult( "No new clue!");
		return null;
	}
    
    /*
     * Calls the boardPanel to make the pop-up menu for suggestions and accusations
     */
    public void makeSuggestionMenu(boolean isAccusation) {
    	boardPanel.suggestionMenu(getInstance(), isAccusation);
    }
    
    public void updatePlayerMovement() {
    	targets = null;
    	boardPanel.redraw();
    }
    
    public void calcTargets(Player player, int pathlength) {
    	calcTargets(getCell(player.row,player.col), pathlength);
	}
    
    public void calcTargets(BoardCell startCell, int pathlength) {
		targets = new TreeSet<BoardCell>();
		calcTargetsRec(startCell, pathlength, startCell);
	}
    
    /*
     * Recursively checks adjacent, unflagged, unoccupied cells until the player is in a new room or they can't move anymore
     */
	private void calcTargetsRec(BoardCell root, int pathlength, BoardCell start) {
		if (pathlength == 0 || (root.isRoom() && root.getInitial() != start.getInitial())) { //Check if its either the ending of the path or a room other than the one you start in
			targets.add(root);
			return;
		}
		root.flag = true;
		Iterator<BoardCell> itr = root.getAdjList().iterator();
		while (itr.hasNext()) {
			BoardCell next = itr.next();
			if (!next.flag && (!next.amOccupied() || next.isRoomCenter())) { // check if we have visited here in the DFS path and not occupied
				calcTargetsRec(next, pathlength-1, start); //exception made for rooms because multiple people can be in a room
			}
		}
		root.flag = false;
	}
    
 // this method returns the only Board
    public static Board getInstance() {
           return theInstance;
    }
    
    public void setConfigFiles(String layout, String setup) {
    	// add the data folder here to make it look cleaner
    	layoutConfigFile = "./data/"+layout;
    	setupConfigFile = "./data/"+setup;
    }
    
    public void setPlayerMoveFlag() {
    	playerMoveFlag = false;
    }

	public boolean isPlayerTurn() {
		return turn % players.size() == 0;
	}
    
    public Room getRoomFromLocation(int row, int col) {
    	BoardCell c = grid[row][col];
    	return getRoom(c);
    }
    
    public Solution getComputerSuggestion(int n) {
    	int row = players.get(n).getRow();
    	int col = players.get(n).getCol();
    	Card roomCard = new Card(getRoomFromLocation(row,col).getName(), "Room");
    	return ((ComputerPlayer)players.get(n)).makeSugestion(roomCard);
    }
    
    public boolean getPlayerMoveFlag() {
    	return playerMoveFlag;
    }
    
    public Room getRoom(char room) {
    	return roomMap.get(room);
    }
    
    public Room getRoom(BoardCell cell) {
    	return roomMap.get(cell.getInitial());
    }
    
    public int getNumRows() {
    	return numRows;
    }
    
    public int getNumColumns() {
    	return numColumns;
    }
	
	public BoardCell getCell( int row, int col ) {
		return grid[row][col];
	}
	public Set<BoardCell> getTargets(){
		return targets;
	}
	public Set<BoardCell> getAdjList(int row, int col){
		return getCell(row,col).getAdjList();
	}
	
	public int getNumPlayers() {
		return players.size();
	}
	
	public int getNumCards() {
		return deck.size();
	}
	
	public Card getRandomCard(int index) {
		return randomCards.get(index);
	}
	
	public Player getPlayer(int index) {
		return players.get(index);
	}
	
	public Card getCard(int index) {
		return deck.get(index);
	}
	public Card getCard(String name) {
		for (int i = 0; i < deck.size(); i++) {
			if (name.equals(deck.get(i).getCardName())) {
				return deck.get(i);
			}
		}
		return null;
	}
	
	public boolean checkAccusations(Solution accusation) {
		return solution.equals(accusation);
	}
	
	public Solution setSolution(Card room, Card person, Card weapon) {
		return new Solution(room, person, weapon);
	}
	
	public Solution getSolution() {
		return solution;
	}
	
	public Player getPlayerWithCard(Card card) {
		for (Player p : players) {
			if (p.getCards().contains(card))
				return p;
		}
		return null;
	}
	
	public Player getPlayerFromCard(Card card) {
		if (card.getCardType() != CardType.PERSON) {
			return null;
		}
		for (Player p : players) {
			if (p.getName().equals(card.getCardName()))
				return p;
		}
		return null;
	}
	
	public Room getRoomFromCard(Card card) {
		if (card.getCardType() != CardType.ROOM) {
			return null;
		}
		for (Room r : rooms) {
			if (r.getName().equals(card.getCardName()))
				return r;
		}
		return null;
	}
	
	public Player getCurrentTurnPlayer() {
    	return getPlayer(turn%getNumPlayers());
    }
    
    public int getTurn() {
    	return turn;
    }
    
    public boolean isValidMove(int row, int col) {
    	return isValidMove(getCell(row,col));
    }
    
    public boolean isValidMove(BoardCell b) {
    	if (b == null) {
    		return false;
    	}
    	if (targets == null) {
    		return false;
    	}
    	return targets.contains(b);
    }
}
