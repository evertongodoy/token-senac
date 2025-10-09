package br.senac.sp.tokensenac.controller.response;

import java.time.Instant;

public class TokenResponse {
    private String token;
    private String algorithm;
    private String tokenType;
    private Instant issuedAt;
    private Instant expiresAt;
    private String sub;
    private String scope;

    public TokenResponse() {}

    public TokenResponse(String token, String algorithm, String tokenType,
                         Instant issuedAt, Instant expiresAt, String sub, String scope) {
        this.token = token;
        this.algorithm = algorithm;
        this.tokenType = tokenType;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.sub = sub;
        this.scope = scope;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public Instant getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public String getSub() { return sub; }
    public void setSub(String sub) { this.sub = sub; }

    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
}
