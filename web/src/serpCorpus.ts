import {ApiError,fetchJson,postJson,type JsonResponsePolicy} from './api';
import {CATALOG,hashTokens,parseUrl,projectOrigin,originSha,type ImportSummary,type Url,type ListState} from './serpAdvanced';

export const SOURCE='SERP_ADVANCED_CORPUS_OWNER' as const;
const VERSION='owner-selection-v1' as const, REVISION='retained-serp-top10-corpus-v1' as const, BINDING='serp-corpus-binding-v1' as const;
export const MAX_MEMBERS=10;
export const consentKeys=['confirmAuthorizedAggregation','confirmDeclaredSelectedCore','acknowledgeUnverifiedAndNoCoverage'] as const;
export type Consent=Record<typeof consentKeys[number],true>;
export type SelectedPair={importId:string;normalizedSha256:string};
export type Pending={previewId:string;previewHash:string;key:string};
export const reasons=['NATIVE_ITEMS_NOT_RETAINED','QUERY_CORRECTION_REPORTED','DUPLICATE_RANK_GROUP','MISSING_RANK_GROUP','NON_USABLE_URL','RANK_ORDER_INCONSISTENT'] as const;
export type Reason=typeof reasons[number];
export type Row={itemOrdinal:number;rankGroup:number;rankAbsolute:number;page:number;position:'LEFT'|'RIGHT';url:Url};
export type Member={importId:string;normalizedSha256:string;querySha256:string;observedAt:string;importCreatedAt:string;spellState:'NONE_REPORTED'|'CORRECTION_REPORTED';nativeItemsState:ListState;eligibleDepth10:boolean;eligibilityReason:Reason|null;rows:Row[]};
export type Receipt={receiptId:string;workspaceId:string;projectId:string;configVersionId:string;catalogVersionId:typeof CATALOG;expectedOriginSha256:string;source:typeof SOURCE;sourceVersion:typeof VERSION;normalizerRevision:typeof REVISION;bindingRevision:typeof BINDING;sourceTrust:'OWNER_UPLOADED_UNVERIFIED';populationCoverageKnown:false;authorizesMetricPass:false;nativeApiVersion:string;searchDomainSha256:string;locationCode:number;languageCode:string;device:'DESKTOP'|'MOBILE';os:'WINDOWS'|'MACOS'|'ANDROID'|'IOS';declaredUtcDay:string;observedAtMin:string;observedAtMax:string;coreCount:number;eligibleDepth10Count:number;coreSha256:string;sourceSetSha256:string;members:Member[];normalizedSha256:string};
export type Preview={previewId:string;previewHash:string;projectId:string;configVersionId:string;catalogVersionId:typeof CATALOG;createdAt:string;expiresAt:string;receipt:Receipt};
export type Corpus=Omit<Preview,'expiresAt'>&{corpusId:string;status:'COMMITTED'};
export type History={items:Corpus[];nextCursor:string|null};

