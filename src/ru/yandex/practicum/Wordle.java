package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {
    private static PrintWriter logger;
    private static Scanner scanner;

    public static void main(String[] args) throws WordleException {
        initLog();
        WordleDictionaryLoader loader = new WordleDictionaryLoader(logger);
        WordleDictionary dictionary = loader.loadDictionary("words_ru.txt");
        WordleGame game = new WordleGame(logger, dictionary);
        play(game);

    }

    private static void initLog() throws LogCreateException {
        try {
            logger = new PrintWriter(new OutputStreamWriter(new FileOutputStream("wordle.log", true),
                    StandardCharsets.UTF_8), true);
            logger.println();
        } catch (IOException e) {
            throw new LogCreateException("Не могу создать лог: " + e.getMessage());
        }
    }

    private static void play(WordleGame game) {
        scanner = new Scanner(System.in);
        System.out.println("reset - сбросить состояние игры");
        while (true) {
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("reset")) {
                game.reset();
                System.out.println("Игра сброшена!");
                continue;
            }

            try {
                input = game.makeInputSuitable(input);
                if (input.isEmpty()) {
                    input = game.getHint();
                }
                String guess = game.makeGuess(input);
                System.out.println("> " + input);
                System.out.println("> " + guess);
                if (input.equals(game.getAnswer())) {
                    System.out.println("Победа! Попыток: " + game.getSteps());
                    return;
                } else if (game.getSteps() >= WordleGame.MAX_STEPS) {
                    System.out.println("Поражение. Ответ: " + game.getAnswer());
                    return;
                }

            } catch (WordNotFoundInDictionary e) {
                System.out.println("Слова " + "'" + e.getMessage() + "'" + " нет в словаре");
            } catch (InvalidWordLength e) {
                System.out.println(e.getDetailMessage() + ", требуется слово из 5 букв");
            } catch (WordleGameException e) {
                System.out.println(e.getMessage());
            }
        }

    }
}
