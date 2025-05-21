package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.stage.Popup;

import java.awt.event.MouseListener;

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
        textField.textProperty().addListener((obs, oldVal, newVal) -> {
            stopProperty.set(newVal);
            results.setAll(stopIndex.stopsMatching(newVal, 30));
            if (!results.isEmpty()) {
                listView.getSelectionModel().select(0);
                if (!popup.isShowing()) {
                    popup.show(textField, textField.localToScreen(0, textField.getHeight()).getX(),
                            textField.localToScreen(0, textField.getHeight()).getY());
                }

            } else popup.hide();

        });

        popup.getContent().add(listView);

        listView.setItems(results);
        listView.setOnMouseClicked(e->{
          if(e.getClickCount()==1) {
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
            }
            else if(e.getCode()== KeyCode.ENTER&&!listView.getSelectionModel().getSelectedItem().isEmpty())
            {
                stopProperty.set(listView.getSelectionModel().getSelectedItem());
                textField.setText(listView.getSelectionModel().getSelectedItem());
                popup.hide();
                e.consume();
            }
        });
        textField.focusedProperty().addListener((obs, oldValue, newValue) -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                textField.setText(selected);
                stopProperty.set(selected);
            } else {
                stopProperty.set("");
            }
            popup.hide();
        });
        return new StopField(textField, stopProperty);
    }

    public void setTo(String name) {
        textField.setText(name);
    }
}