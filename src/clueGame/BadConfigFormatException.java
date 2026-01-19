/**
 * @author Brendon Hall
 * @author Peter Wetherell
 * Date: 3/2/2024
 * Collaborators: None
 * Sources: None
 * Purpose: General exception for issues with the format of a file for the config of game board. More information located in logfile.txt
 */

package clueGame;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class BadConfigFormatException extends Exception {
	public BadConfigFormatException() {
		super("Error with the format of config file.");
	}
	public BadConfigFormatException(String s) {
		super(s);
		try {
			File log = new File("./logfile.txt"); //creates file in order to push more specific error message
			log.createNewFile();
			FileWriter f = new FileWriter("./logfile.txt");
			f.write(s);
			f.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
