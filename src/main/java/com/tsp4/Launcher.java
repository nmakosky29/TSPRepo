package com.tsp4;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public class Launcher {
    static final ObjectMapper mapper = new JsonMapper();
    @SuppressWarnings("CallToPrintStackTrace")
    public static void main (String [] args) throws URISyntaxException, InterruptedException, IOException {
        try (Terminal terminal =
                         TerminalBuilder.builder()
                                 .system(true)
                                 .build()) {
                terminal.enterRawMode();
                // Left arrow key is 68
                // Right arrow key is 67
                // Up arrow key is 65
                // down arrow key is 66
                // enter key is 13
    
        try (Scanner sc = new Scanner(System.in)) {
            String input;
            ArrayList<File> library = (ArrayList<File>) ReadLibrary();
            boolean finished = false;
            clearConsole();
            while (!finished) {
                boolean validInput = false;
                int option = 1;
                int selectInt = 0;
                while (!validInput) {
                    
                    // Greeting Dialogue
                    String menuOut = (
                                    "------------------- SIMPLE GAMES LAUNCHER -------------------\n\t" + 
                                    (option == 1 ? "=> " : "") + "View Library\n\t" + 
                                    (option == 2 ? "=> " : "") + "View Settings\n\t" + 
                                    (option == 3 ? "=> " : "") + "Exit");
                    
                                    
                    redraw(terminal, menuOut);
                    selectInt = terminal.reader().read();

                    switch (selectInt) {
                        // If user presses up arrow on keyboard, decrement option to a min of 1
                        case 65 -> {
                            option = Math.max(1, --option);
                            redraw(terminal, menuOut);
                        }

                        // If user presses down arrow on keyboard, increment option to a max of 3
                        case 66 -> {
                            option = Math.min(3, ++option);
                            redraw(terminal, menuOut);
                        }

                        // If user presses right arrow or the enter key on keyboard, change validInput to true
                        case 67, 13 -> {
                            validInput = true;
                            redraw(terminal, menuOut);
                        }

                        default -> {
                        }
                    }
  
                }
            
            clearConsole();
            
            switch (option) {
                // Case "1": User selects 1. Library
                case 1 -> {
                    validInput = false;
                    while (!validInput) {
                        clearConsole();
                        System.out.println("------------------- LIBRARY -------------------");

                        // If library is empty, print message
                        if (library.isEmpty()) {
                            System.out.println("Library is empty!");
                        } else {
                            // Otherwise, print library
                            int i = 1;
                            for (File f : library) {
                            System.out.printf("\t%d. %s\n", i, f.getName());
                            i++;
                            }       

                            // Add 'back' option
                            System.out.printf("\t%d. Back\n", i);
                        }
                        
                        
                        // User selects game
                        String soption = sc.nextLine().trim();
                        try {
                            int choice = Integer.parseInt(soption);
                            
                            // If the user input is an int between 1 and the number of games, continue to game, otherwise loop
                            if (choice >= 1 && choice <= library.size()) {
                                validInput = true;
                                File gameDir = library.get(choice - 1);
                                
                                // If the main class of the game does not exist, prompt user to return to menu
                                if (!new File(gameDir, "Main.class").exists()) {
                                    System.out.println("No Main.java found in " + gameDir.getAbsolutePath());
                                    
                                    System.out.println("Press enter to return to the menu.");
                                    sc.nextLine();

                                    // Otherwise, launch game using ProcessBuilder
                                } else {
                                    try {
                                        // While loop to facilitate restarting the game
                                        boolean doneWithGame = false;
                                        while (!doneWithGame) {

                                            String mainClass = "com.tsp4.library." + gameDir.getName() + ".Main";
                                            /* exitCode 1 = player win
                                             * exitCode 2 = bot win
                                             * exitCode 0 = draw or nonspecific
                                             * exitCode -1 = defined error
                                             */
                                            int exitCode = new ProcessBuilder("java", "-cp", System.getProperty("java.class.path"), mainClass)
                                                    .inheritIO()
                                                    .start()
                                                    .waitFor();
                                                    
                                            System.out.println("\n(Press enter to continue.)");
                                            sc.nextLine();
            
                                            clearConsole();
                                            // Game Over menu. Options for replaying or going back to menu.
                                            System.out.println("--------------------------------------");
                                            System.out.println("Game exited with code " + exitCode);

                                            // Increment wins or losses counter in config.json
                                            ObjectNode config = (ObjectNode) mapper.readTree(new File(gameDir, "config.json"));
                                            if (config.hasNonNull("wins") && exitCode == 1) {
                                                config.put("wins", config.get("wins").asInt() + 1);
                                                // Write to config.json
                                                mapper.writerWithDefaultPrettyPrinter().writeValue(new File(gameDir, "config.json"), config);

                                            } else if (config.hasNonNull("losses") && exitCode == 2) {
                                                config.put("losses", config.get("losses").asInt() + 1); 
                                                // Write to config.json
                                                mapper.writerWithDefaultPrettyPrinter().writeValue(new File(gameDir, "config.json"), config);
                                            }

                                            if (config.hasNonNull("wins") && config.hasNonNull("losses")) {
                                                System.out.printf("Wins:\t%d\nLosses:\t%d\n", config.get("wins").asInt(), config.get("losses").asInt());
                                            }
                                            System.out.println("\n\t1. Replay");
                                            System.out.println("\t2. Exit to menu");

                                            // For now, if user types "1", game will replay, and any other input will exit to menu
                                            String replayString = sc.nextLine().trim();
                                            int replayInt = Integer.parseInt(replayString);
                                            if (replayInt != 1)
                                                doneWithGame = true;

                                            clearConsole();

                                        }
                                    } catch (IOException | InterruptedException e) {
                                        System.out.println("Could not launch game: " + e);
                                    }
                                }
                            } else if (choice == library.size()+1) {
                                validInput = true;
                            }
                        } catch (NumberFormatException nfe) {
                            System.out.println("Invalid Input");
                        }
                    }
                }

                // Case "2": User selects 2. Settings
                case 2 -> {
                    validInput = false;
                    while (!validInput) {
                        clearConsole();
                        System.out.println("------------------- SETTINGS -------------------");
                        
                        if (library.isEmpty()) {
                            System.out.println("Library is empty!\n");
                            System.out.println("Press enter to return.");
                            sc.nextLine();
                            validInput = true;
                        } else {
                            System.out.println("Select a game to configure:");
                            
                            // Print library
                            int i = 1;
                            for (File f : library) {
                                System.out.printf("\t%d. %s\n", i, f.getName());
                                i++;
                            }
                            System.out.printf("\t%d. Back\n", i);
                            
                            input = sc.nextLine().trim();
                            try {
                                int choice = Integer.parseInt(input);
                                if (choice >= 1 && choice <= library.size()) {
                                    validInput = true;
                                    gameConfig(new File(library.get(choice - 1), "config.json"), sc);
                                } else if (choice == library.size()+1) {
                                    validInput = true;
                                } else {
                                    System.out.println("Invalid Input");
                                }
                            } catch (NumberFormatException nfe) {
                                System.out.println("Invalid Input");
                            }
                            
                            
                        }
                    }
                }
                default -> finished = true;
            }
            }
        }
        } 
    }

    /**
     * Clears the current console. WIP
     * Rev 2: used the one from BoardFunctions that's from the web
     */
    public static void clearConsole() {
        try {
            // 1. Attempt ANSI escape codes
            System.out.print("\033[H\033[2J");
            System.out.flush();

            // 2. Attempt OS-specific clear command
            String os = System.getProperty("os.name").toLowerCase();

            if (os.contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls")
                        .inheritIO()
                        .start()
                        .waitFor();
            } else {
                new ProcessBuilder("clear")
                        .inheritIO()
                        .start()
                        .waitFor();
            }

        } catch (IOException | InterruptedException e) {
            // 3. Fallback: print blank lines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    public static void redraw(Terminal terminal, String content) {
        PrintWriter out = terminal.writer();
        out.print("\033[H");          // cursor to top-left (no clearing)
        // erase leftover characters at the end of each line
        out.print(content.replace("\n", "\033[K\n"));
        out.print("\033[K");          // clear rest of the last line
        out.print("\033[J");          // clear anything below the menu
        out.flush();
    }

    /**
     * Reads the library folder at directory targetDir.
     * @return List of game folders
     */
    public static List<File> ReadLibrary() throws FileNotFoundException, URISyntaxException {
        ArrayList<File> gameFiles;

        File parentDir = new File(Launcher.class.getResource(".").toURI());
        if (!parentDir.exists()) throw new FileNotFoundException("parentDir not found");
        File libraryDir = new File(parentDir, "library");

        if (!libraryDir.exists()) {
            libraryDir.mkdir();
        }

        //gameFiles = new ArrayList<>(Arrays.asList(libraryDir.listFiles()));
        gameFiles = new ArrayList<>();
        for (File g : libraryDir.listFiles()) {
            if (new File(g, "Main.class").exists() && new File(g, "config.json").exists()) {
                gameFiles.add(g);
            }
        }

        return gameFiles;
    }

    /**
     * User interface for editing a game's config.json file.
     * @param cFile config.json file for game
     * @param in    Scanner object for standard input
     */
    private static void gameConfig(File cFile, Scanner in) {
    // Until return
    while (true) {
        boolean validInput = false;

        ObjectNode config = (ObjectNode) mapper.readTree(cFile);
        String name = config.get("name").asString();
        ArrayList<Map.Entry<String, JsonNode>> indeces = new ArrayList<>(config.properties().size());


        String sInput;
        int iInput = 0;
        int i = 1;

        while (!validInput) {
            clearConsole();
            System.out.printf("------------------- %s Config -------------------\n", name);
            System.out.println("Select a setting to edit:");

            // String storing the Keys for config.properties() at the index they will be accessed from.

            
            for (Map.Entry<String, JsonNode> e : config.properties()) {
                if (e.getKey().compareTo(name) != 0) {
                    System.out.printf("\t%d. %s: %s\n", i, e.getKey(), e.getValue().asString());
                    indeces.add(i-1, e);
                    i++;
                }
            }
            System.out.printf("\t%d. Exit\n", i);

            sInput = in.next();
            // Will throw NumberFormatException if the input is not an integer or double (ex: 2 or 2.)
            iInput = (int)Double.parseDouble(sInput);
            if (iInput == i) return;
            validInput = true;
        }
        
        validInput = false;
        i = 1;
        try {
            while (!validInput) {
            
                int selectedIndex = iInput;

                clearConsole();
                System.out.printf("------------------- %s Config -------------------\n", name);
                for (Map.Entry<String, JsonNode> e : indeces) {
                    if (selectedIndex == i)
                        System.out.printf("\t%d. %s: << %s >>\n", i, e.getKey(), e.getValue().asString());
                    else 
                        System.out.printf("\t%d. %s: %s\n", i, e.getKey(), e.getValue().asString());
                    i++;
                }
                System.out.print("\nNew value: ");

                sInput = in.next();
                // If the setting value is an integer, set it as an integer
                if (indeces.get(selectedIndex - 1).getValue().isInt()) {
                    // Will throw NumberFormatException if the input is not an integer or double (ex: 2 or 2.)
                    iInput = (int)Double.parseDouble(sInput);
                    config.put(indeces.get(selectedIndex - 1).getKey(), iInput);
                    validInput = true;
                } else { 
                //Assuming the only other option than an integer is a string
                    config.put(indeces.get(selectedIndex - 1).getKey(), sInput);
                    validInput = true;
                }
                
                // Write to config.json and return
                mapper.writerWithDefaultPrettyPrinter().writeValue(cFile, config);   // file specified when writing
            }
        } catch (NumberFormatException nfe) {

        }
    }
    }
}