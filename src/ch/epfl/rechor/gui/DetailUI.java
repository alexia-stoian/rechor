package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Vehicle;
import javafx.beans.value.ObservableValue;
import javafx.geometry.NodeOrientation;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;

public record DetailUI(Node rootNode) {
    public static DetailUI create(ObservableValue<Journey> journey) {

        GridPane gridPane = new GridPane();
        gridPane.setId("legs");
        int rowIndex=0;
        for(Journey.Leg leg :journey.getValue().legs())
        {
            if(leg instanceof Journey.Leg.Foot)
            {
                gridPane.add(new Text(FormatterFr.formatLeg((Journey.Leg.Foot) leg)),2,rowIndex++,2,1);
            }
            else if(leg instanceof Journey.Leg.Transport)
            {
                gridPane.add(new Text(FormatterFr.formatTime(leg.depTime())),0, rowIndex);
                gridPane.add(new Circle(3),1,rowIndex);
                gridPane.add(new Text(leg.depStop().name()),2,rowIndex);
                gridPane.add(new Text("voie " +leg.depStop().platformName()),3,rowIndex);
                rowIndex++;
                System.out.println(((Journey.Leg.Transport) leg).vehicle());

                gridPane.add(new ImageView(VehicleIcons.iconFor(((Journey.Leg.Transport) leg).vehicle())),0,rowIndex);
                gridPane.add(new Text(FormatterFr.formatRouteDestination(((Journey.Leg.Transport) leg))),2,rowIndex,2,1);
                rowIndex++;
                if(!leg.intermediateStops().isEmpty())
                {
                    System.out.println("ok");
                    Accordion accordion=new Accordion();
                    StringBuilder title=new StringBuilder();
                    title.append(leg.intermediateStops().size()).
                            append(leg.intermediateStops().size()==1 ? "arrêt, " : "arrêts, ").
                            append(leg.duration()).append(" min");

                    GridPane intermediateStopPane=new GridPane();
                    int rowInterStops=0;
                    while(rowInterStops<leg.intermediateStops().size()) {
                        StringBuilder str=new StringBuilder();
                        Journey.Leg.IntermediateStop intermediateStop=leg.intermediateStops().get(rowInterStops);
                        str.append(FormatterFr.formatTime(intermediateStop.depTime())).
                                append(" ").
                                append(FormatterFr.formatTime(intermediateStop.arrTime())).
                                append(" ").
                                append(intermediateStop.stop().name());

                        intermediateStopPane.addRow(rowInterStops,new Text(str.toString()));
                        rowInterStops++;
                    }
                    //accordion.getPanes().add(intermediateStopPane);
                    accordion.setExpandedPane(new TitledPane(title.toString(),intermediateStopPane));
                    gridPane.add(accordion,2,rowIndex,2,1);
                    rowIndex++;
                }


                gridPane.add(new Text(FormatterFr.formatTime(leg.arrTime())),0, rowIndex);
                gridPane.add(new Circle(3),1,rowIndex);
                gridPane.add(new Text(leg.arrStop().name()),2,rowIndex);
                gridPane.add(new Text(leg.arrStop().platformName()),3,rowIndex);
                rowIndex++;

            }
        }
//        String journeyIcal = JourneyIcalConverter.toIcalendar(journey.getValue());
//        String[] legs = journeyIcal.split("\n");
//gridPane.add(new Text(0,0,FormatterFr.formatTime(journey.getValue().depTime()));
//
//
//        ScrollPane scrollPane = new ScrollPane();
//        scrollPane.getStylesheets().add("detail.css");
//        scrollPane.setId("detail");
//
//        VBox vBoxNode1 = new VBox();
//        vBoxNode1.setStyle(scrollPane.getStylesheets().getFirst());
//
//
//        VBox vBoxNode2 = new VBox();
//        vBoxNode2.setStyle(scrollPane.getStylesheets().getFirst());
//
//        StackPane stackPane = new StackPane(vBoxNode1);
//
//
//        // GridPane gridPane = new GridPane();
//
//        //  gridPane.addColumn(0, );
//        Node detail = new ScrollPane();
//        detail.setId("detail");
//        detail.setNodeOrientation(NodeOrientation.INHERIT);
       return new DetailUI(gridPane);
    }

}
