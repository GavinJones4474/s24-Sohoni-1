import WordleGame.Controller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class WordLengthTest {

    @BeforeEach
    void setUp() {
    }
    @Test
    public void testWordLength() throws IOException {
        Controller controller = new Controller();
        assertEquals(5, controller.getWordLength());
        controller.m_GameDriver.setGuessWordsFile(getClass().getResource("/Resources/common7letterwords.txt"));
        controller.m_GameDriver.setAnswerWordsFile(getClass().getResource("/Resources/common7letterwords.txt"));
        assertEquals(7, controller.getWordLength());
    }
}