package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.*;

import java.io.PrintWriter;
import java.util.*;

/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {
    public static final int MAX_STEPS = 6;

    private String answer;
    private int steps;
    private WordleDictionary dictionary;
    private PrintWriter logger;
    Set<Character> absentLetters = new HashSet<>();
    Set<Character> presentLetters = new HashSet<>();
    List<Character> correctPositions;

    Random random = new Random();

    public WordleGame(PrintWriter logger, WordleDictionary dictionary) {
        this.logger = logger;
        this.dictionary = dictionary;
        this.correctPositions = new ArrayList<>(Collections.nCopies(WordleDictionary.WORD_LENGTH, null));
        this.answer = getRandomWord();
    }

    private String getRandomWord() {
        List<String> words = dictionary.getWords();
        String word = words.get(random.nextInt(words.size()));
        return word;
    }

    public String makeGuess(String guess) throws WordleGameException {
        String result;

        if (guess.length() != WordleDictionary.WORD_LENGTH) {
            throw new InvalidWordLength("Неверная длина слова ", guess.length());
        }

        if (!dictionary.contains(guess)) {
            throw new WordNotFoundInDictionary(guess);
        }

        result = dictionary.compare(guess, answer);

        for (int i = 0; i < result.length(); i++) {
            char letter = guess.charAt(i);
            char status = result.charAt(i);

            if (status == '+') {
                correctPositions.set(i, letter);
                presentLetters.add(letter);
            }

            if (status == '^') {
                presentLetters.add(letter);
            }
        }

        for (int i = 0; i < result.length(); i++) {
            char letter = guess.charAt(i);
            if (result.charAt(i) == '-' && !presentLetters.contains(letter)) {
                absentLetters.add(letter);
            }
        }

        steps++;

        return result;
    }

    public String makeInputSuitable(String input) throws WordleGameException {
        String guess = input.toLowerCase().trim();

        if (!dictionary.isRussian(guess)) {
            throw new InvalidCharacters("Используйте только кириллицу");
        }

        if (guess.contains("ё")) {
            guess = guess.replace("ё", "е");
        }
        return guess;
    }

    public String getHint() throws HintNotFound {
        List<String> possible = new ArrayList<>();

        for (String word : dictionary.getWords()) {
            if (isPossible(word)) possible.add(word);
        }

        if (possible.isEmpty()) {
            throw new HintNotFound("Подсказка не найдена");
        }
        System.out.println(possible);
        return possible.get(random.nextInt(possible.size()));
    }

    private boolean isPossible(String word) {

        for (int i = 0; i < correctPositions.size(); i++) {
            Character correctChar = correctPositions.get(i);
            if (correctChar != null && word.charAt(i) != correctChar) {
                return false;
            }
        }

        for (int i = 0; i < word.length(); i++) {
            if (absentLetters.contains(word.charAt(i))) {
                return false;
            }
        }

        for (Character letter : presentLetters) {
            if (word.indexOf(letter) == -1) {
                return false;
            }
        }

        return true;
    }

    public void reset() {
        this.steps = 0;
        this.answer = getRandomWord();
        this.absentLetters.clear();
        this.presentLetters.clear();
        Collections.fill(this.correctPositions, null);

        logger.println("Игра сброшена. Загадано новое слово.");
    }

    public String getAnswer() {
        return answer;
    }

    public int getSteps() {
        return steps;
    }
}
