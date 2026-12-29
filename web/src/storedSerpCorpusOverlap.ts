import {SOURCE,type Corpus} from './serpCorpus';
import {serpMicros} from './storedSerpAdvanced';

export const corpusSource=SOURCE,corpusKind='SERP_CORPUS_PAIR' as const;
export const overlapRuleId='N-03' as const;
export const isOverlapRule=(r:string)=>r===overlapRuleId;
export const overlapPositive='RETAINED_SERP_CORPUS_PAIR_THREE_COMMON_URLS',overlapAbsent='OWNER_SELECTED_SERP_CORPUS_REQUIRED',overlapUnavailable='FRESH_ELIGIBLE_SERP_CORPUS_PAIR_REQUIRED',overlapNoPair='NO_RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS';
export const overlapReasons=[overlapPositive,overlapAbsent,overlapUnavailable,overlapNoPair] as const;
const missing=['APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION','APPROVED_QUERY_INVENTORY','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MANUAL_INCOMPLETE_DEPTH_REVIEW','MANUAL_MIXED_INTENT_REVIEW','REPRESENTATIVE_SERP_COVERAGE','SIGNIFICANT_URL_PARAMETER_REVIEW'];
export const overlapMissingFor=(reason:string)=>[...missing,...(reason===overlapAbsent?['OWNER_SELECTED_SERP_CORPUS']:reason===overlapUnavailable?['FRESH_ELIGIBLE_SERP_CORPUS_PAIR']:reason===overlapNoPair?['RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS']:[])].sort();
export type MemberStatus={ordinal:number;observedAt:string;eligibleDepth10:boolean;freshAtPlan:boolean};
export type CorpusSummary={expectedOriginSha256:string;nativeApiVersion:string;searchDomainSha256:string;locationCode:number;languageCode:string;device:'DESKTOP'|'MOBILE';os:'WINDOWS'|'MACOS'|'ANDROID'|'IOS';declaredUtcDay:string;observedAtMin:string;observedAtMax:string;coreSha256:string;sourceSetSha256:string;coreCount:number;eligibleDepth10Count:number;freshEligibleCount:number;selectedPairCount:number;eligiblePairCount:number;freshComparablePairCount:number;memberStatuses:MemberStatus[]};
export type CorpusSourceSnapshot={source:typeof corpusSource;importId:string;configVersionId:string;sourceVersion:'owner-selection-v1';normalizerRevision:'retained-serp-top10-corpus-v1';bindingRevision:'serp-corpus-binding-v1';normalizedSha256:string;importedAt:string;observationAt:string;ageBasis:'OWNER_DECLARED_CORPUS_OLDEST_OBSERVATION';freshness:'FRESH'|'STALE';sourceTrust:'OWNER_UPLOADED_UNVERIFIED';populationCoverageKnown:false;authorizesMetricPass:false;receiptSummary:CorpusSummary};
export type CommonUrlGroup={leftItemOrdinals:number[];rightItemOrdinals:number[]};
export type CorpusPair={pairOrdinal:number;leftMemberOrdinal:number;rightMemberOrdinal:number;leftObservedAt:string;rightObservedAt:string;commonDistinctUrlCount:number;commonUrlGroups:CommonUrlGroup[]};
const invalid=()=>new Error('Ответ сохранённого пересечения SERP не соответствует контракту');
function object(v:unknown,keys:readonly string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function str(v:unknown){if(typeof v!=='string')throw invalid();return v}
function uuid(v:unknown){const s=str(v);if(!/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(s))throw invalid();return s}
function sha(v:unknown){const s=str(v);if(!/^[a-f0-9]{64}$/.test(s)||s==='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855')throw invalid();return s}
function one<K extends string>(v:unknown,allowed:readonly K[]):K{if(typeof v!=='string'||!allowed.includes(v as K))throw invalid();return v as K}
function exact<T extends string|boolean>(v:unknown,x:T):T{if(v!==x)throw invalid();return x}
function bool(v:unknown){if(typeof v!=='boolean')throw invalid();return v}
function integer(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function array<T>(v:unknown,min:number,max:number,parse:(x:unknown,i:number)=>T):T[]{if(!Array.isArray(v)||v.length<min||v.length>max)throw invalid();return v.map(parse)}
function instant(v:unknown,six:boolean){const s=str(v);if(!(six?/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d\.\d{6}Z$/:/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\dZ$/).test(s)||Number(s.slice(0,4))<1970||!Number.isFinite(Date.parse(s))||new Date(s).toISOString().slice(0,19)!==s.slice(0,19))throw invalid();return s}
const choose=(n:number)=>n<2?0:n*(n-1)/2;
export const pairOrdinal=(n:number,i:number,j:number)=>((i-1)*(2*n-i))/2+j-i;
export function parseCorpusSource(v:unknown,config:string,created:string,maxAge:number):CorpusSourceSnapshot{
 const o=object(v,['source','importId','configVersionId','sourceVersion','normalizerRevision','bindingRevision','normalizedSha256','importedAt','observationAt','ageBasis','freshness','sourceTrust','populationCoverageKnown','authorizesMetricPass','receiptSummary']);
 const r=object(o.receiptSummary,['expectedOriginSha256','nativeApiVersion','searchDomainSha256','locationCode','languageCode','device','os','declaredUtcDay','observedAtMin','observedAtMax','coreSha256','sourceSetSha256','coreCount','eligibleDepth10Count','freshEligibleCount','selectedPairCount','eligiblePairCount','freshComparablePairCount','memberStatuses']);
 const importedAt=instant(o.importedAt,true),observationAt=instant(o.observationAt,true),at=serpMicros(created),cutoff=at-BigInt(Math.min(30,integer(maxAge,1,90)))*86400000000n;
 if(serpMicros(importedAt)>at)throw invalid();
 const coreCount=integer(r.coreCount,2,10),declaredUtcDay=str(r.declaredUtcDay),observedAtMin=instant(r.observedAtMin,false),observedAtMax=instant(r.observedAtMax,false);
 const statuses=array(r.memberStatuses,coreCount,coreCount,(v,i):MemberStatus=>{const m=object(v,['ordinal','observedAt','eligibleDepth10','freshAtPlan']),observedAt=instant(m.observedAt,false),t=serpMicros(observedAt),freshAtPlan=t>=cutoff;
 if(m.ordinal!==i+1||observedAt.slice(0,10)!==declaredUtcDay||t>serpMicros(importedAt)||m.freshAtPlan!==freshAtPlan)throw invalid();return {ordinal:i+1,observedAt,eligibleDepth10:bool(m.eligibleDepth10),freshAtPlan}});
 const times=statuses.map(m=>m.observedAt).sort(),eligibleDepth10Count=statuses.filter(m=>m.eligibleDepth10).length,freshEligibleCount=statuses.filter(m=>m.eligibleDepth10&&m.freshAtPlan).length, selectedPairCount=choose(coreCount),eligiblePairCount=choose(eligibleDepth10Count),freshComparablePairCount=choose(freshEligibleCount),freshness=statuses.every(m=>m.freshAtPlan)?'FRESH':'STALE';
 const nativeApiVersion=str(r.nativeApiVersion),languageCode=str(r.languageCode),device=one(r.device,['DESKTOP','MOBILE']),os=one(r.os,['WINDOWS','MACOS','ANDROID','IOS']);
 if(nativeApiVersion.length>32||!/^\d+(?:\.\d+){1,3}$/.test(nativeApiVersion)||languageCode.length>22||!/^[a-z]{2,3}(?:-[a-z0-9]{2,8}){0,2}$/.test(languageCode)||(device==='DESKTOP')!==['WINDOWS','MACOS'].includes(os)||observedAtMin!==times[0]||observedAtMax!==times[times.length-1]||serpMicros(observationAt)!==serpMicros(observedAtMin)||integer(r.eligibleDepth10Count,0,coreCount)!==eligibleDepth10Count||integer(r.freshEligibleCount,0,coreCount)!==freshEligibleCount||integer(r.selectedPairCount,1,45)!==selectedPairCount||integer(r.eligiblePairCount,0,45)!==eligiblePairCount||integer(r.freshComparablePairCount,0,45)!==freshComparablePairCount)throw invalid();
 return {source:exact(o.source,corpusSource),importId:uuid(o.importId),configVersionId:exact(o.configVersionId,uuid(config)),sourceVersion:exact(o.sourceVersion,'owner-selection-v1'),normalizerRevision:exact(o.normalizerRevision,'retained-serp-top10-corpus-v1'),bindingRevision:exact(o.bindingRevision,'serp-corpus-binding-v1'),normalizedSha256:sha(o.normalizedSha256),importedAt,observationAt,ageBasis:exact(o.ageBasis,'OWNER_DECLARED_CORPUS_OLDEST_OBSERVATION'),freshness:exact(o.freshness,freshness),sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),populationCoverageKnown:exact(o.populationCoverageKnown,false),authorizesMetricPass:exact(o.authorizesMetricPass,false),receiptSummary:{expectedOriginSha256:sha(r.expectedOriginSha256),nativeApiVersion,searchDomainSha256:sha(r.searchDomainSha256),locationCode:integer(r.locationCode,1,2147483647),languageCode,device,os,declaredUtcDay,observedAtMin,observedAtMax,coreSha256:sha(r.coreSha256),sourceSetSha256:sha(r.sourceSetSha256),coreCount,eligibleDepth10Count,freshEligibleCount,selectedPairCount,eligiblePairCount,freshComparablePairCount,memberStatuses:statuses}}
}
export function parseCorpusEvidence(v:unknown,pinned:CorpusSourceSnapshot){
 const o=object(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','serpCorpusPair']);
 const p=object(o.serpCorpusPair,['pairOrdinal','leftMemberOrdinal','rightMemberOrdinal','leftObservedAt','rightObservedAt','commonDistinctUrlCount','commonUrlGroups']);
 const s=pinned.receiptSummary,n=s.coreCount,i=integer(p.leftMemberOrdinal,1,n),j=integer(p.rightMemberOrdinal,1,n),left=s.memberStatuses[i-1]!,right=s.memberStatuses[j-1]!,ordinal=integer(o.ordinal,1,45);
 if(i>=j||ordinal!==pairOrdinal(n,i,j)||p.pairOrdinal!==ordinal||!left.eligibleDepth10||!left.freshAtPlan||!right.eligibleDepth10||!right.freshAtPlan||p.leftObservedAt!==left.observedAt||p.rightObservedAt!==right.observedAt)throw invalid();
 const count=integer(p.commonDistinctUrlCount,3,10),seenLeft=new Set<number>(),seenRight=new Set<number>();
 function side(v:unknown,seen:Set<number>){const values=array(v,1,10,x=>integer(x,1,500));for(const [i,x] of values.entries()){if(i>0&&x<=values[i-1]!||seen.has(x))throw invalid();seen.add(x)}if(seen.size>10)throw invalid();return values}
 const groups=array(p.commonUrlGroups,count,count,v=>{const g=object(v,['leftItemOrdinals','rightItemOrdinals']);return {leftItemOrdinals:side(g.leftItemOrdinals,seenLeft),rightItemOrdinals:side(g.rightItemOrdinals,seenRight)}});
 if(groups.some((g,i)=>i>0&&g.leftItemOrdinals[0]!<=groups[i-1]!.leftItemOrdinals[0]!))throw invalid();
 const serpCorpusPair:CorpusPair={pairOrdinal:ordinal,leftMemberOrdinal:i,rightMemberOrdinal:j,leftObservedAt:left.observedAt,rightObservedAt:right.observedAt,commonDistinctUrlCount:count,commonUrlGroups:groups};
 return {evidenceId:uuid(o.evidenceId),source:exact(o.source,corpusSource),importId:exact(o.importId,pinned.importId),normalizedSha256:exact(o.normalizedSha256,pinned.normalizedSha256),kind:exact(o.kind,corpusKind),ordinal,sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),serpCorpusPair}
}

// Optional equality to an already-authorized verified V071 list entry. No extra detail fetch.
export function matchesSelectedCorpus(source:CorpusSourceSnapshot,corpus:Corpus):boolean{
 const s=source.receiptSummary,r=corpus.receipt;
 return source.importId===corpus.corpusId&&source.configVersionId===corpus.configVersionId&&source.importedAt===corpus.createdAt&&source.normalizedSha256===r.normalizedSha256&&s.expectedOriginSha256===r.expectedOriginSha256&&s.nativeApiVersion===r.nativeApiVersion&&s.searchDomainSha256===r.searchDomainSha256&&s.locationCode===r.locationCode&&s.languageCode===r.languageCode&&s.device===r.device&&s.os===r.os&&s.declaredUtcDay===r.declaredUtcDay&&s.observedAtMin===r.observedAtMin&&s.observedAtMax===r.observedAtMax&&s.coreSha256===r.coreSha256&&s.sourceSetSha256===r.sourceSetSha256&&s.coreCount===r.coreCount&&s.eligibleDepth10Count===r.eligibleDepth10Count&&s.memberStatuses.length===r.members.length&&s.memberStatuses.every((m,i)=>m.ordinal===i+1&&m.observedAt===r.members[i]!.observedAt&&m.eligibleDepth10===r.members[i]!.eligibleDepth10)
}
