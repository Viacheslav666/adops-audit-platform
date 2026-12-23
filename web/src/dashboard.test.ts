import {afterEach,describe,expect,it,vi} from 'vitest';
import {ageMs,assembleDashboard,exportDashboard,findings,liveMetrics,loadDashboard,observations,type DashboardLive,selectedCanonry,selectedOpenSeo,selectedElmo} from './dashboard';
import {rule} from './test-fixture';
import type {Rule} from './model';
import type {LiveRule,LiveRun,LiveEvidence} from './livePilot';
import type {ImportRun,Receipt} from './crawlseo';
import type {ImportRun as CanonryImport,Receipt as CanonryReceipt} from './canonry';
import type {ImportRun as OpenSeoImport,Receipt as OpenSeoReceipt,SourceEvidence as OpenSeoEvidence} from './openseo';
import type {ImportRun as ElmoImport,Receipt as ElmoReceipt} from './elmo';

const w='10000000-0000-0000-0000-000000000001',p='20000000-0000-0000-0000-000000000001',c='30000000-0000-0000-0000-000000000001',s='40000000-0000-0000-0000-000000000001',pv='50000000-0000-0000-0000-000000000001',co='60000000-0000-0000-0000-000000000001',cv='70000000-0000-0000-0000-000000000001',r='80000000-0000-0000-0000-000000000001',e='90000000-0000-0000-0000-000000000001',i='a0000000-0000-0000-0000-000000000001';
const catalog:Rule[]=['M-01','M-02','M-03','M-04','M-08',...Array.from({length:179},(_,j)=>'X-'+(j+1))].map(id=>({...rule,id,title:'Правило '+id,level:'базовый'}));
const assembledAt='2026-12-23T13:00:00Z';
const pass:LiveRule={ruleId:'M-08',status:'COMPLETED',verdict:'PASS',complete:true,reason:'MISSING_STATUS_CORRECT',reasonCodes:['MISSING_STATUS_CORRECT'],evidenceIds:[e],missingSources:[]};
const skipped:LiveRule={ruleId:'M-03',status:'SKIPPED',verdict:'NO_DATA',complete:false,reason:'LIVE_RULE_UNSUPPORTED',reasonCodes:['LIVE_RULE_UNSUPPORTED'],evidenceIds:[],missingSources:[]};
const observation:LiveEvidence={evidenceId:e,ruleId:'M-08',source:'HTTP',observedAt:'2026-12-23T12:32:01Z',fetchedAt:'2026-12-23T12:32:02Z',artifactSha256:'c'.repeat(64),artifactType:'JSON',artifactBytes:256,normalizerRevision:'http-live-m08-v1'};
const run:LiveRun={quotaRevision:'live-http-pilot-v1',runId:r,projectId:p,status:'COMPLETED_PARTIAL',createdAt:'2026-12-23T12:32:00Z',configVersionId:cv,catalogVersionId:'2026-12-23-v1',selected:2,executionCounts:{COMPLETED:1,SKIPPED:1},verdictCounts:{PASS:1,FAIL:0,PARTIAL:0,NO_DATA:1,NOT_APPLICABLE:0,MANUAL_REVIEW:0},executionMode:'LIVE_HTTP_ONLY',informative:1,coverage:{numerator:1,denominator:2,value:0.5},quality:1,consentId:co,previewId:pv,scopeVersionId:s,supportedRuleIds:['M-08'],unsupportedRuleIds:['M-03']};
const live:DashboardLive={run,rules:[pass,skipped],evidence:[observation]};
const issue={severity:'CRITICAL' as const,type:'BROKEN_LINK' as const,urlSha256:'d'.repeat(64),sameDomain:true};
const receipt:Receipt={fetchedAt:'2026-12-23T12:20:02Z',crawlStartedAt:'2026-12-22T11:00:00Z',crawlFinishedAt:'2026-12-22T11:30:00Z',pagesFound:42,providerIssuesFound:7,healthScore:88,visibleTotal:2,bySeverity:{CRITICAL:2,WARNING:0,INFO:0},noindexPages:5,noindexWarning:null,requestedLimit:500,coverage:'COMPLETE_VISIBLE_ISSUE_LIST',issues:[issue,issue],rawResponseSha256:'e'.repeat(64),rawResponseBytes:2048,normalizerRevision:'crawlseo-issues-v1'};
const provider:ImportRun={importId:i,projectId:p,connectorId:c,configVersionId:cv,siteId:'site_123',expectedDomain:'example.com',bindingRevision:'f'.repeat(64),crawlId:'crawl_456',sourceVersion:'v0.4.0',status:'COMPLETED',createdAt:'2026-12-23T12:20:00Z',startedAt:'2026-12-23T12:20:01Z',finishedAt:'2026-12-23T12:20:03Z',reason:null,authorizesMetricPass:false,result:receipt};
const json=(data:unknown,status=200)=>new Response(JSON.stringify(data),{status,headers:{'content-type':'application/json'}});
const signal=new AbortController().signal;
afterEach(()=>vi.unstubAllGlobals());
describe('S4a in-memory exact dashboard, no new audit or provider requests',()=>{
 it('empty and single-source snapshots have null missing data; never combine provider health into quality',()=>{
  const empty=assembleDashboard(p,catalog,null,null,assembledAt);expect(empty).toEqual({schemaVersion:'adops-dashboard-v1',projectId:p,assembledAt,live:null,crawlseo:null,catalogVersion:'2026-12-23-v1',comparison:'EMPTY'});
  const local=assembleDashboard(p,catalog,live,null,assembledAt);expect(local.comparison).toBe('SINGLE_SOURCE');expect(local.crawlseo).toBeNull();expect(liveMetrics(local.live!)).toMatchObject({selected:2,catalogTotal:184,coverageNumerator:1,coverageDenominator:2,coverage:0.5,completePass:1,quality:1,noData:1});
  const onlyProvider=assembleDashboard(p,catalog,null,provider,assembledAt);expect(onlyProvider.live).toBeNull();expect(onlyProvider.crawlseo?.import.result?.healthScore).toBe(88);
  const noneScore=assembleDashboard(p,catalog,null,{...provider,result:{...receipt,healthScore:null}},assembledAt);expect(noneScore.crawlseo?.import.result?.healthScore).toBeNull()
 });
 it('historical config mismatch is side-by-side, exact frozen snapshot exported without mutating sources or filters',()=>{
  const same=assembleDashboard(p,catalog,live,provider,assembledAt);expect(same.comparison).toBe('SAME_CONFIG');
  const snapshot=assembleDashboard(p,catalog,live,{...provider,configVersionId:c},assembledAt);expect(snapshot.comparison).toBe('DIFFERENT_CONFIG');expect(Object.isFrozen(snapshot)).toBe(true);expect(Object.isFrozen(snapshot.live?.rules)).toBe(true);expect(Object.isFrozen(snapshot.crawlseo?.import.result?.issues)).toBe(true);
  const bytes=exportDashboard(snapshot);expect(JSON.parse(bytes)).toEqual(snapshot);
  const rows=findings(snapshot,catalog);expect(rows.map(f=>f.id)).toEqual(['live:'+r+':M-08','live:'+r+':M-03','crawlseo:'+i+':1','crawlseo:'+i+':2']);expect(rows.filter(f=>f.source==='CRAWLSEO')).toHaveLength(2);expect(rows[0]?.level).toBe('базовый');expect(rows[2]?.level).toBe('CRITICAL');
  rows.filter(f=>f.source==='CRAWLSEO');expect(exportDashboard(snapshot)).toBe(bytes);expect(observations(snapshot.live!)).toEqual({first:observation.observedAt,last:observation.observedAt});expect(ageMs(assembledAt,observation.observedAt)).toBe(1679000)
 });
 it('v2 shared evidence, N/A denominator and known incomplete FAIL do not become informative or quality',()=>{
  const v2run:LiveRun={...run,quotaRevision:'live-http-audit-v2',selected:4,supportedRuleIds:['M-01','M-02','M-04'],unsupportedRuleIds:['M-03'],executionCounts:{COMPLETED:3,SKIPPED:1},verdictCounts:{PASS:0,FAIL:1,PARTIAL:1,NO_DATA:1,NOT_APPLICABLE:1,MANUAL_REVIEW:0},informative:0,coverage:{numerator:0,denominator:3,value:0},quality:null};
  const knownFail:LiveRule={...pass,ruleId:'M-01',verdict:'FAIL',complete:false,reason:'INCOMPLETE',reasonCodes:['INCOMPLETE']};
  const partial:LiveRule={...pass,ruleId:'M-02',verdict:'PARTIAL',complete:false,reason:'SOURCE_MISSING',reasonCodes:['SOURCE_MISSING'],missingSources:['CANONRY']};
  const na:LiveRule={...pass,ruleId:'M-04',verdict:'NOT_APPLICABLE',reason:'NO_LEGACY_ALIAS_POLICY',reasonCodes:['NO_LEGACY_ALIAS_POLICY'],evidenceIds:[]};
  const shared:LiveEvidence={...observation,ruleId:'M-01',ruleIds:['M-01','M-02'],normalizerRevision:'acquired-audit-v1'};
  const snap=assembleDashboard(p,catalog,{run:v2run,rules:[knownFail,partial,na,skipped],evidence:[shared]},null,assembledAt);
  expect(liveMetrics(snap.live!)).toMatchObject({selected:4,coverageDenominator:3,informative:0,quality:null,incompleteFail:1,partial:1,notApplicable:1,noData:1});
  expect(()=>assembleDashboard(p,catalog,{run:v2run,rules:[knownFail,partial,na,skipped],evidence:[{...shared,ruleIds:['M-01']}]},null,assembledAt)).toThrow()
 });
 it('fails closed on active, cross-project and inconsistent counts/receipt/result',()=>{
  expect(()=>assembleDashboard(p,catalog,{...live,run:{...run,projectId:w}},null,assembledAt)).toThrow();
  expect(()=>assembleDashboard(p,catalog,{...live,run:{...run,status:'RUNNING'}},null,assembledAt)).toThrow();
  expect(()=>assembleDashboard(p,catalog,{...live,run:{...run,quality:0}},null,assembledAt)).toThrow();
  expect(()=>assembleDashboard(p,catalog,{...live,evidence:[]},null,assembledAt)).toThrow();
  expect(()=>assembleDashboard(p,catalog,null,{...provider,projectId:w},assembledAt)).toThrow();
  expect(()=>assembleDashboard(p,catalog,null,{...provider,status:'FAILED',result:null,reason:'SOURCE_UNAVAILABLE'},assembledAt)).toThrow();
  expect(()=>assembleDashboard(p,catalog,null,{...provider,result:{...receipt,visibleTotal:99}},assembledAt)).toThrow();
  expect(()=>assembleDashboard(p,catalog.slice(1),null,null,assembledAt)).toThrow()
 });
 it('loads exact selected public IDs by existing same-origin read-only endpoints, no live launch or provider network',async()=>{
  const path='/api/v1/projects/'+p;
  const f=vi.fn().mockImplementation((input:string,_options?:RequestInit)=>Promise.resolve(json(input===path+'/live-runs/'+r?run:input===path+'/live-runs/'+r+'/rules'?{items:[pass,skipped],total:2}:input===path+'/live-runs/'+r+'/evidence'?{items:[observation],total:1}:input===path+'/crawlseo-imports/'+i?provider:null)));
  vi.stubGlobal('fetch',f);
  await expect(loadDashboard(w,p,catalog,'not-a-uuid',null,signal)).rejects.toThrow();expect(f).not.toHaveBeenCalled();
  const snapshot=await loadDashboard(w,p,catalog,r,i,signal);expect(snapshot.comparison).toBe('SAME_CONFIG');expect(snapshot.live?.run.runId).toBe(r);expect(snapshot.crawlseo?.import.importId).toBe(i);
  expect(new Set(f.mock.calls.map(x=>x[0]))).toEqual(new Set([path+'/live-runs/'+r,path+'/live-runs/'+r+'/rules',path+'/live-runs/'+r+'/evidence',path+'/crawlseo-imports/'+i]));expect(f.mock.calls).toHaveLength(4);
  for(const args of f.mock.calls){const opts=args[1] as RequestInit;expect(opts.method??'GET').toBe('GET');expect(new Headers(opts.headers).get('X-Workspace-Id')).toBe(w)}
 })
});


