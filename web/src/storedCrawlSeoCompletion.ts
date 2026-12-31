import type {ProviderSourceSnapshot,StoredPlan,StoredEvidence,StoredRule} from './storedImport';
export const crawlCompletionRuleId='S-17' as const,crawlCompletionKind='CRAWLSEO_COMPLETION' as const;
export const isCrawlCompletionRule=(id:string)=>id===crawlCompletionRuleId;
export const hasCrawlCompletionShape=(o:object)=>(o as {kind?:unknown}).kind===crawlCompletionKind||Object.prototype.hasOwnProperty.call(o,'crawlSeoCompletion');
export const crawlCompletionAbsent='OWNER_SELECTED_CRAWLSEO_IMPORT_REQUIRED',crawlCompletionStale='S17_FRESH_CRAWLSEO_REQUIRED',crawlCompletionPositive='RETAINED_CRAWLSEO_COMPLETION';
export const crawlCompletionReasons=[crawlCompletionAbsent,crawlCompletionStale,crawlCompletionPositive] as const;
const base=['ALERT_CONFIGURATION_VERIFICATION','ALERT_DELIVERY_TEST','ALERT_DEDUPLICATION_VERIFICATION','ALERT_SIGNATURE_OR_SMTP_TEST','CRAWL_SCHEDULE_RECONCILIATION','LIST_CRAWLS_VERIFICATION'];
export const crawlCompletionMissing=(reason:string)=>[...base,...(reason===crawlCompletionAbsent?['OWNER_SELECTED_CRAWLSEO_IMPORT']:reason===crawlCompletionStale?['FRESH_CRAWLSEO_COMPLETION']:[])].sort();
export type CrawlSeoCompletion={crawlStartedAt:string;crawlFinishedAt:string;durationSeconds:string;pagesFound:number};
const invalid=()=>new Error('Ответ сохранённых метаданных CrawlSEO не соответствует контракту');
const uuid=/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;
const sha=/^[a-f0-9]{64}$/;
function exact(v:unknown,keys:string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
const floorDiv=(n:bigint,d:bigint)=>n>=0n?n/d:(n-d+1n)/d;
// Proleptic Gregorian civil date -> Unix epoch microseconds, entirely integer math.
export function crawlCompletionMicros(v:unknown,typed=true):bigint{
 if(typeof v!=='string')throw invalid();
 const m=/^(\d{4}|\+[1-9]\d{4,5}|-(?:\d{4}|[1-9]\d{4,5}))-(\d{2})-(\d{2})T(\d{2}):(\d{2}):(\d{2})(?:\.(\d{1,9}))?Z$/.exec(v);
 if(!m||m[1]==='-0000'||typed&&m[7]?.length!==6)throw invalid();
 const y=BigInt(m[1]!),month=BigInt(m[2]!),day=BigInt(m[3]!),h=BigInt(m[4]!),minute=BigInt(m[5]!),sec=BigInt(m[6]!),fraction=(m[7]??'').padEnd(9,'0');
 if(month<1n||month>12n||h>23n||minute>59n||sec>59n||fraction.slice(6)!=='000')throw invalid();
 const leap=y%4n===0n&&(y%100n!==0n||y%400n===0n),dim=month===2n?(leap?29n:28n):[4n,6n,9n,11n].includes(month)?30n:31n;
 if(day<1n||day>dim)throw invalid();
 const shifted=y-(month<=2n?1n:0n),era=floorDiv(shifted,400n),yoe=shifted-era*400n,mp=month+(month>2n?-3n:9n);
 const days=era*146097n+yoe*365n+yoe/4n-yoe/100n+(153n*mp+2n)/5n+day-1n-719468n;
 const micros=(days*86400n+h*3600n+minute*60n+sec)*1000000n+BigInt(fraction.slice(0,6));
 // Exact finite PostgreSQL 17 timestamptz range: astronomical -4713-11-24
 // inclusive to +294277-01-01 exclusive (verified database boundaries).
 if(micros< -210866803200000000n||micros>=9224318016000000000n)throw invalid();
 return micros;
}
const legacyObservationMicros=(v:string)=>crawlCompletionMicros(/^\d{5,6}-/.test(v)?'+'+v:v,false);
export function validateCrawlCompletionSource(source:ProviderSourceSnapshot,planAt:string,maxAgeDays:number){
 if(source.source!=='CRAWLSEO'||source.sourceVersion!=='v0.4.0'||source.normalizerRevision!=='crawlseo-issues-v1'||source.ageBasis!=='CRAWL_FINISHED'||source.observationAt===null||!(/^(?!0000)(?:\d{4}|[1-9]\d{4,5})-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,9})?Z$/.test(source.observationAt))||source.freshness==='UNKNOWN')throw invalid();
 const at=crawlCompletionMicros(planAt,false),imported=crawlCompletionMicros(source.importedAt,false),cutoff=at-BigInt(maxAgeDays)*86400000000n;
 if(imported>at)throw invalid();
 if(source.freshness==='FRESH'){const observed=legacyObservationMicros(source.observationAt);if(observed<cutoff||observed>imported)throw invalid()}
 // V011 retained historical BC timestamps are rendered by legacy YYYY without era.
 // For stale positive-looking year <=4714 (finite PG boundary checked), browser cannot prove the era; server
 // proved original epoch. Never use this ambiguous label as a positive witness.
 else {
  let valid=false;
  try {const observed=legacyObservationMicros(source.observationAt);valid=observed<cutoff&&observed<=imported}catch{/* BCE era label may not be a valid AD calendar date */}
  if(!valid&&/^\d{4}-/.test(source.observationAt)){
   const eraYear=BigInt(source.observationAt.slice(0,4));
   if(eraYear>=1n&&eraYear<=4714n){const y=1n-eraYear,year=y<0n?'-'+(-y).toString().padStart(4,'0'):y.toString().padStart(4,'0');try{const candidate=crawlCompletionMicros(year+source.observationAt.slice(4),false);valid=candidate<cutoff&&candidate<=imported}catch{/* neither calendar interpretation valid */}}
  }
  if(!valid)throw invalid();
 }
}
export const crawlCompletionSource=(plan:StoredPlan)=>plan.sources.find((s):s is ProviderSourceSnapshot=>s.source==='CRAWLSEO');
function expected(plan:StoredPlan){const source=crawlCompletionSource(plan);if(!source)return crawlCompletionAbsent;validateCrawlCompletionSource(source,plan.createdAt,plan.maxAgeDays);return source.freshness==='FRESH'?crawlCompletionPositive:crawlCompletionStale}
export function parseCrawlCompletionEvidence(v:unknown,plan:StoredPlan):StoredEvidence{
 const source=crawlCompletionSource(plan);if(!source||expected(plan)!==crawlCompletionPositive)throw invalid();
 const o=exact(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','crawlSeoCompletion']);
 if(typeof o.evidenceId!=='string'||!uuid.test(o.evidenceId)||o.source!=='CRAWLSEO'||o.importId!==source.importId||!uuid.test(source.importId)||o.normalizedSha256!==source.normalizedSha256||!sha.test(source.normalizedSha256)||o.kind!==crawlCompletionKind||o.ordinal!==null)throw invalid();
 const r=exact(o.crawlSeoCompletion,['crawlStartedAt','crawlFinishedAt','durationSeconds','pagesFound']);
 const start=crawlCompletionMicros(r.crawlStartedAt),finish=crawlCompletionMicros(r.crawlFinishedAt),duration=r.durationSeconds,pages=r.pagesFound;
 if(typeof duration!=='string'||!/^(0|[1-9]\d*)\.\d{6}$/.test(duration)||duration.length>32||finish<start||BigInt(duration.replace('.',''))!==finish-start||finish!==legacyObservationMicros(source.observationAt!)||typeof pages!=='number'||!Number.isInteger(pages)||Object.is(pages,-0)||pages<0||pages>2147483647)throw invalid();
 return {evidenceId:o.evidenceId,source:'CRAWLSEO',importId:source.importId,normalizedSha256:source.normalizedSha256,kind:crawlCompletionKind,ordinal:null,crawlSeoCompletion:{crawlStartedAt:r.crawlStartedAt as string,crawlFinishedAt:r.crawlFinishedAt as string,durationSeconds:duration,pagesFound:pages}};
}
export function validateCrawlCompletionPartition(plan:StoredPlan,rule:StoredRule,refs:StoredEvidence[]){
 const reason=expected(plan),positive=reason===crawlCompletionPositive;
 if(rule.ruleId!==crawlCompletionRuleId||rule.status!=='COMPLETED'||rule.verdict!==(positive?'PARTIAL':'NO_DATA')||rule.complete!==false||JSON.stringify(rule.reasonCodes)!==JSON.stringify([reason])||JSON.stringify(rule.missingSources)!==JSON.stringify(crawlCompletionMissing(reason))||rule.matchedEvidenceCount!==(positive?1:0)||rule.omittedEvidenceCount!==0||refs.length!==(positive?1:0)||rule.evidenceIds.length!==refs.length||refs.some((ref,i)=>ref.evidenceId!==rule.evidenceIds[i]))throw invalid();
 for(const ref of refs)parseCrawlCompletionEvidence(ref,plan);
}
export const crawlCompletionTitle='Сохранённые метаданные завершённого обхода CrawlSEO';
export const crawlCompletionDescription='Историческая запись; расписание и доставка уведомлений не проверены';
export const crawlCompletionLabels:Record<string,string>={[crawlCompletionAbsent]:'Выберите сохранённый импорт CrawlSEO.',[crawlCompletionStale]:'Выбранный исторический обход вне срока свежести.',[crawlCompletionPositive]:'Сохранённые метаданные завершённого обхода',ALERT_CONFIGURATION_VERIFICATION:'проверка настройки уведомлений',ALERT_DELIVERY_TEST:'тест доставки уведомлений',ALERT_DEDUPLICATION_VERIFICATION:'проверка исключения повторной доставки',ALERT_SIGNATURE_OR_SMTP_TEST:'проверка подписи webhook или SMTP',CRAWL_SCHEDULE_RECONCILIATION:'сопоставление с расписанием обхода',LIST_CRAWLS_VERIFICATION:'проверка списка обходов list_crawls',OWNER_SELECTED_CRAWLSEO_IMPORT:'явно выбранный сохранённый импорт CrawlSEO',FRESH_CRAWLSEO_COMPLETION:'свежие метаданные завершённого обхода'};
