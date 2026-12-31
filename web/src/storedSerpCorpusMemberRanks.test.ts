import {rankKind,rankPositive,rankAbsent,rankUnavailable,rankMissingFor,parseMemberRankEvidence,validateRankPartition,type RankHostMatch} from './storedSerpCorpusMemberRanks';
import {describe,it,expect,vi} from 'vitest';
import {parsePlan,parseRun,parseEvidenceForPlan,validateSnapshot,loadStored,savePending,recoverPending,readPending,planRequest,evaluatorForPlan,evaluatorV30,evaluatorV31,evaluatorV32,type StoredPlan,type StoredRun,type StoredRule,type StoredEvidence} from './storedImport';
import {corpusSource,corpusKind,overlapPositive,overlapMissingFor,pairOrdinal,type CorpusSourceSnapshot} from './storedSerpCorpusOverlap';
import {hostKind,hostPositive,hostAbsent,hostUnavailable,hostMissingFor,parseHostEvidence,validateHostPartition} from './storedSerpCorpusHost';
const uuid=(n:number)=>'00000000-0000-0000-0000-'+n.toString(16).padStart(12,'0'),h='a'.repeat(64),p=uuid(1),cfg=uuid(2),id=uuid(3),at='2026-01-31T00:00:00.500000Z',expiry='2026-01-31T00:15:00.500000Z';
const day='2026-01-01',old=day+'T00:00:00Z',fresh=day+'T00:00:01Z',fresh2=day+'T00:00:02Z';
const source:CorpusSourceSnapshot={source:corpusSource,importId:id,configVersionId:cfg,sourceVersion:'owner-selection-v1',normalizerRevision:'retained-serp-top10-corpus-v1',bindingRevision:'serp-corpus-binding-v1',normalizedSha256:h,importedAt:day+'T00:01:00.000000Z',observationAt:day+'T00:00:00.000000Z',ageBasis:'OWNER_DECLARED_CORPUS_OLDEST_OBSERVATION',freshness:'STALE',sourceTrust:'OWNER_UPLOADED_UNVERIFIED',populationCoverageKnown:false,authorizesMetricPass:false,receiptSummary:{expectedOriginSha256:h,nativeApiVersion:'3.0.0',searchDomainSha256:h,locationCode:2840,languageCode:'en',device:'DESKTOP',os:'WINDOWS',declaredUtcDay:day,observedAtMin:old,observedAtMax:fresh2,coreSha256:h,sourceSetSha256:h,coreCount:3,eligibleDepth10Count:3,freshEligibleCount:2,selectedPairCount:3,eligiblePairCount:3,freshComparablePairCount:1,memberStatuses:[{ordinal:1,observedAt:old,eligibleDepth10:true,freshAtPlan:false},{ordinal:2,observedAt:fresh,eligibleDepth10:true,freshAtPlan:true},{ordinal:3,observedAt:fresh2,eligibleDepth10:true,freshAtPlan:true}]}};
const plan:StoredPlan={planId:uuid(4),planHash:h,projectId:p,configVersionId:cfg,catalogVersionId:'2026-12-23-v1',createdAt:at,expiresAt:expiry,mode:'STORED_IMPORT_ONLY',ruleIds:['N-03'],sources:[source],maxAgeDays:30,importantUrlSha256:[],supportedRuleIds:['N-03'],unsupportedRuleIds:[],evaluatorRevision:evaluatorV31};
const pair:StoredEvidence={evidenceId:uuid(5),source:corpusSource,importId:id,normalizedSha256:h,kind:corpusKind,ordinal:3,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpCorpusPair:{pairOrdinal:3,leftMemberOrdinal:2,rightMemberOrdinal:3,leftObservedAt:fresh,rightObservedAt:fresh2,commonDistinctUrlCount:3,commonUrlGroups:[{leftItemOrdinals:[1,3],rightItemOrdinals:[2]},{leftItemOrdinals:[4],rightItemOrdinals:[5,6]},{leftItemOrdinals:[7],rightItemOrdinals:[8]}]}};
const rule:StoredRule={ruleId:'N-03',status:'COMPLETED',verdict:'PARTIAL',complete:false,reasonCodes:[overlapPositive],missingSources:overlapMissingFor(overlapPositive),evidenceIds:[pair.evidenceId],matchedEvidenceCount:1,omittedEvidenceCount:0,authorizesMetricPass:false};
const run:StoredRun={runId:uuid(6),projectId:p,planId:plan.planId,mode:'STORED_IMPORT_ONLY',status:'COMPLETED_PARTIAL',configVersionId:cfg,catalogVersionId:plan.catalogVersionId,createdAt:'2026-01-31T00:00:01.000000Z',finishedAt:'2026-01-31T00:00:02.000000Z',selected:1,executionCounts:{COMPLETED:1},verdictCounts:{PARTIAL:1},coverage:{numerator:0,denominator:1,value:0},informative:0,quality:null,evaluatorRevision:evaluatorV31};
const selection={source:corpusSource,importId:id},query={source:'GSC_QUERY_CSV' as const,importId:uuid(8)},known=['N-03','N-01','N-26','N-44','N-14','N-15'];


