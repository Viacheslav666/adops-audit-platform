import {corpusSource,type CorpusSourceSnapshot} from './storedSerpCorpusOverlap';
import type {CorpusHost} from './storedSerpCorpusHost';

export const rankKind='SERP_CORPUS_MEMBER_RANKS' as const;
export const rankRuleId='N-15' as const;
export const isMemberRankRule=(r:string)=>r===rankRuleId;
export const rankPositive='RETAINED_SERP_CORPUS_MEMBER_HOST_BEST_RANKS',rankAbsent='OWNER_SELECTED_SERP_CORPUS_REQUIRED',rankUnavailable='FRESH_ELIGIBLE_SERP_CORPUS_MEMBER_REQUIRED';
export const rankReasons=[rankPositive,rankAbsent,rankUnavailable] as const;
const missing=['APPROVED_HOST_GROUPING_RULE','APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION','APPROVED_QUERY_INVENTORY','APPROVED_RELEVANT_COMPETITOR_SET','GEO_AI_OVERVIEW_CITATION_OBSERVATIONS','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MANUAL_INCOMPLETE_DEPTH_REVIEW','OPENSEO_SAVED_KEYWORDS_SNAPSHOT','VERIFIED_COMPARABLE_QUERY_PERIODS','VERIFIED_VISIBILITY_DENOMINATORS'];
export const rankMissingFor=(reason:string)=>[...missing,...(reason===rankAbsent?['OWNER_SELECTED_SERP_CORPUS']:reason===rankUnavailable?['FRESH_ELIGIBLE_SERP_CORPUS_MEMBER']:[])].sort();
export type RankRow={rankGroup:number;itemOrdinal:number};
export type RankHostMatch={hostOrdinal:number;minRankGroup:number;bestItemOrdinal:number;rows:RankRow[]};
export type CorpusMemberRanks={memberOrdinal:number;observedAt:string;hostMatches:RankHostMatch[]};
const invalid=()=>new Error('Ответ сохранённой групп органического ранга SERP не соответствует контракту');
function object(v:unknown,keys:readonly string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function integer(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function exact<T extends string>(v:unknown,x:T):T{if(v!==x)throw invalid();return x}
function uuid(v:unknown){if(typeof v!=='string'||!/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(v))throw invalid();return v}
function array<T>(v:unknown,min:number,max:number,parse:(x:unknown,i:number)=>T):T[]{if(!Array.isArray(v)||v.length<min||v.length>max)throw invalid();return v.map(parse)}

export function parseMemberRankEvidence(v:unknown,pinned:CorpusSourceSnapshot){
 const o=object(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','serpCorpusMemberRanks']);
 const m=object(o.serpCorpusMemberRanks,['memberOrdinal','observedAt','hostMatches']),s=pinned.receiptSummary,ordinal=integer(o.ordinal,1,s.coreCount),status=s.memberStatuses[ordinal-1]!;
 if(m.memberOrdinal!==ordinal||!status.eligibleDepth10||!status.freshAtPlan||m.observedAt!==status.observedAt)throw invalid();
 let prevHost=0;
 const hostMatches=array(m.hostMatches,1,10,(v):RankHostMatch=>{
  const h=object(v,['hostOrdinal','minRankGroup','bestItemOrdinal','rows']),hostOrdinal=integer(h.hostOrdinal,1,10*s.eligibleDepth10Count);
  if(hostOrdinal<=prevHost)throw invalid();prevHost=hostOrdinal;
  const rows=array(h.rows,1,10,(v):RankRow=>{const r=object(v,['rankGroup','itemOrdinal']);return {rankGroup:integer(r.rankGroup,1,10),itemOrdinal:integer(r.itemOrdinal,1,500)}});
  if(rows.some((r,i)=>i>0&&r.rankGroup<=rows[i-1]!.rankGroup))throw invalid();
  const minRankGroup=integer(h.minRankGroup,1,10),bestItemOrdinal=integer(h.bestItemOrdinal,1,500);
  if(rows[0]!.rankGroup!==minRankGroup||rows[0]!.itemOrdinal!==bestItemOrdinal)throw invalid();
  return {hostOrdinal,minRankGroup,bestItemOrdinal,rows};
 });
 const all=hostMatches.flatMap(h=>h.rows).sort((a,b)=>a.rankGroup-b.rankGroup);
 if(all.length!==10||all.some((r,i)=>r.rankGroup!==i+1||i>0&&r.itemOrdinal<=all[i-1]!.itemOrdinal))throw invalid();
 const serpCorpusMemberRanks:CorpusMemberRanks={memberOrdinal:ordinal,observedAt:status.observedAt,hostMatches};
 return {evidenceId:uuid(o.evidenceId),source:exact(o.source,corpusSource),importId:exact(o.importId,pinned.importId),normalizedSha256:exact(o.normalizedSha256,pinned.normalizedSha256),kind:exact(o.kind,rankKind),ordinal,sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),serpCorpusMemberRanks};
}
// Structural masked verification only. Native hostname and rank identity require the authoritative server proof.
export function validateRankPartition(pinned:CorpusSourceSnapshot,members:CorpusMemberRanks[],hosts?:CorpusHost[]){
 const s=pinned.receiptSummary,expected=s.memberStatuses.filter(m=>m.eligibleDepth10&&m.freshAtPlan).map(m=>m.ordinal);
 if(members.length!==s.freshEligibleCount||members.length!==expected.length||members.some((m,i)=>m.memberOrdinal!==expected[i]))throw invalid();
 if(hosts!==undefined){
  const rankTuples=members.flatMap(m=>m.hostMatches.flatMap(h=>h.rows.map(r=>[h.hostOrdinal,m.memberOrdinal,m.observedAt,r.itemOrdinal].join(':')))).sort();
  const hostTuples=hosts.flatMap(h=>h.memberMatches.flatMap(m=>m.itemOrdinals.map(i=>[h.hostOrdinal,m.memberOrdinal,m.observedAt,i].join(':')))).sort();
  if(rankTuples.length!==hostTuples.length||rankTuples.some((t,i)=>t!==hostTuples[i]))throw invalid();
 }
}
