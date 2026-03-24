package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.DictionaryLoadException;
import ru.yandex.practicum.exceptions.WordleGameException;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private PrintWriter logger;
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeEach
    void setUp() {
        logger = new PrintWriter(System.out, true);
        List<String> words = Arrays.asList(
                "кот", "привет", "мама", "папа", "дом", "лес",
                "вода", "огонь", "земля", "небо", "актёр", "елка"
        );
        dictionary = new WordleDictionary(words, logger);
        game = new WordleGame(logger, dictionary);
    }

    @Test
    void shouldFilterWordsByFiveLength() {
        List<String> filteredWords = dictionary.getWords();
        assertEquals(3, filteredWords.size());
        assertFalse(filteredWords.contains("привет"));
        assertTrue(filteredWords.contains("земля"));
        assertTrue(filteredWords.contains("огонь"));
    }

    @Test
    void shouldReplaceYoWithE() {
        List<String> words = dictionary.getWords();
        assertFalse(words.contains("актёр"));
        assertTrue(words.contains("актер"));
    }

    @Test
    void shouldCheckRussianLetters() {
        assertTrue(dictionary.isRussian("привет"));
        assertFalse(dictionary.isRussian("hello"));
        assertFalse(dictionary.isRussian("12345"));
    }

    @Test
    void shouldCheckWordExists() {
        assertFalse(dictionary.contains("привет"));
        assertTrue(dictionary.contains("актер"));
        assertFalse(dictionary.contains(null));
    }

    @Test
    void shouldCompareWords() {
        String result = dictionary.compare("актер", "актер");
        assertEquals("+++++", result);

        String result2 = dictionary.compare("балык", "книга");
        assertEquals("-^--^", result2);

        String result3 = dictionary.compare("дерть", "ляжка");
        assertEquals("-----", result3);
    }

    @Test
    void userShouldWinWhenGuessCorrect() throws WordleGameException {
        String answer = game.getAnswer();
        String result = game.makeGuess(answer);
        assertTrue(game.isOver());
        assertEquals(1, game.getSteps());
        assertEquals("+++++", result);
    }
}
