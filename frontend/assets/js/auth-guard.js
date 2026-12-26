
/*
 * auth-guard.js
 *
 * Describes the authentication state that the frontend
 * can verify with the CURRENT backend.
 *
 * The backend does not currently provide an authenticated-user
 * endpoint such as GET /api/auth/me.
 *
 * Therefore, this file cannot reliably determine whether
 * the visitor is logged in.
 *
 * It does not read the HttpOnly accessToken cookie,
 * decode a token, trust browser storage, or redirect
 * based on a guessed role.
 */


/*
 * Checks whether frontend authentication can be verified.
 *
 * With the current backend, the answer is "not verifiable".
 * authenticated is null because the frontend does not know
 * either way.
 *
 * This is NOT a security guard and does not block access
 * to a dashboard.
 */
export function checkAuthentication() {

    return {
        verified: false,
        authenticated: null,
        reason: "CURRENT_USER_ENDPOINT_NOT_AVAILABLE",
        message:
            "The backend does not currently provide an endpoint " +
            "that confirms the authenticated user's identity."
    };
}
