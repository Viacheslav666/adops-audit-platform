import {parseLighthouseSource,type LighthouseSourceSnapshot} from './storedLighthouse';
import type {StoredPlan,StoredEvidence,StoredRule} from './storedImport';
import {crawlCompletionMicros} from './storedCrawlSeoCompletion';
import type {AuditKind,Viewport} from './lighthouseReport';
export const lighthouseMetaRuleId='S-07' as const,lighthouseMetaKind='LIGHTHOUSE_REPORT_META' as const;
export const isLighthouseMetaRule=(id:string)=>id===lighthouseMetaRuleId;
export const hasLighthouseMetaShape=(o:object)=>(o as {kind?:unknown}).kind===lighthouseMetaKind||Object.prototype.hasOwnProperty.call(o,'lighthouseReportMeta');
export const lighthouseMetaAbsent='OWNER_SELECTED_S07_LIGHTHOUSE_REPORT_REQUIRED',lighthouseMetaStale='S07_FRESH_LIGHTHOUSE_REPORT_REQUIRED',lighthouseMetaOrigin='S07_OWNER_DECLARED_PROVIDER_ORIGIN_REQUIRED',lighthouseMetaUnmeasured='S07_MEASURED_DIAGNOSTIC_REQUIRED',lighthouseMetaPositive='RETAINED_LIGHTHOUSE_REPORT_PROFILE';
export const lighthouseMetaReasons=[lighthouseMetaAbsent,lighthouseMetaStale,lighthouseMetaOrigin,lighthouseMetaUnmeasured,lighthouseMetaPositive] as const;
const base=['CRAWLSEO_VITALS_HISTORY','CRAWLSEO_VITALS_SCHEDULE_WORKER','DUPLICATE_REQUEST_COST_RECONCILIATION','EXPECTED_TEMPLATE_URL_DEVICE_INVENTORY','INDEPENDENT_PROVIDER_PROFILE_VERIFICATION','MISSING_SLOT_ACQUISITION_SELECTION'];
export const lighthouseMetaMissing=(reason:string)=>[...base,...(reason===lighthouseMetaAbsent?['OWNER_SELECTED_LIGHTHOUSE_REPORT']:reason===lighthouseMetaStale?['FRESH_LIGHTHOUSE_REPORT']:reason===lighthouseMetaOrigin?['OWNER_DECLARED_OPENSEO_OR_PSI_LIGHTHOUSE_REPORT']:reason===lighthouseMetaUnmeasured?['MEASURED_LIGHTHOUSE_DIAGNOSTIC']:[])].sort();
export type LighthouseReportMeta={declaredOrigin:'OPENSEO_NATIVE_EXPORT'|'PSI_NATIVE_LHR_EXPORT';lighthouseVersion:'12.8.2';observedAt:string;formFactor:'mobile'|'desktop';configuredViewport:Viewport;auditStates:{auditKind:AuditKind;state:'MEASURED'|'MISSING'|'UNAVAILABLE'}[]};
const invalid=()=>new Error('Ответ сохранённого профиля Lighthouse не соответствует контракту');
const uuid=/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;
const sha=/^[a-f0-9]{64}$/;
function exact(v:unknown,keys:string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function micros(v:unknown){if(typeof v!=='string'||!/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{6}Z$/.test(v)||Number(v.slice(0,4))<1970)throw invalid();return crawlCompletionMicros(v)}
// Original source-view Instant serialization may omit insignificant fractional zeros; typed evidence is always six digits.
function sourceMicros(v:unknown){if(typeof v!=='string'||!/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,6})?Z$/.test(v)||Number(v.slice(0,4))<1970)throw invalid();return crawlCompletionMicros(v,false)}
const isEligible=(v:unknown):v is LighthouseReportMeta['declaredOrigin']=>v==='OPENSEO_NATIVE_EXPORT'||v==='PSI_NATIVE_LHR_EXPORT';
export function validateLighthouseMetaSource(source:LighthouseSourceSnapshot,planAt:string,maxAgeDays:number){
 // The old authorized source shape and all old count partition checks remain exact.
 parseLighthouseSource(source,source.configVersionId,planAt,maxAgeDays);
 const at=crawlCompletionMicros(planAt,false),imported=crawlCompletionMicros(source.importedAt,false),observed=sourceMicros(source.observationAt);
 if(imported>at||observed>imported||source.freshness!==(observed>=at-BigInt(maxAgeDays)*86400000000n?'FRESH':'STALE'))throw invalid();
}
export const lighthouseMetaSource=(plan:StoredPlan)=>plan.sources.find((s):s is LighthouseSourceSnapshot=>s.source==='LIGHTHOUSE_REPORT');
function expected(plan:StoredPlan){const source=lighthouseMetaSource(plan);if(!source)return lighthouseMetaAbsent;validateLighthouseMetaSource(source,plan.createdAt,plan.maxAgeDays);if(source.freshness!=='FRESH')return lighthouseMetaStale;if(!isEligible(source.declaredOrigin))return lighthouseMetaOrigin;return source.lighthouseAudits.some(a=>a.state==='MEASURED')?lighthouseMetaPositive:lighthouseMetaUnmeasured}
export function parseLighthouseMetaEvidence(v:unknown,plan:StoredPlan):StoredEvidence{
 const source=lighthouseMetaSource(plan);if(!source||expected(plan)!==lighthouseMetaPositive||!isEligible(source.declaredOrigin))throw invalid();
 const o=exact(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','lighthouseReportMeta']);
 if(typeof o.evidenceId!=='string'||!uuid.test(o.evidenceId)||o.source!=='LIGHTHOUSE_REPORT'||o.importId!==source.importId||!uuid.test(source.importId)||o.normalizedSha256!==source.normalizedSha256||!sha.test(source.normalizedSha256)||o.kind!==lighthouseMetaKind||o.ordinal!==null||o.sourceTrust!=='OWNER_UPLOADED_UNVERIFIED')throw invalid();
 const r=exact(o.lighthouseReportMeta,['declaredOrigin','lighthouseVersion','observedAt','formFactor','configuredViewport','auditStates']);
 if(r.declaredOrigin!==source.declaredOrigin||r.lighthouseVersion!==source.sourceVersion||micros(r.observedAt)!==sourceMicros(source.observationAt)||r.formFactor!==source.formFactor)throw invalid();
 const vp=exact(r.configuredViewport,['width','height','dprMilli']);for(const key of ['width','height','dprMilli'] as const){const value=vp[key];if(typeof value!=='number'||!Number.isInteger(value)||value<1||value>10000||value!==source.configuredViewport[key])throw invalid()}
 if(!Array.isArray(r.auditStates)||r.auditStates.length!==3)throw invalid();const auditStates=source.lighthouseAudits.map((a,i)=>{const entry=exact((r.auditStates as unknown[])[i],['auditKind','state']);if(entry.auditKind!==a.auditKind||entry.state!==a.state)throw invalid();return {auditKind:a.auditKind,state:a.state}});
 return {evidenceId:o.evidenceId,source:'LIGHTHOUSE_REPORT',importId:source.importId,normalizedSha256:source.normalizedSha256,kind:lighthouseMetaKind,ordinal:null,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',lighthouseReportMeta:{declaredOrigin:source.declaredOrigin,lighthouseVersion:source.sourceVersion,observedAt:r.observedAt as string,formFactor:source.formFactor,configuredViewport:{...source.configuredViewport},auditStates}};
}
export function validateLighthouseMetaPartition(plan:StoredPlan,rule:StoredRule,refs:StoredEvidence[]){
 const reason=expected(plan),positive=reason===lighthouseMetaPositive;
 if(rule.ruleId!==lighthouseMetaRuleId||rule.status!=='COMPLETED'||rule.verdict!==(positive?'PARTIAL':'NO_DATA')||rule.complete!==false||JSON.stringify(rule.reasonCodes)!==JSON.stringify([reason])||JSON.stringify(rule.missingSources)!==JSON.stringify(lighthouseMetaMissing(reason))||rule.matchedEvidenceCount!==(positive?1:0)||rule.omittedEvidenceCount!==0||refs.length!==(positive?1:0)||rule.evidenceIds.length!==refs.length||refs.some((ref,i)=>ref.evidenceId!==rule.evidenceIds[i]))throw invalid();
 for(const ref of refs)parseLighthouseMetaEvidence(ref,plan);
}
export const lighthouseMetaTitle='Сохранённый профиль замера Lighthouse';
export const lighthouseMetaDescription='Источник указан владельцем; это один сохранённый профиль измерения, а не проверка покрытия или текущей скорости';
export const lighthouseMetaLabels:Record<string,string>={[lighthouseMetaAbsent]:'Выберите сохранённый отчёт Lighthouse',[lighthouseMetaStale]:'Выбранный отчёт Lighthouse вне срока свежести',[lighthouseMetaOrigin]:'Нужен сохранённый отчёт с заявленным владельцем источником OpenSEO или PSI',[lighthouseMetaUnmeasured]:'В сохранённом отчёте нет измеренной диагностики из трёх поддерживаемых',[lighthouseMetaPositive]:'Сохранённый отчёт Lighthouse содержит измеренную диагностику',CRAWLSEO_VITALS_HISTORY:'История Vitals CrawlSEO',CRAWLSEO_VITALS_SCHEDULE_WORKER:'Проверка расписания и worker Vitals',DUPLICATE_REQUEST_COST_RECONCILIATION:'Сверка повторных запросов и расходов',EXPECTED_TEMPLATE_URL_DEVICE_INVENTORY:'Перечень ожидаемых пар шаблон, URL и устройство',INDEPENDENT_PROVIDER_PROFILE_VERIFICATION:'Независимая проверка источника и профиля',MISSING_SLOT_ACQUISITION_SELECTION:'Определение незакрытых пар для замера',OWNER_SELECTED_LIGHTHOUSE_REPORT:'Явно выбранный сохранённый отчёт Lighthouse',FRESH_LIGHTHOUSE_REPORT:'Свежий сохранённый отчёт Lighthouse',OWNER_DECLARED_OPENSEO_OR_PSI_LIGHTHOUSE_REPORT:'Отчёт с заявленным владельцем источником OpenSEO или PSI',MEASURED_LIGHTHOUSE_DIAGNOSTIC:'Измеренная диагностика Lighthouse'};
