package com.lomovtsev.detime.format;

import com.lomovtsev.detime.DayOfDecade;
import com.lomovtsev.detime.DecimalTime;
import com.lomovtsev.detime.RepublicanDate;
import com.lomovtsev.detime.RepublicanDateTime;
import com.lomovtsev.detime.RepublicanMonth;
import com.lomovtsev.detime.names.monthday.RepublicanDay;

import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.format.DateTimeParseException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Formatter and parser for French Republican dates and decimal times.
 * <p>
 * Patterns use letters similar to {@link java.time.format.DateTimeFormatter}:
 * <ul>
 *     <li>{@code u}/{@code y} — Republican year (minimum width is the letter count)</li>
 *     <li>{@code M} — month: {@code M}/{@code MM} numeric, {@code MMM} short name,
 *         {@code MMMM} full French name</li>
 *     <li>{@code d}/{@code dd} — day of month</li>
 *     <li>{@code D}-{@code DDD} — day of year</li>
 *     <li>{@code E} — day of décade ({@code Primidi}..{@code Décadi})</li>
 *     <li>{@code N} — rural-calendar day name</li>
 *     <li>{@code H}/{@code HH} — decimal hour (0..9)</li>
 *     <li>{@code m}/{@code mm} — decimal minute (0..99)</li>
 *     <li>{@code s}/{@code ss} — decimal second (0..99)</li>
 *     <li>{@code S}-{@code SSSSSSSSS} — fixed-width fractional decimal second digits</li>
 *     <li>{@code f} — variable-width fractional decimal second digits, with trailing zeros trimmed</li>
 * </ul>
 * Literal text can be quoted with single quotes, {@code ''} is a literal quote,
 * and square brackets denote an optional section (used for optional fractions).
 * All letters other than the pattern letters above must be quoted.
 */
public final class RepublicanDateTimeFormatter {

    /**
     * ISO-style date: {@code uuuu-MM-dd}, for example {@code 0235-04-08}.
     */
    public static final RepublicanDateTimeFormatter ISO_DATE = ofPattern("uuuu-MM-dd");

    /**
     * Decimal time with optional fractional part: {@code HH:mm:ss[.f]},
     * for example {@code 05:76:78} or {@code 05:76:78.5}.
     */
    public static final RepublicanDateTimeFormatter ISO_TIME = ofPattern("HH:mm:ss[.f]");

    /**
     * ISO-style date-time: {@code uuuu-MM-dd'T'HH:mm:ss[.f]}.
     */
    public static final RepublicanDateTimeFormatter ISO_DATE_TIME =
            ofPattern("uuuu-MM-dd'T'HH:mm:ss[.f]");

    /**
     * French-style date: {@code d MMMM u}, for example {@code 8 Nivôse 235}.
     */
    public static final RepublicanDateTimeFormatter FRENCH_DATE = ofPattern("d MMMM u");

    /**
     * French-style date and decimal time: {@code d MMMM u HH:mm:ss[.f]},
     * for example {@code 8 Nivôse 235 05:00:00}.
     */
    public static final RepublicanDateTimeFormatter FRENCH_DATE_TIME =
            ofPattern("d MMMM u HH:mm:ss[.f]");

    /**
     * French rural-calendar date: {@code N, d MMMM u},
     * for example {@code Raisin, 1 Vendémiaire 235}.
     */
    public static final RepublicanDateTimeFormatter FRENCH_RURAL_DATE =
            ofPattern("N, d MMMM u");

    private static final String PATTERN_LETTERS = "uyMdDENHmsSf";

    private final String pattern;
    private final List<Node> root;

    private RepublicanDateTimeFormatter(String pattern, List<Node> root) {
        this.pattern = pattern;
        this.root = root;
    }

    public static RepublicanDateTimeFormatter ofPattern(String pattern) {
        Objects.requireNonNull(pattern, "pattern");
        return new RepublicanDateTimeFormatter(pattern, compilePattern(pattern));
    }

    public String getPattern() {
        return pattern;
    }

    @Override
    public String toString() {
        return pattern;
    }

    // ------------------------------------------------------------------ formatting

    public String format(RepublicanDate date) {
        Objects.requireNonNull(date, "date");
        return formatInternal(date, null);
    }

    public String format(DecimalTime time) {
        Objects.requireNonNull(time, "time");
        return formatInternal(null, time);
    }

