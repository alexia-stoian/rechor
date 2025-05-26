package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.util.Pair;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;

/**
 * Represents the part of the GUI that shows the details of a journey.
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public record DetailUI(Node rootNode) {
    private static MyGridPane gridPane;
    private static final int width = 2;
    private static final int radius = 3;
    private static final int sizePixels = 31;
    private static final String paint = "FF0000";


    /**
     * Creates the scene graph and return an instance of DetailUI
     * containing a reference to its root.
     *
     * @param journeyO the observable journey whose details are
     *                to be displayed in the GUI
     * @return an instance of DetailUI containing a reference
     * to its root
     */
    public static DetailUI create(ObservableValue<Journey> journeyO) {
        Pane linePane = new Pane();
        gridPane = new MyGridPane(linePane);
        linePane.setId("annotations");

        VBox vbox = getvBox(journeyO, linePane, gridPane);

        VBox noJourneyVBox = new VBox(new Text("Aucun voyage"));

        noJourneyVBox.setId("no-journey");
        noJourneyVBox.visibleProperty().bind
                (Bindings.createBooleanBinding(()
                        -> journeyO.getValue() == null, journeyO));

        StackPane stackPane1 = new StackPane(vbox, noJourneyVBox);

        ScrollPane scrollPane = new ScrollPane(stackPane1);
        scrollPane.getStylesheets().add("detail.css");
        scrollPane.setId("detail");

        gridPane.setId("legs");

        journeyO.subscribe((newValue)->{
            linePane.getChildren().clear();
            gridPane.getChildren().clear();
            gridPane.clearCircles();
            if (newValue != null)
            {
                journeyDraw(newValue);
            }
        });

        return (new DetailUI(scrollPane));
    }

    /**
     * Constructs the journey
     *
     * @param journeyO the given journey
     */
    public static void journeyDraw(Journey journeyO)
    {
        int rowIndex = 0;

        for (Journey.Leg leg : journeyO.legs()) {
            if (leg instanceof Journey.Leg.Foot) {
                gridPane.add(new Text(FormatterFr
                                .formatLeg((Journey.Leg.Foot) leg)),
                        2, rowIndex++, 2, 1);
            } else if (leg instanceof Journey.Leg.Transport) {
                Text dep = new Text(FormatterFr
                        .formatTime(leg.depTime()));
                dep.getStyleClass().add("departure");
                gridPane.add(dep, 0, rowIndex);
                Circle circleDeparture = new Circle(radius);

                gridPane.add(circleDeparture, 1, rowIndex);
                gridPane.add(new Text(leg.depStop().name()),
                        2, rowIndex);

                if (leg.depStop().platformName()!=null&&!leg.depStop().platformName().isEmpty()) {
                    Text voie = new Text(new StringBuilder()
                            .append("voie ")
                            .append(leg.depStop().platformName())
                            .toString());
                    voie.getStyleClass().add("departure");
                    gridPane.add(voie, 3, rowIndex);
                }

                rowIndex++;
                Accordion accordion = new Accordion();

                ImageView vehicle = new ImageView(VehicleIcons.iconFor
                        (((Journey.Leg.Transport) leg).vehicle()));
                vehicle.setFitHeight(sizePixels);
                vehicle.setFitWidth(sizePixels);
                vehicle.setPreserveRatio(true);
                if (!leg.intermediateStops().isEmpty()) {
                    gridPane.add(vehicle, 0, rowIndex,
                            1, 2);
                } else {
                    gridPane.add(vehicle, 0, rowIndex);
                }

                gridPane.add(new Text(FormatterFr.formatRouteDestination
                                (((Journey.Leg.Transport) leg))),
                        2, rowIndex, 2, 1);
                rowIndex++;
                if (!leg.intermediateStops().isEmpty()) {
                    StringBuilder title = new StringBuilder();
                    title.append(leg.intermediateStops().size()).
                            append(leg.intermediateStops().size() == 1
                                    ? " arrêt, "
                                    : " arrêts, ").
                            append(FormatterFr.formatDuration(leg.duration()));

                    GridPane intermediateStopPane = new GridPane();
                    int rowInterStops = 0;
                    while (rowInterStops < leg.intermediateStops().size()) {
                        Journey.Leg.IntermediateStop intermediateStop =
                                leg.intermediateStops().get(rowInterStops);
                        intermediateStopPane.add(new Text(FormatterFr.formatTime
                                        (intermediateStop.arrTime())),
                                0, rowInterStops);
                        intermediateStopPane.add(new Text(FormatterFr.formatTime
                                        (intermediateStop.depTime())),
                                1, rowInterStops);
                        intermediateStopPane.add(new Text(
                                        intermediateStop.stop().name()),
                                2, rowInterStops);
                        intermediateStopPane.getStyleClass()
                                .add("intermediate-stops");
                        rowInterStops++;
                    }
                    accordion.getPanes().add(new TitledPane
                            (title.toString(), intermediateStopPane));
                    accordion.setExpandedPane(new TitledPane
                            (title.toString(), intermediateStopPane));
                    gridPane.add(accordion, 2,
                            rowIndex, 2, 1);
                    rowIndex++;
                }

                gridPane.add(new Text(FormatterFr.formatTime(leg.arrTime())),
                        0, rowIndex);
                Circle circleArrival = new Circle(radius);

                gridPane.add(circleArrival, 1, rowIndex);
                gridPane.add(new Text(leg.arrStop().name()),
                        2, rowIndex);

                gridPane.add(circleDeparture, circleArrival);
                if (leg.arrStop().platformName() != null&& !leg.arrStop().platformName().isEmpty()) {
                    gridPane.add(new Text(new StringBuilder()
                                    .append("voie ")
                                    .append(leg.arrStop().platformName())
                                    .toString()),
                            3, rowIndex);
                }
                rowIndex++;
            }
        }
    }

    /**
     * Creates the VBox with the journey detail view
     * and map and calendar buttons.
     *
     * @param journeyO the given journey
     * @param linePane the given Pane for line
     * @param gridPane the given MyGridPane
     * @return the constructed VBox
     */
    private static VBox getvBox(ObservableValue<Journey> journeyO,
                                Pane linePane,
                                MyGridPane gridPane) {

        StackPane stackPane2 = new StackPane(linePane, gridPane);

        Button buttonMap = new Button("Carte");
        buttonMap.setOnAction(e -> {
            String g = JourneyGeoJsonConverter.toGeoJson
                    (journeyO.getValue());

            try {
                URI uri = new URI("https",
                        "umap.osm.ch", "/fr/map",
                        "data=" + g, null);
                Desktop.getDesktop().browse(uri);
            } catch (URISyntaxException | IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        Button buttonCalendar = getCalendarButton(journeyO);
        HBox hBox = new HBox(buttonMap, buttonCalendar);
        hBox.setId("buttons");

        return new VBox(stackPane2, hBox);
    }

    /**
     * Creates the button for the calendar
     *
     * @param journeyO the given journey
     * @return the button
     */
    private static Button getCalendarButton(ObservableValue<Journey> journeyO) {
        Button buttonCalendar = new Button("Calendrier");
        buttonCalendar.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            StringBuilder title = new StringBuilder();
            ISO_LOCAL_DATE.format(journeyO.getValue().depTime());
            title.append("voyage_").append(ISO_LOCAL_DATE.format
                    (journeyO.getValue().depTime()));
            fileChooser.setInitialFileName(title.toString());
            fileChooser.setTitle(title.toString());
            fileChooser.getExtensionFilters().add(new FileChooser
                    .ExtensionFilter("iCalendar Files",
                    "*.ics"));

            File file = fileChooser.showSaveDialog(((Button)
                    e.getSource()).getScene().getWindow());
            try {
                Files.writeString(file.toPath(),
                        JourneyIcalConverter.toIcalendar
                                (journeyO.getValue()));
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        return buttonCalendar;
    }

    /**
     * Custom GridPane to manage drawing connection
     * lines between stops.
     */

    private static class MyGridPane extends GridPane {
        private static final List<Pair<Circle, Circle>> circlePairs =
                new ArrayList<>();
        private static Pane linePane;

        /**
         * Constructs a MyGridPane with the specified pane
         * for drawing lines.
         *
         * @param linePane the Pane on which connection lines
         *                between journey stops will be drawn
         */
        private MyGridPane(Pane linePane) {
            MyGridPane.linePane = linePane;
        }

        /**
         * Adds a pair of circles representing a connection
         * between two journey points. These circles will later be
         * used to draw a line between them.
         *
         * @param circle1 the departure circle
         * @param circle2 the arrival circle
         */
        private void add(Circle circle1, Circle circle2) {
            circlePairs.add(new Pair<>(circle1, circle2));
        }

        /**
         * Clears the circles
         */
        private void clearCircles(){
            circlePairs.clear();
        }
        /**
         * Overrides the layoutChildren method to draw lines between
         * all registered circle pairs. This method is automatically
         * called during layout passes.
         */
        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            linePane.getChildren().clear();
            for (Pair<Circle, Circle> pair : circlePairs) {
                Circle dep = pair.getKey();
                Circle arr = pair.getValue();
                double xStart = dep.getBoundsInParent().getCenterX();
                double yStart = dep.getBoundsInParent().getCenterY();
                double xEnd = arr.getBoundsInParent().getCenterX();
                double yEnd = arr.getBoundsInParent().getCenterY();
                Line line = new Line(xStart, yStart, xEnd, yEnd);
                line.setStroke(Paint.valueOf(paint));
                line.setStrokeWidth(width);
                linePane.getChildren().add(line);
            }
        }
    }
}