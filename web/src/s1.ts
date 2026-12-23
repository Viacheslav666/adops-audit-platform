import {fetchJson, postJson} from './api';
import {expectedVersion} from './model';
export type Workspace={id:string;name:string;role:string};
export type Config={siteUrl:string;market:string;language:string;device:'DESKTOP'|'MOBILE';timezone:string;maxPages:number;maxDepth:number};
export type Project={id:string;workspaceId:string;name:string;createdAt:string;configVersionId:string;configVersion:number;config:Config};
export type Plan={planId:string;planHash:string;versions:{configVersionId:string;catalogVersionId:string};expiresAt:string;selected:number;expectedScope:Omit<Config,'timezone'>;reuse:0;missingSources:string[];newJobs:number;estimatedMaxCost:0;currency:'USD';moneyUnit:'USD_MICROS';actionsNeedingApproval:[];executionMode:'PLAN_ONLY'};
export const runStatuses=['QUEUED','RUNNING','COMPLETED_PARTIAL','CANCELLED'] as const;
export type RunStatus=typeof runStatuses[number];
export type Run={runId:string;projectId:string;status:RunStatus;createdAt:string;configVersionId:string;catalogVersionId:string;selected:number;executionCounts:Record<string,number>;verdictCounts:Record<string,number>;executionMode:'PLAN_ONLY';informative:0;coverage:{numerator:0;denominator:number;value:0};quality:null};
export type RunRule={ruleId:string;status:string;verdict:null|'NO_DATA';reason:null|'AUDIT_EXECUTION_NOT_IMPLEMENTED'|'RUN_CANCELLED'};
type List<T>={items:T[];total:number};
export const initialConfig:Config={siteUrl:'',market:'RU',language:'ru',device:'DESKTOP',timezone:'Europe/Moscow',maxPages:100,maxDepth:3};
const uuidPattern=/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const hashPattern=/^[0-9a-f]{64}$/;
const ruleIdPattern=/^[MFSNAX]-[A-Z]?[0-9]+[a-z]?$/;
const error=()=>new Error('Ответ S1 не соответствует контракту');
function object(v:unknown):Record<string,unknown>{if(!v||typeof v!=='object'||Array.isArray(v))throw error();return v as Record<string,unknown>}
function str(v:unknown):string{if(typeof v!=='string')throw error();return v}
function uuid(v:unknown):string{const s=str(v);if(!uuidPattern.test(s))throw error();return s}
function number(v:unknown):number{if(typeof v!=='number'||!Number.isSafeInteger(v)||v<0)throw error();return v}
function date(v:unknown):string{const s=str(v);if(!Number.isFinite(Date.parse(s)))throw error();return s}
function list<T>(v:unknown,parse:(item:unknown)=>T,bounded=false):List<T>{const o=object(v);if(!Array.isArray(o.items))throw error();const items=o.items.map(parse);const total=number(o.total);if(total<items.length||!bounded&&total!==items.length)throw error();return {items,total}}
function stringArray(v:unknown):string[]{if(!Array.isArray(v))throw error();return v.map(str)}
function scope(v:unknown):Omit<Config,'timezone'>{const o=object(v);if(o.device!=='DESKTOP'&&o.device!=='MOBILE')throw error();return {siteUrl:str(o.siteUrl),market:str(o.market),language:str(o.language),device:o.device,maxPages:number(o.maxPages),maxDepth:number(o.maxDepth)}}
export function parseConfig(v:unknown):Config {return {...scope(v),timezone:str(object(v).timezone)}}
function workspace(v:unknown):Workspace{const o=object(v);return{id:uuid(o.id),name:str(o.name),role:str(o.role)}}
function project(v:unknown):Project{const o=object(v);return{id:uuid(o.id),workspaceId:uuid(o.workspaceId),name:str(o.name),createdAt:date(o.createdAt),configVersionId:uuid(o.configVersionId),configVersion:number(o.configVersion),config:parseConfig(o.config)}}
export function parseProject(v:unknown,workspaceId:string):Project{const p=project(v);if(p.workspaceId!==workspaceId)throw error();return p}
export function parsePlan(v:unknown,p:Project,ruleIds:string[]):Plan{
 const o=object(v),ver=object(o.versions);
 if(o.executionMode!=='PLAN_ONLY'||o.estimatedMaxCost!==0||o.currency!=='USD'||o.moneyUnit!=='USD_MICROS'||o.reuse!==0||!Array.isArray(o.actionsNeedingApproval)||o.actionsNeedingApproval.length||ver.configVersionId!==p.configVersionId||ver.catalogVersionId!==expectedVersion||number(o.selected)!==ruleIds.length||!ruleIds.length||number(o.newJobs)!==ruleIds.length||!hashPattern.test(str(o.planHash)))throw error();
 const expectedScope=scope(o.expectedScope),missingSources=stringArray(o.missingSources);
 if(!missingSources.includes('AUDIT_EXECUTION_NOT_IMPLEMENTED')||Object.entries(expectedScope).some(([k,val])=>p.config[k as keyof Config]!==val))throw error();
 return {planId:uuid(o.planId),planHash:str(o.planHash),versions:{configVersionId:p.configVersionId,catalogVersionId:expectedVersion},expiresAt:date(o.expiresAt),selected:ruleIds.length,expectedScope,reuse:0,missingSources,newJobs:number(o.newJobs),estimatedMaxCost:0,currency:'USD',moneyUnit:'USD_MICROS',actionsNeedingApproval:[],executionMode:'PLAN_ONLY'};
}
function countMap(v:unknown):Record<string,number>{return Object.fromEntries(Object.entries(object(v)).map(([k,val])=>[k,number(val)]))}
export function parseRun(v:unknown,projectId:string):Run{
 const o=object(v),coverage=object(o.coverage);
 const selected=number(o.selected),executionCounts=countMap(o.executionCounts),verdictCounts=countMap(o.verdictCounts);
 const validExecution=['QUEUED','RUNNING','COMPLETED','ERROR','SKIPPED','CANCELLED'];
 const terminal=o.status==='COMPLETED_PARTIAL'||o.status==='CANCELLED';
 if(selected===0||Object.keys(executionCounts).some(k=>!validExecution.includes(k))||Object.values(executionCounts).reduce((a,b)=>a+b,0)!==selected||Object.values(verdictCounts).reduce((a,b)=>a+b,0)>selected||terminal&&((executionCounts.QUEUED??0)+(executionCounts.RUNNING??0)!==0||(verdictCounts.NO_DATA??0)!==selected))throw error();
 if(o.projectId!==projectId||o.executionMode!=='PLAN_ONLY'||!runStatuses.includes(o.status as RunStatus)||o.catalogVersionId!==expectedVersion||o.informative!==0||o.quality!==null||coverage.numerator!==0||coverage.denominator!==selected||coverage.value!==0||Object.entries(verdictCounts).some(([key,val])=>key!=='NO_DATA'&&val>0))throw error();
 return {runId:uuid(o.runId),projectId,status:o.status as RunStatus,createdAt:date(o.createdAt),configVersionId:uuid(o.configVersionId),catalogVersionId:expectedVersion,selected,executionCounts,verdictCounts,executionMode:'PLAN_ONLY',informative:0,coverage:{numerator:0,denominator:selected,value:0},quality:null};
}
function runRule(v:unknown):RunRule{const o=object(v),ruleId=str(o.ruleId);if(!ruleIdPattern.test(ruleId)||!['QUEUED','RUNNING','COMPLETED','ERROR','SKIPPED','CANCELLED'].includes(str(o.status))||o.verdict!==null&&o.verdict!=='NO_DATA'||o.reason!==null&&o.reason!=='AUDIT_EXECUTION_NOT_IMPLEMENTED'&&o.reason!=='RUN_CANCELLED')throw error();return {ruleId,status:str(o.status),verdict:o.verdict,reason:o.reason}}
const path='/api/v1';
const projectPath=(id:string)=>path+'/projects/'+uuid(id);
export async function listWorkspaces(signal:AbortSignal){return list(await fetchJson(path+'/workspaces',signal),workspace).items}
export async function listProjects(w:string,signal:AbortSignal){return list(await fetchJson(path+'/projects',signal,w),p=>parseProject(p,w),true)}
export async function getProject(w:string,id:string,signal:AbortSignal){const p=parseProject(await fetchJson(projectPath(id),signal,w),w);if(p.id!==id)throw error();return p}
export async function createProject(w:string,name:string,config:Config,signal:AbortSignal){return parseProject(await postJson(path+'/projects',{name,config},signal,undefined,w),w)}
export async function nextConfig(w:string,id:string,expectedVersionId:string,config:Config,signal:AbortSignal){const p=parseProject(await postJson(projectPath(id)+'/config-versions',{expectedVersionId,config},signal,undefined,w),w);if(p.id!==id)throw error();return p}
export async function planRun(w:string,p:Project,ruleIds:string[],signal:AbortSignal){return parsePlan(await postJson(projectPath(p.id)+'/run-plans',{configVersionId:p.configVersionId,ruleIds},signal,undefined,w),p,ruleIds)}
export async function startRun(w:string,id:string,pending:PendingLaunch,signal:AbortSignal){return parseRun(await postJson(projectPath(id)+'/runs',{planId:pending.planId,planHash:pending.planHash},signal,pending.key,w),id)}
export async function listRuns(w:string,id:string,signal:AbortSignal){return list(await fetchJson(projectPath(id)+'/runs',signal,w),v=>parseRun(v,id),true)}
export async function getRun(w:string,id:string,runId:string,signal:AbortSignal){const r=parseRun(await fetchJson(projectPath(id)+'/runs/'+uuid(runId),signal,w),id);if(r.runId!==runId)throw error();return r}
export async function cancelRun(w:string,id:string,runId:string,signal:AbortSignal){const r=parseRun(await postJson(path+'/runs/'+uuid(runId)+'/cancel',{},signal,undefined,w),id);if(r.runId!==runId)throw error();return r}
export async function getRunRules(w:string,id:string,runId:string,signal:AbortSignal){const items=list(await fetchJson(projectPath(id)+'/runs/'+uuid(runId)+'/rules',signal,w),runRule).items;if(new Set(items.map(r=>r.ruleId)).size!==items.length)throw error();return items}
export type PendingLaunch={planId:string;planHash:string;key:string};
export function pendingStorageKey(w:string,id:string,actor:string){return 'adops:s1:pending:'+encodeURIComponent(actor)+':'+uuid(w)+':'+uuid(id)}
export function readPending(storage:Storage,w:string,id:string,actor:string):PendingLaunch|null{
 const raw=storage.getItem(pendingStorageKey(w,id,actor));if(raw===null)return null;
 const o=object(JSON.parse(raw));const key=str(o.key);
 if(!/^[A-Za-z0-9._:-]{16,128}$/.test(key)||!hashPattern.test(str(o.planHash)))throw error();
 return {planId:uuid(o.planId),planHash:str(o.planHash),key};
}
export function savePending(storage:Storage,w:string,id:string,plan:Plan,key:string,actor:string):PendingLaunch{
 const existing=readPending(storage,w,id,actor);
 if(existing){if(existing.planId!==plan.planId||existing.planHash!==plan.planHash)throw Error('Есть непроверенная попытка запуска');return existing}
 const pending={planId:plan.planId,planHash:plan.planHash,key};storage.setItem(pendingStorageKey(w,id,actor),JSON.stringify(pending));return pending;
}
export function clearPending(storage:Storage,w:string,id:string,actor:string){storage.removeItem(pendingStorageKey(w,id,actor))}
export function isConsistentRunSnapshot(run:Run,rules:RunRule[]):boolean{
 if(rules.length!==run.selected||new Set(rules.map(r=>r.ruleId)).size!==rules.length)return false;
 const execution:Record<string,number>={},verdicts:Record<string,number>={};
 for(const rule of rules){execution[rule.status]=(execution[rule.status]??0)+1;if(rule.verdict!==null)verdicts[rule.verdict]=(verdicts[rule.verdict]??0)+1;}
 function equalCounts(a:Record<string,number>,b:Record<string,number>){return [...new Set([...Object.keys(a),...Object.keys(b)])].every(k=>(a[k]??0)===(b[k]??0))}
 return equalCounts(execution,run.executionCounts)&&equalCounts(verdicts,run.verdictCounts);
}
export async function loadRunSnapshot(w:string,id:string,runId:string,signal:AbortSignal){
 for(let attempt=0;attempt<3;attempt++){
  const run=await getRun(w,id,runId,signal);
  const rules=await getRunRules(w,id,runId,signal);
  if(isConsistentRunSnapshot(run,rules))return {run,rules};
  if(run.status==='COMPLETED_PARTIAL'||run.status==='CANCELLED')break;
 }
 throw Error('Состояние очереди изменилось; обновите данные');
}
