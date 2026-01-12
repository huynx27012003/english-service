package com.example.englishservice.security;

import com.auth0.jwk.Jwk;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwk.UrlJwkProvider;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.security.interfaces.RSAPublicKey;
import java.util.concurrent.TimeUnit;

@Service
public class ClerkTokenVerifier {

    private static final String CLERK_ISSUER = "https://fond-dory-25.clerk.accounts.dev";
    private static final String JWKS_URL = CLERK_ISSUER + "/.well-known/jwks.json";

    public DecodedJWT verify(String token) throws Exception {
        DecodedJWT jwt = JWT.decode(token);
        String kid = jwt.getKeyId();
        JwkProvider provider = new UrlJwkProvider(new URL(JWKS_URL));
        Jwk jwk = provider.get(kid);
        RSAPublicKey publicKey = (RSAPublicKey) jwk.getPublicKey();
        Algorithm algorithm = Algorithm.RSA256(publicKey, null);
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(CLERK_ISSUER)
                .acceptLeeway(TimeUnit.MINUTES.toSeconds(5))
                .build();
        return verifier.verify(token);
    }
}
