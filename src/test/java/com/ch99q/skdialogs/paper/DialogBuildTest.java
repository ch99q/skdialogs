package com.ch99q.skdialogs.paper;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DialogBuildTest {
    @Test
    void sharedChildIsBuiltOnceAndIsNotTreatedAsACycle() {
        var build = new DialogBuild<Object>();
        Object child = new Object();
        Object left = build.resolve("left", () -> build.resolve("shared", () -> child));
        Object right = build.resolve("right", () -> build.resolve("shared", Object::new));

        assertSame(child, left);
        assertSame(child, right);
    }

    @Test
    void rejectsReturningToAnActiveAncestorAndCleansUpAfterFailure() {
        var build = new DialogBuild<String>();
        var problem = assertThrows(IllegalArgumentException.class,
                () -> build.resolve("menu", () -> build.resolve("sub", () -> build.resolve("menu", () -> "unused"))));

        assertEquals("circular dialog list: menu -> sub -> menu", problem.getMessage());
        assertEquals("valid", build.resolve("menu", () -> "valid"));
    }
}
