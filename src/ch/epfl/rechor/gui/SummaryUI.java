package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


/**
 * Represents the part of the GUI that shows the details of a journey
 *
 * @param rootNode the given root node
 * @param selectedJourneyO the current selected journey
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public record SummaryUI(Node rootNode,
                        ObservableValue<Journey> selectedJourneyO) {
    private static final int size = 20;
    private static final int marginUnits = 5;
    private static final int marginRadius = 3;
    private static final double value = 2.0;


    /**
     * Creates a new SummaryUI instance bound to observable lists of
     * journeys and selected time. Automatically synchronizes the
     * selected journey based on the time and journey list.
     *
     * @param listObservableJourney the list of journeys to display
     * @param timeJourney the time used to determine which journey to select
     * @return an instance of SummaryUI
     */
    public static SummaryUI create(ObservableValue<List<Journey>>
                                           listObservableJourney,
                                   ObservableValue<LocalTime> timeJourney) {

        List<Journey> journeys = listObservableJourney.getValue();

        ListView<Journey> listView = new ListView<>();
        listView.getStylesheets().add("summary.css");
        listView.setItems(FXCollections.observableArrayList(journeys));
        listView.setCellFactory(lv -> new MyListCell());

        SimpleObjectProperty<Journey> selected = new SimpleObjectProperty<>();
        timeJourney.addListener((obs, oldTime, newTime) -> {
            if (newTime != oldTime) {
                int index = 0;
                if (newTime != null) {
                    for (Journey journey : listObservableJourney.getValue()) {
                        if (newTime.isBefore(journey.depTime().toLocalTime())) {
                            index = listObservableJourney.getValue()
                                    .indexOf(journey);
                            break;
                        }
                    }
                }
                listView.getSelectionModel().select(index);
                listView.scrollTo(index);
                selected.set(listObservableJourney.getValue().get(index));
            }
        });

        listObservableJourney.addListener((obs, oldList, newList) -> {
                if (newList == null || newList.isEmpty()) {
                    listView.setItems(FXCollections.observableArrayList());
                    selected.set(null);
                } else {
                    listView.setItems(FXCollections.observableArrayList(newList));
                    LocalTime time = timeJourney.getValue();
                    int index = 0;
                    if (time != null) {
                        for (Journey journey : newList) {
                            if (time.isBefore(journey.depTime().toLocalTime())) {
                                index = newList.indexOf(journey);
                                break;
                            }
                        }
                    }
                    listView.getSelectionModel().select(index);
                    listView.scrollTo(index);
                    selected.set(newList.get(index));
                }

        });

        listView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> selected.set(newVal)
        );

        listView.setCellFactory(lv -> new MyListCell());

        return new SummaryUI(listView, selected);
    }

    /**
     * Custom ListCell to graphically represent each
     * journey in the list view.
     */
    private static class MyListCell extends ListCell<Journey> {
        private final Text left;
        private final Text duration;
        private final Text direction;
        private final Text right;
        private final Line line;
        private final ImageView vehicle;
        private final Pane center;
        private final BorderPane borderPane;
        private final Circle dep;
        private final Circle arr;
        private final List<Circle> transferCircle;

        /**
         * Constructs a custom cell with graphical elements
         * for journey display.
         */
        private MyListCell() {
            direction = new Text();
            right = new Text();
            left = new Text();
            left.getStyleClass().add("departure");

            duration = new Text();
            HBox bottom = new HBox(duration);
            bottom.getStyleClass().add("duration");
            line = new Line();

            center = new Pane() {
                {
                    getChildren().add(line);
                }
                @Override
                protected void layoutChildren() {
                    super.layoutChildren();

                    center.getChildren().clear();
                    dep.getStyleClass().add("dep-arr");
                    arr.getStyleClass().add("dep-arr");
                    center.setPrefSize(0, 0);
                    dep.setRadius(marginRadius);
                    arr.setRadius(marginRadius);

                    arr.setCenterX(getWidth() - marginUnits);
                    dep.setCenterX(marginUnits);

                    dep.setCenterY(center.getHeight() / value);
                    arr.setCenterY(center.getHeight() / value);

                    line.setStartX(dep.getCenterX());
                    line.setEndX(arr.getCenterX());

                    line.setStartY(getHeight() / value);
                    line.setEndY(getHeight() / value);

                    center.getChildren().addAll(dep, arr, line);
                    for (Circle node : transferCircle) {
                        Object position = node.getUserData();
                        if (position instanceof Double) {
                            double p = (double) position;
                            double centerX = p * (arr.getCenterX()
                                    - dep.getCenterX());
                            (node).setCenterX(centerX);
                            (node).setCenterY(dep.getCenterY());
                            center.getChildren().add(node);
                        }
                    }
                }

            };
            dep = new Circle();
            dep.getStyleClass().add("dep-arr");

            arr = new Circle();
            arr.getStyleClass().add("dep-arr");

            transferCircle = new ArrayList<>();
            vehicle = new ImageView();
            HBox top = new HBox(vehicle, direction);
            top.getStyleClass().add("route");
            borderPane = new BorderPane(center, top, right, bottom, left);
            borderPane.getStyleClass().add("journey");
        }

        /**
         * Updates the graphical content of the cell based on the journey data.
         *
         * @param journey The new item for the cell.
         * @param empty whether this cell represents data from the list.
         *              If it is empty, then it does not represent any
         *              domain data, but is a cell being used to render
         *              an "empty" row.
         */
        @Override
        protected void updateItem(Journey journey, boolean empty) {
            super.updateItem(journey, empty);
            if (empty || journey == null) {
                setText(null);
                setGraphic(null);
            } else {
                dep.getStyleClass().add("dep-arr");
                arr.getStyleClass().add("dep-arr");
                int index = 0;
                left.setText(FormatterFr.formatTime(journey.depTime()));
                while (index < journey.legs().size()) {
                    if (journey.legs().get(index) instanceof Journey.Leg.Transport)
                        break;
                    index++;
                }
                duration.setText(FormatterFr.formatDuration(journey.duration()));
                direction.setText(FormatterFr.formatRouteDestination(
                        (Journey.Leg.Transport) journey.legs().get(index)));
                transferCircle.clear();
                for (Journey.Leg leg : journey.legs()) {
                    if (leg instanceof Journey.Leg.Transport) {
                        Circle transfer = new Circle(marginRadius);
                        transfer.getStyleClass().add("transfer");
                        double position = (double) (Duration.between(
                                journey.depTime(),
                                leg.arrTime()).toMinutes())
                                / (journey.duration().toMinutes());
                        transfer.setUserData(position);
                        transferCircle.add(transfer);
                    }
                }
                transferCircle.removeLast();

                vehicle.setImage(VehicleIcons.iconFor
                        (((Journey.Leg.Transport) journey.legs()
                                .get(index)).vehicle()));
                vehicle.setFitHeight(size);
                vehicle.setFitWidth(size);
                vehicle.setPreserveRatio(true);
                right.setText(FormatterFr.formatTime(journey.arrTime()));
            }
            setGraphic(borderPane);
        }
    }
}
