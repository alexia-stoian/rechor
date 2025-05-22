package ch.epfl.rechor;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Represents a document of type JSON (a relatively simple
 * textual format for representing data organized in a hierarchy)
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public sealed interface Json {
    /**
     * Represents a JSON array, whose elements are Json-like values
     *
     * @param jArray the given array with JSON elements
     */
    record JArray(List<Json> jArray) implements Json {
        /**
         * The redefinition of the toString method to a JSON-type array.
         *
         * @return specific the representation of the JSON array
         */
        @Override
        public String toString() {
            StringBuilder builder = new StringBuilder();
            builder.append("[");
            for (int j = 0; j < jArray.size(); j++) {
                builder.append(jArray.get(j));
                if (j < jArray.size() - 1) {
                    builder.append(",");
                }
            }
            builder.append("]");
            return builder.toString();
        }
    }

    /**
     * Represents a JSON object, an associative table (map) that associates
     * Json-like values with Java strings (of type String)
     *
     * @param jObject the given associative table (map) with the JSON values
     */
    record JObject(Map<JString, Json> jObject) implements Json {
        /**
         * The redefinition of the toString method to a JSON-type object.
         *
         * @return the specific representation of the JSON object
         */
        @Override
        public String toString() {
            StringBuilder builder = new StringBuilder();
            builder.append("{");
            Iterator<Map.Entry<JString, Json>> it =
                    jObject.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<JString, Json> current = it.next();
                builder.append(current.getKey()).append(": ")
                        .append(current.getValue());
                if (it.hasNext()) {
                    builder.append(",");
                }
            }
            builder.append("}");
            return builder.toString();
        }
    }

    /**
     * Represents a JSON string
     *
     * @param jString
     */
    record JString(String jString) implements Json {
        /**
         * The redefinition of the toString method to a JSON-type string.
         *
         * @return the specific representation of the JSON string
         */
        @Override
        public String toString() {
            return "\"" + jString + "\"";
        }
    }

    /**
     * Represents a JSON number
     *
     * @param jNumber the given number
     */
    record JNumber(double jNumber) implements Json {
        /**
         * The redefinition of the toString method to a JSON-type number.
         *
         * @return the specific representation of the JSON number
         */
        @Override
        public String toString() {
            return Double.toString(jNumber);
        }
    }
}
