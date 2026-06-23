# Login and guest access policy

## Policy

I-um should allow exploration without login, then ask for Google login only when the user needs account-bound storage, checkout, payment, or cross-device sync.

| Feature | Guest | Authenticated |
| --- | --- | --- |
| Home, NFC entry, artwork detail | Available | Available |
| Search and filtering | Available | Available |
| Audio/text docent | Available | Available |
| Liked goods | Stored locally | Synced to account |
| Recent/viewing history | Stored locally | Synced to account |
| Cart | Stored locally | Synced to account |
| Checkout and payment | Login required | Available |
| Purchase/reservation history | Unavailable | Available |
| My page | Shows login prompt and local summary | Shows account data |

## Client flow

1. Start as `Guest` after splash unless an existing session is restored.
2. Keep guest likes, viewing records, and cart in local app storage.
3. Let guest users browse, tag NFC, like goods, and add cart items.
4. When a protected action is requested, store the target route and open Google login.
5. Android obtains a Google ID token with Credential Manager.
6. The app exchanges the ID token at `POST /api/auth/google`.
7. After login succeeds, merge guest data into account data and return to the stored target route.
8. Clear merged guest data after the account save succeeds.

## Configuration

- Google Cloud must have an Android OAuth client for `com.ium.app` and the debug/release SHA-1 fingerprints.
- Google Cloud must also have a Web application OAuth client. If the console requires values, use local development origins such as `http://localhost:8080` and `http://127.0.0.1:8080` for Authorized JavaScript origins. Redirect URIs are not used by the Android Credential Manager flow, but `http://localhost:8080/login/oauth2/code/google` can be added if the console requires one.
- Android: set `GOOGLE_OAUTH_CLIENT_ID` in `frontend/android-app/local.properties` to the Web application Client ID. Gradle injects it as the `google_oauth_client_id` string resource at build time.
- Android: set `IUM_API_BASE_URL` in `frontend/android-app/local.properties` to the backend address. Use `http://10.0.2.2:8080` for the Android emulator and your PC LAN IP, for example `http://192.168.33.117:8080`, for a physical device.
- Backend: set `GOOGLE_CLIENT_ID` to the same Web application Client ID so the token `aud` claim can be verified.
- Local backend runs load these values from the root `.env` file before Spring starts.
- Backend: set `APP_SESSION_SECRET` to a long random value before deploying.

## Merge rules

- Likes: add missing items only.
- Viewing history: keep one record per artwork and preserve memo flags.
- Cart: sum quantities for the same goods id.
- Checkout: never continue as guest.

## Implementation order

1. Guest storage and auth state.
2. Google login entry point.
3. Protected route redirect.
4. Like/cart merge.
5. Checkout login requirement.
6. Viewing-history merge.
7. Backend OAuth token verification and account session.
8. Server APIs for liked goods, viewing history, cart, checkout, and purchase history.
