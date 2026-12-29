import {corpusSource,type CorpusSourceSnapshot} from './storedSerpCorpusOverlap';

export const hostKind='SERP_CORPUS_HOST' as const;
export const hostRuleId='N-14' as const;
export const isHostRule=(r:string)=>r===hostRuleId;
export const hostPositive='RETAINED_SERP_CORPUS_HOST_QUERY_INVENTORY',hostAbsent='OWNER_SELECTED_SERP_CORPUS_REQUIRED',hostUnavailable='FRESH_ELIGIBLE_SERP_CORPUS_MEMBER_REQUIRED';
export const hostReasons=[hostPositive,hostAbsent,hostUnavailable] as const;
const missing=['APPROVED_HOST_GROUPING_RULE','APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION','APPROVED_QUERY_INVENTORY','COMPETITORS_DOMAIN_LABS_OBSERVATIONS','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MANUAL_GEOGRAPHY_OFFER_AUDIENCE_REVIEW','MANUAL_INCOMPLETE_DEPTH_REVIEW','MANUAL_RELEVANT_COMPETITOR_SELECTION','REPRESENTATIVE_SERP_COVERAGE','VERIFIED_QUERY_CLUSTER_MEMBERSHIP'];
export const hostMissingFor=(reason:string)=>[...missing,...(reason===hostAbsent?['OWNER_SELECTED_SERP_CORPUS']:reason===hostUnavailable?['FRESH_ELIGIBLE_SERP_CORPUS_MEMBER']:[])].sort();
export type HostMember={memberOrdinal:number;observedAt:string;itemOrdinals:number[]};
export type CorpusHost={hostOrdinal:number;matchedQueryCount:number;memberMatches:HostMember[]};
const invalid=()=>new Error('Ответ сохранённой инвентаризации хостов SERP не соответствует контракту');
function object(v:unknown,keys:readonly string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function integer(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function exact<T extends string>(v:unknown,x:T):T{if(v!==x)throw invalid();return x}
function uuid(v:unknown){if(typeof v!=='string'||!/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(v))throw invalid();return v}
function array<T>(v:unknown,min:number,max:number,parse:(x:unknown,i:number)=>T):T[]{if(!Array.isArray(v)||v.length<min||v.length>max)throw invalid();return v.map(parse)}
export function parseHostEvidence(v:unknown,pinned:CorpusSourceSnapshot){
 const o=object(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','serpCorpusHost']);
 const h=object(o.serpCorpusHost,['hostOrdinal','matchedQueryCount','memberMatches']);
 const s=pinned.receiptSummary,ordinal=integer(o.ordinal,1,10*s.eligibleDepth10Count),count=integer(h.matchedQueryCount,1,s.freshEligibleCount);
 if(h.hostOrdinal!==ordinal)throw invalid();
 let prev=0;
 const memberMatches=array(h.memberMatches,count,count,(v):HostMember=>{const m=object(v,['memberOrdinal','observedAt','itemOrdinals']),memberOrdinal=integer(m.memberOrdinal,1,s.coreCount),status=s.memberStatuses[memberOrdinal-1]!;
 if(memberOrdinal<=prev||!status.eligibleDepth10||!status.freshAtPlan||m.observedAt!==status.observedAt)throw invalid();prev=memberOrdinal;
 const itemOrdinals=array(m.itemOrdinals,1,10,x=>integer(x,1,500));if(itemOrdinals.some((x,i)=>i>0&&x<=itemOrdinals[i-1]!))throw invalid();
 return {memberOrdinal,observedAt:status.observedAt,itemOrdinals}});
 const serpCorpusHost:CorpusHost={hostOrdinal:ordinal,matchedQueryCount:count,memberMatches};
 return {evidenceId:uuid(o.evidenceId),source:exact(o.source,corpusSource),importId:exact(o.importId,pinned.importId),normalizedSha256:exact(o.normalizedSha256,pinned.normalizedSha256),kind:exact(o.kind,hostKind),ordinal,sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),serpCorpusHost};
}
// Structural masked verification only. Exact host hashes and full roster order are authoritative on the server.
export function validateHostPartition(pinned:CorpusSourceSnapshot,hosts:CorpusHost[]){
 const s=pinned.receiptSummary,f=s.freshEligibleCount,items=new Map<number,Set<number>>();
 if(hosts.length>10*f||f>0&&hosts.length<1)throw invalid();
 let prev=0;
 for(const h of hosts){if(h.hostOrdinal<=prev||h.hostOrdinal>10*s.eligibleDepth10Count)throw invalid();prev=h.hostOrdinal;
  for(const m of h.memberMatches){const values=items.get(m.memberOrdinal)??new Set<number>();for(const i of m.itemOrdinals){if(values.has(i))throw invalid();values.add(i)}items.set(m.memberOrdinal,values)}
 }
 for(const m of s.memberStatuses)if(m.eligibleDepth10&&m.freshAtPlan?items.get(m.ordinal)?.size!==10:items.has(m.ordinal))throw invalid();
}
