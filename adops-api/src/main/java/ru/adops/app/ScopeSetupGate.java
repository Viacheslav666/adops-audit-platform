package ru.adops.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import java.util.*;

/** Setup mutations only; neither flag grants proof, live mode, network access or feature readiness. */
@Component
final class ScopeSetupGate {
    private final boolean enabled;
    private final Set<UUID> allowlist;
    @Autowired ScopeSetupGate(Environment env){
        this(env.getProperty("ADOPS_SCOPE_SETUP_ENABLED",Boolean.class,false),
             parse(env.getProperty("ADOPS_SCOPE_SETUP_WORKSPACE_IDS","")),env.getActiveProfiles());
    }
    ScopeSetupGate(boolean enabled,Set<UUID> allowlist,String... profiles){
        if(enabled&&(profiles.length==0||Arrays.stream(profiles).anyMatch(p->!p.equals("dev")&&!p.equals("test"))))
            throw new IllegalStateException("Scope setup is dev/test only");
        this.enabled=enabled;this.allowlist=Set.copyOf(allowlist);
    }
    boolean enabled(UUID ws){return enabled&&allowlist.contains(ws);}
    private static Set<UUID> parse(String value){
        if(value.isBlank())return Set.of();
        var out=new HashSet<UUID>();for(String raw:value.split(",",-1)){
            String s=raw.strip();UUID u=UUID.fromString(s);
            if(!u.toString().equalsIgnoreCase(s)||!out.add(u))throw new IllegalArgumentException("Invalid scope workspace allowlist");
        }return Set.copyOf(out);
    }
}
