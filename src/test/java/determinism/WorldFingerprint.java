package determinism;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Writer;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Renders an object graph as canonical text so two generated worlds can be
 * compared for equality.
 *
 * <p>The walk covers every non-static, non-transient field, which is the
 * same state a save file persists. Two properties make the output
 * comparable between runs:</p>
 * <ul>
 * <li>Collections whose iteration order carries no meaning (a
 * {@code HashMap} or {@code HashSet}) are written in sorted order, so they
 * compare equal whenever their contents do. Ordered collections are written
 * in iteration order, because a different order there does change how the
 * game later behaves.</li>
 * <li>Registered entities (students, staff, rooms) are written once, each in
 * its own named section, and referenced by label everywhere else. A
 * difference therefore stays inside the section of the entity it belongs
 * to.</li>
 * </ul>
 */
public final class WorldFingerprint {

    /** One named block of the dump, with a digest of its text. */
    public record Section(String name, String hash, int lineCount) {
    }

    private static final int SIGNATURE_DEPTH = 3;
    private static final String[] SKIPPED_PACKAGES = {
            "javax.swing.", "java.awt.", "com.mxgraph.", "sun.", "view."
    };

    private final Map<Object, String> entityLabels = new IdentityHashMap<>();
    private final Map<Object, Boolean> entityQueued = new IdentityHashMap<>();
    private final Deque<Object> entityQueue = new ArrayDeque<>();
    private final Map<Object, String> firstSeenAt = new IdentityHashMap<>();
    private final Map<Class<?>, List<Field>> fieldCache = new HashMap<>();
    private final Map<Class<?>, Boolean> toStringCache = new HashMap<>();
    private final List<Section> sections = new ArrayList<>();
    private final TreeSet<String> opaqueTypes = new TreeSet<>();
    private final TreeSet<String> ambiguousOrderings = new TreeSet<>();
    private final Writer fullDump;

    private String currentSection;
    private StringBuilder current;
    private int currentLines;

    /**
     * @param fullDump receives the complete text of every section, or
     *                 {@code null} to keep only the section digests
     */
    public WorldFingerprint(Writer fullDump) {
        this.fullDump = fullDump;
    }

    /**
     * Gives an object a stable name. It is then written in a section of its
     * own and referenced by this label wherever else it appears.
     */
    public void registerEntity(Object entity, String label) {
        if (entity != null && !entityLabels.containsKey(entity)) {
            entityLabels.put(entity, label);
        }
    }

    /** Writes one root object as its own section. */
    public void addRoot(String name, Object root) throws IOException {
        beginSection(name);
        walk("", root);
        endSection();
    }

    /** Writes a section made of already-rendered lines. */
    public void addLines(String name, List<String> lines) throws IOException {
        beginSection(name);
        for (String line : lines) {
            emit(line);
        }
        endSection();
    }

    /**
     * Writes every entity reached so far, including the ones those entities
     * reach in turn, then returns all sections in the order written.
     */
    public List<Section> finish() throws IOException {
        while (!entityQueue.isEmpty()) {
            Object entity = entityQueue.poll();
            beginSection(entityLabels.get(entity));
            firstSeenAt.put(entity, currentSection);
            walkBody("", entity);
            endSection();
        }
        if (fullDump != null) {
            fullDump.flush();
        }
        return sections;
    }

    /** Types that could not be inspected and were written by name only. */
    public TreeSet<String> getOpaqueTypes() {
        return opaqueTypes;
    }

    /**
     * Unordered collections holding distinct elements that sort identically,
     * so their relative order in the dump is not guaranteed to be stable.
     */
    public TreeSet<String> getAmbiguousOrderings() {
        return ambiguousOrderings;
    }

    // ==================== Sections ====================

    private void beginSection(String name) {
        currentSection = name;
        current = new StringBuilder();
        currentLines = 0;
    }

    private void endSection() throws IOException {
        String text = current.toString();
        sections.add(new Section(currentSection, sha256(text), currentLines));
        if (fullDump != null) {
            fullDump.write("## " + currentSection + "\n");
            fullDump.write(text);
        }
        current = null;
    }

    private void emit(String line) {
        current.append(line).append('\n');
        currentLines++;
    }

    private void emit(String path, String value) {
        emit((path.isEmpty() ? "." : path) + " = " + value);
    }

    // ==================== Walking ====================

    private void walk(String path, Object value) {
        if (value == null) {
            emit(path, "null");
            return;
        }
        String leaf = leaf(value);
        if (leaf != null) {
            emit(path, leaf);
            return;
        }
        String label = entityLabels.get(value);
        if (label != null) {
            emit(path, "-> " + label);
            if (entityQueued.put(value, Boolean.TRUE) == null) {
                entityQueue.add(value);
            }
            return;
        }
        String seen = firstSeenAt.get(value);
        if (seen != null) {
            emit(path, "-> @" + seen);
            return;
        }
        firstSeenAt.put(value, currentSection + ":" + path);
        walkBody(path, value);
    }

