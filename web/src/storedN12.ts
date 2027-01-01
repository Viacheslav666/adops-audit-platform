import {validateAiPageSource} from './storedGscAiPage';
import {validateF09Open} from './storedF09';
import type {ImportRun as GscImportRun} from './gscManual';
import type {ImportRun as OpenImportRun} from './openseo';
import type {ManualSourceSnapshot,ProviderSourceSnapshot,StoredPlan,StoredEvidence,StoredRule} from './storedImport';

export const n12RuleId='N-12' as const,n12GscKind='GSC_N12_PAGE_ROW' as const,n12OpenKind='OPENSEO_N12_PAGE_ROW' as const;
export const isN12Rule=(id:string)=>id===n12RuleId;
export const isN12Kind=(kind:unknown)=>kind===n12GscKind||kind===n12OpenKind;
export const hasN12Shape=(v:object)=>isN12Kind((v as {kind?:unknown}).kind)||Object.prototype.hasOwnProperty.call(v,'gscN12PageRow')||Object.prototype.hasOwnProperty.call(v,'openSeoN12PageRow');
export const n12Absent='OWNER_SELECTED_N12_SOURCES_REQUIRED',n12Scope='N12_GSC_SCOPE_INCOMPATIBLE',n12Period='N12_GSC_PERIOD_NOT_DECLARED_COMPLETE',n12Filters='N12_GSC_DECLARED_FILTERS_PRESENT',n12Stale='N12_FRESH_SOURCES_REQUIRED',n12Empty='NO_RETAINED_N12_ENCODED_ZERO_PAGE_PAIR',n12Positive='RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS';
export const n12Reasons=[n12Absent,n12Scope,n12Period,n12Filters,n12Stale,n12Empty,n12Positive] as const;
const base=['CANONICAL_NOINDEX_VERIFICATION','COMPLETE_SITE_URL_INVENTORY','CURRENT_SITE_AVAILABILITY_VERIFICATION','GA4_ORGANIC_LANDING_SESSIONS','GSC_DAILY_COVERAGE_VERIFICATION','INDEPENDENT_GSC_VERIFICATION','PRIOR_PERIOD_COMPARISON','PUBLICATION_SEASONALITY_CONTEXT','URL_GA4_SCOPE_RECONCILIATION'];
const options=(reason:string)=>reason===n12Absent?['OWNER_SELECTED_GSC_PAGE_REPORT','OWNER_SELECTED_OPENSEO_AUDIT']:reason===n12Scope?['GSC_WEB_OVERALL_PAGE_SCOPE']:reason===n12Period?['COMPLETE_90_DAY_OWNER_DECLARED_GSC_PERIOD']:reason===n12Filters?['GSC_FILTER_FREE_OWNER_DECLARATION']:reason===n12Stale?['FRESH_GSC_PAGE_REPORT','FRESH_OPENSEO_AUDIT']:reason===n12Empty?['RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS']:[];
export const n12MissingFor=(reason:string,extra?:string[])=>[...base,...(extra??options(reason))].sort();
const equal=(a:unknown,b:unknown)=>JSON.stringify(a)===JSON.stringify(b);
export function validN12Missing(reason:string,missing:unknown){return equal(missing,n12MissingFor(reason))||((reason===n12Absent||reason===n12Stale)&&options(reason).some(c=>equal(missing,n12MissingFor(reason,[c]))))}
export type GscN12PageRow={pageOrdinal:number;openSeoPageOrdinal:number;clicks:null;clicksZeroEncoded:true;impressions:number|null;impressionsZeroEncoded:boolean;startDate:string;endDate:string;reportEndAt:string;ownerDeclaredFilterFree:true};
export type OpenSeoN12PageRow={pageOrdinal:number;gscPageOrdinal:number;statusCode:200;fetchClass:'OK';sameDomain:true;providerReportedIndexable:true;auditCompletedAt:string};
const invalid=()=>new Error('Ответ сохранённых наблюдений N-12 не соответствует контракту');
const uuid=/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;const sha=/^[a-f0-9]{64}$/;
function exact(v:unknown,keys:string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function integer(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function micros(v:string){const m=/^(\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d)(?:\.(\d{1,6}))?Z$/.exec(v);if(!m||Number(v.slice(0,4))<1||!Number.isFinite(Date.parse(v))||new Date(v).toISOString().slice(0,19)!==m[1])throw invalid();return BigInt(Date.parse(m[1]+'Z'))*1000n+BigInt((m[2]??'').padEnd(6,'0'))}
const ptDay=(v:string)=>new Intl.DateTimeFormat('sv-SE',{timeZone:'America/Los_Angeles',year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date(v));
export const n12ReportEndPt=(row:GscN12PageRow)=>new Date(Date.parse(row.endDate+'T00:00:00Z')+86400000).toISOString().slice(0,10)+' 00:00';
export function n12Sources(plan:StoredPlan){return {page:plan.sources.find((s):s is ManualSourceSnapshot=>s.source==='GSC_PAGE_CSV'),open:plan.sources.find((s):s is ProviderSourceSnapshot=>s.source==='OPENSEO')}}
/** Validates only known frozen metadata: actual filter declaration and original pairing are server-attested. */
export function n12Metadata(plan:StoredPlan){
 const {page,open}=n12Sources(plan);
 if(page){validateAiPageSource(page,plan.createdAt,plan.maxAgeDays);micros(page.importedAt);micros(plan.createdAt);if(page.observationAt!==null)micros(page.observationAt)}
 if(open)validateF09Open(open,plan.createdAt,plan.maxAgeDays);
 if(!page||!open)return {reason:n12Absent,missing:n12MissingFor(n12Absent,[...(!page?['OWNER_SELECTED_GSC_PAGE_REPORT']:[]),...(!open?['OWNER_SELECTED_OPENSEO_AUDIT']:[])])};
 if(page.scope!=='OVERALL'||page.searchType!=='WEB')return {reason:n12Scope,missing:n12MissingFor(n12Scope)};
 if(!page.ownerDeclaredFinal||page.observationAt===null||Date.parse(page.endDate+'T00:00:00Z')-Date.parse(page.startDate+'T00:00:00Z')!==89*86400000||page.endDate>=ptDay(plan.createdAt))return {reason:n12Period,missing:n12MissingFor(n12Period)};
 if(page.freshness!=='FRESH'||open.freshness!=='FRESH')return {reason:n12Stale,missing:n12MissingFor(n12Stale,[...(page.freshness!=='FRESH'?['FRESH_GSC_PAGE_REPORT']:[]),...(open.freshness!=='FRESH'?['FRESH_OPENSEO_AUDIT']:[])])};
 return null;
}
/** Compare existing current chooser records only; no detail request or derived receipt proof.
 * OpenSEO original completion may exceed PG microseconds, so do not equate its
 * unrounded timestamp with the frozen PG representation.
 */
export function verifyCurrentN12Sources(plan:StoredPlan,projectId:string,expectedDomain:string,gsc?:GscImportRun,open?:OpenImportRun){
 const pinned=n12Sources(plan);
 if(pinned.page){
  const s=pinned.page,r=gsc?.result;
  if(!gsc||!r||gsc.status!=='COMPLETED'||gsc.projectId!==projectId||gsc.configVersionId!==s.configVersionId||gsc.importId!==s.importId||s.expectedDomain!==expectedDomain||s.expectedDomain!==r.expectedDomain||s.normalizerRevision!==r.normalizerRevision||s.sourceTrust!==r.sourceTrust||s.propertySha256!==r.propertySha256||s.searchType!==r.searchType||s.scope!==r.scope||s.startDate!==r.startDate||s.endDate!==r.endDate||s.ownerDeclaredFinal!==r.ownerDeclaredFinal||micros(s.importedAt)!==micros(gsc.createdAt))throw invalid();
 }
 if(pinned.open){
  const s=pinned.open,r=open?.result;
  if(!open||!r||open.status!=='COMPLETED'||open.projectId!==projectId||open.configVersionId!==s.configVersionId||open.importId!==s.importId||open.expectedDomain!==expectedDomain||s.sourceVersion!==open.sourceVersion||s.normalizerRevision!==r.normalizerRevision||s.bindingRevision!==open.bindingRevision||open.finishedAt===null||micros(s.importedAt)!==micros(open.finishedAt))throw invalid();
  // Exact equality only when the original has no sub-microsecond precision.
  const instant=r.metadata.completedAt;
  const fraction=/\.(\d+)Z$/.exec(instant)?.[1];
  if(!fraction||fraction.length<=6||/^0*$/.test(fraction.slice(6))){
   const represented=fraction&&fraction.length>6?instant.replace(/\.\d+Z$/,'.'+fraction.slice(0,6)+'Z'):instant;
   if(s.observationAt===null||micros(represented)!==micros(s.observationAt))throw invalid();
  }
 }
}
export function parseN12Rule(v:unknown,known:string[]):StoredRule{
 const o=exact(v,['ruleId','status','verdict','complete','reasonCodes','missingSources','evidenceIds','matchedEvidenceCount','omittedEvidenceCount']);
 if(o.ruleId!==n12RuleId||!known.includes(n12RuleId)||!Array.isArray(o.reasonCodes)||o.reasonCodes.length!==1||!n12Reasons.includes(o.reasonCodes[0])||!Array.isArray(o.evidenceIds)||!Array.isArray(o.missingSources))throw invalid();
 const reason=o.reasonCodes[0] as typeof n12Reasons[number],positive=reason===n12Positive,matched=integer(o.matchedEvidenceCount,0,1000),omitted=integer(o.omittedEvidenceCount,0,900);
 const refs=o.evidenceIds.map(id=>{if(typeof id!=='string'||!uuid.test(id))throw invalid();return id});
 if(o.status!=='COMPLETED'||o.complete!==false||o.verdict!==(positive?'PARTIAL':'NO_DATA')||!validN12Missing(reason,o.missingSources)||new Set(refs).size!==refs.length||matched%2||omitted%2||refs.length!==Math.min(100,matched)||omitted!==matched-refs.length||positive!==(matched>0))throw invalid();
 return {ruleId:n12RuleId,status:'COMPLETED',verdict:positive?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources:o.missingSources as string[],evidenceIds:refs,matchedEvidenceCount:matched,omittedEvidenceCount:omitted};
}
export function parseN12Evidence(v:unknown,plan:StoredPlan):StoredEvidence{
 if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();
 const raw=v as Record<string,unknown>,{page,open}=n12Sources(plan),g=raw.kind===n12GscKind,source=g?page:open;
 if(!source||n12Metadata(plan)!==null||!isN12Kind(raw.kind))throw invalid();
 const o=exact(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal',...(g?['sourceTrust','gscN12PageRow']:['openSeoN12PageRow'])]),ordinal=integer(o.ordinal,1,g?1000:500);
 if(typeof o.evidenceId!=='string'||!uuid.test(o.evidenceId)||o.source!==source.source||o.importId!==source.importId||!uuid.test(source.importId)||o.normalizedSha256!==source.normalizedSha256||!sha.test(source.normalizedSha256))throw invalid();
 const common={evidenceId:o.evidenceId,importId:source.importId,normalizedSha256:source.normalizedSha256,ordinal};
 if(g){
  if(!page||o.sourceTrust!=='OWNER_UPLOADED_UNVERIFIED')throw invalid();
  const r=exact(o.gscN12PageRow,['pageOrdinal','openSeoPageOrdinal','clicks','clicksZeroEncoded','impressions','impressionsZeroEncoded','startDate','endDate','reportEndAt','ownerDeclaredFilterFree']),pageOrdinal=integer(r.pageOrdinal,1,1000),openSeoPageOrdinal=integer(r.openSeoPageOrdinal,1,500),impressions=r.impressions===null?null:integer(r.impressions,1,Number.MAX_SAFE_INTEGER);
  if(pageOrdinal!==ordinal||r.clicks!==null||r.clicksZeroEncoded!==true||typeof r.impressionsZeroEncoded!=='boolean'||r.impressionsZeroEncoded&&impressions!==null||r.ownerDeclaredFilterFree!==true||r.startDate!==page.startDate||r.endDate!==page.endDate||typeof r.reportEndAt!=='string'||!/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z$/.test(r.reportEndAt)||page.observationAt===null||micros(r.reportEndAt)!==micros(page.observationAt))throw invalid();
  return {...common,source:'GSC_PAGE_CSV',kind:n12GscKind,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',gscN12PageRow:{pageOrdinal,openSeoPageOrdinal,clicks:null,clicksZeroEncoded:true,impressions,impressionsZeroEncoded:r.impressionsZeroEncoded,startDate:page.startDate,endDate:page.endDate,reportEndAt:r.reportEndAt,ownerDeclaredFilterFree:true}};
 }
 if(!open)throw invalid();const r=exact(o.openSeoN12PageRow,['pageOrdinal','gscPageOrdinal','statusCode','fetchClass','sameDomain','providerReportedIndexable','auditCompletedAt']),pageOrdinal=integer(r.pageOrdinal,1,500),gscPageOrdinal=integer(r.gscPageOrdinal,1,1000);
 if(pageOrdinal!==ordinal||r.statusCode!==200||r.fetchClass!=='OK'||r.sameDomain!==true||r.providerReportedIndexable!==true||typeof r.auditCompletedAt!=='string'||open.observationAt===null||micros(r.auditCompletedAt)!==micros(open.observationAt))throw invalid();
 return {...common,source:'OPENSEO',kind:n12OpenKind,openSeoN12PageRow:{pageOrdinal,gscPageOrdinal,statusCode:200,fetchClass:'OK',sameDomain:true,providerReportedIndexable:true,auditCompletedAt:r.auditCompletedAt}};
}
export function validateN12Partition(plan:StoredPlan,rule:StoredRule,refs:StoredEvidence[]){
 const m=n12Metadata(plan),reason=rule.reasonCodes[0]!,positive=rule.matchedEvidenceCount>0,filterPossible=m===null||m.reason===n12Stale;
 const expected=m?.reason??(positive?n12Positive:n12Empty);
 if(reason===n12Filters){
  if(!filterPossible||positive||!equal(rule.missingSources,n12MissingFor(n12Filters)))throw invalid();
 }else if(reason!==expected||!equal(rule.missingSources,m?.missing??n12MissingFor(expected))||m!==null&&positive)throw invalid();
 if(refs.length!==Math.min(rule.matchedEvidenceCount,100)||refs.length%2!==0)throw invalid();
 let prev=0;const opens=new Set<number>();
 for(let i=0;i<refs.length;i+=2){const g=refs[i],o=refs[i+1];if(!g||!o||g.kind!==n12GscKind||o.kind!==n12OpenKind||!g.gscN12PageRow||!o.openSeoN12PageRow)throw invalid();const a=g.gscN12PageRow,b=o.openSeoN12PageRow;if(a.pageOrdinal<=prev||opens.has(b.pageOrdinal)||a.openSeoPageOrdinal!==b.pageOrdinal||b.gscPageOrdinal!==a.pageOrdinal)throw invalid();prev=a.pageOrdinal;opens.add(b.pageOrdinal)}
}
export const n12Title='Сохранённые наблюдения GSC и OpenSEO (N-12)';
export const n12Description='Ноль кликов закодирован в сохранённой выгрузке; фактическое значение неизвестно. Техническое наблюдение OpenSEO, не подтверждение индексации Google, canonical или noindex; не проверяет текущую доступность. Разные даты наблюдений не означают причинную связь.';
export const n12Labels:Record<string,string>={[n12Absent]:'Выберите сохранённые отчёт GSC PAGE и аудит OpenSEO.',[n12Scope]:'В выбранном отчёте GSC не заявлены WEB и OVERALL.',[n12Period]:'Период GSC не заявлен завершённым или не содержит 90 полных дней.',[n12Filters]:'В декларации владельца присутствуют фильтры.',[n12Stale]:'Не хватает свежих закреплённых источников.',[n12Empty]:'Нет подходящих сохранённых пар.',[n12Positive]:'Сохранённые пары наблюдений',CANONICAL_NOINDEX_VERIFICATION:'проверка canonical и noindex',COMPLETE_SITE_URL_INVENTORY:'полный перечень URL сайта',CURRENT_SITE_AVAILABILITY_VERIFICATION:'проверка текущей доступности',GA4_ORGANIC_LANDING_SESSIONS:'органические сеансы GA4',GSC_DAILY_COVERAGE_VERIFICATION:'проверка дневного покрытия GSC',INDEPENDENT_GSC_VERIFICATION:'независимая проверка Search Console',PRIOR_PERIOD_COMPARISON:'сопоставление предыдущих периодов',PUBLICATION_SEASONALITY_CONTEXT:'публикация и сезонность',URL_GA4_SCOPE_RECONCILIATION:'сопоставление области GA4 и URL',OWNER_SELECTED_GSC_PAGE_REPORT:'выбранный владельцем отчёт GSC PAGE',OWNER_SELECTED_OPENSEO_AUDIT:'выбранный аудит OpenSEO',FRESH_GSC_PAGE_REPORT:'свежий отчёт GSC PAGE',FRESH_OPENSEO_AUDIT:'свежий сохранённый аудит OpenSEO',GSC_WEB_OVERALL_PAGE_SCOPE:'заявленная область GSC WEB / OVERALL',COMPLETE_90_DAY_OWNER_DECLARED_GSC_PERIOD:'90 полных завершённых дней GSC',GSC_FILTER_FREE_OWNER_DECLARATION:'декларация владельца без иных фильтров'};
