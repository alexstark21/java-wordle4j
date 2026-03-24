package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {
    public static final int WORD_LENGTH = 5;

    private PrintWriter logger;
    private List<String> words;


    public WordleDictionary(List<String> words, PrintWriter logger) {
        this.logger = logger;
        this.words = loadSuitableWords(words);
    }

    public boolean isRussian(String word) {
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (!(c >= 'а' && c <= 'я' || c == 'ё')) return false;
        }
        return true;
    }

    private List<String> loadSuitableWords(List<String> words) {
        List<String> suitableWords = new ArrayList<>();
        for (String word : words) {
            if (word.length() == WORD_LENGTH) {
                word = word.trim().toLowerCase().replaceAll("ё", "е");
                suitableWords.add(word);
            }
        }
        logger.println("Подходящих для игры слов: " + suitableWords.size());
        return suitableWords;
    }

    public boolean contains(String word) {
        if (word == null) return false;
        word = word.toLowerCase().trim();
        for (String w : words) {
            if (w.equals(word)) {
                return true;
            }
        }
        return false;
    }

    public String compare(String guess, String answer) {
        char[] result = new char[WORD_LENGTH];
        boolean[] used = new boolean[WORD_LENGTH];
        boolean[] checked = new boolean[WORD_LENGTH];

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                result[i] = '+';
                used[i] = true;
                checked[i] = true;
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (checked[i]) continue;

            char g = guess.charAt(i);
            boolean found = false;

            for (int j = 0; j < WORD_LENGTH; j++) {
                if (!used[j] && g == answer.charAt(j)) {
                    found = true;
                    used[j] = true;
                    break;
                }
            }

            if (found) {
                result[i] = '^';
            } else {
                result[i] = '-';
            }
        }

        String res = new String(result);
        logger.println(guess + " vs " + answer + " = " + res);
        return res;
    }

    public List<String> getWords() {
        return words;
    }
}
