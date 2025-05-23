package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyExtractor;
import ch.epfl.rechor.journey.Profile;
import ch.epfl.rechor.journey.Router;
import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Main class of the project.
 * It sets up the GUI components, binds input queries to journey results,
 * and connects everything to the underlying timetable data.
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class Main extends Application {
    private static final int minWidth = 800;
    private static final int minHeight = 600;
    private ObjectBinding<List<Journey>> journeysO;

    /**
     * Entry point for the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Finds the station ID for a given station name in the timetable.
     *
     * @param stations list of stations
     * @param name     name of the station to find
     * @return the index of the station, or -1 if not found.
     */
    private static int stationId(Stations stations, String name) {
        for (int i = 0; i < stations.size(); i++) {
            if (stations.name(i).equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Initializes and starts the JavaFX application. Loads the
     * timetable, sets up the user interface and reactive bindings.
     *
     * @param primaryStage the primary stage for this application,
     *                     onto which the application scene can be set.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        CachedTimeTable timeTable = new CachedTimeTable(
                FileTimeTable.in(Path.of("timetable")));

        List<String> stationNames = new ArrayList<>();
        Map<String, String> map = new HashMap<>();

        for (int i = 0; i < timeTable.stations().size(); i++) {
            String name = timeTable.stations().name(i);
            stationNames.add(name);
        }

        for (int j = 0; j < timeTable.stationAliases().size(); j++) {
            String alias = timeTable.stationAliases().alias(j);
            String realName = timeTable.stationAliases().stationName(j);
            map.put(alias, realName);
        }

        StopIndex stopIndex = new StopIndex(stationNames, map);

        ObjectProperty<Journey> selectedJourney =
                new SimpleObjectProperty<>();
        QueryUI queryUI = QueryUI.create(stopIndex);
        Router router = new Router(timeTable);
        ObjectBinding<Profile> profileObjectBinding = Bindings.createObjectBinding(
                () -> {
                    ObservableValue<String> to = queryUI.arrStopO();
                    if (to.getValue() == null) {
                        return null;
                    }
                    int arr = stationId(timeTable.stations(),
                            to.getValue());
                    if (arr < 0) return null;

                    return router.profile(queryUI.dateO().getValue(), arr);
                },
                queryUI.dateO(), queryUI.arrStopO()
        );
        journeysO = Bindings.createObjectBinding(
                () -> {
                    ObservableValue<String> to = queryUI.arrStopO();
                    ObservableValue<String> from = queryUI.depStopO();

                    if (from.getValue() == null || to.getValue() == null) {
                        return List.of();
                    }
                    int dep = stationId(timeTable.stations(),
                            from.getValue());
                    int arr = stationId(timeTable.stations(),
                            to.getValue());
                    if (arr < 0 || dep < 0) return List.of();

                    return JourneyExtractor.journeys(profileObjectBinding.getValue(), dep);
                },
                queryUI.arrStopO(), queryUI.depStopO(), profileObjectBinding
        );

        ObjectBinding<SummaryUI> summaryUI =
                Bindings.createObjectBinding(() -> {
                            ObservableValue<LocalTime> time = queryUI.timeO();
                            return SummaryUI.create(journeysO, time);
                        },
                        queryUI.timeO(), journeysO
                );


        selectedJourney.bind(summaryUI.getValue()
                .selectedJourneyO());
        DetailUI detailUI = DetailUI.create(selectedJourney);
        SplitPane splitPane = new SplitPane(
                summaryUI.getValue().rootNode(),
                detailUI.rootNode());

        BorderPane root = new BorderPane();
        root.setTop(queryUI.rootNode());
        root.setCenter(splitPane);
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle("ReCHor");
        primaryStage.setMinWidth(minWidth);
        primaryStage.setMinHeight(minHeight);
        primaryStage.show();
        Platform.runLater(() -> scene
                .lookup("#depStop")
                .requestFocus());

    }
}
