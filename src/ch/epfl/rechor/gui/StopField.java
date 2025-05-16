package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Popup;

import static javafx.scene.input.KeyEvent.KEY_PRESSED;


public record StopField(TextField textField, ObservableValue<String> stopO) {


    public static StopField create(StopIndex stopIndex) {
        TextField textField = new TextField();
        SimpleStringProperty stopProperty = new SimpleStringProperty("");

        Popup popup = new javafx.stage.Popup();
        popup.setHideOnEscape(true);
        ListView<String> listView = new ListView<>();
        listView.setFocusTraversable(false);
        listView.setMaxHeight(240);

        popup.getContent().add(listView);
        ObservableList<String> results = FXCollections.observableArrayList();
        listView.setItems(results);

        textField.addEventHandler(KEY_PRESSED, e -> {
            int index = listView.getSelectionModel().getSelectedIndex();
            if (e.getCode() == KeyCode.DOWN && index < listView.getItems().size() - 1) {
                listView.getSelectionModel().select(++index);
                listView.scrollTo(index);
                e.consume();
            } else if (e.getCode() == KeyCode.UP && index > 1) {
                listView.getSelectionModel().select(--index);
                listView.scrollTo(index);
                e.consume();
            }

        });
        textField.focusedProperty().addListener((observer, wasFocused, isNewFocused) -> {
            if (isNewFocused) {
                results.setAll(stopIndex.stopsMatching(textField.getText(), 100));//nu stiu ce nr trb pus aici
                listView.getSelectionModel().select(0);
                popup.show(textField, textField.getWidth(), textField.getWidth());
            } else {
                popup.hide();
                stopProperty.set(listView.getSelectionModel().getSelectedItem());
                textField.setText(listView.getSelectionModel().getSelectedItem());
            }

        });
        return new StopField(textField, stopProperty);
    }

    public void setTo(String name) {
        textField.setText(name);
    }
}
