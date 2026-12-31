import {SOURCE,SOURCE_VERSION,REVISION,BINDING,parseReceiptSummary,verifyReceiptSummary,parseImports,originSha,projectOrigin,type ReceiptSummary,type ImportSummary,type Counts,type Family} from './harHttpComparison';
import {planMicros} from './storedBrowserComparison';
import type {StoredPlan,StoredRule,StoredEvidence} from './storedImport';

export const httpComparisonSource=SOURCE;
export const httpComparisonRuleIds=['M-24','M-X3'] as const;
export type HttpComparisonRuleId=typeof httpComparisonRuleIds[number];
export const isHttpComparisonRule=(r:string):r is HttpComparisonRuleId=>r==='M-24'||r==='M-X3';
export const httpComparisonKind='HAR_HTTP_COMPARISON_PAIR' as const;
export const hasHttpComparisonShape=(v:Record<string,unknown>|StoredEvidence)=>v.source===httpComparisonSource||v.kind===httpComparisonKind||Object.prototype.hasOwnProperty.call(v,'harHttpComparisonPair');
export type HttpComparisonSourceSnapshot={source:typeof SOURCE;importId:string;configVersionId:string;sourceVersion:typeof SOURCE_VERSION;normalizerRevision:typeof REVISION;bindingRevision:typeof BINDING;normalizedSha256:string;importedAt:string;observationAt:string|null;ageBasis:'OWNER_DECLARED_HAR_PAIR_START'|'UNKNOWN';freshness:'FRESH'|'STALE'|'UNKNOWN';sourceTrust:'OWNER_UPLOADED_UNVERIFIED';populationCoverageKnown:false;authorizesMetricPass:false;receiptSummary:ReceiptSummary};
type Relation='BOTH_ABSENT'|'SINGLE_LITERAL_MATCH';
type VaryName='accept'|'accept-charset'|'accept-encoding'|'accept-language';
type Common={firstStartedAt:string;secondStartedAt:string;firstStatus:200|301;secondStatus:200|304;accept:Relation;acceptLanguage:Relation;acceptEncoding:Relation;acceptCharset:Relation;varyNames:VaryName[]};
type Conditional=Common&{firstStatus:200;baselineEtag:'SINGLE_VALID_STRONG';baselineLastModified:'SINGLE_VALID_IMF_FIXDATE';repeatIfNoneMatch:'SINGLE_LITERAL_MATCH';repeatIfModifiedSince:'SINGLE_LITERAL_MATCH';repeatEtag:'ABSENT'|'SINGLE_LITERAL_MATCH';repeatLastModified:'ABSENT'|'SINGLE_LITERAL_MATCH';repeatBodySize:'WRITER_REPORTED_ZERO_304'|'WRITER_REPORTED_POSITIVE_200'};
type Ordinals={pairOrdinal:number;firstNativeOrdinal:number;secondNativeOrdinal:number};
export type HarHttpComparisonPair=Ordinals&({family:'CONDITIONAL_GET';outcome:'CONDITIONAL_304_REPORTED';observation:Conditional&{secondStatus:304;repeatBodySize:'WRITER_REPORTED_ZERO_304'}}|{family:'CONDITIONAL_GET';outcome:'CONDITIONAL_200_REPORTED';observation:Conditional&{secondStatus:200;repeatBodySize:'WRITER_REPORTED_POSITIVE_200';repeatEtag:'SINGLE_LITERAL_MATCH';repeatLastModified:'SINGLE_LITERAL_MATCH'}}|{family:'LOWERCASE_REDIRECT';outcome:'LOWERCASE_301_REPORTED';observation:Common&{firstStatus:301;secondStatus:200;firstLocationState:'SINGLE_LITERAL_RESOLVED_TO_SECOND'}}|{family:'LOWERCASE_REDIRECT';outcome:'LOWERCASE_BOTH_200_REPORTED';observation:Common&{firstStatus:200;secondStatus:200;firstLocationState:'ABSENT'}});
const invalid=()=>new Error('Сохранённые пары HAR не соответствуют контракту');
const exact=(v:unknown,keys:readonly string[])=>{if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o};
const uuid=(v:unknown)=>{if(typeof v!=='string'||!/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(v))throw invalid();return v};
const sha=(v:unknown)=>{if(typeof v!=='string'||!/^[a-f0-9]{64}$/.test(v))throw invalid();return v};
const integer=(v:unknown,min:number,max:number)=>{if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v};
const one=<T extends string|number|boolean>(v:unknown,values:readonly T[]):T=>{if(!values.includes(v as T))throw invalid();return v as T};
export function httpComparisonMicros(v:string){if(typeof v!=='string'||!/^[0-9]{4}-[0-9]{2}-[0-9]{2}T(?:[01][0-9]|2[0-3]):[0-5][0-9]:[0-5][0-9]\.[0-9]{6}Z$/.test(v)||Number(v.slice(0,4))<1970||!Number.isFinite(Date.parse(v))||new Date(v).toISOString().slice(0,19)!==v.slice(0,19))throw invalid();return BigInt(Date.parse(v.slice(0,19)+'Z'))*1000n+BigInt(v.slice(20,26))}
const time=(v:unknown,native=false)=>{if(typeof v!=='string')throw invalid();httpComparisonMicros(v);if(native&&v.slice(23,26)!=='000')throw invalid();return v};
const eq=(a:unknown,b:unknown)=>JSON.stringify(a)===JSON.stringify(b);
export function parseHttpComparisonSource(v:unknown,projectId:string,config:string,created:string,maxAge:number):HttpComparisonSourceSnapshot{
 const o=exact(v,['source','importId','configVersionId','sourceVersion','normalizerRevision','bindingRevision','normalizedSha256','importedAt','observationAt','ageBasis','freshness','sourceTrust','populationCoverageKnown','authorizesMetricPass','receiptSummary']);
 const raw=o.receiptSummary as Record<string,unknown>|undefined,receiptSummary=parseReceiptSummary(raw,uuid(raw?.workspaceId),projectId),importId=uuid(o.importId),normalizedSha256=sha(o.normalizedSha256),importedAt=time(o.importedAt),observationAt=o.observationAt===null?null:time(o.observationAt,true);
 const ageBasis=one(o.ageBasis,['OWNER_DECLARED_HAR_PAIR_START','UNKNOWN'] as const),freshness=one(o.freshness,['FRESH','STALE','UNKNOWN'] as const);
 if(o.source!==SOURCE||o.sourceVersion!==SOURCE_VERSION||o.normalizerRevision!==REVISION||o.bindingRevision!==BINDING||o.configVersionId!==config||receiptSummary.configVersionId!==config||receiptSummary.receiptId===importId||receiptSummary.normalizedSha256!==normalizedSha256||o.sourceTrust!=='OWNER_UPLOADED_UNVERIFIED'||o.populationCoverageKnown!==false||o.authorizesMetricPass!==false||httpComparisonMicros(receiptSummary.parsedAt)>httpComparisonMicros(importedAt)||httpComparisonMicros(importedAt)>planMicros(created))throw invalid();
 if(receiptSummary.counts.retainedPairCount===0){if(observationAt!==null||ageBasis!=='UNKNOWN'||freshness!=='UNKNOWN')throw invalid()}
 else {if(observationAt===null||ageBasis!=='OWNER_DECLARED_HAR_PAIR_START'||httpComparisonMicros(observationAt)>httpComparisonMicros(importedAt)||freshness!==(httpComparisonMicros(observationAt)>=planMicros(created)-BigInt(Math.min(30,maxAge))*86400000000n?'FRESH':'STALE'))throw invalid()}
 return {source:SOURCE,importId,configVersionId:config,sourceVersion:SOURCE_VERSION,normalizerRevision:REVISION,bindingRevision:BINDING,normalizedSha256,importedAt,observationAt,ageBasis,freshness,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',populationCoverageKnown:false,authorizesMetricPass:false,receiptSummary};
}
export function httpComparisonSnapshot(plan:StoredPlan){return plan.sources.find((s):s is HttpComparisonSourceSnapshot=>s.source===SOURCE)}
export async function verifyHttpComparisonSelection(request:{sourceImports:{source:string;importId:string}[];configVersionId:string;catalogVersionId:string},w:string,p:string,selected?:ImportSummary,originHash?:string,expectedOrigin?:string){
 const h=request.sourceImports.find(s=>s.source===SOURCE);
 if(!h){if(selected)throw invalid();return}
 if(!selected||!originHash||!expectedOrigin||await originSha(projectOrigin(expectedOrigin))!==originHash||selected.importId!==h.importId||selected.previewId!==selected.receipt.receiptId||selected.projectId!==p||selected.configVersionId!==request.configVersionId||selected.receipt.configVersionId!==request.configVersionId||selected.receipt.catalogVersionId!==request.catalogVersionId||selected.status!=='COMMITTED'||selected.receipt.workspaceId!==w||selected.receipt.projectId!==p||selected.receipt.expectedOriginSha256!==originHash)throw invalid();
 const verified=(await parseImports({items:[selected],total:1},w,p)).items[0];if(!eq(verified,selected))throw invalid();
}
export async function verifyHttpComparisonSnapshot(plan:StoredPlan,w:string,p:string,selected?:ImportSummary,originHash?:string,current=false){
 const h=httpComparisonSnapshot(plan);if(!h){if(selected)throw invalid();return}
 if(h.receiptSummary.workspaceId!==w||h.receiptSummary.projectId!==p)throw invalid();
 await verifyReceiptSummary(h.receiptSummary);
 if(current&&(!selected||!originHash||selected.importId!==h.importId||selected.previewId!==h.receiptSummary.receiptId||selected.configVersionId!==h.configVersionId||selected.createdAt!==h.importedAt||selected.projectId!==p||selected.status!=='COMMITTED'||originHash!==h.receiptSummary.expectedOriginSha256||!eq(selected.receipt,h.receiptSummary)))throw invalid();
}
const baseMissing:Record<HttpComparisonRuleId,string[]>={'M-24':['INDEPENDENT_IF_MODIFIED_SINCE_BEHAVIOR','INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_RESOURCE_COVERAGE','VERIFIED_CACHEABILITY','VERIFIED_SERVER_CONDITIONAL_BEHAVIOR','VERIFIED_UNCHANGED_REPRESENTATION','VERIFIED_WIRE_HTTP_BODY'],'M-X3':['INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_CASE_PATH_COVERAGE','VERIFIED_CANONICAL_LINK','VERIFIED_CASE_INSENSITIVE_ROUTE','VERIFIED_CONTENT_EQUIVALENCE','VERIFIED_REDIRECT_CHAIN_OR_CAUSALITY','VERIFIED_WIRE_HTTP']};
const positive:Record<HttpComparisonRuleId,string>={'M-24':'RETAINED_CONDITIONAL_HTTP_PAIRS','M-X3':'RETAINED_LOWERCASE_HTTP_PAIRS'};
const absent='FRESH_COMPATIBLE_HAR_HTTP_COMPARISON_REQUIRED';
const empty:Record<HttpComparisonRuleId,string>={'M-24':'NO_RETAINED_CONDITIONAL_HTTP_PAIR','M-X3':'NO_RETAINED_LOWERCASE_HTTP_PAIR'};
const familyFor=(r:HttpComparisonRuleId):Family=>r==='M-24'?'CONDITIONAL_GET':'LOWERCASE_REDIRECT';
const relevantCount=(c:Counts,r:HttpComparisonRuleId)=>r==='M-24'?c.conditional304Count+c.conditional200Count:c.lowercase301Count+c.lowercaseBoth200Count;
function missing(r:HttpComparisonRuleId,reason:string){return [...baseMissing[r],...(reason===absent?['FRESH_COMPATIBLE_IMPORT']:reason===empty[r]?[r==='M-24'?'RETAINED_CONDITIONAL_HTTP_PAIR':'RETAINED_LOWERCASE_HTTP_PAIR']:[])].sort()}
export function parseHttpComparisonRule(v:unknown,known:string[]):StoredRule{
 const o=exact(v,['ruleId','status','verdict','complete','reasonCodes','missingSources','evidenceIds','matchedEvidenceCount','omittedEvidenceCount','authorizesMetricPass']);
 const ruleId=one(o.ruleId,httpComparisonRuleIds);if(!known.includes(ruleId)||!Array.isArray(o.reasonCodes)||o.reasonCodes.length!==1||!Array.isArray(o.evidenceIds))throw invalid();
 const reason=one(o.reasonCodes[0],[positive[ruleId],absent,empty[ruleId]]),isPositive=reason===positive[ruleId],evidenceIds=o.evidenceIds.map(uuid),matchedEvidenceCount=integer(o.matchedEvidenceCount,0,25);
 if(o.status!=='COMPLETED'||o.complete!==false||o.authorizesMetricPass!==false||o.verdict!==(isPositive?'PARTIAL':'NO_DATA')||!eq(o.missingSources,missing(ruleId,reason))||integer(o.omittedEvidenceCount,0,0)!==0||new Set(evidenceIds).size!==evidenceIds.length||evidenceIds.length!==matchedEvidenceCount||isPositive!==(matchedEvidenceCount>0))throw invalid();
 return {ruleId,status:'COMPLETED',verdict:isPositive?'PARTIAL':'NO_DATA',complete:false,authorizesMetricPass:false,reasonCodes:[reason],missingSources:missing(ruleId,reason),evidenceIds,matchedEvidenceCount,omittedEvidenceCount:0};
}
const commonKeys=['firstStartedAt','secondStartedAt','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames'];
const conditionalKeys=['baselineEtag','baselineLastModified','repeatIfNoneMatch','repeatIfModifiedSince','repeatEtag','repeatLastModified','repeatBodySize'];
const relation=['BOTH_ABSENT','SINGLE_LITERAL_MATCH'] as const;
const varyFields={accept:'accept','accept-charset':'acceptCharset','accept-encoding':'acceptEncoding','accept-language':'acceptLanguage'} as const;
function parseCommon(o:Record<string,unknown>,h:HttpComparisonSourceSnapshot,firstStatus:200|301,secondStatus:200|304):Common{
 const firstStartedAt=time(o.firstStartedAt,true),secondStartedAt=time(o.secondStartedAt,true),delta=httpComparisonMicros(secondStartedAt)-httpComparisonMicros(firstStartedAt);
 if(delta<=0n||delta>600000000n||o.firstStatus!==firstStatus||o.secondStatus!==secondStatus||h.observationAt===null||httpComparisonMicros(firstStartedAt)<httpComparisonMicros(h.observationAt)||httpComparisonMicros(secondStartedAt)>httpComparisonMicros(h.importedAt)||!Array.isArray(o.varyNames)||o.varyNames.length>4)throw invalid();
 const names=o.varyNames.map(x=>one(x,Object.keys(varyFields) as VaryName[]));const common={firstStartedAt,secondStartedAt,firstStatus,secondStatus,accept:one(o.accept,relation),acceptLanguage:one(o.acceptLanguage,relation),acceptEncoding:one(o.acceptEncoding,relation),acceptCharset:one(o.acceptCharset,relation),varyNames:names};
 if(names.some((n,i)=>common[varyFields[n]]!=='SINGLE_LITERAL_MATCH'||i>0&&names[i-1]!>=n))throw invalid();return common;
}
export function parseHttpComparisonEvidence(v:unknown,plan:StoredPlan):StoredEvidence {
 const o=exact(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','harHttpComparisonPair']),h=httpComparisonSnapshot(plan);
 if(!h||h.freshness!=='FRESH'||o.source!==SOURCE||o.kind!==httpComparisonKind||o.importId!==h.importId||o.normalizedSha256!==h.normalizedSha256||o.sourceTrust!=='OWNER_UPLOADED_UNVERIFIED')throw invalid();
 const p=exact(o.harHttpComparisonPair,['pairOrdinal','family','firstNativeOrdinal','secondNativeOrdinal','outcome','observation']),pairOrdinal=integer(p.pairOrdinal,1,h.receiptSummary.counts.declaredPairCount),firstNativeOrdinal=integer(p.firstNativeOrdinal,1,h.receiptSummary.nativeEntriesCount),secondNativeOrdinal=integer(p.secondNativeOrdinal,1,h.receiptSummary.nativeEntriesCount),family=one(p.family,['CONDITIONAL_GET','LOWERCASE_REDIRECT'] as const);
 if(pairOrdinal!==integer(o.ordinal,1,50)||firstNativeOrdinal>=secondNativeOrdinal||!plan.ruleIds.includes(family==='CONDITIONAL_GET'?'M-24':'M-X3'))throw invalid();
 let pair:HarHttpComparisonPair;
 if(family==='CONDITIONAL_GET'){
  const outcome=one(p.outcome,['CONDITIONAL_304_REPORTED','CONDITIONAL_200_REPORTED'] as const),a=exact(p.observation,[...commonKeys,...conditionalKeys]),common=parseCommon(a,h,200,outcome==='CONDITIONAL_304_REPORTED'?304:200);
  const c={...common,firstStatus:200 as const,baselineEtag:one(a.baselineEtag,['SINGLE_VALID_STRONG'] as const),baselineLastModified:one(a.baselineLastModified,['SINGLE_VALID_IMF_FIXDATE'] as const),repeatIfNoneMatch:one(a.repeatIfNoneMatch,['SINGLE_LITERAL_MATCH'] as const),repeatIfModifiedSince:one(a.repeatIfModifiedSince,['SINGLE_LITERAL_MATCH'] as const)};
  pair=outcome==='CONDITIONAL_304_REPORTED'?{pairOrdinal,firstNativeOrdinal,secondNativeOrdinal,family,outcome,observation:{...c,secondStatus:304,repeatEtag:one(a.repeatEtag,['ABSENT','SINGLE_LITERAL_MATCH'] as const),repeatLastModified:one(a.repeatLastModified,['ABSENT','SINGLE_LITERAL_MATCH'] as const),repeatBodySize:one(a.repeatBodySize,['WRITER_REPORTED_ZERO_304'] as const)}}:{pairOrdinal,firstNativeOrdinal,secondNativeOrdinal,family,outcome,observation:{...c,secondStatus:200,repeatEtag:one(a.repeatEtag,['SINGLE_LITERAL_MATCH'] as const),repeatLastModified:one(a.repeatLastModified,['SINGLE_LITERAL_MATCH'] as const),repeatBodySize:one(a.repeatBodySize,['WRITER_REPORTED_POSITIVE_200'] as const)}};
 }else {
  const outcome=one(p.outcome,['LOWERCASE_301_REPORTED','LOWERCASE_BOTH_200_REPORTED'] as const),a=exact(p.observation,[...commonKeys,'firstLocationState']),common=parseCommon(a,h,outcome==='LOWERCASE_301_REPORTED'?301:200,200);
  pair=outcome==='LOWERCASE_301_REPORTED'?{pairOrdinal,firstNativeOrdinal,secondNativeOrdinal,family,outcome,observation:{...common,firstStatus:301,secondStatus:200,firstLocationState:one(a.firstLocationState,['SINGLE_LITERAL_RESOLVED_TO_SECOND'] as const)}}:{pairOrdinal,firstNativeOrdinal,secondNativeOrdinal,family,outcome,observation:{...common,firstStatus:200,secondStatus:200,firstLocationState:one(a.firstLocationState,['ABSENT'] as const)}};
 }
 return {evidenceId:uuid(o.evidenceId),source:SOURCE,importId:h.importId,normalizedSha256:h.normalizedSha256,kind:httpComparisonKind,ordinal:pairOrdinal,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',harHttpComparisonPair:pair};
}
export function validateHttpComparisonPartition(plan:StoredPlan,rule:StoredRule,refs:StoredEvidence[]){
 const r=parseHttpComparisonRule(rule,plan.ruleIds),id=one(r.ruleId,httpComparisonRuleIds),h=httpComparisonSnapshot(plan),n=h?relevantCount(h.receiptSummary.counts,id):0,reason=!h?absent:n===0?empty[id]:h.freshness!=='FRESH'?absent:positive[id],expected=reason===positive[id]?n:0;
 if(r.reasonCodes[0]!==reason||refs.length!==expected||r.matchedEvidenceCount!==expected||refs.some((x,i)=>x.evidenceId!==r.evidenceIds[i]))throw invalid();
 const pairs=refs.map(e=>parseHttpComparisonEvidence(e,plan).harHttpComparisonPair!);
 const seen=new Set<number>();for(let i=0;i<pairs.length;i++){const p=pairs[i]!;if(p.family!==familyFor(id)||seen.has(p.firstNativeOrdinal)||seen.has(p.secondNativeOrdinal)||i>0&&pairs[i-1]!.pairOrdinal>=p.pairOrdinal)throw invalid();seen.add(p.firstNativeOrdinal);seen.add(p.secondNativeOrdinal)}
 if(expected>0&&h){const c=h.receiptSummary.counts;if(id==='M-24'?(pairs.filter(p=>p.outcome==='CONDITIONAL_304_REPORTED').length!==c.conditional304Count||pairs.filter(p=>p.outcome==='CONDITIONAL_200_REPORTED').length!==c.conditional200Count):(pairs.filter(p=>p.outcome==='LOWERCASE_301_REPORTED').length!==c.lowercase301Count||pairs.filter(p=>p.outcome==='LOWERCASE_BOTH_200_REPORTED').length!==c.lowercaseBoth200Count))throw invalid()}
}
export function validateVisibleHttpComparison(plan:StoredPlan,evidence:StoredEvidence[]){
 const h=httpComparisonSnapshot(plan),pairs=evidence.filter(hasHttpComparisonShape).map(e=>parseHttpComparisonEvidence(e,plan).harHttpComparisonPair!);
 const entries=new Map<number,{family:Family;first:boolean;identity:unknown}>();
 for(const p of pairs)for(const first of [true,false]){
  const o=p.observation,n=first?p.firstNativeOrdinal:p.secondNativeOrdinal,identity=[first?o.firstStartedAt:o.secondStartedAt,first?o.firstStatus:o.secondStatus,o.accept,o.acceptLanguage,o.acceptEncoding,o.acceptCharset,o.varyNames],previous=entries.get(n);
  if(previous&&(previous.family===p.family||!(previous.family==='CONDITIONAL_GET'?previous.first:first)||identity[1]!==200||!eq(previous.identity,identity)))throw invalid();
  entries.set(n,{family:p.family,first,identity});
 }
 if(h&&h.freshness==='FRESH'&&pairs.length===h.receiptSummary.counts.retainedPairCount&&pairs.length&&pairs.map(p=>p.observation.firstStartedAt).sort()[0]!==h.observationAt)throw invalid();
}
export const httpComparisonTitles:Record<HttpComparisonRuleId,string>={'M-24':'Сохранённые пары условных GET (HAR)','M-X3':'Сохранённые пары регистра пути (HAR)'};
export const httpComparisonDescriptions:Record<HttpComparisonRuleId,string>={'M-24':'Самостоятельная проверка If-Modified-Since не проводилась; при наличии If-None-Match нельзя приписать результат одному If-Modified-Since. 304 и размер тела — сведения отчёта, а не проверка передачи по сети.','M-X3':'Сравнение регистра не подтверждает canonical, переход по цепочке, эквивалентность содержимого или допустимость регистронезависимого маршрута. Владелец исключил намеренно регистрозависимые идентификаторы; это не независимая проверка.'};
export const httpComparisonLabels:Record<string,string>={[absent]:'Нужен явно выбранный совместимый свежий импорт HAR',[empty['M-24']]:'Нет сохранённых пар нужного типа',[empty['M-X3']]:'Нет сохранённых пар нужного типа',[positive['M-24']]:httpComparisonTitles['M-24'],[positive['M-X3']]:httpComparisonTitles['M-X3'],INDEPENDENT_IF_MODIFIED_SINCE_BEHAVIOR:'Независимая проверка поведения If-Modified-Since',INDEPENDENT_NATIVE_REPORT_VERIFICATION:'Независимая проверка исходного отчёта',REPRESENTATIVE_RESOURCE_COVERAGE:'Репрезентативная область ресурсов',VERIFIED_CACHEABILITY:'Проверенная возможность кеширования',VERIFIED_SERVER_CONDITIONAL_BEHAVIOR:'Проверенное условное поведение сервера',VERIFIED_UNCHANGED_REPRESENTATION:'Проверенное неизменное представление',VERIFIED_WIRE_HTTP_BODY:'Проверенное тело HTTP на уровне передачи',REPRESENTATIVE_CASE_PATH_COVERAGE:'Репрезентативная область вариантов регистра',VERIFIED_CANONICAL_LINK:'Проверенный canonical',VERIFIED_CASE_INSENSITIVE_ROUTE:'Проверенный регистронезависимый маршрут',VERIFIED_CONTENT_EQUIVALENCE:'Проверенная эквивалентность содержимого',VERIFIED_REDIRECT_CHAIN_OR_CAUSALITY:'Проверенная цепочка редиректа или причинность',VERIFIED_WIRE_HTTP:'Проверенная передача HTTP',RETAINED_CONDITIONAL_HTTP_PAIR:'Сохранённая пара условных GET',RETAINED_LOWERCASE_HTTP_PAIR:'Сохранённая пара регистра пути'};
