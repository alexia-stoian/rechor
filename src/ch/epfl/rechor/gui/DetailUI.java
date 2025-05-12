package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.TitledPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public record DetailUI(Node rootNode) {
    public static DetailUI create(ObservableValue<Journey> journey) {
        List<GridPaneCirclePair> circlePairs = new ArrayList<>();
        GridPane gridPane = new GridPane();
        Text noJourney = new Text("Aucun voyage");
        noJourney.setVisible(false);

        gridPane.add(noJourney, 0, 0);
        if (journey.getValue().legs().isEmpty()) {
            noJourney.setVisible(true);
            return new DetailUI(noJourney);
        }
        gridPane.setId("legs");
        gridPane.getStylesheets().add("detail.css");
        int rowIndex = 0;

        for (Journey.Leg leg : journey.getValue().legs()) {
            if (leg instanceof Journey.Leg.Foot) {
                gridPane.add(new Text(FormatterFr.formatLeg((Journey.Leg.Foot) leg)), 2, rowIndex++, 2, 1);
            } else if (leg instanceof Journey.Leg.Transport) {
                Text dep = new Text(FormatterFr.formatTime(leg.depTime()));
                dep.getStyleClass().add("departure");
                gridPane.add(dep, 0, rowIndex);
                Circle circleDeparture = new Circle(3);
                int rowIndexDeparture=rowIndex;

                gridPane.add(new Circle(3), 1, rowIndex);
                gridPane.add(new Text(leg.depStop().name()), 2, rowIndex);
                if (!leg.depStop().platformName().isEmpty()) {
                    Text voie = new Text("voie " + leg.depStop().platformName());
                    voie.getStyleClass().add("departure");
                    gridPane.add(voie, 3, rowIndex);
                }
                rowIndex++;
                Accordion accordion = new Accordion();


                ImageView vehicle = new ImageView(VehicleIcons.iconFor(((Journey.Leg.Transport) leg).vehicle()));
                vehicle.setFitHeight(31);
                vehicle.setFitWidth(31);
                vehicle.setPreserveRatio(true);


                if (!leg.intermediateStops().isEmpty()) {
                    gridPane.add(vehicle, 0, rowIndex, 1, 2);
                } else {
                    gridPane.add(vehicle, 0, rowIndex);

                }

                gridPane.add(new Text(FormatterFr.formatRouteDestination(((Journey.Leg.Transport) leg))), 2, rowIndex, 2, 1);
                rowIndex++;
                if (!leg.intermediateStops().isEmpty()) {
                    StringBuilder title = new StringBuilder();
                    title.append(leg.intermediateStops().size()).
                            append(leg.intermediateStops().size() == 1 ? "arrêt, " : "arrêts, ").
                            append(FormatterFr.formatDuration(leg.duration()));

                    GridPane intermediateStopPane = new GridPane();
                    int rowInterStops = 0;
                    while (rowInterStops < leg.intermediateStops().size()) {
                        StringBuilder str = new StringBuilder();
                        Journey.Leg.IntermediateStop intermediateStop = leg.intermediateStops().get(rowInterStops);
                        str.append(FormatterFr.formatTime(intermediateStop.depTime())).
                                append(" ").
                                append(FormatterFr.formatTime(intermediateStop.arrTime())).
                                append(" ").
                                append(intermediateStop.stop().name());

                        intermediateStopPane.add(new Text(FormatterFr.formatTime(intermediateStop.depTime())), 0, rowInterStops);
                        intermediateStopPane.add(new Text(FormatterFr.formatTime(intermediateStop.arrTime())), 1, rowInterStops);
                        intermediateStopPane.add(new Text(intermediateStop.stop().name()), 2, rowInterStops);
//                        intermediateStopPane.addRow(rowInterStops, new Text(str.toString()));
                        intermediateStopPane.getStyleClass().add("intermediate-stops");
                        rowInterStops++;
                    }
                    //accordion.setExpandedPane(new TitledPane("arrets",intermediateStopPane));
                    accordion.getPanes().add(new TitledPane(title.toString(), intermediateStopPane));
                    accordion.setExpandedPane(new TitledPane(title.toString(), intermediateStopPane));
                    gridPane.add(accordion, 2, rowIndex, 2, 1);
                    rowIndex++;
                }


                gridPane.add(new Text(FormatterFr.formatTime(leg.arrTime())), 0, rowIndex);
                Circle circleArrival=new Circle(3);
                int rowIndexArrival=rowIndex;
                gridPane.add(circleArrival, 1, rowIndex);
                circlePairs.add(new GridPaneCirclePair(circleDeparture,circleArrival));
                gridPane.add(new Text(leg.arrStop().name()), 2, rowIndex);
                if (leg.arrStop().platformName() != null) {
                    gridPane.add(new Text("voie " + leg.arrStop().platformName()), 3, rowIndex);
                }
                rowIndex++;

            }
        }

//        gridPaneCirCles.forEach((GridPaneCirclePair circlePair)->{
//          Line line=new Line(circlePair.circle1.row,circle.column,circl)
//
//        });

        return (new DetailUI(gridPane));
    }


    private static class GridPaneCirclePair extends javafx.scene.layout.GridPane {
        private Circle circleDep;
        private Circle circleArr;
        private int row;
        private int column;

        private GridPaneCirclePair(Circle circle1, Circle circle2) {
            this.circleDep = circle1;
            this.circleArr = circle2;
        }

        private Circle getCircleDep()
        {
            return circleDep;
        }
        private Circle getCircleArr()
        {
            return circleArr;
        }
        private static Pane drawLines(List<GridPaneCirclePair> gridPaneCirclePairs)
        {Pane pane=new Pane();
            gridPaneCirclePairs.forEach((GridPaneCirclePair circle)->{
                Line line=new Line(circle.circleDep.getBoundsInParent().getCenterX(),
                        circle.circleDep.getBoundsInParent().getCenterY(),
                        circle.circleArr.getBoundsInParent().getCenterX(),
                        circle.circleArr.getBoundsInParent().getCenterY()

                );
            });
            return pane;
        }

    }
}