    public String format(RepublicanDateTime dateTime) {
        Objects.requireNonNull(dateTime, "dateTime");
        return formatInternal(dateTime.getDate(), dateTime.getTime());
    }

    private String formatInternal(RepublicanDate date, DecimalTime time) {
        StringBuilder out = new StringBuilder(pattern.length() + 16);
        appendNodes(root, date, time, out);
        return out.toString();
    }

    private static void appendNodes(List<Node> nodes, RepublicanDate date, DecimalTime time,
                                    StringBuilder out) {
        for (Node node : nodes) {
            if (node.type == Node.LITERAL) {
                out.append(node.literal);
            } else if (node.type == Node.OPTIONAL) {
                if (!shouldSkipOptional(node.children, date, time)) {
                    appendNodes(node.children, date, time, out);
                }
            } else {
                appendField(node, date, time, out);
            }
        }
    }

    private static boolean shouldSkipOptional(List<Node> nodes, RepublicanDate date, DecimalTime time) {
        boolean hasFraction = false;
        boolean hasNonFractionField = false;
        for (Node node : nodes) {
            if (node.type == Node.OPTIONAL) {
                // Check nested content conservatively.
                return false;
            }
            if (node.type != Node.FIELD) {
                continue;
            }
            if (isDateField(node.letter) && date == null) {
                return true;
            }
            if (isTimeField(node.letter) && time == null) {
                return true;
            }
            if (node.letter == 'S' || node.letter == 'f') {
                hasFraction = true;
            } else {
                hasNonFractionField = true;
            }
        }
        return hasFraction && !hasNonFractionField && time != null
                && decimalFractionNanos(time) == 0;
    }

    private static void appendField(Node node, RepublicanDate date, DecimalTime time,
                                    StringBuilder out) {
        char letter = node.letter;
        int count = node.count;
        switch (letter) {
            case 'u':
            case 'y':
                requireDate(date);
                appendPadded(out, date.getYear(), count <= 1 ? 0 : count);
                break;
            case 'M':
                requireDate(date);
                if (count == 1) {
                    out.append(date.getMonthValue());
                } else if (count == 2) {
                    appendPadded(out, date.getMonthValue(), 2);
                } else if (count == 3) {
                    out.append(date.getMonth().getShortName());
                } else {
                    out.append(date.getMonth().getDisplayName());
                }
                break;
            case 'd':
                requireDate(date);
                appendPadded(out, date.getDayOfMonth(), count <= 1 ? 0 : count);
                break;
            case 'D':
                requireDate(date);
                appendPadded(out, date.getDayOfYear(), count <= 1 ? 0 : count);
                break;
            case 'E':
                requireDate(date);
                out.append(date.getDayOfDecade().getDisplayName());
                break;
            case 'N':
                requireDate(date);
                out.append(date.getDayName());
                break;
            case 'H':
                requireTime(time);
                appendPadded(out, time.getHour(), count <= 1 ? 0 : count);
                break;
            case 'm':
                requireTime(time);
                appendPadded(out, time.getMinute(), count <= 1 ? 0 : count);
                break;
            case 's':
                requireTime(time);
                appendPadded(out, time.getSecond(), count <= 1 ? 0 : count);
                break;
            case 'S': {
                requireTime(time);
                String fraction = fractionDigits(time);
                out.append(fraction, 0, count);
                break;
            }
            case 'f': {
                requireTime(time);
                String fraction = fractionDigits(time);
                int end = fraction.length();
                while (end > 0 && fraction.charAt(end - 1) == '0') {
                    end--;
                }
                if (end == 0) {
                    out.append('0');
                } else {
                    out.append(fraction, 0, end);
                }
                break;
            }
            default:
                throw new AssertionError("Unhandled field: " + letter);
        }
    }

    private static void requireDate(RepublicanDate date) {
        if (date == null) {
            throw new DateTimeException("Pattern requires a date field");
        }
    }

    private static void requireTime(DecimalTime time) {
        if (time == null) {
            throw new DateTimeException("Pattern requires a time field");
        }
    }

    private static String fractionDigits(DecimalTime time) {
        long decimalNanos = decimalFractionNanos(time);
        StringBuilder result = new StringBuilder(9);
        appendPadded(result, decimalNanos, 9);
        return result.toString();
    }

    private static long decimalFractionNanos(DecimalTime time) {
        return (long) time.getNanoOfSecond() * 1000L / 864L;
    }

