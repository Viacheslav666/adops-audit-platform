import {describe,it,expect,vi} from 'vitest';
import {createElement} from 'react';
import {renderToStaticMarkup} from 'react-dom/server';
import {AiPageRowView} from './StoredImportPanel';
import {StoredAiPageSummary} from './DashboardPanel';
import {aiPageAbsent,aiPageScope,aiPagePeriod,aiPageStale,aiPageEmpty,aiPagePositive,aiPageKind,aiPageMissingFor,aiPageMetadataReason,parseAiPageEvidence,validateAiPagePartition} from './storedGscAiPage';
import {aiPagePriorSelections,parsePlan,parseRule,parseEvidenceForPlan,validateSnapshot,planRequest,evaluatorForPlan,evaluatorV34,loadStored,savePending,recoverPending,type ManualSourceSnapshot,type StoredEvidence,type StoredRule,type StoredPlan,type SourceSelection} from './storedImport';
import {featureFixture,featureRun,fw,fp,fc,fh,fi,eid} from './storedSerpFeatureBlock.testFixtures';
import {serpSource} from './storedSerpAdvanced';
import {corpusSource} from './storedSerpCorpusOverlap';
import {expectedVersion} from './model';
import {uid,page,ids,plan,row,rule,pageSelection,querySelection,pageId,queryId,planAt} from './storedGscAiPage.testFixtures';
const good=(fn:()=>unknown)=>{try{fn();return true}catch{return false}};
describe('V076 retained positive GSC AI PAGE, not actual Google traffic or index',()=>{
 it('exact 1000→100 prefix and gaps in masked consistency, bounded matched/omitted, no raw fields',()=>{
  const p=plan();expect(parsePlan(p,fp,ids)).toEqual(p);
  for(const matched of [1,99,100,101,1000]){const e=Array.from({length:Math.min(100,matched)},(_,i)=>row(2*i+1)),r=rule(aiPagePositive,matched,e),run=featureRun(p,[r]);expect(parseRule(r,ids,evaluatorV34)).toEqual(r);expect(validateSnapshot(run,p,[r],e)).toEqual({run,plan:p,rules:[r],evidence:e});expect(parseEvidenceForPlan(e[0],p)).toEqual(e[0]);
   expect(()=>validateSnapshot(run,p,[{...r,omittedEvidenceCount:r.omittedEvidenceCount+1}],e)).toThrow();
   if(matched>1)expect(()=>validateSnapshot(run,p,[{...r,evidenceIds:[...r.evidenceIds].reverse()}],e)).toThrow();
  }
  expect(()=>parsePlan({...p,evaluatorRevision:'stored-import-evaluator-v35'},fp,ids)).toThrow();
  expect(()=>parsePlan({...p,evaluatorRevision:'stored-import-evaluator-v37'},fp,ids)).toThrow()
 });
 it('six exact reasons, final/elapsed/fresh precedence, incomplete cannot revive after import',()=>{
  for(const [s,reason] of [[{...page,scope:'OVERALL'},aiPageScope],[{...page,searchType:'DISCOVER'},aiPageScope],[{...page,ownerDeclaredFinal:false},aiPagePeriod],[{...page,endDate:'2026-12-23',observationAt:null,freshness:'UNKNOWN',ageBasis:'UNKNOWN'},aiPagePeriod],[{...page,startDate:'2026-10-01',endDate:'2026-10-31',observationAt:'2026-11-01T07:00:00Z',freshness:'STALE'},aiPageStale],[page,aiPageEmpty]] as const){
   const p=plan(s),r=rule(reason);expect(validateSnapshot(featureRun(p,[r]),p,[r],[]).rules).toEqual([r]);if(reason!==aiPageEmpty)expect(()=>validateSnapshot(featureRun(p,[r]),p,[rule(aiPageEmpty)],[])).toThrow()
  }
  expect(aiPageMetadataReason(undefined,planAt,30)).toBe(aiPageAbsent);
  const old=plan({...page,observationAt:'2026-12-23T08:00:00Z'}),cutoff={...old,createdAt:'2027-01-22T08:00:00.000000Z',expiresAt:'2027-01-22T08:15:00.000000Z'};
  expect(aiPageMetadataReason(cutoff.sources[0] as ManualSourceSnapshot,cutoff.createdAt,30)).toBeNull();
  expect(()=>parsePlan({...cutoff,createdAt:'2027-01-22T08:00:00.000001Z',expiresAt:'2027-01-22T08:15:00.000001Z'},fp,ids)).toThrow();
  const summer={...page,startDate:'2026-07-01',endDate:'2026-07-09',observationAt:'2026-07-10T07:00:00Z',importedAt:'2026-07-10T12:00:00Z'};
  expect(aiPageMetadataReason(summer,'2026-07-10T12:30:00Z',1)).toBeNull();
  expect(()=>aiPageMetadataReason({...summer,observationAt:'2026-07-10T08:00:00Z'},'2026-07-10T12:30:00Z',1)).toThrow();
  expect(()=>aiPageMetadataReason({...summer,ownerDeclaredFinal:false,startDate:'2026-05-17'},'2026-07-10T12:30:00Z',1)).toThrow();
 });
 it('strict typed evidence negative matrix for safe integers/markers/time/identity and exact kind',()=>{
  const p=plan(),e=row(2),r=e.gscAiPageRow!;
  for(const patch of [{pageOrdinal:0},{pageOrdinal:1001},{pageOrdinal:3},{impressions:-0},{clicks:0},{clicks:1.5},{clicks:Number.MAX_SAFE_INTEGER+1},{clicks:null,impressions:null},{clicks:2,impressions:1},{zeroEncoded:['CLICKS']},{zeroEncoded:['IMPRESSIONS']},{clicks:null,zeroEncoded:['CTR']},{clicks:null,zeroEncoded:['CLICKS','CLICKS']},{startDate:'2026-12-02'},{endDate:'2026-12-23'},{reportEndAt:'2026-12-23T08:00:00.000000Z'},{reportEndAt:'2026-12-23T08:00:01Z'},{ctr:0.1},{urlSha256:fh}])expect(()=>parseAiPageEvidence({...e,gscAiPageRow:{...r,...patch}},page,p)).toThrow();
  for(const patch of [{source:'GSC_QUERY_CSV'},{ordinal:3},{normalizedSha256:fh},{importId:queryId},{sourceTrust:'VERIFIED'},{kind:'PAGE'},{gscAiPageRow:null},{other:0}])expect(()=>parseEvidenceForPlan({...e,...patch},p)).toThrow();
  expect(()=>parseEvidenceForPlan(e,{...p,evaluatorRevision:'stored-import-evaluator-v2'})).toThrow();
  expect(()=>parseEvidenceForPlan(e,{...p,sources:[{...page,scope:'OVERALL'}]})).toThrow();
  const {gscAiPageRow:_,...common}=e;expect(()=>parseEvidenceForPlan({...common,kind:'PAGE'},p)).toThrow();expect(()=>parseEvidenceForPlan({...common,kind:'SUMMARY',ordinal:null},p)).toThrow();
  expect(()=>parseRule({...rule(aiPagePositive,1,[e]),witnessGroups:[]},ids,evaluatorV34)).toThrow();
 });
 it('retain-first old selection-only oracle over representative rule families, distinct full IDs',()=>{
  const oldRules=ids.filter(id=>id!=='S-06'&&id!=='M-06'&&id!=='N-46'),sources=[pageSelection,querySelection,{source:serpSource,importId:fi},{source:corpusSource,importId:uid(9)},{source:'ELMO',importId:uid(10)}] as SourceSelection[];
  for(let mask=0;mask<2**oldRules.length;mask++)for(let select=0;select<32;select++){
   const old=oldRules.filter((_,i)=>mask>>i&1),chosen=sources.filter((_,i)=>select>>i&1),projected=chosen.filter(x=>x.source!=='GSC_PAGE_CSV'),r=['S-06',...old],full=old.length>0&&good(()=>planRequest(fc,old,chosen,30,[],ids)),drop=old.length>0&&chosen.length!==projected.length&&good(()=>planRequest(fc,old,projected,30,[],ids)),expected=old.length?full||drop:chosen.length===1&&chosen[0]!.source==='GSC_PAGE_CSV';
   expect(evaluatorForPlan(chosen,r)).toBe(evaluatorV34);expect(good(()=>planRequest(fc,r,chosen,30,[],ids)),JSON.stringify({r,chosen})).toBe(expected);
   if(full)expect(aiPagePriorSelections(chosen,r)).toEqual(chosen);else if(drop)expect(aiPagePriorSelections(chosen,r)).toEqual(projected)
  }
  expect(()=>planRequest(fc,['S-06','N-01'],[pageSelection,{...querySelection,importId:pageId}],30,[],ids)).toThrow();
  expect(()=>planRequest(fc,['S-06','N-01'],[pageSelection],30,[],ids)).toThrow();
  expect(aiPagePriorSelections([pageSelection,querySelection],['S-06','N-01'])).toEqual([querySelection]);
  expect(aiPagePriorSelections([pageSelection],['S-06','A-16'])).toEqual([pageSelection]);
 },30000);
 it('old A16 retained SUMMARY independent, mixed explicit V045 with S06 and genuine historical archived S06',async()=>{
  const p:StoredPlan={...plan(),ruleIds:['S-06','A-16'],supportedRuleIds:['S-06','A-16']},e=row(1),r=rule(aiPagePositive,1,[e]),meta:StoredEvidence={evidenceId:uid(8),source:'GSC_PAGE_CSV',importId:pageId,normalizedSha256:page.normalizedSha256,kind:'SUMMARY',ordinal:null,sourceTrust:'OWNER_UPLOADED_UNVERIFIED'},old:StoredRule={ruleId:'A-16',status:'COMPLETED',verdict:'PARTIAL',complete:false,reasonCodes:['OWNER_DECLARED_REPORT_FRESH'],missingSources:['GSC','GA4','BASELINE'],evidenceIds:[meta.evidenceId],matchedEvidenceCount:1,omittedEvidenceCount:0};
  expect(validateSnapshot(featureRun(p,[r,old]),p,[r,old],[e,meta]).rules).toEqual([r,old]);
  expect(()=>validateSnapshot(featureRun(p,[r,old]),p,[r,{...old,evidenceIds:r.evidenceIds}],[e,meta])).toThrow();
  const f=await featureFixture(),archive:StoredRule={ruleId:'S-06',status:'SKIPPED',verdict:'NO_DATA',complete:false,reasonCodes:['RULE_UNSUPPORTED'],missingSources:[],evidenceIds:[],matchedEvidenceCount:0,omittedEvidenceCount:0},prior:StoredPlan={...f.plan,ruleIds:['N-04','S-06'],supportedRuleIds:['N-04'],unsupportedRuleIds:['S-06'],sources:[f.source,page]};
  expect(validateSnapshot(featureRun(prior,[f.rule,archive]),prior,[f.rule,archive],f.evidence).rules).toEqual([f.rule,archive]);
  const mixed:StoredPlan={...prior,evaluatorRevision:evaluatorV34,supportedRuleIds:prior.ruleIds,unsupportedRuleIds:[]},full=[...f.evidence,e];expect(validateSnapshot(featureRun(mixed,[f.rule,r]),mixed,[f.rule,r],full).evidence).toEqual(full);
  const absent:StoredPlan={...mixed,sources:[f.source]},no=rule(aiPageAbsent);expect(validateSnapshot(featureRun(absent,[f.rule,no]),absent,[f.rule,no],f.evidence).rules).toEqual([f.rule,no])
 });
 it('render only authorized masked values and exact NO_DATA reason in dashboard',()=>{
  const e=row(1),r=rule(aiPagePositive,1,[e]),html=renderToStaticMarkup(createElement(AiPageRowView,{row:e.gscAiPageRow!}));expect(html).toContain('В отчёте указан 0 — не подтверждённое нулевое значение');expect(html).toContain(String(Number.MAX_SAFE_INTEGER));expect(html).not.toContain('SHA-256');expect(html).toContain('окончание сохранённого отчёта (PT): 2026-12-23 00:00; окончание отчёта (UTC): 2026-12-23T08:00:00Z');
  const dash=renderToStaticMarkup(createElement(StoredAiPageSummary,{stored:{rules:[r],evidence:[{evidenceId:e.evidenceId,source:e.source,importId:e.importId,normalizedSha256:e.normalizedSha256,kind:e.kind,ordinal:e.ordinal,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',gscAiPageRow:e.gscAiPageRow}]}}));expect(dash).toContain('Исходная строка №1');expect(dash).toContain('окончание сохранённого отчёта (PT): 2026-12-23 00:00; окончание отчёта (UTC): 2026-12-23T08:00:00Z');expect(dash).not.toContain(e.normalizedSha256);expect(dash).toContain('Дневной итог и статус индекса не подтверждены.');
  const empty=renderToStaticMarkup(createElement(StoredAiPageSummary,{stored:{rules:[rule(aiPageEmpty)],evidence:[]}}));expect(empty).toContain('Нет сохранённых строк с положительными известными значениями');expect(empty).toContain('Нет данных не означает отсутствие кликов или показов.');
 });
 it('F5 recovers reference-only pending and frozen history without new PAGE detail or auto launch',async()=>{
  const p=plan(),e=[row(1)],r=rule(aiPagePositive,1,e),run=featureRun(p,[r]),values=new Map<string,string>(),storage:Storage={get length(){return values.size},getItem:k=>values.get(k)??null,setItem:(k,v)=>{values.set(k,v)},removeItem:k=>{values.delete(k)},clear:()=>values.clear(),key:i=>[...values.keys()][i]??null};
  const base='/api/v1/projects/'+fp,runPath=base+'/stored-import-runs/'+run.runId,planPath=base+'/stored-import-plans/'+p.planId,fetch=vi.fn().mockImplementation((url:string)=>Promise.resolve(Response.json(url===runPath?run:url===planPath?p:url===runPath+'/rules'?{items:[r],total:1}:url===runPath+'/evidence'?{items:e,total:e.length}:null)));
  vi.stubGlobal('fetch',fetch);
  try{const saved=savePending(storage,fw,fp,'owner',ids,p,'synthetic-v34-key001');expect(JSON.parse([...values.values()][0]!)).toEqual({planId:p.planId,planHash:p.planHash,key:saved.key});
   expect(await recoverPending(storage,fw,fp,'owner',ids,new AbortController().signal)).toEqual(saved);expect(fetch.mock.calls.map(x=>x[0])).toEqual([planPath]);fetch.mockClear();
   expect(await loadStored(fw,fp,run.runId,ids,new AbortController().signal)).toEqual({run,plan:p,rules:[r],evidence:e});
   expect(new Set(fetch.mock.calls.map(x=>x[0]))).toEqual(new Set([runPath,planPath,runPath+'/rules',runPath+'/evidence']));expect(fetch.mock.calls.every(x=>x[1]?.method===undefined||x[1]?.method==='GET')).toBe(true);
  }finally{vi.unstubAllGlobals()}
 });
});
