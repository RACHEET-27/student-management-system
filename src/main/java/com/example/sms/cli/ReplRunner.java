package com.example.sms.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Interactive shell for the Student Management System.
 */
public class ReplRunner {

    private final CommandProcessor processor;
    private final PrintStream out;
    private final PrintStream err;

    public ReplRunner(CommandProcessor processor, PrintStream out, PrintStream err) {
        this.processor = processor;
        this.out = out;
        this.err = err;
    }

    public int run() {
        out.println("Student Management System");
        out.println("Type 'help' to list commands. Type 'exit' to quit. Use '!!' to repeat last command.");
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String lastCommand = null;
        while (true) {
            out.print("sms> ");
            out.flush();
            String line;
            try {
                line = reader.readLine();
            } catch (IOException e) {
                err.println("Failed to read input: " + e.getMessage());
                return 1;
            }
            if (line == null) {
                return 0;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            if ("!!".equals(line)) {
                if (lastCommand == null) {
                    out.println("No previous command to repeat.");
                    continue;
                }
                line = lastCommand;
                out.println(line);
            } else {
                lastCommand = line;
            }
            List<String> tokens = tokenize(line);
            CommandResult result = processor.execute(new ArrayList<>(tokens), out, err);
            if (result.shouldExit()) {
                return result.getStatusCode();
            }
        }
    }

    private List<String> tokenize(String input) {
        List<String> tokens = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (Character.isWhitespace(c) && !inQuotes) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
