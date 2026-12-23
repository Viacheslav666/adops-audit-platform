import {expectedVersion,expectedRuleCount,type Rule} from './model';
import {consistentLiveEvidence,consistentLiveRun,loadLiveRun,parseLiveEvidence,parseLiveRule,parseLiveRun,type LiveRun,type LiveRule,type LiveEvidence} from './livePilot';
import {getImport,parseImport,type ImportRun,type Issue} from './crawlseo';

import {getImport as getCanonryImport,parseImport as parseCanonryImport,type ImportRun as CanonryImport,type Issue as CanonryIssue} from './canonry';

export type DashboardLive={run:LiveRun;rules:LiveRule[];evidence:LiveEvidence[]};
export type Comparison='SAME_CONFIG'|'DIFFERENT_CONFIG'|'SINGLE_SOURCE'|'EMPTY';
export type DashboardSnapshotV1={schemaVersion:'adops-dashboard-v1';projectId:string;assembledAt:string;live:DashboardLive|null;crawlseo:{import:ImportRun}|null;catalogVersion:string;comparison:Comparison};
export type DashboardSnapshotV2=Omit<DashboardSnapshotV1,'schemaVersion'>&{schemaVersion:'adops-dashboard-v2';canonry:{import:CanonryImport}};
export type DashboardSnapshot=DashboardSnapshotV1|DashboardSnapshotV2;
export const selectedCanonry=(snapshot:DashboardSnapshot)=>snapshot.schemaVersion==='adops-dashboard-v2'?snapshot.canonry.import:null;
export type Finding=
 {id:string;source:'LIVE_HTTP_ONLY';ruleId:string;title:string;level:string;status:string;complete:boolean|null;reasonCodes:string[];missingSources:string[];evidenceIds:string[]}|
 {id:string;source:'CRAWLSEO';issue:Issue;title:string;level:string;status:string;ordinal:number}|
 {id:string;source:'CANONRY';issue:CanonryIssue;title:string;level:string;status:string};