const hostPlan:StoredPlan={...plan,evaluatorRevision:evaluatorV31,ruleIds:['N-14'],supportedRuleIds:['N-14']};
const hostRun:StoredRun={...run,evaluatorRevision:evaluatorV31};
const row=(ordinal:number,matches:{memberOrdinal:number;observedAt:string;itemOrdinals:number[]}[]):StoredEvidence=>({evidenceId:uuid(20+ordinal),source:corpusSource,importId:id,normalizedSha256:h,kind:hostKind,ordinal,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpCorpusHost:{hostOrdinal:ordinal,matchedQueryCount:matches.length,memberMatches:matches}});
const rows=[row(3,[{memberOrdinal:2,observedAt:fresh,itemOrdinals:[1,3,4,7]},{memberOrdinal:3,observedAt:fresh2,itemOrdinals:[2,5,6,8]}]),row(7,[{memberOrdinal:2,observedAt:fresh,itemOrdinals:[10,11,12,13,14,500]}]),row(10,[{memberOrdinal:3,observedAt:fresh2,itemOrdinals:[15,16,17,18,19,499]}])];
const hostRule=(r:StoredEvidence[],reason:string=hostPositive):StoredRule=>({ruleId:'N-14',status:'COMPLETED',verdict:r.length?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources:hostMissingFor(reason),evidenceIds:r.map(x=>x.evidenceId),matchedEvidenceCount:r.length,omittedEvidenceCount:0,authorizesMetricPass:false});
const jointPlan:StoredPlan={...hostPlan,ruleIds:['N-03','N-14'],supportedRuleIds:['N-03','N-14']},jointRun:StoredRun={...hostRun,selected:2,executionCounts:{COMPLETED:2},verdictCounts:{PARTIAL:2},coverage:{numerator:0,denominator:2,value:0}};

