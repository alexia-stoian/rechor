package ch.epfl.rechor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StopIndex {
    private static final Map<Character, String> ER = Map.of('a', "aáàâä", 'e', "eéèêë", 'i', "iíìîï", 'o', "oóòôö", 'u', "uúùûü", 'c', "cç");
    private final List<String> stopNames;
    private final Map<String, String> altNames;
    private final Map<String, String> allNames;
    private boolean isCapitalised;

    public StopIndex(List<String> stopNames, Map<String, String> altNames) {
        this.stopNames = List.copyOf(stopNames);
        this.altNames = Map.copyOf(altNames);
        allNames=new HashMap<>();
        for (String e : stopNames) {
            allNames.put(e, e);
        }
        for (Map.Entry<String, String> e : altNames.entrySet()) {
            allNames.put(e.getValue(), e.getKey());
        }

    }

    public List<String> stopsMatching(String query, int maximum) {
        if(query==null||query.isEmpty()) return List.of();
        String[] subquery = query.split(" ");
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
                int score = (end - start) * 100 / (key.length());

                if (start == 0) score *= 4;
                if (end == key.length()) score *= 2;
                totalScore += score;
            }
            if (keyContains) {
                matches.merge(allNames.get(key), totalScore, Math::max);
            }
        }

        return matches.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .distinct()
                .limit(maximum)
                .toList();
    }

    private Pattern patternMatching(String string) {

        int flags = isCapitalised ? 0 : Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE;
        isCapitalised = !(string.equals(string.toLowerCase()));
       if(allNames.containsKey(string)) string=allNames.get(string);

       StringBuilder r = new StringBuilder();

        for (char c : string.toCharArray()) {
            if (ER.containsKey(c)) {
                r.append("[").append(ER.get(c)).append("]");
            } else {
                r.append(Pattern.quote(Character.toString(c)));
            }
        }
        return Pattern.compile(r.toString(), flags);
    }
}
