package com.whop.api.live;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * JSON Patch (RFC 6902) for live reads: a {@code stream.patch} event's operations applied to the answer the stream
 * holds. Every operation is supported: add, remove, replace, move, copy and test.
 *
 * <p>The answer is never changed in place. The patched answer is a new tree that shares every object and array the
 * patch did not touch with the answer it came from; each object or array on a changed path is copied once per patch
 * however many operations touch it. A patch that cannot be applied (a path that does not exist, a failed {@code test},
 * an operation that is not one of the six) throws {@link PatchException} and leaves the answer as it was.
 */
final class JsonPatch {
    private static final Pattern INDEX = Pattern.compile("0|[1-9][0-9]*");

    private static final Pattern BAD_ESCAPE = Pattern.compile("~(?![01])");

    private static final int DIGITS_AN_INT_HOLDS = 9;

    private JsonPatch() {}

    /** Why a patch could not be applied. */
    static final class PatchException extends Exception {
        private static final long serialVersionUID = 1L;

        PatchException(String message) {
            super(message);
        }
    }

    /** {@code document} with {@code operations} applied in order, as a new tree; see the class's documentation. */
    static JsonNode apply(JsonNode document, JsonNode operations) throws PatchException {
        if (operations == null || !operations.isArray()) {
            throw new PatchException("A patch is an array of operations");
        }
        Draft draft = new Draft(document);
        for (int index = 0; index < operations.size(); index++) {
            try {
                draft.apply(operations.get(index));
            } catch (PatchException error) {
                throw new PatchException("Operation " + index + ": " + error.getMessage());
            }
        }
        return draft.root;
    }

    private static final class Draft {
        private JsonNode root;

        // The objects and arrays this patch copied, which later operations may change in place.
        private final Set<JsonNode> owned = Collections.newSetFromMap(new IdentityHashMap<JsonNode, Boolean>());

        Draft(JsonNode root) {
            this.root = root;
        }

        void apply(JsonNode operation) throws PatchException {
            if (!operation.isObject()) {
                throw new PatchException("An operation is an object");
            }
            JsonNode op = operation.get("op");
            List<String> target = pointer(operation.get("path"), "path");
            String name = op != null && op.isTextual() ? op.asText() : String.valueOf(op);
            switch (name) {
                case "add":
                    add(target, required(operation));
                    return;
                case "remove":
                    remove(target);
                    return;
                case "replace":
                    replace(target, required(operation));
                    return;
                case "move": {
                    List<String> source = pointer(operation.get("from"), "from");
                    boolean within = isPrefix(source, target);
                    if (within && source.size() != target.size()) {
                        throw new PatchException("A value cannot move into one of its own children");
                    }
                    if (within) {
                        get(source);
                    } else {
                        add(target, remove(source));
                    }
                    return;
                }
                case "copy":
                    add(target, get(pointer(operation.get("from"), "from")).deepCopy());
                    return;
                case "test": {
                    JsonNode actual = get(target);
                    if (!equal(actual, required(operation))) {
                        throw new PatchException(
                                "The value at " + operation.get("path").asText() + " is not the one the test expects");
                    }
                    return;
                }
                default:
                    throw new PatchException("\"" + name + "\" is not an operation");
            }
        }

        JsonNode get(List<String> tokens) throws PatchException {
            JsonNode node = root;
            for (String token : tokens) {
                if (node.isArray()) {
                    node = node.get(existingIndex(node, token));
                } else if (node.isObject() && node.has(token)) {
                    node = node.get(token);
                } else {
                    throw new PatchException(format(tokens) + " does not exist");
                }
            }
            return node;
        }

        void add(List<String> tokens, JsonNode value) throws PatchException {
            if (tokens.isEmpty()) {
                root = value;
                return;
            }
            JsonNode parent = parentOf(tokens);
            String key = tokens.get(tokens.size() - 1);
            if (parent.isArray()) {
                ((ArrayNode) parent).insert(insertionIndex(parent, key), value);
            } else {
                ((ObjectNode) parent).set(key, value);
            }
        }

        JsonNode remove(List<String> tokens) throws PatchException {
            if (tokens.isEmpty()) {
                throw new PatchException("The whole document cannot be removed");
            }
            JsonNode parent = parentOf(tokens);
            String key = tokens.get(tokens.size() - 1);
            if (parent.isArray()) {
                return ((ArrayNode) parent).remove(existingIndex(parent, key));
            }
            if (!parent.has(key)) {
                throw new PatchException(format(tokens) + " does not exist");
            }
            return ((ObjectNode) parent).remove(key);
        }

        void replace(List<String> tokens, JsonNode value) throws PatchException {
            if (tokens.isEmpty()) {
                root = value;
                return;
            }
            JsonNode parent = parentOf(tokens);
            String key = tokens.get(tokens.size() - 1);
            if (parent.isArray()) {
                ((ArrayNode) parent).set(existingIndex(parent, key), value);
            } else if (parent.has(key)) {
                ((ObjectNode) parent).set(key, value);
            } else {
                throw new PatchException(format(tokens) + " does not exist");
            }
        }

