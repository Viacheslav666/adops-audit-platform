package ru.adops.app;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HarHttpComparisonImportRoutesTest {
    private static final UUID WS=UUID.fromString("00000000-0000-0000-0000-000000000001"),
        P=UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final String PREVIEW="/api/v1/projects/"+P+"/har-http-comparison-import-previews",
        IMPORT="/api/v1/projects/"+P+"/har-http-comparison-imports";
    @TestConfiguration @EnableWebMvc @EnableWebSecurity
    static class WebFixture {
        @Bean HarHttpComparisonImportService service(){return mock(HarHttpComparisonImportService.class);}
        @Bean HarHttpComparisonImportController controller(HarHttpComparisonImportService service){return new HarHttpComparisonImportController(service);}
        @Bean HarHttpComparisonImportAdvice advice(){return new HarHttpComparisonImportAdvice();}
    }
    @Test void priorUploadFamiliesAreNotHandledByHttpComparisonFilter(){
        var filter=new HarHttpComparisonUploadFilter();
        var thisRoute=new org.springframework.mock.web.MockHttpServletRequest("POST",PREVIEW);
        assertFalse(filter.shouldNotFilter(thisRoute));
        assertTrue(new HarVideoResponseUploadFilter().shouldNotFilter(thisRoute));
        assertTrue(new HarImageResponseUploadFilter().shouldNotFilter(thisRoute));
        for(String route:java.util.List.of("har-video-response-import-previews","har-image-response-import-previews","elmo-article-passages-import-previews","elmo-agent-readiness-import-previews","canonry-traffic-events-import-previews","lighthouse-delivery-import-previews","lighthouse-report-import-previews","serp-advanced-import-previews","browser-comparison-import-previews")){
            var request=new org.springframework.mock.web.MockHttpServletRequest("POST","/api/v1/projects/"+P+"/"+route);
            assertTrue(filter.shouldNotFilter(request));
        }
    }
    @Test void rawCaseAndEncodedPathAliasesRejectBeforeBodyRead()throws Exception{
        String rawUuid="abcdefab-cdef-4abc-8def-abcdefabcdef";
        String canonical="/api/v1/projects/"+rawUuid+"/har-http-comparison-import-previews";
        for(String alias:java.util.List.of(
            canonical.replace("har-http-comparison","HAR-HTTP-COMPARISON"),
            canonical.replace("har-http-comparison","HaR%2DHTTP-comparison"),
            canonical.replace(rawUuid,rawUuid.toUpperCase(java.util.Locale.ROOT)),
            canonical.replace("/api/v1/projects/","/API/V1/PROJECTS/"),
            canonical+";alias=unit-only",
            canonical.replace("/har-http","//har-http"),
            canonical.replace(rawUuid,"%61"+rawUuid.substring(1)),
            canonical.replace("/har-http","/./har-http")
        )){
            assertNotEquals(canonical,alias);
            var request=new org.springframework.mock.web.MockHttpServletRequest("POST",alias){
                @Override public jakarta.servlet.ServletInputStream getInputStream(){throw new AssertionError("Rejected alias read request body");}
                @Override public java.io.BufferedReader getReader(){throw new AssertionError("Rejected alias read request body");}
                @Override public String getParameter(String name){throw new AssertionError("Rejected alias read request parameter");}
            };
            request.setContentType("application/json");request.addHeader("X-Workspace-Id",WS.toString());
            var response=new org.springframework.mock.web.MockHttpServletResponse();
            var filter=new HarHttpComparisonUploadFilter();assertFalse(filter.shouldNotFilter(request),alias);
            filter.doFilter(request,response,(req,res)->fail("Rejected alias reached route chain"));
            assertEquals(400,response.getStatus(),alias);assertEquals("no-store",response.getHeader("Cache-Control"));
            var problem=new com.fasterxml.jackson.databind.ObjectMapper().readTree(response.getContentAsString());
            assertEquals(6,problem.size());assertEquals("INVALID_HAR_HTTP_COMPARISON_FORMAT",problem.path("code").asText());
            assertTrue(problem.path("ordinal").isNull());assertFalse(problem.toString().contains("unit-only"));
        }
    }
    @Test void actualSecurityChainRequiresCsrfAndAuthenticatedIdentity()throws Exception{
        try(var context=new AnnotationConfigWebApplicationContext()){
            context.setServletContext(new MockServletContext());context.getEnvironment().setActiveProfiles("test");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("synthetic-test",
                Map.<String,Object>of("ADOPS_DEV_USERNAME","synthetic-owner","ADOPS_DEV_PASSWORD","synthetic-password-for-local-test")));
            context.register(WebFixture.class,SecurityConfig.class);context.refresh();
            var service=context.getBean(HarHttpComparisonImportService.class);
            MockMvc mvc=MockMvcBuilders.webAppContextSetup(context).addFilters(new HarHttpComparisonUploadFilter()).apply(springSecurity()).build();
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString())
                .contentType("application/json").content("{}")).andExpect(status().isForbidden());
            mvc.perform(post(PREVIEW).with(csrf().asHeader()).header("X-Workspace-Id",WS.toString())
                .contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
            mvc.perform(post(IMPORT).with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString())
                .contentType("application/json").content("{}")).andExpect(status().isForbidden());
            verifyNoInteractions(service);
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",WS.toString()).contentType("application/json").content("{}"))
                .andExpect(status().isCreated()).andExpect(header().string("Cache-Control","no-store"));
            verify(service).preview(eq(WS),eq(P),eq("synthetic-owner"),any());
            mvc.perform(post(IMPORT).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",WS.toString()).header("Idempotency-Key","synthetic-idem-123456")
                .contentType("application/json").content("{}")).andExpect(status().isCreated()).andExpect(header().string("Cache-Control","no-store"));
            verify(service).confirm(eq(WS),eq(P),eq("synthetic-owner"),eq("synthetic-idem-123456"),any());
            mvc.perform(get(IMPORT).with(user("synthetic-viewer").roles("VIEWER")).header("X-Workspace-Id",WS.toString()))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"));
            verify(service).history(WS,P,"synthetic-viewer");
            String id="00000000-0000-0000-0000-000000000003";
            mvc.perform(get(PREVIEW+"/"+id).with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString())).andExpect(status().isOk());
            verify(service).getPreview(WS,P,"synthetic-owner",UUID.fromString(id));
            mvc.perform(get(IMPORT+"/"+id).with(user("synthetic-viewer").roles("VIEWER")).header("X-Workspace-Id",WS.toString())).andExpect(status().isOk());
            verify(service).get(WS,P,"synthetic-viewer",UUID.fromString(id));
            clearInvocations(service);
            mvc.perform(get(PREVIEW).with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString())).andExpect(status().isBadRequest());
            mvc.perform(put(IMPORT).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",WS.toString())).andExpect(status().isBadRequest());
            mvc.perform(get(IMPORT).queryParam("x","private-value").with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString())).andExpect(status().isBadRequest());
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",WS.toString())
                .header("Transfer-Encoding","chunked").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",WS.toString())
                .header("Content-Encoding","identity").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",WS.toString())
                .header("Idempotency-Key","synthetic-idem-123456").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",WS.toString())
                .contentType("text/plain").content("{}")).andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.code").value("HAR_HTTP_COMPARISON_MEDIA_UNSUPPORTED"));
            mvc.perform(get(IMPORT).with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString()).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_HAR_HTTP_COMPARISON_HEADERS"));
            mvc.perform(get(IMPORT+"/").with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_HAR_HTTP_COMPARISON_FORMAT"));
            mvc.perform(get(IMPORT).with(user("synthetic-owner").roles("OWNER")).header("X-Workspace-Id",WS.toString(),P.toString()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_HAR_HTTP_COMPARISON_HEADERS"));
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",WS.toString())
                .contentType("application/json").content(" ".repeat(100001))).andExpect(status().isPayloadTooLarge()).andExpect(jsonPath("$.code").value("HAR_HTTP_COMPARISON_FILE_LIMIT"));
            verifyNoInteractions(service);
        }
    }
    @Test void routeProblemIsClosedAndRedactedAndOwnerDenialIsEmpty()throws Exception{
        try(var context=new AnnotationConfigWebApplicationContext()){
            context.setServletContext(new MockServletContext());context.getEnvironment().setActiveProfiles("test");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("synthetic-test",
                Map.<String,Object>of("ADOPS_DEV_USERNAME","synthetic-owner","ADOPS_DEV_PASSWORD","synthetic-password-for-local-test")));
            context.register(WebFixture.class,SecurityConfig.class);context.refresh();
            var service=context.getBean(HarHttpComparisonImportService.class);
            MockMvc mvc=MockMvcBuilders.webAppContextSetup(context).addFilters(new HarHttpComparisonUploadFilter()).apply(springSecurity()).build();
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader())
                .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest()).andExpect(header().string("Cache-Control","no-store"))
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.code").value("INVALID_HAR_HTTP_COMPARISON_HEADERS"))
                .andExpect(jsonPath("$.ordinal").value(org.hamcrest.Matchers.nullValue()));
            verifyNoInteractions(service);
            when(service.get(eq(WS),eq(P),eq("synthetic-viewer"),any())).thenThrow(new HarHttpComparisonImportRepository.Problem(404,"HAR_HTTP_COMPARISON_IMPORT_NOT_FOUND"));
            String detail=IMPORT+"/00000000-0000-0000-0000-000000000003";
            var result=mvc.perform(get(detail).with(user("synthetic-viewer").roles("VIEWER")).header("X-Workspace-Id",WS.toString()))
                .andExpect(status().isNotFound()).andExpect(header().string("Cache-Control","no-store"))
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").value("about:blank")).andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.detail").value("HAR HTTP comparison import resource not found"))
                .andExpect(jsonPath("$.code").value("HAR_HTTP_COMPARISON_IMPORT_NOT_FOUND")).andExpect(jsonPath("$.ordinal").value(org.hamcrest.Matchers.nullValue()))
                .andReturn();
            var body=new com.fasterxml.jackson.databind.ObjectMapper().readTree(result.getResponse().getContentAsString());
            assertEquals(6,body.size());assertFalse(body.has("auditKind"));assertTrue(body.get("ordinal").isNull());assertFalse(body.toString().contains("private-untrusted-lookup"));
            when(service.preview(eq(WS),eq(P),eq("synthetic-viewer"),any())).thenThrow(PlanOnlyProblem.denied());
            mvc.perform(post(PREVIEW).with(user("synthetic-viewer").roles("VIEWER")).with(csrf().asHeader())
                .header("X-Workspace-Id",WS.toString()).contentType("application/json").content("{}"))
                .andExpect(status().isForbidden()).andExpect(header().string("Cache-Control","no-store")).andExpect(content().string(""));
            when(service.confirm(eq(WS),eq(P),eq("synthetic-owner"),anyString(),any()))
                .thenThrow(new HarHttpComparisonImportRepository.Problem(409,"IDEMPOTENCY_CONFLICT"));
            mvc.perform(post(IMPORT).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",WS.toString()).header("Idempotency-Key","synthetic-idem-123456")
                .contentType("application/json").content("{}"))
                .andExpect(status().isConflict()).andExpect(header().string("Cache-Control","no-store"))
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_CONFLICT")).andExpect(jsonPath("$.ordinal").value(org.hamcrest.Matchers.nullValue()));
            when(service.preview(eq(WS),eq(P),eq("synthetic-owner"),any())).thenThrow(new HarHttpComparisonProblem(HarHttpComparisonProblem.Code.INVALID_HAR_HTTP_COMPARISON_REPORT,2));
            mvc.perform(post(PREVIEW).with(user("synthetic-owner").roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",WS.toString()).contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.ordinal").value(2));
            var unknown=new HarHttpComparisonProblem(HarHttpComparisonProblem.Code.INVALID_HAR_HTTP_COMPARISON_REPORT,51).dto();
            assertNull(unknown.ordinal());
            assertNull(new HarHttpComparisonProblem(HarHttpComparisonProblem.Code.INVALID_HAR_HTTP_COMPARISON_SCOPE,2).dto().ordinal());
        }
    }
}
