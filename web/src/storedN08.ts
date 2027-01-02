import {serpMicros,parseSerpSource,serpSource,type SerpSourceSnapshot} from './storedSerpAdvanced';
import type {StoredPlan,StoredEvidence,StoredRule} from './storedImport';

export const n08RuleId='N-08' as const,n08Kind='SERP_N08_ORGANIC_ROW' as const;
export const isN08Rule=(id:string)=>id===n08RuleId;
export const isN08Kind=(kind:unknown)=>kind===n08Kind;
export const hasN08Shape=(v:object)=>isN08Kind((v as {kind?:unknown}).kind)||Object.prototype.hasOwnProperty.call(v,'serpN08OrganicRow');
export const n08Absent='OWNER_SELECTED_N08_SERP_REPORT_REQUIRED',n08Stale='N08_FRESH_SERP_REPORT_REQUIRED',n08Corrected='N08_SERP_QUERY_CORRECTION_REPORTED',n08Empty='N08_NO_RETAINED_TOP10_ORGANIC_ROWS',n08Ambiguous='N08_AMBIGUOUS_URL_HOST_DECLARATION',n08Commitment='N08_OWNER_TARGET_COMMITMENT_REQUIRED',n08NoOwn='N08_NO_RETAINED_DECLARED_OWN_TARGET',n08Multiple='N08_MULTIPLE_RETAINED_DECLARED_OWN_TARGETS',n08Insufficient='N08_INSUFFICIENT_EXTERNAL_HOST_CANDIDATES',n08Positive='RETAINED_N08_TOP10_ORGANIC_CANDIDATES';
export const n08Reasons=[n08Absent,n08Stale,n08Corrected,n08Empty,n08Ambiguous,n08Commitment,n08NoOwn,n08Multiple,n08Insufficient,n08Positive] as const;
const base=['AI_OVERVIEW_REFERENCE_SCOPE_REVIEW','APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE','COMPARABLE_PAGE_SELECTION_REVIEW','CONTENT_BLOCK_COMPARISON','INDEPENDENT_NATIVE_SERP_VERIFICATION','OWN_PAGE_CONTENT_EVIDENCE','PEER_PAGE_CONTENT_EVIDENCE','REPRESENTATIVE_SERP_COVERAGE','ROBOTS_AND_ACCESS_VERIFICATION','VERIFIED_QUERY_INTENT_MATCH','VERIFIED_URL_ORIGIN_AND_OWNERSHIP'];
const extras:Record<string,string>={[n08Absent]:'OWNER_SELECTED_SERP_REPORT',[n08Stale]:'FRESH_COMPATIBLE_SERP_REPORT',[n08Corrected]:'UNCORRECTED_REPORTED_QUERY_CONTEXT',[n08Empty]:'RETAINED_TOP10_USABLE_ORGANIC_ROWS',[n08Ambiguous]:'CONSISTENT_RETAINED_URL_HOST_DECLARATIONS',[n08Commitment]:'OWNER_DECLARED_TARGET_URL_COMMITMENT',[n08NoOwn]:'RETAINED_DECLARED_OWN_TARGET',[n08Multiple]:'UNAMBIGUOUS_RETAINED_OWN_TARGET',[n08Insufficient]:'THREE_TO_FIVE_RETAINED_EXTERNAL_HOST_CANDIDATES'};
export const n08MissingFor=(reason:string)=>[...base,...(extras[reason]?[extras[reason]!]:[])].sort();
export type SerpN08OrganicRow={itemOrdinal:number;role:'OWN_DECLARED_TARGET'|'NONMATCHING_EXACT_HOST_CANDIDATE';rankGroup:number;rankAbsolute:number;page:number;position:'LEFT'|'RIGHT';observedAt:string;locationCode:number;languageCode:string;device:'DESKTOP'|'MOBILE';os:'WINDOWS'|'MACOS'|'ANDROID'|'IOS'};
const invalid=()=>new Error('Ответ сохранённых кандидатов N-08 не соответствует контракту');
const uuid=/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;const sha=/^[a-f0-9]{64}$/;
function exact(v:unknown,keys:string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function integer(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function one<K extends string>(v:unknown,allowed:readonly K[]):K{if(typeof v!=='string'||!allowed.includes(v as K))throw invalid();return v as K}
const equal=(a:unknown,b:unknown)=>JSON.stringify(a)===JSON.stringify(b);
export function n08Source(plan:StoredPlan):SerpSourceSnapshot|undefined{return plan.sources.find((s):s is SerpSourceSnapshot=>s.source===serpSource)}
/** Only the existing frozen summary is validated here. Original row hashes and
 * host grouping are server-attested; this checker cannot reconstruct them. */
export function n08Metadata(plan:StoredPlan){
 const source=n08Source(plan);if(!source)return n08Absent;
 parseSerpSource(source,plan.projectId,plan.configVersionId,plan.createdAt,plan.maxAgeDays);
 if(source.freshness!=='FRESH')return n08Stale;
 if(source.receipt.spellState!=='NONE_REPORTED')return n08Corrected;
 if(!source.receipt.counts.organicItems||!source.receipt.counts.usableUrls)return n08Empty;
 return null;
}
export function parseN08Rule(v:unknown,known:string[]):StoredRule{
 const o=exact(v,['ruleId','status','verdict','complete','reasonCodes','missingSources','evidenceIds','matchedEvidenceCount','omittedEvidenceCount']);
 if(o.ruleId!==n08RuleId||!known.includes(n08RuleId)||!Array.isArray(o.reasonCodes)||o.reasonCodes.length!==1||!Array.isArray(o.evidenceIds)||!Array.isArray(o.missingSources))throw invalid();
 const reason=one(o.reasonCodes[0],n08Reasons),positive=reason===n08Positive,matched=integer(o.matchedEvidenceCount,0,100),omitted=integer(o.omittedEvidenceCount,0,94);
 const refs=o.evidenceIds.map(id=>{if(typeof id!=='string'||!uuid.test(id))throw invalid();return id});
 if(o.status!=='COMPLETED'||o.complete!==false||o.verdict!==(positive?'PARTIAL':'NO_DATA')||!equal(o.missingSources,n08MissingFor(reason))||new Set(refs).size!==refs.length||!positive&&matched!==0||positive&&matched<4||refs.length!==Math.min(6,matched)||omitted!==matched-refs.length)throw invalid();
 return {ruleId:n08RuleId,status:'COMPLETED',verdict:positive?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources:o.missingSources as string[],evidenceIds:refs,matchedEvidenceCount:matched,omittedEvidenceCount:omitted};
}
export function parseN08Evidence(v:unknown,plan:StoredPlan):StoredEvidence{
 const source=n08Source(plan);
 if(!source||n08Metadata(plan)!==null||!plan.importantUrlSha256.length)throw invalid();
 const o=exact(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','serpN08OrganicRow']),ordinal=integer(o.ordinal,1,source.receipt.nativeItemsCount);
 if(typeof o.evidenceId!=='string'||!uuid.test(o.evidenceId)||o.source!==serpSource||o.kind!==n08Kind||o.importId!==source.importId||!uuid.test(source.importId)||o.normalizedSha256!==source.normalizedSha256||!sha.test(source.normalizedSha256)||o.sourceTrust!=='OWNER_UPLOADED_UNVERIFIED')throw invalid();
 const r=exact(o.serpN08OrganicRow,['itemOrdinal','role','rankGroup','rankAbsolute','page','position','observedAt','locationCode','languageCode','device','os']);
 const itemOrdinal=integer(r.itemOrdinal,1,500),role=one(r.role,['OWN_DECLARED_TARGET','NONMATCHING_EXACT_HOST_CANDIDATE'] as const),rankGroup=integer(r.rankGroup,1,10),rankAbsolute=integer(r.rankAbsolute,1,1000),page=integer(r.page,1,100),position=one(r.position,['LEFT','RIGHT'] as const),locationCode=integer(r.locationCode,1,2147483647),device=one(r.device,['DESKTOP','MOBILE'] as const),os=one(r.os,['WINDOWS','MACOS','ANDROID','IOS'] as const),languageCode=r.languageCode,observedAt=r.observedAt;
 if(itemOrdinal!==ordinal||typeof observedAt!=='string'||!/^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$/.test(observedAt)||serpMicros(observedAt)!==serpMicros(source.observationAt)||observedAt!==source.receipt.observedAt||typeof languageCode!=='string'||languageCode.length>22||!/^[a-z]{2,3}(-[a-z0-9]{2,8}){0,2}$/.test(languageCode)||locationCode!==source.receipt.locationCode||languageCode!==source.receipt.languageCode||device!==source.receipt.device||os!==source.receipt.os||!(device==='DESKTOP'?os==='WINDOWS'||os==='MACOS':os==='ANDROID'||os==='IOS'))throw invalid();
 return {evidenceId:o.evidenceId,source:serpSource,importId:source.importId,normalizedSha256:source.normalizedSha256,kind:n08Kind,ordinal,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',serpN08OrganicRow:{itemOrdinal,role,rankGroup,rankAbsolute,page,position,observedAt,locationCode,languageCode,device,os}};
}
const cmp=(a:SerpN08OrganicRow,b:SerpN08OrganicRow)=>a.rankGroup-b.rankGroup||a.rankAbsolute-b.rankAbsolute||a.itemOrdinal-b.itemOrdinal;
export function validateN08Partition(plan:StoredPlan,rule:StoredRule,refs:StoredEvidence[]){
 const reason=rule.reasonCodes[0]!,m=n08Metadata(plan),source=n08Source(plan),positive=reason===n08Positive;
 if(m!==null){if(reason!==m)throw invalid()}
 else{
  // Fresh, uncorrected summary excludes the first three insufficiency outcomes.
  if([n08Absent,n08Stale,n08Corrected].includes(reason))throw invalid();
  // Earlier row-dependent reasons remain admissible with an empty important set.
  if(!plan.importantUrlSha256.length&&![n08Empty,n08Ambiguous,n08Commitment].includes(reason)||plan.importantUrlSha256.length&&reason===n08Commitment)throw invalid();
 }
 if(refs.length!==Math.min(rule.matchedEvidenceCount,6)||!equal(rule.missingSources,n08MissingFor(reason)))throw invalid();
 if(!positive){if(refs.length||rule.matchedEvidenceCount||rule.omittedEvidenceCount)throw invalid();return}
 if(!source||rule.matchedEvidenceCount>source.receipt.counts.organicItems||rule.matchedEvidenceCount>source.receipt.counts.usableUrls||refs.length<4||refs.length>6)throw invalid();
 let prev:SerpN08OrganicRow|undefined;const ords=new Set<number>();
 for(let i=0;i<refs.length;i++){const e=parseN08Evidence(refs[i],plan),r=e.serpN08OrganicRow!;if(r.role!==(i===0?'OWN_DECLARED_TARGET':'NONMATCHING_EXACT_HOST_CANDIDATE')||ords.has(r.itemOrdinal)||i>1&&prev&&cmp(prev,r)>=0)throw invalid();ords.add(r.itemOrdinal);if(i>0)prev=r}
}
export const n08Title='N-08: сохранённый набор кандидатов для последующего сравнения контента';
export const n08Description='Сохранённый владельцем непроверенный отчёт SERP. Отличающиеся заявленные точные хосты не доказывают независимые домены или конкурентов; поддомены могут иметь общий регистрируемый домен. Сопоставимость контента, намерение, позиции в текущей выдаче, провайдер, HTTPS, origin и владение не подтверждены. Запросов к страницам и анализа блоков контента не было.';
export const n08Labels:Record<string,string>={[n08Absent]:'Не выбран сохранённый отчёт SERP.',[n08Stale]:'Сохранённый отчёт недостаточно свежий.',[n08Corrected]:'В отчёте заявлено исправление запроса.',[n08Empty]:'Нет подходящих сохранённых органических строк с rank_group до 10.',[n08Ambiguous]:'Неоднозначная декларация связи URL и хоста.',[n08Commitment]:'Не указан точный SHA-256 целевого URL владельца.',[n08NoOwn]:'Не найдено совпадение с заявленным целевым URL и хостом проекта.',[n08Multiple]:'Совпало несколько различных заявленных целевых URL.',[n08Insufficient]:'Недостаточно кандидатов с отличающимися точными хостами (нужно минимум три).',[n08Positive]:'Сохранённые кандидаты',AI_OVERVIEW_REFERENCE_SCOPE_REVIEW:'проверка ссылок AI Overview',APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE:'согласованная область кластера и рынка',COMPARABLE_PAGE_SELECTION_REVIEW:'проверка сопоставимости страниц',CONTENT_BLOCK_COMPARISON:'сравнение блоков контента',INDEPENDENT_NATIVE_SERP_VERIFICATION:'независимая проверка SERP',OWN_PAGE_CONTENT_EVIDENCE:'контент собственной страницы',PEER_PAGE_CONTENT_EVIDENCE:'контент сравниваемых страниц',REPRESENTATIVE_SERP_COVERAGE:'репрезентативность выдачи',ROBOTS_AND_ACCESS_VERIFICATION:'проверка robots и доступа',VERIFIED_QUERY_INTENT_MATCH:'проверка намерения запроса',VERIFIED_URL_ORIGIN_AND_OWNERSHIP:'проверка origin и владения URL',OWNER_SELECTED_SERP_REPORT:'выбранный владельцем отчёт SERP',FRESH_COMPATIBLE_SERP_REPORT:'свежий совместимый отчёт SERP',UNCORRECTED_REPORTED_QUERY_CONTEXT:'контекст отчёта без заявленного исправления запроса',RETAINED_TOP10_USABLE_ORGANIC_ROWS:'подходящие органические строки',CONSISTENT_RETAINED_URL_HOST_DECLARATIONS:'однозначные декларации URL и хоста',OWNER_DECLARED_TARGET_URL_COMMITMENT:'точный SHA-256 целевого URL владельца',RETAINED_DECLARED_OWN_TARGET:'совпадение с заявленным целевым URL',UNAMBIGUOUS_RETAINED_OWN_TARGET:'однозначный целевой URL',THREE_TO_FIVE_RETAINED_EXTERNAL_HOST_CANDIDATES:'три–пять кандидатов с отличающимися точными хостами'};
