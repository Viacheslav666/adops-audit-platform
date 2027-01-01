import {describe,it,expect,vi} from 'vitest';
import {createElement} from 'react';
import {renderToStaticMarkup} from 'react-dom/server';
import {N12PairsView} from './N12PairsView';
import {n12Absent,n12Scope,n12Period,n12Filters,n12Stale,n12Empty,n12Positive,n12GscKind,n12OpenKind,n12MissingFor,verifyCurrentN12Sources} from './storedN12';
import {n12PriorSelections,parsePlan,parseRule,parseEvidenceForPlan,validateSnapshot,planRequest,evaluatorForPlan,evaluatorV40,loadStored,savePending,recoverPending,storedSourcesV39,supportedStoredRulesV37,type ManualSourceSnapshot,type ProviderSourceSnapshot,type StoredEvidence,type StoredRule,type StoredPlan,type SourceSelection} from './storedImport';
import {featureRun,fw,fp,fc,fh} from './storedSerpFeatureBlock.testFixtures';
import {uid,pageSelection,querySelection} from './storedGscAiPage.testFixtures';
import {ids as oldIds,page as p0,open,openSelection,plan as f09Plan,pair as f09Pair,rule as f09Rule} from './storedF09.testFixtures';
import {f09Positive} from './storedF09';
import {aiPageScope,aiPageMissingFor} from './storedGscAiPage';
import {loadDashboard,exportDashboard} from './dashboard';
import {StoredEvidenceFooter,definiteNoStoredPanelFailure} from './StoredImportPanel';
import {catalogFixture} from './test-fixture';
import {ApiError} from './api';
import type {ImportRun as GscImportRun} from './gscManual';
import type {ImportRun as OpenImportRun} from './openseo';
const ids=['N-12','N-09','M-24','M-X3','S-07','S-17',...oldIds],page:ManualSourceSnapshot={...p0,startDate:'2026-09-24'};
function plan(s:ManualSourceSnapshot=page,o:ProviderSourceSnapshot=open):StoredPlan{return {...f09Plan(s,o),evaluatorRevision:evaluatorV40,ruleIds:['N-12'],supportedRuleIds:['N-12']}}
function pair(n:number,m:number):[StoredEvidence,StoredEvidence]{return [{evidenceId:uid(5000+n),source:'GSC_PAGE_CSV',importId:page.importId,normalizedSha256:page.normalizedSha256,kind:n12GscKind,ordinal:n,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',gscN12PageRow:{pageOrdinal:n,openSeoPageOrdinal:m,impressions:n%3===0?Number.MAX_SAFE_INTEGER:null,impressionsZeroEncoded:n%3===1,clicks:null,clicksZeroEncoded:true,ownerDeclaredFilterFree:true,startDate:page.startDate,endDate:page.endDate,reportEndAt:'2026-12-23T08:00:00Z'}},{evidenceId:uid(7000+m),source:'OPENSEO',importId:open.importId,normalizedSha256:open.normalizedSha256,kind:n12OpenKind,ordinal:m,openSeoN12PageRow:{pageOrdinal:m,gscPageOrdinal:n,statusCode:200,fetchClass:'OK',sameDomain:true,providerReportedIndexable:true,auditCompletedAt:'2026-12-22T12:00:00.1234Z'}}]}
function rule(reason:string,pairs=0,evidence:StoredEvidence[]=[],extra?:string[]):StoredRule{return {ruleId:'N-12',status:'COMPLETED',verdict:pairs?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources:n12MissingFor(reason,extra),evidenceIds:evidence.map(e=>e.evidenceId),matchedEvidenceCount:pairs*2,omittedEvidenceCount:pairs*2-evidence.length}}
const good=(f:()=>unknown)=>{try{f();return true}catch{return false}};
describe('V083 retained encoded-zero N12 pairs',()=>{
 it('exact 50 logical /100 physical prefix, both marker/null states and reverse OpenSEO ordinals',()=>{
  for(const total of [1,49,50,51,500]){const p=plan(),e=Array.from({length:Math.min(50,total)},(_,i)=>pair(i*2+1,500-i)).flat(),r=rule(n12Positive,total,e),run=featureRun(p,[r]);expect(parsePlan(p,fp,ids)).toEqual(p);expect(parseRule(r,ids,evaluatorV40)).toEqual(r);expect(validateSnapshot(run,p,[r],e)).toEqual({run,plan:p,rules:[r],evidence:e});expect(()=>validateSnapshot(run,p,[{...r,matchedEvidenceCount:r.matchedEvidenceCount+1}],e)).toThrow();expect(()=>validateSnapshot(run,p,[{...r,evidenceIds:[...r.evidenceIds].reverse()}],e)).toThrow();if(total>1){const swapped=[...r.evidenceIds];[swapped[1],swapped[3]]=[swapped[3]!,swapped[1]!];expect(()=>validateSnapshot(run,p,[{...r,evidenceIds:swapped}],e)).toThrow()}}
 });
 it('closed typed fields, marker ambiguity and exact represented microseconds',()=>{
  const p=plan(),[g,o]=pair(1,7);expect(parseEvidenceForPlan(g,p)).toEqual(g);expect(parseEvidenceForPlan(o,p)).toEqual(o);
  for(const patch of [{pageOrdinal:0},{pageOrdinal:1001},{pageOrdinal:3},{openSeoPageOrdinal:501},{clicks:0},{clicks:1},{clicksZeroEncoded:false},{ownerDeclaredFilterFree:false},{impressions:0},{impressions:1},{impressions:1.5},{impressions:Number.MAX_SAFE_INTEGER+1},{impressionsZeroEncoded:null},{position:null},{startDate:'2026-09-25'},{reportEndAt:'2026-12-23T08:00:00.000000Z'},{urlSha256:fh}])expect(()=>parseEvidenceForPlan({...g,gscN12PageRow:{...g.gscN12PageRow,...patch}},p)).toThrow();
  for(const patch of [{gscPageOrdinal:0},{pageOrdinal:501},{statusCode:301},{fetchClass:'FAILED'},{sameDomain:false},{providerReportedIndexable:false},{auditCompletedAt:'2026-12-22T12:00:00.123401Z'},{urlSha256:fh}])expect(()=>parseEvidenceForPlan({...o,openSeoN12PageRow:{...o.openSeoN12PageRow,...patch}},p)).toThrow();
  for(const patch of [{source:'OPENSEO'},{kind:'PAGE'},{normalizedSha256:fh},{importId:open.importId},{ordinal:2},{openSeoN12PageRow:o.openSeoN12PageRow}])expect(()=>parseEvidenceForPlan({...g,...patch},p)).toThrow();
  expect(()=>parseEvidenceForPlan({...o,sourceTrust:'OWNER_UPLOADED_UNVERIFIED'},p)).toThrow();expect(()=>parseEvidenceForPlan(g,f09Plan())).toThrow();expect(()=>parseRule({...rule(n12Empty),authorizesMetricPass:false},ids,evaluatorV40)).toThrow()
 });
 it('known-only reason precedence permits hidden filters before stale, never before scope/period',()=>{
  const staleOpen={...open,observationAt:'2026-10-22T12:00:00.123400Z',freshness:'STALE'} as ProviderSourceSnapshot;
  for(const [p,reason,extra] of [[plan({...page,scope:'GENERATIVE_AI'}),n12Scope,undefined],[plan({...page,ownerDeclaredFinal:false}),n12Period,undefined],[plan({...page,startDate:'2026-09-25'}),n12Period,undefined],[plan(page,staleOpen),n12Stale,['FRESH_OPENSEO_AUDIT']],[plan(page,staleOpen),n12Filters,undefined],[plan(),n12Filters,undefined],[plan(),n12Empty,undefined]] as const){const r=rule(reason,0,[],extra?[...extra]:undefined);expect(validateSnapshot(featureRun(p,[r]),p,[r],[]).rules).toEqual([r]);if(reason!==n12Empty&&(reason!==n12Filters||p.sources.some(s=>s.freshness!=='FRESH')))expect(()=>validateSnapshot(featureRun(p,[r]),p,[rule(n12Empty)],[])).toThrow();if(reason===n12Scope||reason===n12Period)expect(()=>validateSnapshot(featureRun(p,[r]),p,[rule(n12Filters)],[])).toThrow()}
  const p={...plan(),ruleIds:['N-12','S-06'],supportedRuleIds:['N-12','S-06'],sources:[page]},r=rule(n12Absent,0,[],['OWNER_SELECTED_OPENSEO_AUDIT']),s:StoredRule={ruleId:'S-06',status:'COMPLETED',verdict:'NO_DATA',complete:false,reasonCodes:[aiPageScope],missingSources:aiPageMissingFor(aiPageScope),evidenceIds:[],matchedEvidenceCount:0,omittedEvidenceCount:0,authorizesMetricPass:false};expect(validateSnapshot(featureRun(p,[r,s]),p,[r,s],[]).rules).toEqual([r,s]);expect(()=>validateSnapshot(featureRun(p,[r,s]),p,[rule(n12Absent),s],[])).toThrow()
 });
 it('freshness exactly elapsed cutoff, Pacific 90-day DST boundary and invalid date',()=>{
  const cutoff='2026-12-23T08:00:00Z',complete:ManualSourceSnapshot={...page,observationAt:cutoff};
  const openExact:ProviderSourceSnapshot={...open,observationAt:'2026-11-23T08:00:00Z'};
  const p={...plan(complete,openExact),createdAt:cutoff,expiresAt:'2026-12-23T08:15:00Z',sources:[{...complete,importedAt:cutoff},{...openExact,importedAt:cutoff}]};
  const empty=rule(n12Empty);expect(validateSnapshot(featureRun(p,[empty]),p,[empty],[]).rules).toEqual([empty]);
  const later={...p,createdAt:'2026-12-23T08:00:00.000001Z',expiresAt:'2026-12-23T08:15:00.000001Z',sources:[p.sources[0]!,{...openExact,importedAt:cutoff,freshness:'STALE' as const}]};
  const stale=rule(n12Stale,0,[],['FRESH_OPENSEO_AUDIT']);expect(validateSnapshot(featureRun(later,[stale]),later,[stale],[]).rules).toEqual([stale]);
  const endDate='2026-03-08',startDate=new Date(Date.parse(endDate+'T00:00:00Z')-89*86400000).toISOString().slice(0,10),dstPage={...page,startDate,endDate,observationAt:'2026-03-09T07:00:00Z',importedAt:'2026-03-09T07:05:00Z'},dstOpen={...open,observationAt:'2026-03-09T07:00:00Z',importedAt:'2026-03-09T07:05:00Z'};
  const dst={...plan(dstPage,dstOpen),createdAt:'2026-03-09T07:06:00Z',expiresAt:'2026-03-09T07:21:00Z'};
  expect(parsePlan(dst,fp,ids)).toEqual(dst);expect(()=>parsePlan({...dst,sources:[{...dstPage,observationAt:'2026-03-09T08:00:00Z'},dstOpen]},fp,ids)).toThrow();expect(()=>parsePlan({...dst,sources:[{...dstPage,endDate:'2026-02-29'},dstOpen]},fp,ids)).toThrow()
 });
 it('known current chooser metadata binding validates exact IDs/config/domain and represented time',()=>{
  // The chooser's ordinary list parsers validate the complete receipt before
  // this binding check. Only its compared public fields matter here.
  const g={importId:page.importId,projectId:fp,configVersionId:fc,createdAt:page.importedAt,status:'COMPLETED',result:{...page}} as unknown as GscImportRun;
  const o={importId:open.importId,projectId:fp,configVersionId:fc,finishedAt:open.importedAt,status:'COMPLETED',expectedDomain:page.expectedDomain,sourceVersion:open.sourceVersion,bindingRevision:open.bindingRevision,result:{normalizerRevision:open.normalizerRevision,metadata:{completedAt:open.observationAt}}} as unknown as OpenImportRun;
  expect(()=>verifyCurrentN12Sources(plan(),fp,page.expectedDomain,g,o)).not.toThrow();
  for(const bad of [{...g,importId:uid(999)},{...g,configVersionId:uid(999)},{...g,result:{...g.result,startDate:'2026-09-25'}}])expect(()=>verifyCurrentN12Sources(plan(),fp,page.expectedDomain,bad,o)).toThrow();
  for(const bad of [{...o,projectId:uid(999)},{...o,bindingRevision:'e'.repeat(64)},{...o,finishedAt:'2026-12-23T12:20:00.000001Z'}])expect(()=>verifyCurrentN12Sources(plan(),fp,page.expectedDomain,g,bad)).toThrow();
  const subMicro={...o,result:{...o.result!,metadata:{...o.result!.metadata,completedAt:'2026-12-22T12:00:00.123400123Z'}}};expect(()=>verifyCurrentN12Sources(plan(),fp,page.expectedDomain,g,subMicro)).not.toThrow()
 });
 it('same exact old admission in four candidates, case aliases and H only when selected',()=>{
  const ss:SourceSelection[]=storedSourcesV39.map((source,i)=>({source,importId:uid(i+100)})),P=ss.find(s=>s.source==='GSC_PAGE_CSV')!,O=ss.find(s=>s.source==='OPENSEO')!,H=ss.find(s=>s.source==='HAR_HTTP_COMPARISON_OWNER')!,J=ss.find(s=>s.source==='GSC_QUERY_PAGE_DAY_CSV')!,S=ss.find(s=>s.source==='SERP_ADVANCED_OWNER')!,Q=ss.find(s=>s.source==='GSC_QUERY_CSV')!,C=ss.find(s=>s.source==='SERP_ADVANCED_CORPUS_OWNER')!,E=ss.find(s=>s.source==='ELMO')!;
  const pool=[P,O,H,J,S,Q,C,E],olds=[[],['F-09'],['S-06'],['N-01'],['N-04'],['N-09'],['M-24'],['M-24','M-X3'],['M-X3','N-09'],['N-03','N-14','N-15','N-01'],['N-03','N-09','M-24','F-09'],['A-16'],['M-X7','M-06'],['M-24','S-06','N-04']];
  let checked=0;for(const old of olds)for(let mask=0;mask<256;mask++)for(const order of [false,true]){const chosen=pool.filter((_,i)=>mask>>i&1);if(order)chosen.reverse();const r=['N-12',...old],attempts=[chosen,chosen.filter(s=>s.source!=='OPENSEO'),chosen.filter(s=>s.source!=='GSC_PAGE_CSV'),chosen.filter(s=>s.source!=='OPENSEO'&&s.source!=='GSC_PAGE_CSV')],projected=old.length?attempts.find(c=>good(()=>planRequest(fc,old,c,30,[],ids))):undefined,expected=old.length?!!projected:chosen.length===2&&chosen.includes(P)&&chosen.includes(O);expect(evaluatorForPlan(chosen,r)).toBe(evaluatorV40);expect(good(()=>planRequest(fc,r,chosen,30,[],ids)),JSON.stringify({r,chosen})).toBe(expected);if(projected)expect(n12PriorSelections(chosen,r)).toEqual(projected);checked++}expect(checked).toBe(7168);
  expect(()=>planRequest(fc,['N-12'],[P,{...O,importId:P.importId.toUpperCase()}],30,[],ids)).toThrow();
  expect(()=>planRequest(fc,['N-12'],[P,O],30,[],ids,[],undefined,undefined,null)).toThrow();
 },30000);
 it('projection memo rechecks full id and kind signatures, never caches source objects',()=>{
  const a:SourceSelection[]=[{...pageSelection},{...querySelection},{...openSelection}],r=['N-12','N-01'];
  expect(n12PriorSelections(a,r)).toEqual([a[1]]);
  const replacement={...a[1]!};a[1]=replacement;expect(n12PriorSelections(a,r)[0]).toBe(replacement);
  a[1]!.importId=a[0]!.importId;expect(n12PriorSelections(a,r)).toEqual(a);
  expect(()=>planRequest(fc,r,a,30,[],ids)).toThrow();
 });
 it('same retained P/O F09 prior and N12 are distinct kinds; archived N12 stays unsupported',()=>{
  const p:StoredPlan={...plan(),ruleIds:['N-12','F-09'],supportedRuleIds:['N-12','F-09']},e=pair(1,7),r=rule(n12Positive,1,e),oldE=f09Pair(1,7).map(ref=>ref.gscF09PageRow?{...ref,gscF09PageRow:{...ref.gscF09PageRow,startDate:page.startDate}}:ref),old=f09Rule(f09Positive,1,oldE);
  expect(validateSnapshot(featureRun(p,[r,old]),p,[r,old],[...e,...oldE]).rules).toEqual([r,old]);expect(()=>validateSnapshot(featureRun(p,[r,old]),p,[r,{...old,evidenceIds:r.evidenceIds}],[...e,...oldE])).toThrow();
  const archive:StoredRule={ruleId:'N-12',status:'SKIPPED',verdict:'NO_DATA',complete:false,reasonCodes:['RULE_UNSUPPORTED'],missingSources:[],evidenceIds:[],matchedEvidenceCount:0,omittedEvidenceCount:0},prior:StoredPlan={...f09Plan(page),ruleIds:['F-09','N-12'],supportedRuleIds:['F-09'],unsupportedRuleIds:['N-12']};
  expect(validateSnapshot(featureRun(prior,[old,archive]),prior,[old,archive],oldE).rules).toEqual([old,archive]);
 });
 it('masked logical pair UI contains no digest/hash, numeric zero or target link',()=>{
  const e=pair(1,7),html=renderToStaticMarkup(createElement(N12PairsView,{rule:rule(n12Positive,1,e),evidence:e}));expect(html).toContain('Сохранённое наблюдение: строки GSC #1 и OpenSEO #7');expect(html).toContain('Сохранённые подходящие пары: 1; показано 1; не показано 0.');expect(html).toContain('2026-12-23 00:00');expect(html).toContain('2026-12-22T12:00:00.1234Z');expect(html).toContain('фактическое значение неизвестно');expect(html).not.toContain(page.normalizedSha256);expect(html).not.toContain(open.normalizedSha256);expect(html).not.toContain('href=');expect(renderToStaticMarkup(createElement(N12PairsView,{rule:rule(n12Empty),evidence:[]}))).toContain('Отсутствие сохранённой пары не доказывает отсутствия страниц или трафика.')
 });
 it.each([false,true])('full prior universe bound 24, 23 without corpus, exact policy preserved (reverse=%s)',(order)=>{
  const all=storedSourcesV39.map((source,i):SourceSelection=>({source,importId:uid(i+800)})),rules=['N-12','M-24','M-X3','N-09',...supportedStoredRulesV37],leader={ruleId:'F-17',leaderNameSha256:[fh]},narrow=rules.filter(r=>!['N-03','N-14','N-15'].includes(r)),nonCorpus=all.filter(s=>s.source!=='SERP_ADVANCED_CORPUS_OWNER');
  // Same real current rule set as V39; all source kinds retained including shared P/O.
  const sources=order?[...all].reverse():all,ns=order?[...nonCorpus].reverse():nonCorpus;
   const request=planRequest(fc,rules,sources,30,[],rules,[],undefined,leader);
   expect(request.sourceImports).toEqual(sources);expect(request.sourceImports).toHaveLength(24);expect(n12PriorSelections(sources,rules)).toEqual(sources);
   expect(planRequest(fc,narrow,ns,30,[],narrow,[],undefined,leader).sourceImports).toHaveLength(23);
   expect(()=>planRequest(fc,narrow,sources,30,[],narrow,[],undefined,leader)).toThrow()
 },30000);
 it('dashboard projection/export mask only new evidence commitment, prior legitimate source metadata preserved',async()=>{
  const p=plan(),e=pair(1,7),r=rule(n12Positive,1,e),run=featureRun(p,[r]),base='/api/v1/projects/'+fp,values:Record<string,unknown>={[base+'/stored-import-runs/'+run.runId]:run,[base+'/stored-import-plans/'+p.planId]:p,[base+'/stored-import-runs/'+run.runId+'/rules']:{items:[r],total:1},[base+'/stored-import-runs/'+run.runId+'/evidence']:{items:e,total:e.length}};
  const f=vi.fn(async(url:string)=>{if(!(url in values))throw Error('Unexpected '+url);return Response.json(values[url])});vi.stubGlobal('fetch',f);
  try{const catalog=catalogFixture.rules.map((r,i)=>({...r,id:i===0?'N-12':'SYN-'+i})),dashboard=await loadDashboard(fw,fp,catalog,null,null,new AbortController().signal,null,null,null,run.runId),ex=JSON.parse(exportDashboard(dashboard));
    expect(new Set(f.mock.calls.map(a=>a[0]))).toEqual(new Set(Object.keys(values)));
    expect(ex.stored.evidence).toEqual(e.map(({normalizedSha256,...e})=>({...e,sourceTrust:e.sourceTrust??null})));expect(ex.stored.plan.sources[0].normalizedSha256).toBe(page.normalizedSha256);
    for(const ref of e){expect(renderToStaticMarkup(createElement(StoredEvidenceFooter,{e:ref}))).not.toContain(ref.normalizedSha256)}
    expect(definiteNoStoredPanelFailure(new ApiError(409,'STORED_PLAN_STALE'),evaluatorV40,fp)).toBe(false)
  }finally{vi.unstubAllGlobals()}
 });
 it('F5 recovers frozen pending reference and history without implicit detail or launch',async()=>{
  const p=plan(),e=pair(1,7),r=rule(n12Positive,1,e),run=featureRun(p,[r]),values=new Map<string,string>(),storage:Storage={get length(){return values.size},getItem:k=>values.get(k)??null,setItem:(k,v)=>{values.set(k,v)},removeItem:k=>{values.delete(k)},clear:()=>values.clear(),key:i=>[...values.keys()][i]??null};const base='/api/v1/projects/'+fp,runPath=base+'/stored-import-runs/'+run.runId,planPath=base+'/stored-import-plans/'+p.planId,fetch=vi.fn().mockImplementation((url:string)=>Promise.resolve(Response.json(url===runPath?run:url===planPath?p:url===runPath+'/rules'?{items:[r],total:1}:url===runPath+'/evidence'?{items:e,total:e.length}:null)));vi.stubGlobal('fetch',fetch);try{const saved=savePending(storage,fw,fp,'owner',ids,p,'synthetic-v40-key001');expect(JSON.parse([...values.values()][0]!)).toEqual({planId:p.planId,planHash:p.planHash,key:saved.key});expect(await recoverPending(storage,fw,fp,'owner',ids,new AbortController().signal)).toEqual(saved);expect(fetch.mock.calls.map(x=>x[0])).toEqual([planPath]);fetch.mockClear();expect(await loadStored(fw,fp,run.runId,ids,new AbortController().signal)).toEqual({run,plan:p,rules:[r],evidence:e});expect(new Set(fetch.mock.calls.map(x=>x[0]))).toEqual(new Set([runPath,planPath,runPath+'/rules',runPath+'/evidence']));expect(fetch.mock.calls.every(x=>x[1]?.method===undefined||x[1]?.method==='GET')).toBe(true)}finally{vi.unstubAllGlobals()}
 });
});
