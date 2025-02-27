package ch.epfl.rechor;

import javax.print.DocFlavor;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public final class IcalBuilder {
    private static final int MAX_LENGTH = 75;
    private static final String CRLF = "\r\n";
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    private final ArrayList<Component> components = new ArrayList<>();
    private final StringBuilder events = new StringBuilder();

    private StringBuilder formatLine(StringBuilder line) {
        StringBuilder formatedLine = new StringBuilder();
        String givenText = line.toString();
        while (givenText.length() > MAX_LENGTH) {
            formatedLine.append(givenText, 0, MAX_LENGTH);
            formatedLine.append(CRLF);
            givenText= givenText.subSequence(MAX_LENGTH, givenText.length()).toString();//            line = line.replace(MAX_LENGTH,  line.length(),"");
        }
        formatedLine.append(givenText).append(CRLF);
        return formatedLine;
    }
    private StringBuilder formatLineDescription(StringBuilder lines)
    {
        StringBuilder formatedText=new StringBuilder();
        String[] givenText=lines.toString().split("\n");

        for(String line:givenText)
        {
            if(line.length()<MAX_LENGTH)
            {
                formatedText.append(line).append(CRLF).append(" ");
            }
            else
            {
                int start=0;
                while(start<line.length())
                {
                    int end= start+MAX_LENGTH<line.length() ? start+MAX_LENGTH:line.length();
                    formatedText.append(line.substring(start,end)).append(CRLF).append(" ");
                    start=end;
                }
            }
        }
        return new StringBuilder( formatedText.substring(0,formatedText.length()-1));
    }

    public IcalBuilder add(Name name, String value) {
        StringBuilder current = new StringBuilder();
        current.append(name).append(":").append(value);
       if(name== Name.DESCRIPTION) events.append(formatLineDescription(current));
       else events.append(formatLine(current));
        return this;
    }

    public IcalBuilder add(Name name, LocalDateTime dateTime) {
        StringBuilder current = new StringBuilder();
        current.append(name).append(":").append(dateTime.format(dateTimeFormatter));
        events.append(formatLine(current));
        return this;
    }

    public IcalBuilder begin(Component component) {
        StringBuilder current = new StringBuilder();
        components.add(component);
        current.append("BEGIN:").append(component);
        events.append(formatLine(current));
        return this;

    }

    public IcalBuilder end() {

        if (components.isEmpty()) {
            throw new IllegalArgumentException();
        } else {
            StringBuilder current = new StringBuilder();
            current.append("END:").append(components.getLast().name());
            events.append(formatLine(current));
            components.removeLast();
        }
        return this;
    }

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
