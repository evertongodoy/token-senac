package br.senac.sp.tokensenac.service;


import br.senac.sp.tokensenac.controller.request.TokenRequest;
import br.senac.sp.tokensenac.controller.response.TokenResponse;
import br.senac.sp.tokensenac.provider.RsaKeyProvider;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenService {

    private final RsaKeyProvider rsaKeyProvider;
    private final String issuer;
//    private final int defaultExpMinutes;
//    private final String defaultSub;
//    private final String defaultScope;

    public TokenService(RsaKeyProvider rsaKeyProvider,
                        @Value("${app.jwt.issuer}") String issuer
//                        @Value("${app.jwt.default-exp-minutes}") int defaultExpMinutes,
//                        @Value("${app.jwt.default-sub}") String defaultSub,
//                        @Value("${app.jwt.default-scope}") String defaultScope
        ) {
        this.rsaKeyProvider = rsaKeyProvider;
        this.issuer = issuer;
//        this.defaultExpMinutes = defaultExpMinutes;
//        this.defaultSub = defaultSub;
//        this.defaultScope = defaultScope;
    }

    public TokenResponse generate(TokenRequest req) {
        int expMinutes = (req.getTimeExpire() != null && req.getTimeExpire() > 0) ? req.getTimeExpire() : /*defaultExpMinutes*/ 5;

        String sub = (req.getSub() != null && !req.getSub().isBlank()) ? req.getSub() : /*defaultSub*/ "sub@sub.com";

        String scope = (req.getScope() != null && !req.getScope().isBlank()) ? req.getScope() : /*defaultScope*/ "acesso-geral";

        Instant now = Instant.now();
        Instant exp = now.plus(expMinutes, ChronoUnit.MINUTES);

        String jti = UUID.randomUUID().toString();

        String jwt = Jwts.builder().header().add("typ", "JWT").and().id(jti).issuer(issuer).subject(sub).issuedAt(Date.from(now)).expiration(Date.from(exp)).claim("scope", scope).signWith(rsaKeyProvider.getPrivateKey(), Jwts.SIG.RS256) // RS256
                .compact();

        return new TokenResponse(jwt, "RS256", "Bearer", now, exp, sub, scope);
    }

    /**
     * (Opcional) Exponha a JWK pública, se quiser publicar a chave via endpoint.
     * Mostro só um exemplo mínimo de como você poderia serializar a chave pública.
     */
    public String publicKeyBase64() {
        return Encoders.BASE64.encode(rsaKeyProvider.getPublicKey().getEncoded());
    }

}
