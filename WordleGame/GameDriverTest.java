package WordleGame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class GameDriverTest {
    private FakeController controller = new FakeController("Hi");
    private GameDriver gameDriver = new GameDriver(controller);

    GameDriverTest() throws IOException {
    }

    @BeforeEach
    public void setUp(){
        gameDriver.setCorrectWord("water");
    }

    @Test
    public void validateGuessTest() throws IOException {
        //assertTrue(gameDriver.guessWord("water"));
    }

    @Test
    public void numberOfGuessesTest(){
        assertEquals(0, gameDriver.getUsedGuesses());
    }


}