const rankRow=(ordinal:number,observedAt:string,hostMatches:RankHostMatch[]):StoredEvidence=>({evidenceId:uuid(2000+ordinal),source:corpusSource,importId:id,normalizedSha256:h,kind:rankKind,ordinal,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpCorpusMemberRanks:{memberOrdinal:ordinal,observedAt,hostMatches}});
const witness=(hostOrdinal:number,ranks:number[],items:number[]):RankHostMatch=>({hostOrdinal,minRankGroup:ranks[0]!,bestItemOrdinal:items[0]!,rows:ranks.map((rankGroup,i)=>({rankGroup,itemOrdinal:items[i]!}))});
const ranks=[rankRow(2,fresh,[witness(3,[1,2,3,4],[1,3,4,7]),witness(7,[5,6,7,8,9,10],[10,11,12,13,14,500])]),rankRow(3,fresh2,[witness(3,[1,2,3,4],[2,5,6,8]),witness(10,[5,6,7,8,9,10],[15,16,17,18,19,499])])];
const rankRule=(r:StoredEvidence[],reason:string=rankPositive):StoredRule=>({ruleId:'N-15',status:'COMPLETED',verdict:r.length?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources:rankMissingFor(reason),evidenceIds:r.map(x=>x.evidenceId),matchedEvidenceCount:r.length,omittedEvidenceCount:0,authorizesMetricPass:false});
const rankPlan:StoredPlan={...hostPlan,evaluatorRevision:evaluatorV32,ruleIds:['N-15'],supportedRuleIds:['N-15']},rankRun:StoredRun={...hostRun,evaluatorRevision:evaluatorV32};
const bothPlan:StoredPlan={...rankPlan,ruleIds:['N-14','N-15'],supportedRuleIds:['N-14','N-15']},bothRun:StoredRun={...rankRun,selected:2,executionCounts:{COMPLETED:2},verdictCounts:{PARTIAL:2},coverage:{numerator:0,denominator:2,value:0}};
const allPlan:StoredPlan={...rankPlan,ruleIds:['N-03','N-14','N-15'],supportedRuleIds:['N-03','N-14','N-15']},allRun:StoredRun={...rankRun,selected:3,executionCounts:{COMPLETED:3},verdictCounts:{PARTIAL:3},coverage:{numerator:0,denominator:3,value:0}};
describe('V074 retained exact organic rank groups',()=>{
 it('masks identities, preserves sparse members and original item ordinals, checks exact partitions with optional N14',()=>{
  expect(parsePlan(rankPlan,p,known)).toEqual(rankPlan);
  expect(parseRun(rankRun,p,rankPlan)).toEqual(rankRun);
  expect(ranks.map(r=>parseEvidenceForPlan(r,rankPlan))).toEqual(ranks);
  expect(validateSnapshot(rankRun,rankPlan,[rankRule(ranks)],ranks).evidence).toEqual(ranks);
  expect(validateSnapshot(allRun,allPlan,[rule,hostRule(rows),rankRule(ranks)],[pair,...rows,...ranks]).evidence).toEqual([pair,...rows,...ranks]);
  const mismatched=rankRow(2,fresh,[witness(4,[1,2,3,4],[1,3,4,7]),witness(7,[5,6,7,8,9,10],[10,11,12,13,14,500])]);
  expect(()=>validateSnapshot(bothRun,bothPlan,[hostRule(rows),rankRule([mismatched,ranks[1]!])],[...rows,mismatched,ranks[1]!])).toThrow();
 });
 it('rejects malformed min/best, rank/item partition, stale source and stray typed fields',()=>{
  const r=ranks[0]!,m=r.serpCorpusMemberRanks!,a=m.hostMatches[0]!,b=m.hostMatches[1]!;
  for(const x of [{...r,ordinal:1},{...r,ordinal:-0},{...r,normalizedSha256:'b'.repeat(64)},{...r,serpCorpusHost:null},{...r,serpCorpusMemberRanks:{...m,observedAt:old}},{...r,serpCorpusMemberRanks:{...m,hostMatches:[{...a,minRankGroup:2},b]}},{...r,serpCorpusMemberRanks:{...m,hostMatches:[{...a,bestItemOrdinal:3},b]}},{...r,serpCorpusMemberRanks:{...m,hostMatches:[a,{...b,hostOrdinal:a.hostOrdinal}]}},{...r,serpCorpusMemberRanks:{...m,hostMatches:[a,{...b,rows:[{rankGroup:1,itemOrdinal:10},...b.rows.slice(1)]}]}},{...r,serpCorpusMemberRanks:{...m,hostMatches:[a,{...b,rows:b.rows.slice(1)}]}},{...r,serpCorpusMemberRanks:{...m,hostMatches:[a,{...b,rows:[{rankGroup:5,itemOrdinal:4},...b.rows.slice(1)],bestItemOrdinal:4}]}}])expect(()=>parseMemberRankEvidence(x,source)).toThrow();
  expect(()=>parseEvidenceForPlan(r,hostPlan)).toThrow();
  expect(()=>parseEvidenceForPlan({...rows[0],serpCorpusMemberRanks:null},bothPlan)).toThrow();
 });
 it('exact f count, cross-kind and no-data reason, f=0 and f=1',()=>{
  expect(()=>validateSnapshot(rankRun,rankPlan,[rankRule(ranks.slice(0,1))],ranks.slice(0,1))).toThrow();
  expect(()=>validateSnapshot(rankRun,rankPlan,[rankRule([...ranks].reverse())],[...ranks].reverse())).toThrow();
  expect(()=>validateSnapshot(bothRun,bothPlan,[hostRule(rows),rankRule([rows[0]!,ranks[0]!])],[...rows,ranks[0]!])).toThrow();
  const z:CorpusSourceSnapshot={...source,receiptSummary:{...source.receiptSummary,eligibleDepth10Count:1,freshEligibleCount:0,eligiblePairCount:0,freshComparablePairCount:0,memberStatuses:source.receiptSummary.memberStatuses.map(m=>({...m,eligibleDepth10:m.ordinal===1}))}};
  const zplan={...rankPlan,sources:[z]},zrun={...rankRun,verdictCounts:{NO_DATA:1}};
  expect(validateSnapshot(zrun,zplan,[rankRule([],rankUnavailable)],[]).rules[0]!.verdict).toBe('NO_DATA');expect(()=>validateSnapshot(zrun,zplan,[rankRule([],rankAbsent)],[])).toThrow();
  const one:CorpusSourceSnapshot={...z,receiptSummary:{...z.receiptSummary,freshEligibleCount:1,memberStatuses:z.receiptSummary.memberStatuses.map(m=>({...m,eligibleDepth10:m.ordinal===2}))}};
  const member=rankRow(2,fresh,[witness(1,[1,2,3,4,5,6,7,8,9,10],[1,2,3,4,5,6,7,8,9,10])]);
  expect(validateSnapshot(rankRun,{...rankPlan,sources:[one]},[rankRule([member])],[member]).evidence).toEqual([member]);
  expect(()=>validateRankPartition(source,[])).toThrow();
 });
 it('shares one source with all previous combinations, exact old residual, rejects extra source and unknown33',()=>{
  const form=(ids:string[],sources:Parameters<typeof planRequest>[2])=>planRequest(cfg,ids,sources,30,[],known);
  for(const ids of [['N-15'],['N-03','N-15'],['N-14','N-15'],['N-03','N-14','N-15']]){
   expect(evaluatorForPlan([selection],ids)).toBe(evaluatorV32);
   expect(form(ids,[selection]).sourceImports).toEqual([selection]);expect(()=>form(ids,[query])).toThrow();expect(()=>form(ids,[query,selection])).toThrow();
   expect(form(['N-01',...ids],[query,selection]).sourceImports).toEqual([query,selection]);expect(form(['N-01',...ids],[query]).sourceImports).toEqual([query]);
  }
  expect(()=>form(['N-01','N-15'],[selection])).toThrow();expect(()=>form(['N-01','N-15'],[query,{...selection,importId:query.importId}])).toThrow();
  expect(()=>parsePlan({...rankPlan,evaluatorRevision:'stored-import-evaluator-v35'},p,known)).toThrow();;
  expect(()=>parsePlan({...rankPlan,evaluatorRevision:'stored-import-evaluator-v37'},p,known)).toThrow();
  const archived={...hostPlan,ruleIds:['N-14','N-15'],unsupportedRuleIds:['N-15']};
  const skipped:StoredRule={ruleId:'N-15',status:'SKIPPED',verdict:'NO_DATA',complete:false,reasonCodes:['RULE_UNSUPPORTED'],missingSources:[],evidenceIds:[],matchedEvidenceCount:0,omittedEvidenceCount:0};
  // Archived unsupported rule does not relax the old mixed-residual admission. The actual valid mixed historical case with GSC is tested in storedImport.test.ts.
  expect(()=>parsePlan(archived,p,known)).toThrow();
 });
 it('dense masked 110 and 126 physical independent evidence',()=>{
  const dense:CorpusSourceSnapshot={...source,observationAt:day+'T00:00:01.000000Z',freshness:'FRESH',receiptSummary:{...source.receiptSummary,coreCount:10,eligibleDepth10Count:10,freshEligibleCount:10,selectedPairCount:45,eligiblePairCount:45,freshComparablePairCount:45,observedAtMin:fresh,observedAtMax:fresh,memberStatuses:Array.from({length:10},(_,i)=>({ordinal:i+1,observedAt:fresh,eligibleDepth10:true,freshAtPlan:true}))}};
  const denseHosts=Array.from({length:100},(_,i)=>row(i+1,[{memberOrdinal:Math.floor(i/10)+1,observedAt:fresh,itemOrdinals:[i%10+1]}]));
  const denseRanks=Array.from({length:10},(_,i)=>rankRow(i+1,fresh,Array.from({length:10},(_,j)=>witness(i*10+j+1,[j+1],[j+1]))));
  expect(validateSnapshot(bothRun,{...bothPlan,sources:[dense]},[hostRule(denseHosts),rankRule(denseRanks)],[...denseHosts,...denseRanks]).evidence).toHaveLength(110);
  const jointHosts=[row(1,Array.from({length:10},(_,i)=>({memberOrdinal:i+1,observedAt:fresh,itemOrdinals:[1,2,3]}))),...Array.from({length:70},(_,i)=>row(i+2,[{memberOrdinal:Math.floor(i/7)+1,observedAt:fresh,itemOrdinals:[i%7+4]}]))];
  const jointRanks=Array.from({length:10},(_,i)=>rankRow(i+1,fresh,[witness(1,[1,2,3],[1,2,3]),...Array.from({length:7},(_,j)=>witness(2+7*i+j,[j+4],[j+4]))]));
  const pairs:StoredEvidence[]=[];for(let i=1;i<=10;i++)for(let j=i+1;j<=10;j++){const ordinal=pairOrdinal(10,i,j);pairs.push({...pair,evidenceId:uuid(1000+ordinal),ordinal,serpCorpusPair:{pairOrdinal:ordinal,leftMemberOrdinal:i,rightMemberOrdinal:j,leftObservedAt:fresh,rightObservedAt:fresh,commonDistinctUrlCount:3,commonUrlGroups:[{leftItemOrdinals:[1],rightItemOrdinals:[1]},{leftItemOrdinals:[2],rightItemOrdinals:[2]},{leftItemOrdinals:[3],rightItemOrdinals:[3]}]}})}
  const pairRule:StoredRule={...rule,evidenceIds:pairs.map(e=>e.evidenceId),matchedEvidenceCount:45};
  expect(validateSnapshot(allRun,{...allPlan,sources:[dense]},[pairRule,hostRule(jointHosts),rankRule(jointRanks)],[...pairs,...jointHosts,...jointRanks]).evidence).toHaveLength(126);
 });
});
it('V32 F5 recovery stores only the exact pending reference and history does not fetch corpus detail',async()=>{ 
 const values=new Map<string,string>(),ss:Storage={get length(){return values.size},getItem:(k:string)=>values.get(k)??null,setItem:(k:string,v:string)=>{values.set(k,v)},removeItem:(k:string)=>{values.delete(k)},clear:()=>values.clear(),key:(i:number)=>[...values.keys()][i]??null},w=uuid(22),actor='owner',key='synthetic-key-012345';
 const base='/api/v1/projects/'+p,r=base+'/stored-import-runs/'+rankRun.runId,planPath=base+'/stored-import-plans/'+rankPlan.planId;
 const fetch=vi.fn().mockImplementation((url:string)=>Promise.resolve(Response.json(url===r?rankRun:url===planPath?rankPlan:url===r+'/rules'?{items:[rankRule(ranks)],total:1}:url===r+'/evidence'?{items:ranks,total:ranks.length}:null)));vi.stubGlobal('fetch',fetch);
 try{const saved=savePending(ss,w,p,actor,known,rankPlan,key);expect(saved).toEqual({plan:rankPlan,key});expect(JSON.parse([...values.values()][0]!)).toEqual({planId:rankPlan.planId,planHash:rankPlan.planHash,key});expect(()=>readPending(ss,w,p,actor,known)).toThrow();
 expect(await recoverPending(ss,w,p,actor,known,new AbortController().signal)).toEqual(saved);expect(fetch.mock.calls.map(x=>x[0])).toEqual([planPath]);fetch.mockClear();
 expect(await loadStored(w,p,rankRun.runId,known,new AbortController().signal)).toEqual({run:rankRun,plan:rankPlan,rules:[rankRule(ranks)],evidence:ranks});expect(new Set(fetch.mock.calls.map(x=>x[0]))).toEqual(new Set([r,planPath,r+'/rules',r+'/evidence']));
 }finally{vi.unstubAllGlobals()}
});