    private static void appendPadded(StringBuilder out, long value, int width) {
        String text = Long.toString(value);
        for (int i = text.length(); i < width; i++) {
            out.append('0');
        }
        out.append(text);
    }

    // ------------------------------------------------------------------ parsing

    public RepublicanDate parseDate(CharSequence text) {
        String input = requireText(text);
        ParseState state = parseRaw(input);
        return resolveDate(state.context, input, state.pos);
    }

    public DecimalTime parseTime(CharSequence text) {
        String input = requireText(text);
        ParseState state = parseRaw(input);
        return resolveTime(state.context, input, state.pos);
    }

    public RepublicanDateTime parseDateTime(CharSequence text) {
        String input = requireText(text);
        ParseState state = parseRaw(input);
        RepublicanDate date = resolveDate(state.context, input, state.pos);
        DecimalTime time = resolveTime(state.context, input, state.pos);
        return RepublicanDateTime.of(date, time);
    }

    private static String requireText(CharSequence text) {
        Objects.requireNonNull(text, "text");
        return text.toString();
    }

    private ParseState parseRaw(String input) {
        ParseState state = new ParseState(input);
        try {
            parseNodes(root, state);
            if (state.pos != input.length()) {
                throw new ParseFailure(state.pos, "Unparsed text at index " + state.pos);
            }
        } catch (ParseFailure failure) {
            throw new DateTimeParseException(failure.getMessage(), input, failure.index);
        }
        return state;
    }

    private static void parseNodes(List<Node> nodes, ParseState state) {
        for (Node node : nodes) {
            if (node.type == Node.LITERAL) {
                if (!state.text.startsWith(node.literal, state.pos)) {
                    throw new ParseFailure(state.pos,
                            "Expected \"" + node.literal + "\" at index " + state.pos);
                }
                state.pos += node.literal.length();
            } else if (node.type == Node.OPTIONAL) {
                int savedPos = state.pos;
                ParseContext saved = state.context.copy();
                try {
                    parseNodes(node.children, state);
                } catch (ParseFailure ignored) {
                    state.pos = savedPos;
                    state.context.restore(saved);
                }
            } else {
                parseField(node, state);
            }
        }
    }

    private static void parseField(Node node, ParseState state) {
        char letter = node.letter;
        int count = node.count;
        ParseContext context = state.context;
        switch (letter) {
            case 'u':
            case 'y': {
                long value = readNumber(state, 1, Math.max(10, count));
                if (value > Integer.MAX_VALUE) {
                    throw new ParseFailure(state.pos, "Year out of range");
                }
                context.year = (int) value;
                break;
            }
            case 'M':
                if (count <= 2) {
                    int value = (int) readNumber(state, count >= 2 ? 2 : 1, 2);
                    context.month = value;
                } else {
                    NameTable<RepublicanMonth> table = count == 3
                            ? Names.MONTH_SHORT
                            : Names.MONTH_FULL;
                    context.month = readName(state, table, "month").getNumber();
                }
                break;
            case 'd': {
                long value = readNumber(state, count >= 2 ? count : 1,
                        Math.max(2, count));
                context.dayOfMonth = (int) value;
                break;
            }
            case 'D': {
                long value = readNumber(state, count >= 2 ? count : 1,
                        Math.max(3, count));
                context.dayOfYear = (int) value;
                break;
            }
            case 'E': {
                DayOfDecade day = readName(state, Names.DAY_OF_DECADE, "day of decade");
                context.dayOfDecade = day.getNumber();
                break;
            }
            case 'N': {
                context.ruralDayOfYear = readName(state, Names.RURAL, "day name");
                break;
            }
            case 'H': {
                long value = readNumber(state, count >= 2 ? count : 1, Math.max(2, count));
                context.hour = (int) value;
                break;
            }
            case 'm': {
                long value = readNumber(state, count >= 2 ? count : 1, Math.max(2, count));
                context.minute = (int) value;
                break;
            }
            case 's': {
                long value = readNumber(state, count >= 2 ? count : 1, Math.max(2, count));
                context.second = (int) value;
                break;
            }
            case 'S': {
                String digits = readDigits(state, count, count);
                long decimalNanos = Long.parseLong(padFraction(digits));
                context.fractionNanos = decimalNanosToNanos(decimalNanos);
                context.hasFraction = true;
                break;
            }
            case 'f': {
                String digits = readDigits(state, 1, 9);
                long decimalNanos = Long.parseLong(padFraction(digits));
                context.fractionNanos = decimalNanosToNanos(decimalNanos);
                context.hasFraction = true;
                break;
            }
            default:
                throw new AssertionError("Unhandled field: " + letter);
        }
    }

