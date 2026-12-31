import {describe,it,expect} from 'vitest';
import {createElement} from 'react';
import {renderToStaticMarkup} from 'react-dom/server';
import {ApiError} from './api';
import {digest} from './browserComparison';
import {ReceiptView} from './HarHttpComparisonPanel';
import {ADAPTER,BINDING,CATALOG,MAX_FILE,REVISION,SCHEMA,SOURCE,SOURCE_VERSION,MANIFEST_SCHEMA,createPreview,getPreview,commitImport,getImport,inspectFile,parseCanonicalFile,parseMaskedFile,parseReceipt,parseReceiptSummary,parsePreview,parseImport,parseImports,parseStrictResponse,verifyManifest,verifiedReceipt,bindingSha,declarationSha,normalizedSha,hashTokens,originSha,projectOrigin,manifestProjection,importSummaryOf,readPending,savePending,clearPending,definiteNoImport,validProblem,type MaskedFile,type Pair,type Preview,type Receipt,type ImportRun,type Consent,type Counts} from './harHttpComparison';

const buf=(s:string)=>new TextEncoder().encode(s).buffer as ArrayBuffer;
const x=(n:number)=>'00000000-0000-0000-0000-'+String(n).padStart(12,'0');
const w=x(1),p=x(2),c=x(3),pid=x(4),iid=x(5),actor='owner-é',origin='https://example.com',at='2026-01-03T00:00:00.123456Z',expiry='2026-01-03T00:15:00.123456Z',committed='2026-01-03T00:00:01.123456Z';
const yes:Consent={alreadyHeldNativeReport:true,authorizedProjectScope:true,noPersonalSecretsOrRestrictedData:true,acknowledgeUnverifiedAndNoCoverage:true};
const empty='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';
const signal=()=>new AbortController().signal;
const hex=(n:number)=>n.toString(16).padStart(64,'0');
const path='/api/v1/projects/'+p+'/har-http-comparison-imports';
const primaryGolden="{\"schema\":\"har-http-comparison-owner-file-v1\",\"adapterRevision\":\"har-http-comparison-offline-v1\",\"nativeFileSha256\":\"383eca8a2ac689a047f7fd7b948e35f9f2b2a839e48cc0905ae81f59385d6ceb\",\"nativeFileBytes\":7925,\"nativeHarVersion\":\"1.2\",\"creatorProduct\":\"WEBINSPECTOR_WEBKIT_537_36\",\"expectedOriginSha256\":\"100680ad546ce6a577f42f52df33b4cfdca756859e664b8d7de329b150d09ce9\",\"manifestFileSha256\":\"383652b3b01eab256130407a0ff769bff2d2b3ed13fa8fbffd37269c1c8f996c\",\"manifestFileBytes\":206,\"nativeEntriesCount\":5,\"counts\":{\"declaredPairCount\":2,\"conditionalPairCount\":1,\"lowercasePairCount\":1,\"retainedPairCount\":2,\"unavailablePairCount\":0,\"conditional304Count\":1,\"conditional200Count\":0,\"lowercase301Count\":1,\"lowercaseBoth200Count\":0},\"pairs\":[{\"family\":\"CONDITIONAL_GET\",\"firstNativeOrdinal\":2,\"secondNativeOrdinal\":3,\"outcome\":\"CONDITIONAL_304_REPORTED\",\"observation\":{\"firstStartedAt\":\"2026-01-01T00:00:00.010000Z\",\"secondStartedAt\":\"2026-01-01T00:00:00.020000Z\",\"firstUrlSha256\":\"c35bbf9fadcd8c84c0a536c9cf59352031b54a8ce50e0f4f52857fa3349253de\",\"secondUrlSha256\":\"c35bbf9fadcd8c84c0a536c9cf59352031b54a8ce50e0f4f52857fa3349253de\",\"firstStatus\":200,\"secondStatus\":304,\"accept\":\"BOTH_ABSENT\",\"acceptLanguage\":\"BOTH_ABSENT\",\"acceptEncoding\":\"BOTH_ABSENT\",\"acceptCharset\":\"BOTH_ABSENT\",\"varyNames\":[],\"baselineEtag\":\"SINGLE_VALID_STRONG\",\"baselineLastModified\":\"SINGLE_VALID_IMF_FIXDATE\",\"repeatIfNoneMatch\":\"SINGLE_LITERAL_MATCH\",\"repeatIfModifiedSince\":\"SINGLE_LITERAL_MATCH\",\"repeatEtag\":\"SINGLE_LITERAL_MATCH\",\"repeatLastModified\":\"SINGLE_LITERAL_MATCH\",\"repeatBodySize\":\"WRITER_REPORTED_ZERO_304\"}},{\"family\":\"LOWERCASE_REDIRECT\",\"firstNativeOrdinal\":4,\"secondNativeOrdinal\":5,\"outcome\":\"LOWERCASE_301_REPORTED\",\"observation\":{\"firstStartedAt\":\"2026-01-01T00:00:00.030000Z\",\"secondStartedAt\":\"2026-01-01T00:00:00.040000Z\",\"firstUrlSha256\":\"ba785902eee453b428f7930d884141283af26014cc932b1ea2701ab855c7e25c\",\"secondUrlSha256\":\"95bbb4ef18180f6ee0c8bd6719b37eae45b36102b2099fc2c93b7875637315c9\",\"firstStatus\":301,\"secondStatus\":200,\"accept\":\"BOTH_ABSENT\",\"acceptLanguage\":\"BOTH_ABSENT\",\"acceptEncoding\":\"BOTH_ABSENT\",\"acceptCharset\":\"BOTH_ABSENT\",\"varyNames\":[],\"lowerDerivedUrlSha256\":\"95bbb4ef18180f6ee0c8bd6719b37eae45b36102b2099fc2c93b7875637315c9\",\"firstLocationState\":\"SINGLE_LITERAL_RESOLVED_TO_SECOND\",\"firstResolvedLocationSha256\":\"95bbb4ef18180f6ee0c8bd6719b37eae45b36102b2099fc2c93b7875637315c9\"}}]}";
const extendedGolden="{\"schema\":\"har-http-comparison-owner-file-v1\",\"adapterRevision\":\"har-http-comparison-offline-v1\",\"nativeFileSha256\":\"50ee00aaadfeefdbe29cdc64062292ec8af649ba151487bfd6cc6acb39639a93\",\"nativeFileBytes\":32182,\"nativeHarVersion\":\"1.2\",\"creatorProduct\":\"WEBINSPECTOR_WEBKIT_537_36\",\"expectedOriginSha256\":\"100680ad546ce6a577f42f52df33b4cfdca756859e664b8d7de329b150d09ce9\",\"manifestFileSha256\":\"97d6880329bc1f24971d41dc0416d77e51710e0d6b610b062b1be0b9d2b5c992\",\"manifestFileBytes\":835,\"nativeEntriesCount\":21,\"counts\":{\"declaredPairCount\":10,\"conditionalPairCount\":6,\"lowercasePairCount\":4,\"retainedPairCount\":4,\"unavailablePairCount\":6,\"conditional304Count\":1,\"conditional200Count\":1,\"lowercase301Count\":1,\"lowercaseBoth200Count\":1},\"pairs\":[{\"family\":\"CONDITIONAL_GET\",\"firstNativeOrdinal\":2,\"secondNativeOrdinal\":3,\"outcome\":\"CONDITIONAL_304_REPORTED\",\"observation\":{\"firstStartedAt\":\"2026-01-01T00:00:00.010000Z\",\"secondStartedAt\":\"2026-01-01T00:00:00.020000Z\",\"firstUrlSha256\":\"c35bbf9fadcd8c84c0a536c9cf59352031b54a8ce50e0f4f52857fa3349253de\",\"secondUrlSha256\":\"c35bbf9fadcd8c84c0a536c9cf59352031b54a8ce50e0f4f52857fa3349253de\",\"firstStatus\":200,\"secondStatus\":304,\"accept\":\"BOTH_ABSENT\",\"acceptLanguage\":\"BOTH_ABSENT\",\"acceptEncoding\":\"BOTH_ABSENT\",\"acceptCharset\":\"BOTH_ABSENT\",\"varyNames\":[],\"baselineEtag\":\"SINGLE_VALID_STRONG\",\"baselineLastModified\":\"SINGLE_VALID_IMF_FIXDATE\",\"repeatIfNoneMatch\":\"SINGLE_LITERAL_MATCH\",\"repeatIfModifiedSince\":\"SINGLE_LITERAL_MATCH\",\"repeatEtag\":\"SINGLE_LITERAL_MATCH\",\"repeatLastModified\":\"SINGLE_LITERAL_MATCH\",\"repeatBodySize\":\"WRITER_REPORTED_ZERO_304\"}},{\"family\":\"LOWERCASE_REDIRECT\",\"firstNativeOrdinal\":4,\"secondNativeOrdinal\":5,\"outcome\":\"LOWERCASE_301_REPORTED\",\"observation\":{\"firstStartedAt\":\"2026-01-01T00:00:00.030000Z\",\"secondStartedAt\":\"2026-01-01T00:00:00.040000Z\",\"firstUrlSha256\":\"ba785902eee453b428f7930d884141283af26014cc932b1ea2701ab855c7e25c\",\"secondUrlSha256\":\"95bbb4ef18180f6ee0c8bd6719b37eae45b36102b2099fc2c93b7875637315c9\",\"firstStatus\":301,\"secondStatus\":200,\"accept\":\"BOTH_ABSENT\",\"acceptLanguage\":\"BOTH_ABSENT\",\"acceptEncoding\":\"BOTH_ABSENT\",\"acceptCharset\":\"BOTH_ABSENT\",\"varyNames\":[],\"lowerDerivedUrlSha256\":\"95bbb4ef18180f6ee0c8bd6719b37eae45b36102b2099fc2c93b7875637315c9\",\"firstLocationState\":\"SINGLE_LITERAL_RESOLVED_TO_SECOND\",\"firstResolvedLocationSha256\":\"95bbb4ef18180f6ee0c8bd6719b37eae45b36102b2099fc2c93b7875637315c9\"}},{\"family\":\"CONDITIONAL_GET\",\"firstNativeOrdinal\":6,\"secondNativeOrdinal\":7,\"outcome\":\"CONDITIONAL_200_REPORTED\",\"observation\":{\"firstStartedAt\":\"2026-01-01T00:00:00.050000Z\",\"secondStartedAt\":\"2026-01-01T00:00:00.060000Z\",\"firstUrlSha256\":\"bc30334e9e6104603c713a7376190283b3daaa8c8526297221e00c055cf79453\",\"secondUrlSha256\":\"bc30334e9e6104603c713a7376190283b3daaa8c8526297221e00c055cf79453\",\"firstStatus\":200,\"secondStatus\":200,\"accept\":\"BOTH_ABSENT\",\"acceptLanguage\":\"BOTH_ABSENT\",\"acceptEncoding\":\"BOTH_ABSENT\",\"acceptCharset\":\"BOTH_ABSENT\",\"varyNames\":[],\"baselineEtag\":\"SINGLE_VALID_STRONG\",\"baselineLastModified\":\"SINGLE_VALID_IMF_FIXDATE\",\"repeatIfNoneMatch\":\"SINGLE_LITERAL_MATCH\",\"repeatIfModifiedSince\":\"SINGLE_LITERAL_MATCH\",\"repeatEtag\":\"SINGLE_LITERAL_MATCH\",\"repeatLastModified\":\"SINGLE_LITERAL_MATCH\",\"repeatBodySize\":\"WRITER_REPORTED_POSITIVE_200\"}},{\"family\":\"LOWERCASE_REDIRECT\",\"firstNativeOrdinal\":8,\"secondNativeOrdinal\":9,\"outcome\":\"LOWERCASE_BOTH_200_REPORTED\",\"observation\":{\"firstStartedAt\":\"2026-01-01T00:00:00.070000Z\",\"secondStartedAt\":\"2026-01-01T00:00:00.080000Z\",\"firstUrlSha256\":\"69614a1d0264ff454f9f1924720f193fab89019557114cc4a0c2f50ec339e853\",\"secondUrlSha256\":\"4c32870141752477f5b5203bf708c2df9dbadd772320447e0411cab6d372da82\",\"firstStatus\":200,\"secondStatus\":200,\"accept\":\"BOTH_ABSENT\",\"acceptLanguage\":\"BOTH_ABSENT\",\"acceptEncoding\":\"BOTH_ABSENT\",\"acceptCharset\":\"BOTH_ABSENT\",\"varyNames\":[],\"lowerDerivedUrlSha256\":\"4c32870141752477f5b5203bf708c2df9dbadd772320447e0411cab6d372da82\",\"firstLocationState\":\"ABSENT\",\"firstResolvedLocationSha256\":null}},{\"family\":\"CONDITIONAL_GET\",\"firstNativeOrdinal\":10,\"secondNativeOrdinal\":11,\"outcome\":\"UNAVAILABLE_VALIDATORS\",\"observation\":null},{\"family\":\"CONDITIONAL_GET\",\"firstNativeOrdinal\":12,\"secondNativeOrdinal\":13,\"outcome\":\"UNAVAILABLE_HEADERS\",\"observation\":null},{\"family\":\"CONDITIONAL_GET\",\"firstNativeOrdinal\":14,\"secondNativeOrdinal\":15,\"outcome\":\"UNAVAILABLE_VALIDATORS\",\"observation\":null},{\"family\":\"LOWERCASE_REDIRECT\",\"firstNativeOrdinal\":16,\"secondNativeOrdinal\":17,\"outcome\":\"UNAVAILABLE_REDIRECT\",\"observation\":null},{\"family\":\"LOWERCASE_REDIRECT\",\"firstNativeOrdinal\":18,\"secondNativeOrdinal\":19,\"outcome\":\"UNAVAILABLE_REDIRECT\",\"observation\":null},{\"family\":\"CONDITIONAL_GET\",\"firstNativeOrdinal\":20,\"secondNativeOrdinal\":21,\"outcome\":\"UNAVAILABLE_ENTRY\",\"observation\":null}]}";
const fixture=()=>parseCanonicalFile(buf(extendedGolden));
function counts(pairs:Pair[]):Counts{
 const n=(v:Pair['outcome'])=>pairs.filter(p=>p.outcome===v).length;
 return {declaredPairCount:pairs.length,conditionalPairCount:pairs.filter(p=>p.family==='CONDITIONAL_GET').length,lowercasePairCount:pairs.filter(p=>p.family==='LOWERCASE_REDIRECT').length,retainedPairCount:pairs.filter(p=>p.observation!==null).length,unavailablePairCount:pairs.filter(p=>p.observation===null).length,conditional304Count:n('CONDITIONAL_304_REPORTED'),conditional200Count:n('CONDITIONAL_200_REPORTED'),lowercase301Count:n('LOWERCASE_301_REPORTED'),lowercaseBoth200Count:n('LOWERCASE_BOTH_200_REPORTED')};
}
// Independently construct canonical manifest from only the three declaration fields.
async function rebind(f:MaskedFile,pairs=f.pairs,nativeEntriesCount=f.nativeEntriesCount):Promise<MaskedFile>{
 const m=buf(JSON.stringify({schema:MANIFEST_SCHEMA,pairs:pairs.map(v=>({family:v.family,firstNativeOrdinal:v.firstNativeOrdinal,secondNativeOrdinal:v.secondNativeOrdinal}))}));
 return {...f,manifestFileSha256:await digest(m),manifestFileBytes:m.byteLength,nativeEntriesCount,counts:counts(pairs),pairs};
}
async function receiptOf(f:MaskedFile,config=c):Promise<Receipt>{
 const bytes=buf(JSON.stringify(f));
 const r:Receipt={receiptId:pid,workspaceId:w,projectId:p,configVersionId:config,catalogVersionId:CATALOG,expectedOriginSha256:f.expectedOriginSha256,source:SOURCE,sourceVersion:SOURCE_VERSION,normalizerRevision:REVISION,bindingRevision:BINDING,sourceTrust:'OWNER_UPLOADED_UNVERIFIED',authorizesMetricPass:false,populationCoverageKnown:false,parsedAt:at,fileSha256:await digest(bytes),fileBytes:bytes.byteLength,bindingSha256:'',declarationSha256:'',normalizedSha256:'',nativeHarVersion:f.nativeHarVersion,nativeFileSha256:f.nativeFileSha256,nativeFileBytes:f.nativeFileBytes,adapterRevision:f.adapterRevision,creatorProduct:f.creatorProduct,manifestFileSha256:f.manifestFileSha256,manifestFileBytes:f.manifestFileBytes,nativeEntriesCount:f.nativeEntriesCount,counts:f.counts,pairs:f.pairs};
 r.bindingSha256=await bindingSha(r);r.declarationSha256=await declarationSha(r);r.normalizedSha256=await normalizedSha(r);return r;
}
async function previewOf(f:MaskedFile,config=c):Promise<Preview>{const receipt=await receiptOf(f,config);return {previewId:pid,previewHash:await hashTokens(['har-http-comparison-preview-v1',w,p,config,CATALOG,actor,pid,at,expiry,receipt.normalizedSha256]),projectId:p,configVersionId:config,createdAt:at,expiresAt:expiry,receipt}}
function runOf(preview:Preview):ImportRun{return {importId:iid,previewId:preview.previewId,previewHash:preview.previewHash,projectId:p,configVersionId:preview.configVersionId,createdAt:committed,status:'COMMITTED',receipt:preview.receipt}}
const response=(v:unknown,status=200)=>Response.json(v,{status,headers:{'cache-control':'no-store'}});
const replaced=(f:MaskedFile,i:number,v:unknown)=>({...f,pairs:f.pairs.map((p,j)=>j===i?v as Pair:p)});
function scopedStorage(){const map=new Map<string,string>();return {map,storage:{getItem:(k:string)=>map.get(k)??null,setItem:(k:string,v:string)=>map.set(k,v),removeItem:(k:string)=>map.delete(k)} as unknown as Storage}}

