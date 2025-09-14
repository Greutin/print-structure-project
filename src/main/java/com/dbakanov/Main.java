package com.dbakanov;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class Main {
    private static final Set<String> IGNORED_DIRS = new HashSet<>(Arrays.asList(
            ".git", ".idea", "node_modules", "target", "build", "out", ".gradle", ".settings",
            "bin", "__pycache__", ".vscode", ".vs", "dist", ".venv"
    ));

    private static final Set<String> IGNORED_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".class", ".jar", ".war", ".ear", ".zip", ".tar", ".gz", ".rar", ".iml"
    ));

    private static int folderCount = 0;
    private static int fileCount = 0;

    private static boolean showHidden = false;
    private static boolean showStats = true;
    private static boolean asciiMode = false;
    private static int maxDepth = Integer.MAX_VALUE;
    private static Path ignoreFilePath = null;

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8));

        Path startPath = Paths.get(".").toAbsolutePath();
        List<String> argsList = Arrays.asList(args);

        if (argsList.contains("--help")) {
            printHelp();
            return;
        }

        for (String arg : args) {
            if (arg.startsWith("--max-depth=")) {
                try {
                    maxDepth = Integer.parseInt(arg.substring("--max-depth=".length()));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid value for --max-depth");
                    return;
                }
            } else if (arg.equals("--all")) {
                showHidden = true;
            } else if (arg.equals("--no-stats")) {
                showStats = false;
            } else if (arg.equals("--ascii")) {
                asciiMode = true;
            } else if (arg.startsWith("--ignore-file=")) {
                ignoreFilePath = Paths.get(arg.substring("--ignore-file=".length()));
            } else if (arg.startsWith("--no-default-ignore")) {
                IGNORED_DIRS.clear();
                IGNORED_EXTENSIONS.clear();
            } else if (!arg.startsWith("--")) {
                startPath = Paths.get(arg).toAbsolutePath();
            }
        }

        if (ignoreFilePath != null) {
            loadIgnoreRules(ignoreFilePath);
        }

        File rootDir = startPath.toFile();
        if (!rootDir.exists()) {
            System.err.println("Error: Path does not exist -> " + rootDir);
            return;
        }

        System.out.println("Project structure: " + startPath + "\n");
        printTree(rootDir, "", true, 0);

        if (showStats) {
            System.out.println("\nStatistics:");
            System.out.println("Folders: " + folderCount);
            System.out.println("Files: " + fileCount);
            System.out.println("Total: " + (folderCount + fileCount));
        }
    }

    private static void loadIgnoreRules(Path ignoreFilePath) {
        if (!Files.exists(ignoreFilePath)) {
            System.err.println("Ignore file not found: " + ignoreFilePath);
            return;
        }

        try {
            List<String> lines = Files.readAllLines(ignoreFilePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("#") || line.isEmpty()) continue;

                if (line.endsWith("/")) {
                    String dirName = line.substring(0, line.length() - 1);
                    IGNORED_DIRS.add(dirName);
                } else if (line.startsWith(".")) {
                    IGNORED_EXTENSIONS.add(line);
                } else {
                    IGNORED_EXTENSIONS.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading ignore file: " + e.getMessage());
        }
    }

    private static void printTree(File file, String indent, boolean isLast, int depth) {
        String name = file.getName();

        if ((!showHidden && file.isHidden()) ||
                IGNORED_DIRS.contains(name) ||
                shouldIgnoreFile(name)) {
            return;
        }

        if (file.isDirectory()) {
            folderCount++;
        } else {
            fileCount++;
        }

        System.out.print(indent);

        String branchLast = asciiMode ? "+-- " : "└── ";
        String branchMid = asciiMode ? "|-- " : "├── ";
        String pipe = asciiMode ? "|   " : "│   ";
        String space = "    ";

        if (isLast) {
            System.out.print(branchLast);
            indent += space;
        } else {
            System.out.print(branchMid);
            indent += pipe;
        }

        System.out.println(name);

        if (file.isDirectory() && depth < maxDepth) {
            File[] files = file.listFiles();
            if (files != null) {
                Comparator<File> comparatorFiles = (f1, f2) -> {
                    if (f1.isDirectory() && !f2.isDirectory()) return -1;
                    if (!f1.isDirectory() && f2.isDirectory()) return 1;
                    return f1.getName().compareTo(f2.getName());
                };

                files = Arrays.stream(files)
                        .filter(f -> (showHidden || !f.isHidden()))
                        .filter(f -> !IGNORED_DIRS.contains(f.getName()))
                        .filter(f -> !shouldIgnoreFile(f.getName()))
                        .sorted(comparatorFiles)
                        .toArray(File[]::new);

                for (int i = 0; i < files.length; i++) {
                    printTree(files[i], indent, i == files.length - 1, depth + 1);
                }
            }
        }
    }

    private static boolean shouldIgnoreFile(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0) {
            String extension = filename.substring(dotIndex);
            return IGNORED_EXTENSIONS.contains(filename) || IGNORED_EXTENSIONS.contains(extension);
        }
        return false;
    }

    private static void printHelp() {
        System.out.println("Usage: java -jar tree-printer.jar [path] [options]");
        System.out.println("\nOptions:");
        System.out.println("  --help                   Show this help message");
        System.out.println("  --max-depth=N            Limit tree depth (default: unlimited)");
        System.out.println("  --all                    Show hidden files and directories");
        System.out.println("  --no-stats               Disable statistics output");
        System.out.println("  --ascii                  Use ASCII characters (+--, |--) instead of Unicode");
        System.out.println("  --ignore-file            Path to custom ignore rules");
        System.out.println("  --no-default-ignore      Clear default ignore rules");
    }
}
