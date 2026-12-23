import {afterEach,describe,expect,it,vi} from 'vitest';
import {clearPending,createProject,initialConfig,isConsistentRunSnapshot,loadRunSnapshot,listProjects,parsePlan,parseProject,parseRun,readPending,savePending,startRun,type Plan,type Project,type Run,type RunRule} from './s1';
const w='10000000-0000-0000-0000-000000000001',p='20000000-0000-0000-0000-000000000001',configVersionId='30000000-0000-0000-0000-000000000001';
const config={...initialConfig,siteUrl:'https://example.test'};
const project:Project={id:p,workspaceId:w,name:'Test',configVersionId,configVersion:1,config,createdAt:'2026-12-23T12:00:00Z'};
const {timezone:_,...expectedScope}=config;
const plan:Plan={planId:'40000000-0000-0000-0000-000000000001',planHash:'a'.repeat(64),versions:{configVersionId,catalogVersionId:'2026-12-23-v1'},expiresAt:'2026-12-23T13:00:00Z',selected:2,expectedScope,reuse:0,missingSources:['AUDIT_EXECUTION_NOT_IMPLEMENTED'],newJobs:2,estimatedMaxCost:0,currency:'USD',moneyUnit:'USD_MICROS',actionsNeedingApproval:[],executionMode:'PLAN_ONLY'};
const run:Run={runId:'50000000-0000-0000-0000-000000000001',projectId:p,status:'QUEUED',createdAt:'2026-12-23T12:00:00Z',configVersionId,catalogVersionId:'2026-12-23-v1',selected:2,executionCounts:{QUEUED:2},verdictCounts:{},executionMode:'PLAN_ONLY',informative:0,coverage:{numerator:0,denominator:2,value:0},quality:null};
function storage():Storage{const values=new Map<string,string>();return {get length(){return values.size},clear:()=>values.clear(),getItem:k=>values.get(k)??null,key:i=>[...values.keys()][i]??null,removeItem:k=>values.delete(k),setItem:(k,v)=>values.set(k,v)}}
const json=(data:unknown,status=200)=>new Response(JSON.stringify(data),{status,headers:{'content-type':'application/json'}});
const csrf={headerName:'X-CSRF-TOKEN',parameterName:'_csrf',token:'test'};
afterEach(()=>vi.unstubAllGlobals());
describe('S1 contract safety',()=>{
 it('rejects project data from another workspace',()=>expect(()=>parseProject({...project,workspaceId:p},w)).toThrow());
 it('requires plan-only zero cost and exact config snapshot',()=>{expect(parsePlan(plan,project,['M-01','M-02'])).toEqual(plan);expect(()=>parsePlan({...plan,planHash:'bad'},project,['M-01','M-02'])).toThrow();expect(()=>parsePlan({...plan,newJobs:3},project,['M-01','M-02'])).toThrow();expect(()=>parsePlan({...plan,estimatedMaxCost:1},project,['M-01','M-02'])).toThrow();expect(()=>parsePlan(plan,{...project,config:{...config,maxDepth:9}},['M-01','M-02'])).toThrow()});
 it('requires honest execution counts, cannot accept PASS or fake quality',()=>{expect(parseRun(run,p)).toEqual(run);expect(()=>parseRun({...run,verdictCounts:{PASS:2}},p)).toThrow();expect(()=>parseRun({...run,quality:1},p)).toThrow();expect(()=>parseRun({...run,executionCounts:{QUEUED:99}},p)).toThrow();expect(()=>parseRun({...run,status:'COMPLETED_PARTIAL'},p)).toThrow();expect(parseRun({...run,status:'COMPLETED_PARTIAL',executionCounts:{SKIPPED:2},verdictCounts:{NO_DATA:2}},p).status).toBe('COMPLETED_PARTIAL')});
 it('persists an idempotency key before launch, rejects replacing unresolved plan and scopes per workspace',()=>{const s=storage();const first=savePending(s,w,p,plan,'key-123456789012','alice');expect(readPending(s,w,p,'alice')).toEqual(first);expect(savePending(s,w,p,plan,'different-key-123456','alice')).toEqual(first);expect(()=>savePending(s,w,p,{...plan,planId:p},'different-key-123456','alice')).toThrow();expect(readPending(s,p,p,'alice')).toBeNull();expect(readPending(s,w,p,'bob')).toBeNull();clearPending(s,w,p,'alice');expect(readPending(s,w,p,'alice')).toBeNull()});
 it('sends explicit workspace header for read, project create and run launch',async()=>{
  const f=vi.fn().mockResolvedValueOnce(json({items:[project],total:101})).mockResolvedValueOnce(json(csrf)).mockResolvedValueOnce(json(project,201)).mockResolvedValueOnce(json(csrf)).mockResolvedValueOnce(json(run,202));vi.stubGlobal('fetch',f);
  const signal=new AbortController().signal;
  expect(await listProjects(w,signal)).toEqual({items:[project],total:101});expect(await createProject(w,project.name,config,signal)).toEqual(project);expect(await startRun(w,p,savePending(storage(),w,p,plan,'key-123456789012','alice'),signal)).toEqual(run);
  for(const i of [0,2,4])expect(new Headers((f.mock.calls[i]?.[1] as RequestInit).headers).get('X-Workspace-Id')).toBe(w);
  expect(new Headers((f.mock.calls[4]?.[1] as RequestInit).headers).get('Idempotency-Key')).toBe('key-123456789012');
  expect(JSON.parse((f.mock.calls[4]?.[1] as RequestInit).body as string)).toEqual({planId:plan.planId,planHash:plan.planHash});
 });
});

describe('run snapshot concurrency',()=>{
 const finished:Run={...run,status:'COMPLETED_PARTIAL',executionCounts:{SKIPPED:2},verdictCounts:{NO_DATA:2}};
 const states:RunRule[]=[{ruleId:'M-01',status:'SKIPPED',verdict:'NO_DATA',reason:'AUDIT_EXECUTION_NOT_IMPLEMENTED'},{ruleId:'M-02',status:'SKIPPED',verdict:'NO_DATA',reason:'AUDIT_EXECUTION_NOT_IMPLEMENTED'}];
 it('rejects inconsistent run/rules and accepts equal counts regardless of omitted zeros',()=>{expect(isConsistentRunSnapshot(run,states)).toBe(false);expect(isConsistentRunSnapshot(finished,states)).toBe(true)});
 it('refetches if worker transitioned between two initial reads',async()=>{
  const f=vi.fn().mockResolvedValueOnce(json(run)).mockResolvedValueOnce(json({items:states,total:2})).mockResolvedValueOnce(json(finished)).mockResolvedValueOnce(json({items:states,total:2}));
  vi.stubGlobal('fetch',f);
  expect(await loadRunSnapshot(w,p,run.runId,new AbortController().signal)).toEqual({run:finished,rules:states});expect(f).toHaveBeenCalledTimes(4)
 });
});
