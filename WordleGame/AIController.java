package WordleGame;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Specialized variant of controller that can run games from files or complete them via algorithm.
 * @author stamborskis
 * @version 1.0
 * @created 13-Feb-2024 3:11:32 PM
 */
public class AIController extends Controller {
	
	public WordDataTable m_WordDataTable;
	
	public AIController() throws IOException {

	}
	
	public ArrayList<String> getPossibleWords(){
		return null;
	}
	
	public void guessWord(){
	
	}
	
	/**
	 *
	 * @param fileName
	 */
	public Boolean runGameFromFile(String fileName){
		return false;
	}
	
}