    private void walkBody(String path, Object value) {
        Class<?> type = value.getClass();
        if (type.isArray()) {
            int length = Array.getLength(value);
            emit(path + ".length", String.valueOf(length));
            for (int i = 0; i < length; i++) {
                walk(path + "[" + i + "]", Array.get(value, i));
            }
        } else if (value instanceof Optional<?> optional) {
            walk(path + ".value", optional.orElse(null));
        } else if (value instanceof Map<?, ?> map) {
            walkMap(path, map);
        } else if (value instanceof Collection<?> collection) {
            walkCollection(path, collection);
        } else if (value instanceof org.jgrapht.Graph<?, ?> graph) {
            walkGraph(path, graph);
        } else if (isSkipped(type)) {
            emit(path, "<skipped " + type.getName() + ">");
        } else if (isPlatformType(type)) {
            if (overridesToString(type)) {
                emit(path, type.getSimpleName() + "(" + value + ")");
            } else {
                opaqueTypes.add(type.getName());
                emit(path, "<opaque " + type.getName() + ">");
            }
        } else {
            walkFields(path, value);
        }
    }

    private void walkFields(String path, Object value) {
        emit(path + ".class", value.getClass().getName());
        for (Field field : fieldsOf(value.getClass())) {
            Object fieldValue;
            try {
                fieldValue = field.get(value);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot read " + field, e);
            }
            walk(path + "." + field.getName(), fieldValue);
        }
    }

    private void walkCollection(String path, Collection<?> collection) {
        emit(path + ".size", String.valueOf(collection.size()));
        List<Object> elements = new ArrayList<>(collection);
        boolean ordered = isOrdered(collection);
        if (!ordered) {
            sortCanonically(path, elements);
        }
        String open = ordered ? "[" : "{";
        String close = ordered ? "]" : "}";
        for (int i = 0; i < elements.size(); i++) {
            walk(path + open + i + close, elements.get(i));
        }
    }

    private void walkMap(String path, Map<?, ?> map) {
        emit(path + ".size", String.valueOf(map.size()));
        List<Object> entries = new ArrayList<>(map.entrySet());
        boolean ordered = isOrdered(map);
        if (!ordered) {
            sortCanonically(path, entries);
        }
        int index = 0;
        for (Object raw : entries) {
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) raw;
            Object key = entry.getKey();
            String keyText = key == null ? "null" : leaf(key);
            if (keyText == null) {
                keyText = entityLabels.get(key);
            }
            // An ordered map's position is part of what is being compared.
            String slot = ordered ? "#" + index + ":" : "";
            if (keyText != null) {
                walk(path + "{" + slot + keyText + "}", entry.getValue());
            } else {
                walk(path + "{#" + index + "}.key", key);
                walk(path + "{#" + index + "}.value", entry.getValue());
            }
            index++;
        }
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private void walkGraph(String path, org.jgrapht.Graph graph) {
        emit(path + ".class", graph.getClass().getName());
        int index = 0;
        for (Object vertex : graph.vertexSet()) {
            walk(path + ".vertex[" + index++ + "]", vertex);
        }
        index = 0;
        for (Object edge : graph.edgeSet()) {
            emit(path + ".edge[" + index++ + "]",
                    reference(graph.getEdgeSource(edge)) + " -> "
                            + reference(graph.getEdgeTarget(edge))
                            + " w=" + graph.getEdgeWeight(edge));
        }
    }

    private String reference(Object value) {
        if (value == null) {
            return "null";
        }
        String label = entityLabels.get(value);
        if (label != null) {
            return label;
        }
        String leaf = leaf(value);
        return leaf != null ? leaf : signature(value, 1);
    }

    // ==================== Canonical ordering ====================

    private void sortCanonically(String path, List<Object> elements) {
        Map<Object, String> keys = new IdentityHashMap<>();
        for (Object element : elements) {
            keys.put(element, sortKey(element));
        }
        elements.sort((a, b) -> keys.get(a).compareTo(keys.get(b)));
        for (int i = 1; i < elements.size(); i++) {
            if (keys.get(elements.get(i)).equals(keys.get(elements.get(i - 1)))) {
                ambiguousOrderings.add(currentSection.replaceAll("\\d+", "N")
                        + ":" + path.replaceAll("\\d+", "N"));
                break;
            }
        }
    }

    private String sortKey(Object value) {
        if (value instanceof Map.Entry<?, ?> entry) {
            return sortKey(entry.getKey());
        }
        return signature(value, SIGNATURE_DEPTH);
    }

