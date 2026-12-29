import {describe,it,expect,vi} from 'vitest';
import {parsePlan,parseRun,parseEvidenceForPlan,validateSnapshot,loadStored,savePending,recoverPending,readPending,planRequest,evaluatorForPlan,evaluatorV30,evaluatorV31,type StoredPlan,type StoredRun,type StoredRule,type StoredEvidence} from './storedImport';
import {corpusSource,corpusKind,overlapPositive,overlapMissingFor,pairOrdinal,type CorpusSourceSnapshot} from './storedSerpCorpusOverlap';
import {hostKind,hostPositive,hostAbsent,hostUnavailable,hostMissingFor,parseHostEvidence,validateHostPartition} from './storedSerpCorpusHost';
const uuid=(n:number)=>'00000000-0000-0000-0000-'+n.toString(16).padStart(12,'0'),h='a'.repeat(64),p=uuid(1),cfg=uuid(2),id=uuid(3),at='2026-01-31T00:00:00.500000Z',expiry='2026-01-31T00:15:00.500000Z';
const day='2026-01-01',old=day+'T00:00:00Z',fresh=day+'T00:00:01Z',fresh2=day+'T00:00:02Z';
const source:CorpusSourceSnapshot={source:corpusSource,importId:id,configVersionId:cfg,sourceVersion:'owner-selection-v1',normalizerRevision:'retained-serp-top10-corpus-v1',bindingRevision:'serp-corpus-binding-v1',normalizedSha256:h,importedAt:day+'T00:01:00.000000Z',observationAt:day+'T00:00:00.000000Z',ageBasis:'OWNER_DECLARED_CORPUS_OLDEST_OBSERVATION',freshness:'STALE',sourceTrust:'OWNER_UPLOADED_UNVERIFIED',populationCoverageKnown:false,authorizesMetricPass:false,receiptSummary:{expectedOriginSha256:h,nativeApiVersion:'3.0.0',searchDomainSha256:h,locationCode:2840,languageCode:'en',device:'DESKTOP',os:'WINDOWS',declaredUtcDay:day,observedAtMin:old,observedAtMax:fresh2,coreSha256:h,sourceSetSha256:h,coreCount:3,eligibleDepth10Count:3,freshEligibleCount:2,selectedPairCount:3,eligiblePairCount:3,freshComparablePairCount:1,memberStatuses:[{ordinal:1,observedAt:old,eligibleDepth10:true,freshAtPlan:false},{ordinal:2,observedAt:fresh,eligibleDepth10:true,freshAtPlan:true},{ordinal:3,observedAt:fresh2,eligibleDepth10:true,freshAtPlan:true}]}};
const plan:StoredPlan={planId:uuid(4),planHash:h,projectId:p,configVersionId:cfg,catalogVersionId:'2026-12-23-v1',createdAt:at,expiresAt:expiry,mode:'STORED_IMPORT_ONLY',ruleIds:['N-03'],sources:[source],maxAgeDays:30,importantUrlSha256:[],supportedRuleIds:['N-03'],unsupportedRuleIds:[],evaluatorRevision:evaluatorV31};
const pair:StoredEvidence={evidenceId:uuid(5),source:corpusSource,importId:id,normalizedSha256:h,kind:corpusKind,ordinal:3,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpCorpusPair:{pairOrdinal:3,leftMemberOrdinal:2,rightMemberOrdinal:3,leftObservedAt:fresh,rightObservedAt:fresh2,commonDistinctUrlCount:3,commonUrlGroups:[{leftItemOrdinals:[1,3],rightItemOrdinals:[2]},{leftItemOrdinals:[4],rightItemOrdinals:[5,6]},{leftItemOrdinals:[7],rightItemOrdinals:[8]}]}};
const rule:StoredRule={ruleId:'N-03',status:'COMPLETED',verdict:'PARTIAL',complete:false,reasonCodes:[overlapPositive],missingSources:overlapMissingFor(overlapPositive),evidenceIds:[pair.evidenceId],matchedEvidenceCount:1,omittedEvidenceCount:0,authorizesMetricPass:false};
const run:StoredRun={runId:uuid(6),projectId:p,planId:plan.planId,mode:'STORED_IMPORT_ONLY',status:'COMPLETED_PARTIAL',configVersionId:cfg,catalogVersionId:plan.catalogVersionId,createdAt:'2026-01-31T00:00:01.000000Z',finishedAt:'2026-01-31T00:00:02.000000Z',selected:1,executionCounts:{COMPLETED:1},verdictCounts:{PARTIAL:1},coverage:{numerator:0,denominator:1,value:0},informative:0,quality:null,evaluatorRevision:evaluatorV31};
const selection={source:corpusSource,importId:id},query={source:'GSC_QUERY_CSV' as const,importId:uuid(8)},known=['N-03','N-01','N-26','N-44','N-14'];


