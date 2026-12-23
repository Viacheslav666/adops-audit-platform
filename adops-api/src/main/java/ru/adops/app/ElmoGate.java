package ru.adops.app;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import ru.adops.app.connector.elmo.*;
import ru.adops.domain.http.transport.PublicAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** One administrative binding; no public origin, token, pin or generic injected transport. */
@Component
final class ElmoGate {
    record Ready(ElmoConnector.Binding binding,String bindingSha256,PublicAddress pin,ElmoPinnedTransport.SecretProvider secrets){
        ElmoPinnedTransport newTransport(UUID localRunId,UUID providerRunId)throws GeneralSecurityException{return ElmoPinnedTransport.systemTrust(binding,pin,new ElmoConnector.Request(binding.workspaceId(),binding.projectId(),binding.connectorId(),localRunId,providerRunId),secrets,java.time.Clock.systemUTC());}
        @Override public String toString(){return "ReadyElmoBinding[redacted]";}
    }
    private final boolean enabled,egress,worker;
    private final UUID polledWorkspace;
    private final Ready ready;
    ElmoGate(Environment env){
        enabled=env.getProperty("ADOPS_ELMO_ENABLED",Boolean.class,false);
        egress=env.getProperty("ADOPS_ELMO_EGRESS_APPROVED",Boolean.class,false);
        worker=env.getProperty("ADOPS_ELMO_WORKER_ENABLED",Boolean.class,false);
        String username=env.getProperty("ADOPS_DEV_USERNAME",""),role=env.getProperty("ADOPS_DEV_ROLE","OWNER");
        polledWorkspace=!username.isBlank()&&role.equals("OWNER")?PlanOnlyService.workspaceFor(username):null;
        if(enabled&&(env.getActiveProfiles().length==0||Arrays.stream(env.getActiveProfiles()).anyMatch(p->!p.equals("dev")&&!p.equals("test"))))
            throw new IllegalStateException("Elmo pilot requires reviewed dev/test bootstrap");
        Ready r=null;
        if(enabled&&egress&&worker){
            try{
                var b=new ElmoConnector.Binding(UUID.fromString(env.getRequiredProperty("ADOPS_ELMO_WORKSPACE_ID")),
                    UUID.fromString(env.getRequiredProperty("ADOPS_ELMO_PROJECT_ID")),UUID.fromString(env.getRequiredProperty("ADOPS_ELMO_CONNECTOR_ID")),
                    URI.create(env.getRequiredProperty("ADOPS_ELMO_ORIGIN")),env.getRequiredProperty("ADOPS_ELMO_CREDENTIAL_REF"),
                    ElmoConnector.VERSION,env.getRequiredProperty("ADOPS_ELMO_PROVIDER_ORGANIZATION_ID"),env.getRequiredProperty("ADOPS_ELMO_PROVIDER_BRAND_ID"),UUID.fromString(env.getRequiredProperty("ADOPS_ELMO_PROVIDER_PROMPT_ID")),env.getRequiredProperty("ADOPS_ELMO_EXPECTED_DOMAIN"));
                String pin=env.getRequiredProperty("ADOPS_ELMO_PIN");
                String token=env.getProperty("ADOPS_ELMO_API_KEY","");
                if(!validSecret(token))throw new IllegalArgumentException();
                ElmoPinnedTransport.SecretProvider secrets=(w,p,c,ref,budget)->{
                    if(!b.workspaceId().equals(w)||!b.projectId().equals(p)||!b.connectorId().equals(c)||!b.credentialRef().equals(ref))return null;
                    String fresh=env.getProperty("ADOPS_ELMO_API_KEY","");
                    return validSecret(fresh)?fresh.toCharArray():null;
                };
                var address=ipv4(pin);
                // Construction only confirms concrete TLS/pin config; no socket or secret resolution.
                ElmoPinnedTransport.systemTrust(b,address,new ElmoConnector.Request(b.workspaceId(),b.projectId(),b.connectorId(),new UUID(0,0),new UUID(0,0)),secrets,java.time.Clock.systemUTC());
                r=new Ready(b,digest(b,pin),address,secrets);
            }catch(RuntimeException|GeneralSecurityException denied){r=null;}
        }
        ready=r;
    }
    List<String> blockers(UUID ws,UUID p){
        var b=new ArrayList<String>();if(!enabled)b.add("ELMO_DISABLED");
        if(!egress)b.add("ELMO_EGRESS_NOT_APPROVED");if(!worker)b.add("ELMO_WORKER_DISABLED");
        if(ready==null)b.add("ELMO_BINDING_UNAVAILABLE");else if(!matches(ws,p))b.add("ELMO_PROJECT_NOT_BOUND");
        if(!ws.equals(polledWorkspace))b.add("ELMO_WORKSPACE_NOT_POLLED");return List.copyOf(b);
    }
    boolean matches(UUID ws,UUID p){return ready!=null&&ready.binding().workspaceId().equals(ws)&&ready.binding().projectId().equals(p);}
    Optional<Ready> ready(UUID ws,UUID p){return blockers(ws,p).isEmpty()?Optional.of(ready):Optional.empty();}
    Optional<Ready> workerBinding(){return ready==null?Optional.empty():ready(ready.binding().workspaceId(),ready.binding().projectId());}
    Optional<Ready> maskedBinding(UUID ws,UUID p){return matches(ws,p)?Optional.of(ready):Optional.empty();}
    private static boolean validSecret(String s){return s!=null&&s.matches("elmo_[A-Za-z0-9_-]{1,1019}");}
    static String digest(ElmoConnector.Binding b,String pin){
        String canonical=String.join("\n","elmo-binding-v1",b.workspaceId().toString(),b.projectId().toString(),b.connectorId().toString(),b.origin().toASCIIString(),b.credentialRef(),b.sourceVersion(),b.providerOrganizationId(),b.providerBrandId(),b.providerPromptId().toString(),b.expectedDomain(),pin);
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    private static PublicAddress ipv4(String raw){
        if(!raw.matches("(0|[1-9][0-9]{0,2})(\\.(0|[1-9][0-9]{0,2})){3}"))throw new IllegalArgumentException();
        var parts=raw.split("\\.");byte[] bytes=new byte[4];for(int i=0;i<4;i++){int v=Integer.parseInt(parts[i]);if(v>255)throw new IllegalArgumentException();bytes[i]=(byte)v;}
        return new PublicAddress(bytes);
    }
}
