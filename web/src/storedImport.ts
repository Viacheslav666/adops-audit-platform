import {fetchJson,postJson} from './api';
import {expectedVersion} from './model';
export const supportedStoredRules=['M-05','M-06','M-33','M-34','M-35','M-41','M-77','A-16','N-47','M-V2'] as const;
export const storedSources=['CRAWLSEO','CANONRY','OPENSEO','ELMO'] as const;
export type StoredSource=typeof storedSources[number];
const versions:Record<StoredSource,[string,string]>={CRAWLSEO:['v0.4.0','crawlseo-issues-v1'],CANONRY:['v7.200.0','canonry-readiness-v1'],OPENSEO:['v0.1.37','openseo-stored-audit-v1'],ELMO:['v0.8.2','elmo-run-v2-relative-sha']};
export type SourceSelection={source:StoredSource;importId:string};
export type SourceSnapshot=SourceSelection&{configVersionId:string;sourceVersion:string;normalizerRevision:string;bindingRevision:string;normalizedSha256:string;importedAt:string;observationAt:string|null;ageBasis:'CRAWL_FINISHED'|'AUDIT_COMPLETED'|'CANONRY_SCORE'|'CANONRY_ISSUE_EVIDENCE'|'ELMO_RUN'|'UNKNOWN';freshness:'FRESH'|'STALE'|'UNKNOWN'};
export type PlanRequest={configVersionId:string;catalogVersionId:string;ruleIds:string[];sourceImports:SourceSelection[];maxAgeDays:number;importantUrlSha256:string[]};
export type StoredPlan={planId:string;planHash:string;projectId:string;configVersionId:string;catalogVersionId:string;createdAt:string;expiresAt:string;mode:'STORED_IMPORT_ONLY';ruleIds:string[];sources:SourceSnapshot[];maxAgeDays:number;importantUrlSha256:string[];supportedRuleIds:string[];unsupportedRuleIds:string[]};
export type StoredRun={runId:string;projectId:string;planId:string;mode:'STORED_IMPORT_ONLY';status:'COMPLETED_PARTIAL';configVersionId:string;catalogVersionId:string;createdAt:string;finishedAt:string;selected:number;executionCounts:Record<string,number>;verdictCounts:Record<string,number>;coverage:{numerator:0;denominator:number;value:0};informative:0;quality:null};
export type StoredRule={ruleId:string;status:'COMPLETED'|'SKIPPED';verdict:'FAIL'|'PARTIAL'|'NO_DATA';complete:false;reasonCodes:string[];missingSources:string[];evidenceIds:string[];matchedEvidenceCount:number;omittedEvidenceCount:number};
export type StoredEvidence={evidenceId:string;source:StoredSource;importId:string;normalizedSha256:string;kind:'PAGE'|'ISSUE'|'SUMMARY'|'CRAWL'|'OBSERVATION';ordinal:number|null};
export type PendingStored={plan:StoredPlan;key:string};
const invalid=()=>new Error('Ответ локальной оркестрации не соответствует контракту');
const UUID=/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
export const validId=(s:string)=>UUID.test(s);
function object(v:unknown):Record<string,unknown>{if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();return v as Record<string,unknown>}
function keys(o:Record<string,unknown>,expected:string[]){if(Object.keys(o).length!==expected.length||expected.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid()}
function str(v:unknown){if(typeof v!=='string'||!v.trim())throw invalid();return v}
function uuid(v:unknown){const s=str(v);if(!UUID.test(s)||s!==s.toLowerCase())throw invalid();return s}
function sha(v:unknown){const s=str(v);if(!/^[a-f0-9]{64}$/.test(s))throw invalid();return s}
function date(v:unknown){const s=str(v);if(!/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{1,9})?Z$/.test(s)||!Number.isFinite(Date.parse(s)))throw invalid();return s}
function int(v:unknown,max=2147483647){if(typeof v!=='number'||!Number.isSafeInteger(v)||v<0||v>max)throw invalid();return v}
function arr<T>(v:unknown,parse:(x:unknown)=>T):T[]{if(!Array.isArray(v))throw invalid();return v.map(parse)}
function uniq(values:string[]){if(new Set(values).size!==values.length)throw invalid();return values}
function one<T extends string>(v:unknown,values:readonly T[]):T{const s=str(v);if(!values.includes(s as T))throw invalid();return s as T}
function code(v:unknown){const s=str(v);if(!/^[A-Z0-9_]{1,128}$/.test(s))throw invalid();return s}
const same=(a:string[],b:string[])=>{const x=[...a].sort(),y=[...b].sort();return x.length===y.length&&x.every((v,i)=>v===y[i])};
const supported=(r:string)=>supportedStoredRules.includes(r as typeof supportedStoredRules[number]);
function sourceSelection(v:unknown):SourceSelection{const o=object(v);keys(o,['source','importId']);return {source:one(o.source,storedSources),importId:uuid(o.importId)}}
export function parseImportantHashes(text:string):string[]{const values=text.trim()?text.trim().split(/\s+/):[];if(values.length>100)throw invalid();return uniq(values.map(sha))}
export function planRequest(configVersionId:string,ruleIds:string[],sourceImports:SourceSelection[],maxAgeDays:number,importantUrlSha256:string[],known:string[]):PlanRequest{
 const ids=uniq(ruleIds.map(v=>one(v,known))),sources=sourceImports.map(sourceSelection);uniq(sources.map(v=>v.source));
 if(ids.length<1||ids.length>184||sources.length<1||sources.length>4||!Number.isInteger(maxAgeDays)||maxAgeDays<1||maxAgeDays>90||importantUrlSha256.length>100)throw invalid();
 return {configVersionId:uuid(configVersionId),catalogVersionId:expectedVersion,ruleIds:ids,sourceImports:sources,maxAgeDays,importantUrlSha256:uniq(importantUrlSha256.map(sha))}
}
function snapshotSource(v:unknown,config:string,created:string,maxAge:number):SourceSnapshot{const o=object(v);keys(o,['source','importId','configVersionId','sourceVersion','normalizerRevision','bindingRevision','normalizedSha256','importedAt','observationAt','ageBasis','freshness']);const source=one(o.source,storedSources),sourceVersion=str(o.sourceVersion),normalizerRevision=str(o.normalizerRevision),importedAt=date(o.importedAt),observationAt=o.observationAt===null?null:date(o.observationAt),ageBasis=one(o.ageBasis,['CRAWL_FINISHED','AUDIT_COMPLETED','CANONRY_SCORE','CANONRY_ISSUE_EVIDENCE','ELMO_RUN','UNKNOWN']),freshness=one(o.freshness,['FRESH','STALE','UNKNOWN']),allowed:Record<StoredSource,string[]>={CRAWLSEO:['CRAWL_FINISHED'],CANONRY:['CANONRY_SCORE','CANONRY_ISSUE_EVIDENCE'],OPENSEO:['AUDIT_COMPLETED'],ELMO:['ELMO_RUN']};
 if(o.configVersionId!==config||sourceVersion!==versions[source][0]||normalizerRevision!==versions[source][1]||Date.parse(importedAt)>Date.parse(created)||observationAt===null&&(ageBasis!=='UNKNOWN'||freshness!=='UNKNOWN')||observationAt!==null&&(!allowed[source].includes(ageBasis)||freshness==='UNKNOWN'||Date.parse(observationAt)>Date.parse(importedAt)))throw invalid();
 if(observationAt!==null){const delta=Date.parse(created)-Date.parse(observationAt)-maxAge*86400000;if(delta>1&&freshness!=='STALE'||delta< -1&&freshness!=='FRESH')throw invalid()}
 return {source,importId:uuid(o.importId),configVersionId:config,sourceVersion,normalizerRevision,bindingRevision:sha(o.bindingRevision),normalizedSha256:sha(o.normalizedSha256),importedAt,observationAt,ageBasis,freshness}
}
export function parsePlan(v:unknown,projectId:string,known:string[],expected?:PlanRequest):StoredPlan{
 const o=object(v);keys(o,['planId','planHash','projectId','configVersionId','catalogVersionId','createdAt','expiresAt','mode','ruleIds','sources','maxAgeDays','importantUrlSha256','supportedRuleIds','unsupportedRuleIds']);
 const configVersionId=uuid(o.configVersionId),createdAt=date(o.createdAt),expiresAt=date(o.expiresAt),maxAgeDays=int(o.maxAgeDays,90),ruleIds=uniq(arr(o.ruleIds,v=>one(v,known))),sources=arr(o.sources,v=>snapshotSource(v,configVersionId,createdAt,maxAgeDays)),importantUrlSha256=uniq(arr(o.importantUrlSha256,sha)),supportedRuleIds=uniq(arr(o.supportedRuleIds,v=>one(v,known))),unsupportedRuleIds=uniq(arr(o.unsupportedRuleIds,v=>one(v,known)));
 uniq(sources.map(v=>v.source));
 if(o.projectId!==projectId||o.catalogVersionId!==expectedVersion||o.mode!=='STORED_IMPORT_ONLY'||maxAgeDays<1||Date.parse(expiresAt)-Date.parse(createdAt)!==900000||ruleIds.length<1||ruleIds.length>184||sources.length<1||sources.length>4||importantUrlSha256.length>100||!same(supportedRuleIds,ruleIds.filter(supported))||!same(unsupportedRuleIds,ruleIds.filter(r=>!supported(r))))throw invalid();
 if(expected&&(configVersionId!==expected.configVersionId||o.catalogVersionId!==expected.catalogVersionId||maxAgeDays!==expected.maxAgeDays||!same(ruleIds,expected.ruleIds)||!same(importantUrlSha256,expected.importantUrlSha256)||!same(sources.map(s=>s.source+':'+s.importId),expected.sourceImports.map(s=>s.source+':'+s.importId))))throw invalid();
 return {planId:uuid(o.planId),planHash:sha(o.planHash),projectId,configVersionId,catalogVersionId:expectedVersion,createdAt,expiresAt,mode:'STORED_IMPORT_ONLY',ruleIds,sources,maxAgeDays,importantUrlSha256,supportedRuleIds,unsupportedRuleIds}
}
function counts(v:unknown,allowed:string[],nonzero:string[]){const o=object(v),result:Record<string,number>={};for(const [k,n] of Object.entries(o)){if(!allowed.includes(k))throw invalid();result[k]=int(n,184);if(result[k]!==0&&!nonzero.includes(k))throw invalid()}return result}
const sum=(v:Record<string,number>)=>Object.values(v).reduce((a,b)=>a+b,0);
export function parseRun(v:unknown,projectId:string,plan?:StoredPlan):StoredRun{
 const o=object(v);keys(o,['runId','projectId','planId','mode','status','configVersionId','catalogVersionId','createdAt','finishedAt','selected','executionCounts','verdictCounts','coverage','informative','quality']);
 const planId=uuid(o.planId),configVersionId=uuid(o.configVersionId),createdAt=date(o.createdAt),finishedAt=date(o.finishedAt),selected=int(o.selected,184),executionCounts=counts(o.executionCounts,['QUEUED','RUNNING','COMPLETED','ERROR','SKIPPED','CANCELLED'],['COMPLETED','SKIPPED']),verdictCounts=counts(o.verdictCounts,['PASS','FAIL','PARTIAL','NO_DATA','NOT_APPLICABLE','MANUAL_REVIEW'],['FAIL','PARTIAL','NO_DATA']),coverage=object(o.coverage);
 keys(coverage,['numerator','denominator','value']);if(o.projectId!==projectId||o.mode!=='STORED_IMPORT_ONLY'||o.status!=='COMPLETED_PARTIAL'||o.catalogVersionId!==expectedVersion||Date.parse(finishedAt)<Date.parse(createdAt)||selected<1||sum(executionCounts)!==selected||sum(verdictCounts)!==selected||coverage.numerator!==0||coverage.denominator!==selected||coverage.value!==0||o.informative!==0||o.quality!==null)throw invalid();
 if(plan&&(planId!==plan.planId||configVersionId!==plan.configVersionId||selected!==plan.ruleIds.length||Date.parse(createdAt)<Date.parse(plan.createdAt)||Date.parse(createdAt)>Date.parse(plan.expiresAt)||(executionCounts.SKIPPED??0)!==plan.unsupportedRuleIds.length||(verdictCounts.NO_DATA??0)<plan.unsupportedRuleIds.length))throw invalid();
 return {runId:uuid(o.runId),projectId,planId,mode:'STORED_IMPORT_ONLY',status:'COMPLETED_PARTIAL',configVersionId,catalogVersionId:expectedVersion,createdAt,finishedAt,selected,executionCounts,verdictCounts,coverage:{numerator:0,denominator:selected,value:0},informative:0,quality:null}
}
const failReasons:Record<string,string[]>={'M-05':['REDIRECT_CHAIN_OR_LOOP'],'M-06':['IMPORTANT_URL_HTTP_ERROR'],'M-33':['MISSING_H1_ON_LOADED_PAGE'],'M-77':['CANONRY_CRAWL_INCOMPLETE'],'A-16':['SOURCE_STALE','SOURCE_COVERAGE_LIMIT']};
export function parseRule(v:unknown,known:string[]):StoredRule{
 const o=object(v);keys(o,['ruleId','status','verdict','complete','reasonCodes','missingSources','evidenceIds','matchedEvidenceCount','omittedEvidenceCount']);const ruleId=one(o.ruleId,known),status=one(o.status,['COMPLETED','SKIPPED']),verdict=one(o.verdict,['FAIL','PARTIAL','NO_DATA']),reasonCodes=uniq(arr(o.reasonCodes,code)),missingSources=uniq(arr(o.missingSources,code)),evidenceIds=uniq(arr(o.evidenceIds,uuid)),matchedEvidenceCount=int(o.matchedEvidenceCount,2500),omittedEvidenceCount=int(o.omittedEvidenceCount,2500);
 if(o.complete!==false||reasonCodes.length<1||evidenceIds.length>100||matchedEvidenceCount!==evidenceIds.length+omittedEvidenceCount||verdict==='NO_DATA'&&matchedEvidenceCount!==0||verdict!=='NO_DATA'&&evidenceIds.length===0||supported(ruleId)&&status!=='COMPLETED'||!supported(ruleId)&&(status!=='SKIPPED'||verdict!=='NO_DATA'||!reasonCodes.includes('RULE_UNSUPPORTED')||missingSources.length!==0)||verdict==='FAIL'&&!reasonCodes.some(r=>failReasons[ruleId]?.includes(r)))throw invalid();
 return {ruleId,status,verdict,complete:false,reasonCodes,missingSources,evidenceIds,matchedEvidenceCount,omittedEvidenceCount}
}
export function parseEvidence(v:unknown):StoredEvidence{const o=object(v);keys(o,['evidenceId','source','importId','normalizedSha256','kind','ordinal']);const source=one(o.source,storedSources),kind=one(o.kind,['PAGE','ISSUE','SUMMARY','CRAWL','OBSERVATION']),ordinal=o.ordinal===null?null:int(o.ordinal,500);if((kind==='PAGE'||kind==='ISSUE')&&(ordinal===null||ordinal<1)||(kind==='CRAWL'||kind==='OBSERVATION')&&ordinal!==null||kind==='OBSERVATION'&&source!=='ELMO'||kind==='PAGE'&&source!=='CANONRY'&&source!=='OPENSEO'||kind==='ISSUE'&&source==='ELMO'||kind==='CRAWL'&&source==='ELMO'||kind==='SUMMARY'&&(ordinal===0||ordinal!==null&&source!=='OPENSEO'))throw invalid();return {evidenceId:uuid(o.evidenceId),source,importId:uuid(o.importId),normalizedSha256:sha(o.normalizedSha256),kind,ordinal}}
export type StoredSnapshot={run:StoredRun;plan:StoredPlan;rules:StoredRule[];evidence:StoredEvidence[]};
export function validateSnapshot(run:StoredRun,plan:StoredPlan,rules:StoredRule[],evidence:StoredEvidence[]):StoredSnapshot{
 if(run.planId!==plan.planId||run.projectId!==plan.projectId||run.configVersionId!==plan.configVersionId||run.selected!==plan.ruleIds.length||!same(rules.map(r=>r.ruleId),plan.ruleIds)||new Set(rules.map(r=>r.ruleId)).size!==rules.length||evidence.length>1000)throw invalid();
 uniq(evidence.map(e=>e.evidenceId));uniq(evidence.map(e=>[e.source,e.importId,e.kind,e.ordinal??''].join(':')));
 const eMap=new Map(evidence.map(e=>[e.evidenceId,e])),owners=new Set<string>(),ex:Record<string,number>={},ver:Record<string,number>={};
 for(const e of evidence){const source=plan.sources.find(s=>s.source===e.source&&s.importId===e.importId);if(!source||source.normalizedSha256!==e.normalizedSha256)throw invalid()}
 for(const rule of rules){ex[rule.status]=(ex[rule.status]??0)+1;ver[rule.verdict]=(ver[rule.verdict]??0)+1;
  for(const id of rule.evidenceIds){const e=eMap.get(id);if(!e)throw invalid();owners.add(id);if(rule.verdict==='FAIL'&&rule.ruleId!=='A-16'&&plan.sources.find(s=>s.source===e.source)?.freshness!=='FRESH')throw invalid()}
  if(rule.verdict==='FAIL'){
   const refs=rule.evidenceIds.map(id=>eMap.get(id)!);
   const meta=(e:StoredEvidence)=>e.kind==='CRAWL'||e.kind==='SUMMARY'&&e.ordinal===null;
   if(rule.ruleId==='M-05'&&refs.some(e=>e.source!=='OPENSEO'||e.kind!=='ISSUE')||rule.ruleId==='M-06'&&(!plan.importantUrlSha256.length||refs.some(e=>!['OPENSEO','CANONRY'].includes(e.source)||e.kind!=='PAGE'))||rule.ruleId==='M-33'&&(refs.some(e=>e.source!=='OPENSEO'||!['PAGE','ISSUE'].includes(e.kind))||!refs.some(e=>e.kind==='PAGE')||!refs.some(e=>e.kind==='ISSUE'))||rule.ruleId==='M-77'&&refs.some(e=>e.source!=='CANONRY'||!meta(e))||rule.ruleId==='A-16'&&(refs.some(e=>e.source==='ELMO'||!meta(e))||rule.reasonCodes.includes('SOURCE_STALE')&&!refs.some(e=>plan.sources.find(s=>s.source===e.source)?.freshness==='STALE')))throw invalid();
  }
 }
 const equal=(a:Record<string,number>,b:Record<string,number>)=>[...new Set([...Object.keys(a),...Object.keys(b)])].every(k=>(a[k]??0)===(b[k]??0));
 if(owners.size!==evidence.length||!equal(ex,run.executionCounts)||!equal(ver,run.verdictCounts))throw invalid();return {run,plan,rules,evidence}
}
const path=(p:string)=>'/api/v1/projects/'+uuid(p);
type List<T>={items:T[];total:number};
function list<T>(v:unknown,parse:(x:unknown)=>T,max:number,cap:number,exact:boolean):List<T>{const o=object(v);keys(o,['items','total']);const items=arr(o.items,parse),total=int(o.total,cap);if(items.length>max||total<items.length||exact&&total!==items.length)throw invalid();return {items,total}}
export async function createPlan(w:string,p:string,known:string[],request:PlanRequest,signal:AbortSignal){return parsePlan(await postJson(path(p)+'/stored-import-plans',request,signal,undefined,w),p,known,request)}
export async function getPlan(w:string,p:string,planId:string,known:string[],signal:AbortSignal){const r=parsePlan(await fetchJson(path(p)+'/stored-import-plans/'+uuid(planId),signal,w),p,known);if(r.planId!==planId)throw invalid();return r}
export async function startStored(w:string,p:string,pending:PendingStored,signal:AbortSignal){return parseRun(await postJson(path(p)+'/stored-import-runs',{planId:pending.plan.planId,planHash:pending.plan.planHash},signal,pending.key,w),p,pending.plan)}
export async function listStored(w:string,p:string,signal:AbortSignal){const v=list(await fetchJson(path(p)+'/stored-import-runs',signal,w),r=>parseRun(r,p),100,1000,false);uniq(v.items.map(r=>r.runId));return v}
export async function loadStored(w:string,p:string,id:string,known:string[],signal:AbortSignal){const base=path(p)+'/stored-import-runs/'+uuid(id),run=parseRun(await fetchJson(base,signal,w),p);if(run.runId!==id)throw invalid();const [plan,rules,evidence]=await Promise.all([getPlan(w,p,run.planId,known,signal),fetchJson(base+'/rules',signal,w).then(v=>list(v,x=>parseRule(x,known),184,184,true).items),fetchJson(base+'/evidence',signal,w).then(v=>list(v,parseEvidence,1000,1000,true).items)]);parseRun(run,p,plan);return validateSnapshot(run,plan,rules,evidence)}
const key=(w:string,p:string,actor:string)=>'adops:s6a:stored:'+encodeURIComponent(actor)+':'+uuid(w)+':'+uuid(p);
const idem=(v:unknown)=>{const s=str(v);if(!/^[A-Za-z0-9._:-]{16,128}$/.test(s))throw invalid();return s};
export function readPending(storage:Storage,w:string,p:string,actor:string,known:string[]):PendingStored|null{const raw=storage.getItem(key(w,p,actor));if(!raw)return null;const o=object(JSON.parse(raw));keys(o,['plan','key']);return {plan:parsePlan(o.plan,p,known),key:idem(o.key)}}
export function savePending(storage:Storage,w:string,p:string,actor:string,known:string[],plan:StoredPlan,requestKey:string):PendingStored{const old=readPending(storage,w,p,actor,known);if(old){if(old.plan.planId!==plan.planId||old.plan.planHash!==plan.planHash)throw invalid();return old}const value={plan:parsePlan(plan,p,known),key:idem(requestKey)};storage.setItem(key(w,p,actor),JSON.stringify(value));return value}
export function clearPending(storage:Storage,w:string,p:string,actor:string){storage.removeItem(key(w,p,actor))}
/** These exact transactional rejections are emitted only after the backend checked the same-key replay. */
export function definiteNoStoredRun(status:number,code:string|undefined){return status===409&&['STORED_PLAN_STALE','STORED_PLAN_MISMATCH','STORED_PLAN_ALREADY_USED'].includes(code??'')}