        // The container that holds the last token's value, copied along the way so it may change in place.
        private JsonNode parentOf(List<String> tokens) throws PatchException {
            root = own(root, Collections.<String>emptyList());
            JsonNode node = root;
            for (int depth = 0; depth < tokens.size() - 1; depth++) {
                String token = tokens.get(depth);
                List<String> reached = tokens.subList(0, depth + 1);
                JsonNode child;
                if (node.isArray()) {
                    int index = existingIndex(node, token);
                    child = own(node.get(index), reached);
                    ((ArrayNode) node).set(index, child);
                } else {
                    JsonNode member = node.get(token);
                    if (member == null) {
                        throw new PatchException(format(reached) + " does not exist");
                    }
                    child = own(member, reached);
                    ((ObjectNode) node).set(token, child);
                }
                node = child;
            }
            return node;
        }

        // The node as a container this patch may change: itself once copied, otherwise a copy.
        private JsonNode own(JsonNode node, List<String> tokens) throws PatchException {
            if (owned.contains(node)) {
                return node;
            }
            JsonNode copy;
            if (node.isArray()) {
                copy = JsonNodeFactory.instance.arrayNode(node.size()).addAll((ArrayNode) node);
            } else if (node.isObject()) {
                ObjectNode object = JsonNodeFactory.instance.objectNode();
                object.setAll((ObjectNode) node);
                copy = object;
            } else {
                throw new PatchException(format(tokens) + " is not an object or an array");
            }
            owned.add(copy);
            return copy;
        }
    }

    private static JsonNode required(JsonNode operation) throws PatchException {
        JsonNode value = operation.get("value");
        if (value == null) {
            throw new PatchException("The operation has no value");
        }
        return value;
    }

    // A JSON Pointer (RFC 6901) as its reference tokens: "" is the whole document.
    private static List<String> pointer(JsonNode value, String member) throws PatchException {
        if (value == null || !value.isTextual()) {
            throw new PatchException("The operation's " + member + " is not a JSON Pointer");
        }
        String text = value.asText();
        if (text.isEmpty()) {
            return Collections.emptyList();
        }
        if (!text.startsWith("/")) {
            throw new PatchException(text + " is not a JSON Pointer");
        }
        List<String> tokens = new ArrayList<>();
        for (String token : text.substring(1).split("/", -1)) {
            if (BAD_ESCAPE.matcher(token).find()) {
                throw new PatchException(text + " has an escape that is neither ~0 nor ~1");
            }
            tokens.add(token.replace("~1", "/").replace("~0", "~"));
        }
        return tokens;
    }

    private static boolean isPrefix(List<String> prefix, List<String> tokens) {
        return prefix.size() <= tokens.size() && prefix.equals(tokens.subList(0, prefix.size()));
    }

    private static String format(List<String> tokens) {
        if (tokens.isEmpty()) {
            return "\"\"";
        }
        StringBuilder formatted = new StringBuilder();
        for (String token : tokens) {
            formatted.append('/').append(token.replace("~", "~0").replace("/", "~1"));
        }
        return formatted.toString();
    }

    private static int existingIndex(JsonNode array, String token) throws PatchException {
        int index = index(token);
        if (index >= array.size()) {
            throw new PatchException("Index " + token + " is past the array's end");
        }
        return index;
    }

    private static int insertionIndex(JsonNode array, String token) throws PatchException {
        if (token.equals("-")) {
            return array.size();
        }
        int index = index(token);
        if (index > array.size()) {
            throw new PatchException("Index " + token + " is past the array's end");
        }
        return index;
    }

    // An index with more digits than an int always holds is past the end of any array.
    private static int index(String token) throws PatchException {
        if (!INDEX.matcher(token).matches()) {
            throw new PatchException("\"" + token + "\" is not an array index");
        }
        return token.length() > DIGITS_AN_INT_HOLDS ? Integer.MAX_VALUE : Integer.parseInt(token);
    }

    // Numbers are equal when their values are, as RFC 6902 compares them: 1 and 1.0 are the same number.
    private static boolean equal(JsonNode left, JsonNode right) {
        if (left.isNumber() && right.isNumber()) {
            return left.decimalValue().compareTo(right.decimalValue()) == 0;
        }
        if (left.isArray() && right.isArray()) {
            if (left.size() != right.size()) {
                return false;
            }
            for (int index = 0; index < left.size(); index++) {
                if (!equal(left.get(index), right.get(index))) {
                    return false;
                }
            }
            return true;
        }
        if (left.isObject() && right.isObject()) {
            if (left.size() != right.size()) {
                return false;
            }
            for (Map.Entry<String, JsonNode> member : left.properties()) {
                JsonNode other = right.get(member.getKey());
                if (other == null || !equal(member.getValue(), other)) {
                    return false;
                }
            }
            return true;
        }
        return left.equals(right);
    }
}
