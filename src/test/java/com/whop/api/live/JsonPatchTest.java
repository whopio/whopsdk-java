package com.whop.api.live;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.whop.api.core.ObjectMappers;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class JsonPatchTest {
    /** {@code json} with its single quotes as double quotes, so a test's JSON reads without escapes. */
    private static JsonNode json(String json) {
        try {
            return ObjectMappers.JSON_MAPPER.readTree(json.replace('\'', '"'));
        } catch (JsonProcessingException error) {
            throw new IllegalArgumentException(error);
        }
    }

    /** {@code document} patched, after checking the patch left {@code document} itself as it was. */
    private static JsonNode apply(JsonNode document, String operations) throws JsonPatch.PatchException {
        JsonNode before = document.deepCopy();
        try {
            return JsonPatch.apply(document, json(operations));
        } finally {
            assertEquals(before, document, "the patch changed the document it was applied to");
        }
    }

    // RFC 6902, Appendix A.
    static Stream<Arguments> appendixA() {
        return Stream.of(
                Arguments.of(
                        "A.1 adds an object member",
                        "{'foo':'bar'}",
                        "[{'op':'add','path':'/baz','value':'qux'}]",
                        "{'baz':'qux','foo':'bar'}"),
                Arguments.of(
                        "A.2 adds an array element",
                        "{'foo':['bar','baz']}",
                        "[{'op':'add','path':'/foo/1','value':'qux'}]",
                        "{'foo':['bar','qux','baz']}"),
                Arguments.of(
                        "A.3 removes an object member",
                        "{'baz':'qux','foo':'bar'}",
                        "[{'op':'remove','path':'/baz'}]",
                        "{'foo':'bar'}"),
                Arguments.of(
                        "A.4 removes an array element",
                        "{'foo':['bar','qux','baz']}",
                        "[{'op':'remove','path':'/foo/1'}]",
                        "{'foo':['bar','baz']}"),
                Arguments.of(
                        "A.5 replaces a value",
                        "{'baz':'qux','foo':'bar'}",
                        "[{'op':'replace','path':'/baz','value':'boo'}]",
                        "{'baz':'boo','foo':'bar'}"),
                Arguments.of(
                        "A.6 moves a value",
                        "{'foo':{'bar':'baz','waldo':'fred'},'qux':{'corge':'grault'}}",
                        "[{'op':'move','from':'/foo/waldo','path':'/qux/thud'}]",
                        "{'foo':{'bar':'baz'},'qux':{'corge':'grault','thud':'fred'}}"),
                Arguments.of(
                        "A.7 moves an array element",
                        "{'foo':['all','grass','cows','eat']}",
                        "[{'op':'move','from':'/foo/1','path':'/foo/3'}]",
                        "{'foo':['all','cows','eat','grass']}"),
                Arguments.of(
                        "A.8 passes a test",
                        "{'baz':'qux','foo':['a',2,'c']}",
                        "[{'op':'test','path':'/baz','value':'qux'},{'op':'test','path':'/foo/1','value':2}]",
                        "{'baz':'qux','foo':['a',2,'c']}"),
                Arguments.of(
                        "A.10 adds a nested member object",
                        "{'foo':'bar'}",
                        "[{'op':'add','path':'/child','value':{'grandchild':{}}}]",
                        "{'foo':'bar','child':{'grandchild':{}}}"),
                Arguments.of(
                        "A.11 ignores unrecognized members of an operation",
                        "{'foo':'bar'}",
                        "[{'op':'add','path':'/baz','value':'qux','xyz':123}]",
                        "{'foo':'bar','baz':'qux'}"),
                Arguments.of(
                        "A.14 unescapes ~01 as ~1",
                        "{'/':9,'~1':10}",
                        "[{'op':'test','path':'/~01','value':10}]",
                        "{'/':9,'~1':10}"),
                Arguments.of(
                        "A.16 appends an array value",
                        "{'foo':['bar']}",
                        "[{'op':'add','path':'/foo/-','value':['abc','def']}]",
                        "{'foo':['bar',['abc','def']]}"),
                Arguments.of(
                        "moves a value onto itself", "{'a':1}", "[{'op':'move','from':'/a','path':'/a'}]", "{'a':1}"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("appendixA")
    void appliesTheRfcsExamples(String name, String document, String operations, String expected)
            throws JsonPatch.PatchException {
        assertEquals(json(expected), apply(json(document), operations));
    }

    static Stream<Arguments> appendixAFailures() {
        return Stream.of(
                Arguments.of("A.9 fails a test", "{'baz':'qux'}", "[{'op':'test','path':'/baz','value':'bar'}]"),
                Arguments.of(
                        "A.12 adds to a member that does not exist",
                        "{'foo':'bar'}",
                        "[{'op':'add','path':'/baz/bat','value':'qux'}]"),
                Arguments.of(
                        "A.15 compares a string with a number",
                        "{'/':9,'~1':10}",
                        "[{'op':'test','path':'/~01','value':'10'}]"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("appendixAFailures")
    void refusesTheRfcsFailingExamples(String name, String document, String operations) {
        assertThrows(JsonPatch.PatchException.class, () -> apply(json(document), operations));
    }

    @Test
    void copiesAValueSoChangingTheCopyLeavesTheOriginal() throws JsonPatch.PatchException {
        assertEquals(
                json("{'a':{'b':[1]},'c':{'b':[1,2]}}"),
                apply(
                        json("{'a':{'b':[1]}}"),
                        "[{'op':'copy','from':'/a','path':'/c'},{'op':'add','path':'/c/b/-','value':2}]"));
    }

    @Test
    void replacesAndAddsAtTheWholeDocument() throws JsonPatch.PatchException {
        assertEquals(json("{'b':2}"), apply(json("{'a':1}"), "[{'op':'replace','path':'','value':{'b':2}}]"));
        assertEquals(json("[1]"), apply(json("{'a':1}"), "[{'op':'add','path':'','value':[1]}]"));
    }

    @Test
    void rollsAWindowRemovingTheFirstPointChangingOneAndAppendingAnotherAsOnePatch() throws JsonPatch.PatchException {
        JsonNode document = json("{'data':{'points':[{'day':1,'value':10},{'day':2,'value':20},{'day':3,'value':30},"
                + "{'day':4,'value':40}],'total':100},'meta':{'currency':'usd'}}");

        JsonNode patched = apply(
                document,
                "[{'op':'remove','path':'/data/points/0'},"
                        + "{'op':'replace','path':'/data/points/2/value','value':45},"
                        + "{'op':'add','path':'/data/points/-','value':{'day':5,'value':50}},"
                        + "{'op':'replace','path':'/data/total','value':145}]");

        assertEquals(
                json("[{'day':2,'value':20},{'day':3,'value':30},{'day':4,'value':45},{'day':5,'value':50}]"),
                patched.at("/data/points"));
        assertEquals(145, patched.at("/data/total").asInt());
        assertEquals(4, document.at("/data/points").size());
    }

    @Test
    void sharesWhatThePatchDidNotTouchAndCopiesOnlyAlongThePathsItChanged() throws JsonPatch.PatchException {
        JsonNode document = json("{'data':{'points':[{'value':1},{'value':2}],'untouched':{'deep':[1]}},'meta':{}}");

        JsonNode patched = apply(
                document,
                "[{'op':'replace','path':'/data/points/1/value','value':3},"
                        + "{'op':'replace','path':'/data/points/0/value','value':4}]");

        assertNotSame(document, patched);
        assertNotSame(document.get("data"), patched.get("data"));
        assertNotSame(document.at("/data/points"), patched.at("/data/points"));
        assertSame(document.at("/data/untouched"), patched.at("/data/untouched"));
        assertSame(document.get("meta"), patched.get("meta"));
        assertEquals(json("[{'value':4},{'value':3}]"), patched.at("/data/points"));
    }

    @Test
    void leavesTheDocumentAsItWasWhenAnOperationFailsPartway() {
        JsonPatch.PatchException error = assertThrows(
                JsonPatch.PatchException.class,
                () -> apply(
                        json("{'a':[1,2]}"),
                        "[{'op':'add','path':'/a/-','value':3},{'op':'remove','path':'/missing'}]"));
        assertEquals("Operation 1: /missing does not exist", error.getMessage());
    }

    @Test
    void namesTheValueThatIsNotAContainerWhenAPathGoesThroughOne() {
        assertEquals(
                "Operation 0: /a/b is not an object or an array",
                assertThrows(
                                JsonPatch.PatchException.class,
                                () -> apply(json("{'a':{'b':1}}"), "[{'op':'add','path':'/a/b/c','value':2}]"))
                        .getMessage());
        assertEquals(
                "Operation 0: \"\" is not an object or an array",
                assertThrows(
                                JsonPatch.PatchException.class,
                                () -> apply(json("1"), "[{'op':'add','path':'/a','value':2}]"))
                        .getMessage());
    }

    @Test
    void readsAPointerThatEndsInASlashAsTheEmptyMember() throws JsonPatch.PatchException {
        assertEquals(json("{'':1}"), apply(json("{}"), "[{'op':'add','path':'/','value':1}]"));
        assertEquals(json("{'a':{'':2}}"), apply(json("{'a':{}}"), "[{'op':'add','path':'/a/','value':2}]"));
    }

    @Test
    void comparesNumbersByValueInATest() throws JsonPatch.PatchException {
        assertEquals(json("{'a':1}"), apply(json("{'a':1}"), "[{'op':'test','path':'/a','value':1.0}]"));
        assertEquals(json("{'a':[1.50]}"), apply(json("{'a':[1.50]}"), "[{'op':'test','path':'/a','value':[1.5]}]"));
    }

    static Stream<Arguments> refused() {
        return Stream.of(
                Arguments.of("a patch that is not an array", "{'op':'add','path':'/a','value':1}"),
                Arguments.of("an operation that is not an object", "['add']"),
                Arguments.of("an unknown operation", "[{'op':'merge','path':'/a','value':1}]"),
                Arguments.of("an add without a value", "[{'op':'add','path':'/a'}]"),
                Arguments.of("a path that is not a JSON Pointer", "[{'op':'add','path':'a','value':1}]"),
                Arguments.of("an index with a leading zero", "[{'op':'replace','path':'/list/01','value':1}]"),
                Arguments.of("an index past the end", "[{'op':'add','path':'/list/3','value':1}]"),
                Arguments.of("an index past any int", "[{'op':'add','path':'/list/99999999999','value':1}]"),
                Arguments.of(
                        "a replace of a member that does not exist", "[{'op':'replace','path':'/missing','value':1}]"),
                Arguments.of("removing the whole document", "[{'op':'remove','path':''}]"),
                Arguments.of("moving a value into its own child", "[{'op':'move','from':'/list','path':'/list/0'}]"),
                Arguments.of(
                        "moving a missing value onto itself", "[{'op':'move','from':'/missing','path':'/missing'}]"),
                Arguments.of(
                        "moving a missing element onto itself", "[{'op':'move','from':'/list/2','path':'/list/2'}]"),
                Arguments.of("a bad escape", "[{'op':'add','path':'/a~2','value':1}]"));
    }

    @ParameterizedTest(name = "refuses {0}")
    @MethodSource("refused")
    void refuses(String name, String operations) {
        assertThrows(JsonPatch.PatchException.class, () -> apply(json("{'list':[1,2]}"), operations));
    }
}
