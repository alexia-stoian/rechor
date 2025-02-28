/**
 * Represents an event builder in iCalendar format
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public final class IcalBuilder {
    private static final int MAX_LENGTH = 75;
    private static final String CRLF = "\r\n";
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    private final ArrayList<Component> components = new ArrayList<>();
    private final StringBuilder events = new StringBuilder();

    /**
     * Returns the correctly formated StringBuilder adding new lines where needed
     *
     * @return the StringBuilder that contains new lines
     */
    private StringBuilder formatLine(StringBuilder line) {
        StringBuilder formatedLine = new StringBuilder();
        String givenText = line.toString();
        while (givenText.length() > MAX_LENGTH) {
            formatedLine.append(givenText, 0, MAX_LENGTH);
            formatedLine.append(CRLF);
            givenText = givenText.subSequence(MAX_LENGTH, givenText.length()).toString();
        }
        formatedLine.append(givenText).append(CRLF);
        return formatedLine;
    }

    /**
     * Returns the correctly formated StringBuilder adding new lines where needed, and a space before every new line, specific to the description
     *
     * @return the StringBuilder that contains new lines
     */
    private StringBuilder formatLineDescription(StringBuilder lines) {
        StringBuilder formatedText = new StringBuilder();
        String[] givenText = lines.toString().split("\n");

        for (String line : givenText) {
            if (line.length() < MAX_LENGTH) {
                formatedText.append(line).append(CRLF).append(" ");
            } else {
                int start = 0;
                while (start < line.length()) {
                    int end = start + MAX_LENGTH < line.length() ? start + MAX_LENGTH : line.length();
                    formatedText.append(line, start, end).append(CRLF).append(" ");
                    start = end;
                }
            }
        }
        return new StringBuilder(formatedText.substring(0, formatedText.length() - 1));
    }

    /**
     * Returns the adding to the event being constructed a line with the given name and value, in the iCalendar format.
     *
     * @return the adding to the event being constructed a line with the given name and value, in the iCalendar format
     */
    public IcalBuilder add(Name name, String value) {
        StringBuilder current = new StringBuilder();
        current.append(name).append(":").append(value);
       events.append(formatLineDescription(current));
        return this;
    }

    /**
     * Returns the adding to the event being constructed a line whose name is the given one and whose value is the textual representation of the given date/time.
     *
     * @return the adding to the event being constructed a line whose name is the given one and whose value is the textual representation of the given date/time.
     */
    public IcalBuilder add(Name name, LocalDateTime dateTime) {
        StringBuilder current = new StringBuilder();
        current.append(name).append(":").append(dateTime.format(dateTimeFormatter));
        events.append(formatLineDescription(current));
        return this;
    }

    /**
     * Returns the start of a component by adding a line whose name is BEGIN and whose value is the name of the given component.
     *
     * @return the start of a component by adding a line whose name is BEGIN and whose value is the name of the given component
     */
    public IcalBuilder begin(Component component) {
        StringBuilder current = new StringBuilder();
        components.add(component);
        current.append("BEGIN:").append(component);
        events.append(formatLineDescription(current));
        return this;

    }

    /**
     * Returns the end of the last component that was previously started by begin but not yet completed by a previous end call.
     *
     * @return the end of the last component that was previously started by begin but not yet completed by a previous end call
     * @throws IllegalArgumentException if there is none
     */
    public IcalBuilder end() {

        if (components.isEmpty()) {
            throw new IllegalArgumentException();
        } else {
            StringBuilder current = new StringBuilder();
            current.append("END:").append(components.getLast().name());
            events.append(formatLineDescription(current));
            components.removeLast();
        }
        return this;
    }

    /**
     * Returns the iCalendar format string representing the event being constructed.
     *
     * @return the iCalendar format string representing the event being constructed
     * @throws IllegalArgumentException if a component that was started by a call to begin has not, at this point, been ended by a call to end
     */
    public String build() {

        if (!components.isEmpty()) {
            throw new IllegalArgumentException();
        } else {
            return events.toString();
        }
    }

    public enum Component {
        VCALENDAR, VEVENT
    }

    public enum Name {
        BEGIN, END, PRODID, VERSION, UID, DTSTAMP, DTSTART, DTEND, SUMMARY, DESCRIPTION
    }


}
