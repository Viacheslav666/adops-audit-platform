import {serpMicros} from './storedSerpAdvanced';
import type {ManualSourceSnapshot,StoredPlan,StoredRule} from './storedImport';

export const aiPageRuleId='S-06' as const,aiPageKind='GSC_AI_PAGE_ROW' as const,aiPageSource='GSC_PAGE_CSV' as const;
export const isAiPageRule=(id:string)=>id===aiPageRuleId;
export const aiPageAbsent='OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED',aiPageScope='GSC_AI_PAGE_SCOPE_INCOMPATIBLE',aiPagePeriod='GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE',aiPageStale='FRESH_GSC_AI_PAGE_REPORT_REQUIRED',aiPageEmpty='NO_RETAINED_POSITIVE_GSC_AI_PAGE_ROWS',aiPagePositive='RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS';
export const aiPageReasons=[aiPageAbsent,aiPageScope,aiPagePeriod,aiPageStale,aiPageEmpty,aiPagePositive] as const;
const base=['DAILY_AI_TOTALS','DROPPED_OUT_PAGE_EVIDENCE','INDEX_STATUS_OBSERVATIONS','INDEPENDENT_GSC_VERIFICATION','SCHEDULED_INDEX_MONITORING'];
export const aiPageMissingFor=(reason:string)=>[...base,...(reason===aiPageAbsent?['OWNER_SELECTED_GSC_PAGE_REPORT']:reason===aiPageScope?['GSC_AI_WEB_PAGE_SCOPE']:reason===aiPagePeriod?['COMPLETE_OWNER_DECLARED_GSC_PERIOD']:reason===aiPageStale?['FRESH_GSC_AI_PAGE_REPORT']:reason===aiPageEmpty?['RETAINED_POSITIVE_GSC_AI_PAGE_ROWS']:[])].sort();

