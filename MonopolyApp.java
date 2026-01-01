import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.File;
import java.util.Arrays;

// I was unable to use the Java file given by the professor so I set up the FX myself and asked AI which fx to import above to run a UI
// Prompt: What imports do I need to create a UI that can have boxes, text and buttons.

public class MonopolyApp extends Application {

    private Board gameBoard;
    private TextArea logBox;
    private ListView<String> propertyList;
    private ListView<String> playerList;
    private Label currentTurn;

    @Override
    public void start(Stage mainWindow) {

        gameBoard = new Board();
        gameBoard.allProperties.addAll(Arrays.asList(
                new Property("Old Kent Road", 60, 2),
                new Property("Pall Mall", 60, 4),
                new Property("Trafalgar Square", 400, 50),
                new Property("Park Lane", 350, 35)
        ));

        gameBoard.allPlayers.add(new Player("Player 1", 1500));
        gameBoard.allPlayers.add(new Player("Player 2", 1500));

        propertyList = new ListView<>();
        playerList = new ListView<>();
        logBox = new TextArea();
        logBox.setEditable(false);
        logBox.setPrefRowCount(10);

        currentTurn = new Label("Turn: " + gameBoard.allPlayers.get(gameBoard.playerTurn).playerName);

        Button btnRoll = new Button("Roll");
        Button btnSave = new Button("Save");
        Button btnLoad = new Button("Load");
        Button exitButton = new Button("Quit Game");

        btnRoll.setOnAction(e -> {
            String res = gameBoard.takeTurnUI();
            logBox.appendText(res + "\n");
            updateList();
            currentTurn.setText("Turn: " + gameBoard.allPlayers.get(gameBoard.playerTurn).playerName);
        });

        btnSave.setOnAction(e -> {
            try {
                gameBoard.saveGame("monopolySave.dat");
                logBox.appendText("saved.\n");
            } catch (Exception ex) {
                logBox.appendText("save has broke: " + ex.getMessage() + "\n");
            }
        });

        btnLoad.setOnAction(e -> {
            try {
                File check = new File("monopolySave.dat");
                if (!check.exists()) {
                    logBox.appendText("can't find save file.\n");
                    return;
                }
                gameBoard = Board.loadGame("monopolySave.dat");
                logBox.appendText("loaded game.\n");
                updateList();
                currentTurn.setText("Turn: " + gameBoard.allPlayers.get(gameBoard.playerTurn).playerName);
            } catch (Exception ex) {
                logBox.appendText("load is not saving: " + ex.getMessage() + "\n");
            }
        });

        exitButton.setOnAction(e -> mainWindow.close());

        VBox left = new VBox();
        left.getChildren().addAll(new Label("Properties"), propertyList);

        VBox right = new VBox();
        right.getChildren().addAll(new Label("Log"), logBox, new Label("Players"), playerList);

        HBox top = new HBox(currentTurn);
        HBox bottomBtns = new HBox();
        bottomBtns.getChildren().addAll(btnRoll, btnSave, btnLoad, exitButton);

        VBox layout = new VBox();
        layout.getChildren().addAll(top, left, right, bottomBtns);
        layout.setSpacing(8);

        Scene scene = new Scene(layout, 900, 560);
        layout.setStyle("-fx-background-color: #ffd6e7;");

        updateList();

        mainWindow.setTitle("Monopoly UI");
        mainWindow.setScene(scene);
        mainWindow.show();
    }

    private void updateList() {
        propertyList.getItems().clear();
        for (Property p : gameBoard.allProperties)
            propertyList.getItems().add(p.toString());

        playerList.getItems().clear();
        for (Player p : gameBoard.allPlayers)
            playerList.getItems().add(p.toString(gameBoard.allProperties));
    }

    public static void main(String[] args) {
        launch(args);
    }
}


