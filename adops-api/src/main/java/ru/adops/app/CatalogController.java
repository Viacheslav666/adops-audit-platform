package ru.adops.app;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import ru.adops.domain.CatalogSnapshot;
import java.util.Map;

@RestController
class CatalogController {
    private final CatalogStore store;
    CatalogController(CatalogStore store) { this.store=store; }
    @GetMapping("/api/v1/catalog/versions/current/rules")
    CatalogSnapshot rules() { return store.readCurrent(); }
    @GetMapping("/api/v1/me")
    Map<String,Object> me(Authentication auth) {
        return Map.of("username",auth.getName(),
                "roles",auth.getAuthorities().stream().map(a->a.getAuthority().replaceFirst("^ROLE_","")).distinct().sorted().toList());
    }
    @GetMapping("/api/v1/csrf")
    Map<String,String> csrf(CsrfToken token) {
        return Map.of("headerName",token.getHeaderName(),"parameterName",token.getParameterName(),"token",token.getToken());
    }
}