    /**
     * A structural description of a value that does not depend on object
     * identity, used only to order the elements of unordered collections.
     */
    private String signature(Object value, int depth) {
        if (value == null) {
            return "null";
        }
        String leaf = leaf(value);
        if (leaf != null) {
            return leaf;
        }
        String label = entityLabels.get(value);
        if (label != null) {
            return label;
        }
        Class<?> type = value.getClass();
        if (depth == 0 || isSkipped(type)) {
            return type.getSimpleName();
        }
        StringBuilder out = new StringBuilder(type.getSimpleName()).append('(');
        if (type.isArray()) {
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                out.append(signature(Array.get(value, i), depth - 1)).append(',');
            }
        } else if (value instanceof Map<?, ?> map) {
            List<String> parts = new ArrayList<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                parts.add(signature(entry.getKey(), depth - 1) + "="
                        + signature(entry.getValue(), depth - 1));
            }
            if (!isOrdered(map)) {
                parts.sort(null);
            }
            out.append(String.join(",", parts));
        } else if (value instanceof Collection<?> collection) {
            List<String> parts = new ArrayList<>();
            for (Object element : collection) {
                parts.add(signature(element, depth - 1));
            }
            if (!isOrdered(collection)) {
                parts.sort(null);
            }
            out.append(String.join(",", parts));
        } else if (isPlatformType(type) || value instanceof org.jgrapht.Graph) {
            if (overridesToString(type)) {
                out.append(value);
            }
        } else {
            for (Field field : fieldsOf(type)) {
                try {
                    out.append(field.getName()).append('=')
                            .append(signature(field.get(value), depth - 1)).append(',');
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Cannot read " + field, e);
                }
            }
        }
        return out.append(')').toString();
    }

    private static boolean isOrdered(Collection<?> collection) {
        return collection instanceof List
                || collection instanceof Queue
                || collection instanceof LinkedHashSet
                || collection instanceof SortedSet
                || collection instanceof EnumSet;
    }

    private static boolean isOrdered(Map<?, ?> map) {
        return map instanceof LinkedHashMap
                || map instanceof SortedMap
                || map instanceof EnumMap;
    }

    // ==================== Value rendering ====================

    /**
     * @return the text for a value that is written inline, or {@code null}
     *         when the value has structure that must be walked
     */
    private static String leaf(Object value) {
        if (value instanceof String text) {
            return "\"" + text.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r") + "\"";
        }
        if (value instanceof Number || value instanceof Boolean || value instanceof Character) {
            return value.toString();
        }
        if (value instanceof Enum<?> constant) {
            return constant.getDeclaringClass().getSimpleName() + "." + constant.name();
        }
        if (value instanceof Class<?> type) {
            return "class " + type.getName();
        }
        if (value instanceof Date date) {
            return "Date(" + date.getTime() + ")";
        }
        if (value instanceof Calendar calendar) {
            return "Calendar(" + calendar.getTimeInMillis() + "," + calendar.getTimeZone().getID() + ")";
        }
        if (value instanceof java.text.SimpleDateFormat format) {
            return "SimpleDateFormat(" + format.toPattern() + ")";
        }
        if (value instanceof java.time.temporal.TemporalAccessor
                || value instanceof java.time.temporal.TemporalAmount
                || value instanceof java.util.UUID
                || value instanceof java.util.Locale) {
            return value.getClass().getSimpleName() + "(" + value + ")";
        }
        if (value instanceof java.util.TimeZone zone) {
            return "TimeZone(" + zone.getID() + ")";
        }
        if (value instanceof java.awt.Color color) {
            return "Color(" + Integer.toHexString(color.getRGB()) + ")";
        }
        if (value instanceof Random random) {
            return "Random(" + sha256(serialize(random)).substring(0, 16) + ")";
        }
        Class<?> type = value.getClass();
        if (type.isArray() && type.getComponentType().isPrimitive()) {
            int length = Array.getLength(value);
            StringBuilder out = new StringBuilder(type.getComponentType().getName()).append('[');
            for (int i = 0; i < length; i++) {
                if (i > 0) {
                    out.append(',');
                }
                out.append(Array.get(value, i));
            }
            return out.append(']').toString();
        }
        if (type.isSynthetic() || type.getName().contains("$$Lambda")) {
            return "<lambda>";
        }
        return null;
    }

    private static boolean isSkipped(Class<?> type) {
        String name = type.getName();
        for (String prefix : SKIPPED_PACKAGES) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPlatformType(Class<?> type) {
        String name = type.getName();
        return name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jdk.");
    }

    private boolean overridesToString(Class<?> type) {
        return toStringCache.computeIfAbsent(type, t -> {
            try {
                return t.getMethod("toString").getDeclaringClass() != Object.class;
            } catch (NoSuchMethodException e) {
                return false;
            }
        });
    }

    private List<Field> fieldsOf(Class<?> type) {
        return fieldCache.computeIfAbsent(type, t -> {
            List<Class<?>> hierarchy = new ArrayList<>();
            for (Class<?> c = t; c != null && c != Object.class; c = c.getSuperclass()) {
                hierarchy.add(0, c);
            }
            List<Field> fields = new ArrayList<>();
            for (Class<?> c : hierarchy) {
                for (Field field : c.getDeclaredFields()) {
                    int modifiers = field.getModifiers();
                    if (Modifier.isStatic(modifiers) || Modifier.isTransient(modifiers)
                            || field.isSynthetic()) {
                        continue;
                    }
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            return fields;
        });
    }

    // ==================== Digests ====================

    private static byte[] serialize(Object value) {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
            out.flush();
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot serialize " + value.getClass(), e);
        }
    }

    public static String sha256(String text) {
        return sha256(text.getBytes(StandardCharsets.UTF_8));
    }

    public static String sha256(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder out = new StringBuilder();
            for (byte b : digest) {
                out.append(String.format("%02x", b));
            }
            return out.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