const canonryReceipt:CanonryReceipt={fetchedAt:'2026-12-23T12:20:02Z',runStatus:'PARTIAL',score:{hasData:true,aggregateScore:82.5,auditedAt:'2026-12-22T11:00:00Z',pagesDiscovered:12,pagesAudited:3,pagesSkipped:4,pagesErrored:1,historicalDomainVerified:true},crawl:{hasCrawlData:true,complete:false,termination:'limit',detailsAvailable:true,schemaVersion:'1',engineVersion:'1',pagesDiscovered:12,pagesFetched:4,pagesEligible:3,findings:2,inventoryTotal:null},pageCoverage:{state:'UNAVAILABLE',total:1,returned:1},pages:[{nodeKeySha256:'a'.repeat(64),urlSha256:'b'.repeat(64),sameDomain:false,fetchState:'fetched',httpStatus:200,indexabilityState:'unknown',auditState:'audited',auditScore:82.5,inventoryEligible:false,healthState:'unknown',healthReason:null,canonicalSameUrl:null}],issueListCoverage:{state:'COMPLETE_RETAINED',total:1,returned:1},issueCoverage:{state:'PARTIAL',pageFindings:'PARTIAL',crossPage:'UNAVAILABLE',auditedPages:3,pagesWithFindingEvidence:1,pagesWithoutFindingEvidence:2,omittedFindings:1,attemptIdSha256:'a'.repeat(64),observedAt:'2026-12-22T11:00:00Z'},issues:[{idSha256:'a'.repeat(64),stableIdentity:false,code:'READINESS',source:'PAGE_FINDING',severity:null,factorId:null,findingType:'TIMEOUT',disposition:'UNVERIFIED',affectedPages:1,exampleUrlSha256:['a'.repeat(64)],examplesTruncated:false}],sources:(['PROJECT','SCORE','CRAWL','PAGES','ISSUES','PROJECT_RECHECK'] as const).map(endpoint=>({endpoint,requestSha256:'a'.repeat(64),rawResponseSha256:'a'.repeat(64),rawResponseBytes:100,fetchedAt:'2026-12-23T12:20:02Z'})),normalizerRevision:'canonry-readiness-v1'};
const canonryId='b0000000-0000-0000-0000-000000000001';
const canonry:CanonryImport={importId:canonryId,projectId:p,connectorId:c,configVersionId:cv,providerProjectId:'project-1',providerProjectName:'project-name',expectedDomain:'example.com',bindingRevision:'a'.repeat(64),providerRunId:'run_1',sourceVersion:'v7.200.0',status:'COMPLETED',createdAt:'2026-12-23T12:20:00Z',startedAt:'2026-12-23T12:20:01Z',finishedAt:'2026-12-23T12:20:03Z',reason:null,authorizesMetricPass:false,result:canonryReceipt};
describe('S4b optional exact stored Canonry source',()=>{
 it('v1 export remains byte-identical with omitted or null Canonry; no automatic schema upgrade',()=>{
  const legacy=assembleDashboard(p,catalog,live,provider,assembledAt);
  expect(exportDashboard(legacy)).toBe(JSON.stringify({schemaVersion:'adops-dashboard-v1',projectId:p,assembledAt,live:legacy.live,crawlseo:legacy.crawlseo,catalogVersion:'2026-12-23-v1',comparison:'SAME_CONFIG'},null,2));
  expect(exportDashboard(assembleDashboard(p,catalog,live,provider,assembledAt,null))).toBe(exportDashboard(legacy));expect(selectedCanonry(legacy)).toBeNull()
 });
 it('v2 exact immutable all-three snapshot, independent scores and stable unclassified Canonry finding',()=>{
  const snapshot=assembleDashboard(p,catalog,live,provider,assembledAt,canonry);expect(snapshot.schemaVersion).toBe('adops-dashboard-v2');expect(snapshot.comparison).toBe('SAME_CONFIG');expect(selectedCanonry(snapshot)).toEqual(canonry);
  expect(Object.isFrozen(selectedCanonry(snapshot)?.result?.sources)).toBe(true);
  expect(liveMetrics(snapshot.live!).quality).toBe(1);expect(snapshot.crawlseo?.import.result?.healthScore).toBe(88);expect(selectedCanonry(snapshot)?.result?.score.aggregateScore).toBe(82.5);
  const bytes=exportDashboard(snapshot);expect(JSON.parse(bytes)).toEqual({...snapshot,canonry:{import:canonry}});
  const rows=findings(snapshot,catalog);expect(rows).toHaveLength(5);expect(rows.find(f=>f.source==='CANONRY')).toMatchObject({id:'canonry:'+canonryId+':'+canonryReceipt.issues[0]?.idSha256,source:'CANONRY',status:'UNVERIFIED',level:'UNCLASSIFIED'});
  expect(exportDashboard(snapshot)).toBe(bytes);
  expect(assembleDashboard(p,catalog,live,provider,assembledAt,{...canonry,configVersionId:c}).comparison).toBe('DIFFERENT_CONFIG');
  expect(assembleDashboard(p,catalog,null,provider,assembledAt,{...canonry,configVersionId:c}).comparison).toBe('DIFFERENT_CONFIG');
  expect(assembleDashboard(p,catalog,null,null,assembledAt,canonry).comparison).toBe('SINGLE_SOURCE')
 });
 it('legacy unverified score remains null and no fabricated empty page/issue evidence; failed/foreign/malformed source rejects entire snapshot',()=>{
  const legacy:CanonryReceipt={...canonryReceipt,score:{hasData:true,aggregateScore:null,auditedAt:'2026-12-22T11:00:00Z',pagesDiscovered:0,pagesAudited:0,pagesSkipped:0,pagesErrored:0,historicalDomainVerified:false},crawl:{hasCrawlData:false,complete:false,termination:null,detailsAvailable:false,schemaVersion:null,engineVersion:null,pagesDiscovered:0,pagesFetched:0,pagesEligible:0,findings:0,inventoryTotal:null},pages:[],issues:[],pageCoverage:{state:'UNAVAILABLE',total:null,returned:0},issueListCoverage:{state:'UNAVAILABLE',total:null,returned:0},issueCoverage:null,sources:canonryReceipt.sources.filter(s=>!['PAGES','ISSUES'].includes(s.endpoint))};
  const source=selectedCanonry(assembleDashboard(p,catalog,null,null,assembledAt,{...canonry,result:legacy}));expect(source?.result?.score.aggregateScore).toBeNull();expect(source?.result?.pageCoverage.total).toBeNull();expect(source?.result?.issueCoverage).toBeNull();
  expect(()=>assembleDashboard(p,catalog,live,provider,assembledAt,{...canonry,status:'FAILED',result:null,reason:'AUTH_DENIED'})).toThrow();
  expect(()=>assembleDashboard(p,catalog,live,provider,assembledAt,{...canonry,projectId:w})).toThrow();
  expect(()=>assembleDashboard(p,catalog,live,provider,assembledAt,{...canonry,result:{...canonryReceipt,issueCoverage:{...canonryReceipt.issueCoverage!,pagesWithoutFindingEvidence:9}}})).toThrow()
 });
 it('only explicit exact Canonry GET and all-or-nothing snapshot; bad UUID rejected before request',async()=>{
  const path='/api/v1/projects/'+p;
  const f=vi.fn().mockImplementation((input:string,_opts?:RequestInit)=>Promise.resolve(json(input===path+'/canonry-imports/'+canonryId?canonry:input===path+'/crawlseo-imports/'+i?provider:null)));vi.stubGlobal('fetch',f);
  await expect(loadDashboard(w,p,catalog,null,i,signal,'bad')).rejects.toThrow();expect(f).not.toHaveBeenCalled();
  const result=await loadDashboard(w,p,catalog,null,i,signal,canonryId);expect(result.schemaVersion).toBe('adops-dashboard-v2');expect(f.mock.calls.map(x=>x[0])).toEqual([path+'/crawlseo-imports/'+i,path+'/canonry-imports/'+canonryId]);for(const args of f.mock.calls){const opts=args[1] as RequestInit;expect(opts.method??'GET').toBe('GET');expect(new Headers(opts.headers).get('X-Workspace-Id')).toBe(w)}
  f.mockImplementation((input:string)=>Promise.resolve(json(input===path+'/canonry-imports/'+canonryId?{...canonry,importId:c}:provider)));
  await expect(loadDashboard(w,p,catalog,null,i,signal,canonryId)).rejects.toThrow()
 })
});