export const terminalLive=(status:string)=>['COMPLETED','COMPLETED_PARTIAL','CANCELLED'].includes(status);
const bad=()=>new Error('Сохранённые источники не соответствуют контракту сводного аудита');
const UUID=/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
function validId(id:string){if(!UUID.test(id))throw bad();return id}
function timestamp(v:string){if(!Number.isFinite(Date.parse(v)))throw bad();return v}
function freeze<T>(value:T):T{if(value&&typeof value==='object'){for(const v of Object.values(value as Record<string,unknown>))freeze(v);Object.freeze(value)}return value}
export function assembleDashboard(projectId:string,rules:readonly Rule[],live:DashboardLive|null,crawlseo:ImportRun|null,assembledAt:string,canonry:CanonryImport|null=null):DashboardSnapshot{
 validId(projectId);timestamp(assembledAt);
 const known=rules.map(r=>r.id);if(known.length!==expectedRuleCount||new Set(known).size!==known.length)throw bad();
 let validatedLive:DashboardLive|null=null;
 if(live){
  const run=parseLiveRun(live.run,projectId,known);if(!terminalLive(run.status)||!Array.isArray(live.rules)||!Array.isArray(live.evidence))throw bad();
  const resultRows=live.rules.map(r=>parseLiveRule(r,run.quotaRevision)),evidence=live.evidence.map(e=>parseLiveEvidence(e,run.quotaRevision));
  if(!consistentLiveRun(run,resultRows)||!consistentLiveEvidence(resultRows,evidence,run.quotaRevision))throw bad();
  validatedLive={run,rules:resultRows,evidence}
 }
 const validatedImport=crawlseo?parseImport(crawlseo,projectId):null;
 if(validatedImport&&(validatedImport.status!=='COMPLETED'||!validatedImport.result))throw bad();
 const validatedCanonry=canonry?parseCanonryImport(canonry,projectId):null;
 if(validatedCanonry&&(validatedCanonry.status!=='COMPLETED'||!validatedCanonry.result))throw bad();
 const configIds=[validatedLive?.run.configVersionId,validatedImport?.configVersionId,validatedCanonry?.configVersionId].filter((v):v is string=>v!==undefined);
 const comparison:Comparison=configIds.length===0?'EMPTY':configIds.length===1?'SINGLE_SOURCE':new Set(configIds).size===1?'SAME_CONFIG':'DIFFERENT_CONFIG';
 // Snapshot contains only strict parsed public DTOs. Copy/freeze once; UI filters never
 // mutate source data or synthesize new observations. Nothing is written to the server.
 const v1:DashboardSnapshotV1={schemaVersion:'adops-dashboard-v1',projectId,assembledAt,live:validatedLive,crawlseo:validatedImport?{import:validatedImport}:null,catalogVersion:expectedVersion,comparison};
 return validatedCanonry?freeze<DashboardSnapshotV2>({...v1,schemaVersion:'adops-dashboard-v2',canonry:{import:validatedCanonry}}):freeze(v1)
}
export async function loadDashboard(w:string,p:string,rules:Rule[],liveRunId:string|null,crawlseoImportId:string|null,signal:AbortSignal,canonryImportId:string|null=null){
 if(liveRunId)validId(liveRunId);if(crawlseoImportId)validId(crawlseoImportId);if(canonryImportId)validId(canonryImportId);
 const [live,provider,canonry]=await Promise.all([liveRunId?loadLiveRun(w,p,liveRunId,rules.map(r=>r.id),signal):Promise.resolve(null),crawlseoImportId?getImport(w,p,crawlseoImportId,signal):Promise.resolve(null),canonryImportId?getCanonryImport(w,p,canonryImportId,signal):Promise.resolve(null)]);
 if(live&&(!terminalLive(live.run.status)||live.run.runId!==liveRunId||live.evidence===null)||provider&&(provider.importId!==crawlseoImportId||provider.status!=='COMPLETED'||provider.result===null)||canonry&&(canonry.importId!==canonryImportId||canonry.status!=='COMPLETED'||canonry.result===null))throw bad();
 return assembleDashboard(p,rules,live?{run:live.run,rules:live.rules,evidence:live.evidence!}:null,provider,new Date().toISOString(),canonry)
}
export function findings(snapshot:DashboardSnapshot,catalog:readonly Rule[]):Finding[]{
 const names=new Map(catalog.map(r=>[r.id,r]));
 const live:Finding[]=snapshot.live?snapshot.live.rules.map(r=>{const rule=names.get(r.ruleId);if(!rule||r.verdict===null)throw bad();return {id:'live:'+snapshot.live!.run.runId+':'+r.ruleId,source:'LIVE_HTTP_ONLY',ruleId:r.ruleId,title:rule.title,level:rule.level,status:r.verdict,complete:r.complete,reasonCodes:[...r.reasonCodes],missingSources:[...r.missingSources],evidenceIds:[...r.evidenceIds]}}):[];
 const provider:Finding[]=snapshot.crawlseo?.import.result?.issues.map((issue,index)=>({id:'crawlseo:'+snapshot.crawlseo!.import.importId+':'+(index+1),ordinal:index+1,source:'CRAWLSEO',issue,title:issue.type,level:issue.severity,status:issue.severity}))??[];
 const canonry=selectedCanonry(snapshot);
 const other:Finding[]=canonry?.result?.issues.map(issue=>({id:'canonry:'+canonry.importId+':'+issue.idSha256,source:'CANONRY',issue,title:issue.code,level:issue.severity??'UNCLASSIFIED',status:issue.disposition}))??[];
 return [...live,...provider,...other]
}
export function liveMetrics(live:DashboardLive){
 const run=live.run,verdicts=run.verdictCounts;
 return {selected:run.selected,catalogTotal:expectedRuleCount,informative:run.informative,coverageNumerator:run.coverage.numerator,coverageDenominator:run.coverage.denominator,coverage:run.coverage.value,completePass:live.rules.filter(r=>r.verdict==='PASS'&&r.complete).length,quality:run.quality,fail:verdicts.FAIL??0,incompleteFail:live.rules.filter(r=>r.verdict==='FAIL'&&r.complete===false).length,noData:verdicts.NO_DATA??0,partial:verdicts.PARTIAL??0,notApplicable:verdicts.NOT_APPLICABLE??0}
}
export function observations(live:DashboardLive):{first:string;last:string}|null{
 const dates=live.evidence.map(e=>e.observedAt).sort((a,b)=>Date.parse(a)-Date.parse(b));
 return dates.length?{first:dates[0]!,last:dates[dates.length-1]!}:null
}
export function ageMs(assembledAt:string,observedAt:string){return Date.parse(timestamp(assembledAt))-Date.parse(timestamp(observedAt))}
export function exportDashboard(snapshot:DashboardSnapshot):string{return JSON.stringify(snapshot,null,2)}


