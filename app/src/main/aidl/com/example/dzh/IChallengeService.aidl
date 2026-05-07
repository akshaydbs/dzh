package com.example.dzh;

interface IChallengeService {
    String exchangePublicKeys(String publicKey);
    String getEncryptedChallenge();
    void sendEncryptedAuthCode(String encryptedAuthCode);
}
