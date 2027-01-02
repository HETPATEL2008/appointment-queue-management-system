
/*
 * auth-guard.js
 *
 * Verifies authentication using the current backend.
 *
 * GET /users/me returns the authenticated user's profile
 * when a valid JWT cookie is present.
 */

import { apiRequest } from "./api.js";


/*
 * Checks whether the current user is authenticated.
 */
export async function checkAuthentication() {

    try {

        const response = await apiRequest("/users/me", {
            method: "GET"
        });

        if (!response || !response.data) {

            return {
                verified: false,
                authenticated: false,
                reason: "INVALID_PROFILE_RESPONSE"
            };
        }

        return {
            verified: true,
            authenticated: true,
            user: response.data
        };

    } catch (error) {

        if (error.status === 401 || error.status === 403) {

            return {
                verified: true,
                authenticated: false,
                reason: "UNAUTHORIZED"
            };
        }

        // Network or server errors are not proof of logout.
        return {
            verified: false,
            authenticated: null,
            reason: "AUTHENTICATION_CHECK_FAILED",
            message: error.message
        };
    }
}
