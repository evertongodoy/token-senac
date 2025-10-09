package br.senac.sp.tokensenac.controller;

import br.senac.sp.tokensenac.controller.request.TokenRequest;
import br.senac.sp.tokensenac.controller.response.TokenResponse;
import br.senac.sp.tokensenac.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/token")
public class TokenController {

    private final TokenService service;

    public TokenController(TokenService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TokenResponse> create(@RequestBody TokenRequest request) {
        TokenResponse resp = service.generate(request);
        return ResponseEntity.ok(resp);
    }

    // (Opcional) Endpoint para expor a chave pública em Base64
    @GetMapping("/public-key")
    public ResponseEntity<String> publicKey() {
        return ResponseEntity.ok(service.publicKeyBase64());
    }

}
