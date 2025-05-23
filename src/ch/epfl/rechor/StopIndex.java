package ch.epfl.rechor;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a searchable index of stop names
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class StopIndex {
    private static final Map<Character, String> ER = Map.of('a', "aáàâä", 'e', "eéèêë", 'i', "iíìîï", 'o', "oóòôö", 'u', "uúùûü", 'c', "cç");
    private final Map<String, String> allNames;
    private final Map<String, Integer> orginalOrder;
    private final Map<String, String> realNameAlias;

    private boolean isCapitalised;

    /**
     * Constructs a StopIndex with a list of stop names and a map of alternate names.
     *
     * @param stopNames the given stop names
     * @param altNames  the given alternative names
     */
    public StopIndex(List<String> stopNames, Map<String, String> altNames) {
        // key=alias
        // value= real name
        allNames = new HashMap<>();
        orginalOrder = new HashMap<>();
        realNameAlias = new HashMap<>();
        for (int i = 0; i < stopNames.size(); i++) {
            orginalOrder.put(stopNames.get(i), i);
        }
        int index = stopNames.size();
        for (String e : stopNames) {
            realNameAlias.put(e,e);
            allNames.put(e, e);
        }
        for (Map.Entry<String, String> e : altNames.entrySet()) {
          // if(e.getValue().contains(e.getKey()))continue;

        realNameAlias.put(e.getValue(),e.getKey());
//            if (e.getKey().length() <= e.getValue().length() &&
//                    !e.getValue().startsWith(e.getKey())) {
                allNames.put(e.getKey(), e.getValue());
               // if (!orginalOrder.containsKey(e.getKey()))
            if(e.getValue().equals("Zürich Enge"))
            {
                System.out.println(e.getKey());
            }
                    orginalOrder.put(e.getKey(), index++);
//            } else if (e.getKey().length() >= e.getValue().length()) {
//
//                allNames.put(e.getKey(), e.getValue());
//            //    if (!orginalOrder.containsKey(e.getKey()))
//                    orginalOrder.put(e.getKey(), index++);
//            }
        }

    }

    /**
     * Returns the list of stop names matching the query, sorted by
     * decreasing relevance and without duplicates.
     *
     * @param query   the given string
     * @param maximum the maximum
     * @return the list of stop names matching the query, sorted by
     * decreasing relevance and without duplicates
     */
    public List<String> stopsMatching(String query, int maximum) {
        if (query == null || query.isEmpty()) return List.of();
        String[] subquery = query.strip().split(" ");
        List<Pattern> patterns = Arrays.stream(subquery).map(this::patternMatching).toList();

        Map<String, Integer> matches = new HashMap<>();

        for (Map.Entry<String, String> e : allNames.entrySet()) {
            String key = e.getKey();

            boolean keyContains = true;
            int totalScore = 0;

            for (Pattern pattern : patterns) {
                Matcher matcher = pattern.matcher(key);
                if (!matcher.find()) {
                    keyContains = false;
                    break;
                }
                int start = matcher.start();
                int end = matcher.end();
                int score = (int) Math.floor((100.0 * (end - start)) / key.length());

                if (start == 0 || (start > 0 && !Character.isLetter(key.charAt(start - 1)))) score *= 4;
                if (end == key.length() || (key.length() > end && !Character.isLetter(key.charAt(end)))) score *= 2;

                totalScore += score;
            }
            if (keyContains) {
           //      if ((matches.containsKey(allNames.get(key)) && matches.get(allNames.get(key)) < totalScore))
                if (!matches.containsKey(allNames.get(key))||-matches.get(allNames.get(key))<totalScore) {
                    matches.put(key,-totalScore);
               }
            }
        }
        return matches.entrySet().stream()
                .sorted(
                        Comparator.comparingInt((Map.Entry<String, Integer> e) -> e.getValue())
                .thenComparing(e -> orginalOrder.get(e.getKey())))
                //  .sorted(Comparator.comparing(Map.Entry<String, Integer>::getValue, Comparator::))
                //.thenComparing(e -> e.getKey().toLowerCase(Locale.ROOT)))
                .map(e-> allNames.get(e.getKey()))
                .distinct()
                .limit(maximum)
                .toList();
    }

    /**
     * Constructs a regex pattern from a query string, supporting
     * accent-insensitive and case-insensitive matching.
     *
     * @param string the given string
     * @return a regex pattern from a query string, supporting
     * accent-insensitive and case-insensitive matching.
     */
    private Pattern patternMatching(String string) {
        isCapitalised = !(string.equals(string.toLowerCase()));
        int flags = isCapitalised ? 0 : (Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE) ;
       // if (allNames.containsKey(string)) string = allNames.get(string);

        StringBuilder r = new StringBuilder();

        for (char c : string.toCharArray()) {

            if (ER.containsKey(c)) {
                r.append("[").append(Pattern.quote(ER.get(c))).append("]");
            } else {
                r.append(Pattern.quote(Character.toString(c)));
            }
        }
        return Pattern.compile(r.toString(), flags);

    }

}
