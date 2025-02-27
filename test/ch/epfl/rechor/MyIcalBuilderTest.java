package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MyIcalBuilderTest {
    @Test
    public void testRandom() {
        IcalBuilder builder = new IcalBuilder();
        builder.begin(IcalBuilder.Component.VCALENDAR).
                add(IcalBuilder.Name.PRODID, "-//MonApplication//FR").
                add(IcalBuilder.Name.VERSION, "2.0").
                begin(IcalBuilder.Component.VEVENT).
                add(IcalBuilder.Name.UID, "123456").
                add(IcalBuilder.Name.DTSTAMP, LocalDateTime.of(2025, 3, 15, 10, 30)).
                add(IcalBuilder.Name.DTSTART, LocalDateTime.of(2025, 3, 15, 14, 0)).
                add(IcalBuilder.Name.DTEND, LocalDateTime.of(2025, 3, 15, 16, 0)).
                add(IcalBuilder.Name.SUMMARY, "Réunion").end().end();

        String expected = """
                BEGIN:VCALENDAR\r
                PRODID:-//MonApplication//FR\r
                VERSION:2.0\r
                BEGIN:VEVENT\r
                UID:123456\r
                DTSTAMP:20250315T103000\r
                DTSTART:20250315T140000\r
                DTEND:20250315T160000\r
                SUMMARY:Réunion\r
                END:VEVENT\r
                END:VCALENDAR\r
                """;
        assertEquals(expected, builder.build());
    }
    @Test
    public void testIcalBuilder_GeneratesCorrectICalendarEvent() {
        IcalBuilder builder = new IcalBuilder();

        builder.begin(IcalBuilder.Component.VCALENDAR)
                .add(IcalBuilder.Name.VERSION, "2.0")
                .add(IcalBuilder.Name.PRODID, "ReCHor")
                .begin(IcalBuilder.Component.VEVENT)
                .add(IcalBuilder.Name.UID, "bbff399f-d276-4052-8798-9c2f227353de")
                .add(IcalBuilder.Name.DTSTAMP, LocalDateTime.of(2025, 2, 16, 18, 27, 50))
                .add(IcalBuilder.Name.DTSTART, LocalDateTime.of(2025, 2, 18, 16, 13))
                .add(IcalBuilder.Name.DTEND, LocalDateTime.of(2025, 2, 18, 17, 57))
                .add(IcalBuilder.Name.SUMMARY, "Ecublens VD, EPFL → Gruyères")
                .add(IcalBuilder.Name.DESCRIPTION,
                        "16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\ntrajet à pied (3 min)\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\nchangement (5 min)\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\nchangement (3 min)\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\nchangement (3 min)\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)")
                .end()
                .end();

        String expected ="BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:bbff399f-d276-4052-8798-9c2f227353de\r\n" +
                "DTSTAMP:20250216T182750\r\n" +
                "DTSTART:20250218T161300\r\n" +
                "DTEND:20250218T175700\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\r\n" +
                " trajet à pied (3 min)\r\n" +
                " 16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\r\n" +
                " changement (5 min)\r\n" +
                " 16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n" +
                " changement (3 min)\r\n" +
                " 17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n" +
                " changement (3 min)\r\n" +
                " 17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";
        assertEquals(expected, builder.build());
    }
//    @Test
//    public void testExample()
//    {
//        IcalBuilder test=new IcalBuilder();
//        test.begin(IcalBuilder.Component.VCALENDAR).add(IcalBuilder.Name.VERSION,"2.0").add(IcalBuilder.Name.PRODID,"ReCHor").
//                begin(IcalBuilder.Component.VEVENT).add(IcalBuilder.Name.UID, "bbff399f-d276-4052-8798-9c2f227353de")
//                .add(IcalBuilder.Name.DTSTAMP, LocalDateTime.of(2025, 2, 16, 18, 7)).
//                add(IcalBuilder.Name.DTSTART, LocalDateTime.of(2025, 2, 18, 16, 13)).
//                add(IcalBuilder.Name.DTEND, LocalDateTime.of(2025, 2, 18, 17, 57,50)).add(IcalBuilder.Name.SUMMARY,"Ecublens VD, EPFL → Gruyères")
//                .add(IcalBuilder.Name.DESCRIPTION,"16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min) 16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5) changement (5 min) 16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2) changement (3 min) 17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2) changement (3 min) 17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)").
//                end().end();
//        String expected = "BEGIN:VCALENDAR\r\n" +
//                "VERSION:2.0\r\n" +
//                "PRODID:ReCHor\r\n" +
//                "BEGIN:VEVENT\r\n" +
//                "UID:bbff399f-d276-4052-8798-9c2f227353de\r\n" +
//                "DTSTAMP:20250216T182750\r\n" +
//                "DTSTART:20250218T161300\r\n" +
//                "DTEND:20250218T175700\r\n" +
//                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
//                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\n" +
//                " trajet à pied (3 min)\n" +
//                " 16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\n" +
//                " changement (5 min)\n" +
//                " 16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\n" +
//                " changement (3 min)\n" +
//                " 17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\n" +
//                " changement (3 min)\n" +
//                " 17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n" +
//                "END:VEVENT\r\n" +
//                "END:VCALENDAR\r\n";
//
//        assertEquals(expected, test.build());
//
//    }
}
