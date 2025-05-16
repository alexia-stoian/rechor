module ReCHor {
    requires javafx.controls;
    requires java.desktop;
    requires java.net.http;
    requires java.xml.crypto;
    requires java.management;

    exports ch.epfl.rechor;
    exports ch.epfl.rechor.gui;
    exports ch.epfl.rechor.timetable;
    exports ch.epfl.rechor.journey;
    exports ch.epfl.rechor.timetable.mapped;
    exports ch.epfl.gui_debug;
}