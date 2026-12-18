package com.example.web;

/**
 * Answer of the API: HTTP status and JSON body.
 *
 * @param status HTTP status code
 * @param body   JSON text
 */
public record ApiResponse(int status, String body) {

    /** Answer 200 with the value written as JSON. */
    public static ApiResponse ok(Object value) {
        return new ApiResponse(200, Json.write(value));
    }

    /** Answer with an error code and a message the page can show. */
    public static ApiResponse error(int status, String message) {
        return new ApiResponse(status, Json.write(Json.obj("error", message)));
    }
}
