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

/**
 * Represents the combination of a text field and a window,
 * which allows choosing a public transport stop
 *
 * @param textField the text field used for user input
 * @param stopO     an observable property representing the selected stop
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public record StopField(TextField textField,
                        ObservableValue<String> stopO) {
    private static final int searchResults = 30;
    private static final int maxHeight = 240;

    /**
     * Creates a StopField component bound to a given StopIndex
     * for autocomplete. It listens for user input and keyboard/mouse
     * events to manage a popup list of suggestions.
     *
     * @param stopIndex the stop index used to retrieve
     *                  matching stop names
     * @return a StopField instance
     */
    public static StopField create(StopIndex stopIndex) {
        TextField textField = new TextField();
        SimpleStringProperty stopProperty =
                new SimpleStringProperty("");

        Popup popup = new javafx.stage.Popup();
        popup.setHideOnEscape(true);
        ListView<String> listView = new ListView<>();
        listView.setFocusTraversable(false);
        listView.setMaxHeight(maxHeight);
        textField.textProperty().addListener(
                (obs, oldVal, newVal) -> stopProperty.set(newVal));

        ObservableList<String> results = FXCollections
                .observableArrayList();
        ChangeListener<String> listenerText = (obs, oldValue, newValue) -> {
            results.setAll(stopIndex.stopsMatching(newValue, searchResults));
            if (!results.isEmpty()) {
                listView.getSelectionModel().select(0);
                popup.setAnchorX(textField.localToScreen
                        (textField.getBoundsInLocal()).getMinX());
                popup.setAnchorY(textField.localToScreen
                        (textField.getBoundsInLocal()).getMaxY());
            }
        };
        textField.textProperty().addListener(listenerText);
        popup.getContent().add(listView);
        listView.setItems(results);
        listView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 1) {
                textField.setText(listView.getSelectionModel()
                        .getSelectedItem());
                stopProperty.set(listView.getSelectionModel()
                        .getSelectedItem());
                popup.hide();
                textField.requestFocus();
            }
        });
        textField.addEventHandler(KEY_PRESSED, e -> {
            int index = listView.getSelectionModel()
                    .getSelectedIndex();
            if (e.getCode() == KeyCode.DOWN && index
                    < listView.getItems().size() - 1) {
                listView.getSelectionModel().select(++index);
                listView.scrollTo(index);
                e.consume();
            } else if (e.getCode() == KeyCode.UP && index > 1) {
                listView.getSelectionModel().select(--index);
                listView.scrollTo(index);
                e.consume();
            } else if (e.getCode() == KeyCode.ENTER &&
                    !listView.getSelectionModel().
                            getSelectedItem().isEmpty()) {
                stopProperty.set(listView.getSelectionModel()
                        .getSelectedItem());
                textField.setText(listView.getSelectionModel()
                        .getSelectedItem());
                popup.hide();
                e.consume();
            }
        });

        textField.focusedProperty().subscribe(focused -> {
            if (focused) {
                String selected = listView.getSelectionModel()
                        .getSelectedItem();

                results.setAll(stopIndex.stopsMatching
                        (stopProperty.get(), searchResults));

                popup.setAnchorX(textField.localToScreen
                        (textField.getBoundsInLocal()).getMinX());
                popup.setAnchorY(textField.localToScreen
                        (textField.getBoundsInLocal()).getMaxY());
                popup.show(textField,
                        popup.getAnchorX(),
                        popup.getAnchorY());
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
                    listView.getItems().addAll(stopIndex
                            .stopsMatching(" ", searchResults));
                    popup.setAnchorX(textField.localToScreen(
                            textField.getBoundsInLocal()).getMinX());
                    popup.setAnchorY(textField.localToScreen(
                            textField.getBoundsInLocal()).getMaxY());
                    popup.show(textField,
                            popup.getAnchorX(),
                            popup.getAnchorY());

                }
            } else {
                popup.hide();
            }

        });
        textField.sceneProperty().addListener((obs,oldS,newS)->{
            if(newS!=null)
            {
                newS.windowProperty().addListener((obs1,oldW,newW)->{
                    if(newW!=null)
                    {
                        newW.xProperty().addListener((obs2,oldX,newX)->{
                            if(popup.isShowing())
                                popup.setAnchorX(textField.localToScreen
                                        (textField.getBoundsInLocal()).getMinX());
                        });
                        newW.yProperty().addListener((obs3,oldY,newY)->{
                            if(popup.isShowing())popup.setAnchorY(textField.localToScreen
                                    (textField.getBoundsInLocal()).getMaxY());

                        });
                    }
            });
            }
        });
        return new StopField(textField, stopProperty);
    }

    /**
     * Sets the stop field text and updates the
     * observable value.
     *
     * @param name the name to set in the text field
     *             and the stop observable.
     */
    public void setTo(String name) {
        textField.setText(name);
        if (stopO instanceof StringProperty)
            ((StringProperty) stopO).setValue(name);
    }
}