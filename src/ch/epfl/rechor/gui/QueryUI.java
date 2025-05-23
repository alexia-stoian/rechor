package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.converter.LocalTimeStringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents the "query interface", the part of the graphical
 * interface that allows the user to choose the desired
 * departure and arrival stops, and the desired travel date/time
 *
 * @param rootNode node at the root of its scene graph
 * @param depStopO observable value containing the name
 *                 of the starting stop
 * @param arrStopO observable value containing the name
 *                 of the arrival stop
 * @param dateO    observable value containing the date of travel
 * @param timeO    observable value containing the time of travel
 */
public record QueryUI(Node rootNode,
                      ObservableValue<String> depStopO,
                      ObservableValue<String> arrStopO,
                      ObservableValue<LocalDate> dateO,
                      ObservableValue<LocalTime> timeO) {

    private static final DateTimeFormatter timeFormatter0 =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter timeFormatter1 =
            DateTimeFormatter.ofPattern("H:mm");
    private static final LocalTimeStringConverter localTimeStringConverter =
            new LocalTimeStringConverter(timeFormatter0, timeFormatter1);
    private static final TextFormatter<LocalTime> textFormatter =
            new TextFormatter<>(localTimeStringConverter);

    /**
     * Creates the scene graph of the query interface.
     *
     * @param stopIndex the stop index used to provide
     *                  autocomplete suggestions for stop names
     * @return a QueryUI instance
     */
    public static QueryUI create(StopIndex stopIndex) {
        Label labelDate = new Label("Date\u202f:");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setId("date");

        Label labelHour = new Label("Heure\u202f:");
        TextField textFieldHour = new TextField();
        textFieldHour.setId("time");

        textFieldHour.setTextFormatter(textFormatter);
        textFormatter.setValue(LocalTime.now());

        HBox hBoxDown = new HBox(labelDate, datePicker,
                labelHour, textFieldHour);

        Label labelDeparture = new Label("Départ\u202f:");
        StopField departureStopField = StopField.create(stopIndex);
        TextField textFieldDeparture = departureStopField.textField();
        textFieldDeparture.setId("depStop");
        textFieldDeparture.setPromptText("Nom de l'arrêt de départ");


        Label labelArrival = new Label("Arrivée\u202f:");
        StopField arrivalStopField = StopField.create(stopIndex);
        TextField textFieldArrival = arrivalStopField.textField();
        textFieldArrival.setPromptText("Nom de l'arrêt d'arrivée");

        Button button = new Button("⇄");
        button.setOnAction(e -> {
            String aux = departureStopField.textField().getText();
            departureStopField.setTo(arrivalStopField.textField()
                    .getText());
            arrivalStopField.setTo(aux);
        });


        HBox hBoxUp = new HBox(labelDeparture, textFieldDeparture,
                button, labelArrival, textFieldArrival);

        VBox root = new VBox(hBoxUp, hBoxDown);
        root.getStylesheets().add("query.css");

        return new QueryUI(
                root,
                departureStopField.stopO(),
                arrivalStopField.stopO(),
                datePicker.valueProperty(),
                textFormatter.valueProperty()
        );
    }


}
