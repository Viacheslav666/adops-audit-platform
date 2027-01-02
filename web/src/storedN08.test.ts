import {describe,it,expect,vi} from 'vitest';
import {createElement} from 'react';
import {renderToStaticMarkup} from 'react-dom/server';
import {N08CandidatesView} from './N08CandidatesView';
import {n08Absent,n08Stale,n08Corrected,n08Empty,n08Ambiguous,n08Commitment,n08NoOwn,n08Multiple,n08Insufficient,n08Positive,n08Kind,n08MissingFor} from './storedN08';
import {n08PriorSelections,parsePlan,parseRule,parseEvidenceForPlan,validateSnapshot,planRequest,evaluatorForPlan,evaluatorV41,evaluatorV40,storedSourcesV39,loadStored,type StoredEvidence,type StoredRule,type StoredPlan,type SourceSelection} from './storedImport';
import {featureFixture,featureRun,fw,fp,fc,fh,eid,obs} from './storedSerpFeatureBlock.testFixtures';
import {parseReceipt,verifiedReceipt,bindingSha,declarationSha,normalizedSha,deriveCounts,type Receipt} from './serpAdvanced';
import {loadDashboard,exportDashboard} from './dashboard';
import {catalogFixture} from './test-fixture';
import {StoredEvidenceFooter,definiteNoStoredPanelFailure} from './StoredImportPanel';
import {ApiError} from './api';
const uid=(n:number)=>'81000000-0000-0000-0000-'+n.toString(16).padStart(12,'0');
const ids=['N-08','N-12','N-01','N-04','N-09','F-09','S-06','N-03','N-14','N-15','M-24','M-X3','A-16'];
async function fixture(){
 const x=await featureFixture(),items:Receipt['items']=Array.from({length:8},(_,i)=>({itemOrdinal:i*3+1,type:'ORGANIC',rankGroup:i===0?10:1+Math.floor(i/2),rankAbsolute:i+21,page:i===0?2:1,position:i===0?'RIGHT':'LEFT',url:{state:'USABLE',urlSha256:(i+1).toString(16).repeat(64),hostSha256:i===0?x.source.declaredProjectHostSha256:(i+1).toString(16).repeat(64)},details:null}));
 let receipt:Receipt={...x.receipt,items,nativeItemsCount:30,counts:deriveCounts(items,30)};
 receipt.bindingSha256=await bindingSha(receipt);receipt.declarationSha256=await declarationSha(receipt);receipt.normalizedSha256=await normalizedSha(parseReceipt(receipt,fw,fp));receipt=await verifiedReceipt(parseReceipt(receipt,fw,fp));
 const {items:_,...summary}=receipt,source={...x.source,normalizedSha256:receipt.normalizedSha256,receipt:summary};
 const p:StoredPlan={...x.plan,evaluatorRevision:evaluatorV41,sources:[source],ruleIds:['N-08'],supportedRuleIds:['N-08'],importantUrlSha256:['1'.repeat(64)]};
 const e:StoredEvidence[]=items.slice(0,6).map((r,i)=>({evidenceId:eid(100+i),source:source.source,importId:source.importId,normalizedSha256:source.normalizedSha256,kind:n08Kind,ordinal:r.itemOrdinal,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpN08OrganicRow:{itemOrdinal:r.itemOrdinal,role:i===0?'OWN_DECLARED_TARGET':'NONMATCHING_EXACT_HOST_CANDIDATE',rankGroup:r.rankGroup,rankAbsolute:r.rankAbsolute,page:r.page,position:r.position,observedAt:obs,device:receipt.device,os:receipt.os,locationCode:receipt.locationCode,languageCode:receipt.languageCode}}));
 return {p,e,source}
}
function rule(reason:string,matched=0,e:StoredEvidence[]=[]):StoredRule{return {ruleId:'N-08',verdict:matched?'PARTIAL':'NO_DATA',status:'COMPLETED',complete:false,reasonCodes:[reason],missingSources:n08MissingFor(reason),evidenceIds:e.map(r=>r.evidenceId),matchedEvidenceCount:matched,omittedEvidenceCount:matched-e.length}}
const good=(f:()=>unknown)=>{try{f();return true}catch{return false}};
describe('V084 retained N08 organic candidates',()=>{
 it('owner first even later rank group, strict tuple-sorted candidate prefix, distinct typed original ordinals',async()=>{
  const {p,e}=await fixture();
  for(const n of [4,5,6,8]){const rows=e.slice(0,Math.min(n,6)),r=rule(n08Positive,n,rows);expect(parsePlan(p,fp,ids)).toEqual(p);expect(parseRule(r,ids,evaluatorV41)).toEqual(r);expect(validateSnapshot(featureRun(p,[r]),p,[r],rows).rules).toEqual([r])}
  const bad=[e[1]!,e[0]!,...e.slice(2)],r=rule(n08Positive,8,bad);expect(()=>validateSnapshot(featureRun(p,[r]),p,[r],e)).toThrow();
  const reversed=[e[0]!,...e.slice(1).reverse()],r2=rule(n08Positive,8,reversed);expect(()=>validateSnapshot(featureRun(p,[r2]),p,[r2],e)).toThrow();
  expect(()=>validateSnapshot(featureRun(p,[rule(n08Positive,8,e)]),p,[rule(n08Positive,8,e)],[...e,e[0]!])).toThrow();
  expect(()=>validateSnapshot(featureRun(p,[rule(n08Positive,8,e)]),p,[rule(n08Positive,8,e)],e.slice(0,5))).toThrow()
 });
 it('finite outcomes, exact missing count/order, precedence and required owner commitment',async()=>{
  const {p,e}=await fixture();for(const reason of [n08Empty,n08Ambiguous,n08NoOwn,n08Multiple,n08Insufficient]){const r=rule(reason);expect(validateSnapshot(featureRun(p,[r]),p,[r],[]).rules).toEqual([r]);expect(()=>parseRule({...r,missingSources:r.missingSources.slice(1)},ids,evaluatorV41)).toThrow()}
  const blank={...p,importantUrlSha256:[]};for(const reason of [n08Empty,n08Ambiguous,n08Commitment]){const r=rule(reason);expect(validateSnapshot(featureRun(blank,[r]),blank,[r],[]).rules).toEqual([r])}
  for(const reason of [n08NoOwn,n08Multiple,n08Insufficient]){const r=rule(reason);expect(()=>validateSnapshot(featureRun(blank,[r]),blank,[r],[])).toThrow()}
  for(const reason of [n08Absent,n08Stale,n08Corrected,n08Commitment]){const r=rule(reason);expect(()=>validateSnapshot(featureRun(p,[r]),p,[r],[])).toThrow()}
  expect(()=>parseEvidenceForPlan(e[0],blank)).toThrow();expect(()=>parseRule({...rule(n08Positive,8,e),omittedEvidenceCount:1},ids,evaluatorV41)).toThrow()
 });
 it('closed kind/common and nested metadata, source binding/time/role/rank/context',async()=>{
  const {p,e}=await fixture(),a=e[0]!;
  for(const patch of [{source:'OPENSEO'},{kind:'SERP_ROW'},{normalizedSha256:fh},{importId:uid(999)},{ordinal:2},{sourceTrust:null},{serpRow:null},{urlSha256:fh}])expect(()=>parseEvidenceForPlan({...a,...patch},p)).toThrow();
  for(const patch of [{rankGroup:11},{rankGroup:0},{rankAbsolute:1001},{page:101},{position:'UNKNOWN'},{itemOrdinal:0},{itemOrdinal:3},{role:'OTHER'},{locationCode:1},{device:'MOBILE'},{os:'IOS'},{languageCode:'ru'},{observedAt:'2026-02-30T00:00:00Z'},{observedAt:'2026-12-22T00:00:00.000000Z'},{hostSha256:fh}])expect(()=>parseEvidenceForPlan({...a,serpN08OrganicRow:{...a.serpN08OrganicRow,...patch}},p)).toThrow();
  expect(()=>parseRule({...rule(n08Positive,8,e),authorizesMetricPass:false},ids,evaluatorV41)).toThrow();expect(()=>parseEvidenceForPlan(a,{...p,evaluatorRevision:evaluatorV40})).toThrow()
 });
 it('current source-only retain-first exactly old released entry point, both orders',()=>{
  const pool:SourceSelection[]=storedSourcesV39.filter(s=>['GSC_PAGE_CSV','OPENSEO','SERP_ADVANCED_OWNER','GSC_QUERY_PAGE_DAY_CSV','HAR_HTTP_COMPARISON_OWNER','GSC_QUERY_CSV','SERP_ADVANCED_CORPUS_OWNER','CANONRY'].includes(s)).map((source,i)=>({source,importId:uid(i+10)})),F=pool.find(s=>s.source==='SERP_ADVANCED_OWNER')!;
  const olds=[[],['N-12'],['N-01'],['N-04'],['N-09'],['M-24'],['M-X3','N-12'],['F-09'],['S-06'],['N-03','N-14','N-15'],['A-16']];
  for(const old of olds)for(let mask=0;mask<256;mask++)for(const reverse of [false,true]){const s=pool.filter((_,i)=>mask>>i&1);if(reverse)s.reverse();const rules=['N-08',...old],attempts=[s,s.filter(x=>x.source!=='SERP_ADVANCED_OWNER')],projected=old.length?attempts.find(c=>good(()=>planRequest(fc,old,c,30,[],ids))):undefined,expected=old.length?!!projected:s.length===1&&s.includes(F);expect(evaluatorForPlan(s,rules)).toBe(evaluatorV41);expect(good(()=>planRequest(fc,rules,s,30,[],ids)),JSON.stringify({rules,s})).toBe(expected);if(projected)expect(n08PriorSelections(s,rules)).toEqual(projected)}
  expect(()=>planRequest(fc,['N-08'],[F],30,[],ids,[],undefined,undefined,null)).toThrow();expect(()=>planRequest(fc,['N-08','N-01'],[F,{source:'GSC_QUERY_CSV',importId:F.importId.toUpperCase()}],30,[],ids)).toThrow();expect(()=>planRequest(fc,['N-08'],[{...F,extra:true} as SourceSelection],30,[],ids)).toThrow()
 },30000);
 it('old N-12 pure admitted independently, extra F projected from V40 not lost from full current plan',()=>{
  const s:SourceSelection[]=[{source:'OPENSEO',importId:uid(1)},{source:'SERP_ADVANCED_OWNER',importId:uid(2)},{source:'GSC_PAGE_CSV',importId:uid(3)}],r=['N-08','N-12'];
  expect(planRequest(fc,r,s,30,[],ids).sourceImports).toEqual(s);expect(n08PriorSelections(s,r)).toEqual([s[0],s[2]]);expect(()=>planRequest(fc,r,[s[1]!],30,[],ids)).toThrow()
 });
 it('masked local and dashboard output, no new result URL or digest, no source detail acquisition',async()=>{
  const {p,e,source}=await fixture(),r=rule(n08Positive,8,e),run=featureRun(p,[r]),base='/api/v1/projects/'+fp,values:Record<string,unknown>={[base+'/stored-import-runs/'+run.runId]:run,[base+'/stored-import-plans/'+p.planId]:p,[base+'/stored-import-runs/'+run.runId+'/rules']:{items:[r],total:1},[base+'/stored-import-runs/'+run.runId+'/evidence']:{items:e,total:e.length}};
  const f=vi.fn(async(url:string)=>{if(!(url in values))throw Error('Unexpected '+url);return Response.json(values[url])});vi.stubGlobal('fetch',f);
  try{const html=renderToStaticMarkup(createElement(N08CandidatesView,{rule:r,evidence:e}));expect(html).toContain('Показано 5 кандидатов');expect(html).toContain('Исходная строка #1');expect(html).not.toContain(source.normalizedSha256);expect(html).not.toContain(source.declaredProjectHostSha256);expect(html).not.toContain('href=');expect(renderToStaticMarkup(createElement(StoredEvidenceFooter,{e:e[0]!}))).not.toContain(source.normalizedSha256);
   const catalog=catalogFixture.rules.map((row,i)=>({...row,id:i===0?'N-08':'SYN-'+i})),dashboard=await loadDashboard(fw,fp,catalog,null,null,new AbortController().signal,null,null,null,run.runId),ex=JSON.parse(exportDashboard(dashboard));expect(ex.stored.evidence).toEqual(e.map(({normalizedSha256,...row})=>row));expect(ex.stored.plan.sources[0].normalizedSha256).toBe(source.normalizedSha256);
   expect(new Set(f.mock.calls.map(x=>x[0]))).toEqual(new Set(Object.keys(values)));
   expect(await loadStored(fw,fp,run.runId,ids,new AbortController().signal)).toEqual({run,plan:p,rules:[r],evidence:e});
   expect(definiteNoStoredPanelFailure(new ApiError(409,'STORED_PLAN_STALE'),evaluatorV41,fp)).toBe(false)
  }finally{vi.unstubAllGlobals()}
 });
});
