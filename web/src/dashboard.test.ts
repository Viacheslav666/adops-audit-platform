import {afterEach,describe,expect,it,vi} from 'vitest';
import {ageMs,assembleDashboard,exportDashboard,findings,liveMetrics,loadDashboard,observations,type DashboardLive} from './dashboard';
import {rule} from './test-fixture';
import type {Rule} from './model';
import type {LiveRule,LiveRun,LiveEvidence} from './livePilot';
import type {ImportRun,Receipt} from './crawlseo';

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

