package ru.adops.app;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import ru.adops.app.connector.openseo.*;
import ru.adops.domain.http.transport.PublicAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** One administrative binding; no public origin, token, pin or generic injected transport. */
@Component
final class OpenSeoGate {
    record Ready(OpenSeoConnector.Binding binding,String bindingSha256,PublicAddress pin,OpenSeoPinnedTransport.SecretProvider secrets){
        OpenSeoPinnedTransport newTransport(String providerAuditId)throws GeneralSecurityException{return OpenSeoPinnedTransport.systemTrust(binding,pin,providerAuditId,secrets,java.time.Clock.systemUTC());}
        @Override public String toString(){return "ReadyOpenSeoBinding[redacted]";}
    }
    private final boolean enabled,egress,worker;
    private final UUID polledWorkspace;
    private final Ready ready;
    OpenSeoGate(Environment env){
        enabled=env.getProperty("ADOPS_OPENSEO_ENABLED",Boolean.class,false);
        egress=env.getProperty("ADOPS_OPENSEO_EGRESS_APPROVED",Boolean.class,false);
        worker=env.getProperty("ADOPS_OPENSEO_WORKER_ENABLED",Boolean.class,false);
        String username=env.getProperty("ADOPS_DEV_USERNAME",""),role=env.getProperty("ADOPS_DEV_ROLE","OWNER");
        polledWorkspace=!username.isBlank()&&role.equals("OWNER")?PlanOnlyService.workspaceFor(username):null;
        if(enabled&&(env.getActiveProfiles().length==0||Arrays.stream(env.getActiveProfiles()).anyMatch(p->!p.equals("dev")&&!p.equals("test"))))
            throw new IllegalStateException("OpenSeo pilot requires reviewed dev/test bootstrap");
        Ready r=null;
        if(enabled&&egress&&worker){
            try{
                var b=new OpenSeoConnector.Binding(UUID.fromString(env.getRequiredProperty("ADOPS_OPENSEO_WORKSPACE_ID")),
                    UUID.fromString(env.getRequiredProperty("ADOPS_OPENSEO_PROJECT_ID")),UUID.fromString(env.getRequiredProperty("ADOPS_OPENSEO_CONNECTOR_ID")),
                    URI.create(env.getRequiredProperty("ADOPS_OPENSEO_ORIGIN")),URI.create(env.getRequiredProperty("ADOPS_OPENSEO_DASHBOARD_ORIGIN")),env.getRequiredProperty("ADOPS_OPENSEO_CREDENTIAL_REF"),
                    OpenSeoConnector.VERSION,env.getRequiredProperty("ADOPS_OPENSEO_PROVIDER_PROJECT_ID"),env.getRequiredProperty("ADOPS_OPENSEO_EXPECTED_DOMAIN"));
                String pin=env.getRequiredProperty("ADOPS_OPENSEO_PIN");
                String token=env.getProperty("ADOPS_OPENSEO_API_KEY","");
                if(!validSecret(token))throw new IllegalArgumentException();
                OpenSeoPinnedTransport.SecretProvider secrets=(w,p,c,ref,budget)->{
                    if(!b.workspaceId().equals(w)||!b.projectId().equals(p)||!b.connectorId().equals(c)||!b.credentialRef().equals(ref))return null;
                    String fresh=env.getProperty("ADOPS_OPENSEO_API_KEY","");
                    return validSecret(fresh)?fresh.toCharArray():null;
                };
                var address=ipv4(pin);
                // Construction only confirms concrete TLS/pin config; no socket or secret resolution.
                OpenSeoPinnedTransport.systemTrust(b,address,"configuration-check",secrets,java.time.Clock.systemUTC());
                r=new Ready(b,digest(b,pin),address,secrets);
            }catch(RuntimeException|GeneralSecurityException denied){r=null;}
        }
        ready=r;
    }
    List<String> blockers(UUID ws,UUID p){
        var b=new ArrayList<String>();if(!enabled)b.add("OPENSEO_DISABLED");
        if(!egress)b.add("OPENSEO_EGRESS_NOT_APPROVED");if(!worker)b.add("OPENSEO_WORKER_DISABLED");
        if(ready==null)b.add("OPENSEO_BINDING_UNAVAILABLE");else if(!matches(ws,p))b.add("OPENSEO_PROJECT_NOT_BOUND");
        if(!ws.equals(polledWorkspace))b.add("OPENSEO_WORKSPACE_NOT_POLLED");return List.copyOf(b);
    }
    boolean matches(UUID ws,UUID p){return ready!=null&&ready.binding().workspaceId().equals(ws)&&ready.binding().projectId().equals(p);}
    Optional<Ready> ready(UUID ws,UUID p){return blockers(ws,p).isEmpty()?Optional.of(ready):Optional.empty();}
    Optional<Ready> workerBinding(){return ready==null?Optional.empty():ready(ready.binding().workspaceId(),ready.binding().projectId());}
    Optional<Ready> maskedBinding(UUID ws,UUID p){return matches(ws,p)?Optional.of(ready):Optional.empty();}
    private static boolean validSecret(String s){return s!=null&&s.matches("oseo_[A-Za-z0-9_-]{1,1019}");}
    static String digest(OpenSeoConnector.Binding b,String pin){
        String canonical=String.join("\n","openseo-binding-v1",b.workspaceId().toString(),b.projectId().toString(),b.connectorId().toString(),b.mcpOrigin().toASCIIString(),b.dashboardOrigin().toASCIIString(),b.credentialRef(),b.sourceVersion(),b.providerProjectId(),b.expectedDomain(),pin);
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    private static PublicAddress ipv4(String raw){
        if(!raw.matches("(0|[1-9][0-9]{0,2})(\\.(0|[1-9][0-9]{0,2})){3}"))throw new IllegalArgumentException();
        var parts=raw.split("\\.");byte[] bytes=new byte[4];for(int i=0;i<4;i++){int v=Integer.parseInt(parts[i]);if(v>255)throw new IllegalArgumentException();bytes[i]=(byte)v;}
        return new PublicAddress(bytes);
    }
}
