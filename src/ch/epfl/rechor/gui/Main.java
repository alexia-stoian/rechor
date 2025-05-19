package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setMinWidth(800);
        primaryStage.setMaxHeight(600);
        TimeTable timeTable = new CachedTimeTable( FileTimeTable.in(Path.of("timetable")));


        List<String> stationNames = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < timeTable.stations().size(); i++) {
            stationNames.add(timeTable.stations().name(i));
            int j=0;
            while(  j<timeTable.stationAliases().size()&&j<timeTable.stations().size()&&!timeTable.stationAliases().stationName(j).equals(timeTable.stations().name(i)))
            {
                j++;
            }
           if( j<timeTable.stationAliases().size()&&j<timeTable.stations().size())
               map.put(timeTable.stations().name(i), timeTable.stationAliases().alias(j));

        }
        StopIndex stopIndex = new StopIndex(stationNames, map);

        ObservableValue<List<Journey>> listObservableValue = new SimpleObjectProperty<>();
        SplitPane center = new SplitPane();
        DetailUI detailUI = new DetailUI(center);
        BorderPane borderPane = new BorderPane();

        QueryUI top = new QueryUI(borderPane, null, null, null, null);

        StopField depStop = new StopField(new TextField(), top.depStopO());
        StopField arrStop = new StopField(new TextField(), top.arrStopO());
//        SummaryUI summaryUI = new SummaryUI(center, null);
//        ObservableValue<String> depO = new SimpleObjectProperty<>(depStop.stopO().getValue());
//        ObservableValue<String> arrO = new SimpleObjectProperty<>(arrStop.stopO().getValue());

      //  Bindings.createObjectBinding(() ->)

        borderPane.setCenter(center);
       // borderPane.setTop(top.rootNode());
        Scene scene = new Scene(borderPane);
        primaryStage.setScene(scene);
        primaryStage.show();

    }
}