export type GscAiPageRow={pageOrdinal:number;clicks:number|null;impressions:number|null;zeroEncoded:('CLICKS'|'IMPRESSIONS')[];startDate:string;endDate:string;reportEndAt:string};
type AiPageEvidence={evidenceId:string;source:typeof aiPageSource;importId:string;normalizedSha256:string;kind:typeof aiPageKind;ordinal:number;sourceTrust:'OWNER_UPLOADED_UNVERIFIED';gscAiPageRow:GscAiPageRow};
const invalid=()=>new Error('Ответ сохранённых данных страниц ИИ-поиска не соответствует контракту');
const uuid=/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;
const sha=/^[a-f0-9]{64}$/;
function exactObject(v:unknown,keys:string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function integer(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function exact<T extends string>(v:unknown,expected:T):T{if(v!==expected)throw invalid();return expected}
function day(v:unknown){if(typeof v!=='string'||!/^\d{4}-\d{2}-\d{2}$/.test(v)||!Number.isFinite(Date.parse(v+'T00:00:00Z'))||new Date(v+'T00:00:00Z').toISOString().slice(0,10)!==v)throw invalid();return v}
const nextDay=(v:string)=>new Date(Date.parse(v+'T00:00:00Z')+86400000).toISOString().slice(0,10);
export const aiPageSavedReportEndPt=(row:GscAiPageRow)=>nextDay(row.endDate)+' 00:00';
function ptParts(at:string){const parts=new Intl.DateTimeFormat('en-US',{timeZone:'America/Los_Angeles',year:'numeric',month:'2-digit',day:'2-digit',hour:'2-digit',minute:'2-digit',second:'2-digit',hourCycle:'h23'}).formatToParts(new Date(at)),get=(name:string)=>parts.find(p=>p.type===name)?.value;return {day:get('year')+'-'+get('month')+'-'+get('day'),hour:get('hour'),minute:get('minute'),second:get('second')}}
/** Validates only the frozen public snapshot metadata, not original receipt membership. */
export function validateAiPageSource(source:ManualSourceSnapshot,planAt:string,maxAgeDays:number){
 const start=day(source.startDate),end=day(source.endDate),imported=serpMicros(source.importedAt),frozen=serpMicros(planAt),days=Date.parse(end)-Date.parse(start);
 if(source.source!==aiPageSource||source.sourceTrust!=='OWNER_UPLOADED_UNVERIFIED'||source.sourceVersion!=='owner-upload-v1'||source.normalizerRevision!=='gsc-page-csv-v1'||imported>frozen||days<0||days>89*86400000||end>ptParts(source.importedAt).day||source.scope==='GENERATIVE_AI'&&start<'2026-05-18'||!Number.isSafeInteger(maxAgeDays)||maxAgeDays<1||maxAgeDays>90)throw invalid();
 if(source.observationAt===null){if(source.ageBasis!=='UNKNOWN'||source.freshness!=='UNKNOWN'||ptParts(source.importedAt).day>=nextDay(end))throw invalid();return}
 const observed=serpMicros(source.observationAt),p=ptParts(source.observationAt);
 if(source.ageBasis!=='OWNER_DECLARED_REPORT_END'||p.day!==nextDay(end)||p.hour!=='00'||p.minute!=='00'||p.second!=='00'||observed%1000000n!==0n||observed>imported||source.freshness!==(observed>=frozen-BigInt(maxAgeDays)*86400000000n?'FRESH':'STALE'))throw invalid();
}
export function aiPageMetadataReason(source:ManualSourceSnapshot|undefined,planAt:string,maxAgeDays:number):typeof aiPageReasons[number]|null{
 if(!source)return aiPageAbsent;
 validateAiPageSource(source,planAt,maxAgeDays);
 if(source.scope!=='GENERATIVE_AI'||source.searchType!=='WEB')return aiPageScope;
 if(source.ownerDeclaredFinal!==true||source.observationAt===null||source.endDate>=ptParts(planAt).day)return aiPagePeriod;
 if(source.freshness!=='FRESH')return aiPageStale;
 return null; // Only the authoritative original source proof can determine m.
}
function parseRow(v:unknown,source:ManualSourceSnapshot):GscAiPageRow{
 const o=exactObject(v,['pageOrdinal','clicks','impressions','zeroEncoded','startDate','endDate','reportEndAt']),pageOrdinal=integer(o.pageOrdinal,1,1000),clicks=o.clicks===null?null:integer(o.clicks,1,Number.MAX_SAFE_INTEGER),impressions=o.impressions===null?null:integer(o.impressions,1,Number.MAX_SAFE_INTEGER);
 if(clicks===null&&impressions===null||clicks!==null&&impressions!==null&&clicks>impressions||!Array.isArray(o.zeroEncoded)||o.zeroEncoded.some(m=>m!=='CLICKS'&&m!=='IMPRESSIONS'))throw invalid();
 const zeroEncoded=o.zeroEncoded as GscAiPageRow['zeroEncoded'];
 if(new Set(zeroEncoded).size!==zeroEncoded.length||JSON.stringify(zeroEncoded)!==JSON.stringify([...zeroEncoded].sort())||zeroEncoded.includes('CLICKS')&&clicks!==null||zeroEncoded.includes('IMPRESSIONS')&&(impressions!==null||clicks!==null))throw invalid();
 const startDate=day(o.startDate),endDate=day(o.endDate),reportEndAt=o.reportEndAt;
 if(startDate!==source.startDate||endDate!==source.endDate||typeof reportEndAt!=='string'||!/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\dZ$/.test(reportEndAt)||source.observationAt===null||serpMicros(reportEndAt)!==serpMicros(source.observationAt))throw invalid();
 return {pageOrdinal,clicks,impressions,zeroEncoded:[...zeroEncoded],startDate,endDate,reportEndAt};
}
export function parseAiPageEvidence(v:unknown,source:ManualSourceSnapshot,plan:Pick<StoredPlan,'createdAt'|'maxAgeDays'>):AiPageEvidence{
 const o=exactObject(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','gscAiPageRow']),ordinal=integer(o.ordinal,1,1000),gscAiPageRow=parseRow(o.gscAiPageRow,source);
 if(aiPageMetadataReason(source,plan.createdAt,plan.maxAgeDays)!==null||ordinal!==gscAiPageRow.pageOrdinal||typeof o.evidenceId!=='string'||!uuid.test(o.evidenceId)||o.importId!==source.importId||!uuid.test(source.importId)||o.normalizedSha256!==source.normalizedSha256||!sha.test(source.normalizedSha256))throw invalid();
 return {evidenceId:o.evidenceId,source:exact(o.source,aiPageSource),importId:source.importId,normalizedSha256:source.normalizedSha256,kind:exact(o.kind,aiPageKind),ordinal,sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),gscAiPageRow}
}
/** Structural masked consistency only. The server independently proves the exact original prefix and m. */
export function validateAiPagePartition(source:ManualSourceSnapshot|undefined,rows:GscAiPageRow[],rule:StoredRule,plan:Pick<StoredPlan,'createdAt'|'maxAgeDays'>){
 const metadata=aiPageMetadataReason(source,plan.createdAt,plan.maxAgeDays),matched=integer(rule.matchedEvidenceCount,0,1000),omitted=integer(rule.omittedEvidenceCount,0,900);
 if(rule.reasonCodes[0]!==(metadata??(matched?aiPagePositive:aiPageEmpty))||metadata!==null&&matched!==0||rows.length!==Math.min(100,matched)||omitted!==matched-rows.length)throw invalid();
 if(!source)return;
 const checked=rows.map(row=>parseRow(row,source));
 if(checked.some((r,i)=>i>0&&checked[i-1]!.pageOrdinal>=r.pageOrdinal))throw invalid();
}
export const aiPageTitle='Сохранённые данные страниц из ИИ-поиска Google (S-06)';
export const aiPageDescription='Данные из выбранного владельцем отчёта, а не проверка Google. Дневной итог и статус индекса не подтверждены.';
export const aiPageReasonsRu:Record<string,string>={[aiPageAbsent]:'Отчёт страниц не выбран.',[aiPageScope]:'В выбранном отчёте не заявлены WEB и GENERATIVE_AI.',[aiPagePeriod]:'Период не заявлен завершённым или не завершился к моменту сохранения.',[aiPageStale]:'Нет свежего отчёта в закреплённом плане.',[aiPageEmpty]:'Нет сохранённых строк с положительными известными значениями',[aiPagePositive]:'Сохранённые строки с положительными известными значениями'};
export const aiPageMetric=(value:number|null,encoded:boolean)=>value!==null?String(value):encoded?'В отчёте указан 0 — не подтверждённое нулевое значение':'Нет данных';
