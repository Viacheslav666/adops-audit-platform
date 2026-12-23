package ru.adops.app;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import ru.adops.domain.http.transport.*;
import java.util.*;

/** Administrative concrete capability wiring. No generic resolver/connector bean can grant it. */
@Component
final class LivePilotGate {
    private final boolean proofFlag,liveFlag,egressApproved,workerEnabled;
    private final Set<UUID> allowlist;
    private final UUID polledWorkspace;
    private final AuthenticatedDnsOverTls dns;
    private final PinnedSocketHttp11Connector http;
    LivePilotGate(Environment env){
        proofFlag=env.getProperty("ADOPS_REAL_PROOF_ENABLED",Boolean.class,false);
        liveFlag=env.getProperty("ADOPS_LIVE_HTTP_ENABLED",Boolean.class,false);
        egressApproved=env.getProperty("ADOPS_LIVE_EGRESS_APPROVED",Boolean.class,false);
        workerEnabled=env.getProperty("ADOPS_LIVE_HTTP_WORKER_ENABLED",Boolean.class,false);
        allowlist=parse(env.getProperty("ADOPS_LIVE_HTTP_WORKSPACE_IDS",""));
        String username=env.getProperty("ADOPS_DEV_USERNAME",""), role=env.getProperty("ADOPS_DEV_ROLE","OWNER");
        polledWorkspace=!username.isBlank()&&role.equals("OWNER")?PlanOnlyService.workspaceFor(username):null;
        if((proofFlag||liveFlag)&&(env.getActiveProfiles().length==0||Arrays.stream(env.getActiveProfiles()).anyMatch(p->!p.equals("dev")&&!p.equals("test"))))
            throw new IllegalStateException("Live pilot currently requires reviewed dev/test bootstrap");
        AuthenticatedDnsOverTls d=null;PinnedSocketHttp11Connector h=null;
        if(egressApproved&&(proofFlag||liveFlag)){
            try{
                var config=new AuthenticatedDnsOverTls.Config(ipv4(env.getProperty("ADOPS_CONTROLLED_DNS_PIN","")),
                    env.getProperty("ADOPS_CONTROLLED_DNS_TLS_HOST",""),env.getProperty("ADOPS_CONTROLLED_DNS_ID",""),
                    env.getProperty("ADOPS_CONTROLLED_DNS_REVISION",""));
                d=AuthenticatedDnsOverTls.systemTrust(config);
                if(liveFlag)h=PinnedSocketHttp11Connector.systemTrust();
            }catch(RuntimeException|java.security.GeneralSecurityException rejected){d=null;h=null;}
        }
        dns=d;http=h;
    }
    boolean proofAvailable(UUID ws){return proofFlag&&egressApproved&&allowlist.contains(ws)&&dns!=null;}
    boolean liveAvailable(UUID ws){return liveFlag&&workerEnabled&&ws.equals(polledWorkspace)&&proofAvailable(ws)&&http!=null;}
    List<String> blockers(UUID ws){
        var b=new ArrayList<String>();if(!proofFlag)b.add("REAL_PROOF_DISABLED");
        if(!liveFlag)b.add("LIVE_HTTP_DISABLED");if(!allowlist.contains(ws))b.add("LIVE_WORKSPACE_NOT_ENABLED");
        if(!egressApproved)b.add("EGRESS_NOT_APPROVED");if(dns==null)b.add("CONTROLLED_DNS_UNAVAILABLE");
        if(http==null)b.add("PINNED_HTTP_UNAVAILABLE");if(!workerEnabled)b.add("LIVE_WORKER_DISABLED");if(!ws.equals(polledWorkspace))b.add("LIVE_WORKSPACE_NOT_POLLED");return List.copyOf(b);
    }
    AuthenticatedDnsOverTls dns(UUID ws){if(!proofAvailable(ws))throw new IllegalStateException("Controlled resolver unavailable");return dns;}
    GuardedHttpWalk.Resolver resolver(UUID ws){
        if(!liveAvailable(ws))throw new IllegalStateException("Live HTTP unavailable");
        return new ControlledRawDnsResolver(dns);
    }
    GuardedHttpWalk.PinnedConnector connector(UUID ws){
        if(!liveAvailable(ws))throw new IllegalStateException("Live HTTP unavailable");
        return http;
    }
    GuardedHttpWalk walk(UUID ws,GuardedHttpWalk.AdmissionGate gate){
        if(!liveAvailable(ws))return GuardedHttpWalk.disabled();
        return new GuardedHttpWalk(new ControlledRawDnsResolver(dns),http,gate);
    }
    // Numeric configuration only. No getByName, OS DNS, environment proxy or search domain.
    private static PublicAddress ipv4(String raw){
        if(raw==null||!raw.matches("(0|[1-9][0-9]{0,2})(\\.(0|[1-9][0-9]{0,2})){3}"))throw new IllegalArgumentException("Numeric IPv4 pin required");
        String[] parts=raw.split("\\.");byte[] bytes=new byte[4];
        for(int i=0;i<4;i++){int b=Integer.parseInt(parts[i]);if(b>255)throw new IllegalArgumentException("Invalid pin");bytes[i]=(byte)b;}
        return PublicAddress.choose(List.of(new PublicAddress(bytes)),1);
    }
    private static Set<UUID> parse(String value){
        if(value.isBlank())return Set.of();var ids=new HashSet<UUID>();
        for(String raw:value.split(",",-1)){String s=raw.strip();UUID u=UUID.fromString(s);
            if(!u.toString().equalsIgnoreCase(s)||!ids.add(u))throw new IllegalArgumentException("Invalid live workspace allowlist");}
        return Set.copyOf(ids);
    }
}
