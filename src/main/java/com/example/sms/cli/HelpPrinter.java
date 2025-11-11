package com.example.sms.cli;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Provides CLI usage information.
 */
public final class HelpPrinter {

    private static final Map<String, String> COMMAND_HELP = new LinkedHashMap<>();

    static {
        COMMAND_HELP.put("students", "students add|get|list|update|delete ...");
        COMMAND_HELP.put("courses", "courses add|get|list|update|delete ...");
        COMMAND_HELP.put("enrollments", "enrollments add|set-score|get|list ...");
        COMMAND_HELP.put("reports", "reports gpa|transcript --student <id|roll> [--json]");
        COMMAND_HELP.put("help", "help [command]");
        COMMAND_HELP.put("exit", "exit the application");
    }

    private HelpPrinter() {
    }

    public static void printRootHelp(PrintStream out) {
        out.println("Student Management System CLI");
        out.println("Usage: <group> <command> [options]");
        out.println("Example: students add --roll 22CS1001 --name \"Asha R\" --email asha@example.com --dob 2004-09-12");
        out.println();
        out.println("Available command groups:");
        COMMAND_HELP.forEach((key, value) -> out.println("  " + value));
        out.println();
        out.println("Flags: --json (list/report commands), --verbose, --data-dir <path>");
        out.println("Interactive mode repeats previous command when '!!' is entered.");
    }

    public static void printCommandHelp(String command, PrintStream out) {
        if (command == null || command.isBlank()) {
            printRootHelp(out);
            return;
        }
        switch (command) {
            case "students" -> printStudentsHelp(out);
            case "courses" -> printCoursesHelp(out);
            case "enrollments" -> printEnrollmentsHelp(out);
            case "reports" -> printReportsHelp(out);
            default -> {
                out.println("Unknown command: " + command);
                printRootHelp(out);
            }
        }
    }

    private static void printStudentsHelp(PrintStream out) {
        out.println("students add --roll <str> --name <str> --email <str> --dob <YYYY-MM-DD> [--status <status>]");
        out.println("students get --id <uuid> | --roll <str>");
        out.println("students list [--query <text>] [--json]");
        out.println("students update --id <uuid> [--name <str>] [--email <str>] [--status <status>]");
        out.println("students delete --id <uuid>");
    }

    private static void printCoursesHelp(PrintStream out) {
        out.println("courses add --code <ABC-123> --title <str> --credits <1..6> --instructor <str>");
        out.println("courses get --id <uuid> | --code <str>");
        out.println("courses list [--query <text>] [--json]");
        out.println("courses update --id <uuid> [--title <str>] [--credits <1..6>] [--instructor <str>]");
        out.println("courses delete --id <uuid>");
    }

    private static void printEnrollmentsHelp(PrintStream out) {
        out.println("enrollments add --student <uuid|roll> --course <uuid|code> --term <YYYY-Season>");
        out.println("enrollments set-score --id <uuid> --score <0..100>");
        out.println("enrollments get --id <uuid>");
        out.println("enrollments list [--student <uuid|roll>] [--course <uuid|code>] [--term <YYYY-Season>] [--json]");
    }

    private static void printReportsHelp(PrintStream out) {
        out.println("reports gpa --student <uuid|roll>");
        out.println("reports transcript --student <uuid|roll> [--json]");
    }
}