const hostPlan:StoredPlan={...plan,evaluatorRevision:evaluatorV31,ruleIds:['N-14'],supportedRuleIds:['N-14']};
const hostRun:StoredRun={...run,evaluatorRevision:evaluatorV31};
const row=(ordinal:number,matches:{memberOrdinal:number;observedAt:string;itemOrdinals:number[]}[]):StoredEvidence=>({evidenceId:uuid(20+ordinal),source:corpusSource,importId:id,normalizedSha256:h,kind:hostKind,ordinal,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpCorpusHost:{hostOrdinal:ordinal,matchedQueryCount:matches.length,memberMatches:matches}});
const rows=[row(3,[{memberOrdinal:2,observedAt:fresh,itemOrdinals:[1,3,4,7]},{memberOrdinal:3,observedAt:fresh2,itemOrdinals:[2,5,6,8]}]),row(7,[{memberOrdinal:2,observedAt:fresh,itemOrdinals:[10,11,12,13,14,500]}]),row(10,[{memberOrdinal:3,observedAt:fresh2,itemOrdinals:[15,16,17,18,19,499]}])];
const hostRule=(r:StoredEvidence[],reason:string=hostPositive):StoredRule=>({ruleId:'N-14',status:'COMPLETED',verdict:r.length?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources:hostMissingFor(reason),evidenceIds:r.map(x=>x.evidenceId),matchedEvidenceCount:r.length,omittedEvidenceCount:0,authorizesMetricPass:false});
const jointPlan:StoredPlan={...hostPlan,ruleIds:['N-03','N-14'],supportedRuleIds:['N-03','N-14']},jointRun:StoredRun={...hostRun,selected:2,executionCounts:{COMPLETED:2},verdictCounts:{PARTIAL:2},coverage:{numerator:0,denominator:2,value:0}};
describe('V073 exact-host retained inventory',()=>{
 it('masks identities, preserves sparse ordinals and retains singleton and shared groups across all fresh ten-row members',()=>{
  expect(parsePlan(hostPlan,p,known)).toEqual(hostPlan);
  expect(parseRun(hostRun,p,hostPlan)).toEqual(hostRun);
  expect(rows.map(r=>parseEvidenceForPlan(r,hostPlan))).toEqual(rows);
  expect(validateSnapshot(hostRun,hostPlan,[hostRule(rows)],rows)).toEqual({run:hostRun,plan:hostPlan,rules:[hostRule(rows)],evidence:rows});
  expect(rows[0]!.serpCorpusHost!.matchedQueryCount).toBe(2);expect(rows[1]!.serpCorpusHost!.matchedQueryCount).toBe(1);
 });
 it('allows same source ordinal distinct kinds, shares one source and rejects host proof under old V30',()=>{
  expect(parsePlan(jointPlan,p,known)).toEqual(jointPlan);
  expect(validateSnapshot(jointRun,jointPlan,[rule,hostRule(rows)],[pair,...rows]).evidence).toEqual([pair,...rows]);
  const archivedPlan:StoredPlan={...plan,evaluatorRevision:evaluatorV30};
  expect(()=>parseEvidenceForPlan(rows[0],archivedPlan)).toThrow();expect(()=>parseEvidenceForPlan({...pair,serpCorpusHost:null},jointPlan)).toThrow();
 });
 it('rejects malformed or forged host source, ordinal, count, freshness and unexpected typed fields',()=>{
  const r=rows[0]!,body=r.serpCorpusHost!,m=body.memberMatches[0]!;
  for(const x of [{...r,ordinal:31},{...r,normalizedSha256:'b'.repeat(64)},{...r,importId:uuid(45)},{...r,serpCorpusPair:null},{...r,sourceTrust:'VERIFIED'},{...r,serpCorpusHost:{...body,hostSha256:h}},{...r,serpCorpusHost:{...body,matchedQueryCount:1}},{...r,serpCorpusHost:{...body,memberMatches:[{...m,memberOrdinal:1,observedAt:old},body.memberMatches[1]]}},{...r,serpCorpusHost:{...body,memberMatches:[body.memberMatches[1],m]}},{...r,serpCorpusHost:{...body,memberMatches:[{...m,observedAt:fresh2},body.memberMatches[1]]}},{...r,serpCorpusHost:{...body,memberMatches:[{...m,itemOrdinals:[3,3]},body.memberMatches[1]]}}])expect(()=>parseHostEvidence(x,source)).toThrow();
 });
 it('requires complete cross-host ten-row partition, never accepts duplicate, orphan, missing or re-ordered refs',()=>{
  const dup=row(7,[{memberOrdinal:2,observedAt:fresh,itemOrdinals:[1,11,12,13,14,500]}]);
  for(const r of [[rows[0]!,dup,rows[2]!],rows.slice(0,2),[rows[1]!,rows[0]!,rows[2]!]])expect(()=>validateSnapshot(hostRun,hostPlan,[hostRule(r)],r)).toThrow();
  expect(()=>validateHostPartition(source,[])).toThrow();
  expect(()=>validateSnapshot(hostRun,hostPlan,[{...hostRule(rows),verdict:'PASS'} as unknown as StoredRule],rows)).toThrow();
  expect(()=>validateSnapshot(hostRun,hostPlan,[hostRule(rows)],[...rows,row(11,[{memberOrdinal:2,observedAt:fresh,itemOrdinals:[200]}])])).toThrow();
  expect(()=>validateSnapshot(jointRun,jointPlan,[rule,hostRule([pair,...rows])],[pair,...rows])).toThrow();
 });
 it('zero fresh versus one fresh are distinct; no invented no-host outcome',()=>{
  const z:CorpusSourceSnapshot={...source,receiptSummary:{...source.receiptSummary,eligibleDepth10Count:1,freshEligibleCount:0,eligiblePairCount:0,freshComparablePairCount:0,memberStatuses:source.receiptSummary.memberStatuses.map(m=>({...m,eligibleDepth10:m.ordinal===1}))}};
  const zplan:StoredPlan={...hostPlan,sources:[z]},zrun:StoredRun={...hostRun,verdictCounts:{NO_DATA:1}};
  expect(validateSnapshot(zrun,zplan,[hostRule([],hostUnavailable)],[]).rules[0]!.verdict).toBe('NO_DATA');expect(()=>validateSnapshot(zrun,zplan,[hostRule([],hostAbsent)],[])).toThrow();
  const one:CorpusSourceSnapshot={...z,receiptSummary:{...z.receiptSummary,freshEligibleCount:1,memberStatuses:z.receiptSummary.memberStatuses.map(m=>({...m,eligibleDepth10:m.ordinal===2}))}};
  const oneRows=[row(1,[{memberOrdinal:2,observedAt:fresh,itemOrdinals:[1,2,3,4,5,6,7,8,9,10]}])],onePlan={...hostPlan,sources:[one]};
  expect(validateSnapshot(hostRun,onePlan,[hostRule(oneRows)],oneRows).evidence).toEqual(oneRows);
  expect(()=>validateSnapshot(zrun,onePlan,[hostRule([],hostUnavailable)],[])).toThrow();
 });
 it('admits exact N14/N03 family-only and lawful old mixed residual, rejects extra source or duplicate UUID and unknown future revision',()=>{
  const form=(ids:string[],sources:Parameters<typeof planRequest>[2])=>planRequest(cfg,ids,sources,30,[],known);
  expect(evaluatorForPlan([selection],['N-14'])).toBe(evaluatorV31);expect(form(['N-14'],[selection]).sourceImports).toEqual([selection]);expect(form(['N-03','N-14'],[selection]).sourceImports).toEqual([selection]);expect(form(['N-01','N-14'],[query,selection]).sourceImports).toEqual([query,selection]);expect(form(['N-01','N-03','N-14'],[query]).sourceImports).toEqual([query]);
  for(const [ids,sources] of [[['N-14'],[query]],[['N-03','N-14'],[query]],[['N-14'],[query,selection]],[['N-01','N-14'],[selection]],[['N-01','N-14'],[query,{...selection,importId:query.importId}]],[['N-01'],[selection]]] as [string[],Parameters<typeof planRequest>[2]][])expect(()=>form(ids,sources)).toThrow();
  expect(()=>parsePlan({...hostPlan,evaluatorRevision:'stored-import-evaluator-v32'},p,known)).toThrow();expect(()=>parsePlan({...hostPlan,evaluatorRevision:evaluatorV30},p,known)).toThrow();
 });
});

