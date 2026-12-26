
/*
 * csrf.js
 *
 * Retrieves CSRF protection information from Spring Boot
 * and prepares the CSRF request header.
 */

import { API_BASE_URL } from "./config.js";


/*
 * Reads a cookie by its name.
 *
 * document.cookie only exposes cookies that are readable
 * from the current frontend page.
 */
function getCookie(cookieName) {

    const cookies = document.cookie.split(";");

    for (const cookie of cookies) {

        const trimmedCookie = cookie.trim();

        const separatorIndex = trimmedCookie.indexOf("=");

        if (separatorIndex === -1) {
            continue;
        }

        const name = trimmedCookie.substring(0, separatorIndex);

        if (name === cookieName) {

            const value = trimmedCookie.substring(separatorIndex + 1);

            return decodeURIComponent(value);
        }
    }

    return null;
}


/*
 * Fetches a fresh CSRF token and prepares its header.
 *
 * Returns a Headers object containing the CSRF header.
 */
export async function getCsrfHeaders() {

    let response;

    try {

        response = await fetch(`${API_BASE_URL}/auth/csrf`, {
            method: "GET",

            headers: {
                "Accept": "application/json"
            },

            credentials: "include"
        });

    } catch (error) {

        throw new Error(
            "Unable to retrieve the CSRF token. Check the backend connection."
        );
    }


    // Check whether the backend successfully returned the token information.
    if (!response.ok) {

        throw new Error(
            `CSRF request failed with HTTP status ${response.status}.`
        );
    }


    // Read the JSON response from CsrfController.
    let csrfResponse;

    try {

        csrfResponse = await response.json();

    } catch (error) {

        throw new Error(
            "The backend returned an invalid CSRF response."
        );
    }


    // Read the header name provided by the backend.
    const headerName = csrfResponse.headerName;

    if (!headerName) {

        throw new Error(
            "The backend did not provide a CSRF header name."
        );
    }


    // Read the raw token from the XSRF-TOKEN cookie.
    const csrfToken = getCookie("XSRF-TOKEN");

    if (!csrfToken) {

        throw new Error(
            "The XSRF-TOKEN cookie is not accessible to JavaScript. " +
            "Check the cookie Path, frontend hostname and browser cookie settings."
        );
    }


    // Prepare the header using the raw cookie token.
    const csrfHeaders = new Headers();

    csrfHeaders.set(headerName, csrfToken);

    return csrfHeaders;
}
