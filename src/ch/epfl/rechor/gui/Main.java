package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyExtractor;
import ch.epfl.rechor.journey.Profile;
import ch.epfl.rechor.journey.Router;
import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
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

public final class Main extends Application {
    private ObjectBinding<List<Journey>> journeysO;

    public static void main(String[] args) {
        launch(args);
    }

    private static int stationId(Stations stations, String name) {
        for (int i = 0; i < stations.size(); i++) {
            if (stations.name(i).equals(name)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        CachedTimeTable timeTable = new CachedTimeTable(FileTimeTable.in(Path.of("timetable")));

        List<String> stationNames = new ArrayList<>();
        Map<String, String> map = new HashMap<>();

        for (int i = 0; i < timeTable.stations().size(); i++) {
            String name = timeTable.stations().name(i);
            stationNames.add(name);
        }

        for (int j = 0; j < timeTable.stationAliases().size(); j++) {
            String alias = timeTable.stationAliases().alias(j);
            String realName = timeTable.stationAliases().stationName(j);
            map.put(realName, alias);
        }

        StopIndex stopIndex = new StopIndex(stationNames, map);

        ObjectProperty<Journey> selectedJourney = new SimpleObjectProperty<>();
        QueryUI queryUI = QueryUI.create(stopIndex);

        journeysO = Bindings.createObjectBinding(
                () -> {
                    ObservableValue<String> from = queryUI.depStopO();
                    ObservableValue<String> to = queryUI.arrStopO();
                    if (from.getValue() == null || to.getValue() == null) {
                        return List.of();
                    }
                    int dep = stationId(timeTable.stations(), from.getValue());
                    int arr = stationId(timeTable.stations(), to.getValue());
                    if (arr < 0 || dep < 0) return List.of();

                    Router router = new Router(timeTable);

                    Profile profile = router.profile(queryUI.dateO().getValue(), arr);

                    return JourneyExtractor.journeys(profile, dep);

                },

                queryUI.depStopO(), queryUI.arrStopO(), queryUI.dateO(), queryUI.timeO()
        );
        ObjectBinding<SummaryUI> summaryUI = Bindings.createObjectBinding(() -> {
                    ObservableValue<LocalTime> time= queryUI.timeO();
                    return SummaryUI.create(journeysO, time);
                },
                queryUI.depStopO(), queryUI.arrStopO(), queryUI.dateO(), queryUI.timeO()
        );


        selectedJourney.bind(summaryUI.getValue().selectedJourneyO());
        DetailUI detailUI = DetailUI.create(selectedJourney);
        SplitPane splitPane = new SplitPane(summaryUI.getValue().rootNode(), detailUI.rootNode());

        BorderPane root = new BorderPane();
        root.setTop(queryUI.rootNode());
        root.setCenter(splitPane);
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle("ReCHor");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
        Platform.runLater(() -> scene.lookup("#depStop").requestFocus());

    }
}