    private static long decimalNanosToNanos(long decimalNanos) {
        return (decimalNanos * 864L + 500L) / 1000L;
    }

    private static String padFraction(String digits) {
        StringBuilder result = new StringBuilder(9);
        result.append(digits);
        for (int i = digits.length(); i < 9; i++) {
            result.append('0');
        }
        return result.toString();
    }

    private static long readNumber(ParseState state, int minDigits, int maxDigits) {
        String digits = readDigits(state, minDigits, maxDigits);
        return Long.parseLong(digits);
    }

    private static String readDigits(ParseState state, int minDigits, int maxDigits) {
        String text = state.text;
        int start = state.pos;
        int end = start;
        while (end < text.length() && end - start < maxDigits) {
            char c = text.charAt(end);
            if (c < '0' || c > '9') {
                break;
            }
            end++;
        }
        int length = end - start;
        if (length < minDigits) {
            throw new ParseFailure(start, "Expected at least " + minDigits + " digit(s) at index " + start);
        }
        state.pos = end;
        return text.substring(start, end);
    }

    private static <T> T readName(ParseState state, NameTable<T> table, String description) {
        NameTable.Match<T> match = table.match(state.text, state.pos);
        if (match == null) {
            throw new ParseFailure(state.pos, "Invalid " + description + " at index " + state.pos);
        }
        state.pos += match.consumed;
        return match.value;
    }

    private static RepublicanDate resolveDate(ParseContext context, String text, int errorIndex) {
        if (context.year == null) {
            throw new DateTimeParseException("Unable to obtain date: year is missing", text, errorIndex);
        }
        try {
            RepublicanDate date;
            if (context.dayOfYear != null) {
                date = RepublicanDate.ofYearDay(context.year, context.dayOfYear);
            } else if (context.ruralDayOfYear != null) {
                date = RepublicanDate.ofYearDay(context.year, context.ruralDayOfYear);
            } else if (context.month != null && context.dayOfMonth != null) {
                date = RepublicanDate.of(context.year, context.month, context.dayOfMonth);
            } else if (context.month != null && context.dayOfDecade != null) {
                throw new DateTimeParseException(
                        "Unable to obtain date: day-of-month is missing", text, errorIndex);
            } else {
                throw new DateTimeParseException(
                        "Unable to obtain date: insufficient fields", text, errorIndex);
            }
            if (context.month != null && date.getMonthValue() != context.month) {
                throw new DateTimeParseException("Conflicting month fields", text, errorIndex);
            }
            if (context.dayOfMonth != null && date.getDayOfMonth() != context.dayOfMonth) {
                throw new DateTimeParseException("Conflicting day-of-month fields", text, errorIndex);
            }
            if (context.dayOfYear != null && date.getDayOfYear() != context.dayOfYear) {
                throw new DateTimeParseException("Conflicting day-of-year fields", text, errorIndex);
            }
            if (context.ruralDayOfYear != null && date.getDayOfYear() != context.ruralDayOfYear) {
                throw new DateTimeParseException("Conflicting day-name fields", text, errorIndex);
            }
            if (context.dayOfDecade != null) {
                if (date.isComplementaryDay()) {
                    throw new DateTimeParseException(
                            "Complementary days have no day of decade", text, errorIndex);
                }
                if (date.getDayOfDecade().getNumber() != context.dayOfDecade) {
                    throw new DateTimeParseException("Conflicting day-of-decade fields", text, errorIndex);
                }
            }
            return date;
        } catch (DateTimeException ex) {
            if (ex instanceof DateTimeParseException) {
                throw ex;
            }
            throw new DateTimeParseException("Invalid date: " + ex.getMessage(), text, errorIndex);
        }
    }

    private static DecimalTime resolveTime(ParseContext context, String text, int errorIndex) {
        if (context.hour == null) {
            throw new DateTimeParseException("Unable to obtain time: hour is missing", text, errorIndex);
        }
        int minute = context.minute == null ? 0 : context.minute;
        int second = context.second == null ? 0 : context.second;
        try {
            DecimalTime time = DecimalTime.of(context.hour, minute, second);
            if (context.hasFraction) {
                time = time.plusNanos(context.fractionNanos);
            }
            return time;
        } catch (DateTimeException ex) {
            throw new DateTimeParseException("Invalid time: " + ex.getMessage(), text, errorIndex);
        }
    }