it('V31 F5 recovery stores only the exact pending reference and history does not fetch corpus detail',async()=>{ 
 const values=new Map<string,string>(),ss:Storage={get length(){return values.size},getItem:(k:string)=>values.get(k)??null,setItem:(k:string,v:string)=>{values.set(k,v)},removeItem:(k:string)=>{values.delete(k)},clear:()=>values.clear(),key:(i:number)=>[...values.keys()][i]??null},w=uuid(22),actor='owner',key='synthetic-key-012345';
 const base='/api/v1/projects/'+p,r=base+'/stored-import-runs/'+hostRun.runId,planPath=base+'/stored-import-plans/'+hostPlan.planId;
 const fetch=vi.fn().mockImplementation((url:string)=>Promise.resolve(Response.json(url===r?hostRun:url===planPath?hostPlan:url===r+'/rules'?{items:[hostRule(rows)],total:1}:url===r+'/evidence'?{items:rows,total:rows.length}:null)));vi.stubGlobal('fetch',fetch);
 try{const saved=savePending(ss,w,p,actor,known,hostPlan,key);expect(saved).toEqual({plan:hostPlan,key});expect(JSON.parse([...values.values()][0]!)).toEqual({planId:hostPlan.planId,planHash:hostPlan.planHash,key});expect(()=>readPending(ss,w,p,actor,known)).toThrow();
 expect(await recoverPending(ss,w,p,actor,known,new AbortController().signal)).toEqual(saved);expect(fetch.mock.calls.map(x=>x[0])).toEqual([planPath]);fetch.mockClear();
 expect(await loadStored(w,p,hostRun.runId,known,new AbortController().signal)).toEqual({run:hostRun,plan:hostPlan,rules:[hostRule(rows)],evidence:rows});expect(new Set(fetch.mock.calls.map(x=>x[0]))).toEqual(new Set([r,planPath,r+'/rules',r+'/evidence']));
 }finally{vi.unstubAllGlobals()}
});
it('dense masked inventory accepts 100 singleton hosts across all ten members and rejects 101 or missing rows',()=>{
 const dense:CorpusSourceSnapshot={...source,observationAt:day+'T00:00:01.000000Z',freshness:'FRESH',receiptSummary:{...source.receiptSummary,coreCount:10,eligibleDepth10Count:10,freshEligibleCount:10,selectedPairCount:45,eligiblePairCount:45,freshComparablePairCount:45,observedAtMin:fresh,observedAtMax:fresh,memberStatuses:Array.from({length:10},(_,i)=>({ordinal:i+1,observedAt:fresh,eligibleDepth10:true,freshAtPlan:true}))}};
 const denseRows=Array.from({length:100},(_,i)=>row(i+1,[{memberOrdinal:Math.floor(i/10)+1,observedAt:fresh,itemOrdinals:[i%10+1]}])),densePlan={...hostPlan,sources:[dense]};
 expect(validateSnapshot(hostRun,densePlan,[hostRule(denseRows)],denseRows).evidence).toHaveLength(100);
 expect(()=>validateSnapshot(hostRun,densePlan,[hostRule(denseRows.slice(0,99))],denseRows.slice(0,99))).toThrow();
 expect(()=>parseEvidenceForPlan(row(101,[{memberOrdinal:10,observedAt:fresh,itemOrdinals:[1]}]),densePlan)).toThrow();
 const jointRows=[row(1,Array.from({length:10},(_,i)=>({memberOrdinal:i+1,observedAt:fresh,itemOrdinals:[1,2,3]}))),...Array.from({length:70},(_,i)=>row(i+2,[{memberOrdinal:Math.floor(i/7)+1,observedAt:fresh,itemOrdinals:[i%7+4]}]))],pairs:StoredEvidence[]=[];
 for(let i=1;i<=10;i++)for(let j=i+1;j<=10;j++){const ordinal=pairOrdinal(10,i,j);pairs.push({...pair,evidenceId:uuid(1000+ordinal),ordinal,serpCorpusPair:{pairOrdinal:ordinal,leftMemberOrdinal:i,rightMemberOrdinal:j,leftObservedAt:fresh,rightObservedAt:fresh,commonDistinctUrlCount:3,commonUrlGroups:[{leftItemOrdinals:[1],rightItemOrdinals:[1]},{leftItemOrdinals:[2],rightItemOrdinals:[2]},{leftItemOrdinals:[3],rightItemOrdinals:[3]}]}})}
 const pairRule:StoredRule={...rule,evidenceIds:pairs.map(e=>e.evidenceId),matchedEvidenceCount:45},both={...jointPlan,sources:[dense]};
 expect(validateSnapshot(jointRun,both,[pairRule,hostRule(jointRows)],[...pairs,...jointRows]).evidence).toHaveLength(116);
});
