package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.scene.Group;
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

public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {

    public static SummaryUI create(ObservableValue<List<Journey>> listObservableJourney, ObservableValue<LocalTime> timeJourney) {

        List<Journey> journeys = listObservableJourney.getValue();

        ListView<Journey> listView = new ListView<>();
        listView.getStylesheets().add("summary.css");
        listView.setItems(FXCollections.observableArrayList(journeys));
        listView.setCellFactory(lv -> new MyListCell());

        SimpleObjectProperty<Journey> selected = new SimpleObjectProperty<>();
        timeJourney.addListener((obs, oldTime, newTime) -> {
            if (newTime != oldTime) {
                LocalTime time = newTime;
                int index = 0;
                if (time != null) {
                    for (Journey journey : listObservableJourney.getValue()) {
                        if (time.isBefore(journey.depTime().toLocalTime())) {
                            index = listObservableJourney.getValue().indexOf(journey);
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
                (obs, oldVal, newVal) -> selected.set((Journey) newVal)
        );

        listView.setCellFactory(lv -> new MyListCell());

        return new SummaryUI(listView, selected);
    }

    private static class MyListCell extends ListCell<Journey> {
        private final Text left;
        private final Text duration;
        private final Text direction;
        private final Text right;
        private final HBox bottom;
        private final HBox top;
        private final Group group;
        private final Line line;
        private final ImageView vehicle;
        private Pane center;
        private BorderPane borderPane;
        private Circle dep;
        private Circle arr;
        private List<Circle> transferCircle;

        private MyListCell() {
            direction = new Text();
            right = new Text();
            left = new Text();
            left.getStyleClass().add("departure");

            duration = new Text();
            bottom = new HBox(duration);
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
                    dep.setRadius(3);
                    arr.setRadius(3);

                    arr.setCenterX(getWidth() - 5);
                    dep.setCenterX(5);

                    dep.setCenterY(center.getHeight() / 2.0);
                    arr.setCenterY(center.getHeight() / 2.0);

                    line.setStartX(dep.getCenterX());
                    line.setEndX(arr.getCenterX());

                    line.setStartY(getHeight() / 2);
                    line.setEndY(getHeight() / 2);

                    center.getChildren().add(dep);
                    center.getChildren().add(arr);
                    center.getChildren().add(line);
                    for (Circle node : transferCircle) {
                        Object position = node.getUserData();
                        if (position instanceof Double) {
                            double p = (double) position;
                            double centerX = p * (arr.getCenterX() - dep.getCenterX());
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

            group = new Group(dep, arr);
            transferCircle = new ArrayList<>();
            vehicle = new ImageView();
            top = new HBox(vehicle, direction);
            top.getStyleClass().add("route");
            borderPane = new BorderPane(center, top, right, bottom, left);
            borderPane.getStyleClass().add("journey");
        }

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
                    if (journey.legs().get(index) instanceof Journey.Leg.Transport) break;
                    index++;
                }
                duration.setText(FormatterFr.formatDuration(journey.duration()));
                direction.setText(FormatterFr.formatRouteDestination((Journey.Leg.Transport) journey.legs().get(index)));
                transferCircle.clear();
                for (Journey.Leg leg : journey.legs()) {
                    if (leg instanceof Journey.Leg.Transport) {
                        Circle transfer = new Circle(3);
                        transfer.getStyleClass().add("transfer");
                        double position = (double) (Duration.between(journey.depTime(), leg.arrTime()).toMinutes())
                                / (journey.duration().toMinutes());
                        transfer.setUserData(position);
                        transferCircle.add(transfer);
                    }
                }
                transferCircle.removeLast();

                vehicle.setImage(VehicleIcons.iconFor(((Journey.Leg.Transport) journey.legs().get(index)).vehicle()));
                vehicle.setFitHeight(20);
                vehicle.setFitWidth(20);
                vehicle.setPreserveRatio(true);
                right.setText(FormatterFr.formatTime(journey.arrTime()));
            }
            setGraphic(borderPane);
        }
    }
}
