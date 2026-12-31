import {describe,it,expect,vi} from 'vitest';
import {featureFixture,featureRun,fw,fp,fc,fh,fi,eid,obs} from './storedSerpFeatureBlock.testFixtures';
import {featureKind,featurePositive,featureAbsent,featureStale,featureCorrection,featureEmpty,featureMissingFor,featureOutcome,parseFeatureEvidence,validateFeaturePartition,verifyFeatureSummary} from './storedSerpFeatureBlock';
import {serpSource,serpKind,denseSerpRows,deriveSerpWitnesses,resolveSerpGroups,type SerpEvidence} from './storedSerpAdvanced';
import {importSummaryOf} from './serpAdvanced';
import {corpusSource,corpusKind,pairOrdinal,overlapPositive,overlapMissingFor,type CorpusSourceSnapshot} from './storedSerpCorpusOverlap';
import {hostKind,hostPositive,hostMissingFor} from './storedSerpCorpusHost';
import {rankKind,rankPositive,rankMissingFor} from './storedSerpCorpusMemberRanks';
import {parsePlan,parseRule,parseEvidenceForPlan,validateSnapshot,planRequest,evaluatorForPlan,evaluatorV33,createPlan,loadStored,savePending,recoverPending,readPending,type StoredEvidence,type StoredRule,type StoredPlan,type SourceSelection} from './storedImport';
const families=['N-44','N-45','N-46','S-12'],corpusRules=['N-03','N-14','N-15'],known=['N-04',...families,...corpusRules,'N-01','M-01'];
const uid=(n:number)=>'82000000-0000-0000-0000-'+n.toString(16).padStart(12,'0'),selection={source:serpSource,importId:fi},corpusSelection={source:corpusSource,importId:uid(1)},gsc:SourceSelection={source:'GSC_QUERY_CSV',importId:uid(2)},elmo:SourceSelection={source:'ELMO',importId:uid(3)};
const form=(ids:string[],sources:SourceSelection[])=>planRequest(fc,ids,sources,30,[],known);
const good=(fn:()=>unknown)=>{try{fn();return true}catch{return false}};
function ruleOf(id:string,reason:string,missingSources:string[],refs:StoredEvidence[]):StoredRule{return {ruleId:id,status:'COMPLETED',verdict:refs.length?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources,evidenceIds:refs.map(e=>e.evidenceId),matchedEvidenceCount:refs.length,omittedEvidenceCount:0,authorizesMetricPass:false}}
describe('V075 top-level retained SERP feature observation, not intent or current search',()=>{
 it('masks gap ordinals and retains unsafe snippet and empty PAA without legacy children',async()=>{
  const f=await featureFixture();expect(parsePlan(f.plan,fp,known)).toEqual(f.plan);expect(featureOutcome(f.source)).toEqual({reason:featurePositive,count:2,featured:1,paa:1});expect(f.evidence.map(e=>e.serpFeatureBlock)).toEqual([{itemOrdinal:3,blockType:'FEATURED_SNIPPET',observedAt:obs},{itemOrdinal:4,blockType:'PEOPLE_ALSO_ASK',observedAt:obs}]);expect(validateSnapshot(f.run,f.plan,[f.rule],f.evidence)).toEqual({run:f.run,plan:f.plan,rules:[f.rule],evidence:f.evidence});
  expect(f.evidence.map(e=>parseEvidenceForPlan(e,f.plan))).toEqual(f.evidence);expect(deriveSerpWitnesses('N-44',f.source,denseSerpRows(f.receipt)).verdict).toBe('NO_DATA');expect(deriveSerpWitnesses('N-45',f.source,denseSerpRows(f.receipt)).verdict).toBe('NO_DATA');
  const summary=importSummaryOf(f.imported);await verifyFeatureSummary(f.source,fw,fp,summary,f.scope);await expect(verifyFeatureSummary(f.source,fw,fp,{...summary,importId:uid(4)},f.scope)).rejects.toThrow();await expect(verifyFeatureSummary(f.source,fw,fp,summary,{...f.scope,hostHash:'b'.repeat(64)})).rejects.toThrow();await expect(verifyFeatureSummary(f.source,uid(4),fp)).rejects.toThrow();
 });
 it('five frozen outcomes, stale before correction, listed-only and inclusive microsecond cutoff',async()=>{
  expect(featureOutcome(undefined).reason).toBe(featureAbsent);
  const empty=await featureFixture({count:0}),correction=await featureFixture({corrected:true}),cutoff=await featureFixture({planAt:'2027-01-21T00:00:00.000000Z',maxAgeDays:90}),stale=await featureFixture({corrected:true,planAt:'2027-01-21T00:00:00.000001Z',maxAgeDays:90});
  for(const [f,reason] of [[empty,featureEmpty],[correction,featureCorrection],[cutoff,featurePositive],[stale,featureStale]] as const){expect(f.rule.reasonCodes).toEqual([reason]);expect(f.rule.missingSources).toEqual(featureMissingFor(reason));expect(validateSnapshot(f.run,f.plan,[f.rule],f.evidence).rules).toEqual([f.rule])}
  expect(empty.source.receipt.typeSummary.every(t=>t.listed)).toBe(true);expect(empty.rule.matchedEvidenceCount).toBe(0);
  for(const f of [empty,stale,correction])expect(()=>parseFeatureEvidence({...cutoff.evidence[0],normalizedSha256:f.source.normalizedSha256},f.source)).toThrow();
 });
 it('tight closed shape, native range, exact type partition, no duplicates, orphans or forged outcomes',async()=>{
  const f=await featureFixture(),e=f.evidence[0]!,block=e.serpFeatureBlock!;
  for(const bad of [{...e,ordinal:-0},{...e,ordinal:3.1},{...e,ordinal:'3'},{...e,ordinal:7},{...e,source:'ELMO'},{...e,kind:serpKind},{...e,evidenceId:'bad'},{...e,importId:uid(90)},{...e,normalizedSha256:'c'.repeat(64)},{...e,sourceTrust:'VERIFIED'},{...e,serpRow:null},{...e,serpFeatureBlock:{...block,itemOrdinal:4}},{...e,serpFeatureBlock:{...block,blockType:'LOCAL_PACK'}},{...e,serpFeatureBlock:{...block,observedAt:obs.replace('Z','.000Z')}},{...e,serpFeatureBlock:{...block,title:'raw'}},{...e,serpFeatureBlock:null}])expect(()=>parseFeatureEvidence(bad,f.source)).toThrow();
  for(const bad of [{...f.rule,matchedEvidenceCount:-0},{...f.rule,omittedEvidenceCount:-0},{...f.rule,complete:true},{...f.rule,authorizesMetricPass:true},{...f.rule,reasonCodes:[featureAbsent]},{...f.rule,missingSources:[...f.rule.missingSources].reverse()},{...f.rule,serpWitnessGroups:[]},{...f.rule,verdict:'PASS'}])expect(()=>parseRule(bad,known,evaluatorV33)).toThrow();
  const reversed=[...f.evidence].reverse(),changed={...f.evidence[1]!,serpFeatureBlock:{...f.evidence[1]!.serpFeatureBlock!,blockType:'FEATURED_SNIPPET' as const}};
  expect(()=>validateSnapshot(f.run,f.plan,[{...f.rule,evidenceIds:reversed.map(e=>e.evidenceId)}],reversed)).toThrow();
  expect(()=>validateSnapshot(f.run,f.plan,[f.rule],[e,changed])).toThrow();
  expect(()=>validateSnapshot(f.run,f.plan,[{...f.rule,evidenceIds:[e.evidenceId],matchedEvidenceCount:1}],[e])).toThrow();
  expect(()=>validateSnapshot(f.run,f.plan,[f.rule],[...f.evidence,{...e,evidenceId:uid(99)}])).toThrow();
  expect(()=>validateFeaturePartition(f.source,[block,block])).toThrow();expect(()=>parsePlan({...f.plan,evaluatorRevision:'stored-import-evaluator-v35'},fp,known)).toThrow();;
  expect(()=>parsePlan({...f.plan,evaluatorRevision:'stored-import-evaluator-v37'},fp,known)).toThrow();
 });
 it('exact residual admission oracle over all 512 old rule subsets and 16 source selections',()=>{
  const oldRules=[...families,...corpusRules,'N-01','M-01'],allSources=[selection,corpusSelection,gsc,elmo];
  for(let mask=0;mask<2**oldRules.length;mask++)for(let select=0;select<16;select++){
   const old=oldRules.filter((_,i)=>mask>>i&1),sources=allSources.filter((_,i)=>select>>i&1),pure=old.every(r=>families.includes(r)),residual=old.some(r=>families.includes(r))?sources:sources.filter(s=>s.source!==serpSource);
   const expected=pure?sources.length===1&&sources[0]!.source===serpSource&&(old.length===0||good(()=>form(old,residual))):residual.length>0&&good(()=>form(old,residual));
   const ids=['N-04',...old];expect(evaluatorForPlan(sources,ids)).toBe(evaluatorV33);expect(good(()=>form(ids,sources)),JSON.stringify({ids,sources})).toBe(expected);
  }
  expect(()=>form(['N-04','N-15'],[selection,{...corpusSelection,importId:fi}])).toThrow();expect(()=>form(['N-04'],[selection,selection])).toThrow();expect(()=>form(['N-04','N-01'],[selection])).toThrow();expect(form(['N-04','N-44','N-01'],[selection]).sourceImports).toEqual([selection]);expect(form(['N-04','N-15','N-44','N-01'],[selection]).sourceImports).toEqual([selection]);
 });
 it('same standalone source can retain independent feature and legacy SERP_ROW at same numeric ordinal, correction does not change legacy results',async()=>{
  for(const corrected of [false,true]){
   const f=await featureFixture({legacy:true,corrected}),dense=denseSerpRows(f.receipt),d=deriveSerpWitnesses('N-45',f.source,dense);
   const ev:SerpEvidence[]=d.refs.map(n=>({evidenceId:uid(200+n),source:serpSource,importId:fi,normalizedSha256:f.source.normalizedSha256,kind:serpKind,ordinal:n,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpRow:dense[n-1]!}));
   const oldRule:StoredRule={...ruleOf('N-45',d.reasonCodes[0]!,d.missingSources,ev),matchedEvidenceCount:d.matchedEvidenceCount,omittedEvidenceCount:d.omittedEvidenceCount,serpWitnessGroups:resolveSerpGroups(d.groups,new Map(ev.map(e=>[e.ordinal,e.evidenceId])))};
   const plan:StoredPlan={...f.plan,ruleIds:['N-04','N-45'],supportedRuleIds:['N-04','N-45']},rules=[f.rule,oldRule],evidence=[...f.evidence,...ev],run=featureRun(plan,rules);
   expect(oldRule.verdict).toBe('PARTIAL');expect(f.rule.verdict).toBe(corrected?'NO_DATA':'PARTIAL');if(!corrected)expect(f.evidence.some(e=>ev.some(old=>old.ordinal===e.ordinal))).toBe(true);
   expect(validateSnapshot(run,plan,rules,evidence,undefined,undefined,undefined,undefined,undefined,undefined,undefined,f.imported).evidence).toEqual(evidence);
   expect(()=>validateSnapshot(run,plan,[{...f.rule,evidenceIds:ev.map(e=>e.evidenceId),matchedEvidenceCount:ev.length},oldRule],evidence,undefined,undefined,undefined,undefined,undefined,undefined,undefined,f.imported)).toThrow();
  }
 });
 it('real masked frontend validation for dense 100 + independent 216/209 physical identities',async()=>{
  for(const [n,k,total] of [[10,90,216],[9,100,209]] as const){
   const f=await featureFixture({count:k}),members=Array.from({length:n},(_,i)=>({ordinal:i+1,observedAt:obs,eligibleDepth10:true,freshAtPlan:true})),pairsCount=n*(n-1)/2;
   const source:CorpusSourceSnapshot={source:corpusSource,importId:corpusSelection.importId,configVersionId:fc,sourceVersion:'owner-selection-v1',normalizerRevision:'retained-serp-top10-corpus-v1',bindingRevision:'serp-corpus-binding-v1',normalizedSha256:fh,importedAt:f.source.importedAt,observationAt:f.source.observationAt,ageBasis:'OWNER_DECLARED_CORPUS_OLDEST_OBSERVATION',freshness:'FRESH',sourceTrust:'OWNER_UPLOADED_UNVERIFIED',populationCoverageKnown:false,authorizesMetricPass:false,receiptSummary:{expectedOriginSha256:fh,nativeApiVersion:'3.0.0',searchDomainSha256:fh,locationCode:2840,languageCode:'en',device:'DESKTOP',os:'WINDOWS',declaredUtcDay:obs.slice(0,10),observedAtMin:obs,observedAtMax:obs,coreSha256:fh,sourceSetSha256:fh,coreCount:n,eligibleDepth10Count:n,freshEligibleCount:n,selectedPairCount:pairsCount,eligiblePairCount:pairsCount,freshComparablePairCount:pairsCount,memberStatuses:members}};
   const common={source:corpusSource,importId:source.importId,normalizedSha256:fh,sourceTrust:'OWNER_UPLOADED_UNVERIFIED' as const};
   const pairs:StoredEvidence[]=[];for(let i=1;i<=n;i++)for(let j=i+1;j<=n;j++){const ordinal=pairOrdinal(n,i,j);pairs.push({...common,evidenceId:uid(1000+ordinal),kind:corpusKind,ordinal,serpCorpusPair:{pairOrdinal:ordinal,leftMemberOrdinal:i,rightMemberOrdinal:j,leftObservedAt:obs,rightObservedAt:obs,commonDistinctUrlCount:3,commonUrlGroups:[1,2,3].map(x=>({leftItemOrdinals:[x],rightItemOrdinals:[x]}))}})}
   const hosts:StoredEvidence[]=[{...common,evidenceId:uid(2001),kind:hostKind,ordinal:1,serpCorpusHost:{hostOrdinal:1,matchedQueryCount:n,memberMatches:members.map(m=>({memberOrdinal:m.ordinal,observedAt:obs,itemOrdinals:[1,2,3]}))}},...Array.from({length:n*7},(_,i)=>({...common,evidenceId:uid(2002+i),kind:hostKind,ordinal:i+2,serpCorpusHost:{hostOrdinal:i+2,matchedQueryCount:1,memberMatches:[{memberOrdinal:Math.floor(i/7)+1,observedAt:obs,itemOrdinals:[i%7+4]}]}}))];
   const ranks:StoredEvidence[]=members.map(m=>({...common,evidenceId:uid(3000+m.ordinal),kind:rankKind,ordinal:m.ordinal,serpCorpusMemberRanks:{memberOrdinal:m.ordinal,observedAt:obs,hostMatches:[{hostOrdinal:1,minRankGroup:1,bestItemOrdinal:1,rows:[1,2,3].map(i=>({rankGroup:i,itemOrdinal:i}))},...Array.from({length:7},(_,i)=>({hostOrdinal:2+7*(m.ordinal-1)+i,minRankGroup:i+4,bestItemOrdinal:i+4,rows:[{rankGroup:i+4,itemOrdinal:i+4}]}))]}}));
   const plan:StoredPlan={...f.plan,ruleIds:['N-03','N-04','N-14','N-15'],supportedRuleIds:['N-03','N-04','N-14','N-15'],sources:[source,f.source]},rules=[ruleOf('N-03',overlapPositive,overlapMissingFor(overlapPositive),pairs),f.rule,ruleOf('N-14',hostPositive,hostMissingFor(hostPositive),hosts),ruleOf('N-15',rankPositive,rankMissingFor(rankPositive),ranks)],evidence=[...pairs,...f.evidence,...hosts,...ranks];
   expect(validateSnapshot(featureRun(plan,rules),plan,rules,evidence).evidence).toHaveLength(total);
   if(n===10){const {page,row:aiRow,rule:aiRule}=await import('./storedGscAiPage.testFixtures'),ai=Array.from({length:100},(_,i)=>aiRow(i+1)),oldRules=[...rules,aiRule('RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS',1000,ai)],mixed:StoredPlan={...plan,evaluatorRevision:'stored-import-evaluator-v34',ruleIds:[...plan.ruleIds,'S-06'],supportedRuleIds:[...plan.supportedRuleIds,'S-06'],sources:[...plan.sources,page]};
    expect(validateSnapshot(featureRun(mixed,oldRules),mixed,oldRules,[...evidence,...ai]).evidence).toHaveLength(316);
    const f09=await import('./storedF09.testFixtures'),{f09Positive}=await import('./storedF09'),{aiPageScope,aiPageMissingFor}=await import('./storedGscAiPage'),{queryCollectionPositive,queryCollectionMissingFor}=await import('./storedImport');
    const newRefs=Array.from({length:50},(_,i)=>f09.pair(i+1,500-i)).flat();
    const querySource:import('./storedImport').QuerySourceSnapshot={...f09.page,source:'GSC_QUERY_CSV',importId:uid(9001),normalizerRevision:'gsc-query-csv-v1',normalizedSha256:'b'.repeat(64),startDate:'2026-09-24',scope:'OVERALL',propertyKind:'DOMAIN',country:'USA',device:'DESKTOP',attribution:'PROPERTY_LEVEL_ONLY'};
    const qrefs:StoredEvidence[]=Array.from({length:100},(_,i)=>({evidenceId:uid(10000+i),source:'GSC_QUERY_CSV',importId:querySource.importId,normalizedSha256:querySource.normalizedSha256,kind:'QUERY',ordinal:i+1,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',analyticsRow:{ordinal:i+1,querySha256:(i+1).toString(16).padStart(64,'0'),clicks:null,impressions:1,ctr:null,position:null,n07Candidate:false,zeroEncoded:[]}}));
    const s06:StoredRule={...aiRule(aiPageScope),missingSources:aiPageMissingFor(aiPageScope)},qrule=ruleOf('N-01',queryCollectionPositive,queryCollectionMissingFor(queryCollectionPositive),qrefs),allRules=[...rules,s06,qrule,f09.rule(f09Positive,500,newRefs)],f09Plan:StoredPlan={...mixed,evaluatorRevision:'stored-import-evaluator-v35',sources:[...plan.sources,f09.page,f09.open,querySource],ruleIds:allRules.map(r=>r.ruleId),supportedRuleIds:allRules.map(r=>r.ruleId)},allEvidence=[...evidence,...qrefs,...newRefs];
    expect(validateSnapshot(featureRun(f09Plan,allRules),f09Plan,allRules,allEvidence).evidence).toHaveLength(416)

   }
   if(k===100)expect(validateSnapshot(f.run,f.plan,[f.rule],f.evidence).evidence).toHaveLength(100);
  }
 });
 it('creation pins the verified summary and does not request V045 native detail',async()=>{
  const f=await featureFixture(),request=form(['N-04'],[selection]),summary=importSummaryOf(f.imported),args:Parameters<typeof createPlan>=[fw,fp,known,request,new AbortController().signal];
  args[15]=f.scope;args[32]=summary;
  const csrf={token:'synthetic-feature-token',headerName:'X-CSRF-TOKEN',parameterName:'_csrf'},fetch=vi.fn().mockResolvedValueOnce(Response.json(csrf)).mockResolvedValueOnce(Response.json(f.plan,{status:201}));vi.stubGlobal('fetch',fetch);
  try{expect(await createPlan(...args)).toEqual(f.plan);expect(fetch.mock.calls).toHaveLength(2);expect(fetch.mock.calls[1]![0]).toBe('/api/v1/projects/'+fp+'/stored-import-plans');expect(fetch.mock.calls[1]![1]?.method).toBe('POST');
   fetch.mockResolvedValueOnce(Response.json(csrf)).mockResolvedValueOnce(Response.json(f.plan,{status:201}));args[32]={...summary,importId:uid(4)};await expect(createPlan(...args)).rejects.toThrow();expect(fetch.mock.calls).toHaveLength(4)
  }finally{vi.unstubAllGlobals()}
 });
 it('reference-only F5 recovery and history fetch the frozen plan/evidence but never import detail',async()=>{
  const f=await featureFixture(),values=new Map<string,string>(),storage:Storage={get length(){return values.size},getItem:k=>values.get(k)??null,setItem:(k,v)=>{values.set(k,v)},removeItem:k=>{values.delete(k)},clear:()=>values.clear(),key:i=>[...values.keys()][i]??null};
  const base='/api/v1/projects/'+fp,runPath=base+'/stored-import-runs/'+f.run.runId,planPath=base+'/stored-import-plans/'+f.plan.planId,fetch=vi.fn().mockImplementation((url:string)=>Promise.resolve(Response.json(url===runPath?f.run:url===planPath?f.plan:url===runPath+'/rules'?{items:[f.rule],total:1}:url===runPath+'/evidence'?{items:f.evidence,total:f.evidence.length}:null)));
  vi.stubGlobal('fetch',fetch);
  try{
   const saved=savePending(storage,fw,fp,'owner',known,f.plan,'synthetic-v33-0001');expect(JSON.parse([...values.values()][0]!)).toEqual({planId:f.plan.planId,planHash:f.plan.planHash,key:saved.key});expect(()=>readPending(storage,fw,fp,'owner',known)).toThrow();
   expect(await recoverPending(storage,fw,fp,'owner',known,new AbortController().signal)).toEqual(saved);expect(fetch.mock.calls.map(x=>x[0])).toEqual([planPath]);fetch.mockClear();
   expect(await loadStored(fw,fp,f.run.runId,known,new AbortController().signal)).toEqual({run:f.run,plan:f.plan,rules:[f.rule],evidence:f.evidence});expect(new Set(fetch.mock.calls.map(x=>x[0]))).toEqual(new Set([runPath,planPath,runPath+'/rules',runPath+'/evidence']));
  }finally{vi.unstubAllGlobals()}
 });
});
