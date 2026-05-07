# POC: Secure Inter-App Communication (DZH & TMRW)
**Objective:** demonstrate a secure, encrypted handshake and data exchange between two separate Android applications.

---

## 1. The Challenge
Current inter-app communication (via Intents or AIDL) can be vulnerable to:
*   **Data Interception:** Malicious apps mimicking legitimate ones.
*   **Data Exposure:** Sensitive information passed in clear text.
*   **Unauthorized Access:** Any app calling an exported service.

---

## 2. Our Solution: The "DZH" Secure Bridge
We implemented a multi-layered security protocol:
1.  **Identity Verification:** Cryptographic signature checking of the calling app (TMRW).
2.  **ECDH Key Exchange:** Elliptic Curve Diffie-Hellman to establish a shared secret without ever sending the key itself.
3.  **AES-256 Encryption:** All subsequent data is encrypted with a unique, session-based key.

---

## 3. High-Level Workflow
1.  **TMRW App** binds to **DZH Service**.
2.  **DZH** verifies **TMRW's** developer certificate (Signature Hash).
3.  Both apps perform a "Silent Handshake" (ECDH) to establish a shared secret.
4.  **DZH** generates a unique **Challenge** (UUID).
5.  **TMRW** receives encrypted Challenge -> Decrypts -> Signs/Generates **Auth Code**.
6.  **TMRW** sends encrypted **Auth Code** back to **DZH**.
7.  **DZH** decrypts Auth Code: the app now holds both the **Challenge** and **Auth Code**.
8.  **DZH App** sends this pair to the **Backend** to verify and complete user login.

---

## 4. Business Value
*   **Zero-Trust Architecture:** Even if the OS is compromised, the data remains encrypted.
*   **Compliance:** Meets high-security standards for financial or sensitive data handling.
*   **Scalability:** The same bridge can be used for any future partner apps.

---

## 5. Roadmap
*   **Phase 1 (Done):** Working POC with encryption and identity verification.
*   **Phase 2:** Move keys to Android Keystore (Hardware-backed security).
*   **Phase 3:** Integration with production TMRW app.