describe('V081 source-only HAR HTTP comparison',()=>{
 it('exact primary and extended masked goldens from actual pinned synthetic native Writer + local manifest',async()=>{
  const primary=parseCanonicalFile(buf(primaryGolden)),extended=fixture();
  expect(await inspectFile(new Blob([primaryGolden]),origin)).toEqual({sha256:'f80f3205a205687c17cda97dbb35beecc7b30880a425ed8e6cb2f9a3399c7151',bytes:2403});
  expect(await inspectFile(new Blob([extendedGolden]),origin)).toEqual({sha256:'891185f96bddbd98ba9d4cdc8ee27ad852314b21555bd8678fa84ce36487d745',bytes:4779});
  expect(primary.counts).toEqual({declaredPairCount:2,conditionalPairCount:1,lowercasePairCount:1,retainedPairCount:2,unavailablePairCount:0,conditional304Count:1,conditional200Count:0,lowercase301Count:1,lowercaseBoth200Count:0});
  expect(extended.counts).toEqual({declaredPairCount:10,conditionalPairCount:6,lowercasePairCount:4,retainedPairCount:4,unavailablePairCount:6,conditional304Count:1,conditional200Count:1,lowercase301Count:1,lowercaseBoth200Count:1});
  expect(extended.pairs.map(p=>p.outcome)).toEqual(['CONDITIONAL_304_REPORTED','LOWERCASE_301_REPORTED','CONDITIONAL_200_REPORTED','LOWERCASE_BOTH_200_REPORTED','UNAVAILABLE_VALIDATORS','UNAVAILABLE_HEADERS','UNAVAILABLE_VALIDATORS','UNAVAILABLE_REDIRECT','UNAVAILABLE_REDIRECT','UNAVAILABLE_ENTRY']);
  expect(extended.pairs.map(p=>[p.firstNativeOrdinal,p.secondNativeOrdinal])).toEqual(Array.from({length:10},(_,i)=>[i*2+2,i*2+3]));
  for(const f of [primary,extended]){const m=JSON.stringify(manifestProjection(f.pairs));expect(m.length).toBe(f.manifestFileBytes);expect(await digest(buf(m))).toBe(f.manifestFileSha256);const r=await receiptOf(f);expect(await verifiedReceipt(parseReceipt(r,w,p))).toEqual(r)}
 });
 it('independent Python token vectors, exact actor and confirmation digest',async()=>{
  const preview=await previewOf(fixture()),r=preview.receipt;
  expect(r.bindingSha256).toBe('852751b7ac5d15094758297e7d66a600437349a30cef5add96d198e8fcc5d810');
  expect(r.declarationSha256).toBe('bedecffe43e1f2d8606535c10aa8936c5e15bd98aa694f87e27b484c8eb829a8');
  expect(r.normalizedSha256).toBe('cc034a4d2a751af21cbc087ae09436782e14776e7638983ede7ab9a3f56e9ea3');
  expect(preview.previewHash).toBe('fdbd4bed66fdda21bc83fe8f59c58957afc22ec33dffb295b86dc5f03b2c9cb9');
  expect(await hashTokens(['har-http-comparison-confirm-v1',w,p,actor,'fixture-key-12345678',pid,preview.previewHash,true])).toBe('87dfd0c45e7674d072b7f04be3706cee309a92aefb57c2ee37fd268413059fdc');
  expect(await hashTokens(['é',null,true,6])).toBe(await digest(buf('V2:éNV1:1V1:6')));
  expect(await parsePreview(preview,w,p,actor)).toEqual(preview);await expect(parsePreview(preview,w,p,'other')).rejects.toThrow();
 });
 it('native, manifest, raw/duplicate, noncanonical and wrong-origin zero network (including CSRF)',async()=>{
  const f=fixture(),raw=extendedGolden,desc=await inspectFile(new Blob([raw]),origin),old=globalThis.fetch;let calls=0;globalThis.fetch=async()=>{calls++;throw Error('unexpected network')};
  try{
   const wrong=[JSON.stringify({log:{version:'1.2',entries:[{request:{url:'https://example.com/hidden',headers:[{name:'Authorization',value:'secret'}]}}]}}),JSON.stringify(manifestProjection(f.pairs)),JSON.stringify({...f,raw:'secret'}),JSON.stringify({...f,nativeFileSha256:empty}),JSON.stringify({...f,expectedOriginSha256:empty}),raw.replace('"schema":','"schema":"private","schema":'),raw.replace('"nativeEntriesCount":21','"nativeEntriesCount":21.0'),raw.replace('"nativeEntriesCount":21','"nativeEntriesCount":2.1e1'),raw.replace('"nativeEntriesCount":21','"nativeEntriesCount":-0'),raw.replace('"nativeEntriesCount":21','"nativeEntriesCount":21 '),raw.replace('"nativeHarVersion":"1.2"','"nativeHarVersion":"1.\\u0032"'),JSON.stringify(Object.assign({adapterRevision:ADAPTER},f)),raw+'\n','\ufeff'+raw,JSON.stringify({...f,extra:'a'.repeat(129)}),JSON.stringify({...f,extra:Array.from({length:4001},()=>null)}),JSON.stringify({...f,extra:Array.from({length:7}).reduce<unknown>(v=>[v],0)})];
   for(const input of wrong){expect(()=>parseCanonicalFile(buf(input))).toThrow();await expect(createPreview(w,p,c,actor,origin,new Blob([input]),desc,yes,signal())).rejects.toThrow()}
   const wrongOrigin={...f,expectedOriginSha256:await originSha('https://other.example.com')},wrongManifest={...f,manifestFileSha256:hex(12)};
   for(const v of [wrongOrigin,wrongManifest]){const b=new Blob([JSON.stringify(v)]);await expect(inspectFile(b,origin)).rejects.toThrow();await expect(createPreview(w,p,c,actor,origin,b,{sha256:await digest(await b.arrayBuffer()),bytes:b.size},yes,signal())).rejects.toThrow()}
   await expect(inspectFile(new Blob([new Uint8Array(MAX_FILE+1)]),origin)).rejects.toThrow();
   await expect(inspectFile(new Blob([new Uint8Array([0xc3,0x28])]),origin)).rejects.toThrow();
   await expect(createPreview(w,p,c,actor,origin,new Blob([raw]),desc,{...yes,noPersonalSecretsOrRestrictedData:false} as unknown as Consent,signal())).rejects.toThrow();
   expect(calls).toBe(0);
  }finally{globalThis.fetch=old}
 });
 it('all four owner consents and exact original canonical bytes once; response receipt exact',async()=>{
  const f=fixture(),desc=await inspectFile(new Blob([extendedGolden]),origin),preview=await previewOf(f),old=globalThis.fetch;let calls=0;
  globalThis.fetch=async(url,init)=>{calls++;if(url==='/api/v1/csrf')return Response.json({headerName:'X-CSRF-Token',parameterName:'_csrf',token:'synthetic'});
   expect(url).toBe('/api/v1/projects/'+p+'/har-http-comparison-import-previews');expect(init?.method).toBe('POST');const body=JSON.parse(String(init?.body));expect(Object.keys(body)).toEqual(['configVersionId','catalogVersionId','fileBase64','alreadyHeldNativeReport','authorizedProjectScope','noPersonalSecretsOrRestrictedData','acknowledgeUnverifiedAndNoCoverage']);expect(atob(body.fileBase64)).toBe(extendedGolden);for(const k of Object.keys(yes))expect(body[k]).toBe(true);return response(preview,201)};
  try{expect(await createPreview(w,p,c,actor,origin,new Blob([extendedGolden]),desc,yes,signal())).toEqual(preview);expect(calls).toBe(2)}finally{globalThis.fetch=old}
 });
 it('current response may not substitute another verified file/config/origin; canonical configured origin only',async()=>{
  const f=fixture(),desc=await inspectFile(new Blob([extendedGolden]),origin),old=globalThis.fetch;
  expect(projectOrigin('HTTPS://EXAMPLE.COM:443/path')).toBe(origin);
  for(const current of ['http://example.com','https://bad.local','https://example.com:444','https://example.com/?q=1'])expect(()=>projectOrigin(current)).toThrow();
  for(const verifiedOther of [await previewOf(parseCanonicalFile(buf(primaryGolden))),await previewOf(f,x(99)),await previewOf({...f,expectedOriginSha256:await originSha('https://other.example.com')})]){
   let requests=0;globalThis.fetch=async(url)=>{requests++;return url==='/api/v1/csrf'?Response.json({headerName:'X-CSRF-Token',parameterName:'_csrf',token:'synthetic'}):response(verifiedOther,201)};
   try{await expect(createPreview(w,p,c,actor,origin,new Blob([extendedGolden]),desc,yes,signal())).rejects.toThrow();expect(requests).toBe(2)}finally{globalThis.fetch=old}
  }
 });
 it('exact finite enums, impossible family/status/body/validator/location/null/representation combinations even freshly rehashed',async()=>{
  const f=fixture(),a=f.pairs[0]!,b=f.pairs[1]!,z=f.pairs[2]!,d=f.pairs[3]!,u=f.pairs[4]!;
  const bad:[number,unknown][]=[
   [0,{...a,observation:null}],[4,{...u,observation:a.observation}],[4,{...u,outcome:'UNAVAILABLE_UNKNOWN'}],
   [1,{...b,outcome:'UNAVAILABLE_BODY',observation:null}],[0,{...a,outcome:'LOWERCASE_301_REPORTED'}],[1,{...b,family:'CONDITIONAL_GET'}],
   [0,{...a,observation:{...a.observation,firstStatus:304}}],[0,{...a,observation:{...a.observation,secondStatus:200}}],[0,{...a,observation:{...a.observation,repeatBodySize:'WRITER_REPORTED_POSITIVE_200'}}],
   [0,{...a,observation:{...a.observation,repeatEtag:'UNAVAILABLE'}}],[0,{...a,observation:{...a.observation,baselineEtag:'WEAK'}}],
   [0,{...a,observation:{...a.observation,baselineLastModified:'ABSENT'}}],[0,{...a,observation:{...a.observation,repeatIfNoneMatch:'ABSENT'}}],[0,{...a,observation:{...a.observation,repeatIfModifiedSince:'ABSENT'}}],
   [2,{...z,observation:{...z.observation,repeatLastModified:'ABSENT'}}],[0,{...a,observation:{...a.observation,secondUrlSha256:hex(44)}}],
   [0,{...a,observation:{...a.observation,firstUrlSha256:empty}}],[0,{...a,observation:{...a.observation,varyNames:['accept']}}],[0,{...a,observation:{...a.observation,accept:'SINGLE_LITERAL_MATCH',varyNames:['accept','accept']}}],
   [0,{...a,observation:{...a.observation,accept:'SINGLE_LITERAL_MATCH',acceptCharset:'SINGLE_LITERAL_MATCH',varyNames:['accept-charset','accept']}}],[0,{...a,observation:{...a.observation,varyNames:['user-agent']}}],
   [0,{...a,observation:{...a.observation,actualHeader:'secret'}}],[1,{...b,observation:{...b.observation,firstResolvedLocationSha256:null}}],[1,{...b,observation:{...b.observation,firstLocationState:'ABSENT'}}],
   [1,{...b,observation:{...b.observation,lowerDerivedUrlSha256:hex(9)}}],[1,{...b,observation:{...b.observation,firstResolvedLocationSha256:hex(9)}}],[3,{...d,observation:{...d.observation,firstResolvedLocationSha256:hex(9)}}],
   [3,{...d,observation:{...d.observation,secondStatus:301}}],[0,{...a,firstNativeOrdinal:3,secondNativeOrdinal:2}],[0,{...a,firstNativeOrdinal:22}],[0,{...a,secondNativeOrdinal:6}],[0,{...a,secondNativeOrdinal:2}]];
  for(const [i,pair] of bad){
   const f0=replaced(f,i,pair),f1=await rebind(f0);
   expect(()=>parseMaskedFile(f1)).toThrow();
   const r=await receiptOf(f1);expect(()=>parseReceipt(r,w,p)).toThrow();
  }
 });
 it('native six-decimal milliseconds, chronology 1ms..600s inclusive, no local-now cutoff',async()=>{
  const f=fixture(),a=f.pairs[0]!;
  const replaceTime=async(first:string,second:string)=>rebind(f,[{...a,observation:{...a.observation,firstStartedAt:first,secondStartedAt:second}} as Pair]);
  const start='2026-01-01T00:00:00.000000Z';
  for(const second of ['2026-01-01T00:00:00.001000Z','2026-01-01T00:10:00.000000Z']){const f1=await replaceTime(start,second);expect(await inspectFile(new Blob([JSON.stringify(f1)]),origin)).toBeTruthy()}
  for(const [first,second] of [[start,'2026-01-01T00:10:00.001000Z'],[start,start],[start,'2025-12-31T23:59:59.999000Z'],['2026-02-31T00:00:00.000000Z','2026-03-03T00:00:00.001000Z'],[start,'2026-01-01T00:00:00.000001Z'],['1969-12-31T23:59:59.999000Z','1970-01-01T00:00:00.000000Z'],['2026-01-01T00:00:00.000000+00:00','2026-01-01T00:00:00.001000Z']]){const f1=await replaceTime(first!,second!);expect(()=>parseMaskedFile(f1)).toThrow()}
  const future=await replaceTime('2099-01-01T00:00:00.000000Z','2099-01-01T00:00:00.001000Z');expect(await inspectFile(new Blob([JSON.stringify(future)]),origin)).toBeTruthy();await expect(parsePreview(await previewOf(future),w,p,actor)).rejects.toThrow();
 });
 it('cross-family shared conditional baseline in either lower role only; exact identity/representation and forbidden repeat200',async()=>{
  const f=fixture(),conditional=f.pairs[2]!,lower=f.pairs[3]!;if(conditional.outcome!=='CONDITIONAL_200_REPORTED'||lower.outcome!=='LOWERCASE_BOTH_200_REPORTED')throw Error('fixture');
  const q=conditional.observation,k=lower.observation;
  const first:Pair={...lower,firstNativeOrdinal:conditional.firstNativeOrdinal,observation:{...k,firstStartedAt:q.firstStartedAt,firstUrlSha256:q.firstUrlSha256,accept:q.accept,acceptLanguage:q.acceptLanguage,acceptEncoding:q.acceptEncoding,acceptCharset:q.acceptCharset,varyNames:q.varyNames}};
  const second:Pair={...lower,firstNativeOrdinal:1,secondNativeOrdinal:conditional.firstNativeOrdinal,observation:{...k,firstStartedAt:'2026-01-01T00:00:00.000000Z',secondStartedAt:q.firstStartedAt,secondUrlSha256:q.firstUrlSha256,lowerDerivedUrlSha256:q.firstUrlSha256,accept:q.accept,acceptLanguage:q.acceptLanguage,acceptEncoding:q.acceptEncoding,acceptCharset:q.acceptCharset,varyNames:q.varyNames}};
  for(const ps of [[conditional,first],[first,conditional],[conditional,second],[second,conditional]]){const f1=await rebind(f,ps);expect(await verifiedReceipt(parseReceipt(await receiptOf(f1),w,p))).toBeTruthy()}
  const repeatSame:Pair={...first,firstNativeOrdinal:conditional.secondNativeOrdinal,observation:{...first.observation!,firstStartedAt:q.secondStartedAt,firstUrlSha256:q.secondUrlSha256}};
  const wrong=[repeatSame,{...first,observation:{...first.observation!,firstUrlSha256:hex(55)}},{...first,observation:{...first.observation!,firstStartedAt:'2026-01-01T00:00:00.000000Z'}},{...first,observation:{...first.observation!,accept:'SINGLE_LITERAL_MATCH'}},{...first,observation:{...first.observation!,accept:'SINGLE_LITERAL_MATCH',varyNames:['accept']}}] as Pair[];
  for(const other of wrong)for(const ps of [[conditional,other],[other,conditional]]){const f1=await rebind(f,ps);const r=await receiptOf(f1);expect(()=>parseReceipt(r,w,p)).toThrow()}
  const unavailable:Pair={family:'LOWERCASE_REDIRECT',firstNativeOrdinal:conditional.secondNativeOrdinal,secondNativeOrdinal:9,outcome:'UNAVAILABLE_VALIDATORS',observation:null};
  expect(await inspectFile(new Blob([JSON.stringify(await rebind(f,[conditional,unavailable]))]),origin)).toBeTruthy();
 });
 it('all unavailable, 50 coherent max pairs, family caps and exact manifest size/digest',async()=>{
  const f=fixture(),p0=f.pairs[0]!,p1=f.pairs[1]!,u:Pair={family:'CONDITIONAL_GET',firstNativeOrdinal:1,secondNativeOrdinal:2,outcome:'UNAVAILABLE_BODY',observation:null};
  const all=await rebind(f,[u],2);expect(await verifiedReceipt(parseReceipt(await receiptOf(all),w,p))).toBeTruthy();expect(all.counts.retainedPairCount).toBe(0);
  const vary={accept:'SINGLE_LITERAL_MATCH',acceptLanguage:'SINGLE_LITERAL_MATCH',acceptEncoding:'SINGLE_LITERAL_MATCH',acceptCharset:'SINGLE_LITERAL_MATCH',varyNames:['accept','accept-charset','accept-encoding','accept-language']};
  const pairs=Array.from({length:50},(_,i)=>({...i<25?p0:p1,firstNativeOrdinal:1901+2*i,secondNativeOrdinal:1902+2*i,observation:{...(i<25?p0:p1).observation,...vary}} as Pair));
  const max=await rebind(f,pairs,2000),r=await receiptOf(max);expect(r.fileBytes).toBeLessThan(MAX_FILE);expect(r.manifestFileBytes).toBeLessThan(8193);expect(await verifiedReceipt(parseReceipt(r,w,p))).toEqual(r);
  expect(()=>parseMaskedFile({...max,manifestFileBytes:max.manifestFileBytes+1})).toThrow();await expect(verifyManifest({...max,manifestFileSha256:hex(99)})).rejects.toThrow();
  const tooMany=await rebind(f,[...pairs,{...u,firstNativeOrdinal:1,secondNativeOrdinal:2}],2000);expect(()=>parseMaskedFile(tooMany)).toThrow();
  const overFamily=await rebind(f,[...pairs.slice(0,25),{...u,firstNativeOrdinal:1,secondNativeOrdinal:2}],2000);expect(()=>parseMaskedFile(overFamily)).toThrow();
  const duplicate=await rebind(f,[...pairs.slice(0,24),{...p0,firstNativeOrdinal:pairs[0]!.firstNativeOrdinal,secondNativeOrdinal:1+1902} as Pair],2000);expect(()=>parseMaskedFile(duplicate)).toThrow();
 });
 it('receipt projections, wrong digests, exact 29/28 shapes, strict current preview and confirm interval',async()=>{
  const f=fixture(),preview=await previewOf(f),r=preview.receipt,run=runOf(preview),summary=importSummaryOf(run);
  expect(Object.keys(r).length).toBe(29);expect(Object.keys(summary.receipt).length).toBe(28);expect(Object.keys(summary.receipt)).not.toContain('pairs');expect(parseReceiptSummary(summary.receipt,w,p)).toEqual(summary.receipt);
  expect(()=>parseReceiptSummary({...summary.receipt,pairs:[]},w,p)).toThrow();expect(()=>parseReceipt(r,w,x(99))).toThrow();expect(()=>parseReceipt({...r,fileBytes:r.fileBytes+1},w,p)).toThrow();
  for(const field of ['fileSha256','bindingSha256','declarationSha256','normalizedSha256','manifestFileSha256'] as const){const wrong={...r,[field]:hex(55)};if(field==='manifestFileSha256'){wrong.declarationSha256=await declarationSha(wrong);const newFile={...f,manifestFileSha256:hex(55)};wrong.fileSha256=await digest(buf(JSON.stringify(newFile)))}if(field!=='normalizedSha256')wrong.normalizedSha256=await normalizedSha(wrong);await expect(verifiedReceipt(parseReceipt(wrong,w,p))).rejects.toThrow()}
  for(const wrong of [{...preview,expiresAt:'2026-01-03T00:15:00.123457Z'},{...preview,previewHash:hex(9)},{...preview,configVersionId:x(99)},{...preview,projectId:x(99)}])await expect(parsePreview(wrong,w,p,actor)).rejects.toThrow();
  const parsedFuture={...r,parsedAt:'2026-01-03T00:00:00.123457Z'};parsedFuture.normalizedSha256=await normalizedSha(parsedFuture);
  await expect(parsePreview({...preview,receipt:parsedFuture,previewHash:await hashTokens(['har-http-comparison-preview-v1',w,p,c,CATALOG,actor,pid,at,expiry,parsedFuture.normalizedSha256])},w,p,actor)).rejects.toThrow();
  expect(await parseImport(run,w,p,undefined,preview)).toEqual(run);
  for(const wrong of [{...run,createdAt:'2026-01-03T00:00:00.123455Z'},{...run,createdAt:expiry},{...run,importId:pid},{...run,status:'DRAFT'},{...run,previewHash:hex(22)}])await expect(parseImport(wrong,w,p,undefined,preview)).rejects.toThrow();
  expect(await parseImports({items:[summary],total:1},w,p)).toEqual({items:[summary],total:1});
  const impossible={...summary,receipt:{...summary.receipt,nativeEntriesCount:2}};impossible.receipt.declarationSha256=await declarationSha(impossible.receipt);await expect(parseImports({items:[impossible],total:1},w,p)).rejects.toThrow();
 });
 it('historical full read uses only exposed frozen fields, no current origin or owner preview request',async()=>{
  const f={...fixture(),expectedOriginSha256:await originSha('https://historical.example.com')},preview=await previewOf(f,x(99)),run=runOf(preview),summary=importSummaryOf(run),old=globalThis.fetch;let calls=0;
  globalThis.fetch=async(url,init)=>{calls++;expect(url).toBe(path+'/'+iid);expect(init?.method??'GET').toBe('GET');return response(run)};
  try{expect(await getImport(w,p,summary,signal())).toEqual(run);for(const s of [{...summary,previewHash:hex(8)},{...summary,receipt:{...summary.receipt,expectedOriginSha256:await originSha(origin)}},{...summary,receipt:{...summary.receipt,normalizedSha256:hex(33)}}])await expect(getImport(w,p,s,signal())).rejects.toThrow();expect(calls).toBe(4)}finally{globalThis.fetch=old}
  expect(await parseImport({...run,createdAt:'2026-01-04T00:00:00.000000Z'},w,p)).toBeTruthy(); // historical expiry not exposed, no invented TTL
  await expect(parseImport({...run,createdAt:'2025-01-01T00:00:00.000000Z'},w,p)).rejects.toThrow();
 });
 it('history order and dedup by frozen source file/native digest, not by manifest alone',async()=>{
  const f=fixture(),r1=runOf(await previewOf(f)),s1=importSummaryOf(r1);
  const f2={...f,nativeFileSha256:hex(909)},pre2=await previewOf(f2);pre2.previewId=x(8);pre2.receipt.receiptId=x(8);pre2.receipt.normalizedSha256=await normalizedSha(pre2.receipt);pre2.previewHash=await hashTokens(['har-http-comparison-preview-v1',w,p,c,CATALOG,actor,x(8),at,expiry,pre2.receipt.normalizedSha256]);
  const r2={...runOf(pre2),importId:x(9)},s2=importSummaryOf(r2);
  expect((await parseImports({items:[s1,s2],total:2},w,p)).total).toBe(2); // same manifest, separate native and masked bytes
  for(const q of [[s2,s1],[s1,s1],[s1,{...s2,receipt:{...s2.receipt,fileSha256:s1.receipt.fileSha256}}],[s1,{...s2,receipt:{...s2.receipt,nativeFileSha256:s1.receipt.nativeFileSha256}}]])await expect(parseImports({items:q,total:2},w,p)).rejects.toThrow();
  await expect(parseImports({items:[s1],total:2},w,p)).rejects.toThrow();
 });
 it('pending ref only, exact scope and recovery survives remount/config rotation; no raw or file storage',async()=>{
  const preview=await previewOf(fixture(),x(99)),run=runOf(preview),key='fixture-v081-pending-0001',old=globalThis.fetch,{storage,map}=scopedStorage(),saved=savePending(storage,w,p,actor,preview,key);
  expect(map.size).toBe(1);expect(JSON.parse([...map.values()][0]!)).toEqual({previewId:pid,previewHash:preview.previewHash,key});
  expect(readPending(storage,w,p,actor)).toEqual(saved);expect(readPending(storage,w,p,'other')).toBeNull();expect(readPending(storage,x(88),p,actor)).toBeNull();expect(readPending(storage,w,x(88),actor)).toBeNull();
  expect(()=>savePending(storage,w,x(88),actor,preview,'fixture-unsafe-other')).toThrow();expect(()=>clearPending(storage,w,p,actor,{...saved,key:'fixture-wrong-key-0001'})).toThrow();
  const currentNewOrigin='https://new.example.com';expect(projectOrigin(currentNewOrigin)).not.toBe(origin);
  const requests:string[]=[];globalThis.fetch=async(url,init)=>{requests.push(String(url));if(url===path.replace(/imports$/,'import-previews')+'/'+pid)return response(preview);if(url==='/api/v1/csrf')return Response.json({headerName:'X-CSRF-Token',parameterName:'_csrf',token:'synthetic'});expect(url).toBe(path);expect(init?.method).toBe('POST');expect(new Headers(init?.headers).get('idempotency-key')).toBe(key);expect(JSON.parse(String(init?.body))).toEqual({previewId:pid,previewHash:preview.previewHash,confirmImport:true});return response(run,201)};
  try{const exact=await getPreview(w,p,saved.previewId,actor,signal());expect(exact.configVersionId).toBe(x(99));expect(exact.previewHash).toBe(saved.previewHash);expect(await commitImport(w,p,saved,signal(),exact)).toEqual(run);expect(requests).toEqual([path.replace(/imports$/,'import-previews')+'/'+pid,'/api/v1/csrf',path]);clearPending(storage,w,p,actor,saved);expect(readPending(storage,w,p,actor)).toBeNull()}finally{globalThis.fetch=old}
  savePending(storage,w,p,actor,preview,key);const k=[...map.keys()][0]!;for(const raw of ['',JSON.stringify({previewId:pid,previewHash:preview.previewHash,key,raw:'private'}),'{"previewId":"'+pid+'","previewHash":"'+preview.previewHash+'","key":"'+key+'","key":"'+key+'"}']){map.set(k,raw);expect(()=>readPending(storage,w,p,actor)).toThrow()}
  expect(()=>savePending({getItem:()=>null,setItem:()=>{}} as unknown as Storage,w,p,actor,preview,key)).toThrow();
 });
 it('exact no-import rejection only from confirmed scoped POST409; strict problem codes/ordinal/wire parser',()=>{
  const code='HAR_HTTP_COMPARISON_PREVIEW_EXPIRED',problem={type:'about:blank',title:'Conflict',status:409,detail:'HAR HTTP comparison import conflict',code,ordinal:null};
  expect(validProblem(problem,409)).toBe(true);expect(validProblem({...problem,ordinal:1},409)).toBe(false);expect(validProblem({...problem,detail:'raw private'},409)).toBe(false);
  const report={type:'about:blank',title:'Bad Request',status:400,detail:'HAR HTTP comparison import request rejected',code:'INVALID_HAR_HTTP_COMPARISON_REPORT',ordinal:50};expect(validProblem(report,400)).toBe(true);expect(validProblem({...report,ordinal:51},400)).toBe(false);expect(validProblem({...report,code:'INVALID_HAR_HTTP_COMPARISON_SCOPE'},400)).toBe(false);
  expect(definiteNoImport(new ApiError(409,code,{method:'POST',path},true),p)).toBe(true);
  for(const e of [new ApiError(409,code,{method:'GET',path},true),new ApiError(409,code,{method:'POST',path},false),new ApiError(503,code,{method:'POST',path},true),new ApiError(409,code,{method:'POST',path:path+'/alias'},true),new ApiError(403,code,{method:'POST',path},true)])expect(definiteNoImport(e,p)).toBe(false);
  for(const raw of ['{"a":1,"a":1}','{"a":1,"\\u0061":1}','{"a":1.0}','{"a":1e0}','{"a":-0}','{"a":01}','{"a":"\\ud800"}','\ufeff{"a":1}'])expect(()=>parseStrictResponse(raw)).toThrow();
 });
 it('rendered report exposes only typed observations/counts + caveats, never protocol commitments',async()=>{
  const f=fixture(),r=await receiptOf(f),html=renderToStaticMarkup(createElement(ReceiptView,{receipt:r}));
  for(const phrase of ['Сохранённые данные владельца, подлинность не подтверждена','304 и размер тела — сведения отчёта, а не проверка передачи по сети','Сравнение регистра не подтверждает canonical или эквивалентность содержимого','Пара №1','заявленный HTTP-статус 304','Наблюдение недоступно','Оценка по этому источнику пока не предусмотрена'])expect(html).toContain(phrase);
  for(const hash of JSON.stringify(r).match(/[0-9a-f]{64}/g)??[])expect(html).not.toContain(hash);
  for(const v of ['https://example.com','href=','copy','PASS','FAIL','SINGLE_LITERAL_MATCH','UNAVAILABLE_HEADERS'])expect(html).not.toContain(v);
  const masked=await rebind(f,[{family:'CONDITIONAL_GET',firstNativeOrdinal:1,secondNativeOrdinal:2,outcome:'UNAVAILABLE_ENTRY',observation:null}],2),html2=renderToStaticMarkup(createElement(ReceiptView,{receipt:await receiptOf(masked)}));expect(html2).toContain('Все наблюдения недоступны; это не подтверждает отсутствие проблемы или результат проверки.');expect(html2).not.toContain('HTTP-статус');
 });
});
