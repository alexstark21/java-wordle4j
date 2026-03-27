package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.DictionaryLoadException;
import ru.yandex.practicum.exceptions.EmptyDictionaryException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
public class WordleDictionaryLoader {
    private PrintWriter logger;

    public WordleDictionaryLoader(PrintWriter logger) {
        this.logger = logger;
    }

    public WordleDictionary loadDictionary(String fileName) throws DictionaryLoadException {
        logger.println("Загрузка словаря " + fileName);

        Path path = Paths.get(fileName);
        List<String> words = new ArrayList<>();

        if (!Files.exists(path)) {
            logger.println("Ошибка: файл " + fileName + " не найден.");
            throw new DictionaryLoadException("Файл словаря отсутствует: " + fileName);
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    words.add(line);
                } else {
                    throw new EmptyDictionaryException("Словарь пуст");
                }
            }
            logger.println("Загружено слов: " + words.size());
        } catch (IOException e) {
            logger.println("Ошибка чтения: " + e.getMessage());
            throw new DictionaryLoadException("Ошибка чтения файла ", e);
        } catch (EmptyDictionaryException e) {
            logger.println(e.getMessage());
        }
        return new WordleDictionary(words, logger);
    }
}