    private static boolean isDateField(char letter) {
        return letter == 'u' || letter == 'y' || letter == 'M' || letter == 'd'
                || letter == 'D' || letter == 'E' || letter == 'N';
    }

    private static boolean isTimeField(char letter) {
        return letter == 'H' || letter == 'm' || letter == 's'
                || letter == 'S' || letter == 'f';
    }

    // ------------------------------------------------------------------ pattern compiler

    private static List<Node> compilePattern(String pattern) {
        List<Node> root = new ArrayList<>();
        Deque<List<Node>> stack = new ArrayDeque<>();
        stack.push(root);
        int i = 0;
        int length = pattern.length();
        while (i < length) {
            char c = pattern.charAt(i);
            if (c == '\'') {
                StringBuilder literal = new StringBuilder();
                i++;
                boolean closed = false;
                while (i < length) {
                    char q = pattern.charAt(i);
                    if (q == '\'') {
                        if (i + 1 < length && pattern.charAt(i + 1) == '\'') {
                            literal.append('\'');
                            i += 2;
                        } else {
                            i++;
                            closed = true;
                            break;
                        }
                    } else {
                        literal.append(q);
                        i++;
                    }
                }
                if (!closed) {
                    throw new IllegalArgumentException("Pattern ends with an unterminated quote");
                }
                if (literal.length() > 0) {
                    stack.peek().add(Node.literal(literal.toString()));
                }
            } else if (c == '[') {
                List<Node> group = new ArrayList<>();
                stack.push(group);
                i++;
            } else if (c == ']') {
                if (stack.size() == 1) {
                    throw new IllegalArgumentException("Pattern has an unmatched ']'");
                }
                List<Node> group = stack.pop();
                stack.peek().add(Node.optional(group));
                i++;
            } else if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) {
                int j = i;
                while (j < length && pattern.charAt(j) == c) {
                    j++;
                }
                int count = j - i;
                if (PATTERN_LETTERS.indexOf(c) < 0) {
                    throw new IllegalArgumentException("Unknown pattern letter: " + c);
                }
                if (c == 'S' && count > 9) {
                    throw new IllegalArgumentException("Too many 'S' pattern letters: " + count);
                }
                if (c == 'f' && count != 1) {
                    throw new IllegalArgumentException("Pattern letter 'f' must not be repeated");
                }
                stack.peek().add(Node.field(c, count));
                i = j;
            } else {
                stack.peek().add(Node.literal(String.valueOf(c)));
                i++;
            }
        }
        if (stack.size() != 1) {
            throw new IllegalArgumentException("Pattern has an unclosed '['");
        }
        return root;
    }

    // ------------------------------------------------------------------ internal model

    private static final class Node {
        static final int LITERAL = 0;
        static final int FIELD = 1;
        static final int OPTIONAL = 2;

        final int type;
        final char letter;
        final int count;
        final String literal;
        final List<Node> children;

        private Node(int type, char letter, int count, String literal, List<Node> children) {
            this.type = type;
            this.letter = letter;
            this.count = count;
            this.literal = literal;
            this.children = children;
        }

        static Node literal(String text) {
            return new Node(LITERAL, '\0', 0, text, null);
        }

        static Node field(char letter, int count) {
            return new Node(FIELD, letter, count, null, null);
        }

        static Node optional(List<Node> children) {
            return new Node(OPTIONAL, '\0', 0, null, children);
        }
    }

    private static final class ParseState {
        final String text;
        final ParseContext context = new ParseContext();
        int pos;

        ParseState(String text) {
            this.text = text;
        }
    }

    private static final class ParseContext {
        Integer year;
        Integer month;
        Integer dayOfMonth;
        Integer dayOfYear;
        Integer hour;
        Integer minute;
        Integer second;
        Integer dayOfDecade;
        Integer ruralDayOfYear;
        long fractionNanos;
        boolean hasFraction;

        ParseContext copy() {
            ParseContext copy = new ParseContext();
            copy.restore(this);
            return copy;
        }

        void restore(ParseContext source) {
            year = source.year;
            month = source.month;
            dayOfMonth = source.dayOfMonth;
            dayOfYear = source.dayOfYear;
            hour = source.hour;
            minute = source.minute;
            second = source.second;
            dayOfDecade = source.dayOfDecade;
            ruralDayOfYear = source.ruralDayOfYear;
            fractionNanos = source.fractionNanos;
            hasFraction = source.hasFraction;
        }
    }

    private static final class ParseFailure extends RuntimeException {
        final int index;

        ParseFailure(int index, String message) {
            super(message, null, false, false);
            this.index = index;
        }
    }

    // ------------------------------------------------------------------ name tables

    private static final class NameTable<T> {
        static final class Entry<T> {
            final String normalizedName;
            final T value;

            Entry(String normalizedName, T value) {
                this.normalizedName = normalizedName;
                this.value = value;
            }
        }

        static final class Match<T> {
            final T value;
            final int consumed;

            Match(T value, int consumed) {
                this.value = value;
                this.consumed = consumed;
            }
        }

        private final List<Entry<T>> entries = new ArrayList<>();

        void add(String name, T value) {
            if (name == null || name.isEmpty()) {
                return;
            }
            entries.add(new Entry<>(normalize(name), value));
        }

        Match<T> match(String text, int pos) {
            int bestLength = 0;
            T bestValue = null;
            for (Entry<T> entry : entries) {
                int length = entry.normalizedName.length();
                if (length <= bestLength || pos + length > text.length()) {
                    continue;
                }
                boolean matches = true;
                for (int i = 0; i < length; i++) {
                    if (normalizeChar(text.charAt(pos + i)) != entry.normalizedName.charAt(i)) {
                        matches = false;
                        break;
                    }
                }
                if (matches) {
                    bestLength = length;
                    bestValue = entry.value;
                }
            }
            return bestConsumed(bestLength, bestValue);
        }

        private static <T> Match<T> bestConsumed(int length, T value) {
            return length == 0 ? null : new Match<>(value, length);
        }
    }

    private static String normalize(String text) {
        char[] result = new char[text.length()];
        for (int i = 0; i < text.length(); i++) {
            result[i] = normalizeChar(text.charAt(i));
        }
        return new String(result);
    }

    private static char normalizeChar(char c) {
        if (c == '_' || c == '-' || c == ' ' || c == '\u00A0'
                || c == '\u2010' || c == '\u2011') {
            return ' ';
        }
        if (c == '\u2019') {
            return '\'';
        }
        String decomposed = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD);
        for (int i = 0; i < decomposed.length(); i++) {
            char d = decomposed.charAt(i);
            int type = Character.getType(d);
            if (type != Character.NON_SPACING_MARK && type != Character.COMBINING_SPACING_MARK) {
                return Character.toLowerCase(d);
            }
        }
        return Character.toLowerCase(c);
    }

    private static final class Names {
        static final NameTable<RepublicanMonth> MONTH_FULL = buildMonthTable(true);
        static final NameTable<RepublicanMonth> MONTH_SHORT = buildMonthTable(false);
        static final NameTable<DayOfDecade> DAY_OF_DECADE = buildDayOfDecadeTable();
        static final NameTable<Integer> RURAL = buildRuralTable();

        private static NameTable<RepublicanMonth> buildMonthTable(boolean full) {
            NameTable<RepublicanMonth> table = new NameTable<>();
            for (RepublicanMonth month : RepublicanMonth.values()) {
                if (full) {
                    table.add(month.getDisplayName(), month);
                    table.add(month.name(), month);
                } else {
                    table.add(month.getShortName(), month);
                }
            }
            return table;
        }

        private static NameTable<DayOfDecade> buildDayOfDecadeTable() {
            NameTable<DayOfDecade> table = new NameTable<>();
            for (DayOfDecade day : DayOfDecade.values()) {
                table.add(day.getDisplayName(), day);
                table.add(day.name(), day);
            }
            return table;
        }

        private static NameTable<Integer> buildRuralTable() {
            NameTable<Integer> table = new NameTable<>();
            for (RepublicanMonth month : RepublicanMonth.values()) {
                int maxDay = month.isComplementary() ? 6 : 30;
                for (int day = 1; day <= maxDay; day++) {
                    int dayOfYear = (month.getNumber() - 1) * 30 + day;
                    RepublicanDay ruralDay = month.dayOfMonth(day);
                    table.add(ruralDay.getName(), dayOfYear);
                    table.add(ruralDay.getDisplayName(), dayOfYear);
                }
            }
            return table;
        }
    }
}
