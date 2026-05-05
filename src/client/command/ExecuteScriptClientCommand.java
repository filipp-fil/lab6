package client.command;

import client.console.ConsoleReader;
import common.request.ExecuteScriptRequest;
import common.request.Request;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class ExecuteScriptClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args == null || args.isEmpty()) {
            System.err.println("Укажите имя файла");
            return null;
        }
        return new ExecuteScriptRequest(readScriptFile(args));
    }

    private String readScriptFile(String fileName) {
        StringBuilder content = new StringBuilder();
        try (Scanner fileScanner = new Scanner(new File(fileName))) {
            while (fileScanner.hasNextLine()) {
                content.append(fileScanner.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            System.err.println("Файл не найден: " + fileName);
            return "";
        }
        return content.toString();
    }

    @Override
    public String getName() { return "execute_script"; }

    @Override
    public String getDescription() { return "выполнить скрипт"; }
}