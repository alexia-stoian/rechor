package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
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
        textField.textProperty().addListener((obs, oldVal, newVal) -> {
            stopProperty.set(newVal);
        });

        ObservableList<String> results = FXCollections.observableArrayList();
        ChangeListener<String> listenerText = (obs, oldValue, newValue) -> {

            results.setAll(stopIndex.stopsMatching(newValue, 30));
            if (!results.isEmpty()) {
                listView.getSelectionModel().select(0);
                popup.setAnchorX(textField.localToScreen(textField.getBoundsInLocal()).getMinX());
                popup.setAnchorY(textField.localToScreen(textField.getBoundsInLocal()).getMaxY());
            }
        };
        textField.textProperty().addListener(listenerText);
        popup.getContent().add(listView);
        listView.setItems(results);
        listView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 1) {
                textField.setText(listView.getSelectionModel().getSelectedItem());
                stopProperty.set(listView.getSelectionModel().getSelectedItem());
                popup.hide();
                textField.requestFocus();
            }
        });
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
            } else if (e.getCode() == KeyCode.ENTER && !listView.getSelectionModel().getSelectedItem().isEmpty()) {
                stopProperty.set(listView.getSelectionModel().getSelectedItem());
                textField.setText(listView.getSelectionModel().getSelectedItem());
                popup.hide();
                e.consume();
            }
        });
        textField.focusedProperty().subscribe(focused -> {
            if (focused) {
                String selected = listView.getSelectionModel().getSelectedItem();

                results.setAll(stopIndex.stopsMatching(stopProperty.get(), 30));

                popup.setAnchorX(textField.localToScreen(textField.getBoundsInLocal()).getMinX());
                popup.setAnchorY(textField.localToScreen(textField.getBoundsInLocal()).getMaxY());
                popup.show(textField, popup.getAnchorX(), popup.getAnchorY());

                if (selected != null) {
                    textField.setText(selected);
                    stopProperty.set(selected);
                } else {
                    stopProperty.set("");
                    textField.setText("");
                }
                if (!results.isEmpty()) {
                    listView.getSelectionModel().select(0);
                } else {
                    listView.getItems().addAll(stopIndex.stopsMatching(" ", 30));
                    popup.setAnchorX(textField.localToScreen(textField.getBoundsInLocal()).getMinX());
                    popup.setAnchorY(textField.localToScreen(textField.getBoundsInLocal()).getMaxY());
                    popup.show(textField, popup.getAnchorX(), popup.getAnchorY());

                }
            } else {
                popup.hide();
            }
        });
        return new StopField(textField, stopProperty);
    }
    public void setTo(String name) {
        textField.setText(name);
        if (stopO instanceof StringProperty)
            ((StringProperty) stopO).setValue(name);
    }
}