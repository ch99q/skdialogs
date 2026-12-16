package com.ch99q.skdialogs.paper;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClickRoutesTest {
    private record Route(String dialog, String button, boolean close, String target) {}

    @Test
    void renderingTheSameActionTwiceKeepsItsFirstKeyLive() {
        var routes = new ClickRoutes<Route>();
        var action = new Route("settings", "save", false, null);
        String firstKey = routes.register(action);

        String secondKey = routes.register(new Route("settings", "save", false, null));

        assertEquals(firstKey, secondKey);
        assertEquals(action, routes.resolve(firstKey));
    }

    @Test
    void changingAnActionDoesNotRewriteAPreviouslyIssuedRoute() {
        var routes = new ClickRoutes<Route>();
        var previous = new Route("menu", "next", false, "page-one");
        var replacement = new Route("menu", "next", true, "page-two");
        String oldKey = routes.register(previous);
        String newKey = routes.register(replacement);

        assertNotEquals(oldKey, newKey);
        assertEquals(previous, routes.resolve(oldKey));
        assertEquals(replacement, routes.resolve(newKey));
        assertNull(routes.resolve("unknown"));
    }
}