const elmoRunId='c0000000-0000-0000-0000-000000000001';
function openSources(page:number,issue:number):OpenSeoEvidence[]{return (['LIST',...Array(page).fill('PAGES'),...Array(issue).fill('ISSUES'),'RECHECK'] as OpenSeoEvidence['phase'][]).map((phase,i)=>({phase,ordinal:i+1,tool:phase==='PAGES'?'GET_AUDIT_PAGES':phase==='ISSUES'?'GET_AUDIT_ISSUES':'LIST_SITE_AUDITS',requestSha256:'a'.repeat(64),rawResponseSha256:'a'.repeat(64),rawResponseBytes:100,fetchedAt:'2026-12-23T12:20:02Z'}))}
const duplicate={issueType:'missing-title',severity:'WARNING' as const,urlSha256:'a'.repeat(64),sameDomain:true};
const openReceipt:OpenSeoReceipt={metadata:{auditId:'audit_1',startUrlSha256:'a'.repeat(64),status:'COMPLETED',trigger:'manual',scheduledFor:null,startedAt:'2026-12-22T11:00:00Z',completedAt:'2026-12-22T11:20:00Z',pagesCrawled:4,pagesTotal:12,ranLighthouse:false,renderedJavaScript:true},auditCoverage:'COMPLETED_CRAWL_STOP',crawlStopTypes:['crawl-page-limit'],pagesCoverage:{state:'COMPLETE_RETAINED',total:1,returned:1},pages:[{idSha256:'a'.repeat(64),urlSha256:'a'.repeat(64),sameDomain:false,statusCode:403,fetchClass:'BLOCKED',indexable:true,crawlDepth:null,inSitemap:false,wordCount:0,h1Count:0,imagesTotal:3,imagesMissingAlt:1,internalLinks:0,responseTimeMs:null,missingTitle:true,hasTitle:null,hasMetaDescription:null}],issuesCoverage:{state:'COMPLETE_RETAINED',total:3,returned:3},summary:[{issueType:'crawl-page-limit',severity:'INFO',count:1},{issueType:'missing-title',severity:'CRITICAL',count:2}],issues:[{issueType:'crawl-page-limit',severity:'INFO',urlSha256:'a'.repeat(64),sameDomain:true},duplicate,duplicate],sources:openSources(1,1),normalizerRevision:'openseo-stored-audit-v1'};
const citation={urlSha256:'a'.repeat(64),domainSha256:'b'.repeat(64),sameDomain:true,citationIndex:2,titlePresent:false};
const elmoReceipt:ElmoReceipt={observation:{providerRunId:elmoRunId,observedAt:'2026-12-23T11:00:00Z',ageSeconds:4802,model:null,modelSha256:'a'.repeat(64),provider:null,providerSha256:null,webSearchEnabled:true,country:null,brandMentioned:false,competitorsMentionedSha256:['a'.repeat(64),'a'.repeat(64)],judgeState:'UNAVAILABLE_LEGACY',brandAssessment:null,competitorAssessments:[],answerState:'NO_EXTRACTED_TEXT',answerSha256:null,answerChars:null,webQueriesSha256:['a'.repeat(64),'a'.repeat(64)],citations:[citation,citation]},sources:(['ME','BRAND','RUN','BRAND_RECHECK'] as const).map(endpoint=>({endpoint,requestSha256:'a'.repeat(64),rawResponseSha256:'a'.repeat(64),rawResponseBytes:100,fetchedAt:'2026-12-23T12:20:02Z'})),normalizerRevision:'elmo-run-v2-relative-sha',historicalBrandDomainVerified:false,sampleCoverageKnown:false,language:null};
const openId='d0000000-0000-0000-0000-000000000001',elmoId='e0000000-0000-0000-0000-000000000001';
const openseo:OpenSeoImport={importId:openId,projectId:p,connectorId:c,configVersionId:cv,providerProjectId:'project-1',providerAuditId:'audit_1',expectedDomain:'example.com',bindingRevision:'a'.repeat(64),sourceVersion:'v0.1.37',status:'COMPLETED',createdAt:'2026-12-23T12:20:00Z',startedAt:'2026-12-23T12:20:01Z',finishedAt:'2026-12-23T12:20:03Z',reason:null,authorizesMetricPass:false,result:openReceipt};
const elmo:ElmoImport={importId:elmoId,projectId:p,connectorId:c,configVersionId:cv,providerOrganizationId:'org-1',providerBrandId:'brand-1',providerPromptId:s,providerRunId:elmoRunId,expectedDomain:'example.com',bindingRevision:'a'.repeat(64),sourceVersion:'v0.8.2',status:'COMPLETED',createdAt:'2026-12-23T12:20:00Z',startedAt:'2026-12-23T12:20:01Z',finishedAt:'2026-12-23T12:20:03Z',reason:null,authorizesMetricPass:false,result:elmoReceipt};
describe('S4c optional stored OpenSEO and single Elmo observation; v3 only with new sources',()=>{
 it('exact v1/v2 shape and bytes with neither new source; no new fields when absent',()=>{const v1=assembleDashboard(p,catalog,live,provider,assembledAt);const v2=assembleDashboard(p,catalog,live,provider,assembledAt,canonry);expect(exportDashboard(v2)).toBe(JSON.stringify({...v1,schemaVersion:'adops-dashboard-v2',canonry:{import:canonry}},null,2));expect(exportDashboard(assembleDashboard(p,catalog,live,provider,assembledAt,canonry,null,null))).toBe(exportDashboard(v2));expect(exportDashboard(assembleDashboard(p,catalog,live,provider,assembledAt,null,null,null))).toBe(exportDashboard(v1));expect(selectedOpenSeo(v2)).toBeNull();expect(selectedElmo(v1)).toBeNull()});
 it('v3 exact frozen all five source DTOs and config comparison, known null and no fabricated metric',()=>{const v3=assembleDashboard(p,catalog,live,provider,assembledAt,canonry,openseo,elmo);expect(v3.schemaVersion).toBe('adops-dashboard-v3');expect(v3.comparison).toBe('SAME_CONFIG');expect(selectedOpenSeo(v3)).toEqual(openseo);expect(selectedElmo(v3)).toEqual(elmo);expect(Object.isFrozen(selectedElmo(v3)?.result?.observation.citations)).toBe(true);expect(JSON.parse(exportDashboard(v3))).toEqual({...v3,canonry:{import:canonry},openseo:{import:openseo},elmo:{import:elmo}});expect(liveMetrics(v3.live!).quality).toBe(1);expect(v3.crawlseo?.import.result?.healthScore).toBe(88);expect(selectedCanonry(v3)?.result?.score.aggregateScore).toBe(82.5);expect(selectedElmo(v3)?.result?.observation.model).toBeNull();expect(selectedElmo(v3)?.result?.sampleCoverageKnown).toBe(false);expect(selectedElmo(v3)?.result?.historicalBrandDomainVerified).toBe(false);expect(selectedElmo(v3)?.result?.language).toBeNull();expect(assembleDashboard(p,catalog,live,provider,assembledAt,canonry,openseo,{...elmo,configVersionId:c}).comparison).toBe('DIFFERENT_CONFIG');const single=assembleDashboard(p,catalog,null,null,assembledAt,null,null,elmo);expect(single).toMatchObject({schemaVersion:'adops-dashboard-v3',comparison:'SINGLE_SOURCE',canonry:null,openseo:null});expect(selectedElmo(single)).toEqual(elmo)});
 it('OpenSEO duplicate occurrences have stable ordinals; Elmo yields only one observation not 2 citations or defect/metric rows',()=>{const snap=assembleDashboard(p,catalog,null,null,assembledAt,null,openseo,elmo),rows=findings(snap,catalog);expect(rows.map(x=>x.id)).toEqual(['openseo:'+openId+':1','openseo:'+openId+':2','openseo:'+openId+':3','elmo:'+elmoId+':'+elmoRunId]);expect(rows[1]).toMatchObject({source:'OPENSEO',issue:duplicate,ordinal:2});expect(rows[2]).toMatchObject({source:'OPENSEO',issue:duplicate,ordinal:3});expect(rows[3]).toMatchObject({source:'ELMO',status:'OBSERVATION',level:'UNCLASSIFIED'});expect(rows.filter(x=>x.source==='ELMO')).toHaveLength(1);expect(selectedElmo(snap)?.result?.observation.citations).toHaveLength(2);expect(selectedOpenSeo(snap)?.result?.auditCoverage).toBe('COMPLETED_CRAWL_STOP')});
 it('malformed/cross-project/nonterminal selected source rejects whole snapshot',()=>{expect(()=>assembleDashboard(p,catalog,live,provider,assembledAt,canonry,{...openseo,projectId:w},elmo)).toThrow();expect(()=>assembleDashboard(p,catalog,live,provider,assembledAt,canonry,openseo,{...elmo,result:{...elmoReceipt,sampleCoverageKnown:true} as unknown as ElmoReceipt})).toThrow();expect(()=>assembleDashboard(p,catalog,live,provider,assembledAt,canonry,{...openseo,status:'FAILED',result:null,reason:'AUDIT_NOT_COMPLETED'},elmo)).toThrow()});
 it('only explicit exact same-origin GETs, all IDs validated first, wrong identity fails closed',async()=>{const path='/api/v1/projects/'+p;const f=vi.fn().mockImplementation((input:string,_opts?:RequestInit)=>Promise.resolve(json(input===path+'/openseo-imports/'+openId?openseo:input===path+'/elmo-imports/'+elmoId?elmo:null)));vi.stubGlobal('fetch',f);
 await expect(loadDashboard(w,p,catalog,null,null,signal,null,openId,'bad')).rejects.toThrow();expect(f).not.toHaveBeenCalled();const snap=await loadDashboard(w,p,catalog,null,null,signal,null,openId,elmoId);expect(snap.schemaVersion).toBe('adops-dashboard-v3');expect(f.mock.calls.map(x=>x[0])).toEqual([path+'/openseo-imports/'+openId,path+'/elmo-imports/'+elmoId]);for(const args of f.mock.calls){const opts=args[1] as RequestInit;expect(opts.method??'GET').toBe('GET');expect(new Headers(opts.headers).get('X-Workspace-Id')).toBe(w)}
 f.mockImplementation((input:string)=>Promise.resolve(json(input===path+'/openseo-imports/'+openId?{...openseo,importId:c}:elmo)));await expect(loadDashboard(w,p,catalog,null,null,signal,null,openId,elmoId)).rejects.toThrow()})
});

