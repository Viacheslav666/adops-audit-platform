import {describe,it} from 'vitest';
import {ApiError} from './api';
import {CATALOG,SOURCE as ORIGINAL,ADAPTER,REVISION as ORIGINAL_REVISION,BINDING as ORIGINAL_BINDING,SOURCE_VERSION as ORIGINAL_VERSION,bindingSha,declarationSha,parseImports,types,type ReceiptSummary,type ImportSummary} from './serpAdvanced';
import {SOURCE,MAX_MEMBERS,eligibility,coreSha,sourceSetSha,normalizedSha,previewSha,verifiedReceipt,parseReceipt,parsePreview,parseCorpus,parseHistory,currentSources,selectedPairs,createPreview,getPreview,commitCorpus,listCorpora,getCorpus,validProblem,parseStrictResponse,readPending,savePending,clearPending,keepActorPending,keepWorkspacePending,keepProjectPending,clearWorkspacePending,clearScopePending,clearAllCorpusPending,definiteNoCorpus,type Receipt,type Preview,type Corpus,type Consent,type Pending} from './serpCorpus';

const w='10000000-0000-0000-0000-000000000001',p='20000000-0000-0000-0000-000000000001',cfg='30000000-0000-0000-0000-000000000001',pid='40000000-0000-0000-0000-000000000001',cid='50000000-0000-0000-0000-000000000001',idA='f0000000-0000-0000-0000-000000000001',idB='70000000-0000-0000-0000-000000000001',actor='test-owner-é',site='https://example.com',created='2026-12-23T12:00:01.000001Z',expires='2026-12-23T12:15:01.000001Z';
const yes:Consent={confirmAuthorizedAggregation:true,confirmDeclaredSelectedCore:true,acknowledgeUnverifiedAndNoCoverage:true},a='a'.repeat(64),b='b'.repeat(64),c='c'.repeat(64),d='d'.repeat(64),e='e'.repeat(64);
const expectedOriginSha256='100680ad546ce6a577f42f52df33b4cfdca756859e664b8d7de329b150d09ce9';
// Independent hashlib vector (UTF-8 length tokens, lexical UUID crossing
// high bit, null URL hashes/reason, repeated usable URL across different ranks).
const gold={coreSha256:'2d21c1651c3caf146e1bc35d147898d6e115fc1739a400e3efd0143701806641',sourceSetSha256:'0952504c630b8cc38b330b5faecb7185b63a5d68aa8f26f7af2f221dc55fe708',normalizedSha256:'22c14d778238e69abc4e655cb17b3356ce15eec3a77e09e3342cbe94243b29f3',previewHash:'f9115b9cb7aa091e7a789f2b399f234a9a9cea970d9d1ebb68eac746ee59519f'};
function fixture():Receipt{return {
 receiptId:pid,workspaceId:w,projectId:p,configVersionId:cfg,catalogVersionId:CATALOG,expectedOriginSha256,source:SOURCE,sourceVersion:'owner-selection-v1',normalizerRevision:'retained-serp-top10-corpus-v1',bindingRevision:'serp-corpus-binding-v1',sourceTrust:'OWNER_UPLOADED_UNVERIFIED',populationCoverageKnown:false,authorizesMetricPass:false,nativeApiVersion:'3.0.0',searchDomainSha256:c,locationCode:2840,languageCode:'en',device:'DESKTOP',os:'WINDOWS',declaredUtcDay:'2026-12-22',observedAtMin:'2026-12-22T00:00:00Z',observedAtMax:'2026-12-22T23:59:59Z',coreCount:2,eligibleDepth10Count:1,coreSha256:gold.coreSha256,sourceSetSha256:gold.sourceSetSha256,
 members:[{importId:idA,normalizedSha256:a,querySha256:'1'.repeat(64),observedAt:'2026-12-22T00:00:00Z',importCreatedAt:'2026-12-23T12:00:00.000001Z',spellState:'NONE_REPORTED',nativeItemsState:'ARRAY_RETAINED',eligibleDepth10:true,eligibilityReason:null,rows:Array.from({length:10},(_,i)=>({itemOrdinal:(i+1)*2,rankGroup:i+1,rankAbsolute:(i+1)*3,page:1,position:'LEFT',url:{state:'USABLE',urlSha256:d,hostSha256:e}}))},{importId:idB,normalizedSha256:b,querySha256:'2'.repeat(64),observedAt:'2026-12-22T23:59:59Z',importCreatedAt:'2026-12-23T12:00:00.000002Z',spellState:'NONE_REPORTED',nativeItemsState:'ARRAY_RETAINED',eligibleDepth10:false,eligibilityReason:'MISSING_RANK_GROUP',rows:[{itemOrdinal:2,rankGroup:1,rankAbsolute:2,page:1,position:'LEFT',url:{state:'UNAVAILABLE',urlSha256:null,hostSha256:null}}]}],normalizedSha256:gold.normalizedSha256
}}
const preview=():Preview=>({previewId:pid,previewHash:gold.previewHash,projectId:p,configVersionId:cfg,catalogVersionId:CATALOG,createdAt:created,expiresAt:expires,receipt:fixture()});
const corpus=():Corpus=>({corpusId:cid,previewId:pid,previewHash:gold.previewHash,projectId:p,configVersionId:cfg,catalogVersionId:CATALOG,createdAt:'2026-12-23T12:00:01.000002Z',status:'COMMITTED',receipt:fixture()});
function ok(v:unknown,msg='assertion failed'){if(!v)throw Error(msg)}
function equal(a:unknown,b:unknown){ok(JSON.stringify(a)===JSON.stringify(b),'values differ')}
function throws(test:()=>unknown){let failed=false;try{test()}catch{failed=true}ok(failed,'expected rejection')}
async function rejects(test:()=>Promise<unknown>){let failed=false;try{await test()}catch{failed=true}ok(failed,'expected async rejection')}
async function sources():Promise<ImportSummary[]>{
 const r=fixture();
 const items=await Promise.all(r.members.map(async(m,i)=>{
  const oldPreviewId='60000000-0000-0000-0000-00000000000'+(i+1),count=m.rows.length;
  const receipt:ReceiptSummary={receiptId:oldPreviewId,workspaceId:w,projectId:p,configVersionId:cfg,catalogVersionId:CATALOG,expectedOriginSha256,source:ORIGINAL,sourceVersion:ORIGINAL_VERSION,normalizerRevision:ORIGINAL_REVISION,bindingRevision:ORIGINAL_BINDING,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',authorizesMetricPass:false,populationCoverageKnown:false,parsedAt:'2026-12-23T11:59:59.000000Z',fileSha256:m.normalizedSha256,fileBytes:100,bindingSha256:a,declarationSha256:b,normalizedSha256:m.normalizedSha256,nativeApiVersion:r.nativeApiVersion,nativeFileSha256:m.querySha256,nativeFileBytes:100,adapterRevision:ADAPTER,querySha256:m.querySha256,searchDomainSha256:r.searchDomainSha256,locationCode:r.locationCode,languageCode:r.languageCode,device:r.device,os:r.os,observedAt:m.observedAt,spellState:m.spellState,correctionType:null,correctedQuerySha256:null,nativeItemsState:m.nativeItemsState,nativeItemsCount:m.rows[m.rows.length-1]!.itemOrdinal,typeSummary:types.map(type=>({type,listed:type==='ORGANIC'})),counts:{retainedItems:count,otherTopItems:m.rows[m.rows.length-1]!.itemOrdinal-count,organicItems:count,featuredSnippetItems:0,paaItems:0,aioItems:0,paaQuestions:0,paaAnswers:0,aioElements:0,aioReferences:0,usableUrls:i===0?count:0,unavailableUrls:i===0?0:count,unsupportedUrls:0}};
  receipt.bindingSha256=await bindingSha(receipt);receipt.declarationSha256=await declarationSha(receipt);
  return {importId:m.importId,previewId:oldPreviewId,previewHash:d,projectId:p,configVersionId:cfg,catalogVersionId:CATALOG,createdAt:m.importCreatedAt,status:'COMMITTED' as const,receipt}
 }));
 return (await parseImports({items:items.reverse(),total:2},w,p)).items
}
class MemoryStorage implements Storage{
 private entries=new Map<string,string>();get length(){return this.entries.size}clear(){this.entries.clear()}getItem(k:string){return this.entries.get(k)??null}key(i:number){return [...this.entries.keys()][i]??null}removeItem(k:string){this.entries.delete(k)}setItem(k:string,v:string){this.entries.set(k,v)}
}
const signal=()=>new AbortController().signal;
const base='/api/v1/projects/'+p;
const response=(data:unknown,status=200)=>Response.json(data,{status,headers:{'cache-control':'no-store'}});

describe('V071 stored SERP corpus, source only',()=>{
 it('independently sealed canonical token vector, all selected denominator and duplicate URL retained',async()=>{
  const r=fixture();equal(await coreSha(r),gold.coreSha256);equal(await sourceSetSha(r),gold.sourceSetSha256);equal(await normalizedSha(r),gold.normalizedSha256);equal(await previewSha(preview(),actor),gold.previewHash);
  equal(await verifiedReceipt(r,w,p),r);equal(await parsePreview(preview(),w,p,actor),preview());equal(await parseCorpus(corpus(),w,p,undefined,preview()),corpus());equal(r.members[0]!.rows.length,10);equal(new Set(r.members[0]!.rows.map(x=>x.url.urlSha256)).size,1);equal(r.members[0]!.rows[9]!.rankAbsolute,30)
 });
 it('derives every eligibility reason with exact precedence, without modifying rows',()=>{
  const m=fixture().members[0]!;equal(eligibility(m),null);
  equal(eligibility({...m,nativeItemsState:'NOT_AVAILABLE',spellState:'CORRECTION_REPORTED',rows:[]}),'NATIVE_ITEMS_NOT_RETAINED');
  equal(eligibility({...m,spellState:'CORRECTION_REPORTED',rows:[]}),'QUERY_CORRECTION_REPORTED');
  equal(eligibility({...m,rows:[m.rows[0]!,m.rows[0]!]}),'DUPLICATE_RANK_GROUP');
  equal(eligibility({...m,rows:m.rows.slice(1)}),'MISSING_RANK_GROUP');
  const unsafe=m.rows.map((r,i)=>i===1?{...r,url:{state:'UNSAFE_OR_UNSUPPORTED' as const,urlSha256:null,hostSha256:null}}:r);
  equal(eligibility({...m,rows:unsafe}),'NON_USABLE_URL');
  const backwards=m.rows.map((r,i)=>i===1?{...r,rankAbsolute:1}:r);
  equal(eligibility({...m,rows:backwards}),'RANK_ORDER_INCONSISTENT')
 });
 it('rejects closed shape, count, scope, state, date, hash and row violations even before digest',()=>{
  const r=fixture(),m=r.members[0]!,x=r.members[1]!,row=m.rows[0]!;
  const withMember=(member:unknown)=>({...r,members:[member,x]});
  const withRow=(replacement:unknown)=>withMember({...m,rows:[replacement,...m.rows.slice(1)]});
  const bad=[
   {...r,rawQuery:'do not expose'},{...r,source:'SERP_ADVANCED_OWNER'},{...r,populationCoverageKnown:true},{...r,authorizesMetricPass:true},{...r,workspaceId:p},{...r,catalogVersionId:'other'}, {...r,coreCount:3},{...r,eligibleDepth10Count:0},{...r,coreCount:2.1},{...r,members:[x,m]},{...r,members:[m,{...x,querySha256:m.querySha256}]},{...r,members:[m,{...x,importId:m.importId}]},{...r,members:[m,{...x,observedAt:'2026-12-23T00:00:00Z'}]},{...r,declaredUtcDay:'2026-12-23'},{...r,observedAtMin:r.observedAtMax},{...r,observedAtMax:'2026-02-30T00:00:00Z'},{...r,nativeApiVersion:'3.0 '},{...r,languageCode:'en-US'},{...r,device:'MOBILE'},{...r,locationCode:0},{...r,expectedOriginSha256:'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'},
   withMember({...m,eligibilityReason:'MISSING_RANK_GROUP'}),withMember({...m,eligibleDepth10:false}),withMember({...m,rows:[...m.rows].reverse()}),withMember({...m,nativeItemsState:'NOT_AVAILABLE'}),withMember({...m,spellState:'CORRECTION_REPORTED'}),withMember({...m,importCreatedAt:'2026-12-21T00:00:00.000001Z'}),withMember({...m,observedAt:'2026-12-22T00:00:00.000001Z'}),withMember({...m,querySha256:'query'}),
   withRow({...row,itemOrdinal:0}),withRow({...row,rankAbsolute:1001}),withRow({...row,rankGroup:11}),withRow({...row,page:0}),withRow({...row,position:null}),withRow({...row,url:{state:'USABLE',urlSha256:null,hostSha256:e}}),withRow({...row,url:{state:'UNAVAILABLE',urlSha256:d,hostSha256:null}}),withRow({...row,url:{state:'USABLE',urlSha256:'https://example.test',hostSha256:e}}),withRow({...row,extra:'x'})
  ];
  for(const z of bad) throws(()=>parseReceipt(z,w,p));
 });
 it('rejects independent digest and envelope forgery; verifies actor only for owner preview',async()=>{
  const r=fixture();for(const z of [{...r,coreSha256:a},{...r,sourceSetSha256:b},{...r,normalizedSha256:d},{...r,members:[{...r.members[0]!,normalizedSha256:e},r.members[1]!]}])await rejects(()=>verifiedReceipt(z,w,p));
  const z={...r,coreSha256:a};z.normalizedSha256=await normalizedSha(z);await rejects(()=>verifiedReceipt(z,w,p));
  for(const q of [{...preview(),previewHash:b},{...preview(),createdAt:'2026-12-23T11:00:00.000001Z'},{...preview(),expiresAt:'2026-12-23T12:15:01.000002Z'},{...preview(),configVersionId:p},{...preview(),receipt:{...r,authorizesMetricPass:true}}])await rejects(()=>parsePreview(q,w,p,actor));
  await rejects(()=>parsePreview(preview(),w,p,'different actor'));await rejects(()=>parseCorpus({...corpus(),createdAt:expires},w,p,undefined,preview()));await rejects(()=>parseCorpus({...corpus(),corpusId:pid},w,p));
 });
 it('strict lexical response parser rejects duplicate/decimal/exponent and permits compact or formatted JSON',()=>{
  equal(parseStrictResponse(JSON.stringify(fixture())),fixture());equal(parseStrictResponse(JSON.stringify(fixture(),null,2)),fixture());
  for(const raw of ['{"a":1,"a":1}','{"a":1,"\\u0061":1}','{"a":1.0}','{"a":1e0}','{"a":-0}','{"a":-1}','{"a":"\\uD800"}','{"a":"\\u0000"}','{"a":1} {}','\ufeff{}','{"a":100000000000}','[1,]','{"a":true,}', ' '.repeat(1048577)])throws(()=>parseStrictResponse(raw));
 });
 it('source choice is explicit, old config excluded and lexical UUID order exact',async()=>{
  const items=await sources();equal(currentSources(items,w,p,cfg),items);equal(currentSources(items,w,p,p),[]);equal(selectedPairs(items),[{importId:idB,normalizedSha256:b},{importId:idA,normalizedSha256:a}]);equal(MAX_MEMBERS,10)
 });
 it('API preview sends exactly the selected validated summary pairs and three literal flags, rejects response binding mismatch',async()=>{
  const items=await sources(),old=globalThis.fetch;let seen=0,calls=0;
  globalThis.fetch=async(path,init)=>{calls++;if(path==='/api/v1/csrf')return Response.json({headerName:'X-CSRF-Token',parameterName:'_csrf',token:'synthetic'});seen++;equal(path,base+'/serp-corpus-previews');equal(init?.method,'POST');const headers=new Headers(init?.headers);equal(headers.get('X-Workspace-Id'),w);ok(!headers.has('Idempotency-Key'));equal(JSON.parse(String(init?.body)),{configVersionId:cfg,catalogVersionId:CATALOG,members:[{importId:idB,normalizedSha256:b},{importId:idA,normalizedSha256:a}],...yes});return response(preview(),201)};
  try{
   await rejects(()=>createPreview(w,p,cfg,actor,site,items.slice(0,1),yes,signal()));await rejects(()=>createPreview(w,p,cfg,actor,site,items,{...yes,confirmAuthorizedAggregation:false} as unknown as Consent,signal()));await rejects(()=>createPreview(w,p,cfg,actor,site,[items[0]!,items[0]!],yes,signal()));await rejects(()=>createPreview(w,p,p,actor,site,items,yes,signal()));equal(calls,0);
   equal(await createPreview(w,p,cfg,actor,site,items,yes,signal()),preview());equal(seen,1);equal(calls,2);
   globalThis.fetch=async(path)=>path==='/api/v1/csrf'?Response.json({headerName:'X-CSRF-Token',parameterName:'_csrf',token:'synthetic'}):response({...preview(),previewHash:b},201);
   await rejects(()=>createPreview(w,p,cfg,actor,site,items,yes,signal()))
  }finally{globalThis.fetch=old}
 });
 it('actual read/retry wrappers bind exact preview, retained key, corpus detail and bounded cursor',async()=>{
  const old=globalThis.fetch,pending:Pending={previewId:pid,previewHash:gold.previewHash,key:'stable-corpus-key-123456'},calls:string[]=[];
  globalThis.fetch=async(path,init)=>{calls.push(String(path));if(path==='/api/v1/csrf')return Response.json({headerName:'X-CSRF-Token',parameterName:'_csrf',token:'synthetic'});const headers=new Headers(init?.headers);equal(headers.get('X-Workspace-Id'),w);if(path===base+'/serp-corpus-previews/'+pid)return response(preview());if(path===base+'/serp-corpora'&&init?.method==='POST'){equal(headers.get('Idempotency-Key'),pending.key);equal(JSON.parse(String(init.body)),{previewId:pid,previewHash:gold.previewHash,confirmCorpus:true});return response(corpus(),201)}if(path===base+'/serp-corpora/'+cid)return response(corpus());if(path===base+'/serp-corpora?cursor='+cid)return response({items:[],nextCursor:null});if(path===base+'/serp-corpora')return response({items:[corpus()],nextCursor:cid});throw Error('unexpected path')};
  try{const exact=await getPreview(w,p,actor,pid,signal());equal(await commitCorpus(w,p,pending,exact,signal()),corpus());equal(await commitCorpus(w,p,pending,exact,signal()),corpus());equal(await getCorpus(w,p,corpus(),signal()),corpus());equal((await listCorpora(w,p,signal())).nextCursor,cid);equal(await listCorpora(w,p,signal(),corpus()),{items:[],nextCursor:null});ok(calls.filter(s=>s===base+'/serp-corpora').length===3)}finally{globalThis.fetch=old}
 });
 it('transport opt-in rejects lexical forgery and malformed problem bodies before treating them as definite',async()=>{
  const old=globalThis.fetch,pending:Pending={previewId:pid,previewHash:gold.previewHash,key:'stable-corpus-key-123456'};
  const raw=JSON.stringify(preview()).replace('"coreCount":2','"coreCount":2.0');
  globalThis.fetch=async()=>new Response(raw,{status:200,headers:{'cache-control':'no-store','content-type':'application/json'}});
  try{await rejects(()=>getPreview(w,p,actor,pid,signal()));
   const q='{"type":"about:blank","title":"Conflict","status":409,"detail":"SERP corpus conflict","code":"SERP_CORPUS_CONFIG_STALE","code":"SERP_CORPUS_CONFIG_STALE"}';
   globalThis.fetch=async(path)=>path==='/api/v1/csrf'?Response.json({headerName:'X-CSRF-Token',parameterName:'_csrf',token:'synthetic'}):new Response(q,{status:409,headers:{'cache-control':'no-store','content-type':'application/problem+json'}});
   let caught:unknown;try{await commitCorpus(w,p,pending,preview(),signal())}catch(e){caught=e}
   ok(caught instanceof ApiError&&!caught.problemStatusMatches&&!definiteNoCorpus(caught,p))
  }finally{globalThis.fetch=old}
 });
 it('history rejects malformed cursor, extra rows and nondecreasing repeated cursor item',async()=>{
  equal(await parseHistory({items:[],nextCursor:null},w,p),{items:[],nextCursor:null});for(const page of [{items:[],nextCursor:cid},{items:[corpus()],nextCursor:pid},{items:[corpus(),corpus()],nextCursor:null},{items:[corpus()],nextCursor:null,extra:true}])await rejects(()=>parseHistory(page,w,p));await rejects(()=>parseHistory({items:[corpus()],nextCursor:null},w,p,corpus()));
 });
 it('pending body has only three fields, survives config rotate, preserves key and is cleared by explicit scopes only',()=>{
  const storage=new MemoryStorage(),key='stable-corpus-key-123456',saved=savePending(storage,w,p,actor,preview(),key);equal(storage.length,1);equal(Object.keys(JSON.parse(storage.getItem(storage.key(0)!)!)),['previewId','previewHash','key']);equal(readPending(storage,w,p,actor),saved);equal(savePending(storage,w,p,actor,preview(),'other-corpus-key-123456'),saved);throws(()=>savePending(storage,w,p,actor,{...preview(),previewHash:b},'other-corpus-key-123456'));throws(()=>clearPending(storage,w,p,actor,{...saved,key:'different-corpus-key-123456'}));
  // A changed project configuration is deliberately not part of the scope key.
  keepActorPending(storage,actor);keepWorkspacePending(storage,actor,w);keepProjectPending(storage,actor,w,p);equal(readPending(storage,w,p,actor),saved);equal(readPending(storage,w,p,'other'),null);
  keepProjectPending(storage,actor,w,cfg);equal(storage.length,0);savePending(storage,w,p,actor,preview(),key);keepWorkspacePending(storage,actor,cfg);equal(storage.length,0);savePending(storage,w,p,actor,preview(),key);keepActorPending(storage,'other');equal(storage.length,0);
  savePending(storage,w,p,actor,preview(),key);clearWorkspacePending(storage,actor,w);equal(storage.length,0);savePending(storage,w,p,actor,preview(),key);clearScopePending(storage,actor,w,p);equal(storage.length,0);savePending(storage,w,p,actor,preview(),key);clearPending(storage,w,p,actor,saved);equal(storage.length,0);savePending(storage,w,p,actor,preview(),key);storage.setItem('other-module','keep');clearAllCorpusPending(storage);equal(storage.getItem('other-module'),'keep')
 });
 it('only closed exact problem and definite same POST rejection can end unknown pending',()=>{
  const q={type:'about:blank',title:'Conflict',status:409,detail:'SERP corpus conflict',code:'SERP_CORPUS_CONFIG_STALE'};
  ok(validProblem(q,409));ok(!validProblem({...q,extra:'source'},409));ok(!validProblem({...q,detail:'raw pg'},409));ok(!validProblem(q,503));
  const request={method:'POST' as const,path:base+'/serp-corpora'};ok(definiteNoCorpus(new ApiError(409,q.code,request,true),p));ok(!definiteNoCorpus(new ApiError(409,q.code,request,false),p));ok(!definiteNoCorpus(new ApiError(503,'SERVICE_UNAVAILABLE',request,true),p));ok(!definiteNoCorpus(new ApiError(409,q.code,{method:'GET',path:request.path},true),p));ok(!definiteNoCorpus(Error('lost response'),p))
 });
});