const receiptKeys=['receiptId','workspaceId','projectId','configVersionId','catalogVersionId','expectedOriginSha256','source','sourceVersion','normalizerRevision','bindingRevision','sourceTrust','populationCoverageKnown','authorizesMetricPass','nativeApiVersion','searchDomainSha256','locationCode','languageCode','device','os','declaredUtcDay','observedAtMin','observedAtMax','coreCount','eligibleDepth10Count','coreSha256','sourceSetSha256','members','normalizedSha256'] as const;
const memberKeys=['importId','normalizedSha256','querySha256','observedAt','importCreatedAt','spellState','nativeItemsState','eligibleDepth10','eligibilityReason','rows'] as const;
const rowKeys=['itemOrdinal','rankGroup','rankAbsolute','page','position','url'] as const;
const previewKeys=['previewId','previewHash','projectId','configVersionId','catalogVersionId','createdAt','expiresAt','receipt'] as const;
const corpusKeys=['corpusId','previewId','previewHash','projectId','configVersionId','catalogVersionId','createdAt','status','receipt'] as const;
const invalid=()=>new Error('Не удалось проверить ответ корпуса SERP');
const emptySha='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';
function obj(v:unknown,keys:readonly string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function str(v:unknown){if(typeof v!=='string')throw invalid();return v}
function uuid(v:unknown){const s=str(v);if(s.length!==36||!/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(s))throw invalid();return s}
function sha(v:unknown){const s=str(v);if(s.length!==64||!/^[a-f0-9]{64}$/.test(s)||s===emptySha)throw invalid();return s}
function one<K extends string>(v:unknown,allowed:readonly K[]):K{if(typeof v!=='string'||!allowed.includes(v as K))throw invalid();return v as K}
function int(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function exact<T extends string|boolean>(v:unknown,e:T):T{if(v!==e)throw invalid();return e}
function arr<T>(v:unknown,min:number,max:number,parse:(x:unknown,i:number)=>T):T[]{if(!Array.isArray(v)||v.length<min||v.length>max)throw invalid();return v.map(parse)}
function instant(v:unknown,fixed6=true){const s=str(v),p=fixed6?/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d\.\d{6}Z$/:/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\dZ$/;if(s.length!==(fixed6?27:20)||!p.test(s)||Number(s.slice(0,4))<1970||!Number.isFinite(Date.parse(s))||new Date(s).toISOString().slice(0,19)!==s.slice(0,19))throw invalid();return s}
const micros=(s:string)=>BigInt(Date.parse(s.slice(0,19)+'Z'))*1000n+BigInt(s.length===27?s.slice(20,26):'0');
const compare=(a:string,b:string)=>a<b?-1:a>b?1:0;
const eq=(a:unknown,b:unknown)=>JSON.stringify(a)===JSON.stringify(b);

export function eligibility(m:Pick<Member,'nativeItemsState'|'spellState'|'rows'>):Reason|null{
 if(m.nativeItemsState!=='ARRAY_RETAINED')return 'NATIVE_ITEMS_NOT_RETAINED';
 if(m.spellState!=='NONE_REPORTED')return 'QUERY_CORRECTION_REPORTED';
 const groups=new Set(m.rows.map(r=>r.rankGroup));
 if(groups.size!==m.rows.length)return 'DUPLICATE_RANK_GROUP';
 if(groups.size!==10)return 'MISSING_RANK_GROUP';
 if(m.rows.some(r=>r.url.state!=='USABLE'))return 'NON_USABLE_URL';
 const ordered=[...m.rows].sort((a,b)=>a.rankGroup-b.rankGroup);
 if(ordered.some((r,i)=>i>0&&(ordered[i-1]!.itemOrdinal>=r.itemOrdinal||ordered[i-1]!.rankAbsolute>=r.rankAbsolute)))return 'RANK_ORDER_INCONSISTENT';
 return null
}
function parseRow(v:unknown):Row{const o=obj(v,rowKeys);return {itemOrdinal:int(o.itemOrdinal,1,500),rankGroup:int(o.rankGroup,1,10),rankAbsolute:int(o.rankAbsolute,1,1000),page:int(o.page,1,100),position:one(o.position,['LEFT','RIGHT']),url:parseUrl(o.url)}}
function parseMember(v:unknown):Member{
 const o=obj(v,memberKeys),rows=arr(o.rows,0,100,parseRow),nativeItemsState=one(o.nativeItemsState,['NOT_AVAILABLE','ARRAY_RETAINED']),spellState=one(o.spellState,['NONE_REPORTED','CORRECTION_REPORTED']),observedAt=instant(o.observedAt,false),importCreatedAt=instant(o.importCreatedAt);
 if(rows.some((r,i)=>i>0&&rows[i-1]!.itemOrdinal>=r.itemOrdinal)||nativeItemsState==='NOT_AVAILABLE'&&rows.length!==0||micros(observedAt)>micros(importCreatedAt))throw invalid();
 const eligibilityReason=eligibility({rows,nativeItemsState,spellState}),eligibleDepth10=eligibilityReason===null;
 if(o.eligibilityReason!==eligibilityReason||o.eligibleDepth10!==eligibleDepth10)throw invalid();
 return {importId:uuid(o.importId),normalizedSha256:sha(o.normalizedSha256),querySha256:sha(o.querySha256),observedAt,importCreatedAt,spellState,nativeItemsState,eligibleDepth10,eligibilityReason,rows}
}
export function parseReceipt(v:unknown,w:string,p:string):Receipt{
 const o=obj(v,receiptKeys),members=arr(o.members,2,MAX_MEMBERS,parseMember),coreCount=int(o.coreCount,2,MAX_MEMBERS),eligibleDepth10Count=int(o.eligibleDepth10Count,0,coreCount),nativeApiVersion=str(o.nativeApiVersion),languageCode=str(o.languageCode),device=one(o.device,['DESKTOP','MOBILE']),os=one(o.os,['WINDOWS','MACOS','ANDROID','IOS']),declaredUtcDay=str(o.declaredUtcDay),observedAtMin=instant(o.observedAtMin,false),observedAtMax=instant(o.observedAtMax,false),receiptId=uuid(o.receiptId);
 if(o.workspaceId!==uuid(w)||o.projectId!==uuid(p)||nativeApiVersion.length>32||!/^\d+(?:\.\d+){1,3}$/.test(nativeApiVersion)||languageCode.length>22||!(/^[a-z]{2,3}(?:-[a-z0-9]{2,8}){0,2}$/).test(languageCode)||(device==='DESKTOP')!==['WINDOWS','MACOS'].includes(os)||members.length!==coreCount||members.filter(m=>m.eligibleDepth10).length!==eligibleDepth10Count||members.some((m,i)=>m.observedAt.slice(0,10)!==declaredUtcDay||i>0&&members[i-1]!.querySha256>=m.querySha256)||new Set(members.map(m=>m.importId)).size!==members.length)throw invalid();
 const times=members.map(m=>m.observedAt).sort(compare);
 if(observedAtMin!==times[0]||observedAtMax!==times[times.length-1])throw invalid();
 return {receiptId,workspaceId:w,projectId:p,configVersionId:uuid(o.configVersionId),catalogVersionId:exact(o.catalogVersionId,CATALOG),expectedOriginSha256:sha(o.expectedOriginSha256),source:exact(o.source,SOURCE),sourceVersion:exact(o.sourceVersion,VERSION),normalizerRevision:exact(o.normalizerRevision,REVISION),bindingRevision:exact(o.bindingRevision,BINDING),sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),populationCoverageKnown:exact(o.populationCoverageKnown,false),authorizesMetricPass:exact(o.authorizesMetricPass,false),nativeApiVersion,searchDomainSha256:sha(o.searchDomainSha256),locationCode:int(o.locationCode,1,2147483647),languageCode,device,os,declaredUtcDay,observedAtMin,observedAtMax,coreCount,eligibleDepth10Count,coreSha256:sha(o.coreSha256),sourceSetSha256:sha(o.sourceSetSha256),members,normalizedSha256:sha(o.normalizedSha256)}
}

type Token=string|number|boolean|null;
const rowTokens=(r:Row):Token[]=>['1',r.itemOrdinal,r.rankGroup,r.rankAbsolute,r.page,r.position,'1',r.url.state,r.url.urlSha256,r.url.hostSha256];
const memberTokens=(m:Member):Token[]=>['1',m.importId,m.normalizedSha256,m.querySha256,m.observedAt,m.importCreatedAt,m.spellState,m.nativeItemsState,m.eligibleDepth10,m.eligibilityReason,m.rows.length,...m.rows.flatMap(rowTokens)];
export function coreSha(r:Receipt){return hashTokens(['serp-corpus-core-v1',r.workspaceId,r.projectId,r.catalogVersionId,r.expectedOriginSha256,r.nativeApiVersion,r.searchDomainSha256,r.locationCode,r.languageCode,r.device,r.os,r.coreCount,...r.members.map(m=>m.querySha256)])}
export function sourceSetSha(r:Receipt){return hashTokens(['serp-corpus-source-set-v1',r.workspaceId,r.projectId,r.configVersionId,r.catalogVersionId,r.members.length,...[...r.members].sort((a,b)=>compare(a.importId,b.importId)).flatMap(m=>[m.importId,m.normalizedSha256])])}
export function normalizedSha(r:Receipt){return hashTokens(['serp-corpus-normalized-v1',r.receiptId,r.workspaceId,r.projectId,r.configVersionId,r.catalogVersionId,r.expectedOriginSha256,r.source,r.sourceVersion,r.normalizerRevision,r.bindingRevision,r.sourceTrust,r.populationCoverageKnown,r.authorizesMetricPass,r.nativeApiVersion,r.searchDomainSha256,r.locationCode,r.languageCode,r.device,r.os,r.declaredUtcDay,r.observedAtMin,r.observedAtMax,r.coreCount,r.eligibleDepth10Count,r.coreSha256,r.sourceSetSha256,r.members.length,...r.members.flatMap(memberTokens)])}
export function previewSha(r:Preview,actor:string){return hashTokens(['serp-corpus-preview-v1',r.receipt.workspaceId,r.projectId,r.configVersionId,r.catalogVersionId,str(actor),r.previewId,r.createdAt,r.expiresAt,true,true,true,r.receipt.normalizedSha256])}
export async function verifiedReceipt(v:unknown,w:string,p:string){const r=parseReceipt(v,w,p);if(await coreSha(r)!==r.coreSha256||await sourceSetSha(r)!==r.sourceSetSha256||await normalizedSha(r)!==r.normalizedSha256)throw invalid();return r}
function verifyEnvelope(o:Record<string,unknown>,r:Receipt,p:string,createdAt:string){
 if(o.projectId!==p||o.configVersionId!==r.configVersionId||o.catalogVersionId!==r.catalogVersionId||o.previewId!==r.receiptId||r.members.some(m=>micros(m.importCreatedAt)>micros(createdAt)))throw invalid();
}
export async function parsePreview(v:unknown,w:string,p:string,actor:string):Promise<Preview>{
 const o=obj(v,previewKeys),receipt=await verifiedReceipt(o.receipt,w,p),createdAt=instant(o.createdAt),expiresAt=instant(o.expiresAt),previewId=uuid(o.previewId),previewHash=sha(o.previewHash);
 verifyEnvelope(o,receipt,p,createdAt);
 if(micros(expiresAt)-micros(createdAt)!==900000000n)throw invalid();
 const res:Preview={previewId,previewHash,projectId:p,configVersionId:receipt.configVersionId,catalogVersionId:CATALOG,createdAt,expiresAt,receipt};
 if(await previewSha(res,actor)!==previewHash)throw invalid();return res
}
export async function parseCorpus(v:unknown,w:string,p:string,pending?:Pending,preview?:Preview):Promise<Corpus>{
 const o=obj(v,corpusKeys),receipt=await verifiedReceipt(o.receipt,w,p),createdAt=instant(o.createdAt),previewId=uuid(o.previewId),previewHash=sha(o.previewHash),corpusId=uuid(o.corpusId);
 verifyEnvelope(o,receipt,p,createdAt);
 if(corpusId===previewId||o.status!=='COMMITTED'||pending&&(previewId!==pending.previewId||previewHash!==pending.previewHash)||preview&&(previewId!==preview.previewId||previewHash!==preview.previewHash||createdAt<preview.createdAt||createdAt>=preview.expiresAt||!eq(receipt,preview.receipt)))throw invalid();
 return {corpusId,previewId,previewHash,projectId:p,configVersionId:receipt.configVersionId,catalogVersionId:CATALOG,createdAt,status:'COMMITTED',receipt}
}
export async function parseHistory(v:unknown,w:string,p:string,prior?:Corpus):Promise<History>{
 const o=obj(v,['items','nextCursor']),items=await Promise.all(arr(o.items,0,1,x=>parseCorpus(x,w,p))),nextCursor=o.nextCursor===null?null:uuid(o.nextCursor),item=items[0];
 if(nextCursor!==null&&nextCursor!==item?.corpusId||prior&&item&&(item.corpusId===prior.corpusId||item.createdAt>prior.createdAt||item.createdAt===prior.createdAt&&item.corpusId>=prior.corpusId))throw invalid();
 return {items,nextCursor}
}

// Compare the proved corpus envelope with the actual explicit V045 summary selection,
// not with a caller-provided digest/row array. Rows themselves are independently
// integrity-checked here but only the server has the original source proof.
export function currentSources(items:readonly ImportSummary[],w:string,p:string,config:string){
 return items.filter(s=>s.status==='COMMITTED'&&s.projectId===p&&s.configVersionId===config&&s.catalogVersionId===CATALOG&&s.receipt.workspaceId===w&&s.receipt.projectId===p&&s.receipt.configVersionId===config&&s.receipt.catalogVersionId===CATALOG&&s.receipt.normalizedSha256!==emptySha)
}
export function selectedPairs(items:readonly ImportSummary[]):SelectedPair[]{
 return items.map(s=>({importId:uuid(s.importId),normalizedSha256:sha(s.receipt.normalizedSha256)})).sort((a,b)=>compare(a.importId,b.importId))
}
function verifySelected(r:Receipt,selected:readonly ImportSummary[],config:string,originHash:string){
 if(r.configVersionId!==config||r.expectedOriginSha256!==originHash||selected.length!==r.coreCount)throw invalid();
 const byId=new Map(selected.map(s=>[s.importId,s]));
 for(const m of r.members){
  const s=byId.get(m.importId);if(!s)throw invalid();const a=s.receipt;
  if(m.normalizedSha256!==a.normalizedSha256||m.querySha256!==a.querySha256||m.observedAt!==a.observedAt||m.importCreatedAt!==s.createdAt||m.spellState!==a.spellState||m.nativeItemsState!==a.nativeItemsState||m.rows.length>a.counts.organicItems||m.rows.some(row=>row.itemOrdinal>a.nativeItemsCount)||m.rows.filter(row=>row.url.state==='USABLE').length>a.counts.usableUrls||m.rows.filter(row=>row.url.state==='UNAVAILABLE').length>a.counts.unavailableUrls||m.rows.filter(row=>row.url.state==='UNSAFE_OR_UNSUPPORTED').length>a.counts.unsupportedUrls||r.expectedOriginSha256!==a.expectedOriginSha256||r.nativeApiVersion!==a.nativeApiVersion||r.searchDomainSha256!==a.searchDomainSha256||r.languageCode!==a.languageCode||r.locationCode!==a.locationCode||r.device!==a.device||r.os!==a.os)throw invalid()
 }
}
const errors:Record<number,{title:string;detail:string;codes:string[]}>={
400:{title:'Bad Request',detail:'SERP corpus request rejected',codes:['INVALID_SERP_CORPUS_FORMAT','INVALID_SERP_CORPUS_HEADERS','INVALID_SERP_CORPUS_CONFIRMATION','INVALID_SERP_CORPUS_SCOPE']},
404:{title:'Not Found',detail:'SERP corpus resource not found',codes:['PROJECT_NOT_FOUND','SERP_CORPUS_PREVIEW_NOT_FOUND','SERP_CORPUS_NOT_FOUND']},
409:{title:'Conflict',detail:'SERP corpus conflict',codes:['SERP_CORPUS_CONFIG_STALE','SERP_CORPUS_SOURCE_UNAVAILABLE','SERP_CORPUS_SOURCE_DIGEST_MISMATCH','SERP_CORPUS_CONTEXT_MISMATCH','SERP_CORPUS_DUPLICATE_QUERY','SERP_CORPUS_PREVIEW_MISMATCH','SERP_CORPUS_PREVIEW_EXPIRED','SERP_CORPUS_PREVIEW_USED','SERP_CORPUS_DUPLICATE_SET','SERP_CORPUS_PREVIEW_LIMIT','SERP_CORPUS_IMPORT_LIMIT','IDEMPOTENCY_CONFLICT']},
413:{title:'Payload Too Large',detail:'SERP corpus size limit exceeded',codes:['SERP_CORPUS_LIMIT','SERP_CORPUS_SOURCE_LIMIT']},
415:{title:'Unsupported Media Type',detail:'SERP corpus media unsupported',codes:['SERP_CORPUS_MEDIA_UNSUPPORTED']},
429:{title:'Too Many Requests',detail:'SERP corpus preview rate limit exceeded',codes:['SERP_CORPUS_PREVIEW_RATE_LIMIT']},
500:{title:'Internal Server Error',detail:'SERP corpus integrity error',codes:['INVALID_STORED_SERP_CORPUS']},
503:{title:'Service Unavailable',detail:'SERP corpus temporarily unavailable',codes:['SERVICE_UNAVAILABLE']}
};
export function validProblem(v:unknown,status:number){try{const o=obj(v,['type','title','status','detail','code']),e=errors[status];return !!e&&o.type==='about:blank'&&o.title===e.title&&o.detail===e.detail&&o.status===status&&typeof o.code==='string'&&e.codes.includes(o.code)}catch{return false}}
const policy=(expectedStatus:number):JsonResponsePolicy=>({expectedStatus,problem:validProblem,parseBody:parseStrictResponse});
const prefix=(p:string)=>'/api/v1/projects/'+uuid(p),previews=(p:string)=>prefix(p)+'/serp-corpus-previews',corpora=(p:string)=>prefix(p)+'/serp-corpora';
function idem(v:unknown){const s=str(v);if(!/^[A-Za-z0-9._:-]{16,128}$/.test(s))throw invalid();return s}
export async function createPreview(w:string,p:string,config:string,actor:string,siteUrl:string,selected:readonly ImportSummary[],consent:Consent,signal:AbortSignal){
 const c=obj(consent,consentKeys);consentKeys.forEach(k=>exact(c[k],true));const originHash=await originSha(projectOrigin(siteUrl)),members=selectedPairs(selected);
 if(members.length<2||members.length>MAX_MEMBERS||new Set(members.map(m=>m.importId)).size!==members.length||currentSources(selected,w,p,config).length!==selected.length||selected.some(s=>s.receipt.expectedOriginSha256!==originHash)||signal.aborted)throw invalid();
 const body={configVersionId:uuid(config),catalogVersionId:CATALOG,members,confirmAuthorizedAggregation:true,confirmDeclaredSelectedCore:true,acknowledgeUnverifiedAndNoCoverage:true};
 if(new TextEncoder().encode(JSON.stringify(body)).length>4096)throw invalid();
 const r=await parsePreview(await postJson(previews(p),body,signal,undefined,uuid(w),policy(201)),w,p,actor);
 verifySelected(r.receipt,selected,config,originHash);return r
}
export async function getPreview(w:string,p:string,actor:string,id:string,signal:AbortSignal){const r=await parsePreview(await fetchJson(previews(p)+'/'+uuid(id),signal,uuid(w),policy(200)),w,p,actor);if(r.previewId!==id)throw invalid();return r}
export async function commitCorpus(w:string,p:string,pending:Pending,preview:Preview,signal:AbortSignal){
 if(preview.previewId!==pending.previewId||preview.previewHash!==pending.previewHash||preview.receipt.workspaceId!==w||preview.projectId!==p)throw invalid();
 return parseCorpus(await postJson(corpora(p),{previewId:uuid(pending.previewId),previewHash:sha(pending.previewHash),confirmCorpus:true},signal,idem(pending.key),uuid(w),policy(201)),w,p,pending,preview)
}
export async function listCorpora(w:string,p:string,signal:AbortSignal,prior?:Corpus){return parseHistory(await fetchJson(corpora(p)+(prior?'?cursor='+uuid(prior.corpusId):''),signal,uuid(w),policy(200)),w,p,prior)}
export async function getCorpus(w:string,p:string,expected:Corpus,signal:AbortSignal){const r=await parseCorpus(await fetchJson(corpora(p)+'/'+uuid(expected.corpusId),signal,uuid(w),policy(200)),w,p);if(!eq(r,expected))throw invalid();return r}
export function definiteNoCorpus(e:unknown,p:string){return e instanceof ApiError&&e.request?.method==='POST'&&e.request.path===corpora(p)&&e.problemStatusMatches&&(e.status===409&&['SERP_CORPUS_CONFIG_STALE','SERP_CORPUS_PREVIEW_MISMATCH','SERP_CORPUS_PREVIEW_EXPIRED','SERP_CORPUS_PREVIEW_USED','SERP_CORPUS_DUPLICATE_SET','SERP_CORPUS_IMPORT_LIMIT','IDEMPOTENCY_CONFLICT'].includes(e.problemCode??'')||e.status===404&&e.problemCode==='SERP_CORPUS_PREVIEW_NOT_FOUND')}

// JSON.parse alone collapses duplicate keys and decimal/exponent variants.
// This bounded lexical validation is opt-in for corpus responses only.
export function parseStrictResponse(raw:string):unknown{
 if(raw.length>1048576||raw.charCodeAt(0)===0xfeff)throw invalid();
 let i=0,nodes=0;
 function white(){while(i<raw.length&&' \t\r\n'.includes(raw[i]!))i++}
 function string(){const start=i;if(raw[i++]!=='"')throw invalid();while(i<raw.length){const c=raw[i++]!;if(c==='"'){const value:unknown=JSON.parse(raw.slice(start,i));if(typeof value!=='string'||value.length>512||/[\u0000-\u001f]/.test(value)||/[\ud800-\udfff]/u.test(value))throw invalid();return value}if(c==='\\'){if(i>=raw.length)throw invalid();i++}else if(c.charCodeAt(0)<32)throw invalid()}throw invalid()}
 function value(depth:number){white();if(depth>12||++nodes>30000)throw invalid();const c=raw[i];if(c==='{'){i++;white();const keys=new Set<string>();if(raw[i]==='}'){i++;return}for(;;){white();const k=string();if(k.length>64||keys.has(k))throw invalid();keys.add(k);white();if(raw[i++]!==':')throw invalid();value(depth+1);white();const sep=raw[i++];if(sep==='}')return;if(sep!==',')throw invalid()}}else if(c==='['){i++;white();if(raw[i]===']'){i++;return}for(;;){value(depth+1);white();const sep=raw[i++];if(sep===']')return;if(sep!==',')throw invalid()}}else if(c==='"'){string()}else{const token=/^(?:0|[1-9]\d{0,10}|true|false|null)/.exec(raw.slice(i,i+12));if(!token)throw invalid();i+=token[0].length}}
 try{value(0);white();if(i!==raw.length)throw invalid();return JSON.parse(raw)}catch{throw invalid()}
}

const storagePrefix='adops:serp-corpus-v1:';
const actorPrefix=(actor:string)=>storagePrefix+encodeURIComponent(actor)+':';
const workspacePrefix=(w:string,actor:string)=>actorPrefix(actor)+uuid(w)+':';
const storageKey=(w:string,p:string,actor:string)=>workspacePrefix(w,actor)+uuid(p);
export function readPending(storage:Storage,w:string,p:string,actor:string):Pending|null{const raw=storage.getItem(storageKey(w,p,actor));if(raw===null)return null;const o=obj(parseStrictResponse(raw),['previewId','previewHash','key']);return {previewId:uuid(o.previewId),previewHash:sha(o.previewHash),key:idem(o.key)}}
export function savePending(storage:Storage,w:string,p:string,actor:string,preview:Preview,requestKey:string):Pending{
 const old=readPending(storage,w,p,actor);if(old){if(old.previewId!==preview.previewId||old.previewHash!==preview.previewHash)throw invalid();return old}
 if(preview.receipt.workspaceId!==w||preview.projectId!==p)throw invalid();
 const v={previewId:uuid(preview.previewId),previewHash:sha(preview.previewHash),key:idem(requestKey)};storage.setItem(storageKey(w,p,actor),JSON.stringify(v));return v
}
export function clearPending(storage:Storage,w:string,p:string,actor:string,exactPending:Pending){const stored=readPending(storage,w,p,actor);if(!stored||!eq(stored,exactPending))throw invalid();storage.removeItem(storageKey(w,p,actor))}
function purge(storage:Storage,keep:(key:string)=>boolean){const keys:string[]=[];for(let i=0;i<storage.length;i++){const k=storage.key(i);if(k?.startsWith(storagePrefix)&&!keep(k))keys.push(k)}for(const k of keys)storage.removeItem(k)}
// These functions are used only on explicit scope selection/current membership
// change, never on a generic unmount (F5 and configuration rotation are safe).
export function keepActorPending(storage:Storage,actor:string){purge(storage,k=>k.startsWith(actorPrefix(actor)))}
export function keepWorkspacePending(storage:Storage,actor:string,w:string){purge(storage,k=>!!w&&k.startsWith(workspacePrefix(w,actor)))}
export function keepProjectPending(storage:Storage,actor:string,w:string,p:string){purge(storage,k=>!!p&&k===storageKey(w,p,actor))}
export function clearWorkspacePending(storage:Storage,actor:string,w:string){const prefix=workspacePrefix(w,actor);purge(storage,k=>!k.startsWith(prefix))}
export function clearScopePending(storage:Storage,actor:string,w:string,p:string){storage.removeItem(storageKey(w,p,actor))}
export function clearAllCorpusPending(storage:Storage){purge(storage,()=>false)}
