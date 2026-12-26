
/*
 * api.js
 *
 * Provides a reusable function for communicating
 * with the Spring Boot backend.
 */

import { API_BASE_URL } from "./config.js";
import { getCsrfHeaders } from "./csrf.js";


/*
 * Checks whether an HTTP method needs CSRF protection.
 *
 * GET, HEAD and OPTIONS are considered safe methods.
 * Other methods require a CSRF token.
 */
function requiresCsrfToken(method) {

    const safeMethods = ["GET", "HEAD", "OPTIONS"];

    return !safeMethods.includes(method.toUpperCase());
}


/*
 * Reads a response body safely.
 *
 * Returns null when the response has no body.
 * Throws a useful error when JSON is invalid.
 */
async function readResponseBody(response) {

    if (response.status === 204) {
        return null;
    }

    const responseText = await response.text();

    if (!responseText) {
        return null;
    }

    try {
        return JSON.parse(responseText);

    } catch (error) {

        throw new Error(
            "The server returned an invalid JSON response."
        );
    }
}


/*
 * Reusable API request function.
 *
 * endpoint: Backend endpoint, for example "/auth/login"
 * options: HTTP method, request body and other fetch options.
 */
export async function apiRequest(endpoint, options = {}) {

    const method = (options.method || "GET").toUpperCase();

    const headers = new Headers(options.headers || {});

    // Tell the backend that we can accept JSON responses.
    headers.set("Accept", "application/json");

    // Prepare the request body.
    let requestBody;

    if (options.body !== undefined && options.body !== null) {

        requestBody = JSON.stringify(options.body);

        headers.set("Content-Type", "application/json");
    }

    // Add CSRF protection to unsafe HTTP methods.
    if (requiresCsrfToken(method)) {

        const csrfHeaders = await getCsrfHeaders();

        csrfHeaders.forEach((value, name) => {
            headers.set(name, value);
        });
    }

    // Build the complete backend URL.
    const url = API_BASE_URL + endpoint;

    let response;

    try {

        response = await fetch(url, {
            method: method,
            headers: headers,
            body: requestBody,

            // Include cookies in browser requests.
            credentials: "include"
        });

    } catch (error) {

        // This normally indicates a network or browser-level failure.
        throw new Error(
            "Unable to connect to the backend. Check your connection and backend server."
        );
    }

    // Read the response body.
    const responseData = await readResponseBody(response);

    // Handle unsuccessful HTTP responses.
    if (!response.ok) {

        const errorMessage =
            responseData?.message ||
            `Request failed with HTTP status ${response.status}.`;

        const apiError = new Error(errorMessage);

        // Preserve useful information from the backend.
        apiError.status = response.status;

        apiError.code = responseData?.code || null;

        apiError.validationErrors =
            responseData?.validationErrors || null;

        apiError.response = responseData;

        throw apiError;
    }

    // Return the successful response data.
    return responseData;
}
