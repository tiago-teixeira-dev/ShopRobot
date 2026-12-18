package com.example.web;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of the small helpers of the web server: parameters, JSON and port. */
class WebServerTest {

    @Test
    void parametersAreDecoded() {
        Map<String, String> p = WebServer.parseParams("email=ana%40exemplo.pt&name=Ana+Martins&empty=");
        assertEquals("ana@exemplo.pt", p.get("email"));
        assertEquals("Ana Martins", p.get("name"));
        assertEquals("", p.get("empty"));
    }

    @Test
    void noParametersGiveAnEmptyMap() {
        assertTrue(WebServer.parseParams(null).isEmpty());
        assertTrue(WebServer.parseParams("").isEmpty());
    }

    @Test
    void jsonEscapesTextAndKeepsTheOrderOfKeys() {
        String json = Json.write(Json.obj("b", "say \"hi\"\n", "a", List.of(1, 2.5, true), "n", null));
        assertEquals("{\"b\":\"say \\\"hi\\\"\\n\",\"a\":[1,2.5,true],\"n\":null}", json);
    }

    @Test
    void wholeDoublesAreWrittenWithoutDecimals() {
        assertEquals("[10,0.5]", Json.write(List.of(10.0, 0.5)));
    }

    @Test
    void portComesFromTheVariableOrIs8080() {
        assertEquals(8080, WebMain.port(null));
        assertEquals(8080, WebMain.port("abc"));
        assertEquals(9090, WebMain.port(" 9090 "));
    }

    @Test
    void errorAnswerHasTheMessage() {
        ApiResponse r = ApiResponse.error(400, "Bad");
        assertEquals(400, r.status());
        assertEquals("{\"error\":\"Bad\"}", r.body());
    }
}
