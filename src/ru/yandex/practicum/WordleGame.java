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
    private boolean over;
    private Map<String, String> history = new LinkedHashMap<>();
    Random random = new Random();

    public WordleGame(PrintWriter logger, WordleDictionary dictionary) {
        this.logger = logger;
        this.dictionary = dictionary;
        this.answer = getRandomWord();
    }

    private String getRandomWord() {
        List<String> words = dictionary.getWords();
        Random random = new Random();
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
        history.put(guess, result);
        steps++;

        if (guess.equals(answer) || steps == MAX_STEPS) {
            over = true;
        }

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
            if (history.containsKey(word)) continue;
            if (isPossible(word)) possible.add(word);
        }

        if (possible.isEmpty()) {
            throw new HintNotFound("Подсказка не найдена");
        }

        return possible.get(random.nextInt(possible.size()));
    }

    private boolean isPossible(String word) {
        for (Map.Entry<String, String> entry : history.entrySet()) {
            String guess = entry.getKey();
            String result = entry.getValue();

            for (int i = 0; i < word.length(); i++) {
                char status = result.charAt(i);
                char letter = guess.charAt(i);

                if (status == '+') {
                    if (word.charAt(i) != letter) return false;
                }
                else if (status == '^') {
                    if (word.indexOf(letter) == -1 || word.charAt(i) == letter) return false;
                }
                else if (status == '-') {
                    boolean isLetterUsedElsewhere = false;
                    for (int j = 0; j < result.length(); j++) {
                        if (guess.charAt(j) == letter && result.charAt(j) != '-') {
                            isLetterUsedElsewhere = true;
                            break;
                        }
                    }

                    if (isLetterUsedElsewhere) {
                        if (word.charAt(i) == letter) return false;
                    } else {
                        if (word.indexOf(letter) != -1) return false;
                    }
                }
            }
        }
        return true;
    }

    public String getAnswer() {
        return answer;
    }

    public int getSteps() {
        return steps;
    }

    public boolean isOver() {
        return over;
    }
}
