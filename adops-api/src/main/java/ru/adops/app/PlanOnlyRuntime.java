package ru.adops.app;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.UUID;

@Configuration
@EnableScheduling
class PlanOnlyRuntime {
    private static final Logger log=LoggerFactory.getLogger(PlanOnlyRuntime.class);
    private final PlanOnlyService service;
    private final PlanOnlyQueue queue;
    private final FixtureWorker worker;
    private final String username;
    private final String role;
    private final boolean enabled;
    private volatile UUID seeded;
    PlanOnlyRuntime(PlanOnlyService service,PlanOnlyQueue queue,FixtureWorker worker,
        @Value("${ADOPS_DEV_USERNAME:}") String username,@Value("${ADOPS_DEV_ROLE:OWNER}") String role,
        @Value("${ADOPS_PLAN_WORKER_ENABLED:true}") boolean enabled) {
        this.service=service;this.queue=queue;this.worker=worker;this.username=username;this.role=role;this.enabled=enabled;
    }
    @Bean ApplicationRunner seedS1a() {
        return args -> {service.seed(username,role);seeded=PlanOnlyService.workspaceFor(username);};
    }
    @Scheduled(fixedDelayString="${ADOPS_PLAN_WORKER_DELAY_MS:200}")
    public void tick() {
        UUID ws=seeded;
        if(!enabled || ws==null || !role.equals("OWNER")) return;
        try {
            // Fixed internal no-network action; never invokes an adapter, scanner, model, or provider.
            queue.claim(ws).ifPresent(worker::process);
        } catch (RuntimeException e) {
            log.warn("Offline queue temporarily unavailable ({})",e.getClass().getSimpleName());
        }
    }
}

