package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.sql.Time;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Calendar;

public final class FormatterFr {
    private FormatterFr(){};
    public static String formatDuration(Duration duration)
    {
        if(duration.toMinutes()>=60) {
            return duration.toHours()+" h "+duration.toMinutesPart()+" min";
        }
        else {
            return duration.toMinutes()+ " min";
        }
    }
    public static String formatTime(LocalDateTime dateTime){
        if(dateTime.getMinute()>9) {
            DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                    .appendValue(ChronoField.HOUR_OF_DAY)
                    .appendLiteral("h")
                    .appendValue(ChronoField.MINUTE_OF_HOUR)
                    .toFormatter();
            return fmt.format(LocalTime.of(dateTime.getHour(),dateTime.getMinute()));

        }
        else
        {
            DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                    .appendValue(ChronoField.HOUR_OF_DAY)
                    .appendLiteral("h0")
                    .appendValue(ChronoField.MINUTE_OF_HOUR)
                    .toFormatter();
            return fmt.format(LocalTime.of(dateTime.getHour(),dateTime.getMinute()));

        }

    }
    public static String formatPlatformName(Stop stop)
    {
        StringBuilder toFormatPlatform= new StringBuilder();
        if(stop.name()!=null&&stop.platformName()!=null&&stop.name()!=""&&stop.platformName()!="")
        {
            String plt=stop.platformName();

            if(Character.isDigit(plt.charAt(0)))
            {
                toFormatPlatform.append("voie "+stop.platformName());

            }
            else {
                toFormatPlatform.append("quai "+stop.platformName());
            }
          //  toFormatPlatform.append(stop.name()+" "+stop.platformName());
        }
        else return "";
        return toFormatPlatform.toString();
    }
    public static String formatLeg(Journey.Leg.Foot footLeg){
        StringBuilder toFormatLeg= new StringBuilder();
        if(footLeg.isTransfer())
            toFormatLeg.append("changement ("+formatDuration(Duration.between(footLeg.depTime(), footLeg.arrTime())));
        else
            toFormatLeg.append("trajet à pied ("+formatDuration(Duration.between(footLeg.depTime(), footLeg.arrTime())));
      toFormatLeg.append(")");
        return toFormatLeg.toString();
    }
    public static String formatLeg(Journey.Leg.Transport leg){
        StringBuilder toFormatLeg= new StringBuilder();
        toFormatLeg.append( formatTime(leg.depTime()));//  leg.depTime().getHour()+"h"+leg.depTime().getMinute());
        toFormatLeg.append(" ");
        toFormatLeg.append(leg.depStop().name());
        if(leg.depStop().platformName()!=null)
            toFormatLeg.append(" (voie " +leg.depStop().platformName()+")");
        toFormatLeg.append( " → "+leg.arrStop().name()+" (arr. "+formatTime(leg.arrTime()));
      if(leg.arrStop().platformName()!=null)
      {
          toFormatLeg.append(" voie " +leg.arrStop().platformName());

      }
      toFormatLeg.append(")");

     //   System.out.println(toFormatLeg.toString());
        return toFormatLeg.toString();

    }

    public static String formatRouteDestination(Journey.Leg.Transport transportLeg){
        StringBuilder toFormatRoute= new StringBuilder();
toFormatRoute.append(transportLeg.route()+" Direction ");
toFormatRoute.append(transportLeg.destination());
        return toFormatRoute.toString();
    }




}
