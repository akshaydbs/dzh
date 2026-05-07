# Technical Brief: Secure AIDL Service Implementation

## Implementation Details

### 1. Identity Verification (Package Validation)
Inside `ChallengeService.isCallerAuthorized()`, we implement:
*   **UID-to-Package Mapping:** Ensuring the calling UID belongs to `com.example.tmrw`.
*   **Signature Pinning:** Retrieving the signing certificate of the caller and comparing its SHA-256 hash against a hardcoded expected value. This prevents "Package Name Spoofing".

### 2. Cryptographic Handshake (ECDH)
We use `IChallengeService.aidl` to facilitate an Elliptic Curve Diffie-Hellman exchange:
*   **Algorithm:** `EC` with 256-bit prime curve.
*   **Process:** 
    1. Client sends its Public Key (Base64).
    2. Service generates its own KeyPair, computes the shared secret via `KeyAgreement`.
    3. Service returns its Public Key to the Client.
    4. Both derive a 256-bit AES key using `MessageDigest` (SHA-256) on the raw shared secret.

### 3. Data Encryption (AES/CBC/PKCS5Padding)
*   **Symmetric Key:** 256-bit AES key derived from the ECDH secret.
*   **IV Management:** A random IV is generated for every encryption operation and prepended to the ciphertext.
*   **Decryption:** The client extracts the IV from the first 16 bytes and uses `IvParameterSpec` for decryption.

### 4. Authentication Flow
*   **Challenge Generation:** `ChallengeService` generates a unique UUID (Challenge) for the session.
*   **Response Handling:** `ChallengeService` receives the encrypted Auth Code from TMRW and decrypts it using the ECDH shared secret.
*   **Backend Integration:** The DZH App collects both the local **Challenge** and the received **Auth Code**. These are transmitted to the DZH Backend, which performs the final cryptographic verification to grant a session token.

### 5. Production Readiness Checklist
*   **AGP Compatibility:** Project downgraded to AGP 8.12.2 for infrastructure compatibility.
*   **Signature Hash Update:** Replace the hardcoded debug SHA-256 hash in `ChallengeService.kt` with the official TMRW release certificate hash.
*   **Signing Configuration:** Configure the `signingConfigs` block in `app/build.gradle.kts` with the production keystore.
*   **Proguard Rules:** Ensure that the AIDL interfaces and cryptographic classes are excluded from obfuscation to maintain compatibility between apps.
*   **Keystore Integration:** Migrate EC key generation to `AndroidKeyStore` to ensure private keys are hardware-protected.
