import {ApiError,fetchJson,postJson,type JsonResponsePolicy} from './api';
import {projectOrigin as browserOrigin,digest} from './browserComparison';

// Source-only owner import. Protocol commitments are never audit evidence or proof of raw preimages.
export const MAX_FILE=65536, CATALOG='2026-12-23-v1' as const, SOURCE='HAR_HTTP_COMPARISON_OWNER' as const, SOURCE_VERSION='owner-upload-v1' as const, REVISION='devtools-har-1.2-http-comparison-v1' as const, BINDING='har-http-comparison-binding-v1' as const, ADAPTER='har-http-comparison-offline-v1' as const, SCHEMA='har-http-comparison-owner-file-v1' as const, MANIFEST_SCHEMA='har-http-comparison-pairs-v1' as const;
export const consentKeys=['alreadyHeldNativeReport','authorizedProjectScope','noPersonalSecretsOrRestrictedData','acknowledgeUnverifiedAndNoCoverage'] as const;
export type Consent=Record<typeof consentKeys[number],true>;
const families=['CONDITIONAL_GET','LOWERCASE_REDIRECT'] as const;
const unavailable=['UNAVAILABLE_ENTRY','UNAVAILABLE_SCOPE','UNAVAILABLE_TIME','UNAVAILABLE_HEADERS','UNAVAILABLE_REPRESENTATION','UNAVAILABLE_STATUS','UNAVAILABLE_REDIRECT','UNAVAILABLE_VALIDATORS','UNAVAILABLE_BODY'] as const;
const retained=['CONDITIONAL_304_REPORTED','CONDITIONAL_200_REPORTED','LOWERCASE_301_REPORTED','LOWERCASE_BOTH_200_REPORTED'] as const;
export type Family=typeof families[number];
export type Unavailable=typeof unavailable[number];
export type Outcome=Unavailable|typeof retained[number];
type Relation='BOTH_ABSENT'|'SINGLE_LITERAL_MATCH';
const relations=['BOTH_ABSENT','SINGLE_LITERAL_MATCH'] as const;
const varyOptions=['accept','accept-charset','accept-encoding','accept-language'] as const;
type VaryName=typeof varyOptions[number];
const varyFields={accept:'accept','accept-charset':'acceptCharset','accept-encoding':'acceptEncoding','accept-language':'acceptLanguage'} as const;
type CommonObservation={firstStartedAt:string;secondStartedAt:string;firstUrlSha256:string;secondUrlSha256:string;firstStatus:200|301;secondStatus:200|304;accept:Relation;acceptLanguage:Relation;acceptEncoding:Relation;acceptCharset:Relation;varyNames:VaryName[]};
type ConditionalBase=Omit<CommonObservation,'firstStatus'|'secondStatus'>&{firstStatus:200;baselineEtag:'SINGLE_VALID_STRONG';baselineLastModified:'SINGLE_VALID_IMF_FIXDATE';repeatIfNoneMatch:'SINGLE_LITERAL_MATCH';repeatIfModifiedSince:'SINGLE_LITERAL_MATCH'};
export type Conditional304Observation=ConditionalBase&{secondStatus:304;repeatEtag:'ABSENT'|'SINGLE_LITERAL_MATCH';repeatLastModified:'ABSENT'|'SINGLE_LITERAL_MATCH';repeatBodySize:'WRITER_REPORTED_ZERO_304'};
export type Conditional200Observation=ConditionalBase&{secondStatus:200;repeatEtag:'SINGLE_LITERAL_MATCH';repeatLastModified:'SINGLE_LITERAL_MATCH';repeatBodySize:'WRITER_REPORTED_POSITIVE_200'};
type LowerBase=Omit<CommonObservation,'firstStatus'|'secondStatus'>&{secondStatus:200;lowerDerivedUrlSha256:string};
export type Lower301Observation=LowerBase&{firstStatus:301;firstLocationState:'SINGLE_LITERAL_RESOLVED_TO_SECOND';firstResolvedLocationSha256:string};
export type Lower200Observation=LowerBase&{firstStatus:200;firstLocationState:'ABSENT';firstResolvedLocationSha256:null};
type Ordinals={firstNativeOrdinal:number;secondNativeOrdinal:number};
export type Pair=Ordinals&(
 {family:'CONDITIONAL_GET';outcome:'CONDITIONAL_304_REPORTED';observation:Conditional304Observation}
 |{family:'CONDITIONAL_GET';outcome:'CONDITIONAL_200_REPORTED';observation:Conditional200Observation}
 |{family:'LOWERCASE_REDIRECT';outcome:'LOWERCASE_301_REPORTED';observation:Lower301Observation}
 |{family:'LOWERCASE_REDIRECT';outcome:'LOWERCASE_BOTH_200_REPORTED';observation:Lower200Observation}
 |{family:'CONDITIONAL_GET';outcome:Unavailable;observation:null}
 |{family:'LOWERCASE_REDIRECT';outcome:Exclude<Unavailable,'UNAVAILABLE_BODY'>;observation:null});
export type Counts={declaredPairCount:number;conditionalPairCount:number;lowercasePairCount:number;retainedPairCount:number;unavailablePairCount:number;conditional304Count:number;conditional200Count:number;lowercase301Count:number;lowercaseBoth200Count:number};
type Meta={nativeHarVersion:'1.2';nativeFileSha256:string;nativeFileBytes:number;adapterRevision:typeof ADAPTER;creatorProduct:'WEBINSPECTOR_WEBKIT_537_36';manifestFileSha256:string;manifestFileBytes:number;nativeEntriesCount:number;counts:Counts};
export type MaskedFile=Meta&{schema:typeof SCHEMA;expectedOriginSha256:string;pairs:Pair[]};
export type ReceiptSummary=Meta&{receiptId:string;workspaceId:string;projectId:string;configVersionId:string;catalogVersionId:typeof CATALOG;expectedOriginSha256:string;source:typeof SOURCE;sourceVersion:typeof SOURCE_VERSION;normalizerRevision:typeof REVISION;bindingRevision:typeof BINDING;sourceTrust:'OWNER_UPLOADED_UNVERIFIED';authorizesMetricPass:false;populationCoverageKnown:false;parsedAt:string;fileSha256:string;fileBytes:number;bindingSha256:string;declarationSha256:string;normalizedSha256:string};
export type Receipt=ReceiptSummary&{pairs:Pair[]};
export type Preview={previewId:string;previewHash:string;projectId:string;configVersionId:string;createdAt:string;expiresAt:string;receipt:Receipt};
export type ImportSummary={importId:string;previewId:string;previewHash:string;projectId:string;configVersionId:string;createdAt:string;status:'COMMITTED';receipt:ReceiptSummary};
export type ImportRun=Omit<ImportSummary,'receipt'>&{receipt:Receipt};
export type Pending={previewId:string;previewHash:string;key:string};
export type FileDescriptor={sha256:string;bytes:number};
const metadataKeys=['nativeHarVersion','nativeFileSha256','nativeFileBytes','adapterRevision','creatorProduct','manifestFileSha256','manifestFileBytes','nativeEntriesCount','counts'] as const;
const fileKeys=['schema','adapterRevision','nativeFileSha256','nativeFileBytes','nativeHarVersion','creatorProduct','expectedOriginSha256','manifestFileSha256','manifestFileBytes','nativeEntriesCount','counts','pairs'] as const;
const receiptKeys=['receiptId','workspaceId','projectId','configVersionId','catalogVersionId','expectedOriginSha256','source','sourceVersion','normalizerRevision','bindingRevision','sourceTrust','authorizesMetricPass','populationCoverageKnown','parsedAt','fileSha256','fileBytes','bindingSha256','declarationSha256','normalizedSha256',...metadataKeys,'pairs'] as const;
const previewKeys=['previewId','previewHash','projectId','configVersionId','createdAt','expiresAt','receipt'] as const;
const importKeys=['importId','previewId','previewHash','projectId','configVersionId','createdAt','status','receipt'] as const;
const countKeys=['declaredPairCount','conditionalPairCount','lowercasePairCount','retainedPairCount','unavailablePairCount','conditional304Count','conditional200Count','lowercase301Count','lowercaseBoth200Count'] as const;
const pairKeys=['family','firstNativeOrdinal','secondNativeOrdinal','outcome','observation'] as const;
const commonKeys=['firstStartedAt','secondStartedAt','firstUrlSha256','secondUrlSha256','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames'] as const;
const conditionalKeys=['baselineEtag','baselineLastModified','repeatIfNoneMatch','repeatIfModifiedSince','repeatEtag','repeatLastModified','repeatBodySize'] as const;
const lowerKeys=['lowerDerivedUrlSha256','firstLocationState','firstResolvedLocationSha256'] as const;
const invalid=()=>new Error('Некорректный маскированный файл или ответ импорта HAR HTTP Comparison');
const empty='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';
function obj(v:unknown,keys:readonly string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function str(v:unknown){if(typeof v!=='string')throw invalid();return v}
function uuid(v:unknown){const s=str(v);if(s.length!==36||!/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(s))throw invalid();return s}
function sha(v:unknown){const s=str(v);if(s.length!==64||!/^[a-f0-9]{64}$/.test(s))throw invalid();return s}
function nonemptySha(v:unknown){const s=sha(v);if(s===empty)throw invalid();return s}
function int(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function exact<T extends string|boolean|number>(v:unknown,e:T):T{if(v!==e||Object.is(v,-0))throw invalid();return e}
function arr<T>(v:unknown,min:number,max:number,parse:(x:unknown,i:number)=>T):T[]{if(!Array.isArray(v)||v.length<min||v.length>max)throw invalid();return v.map(parse)}
function instant(v:unknown){const s=str(v);if(s.length!==27||!/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d\.\d{6}Z$/.test(s)||Number(s.slice(0,4))<1970||!Number.isFinite(Date.parse(s))||new Date(s).toISOString().slice(0,19)!==s.slice(0,19))throw invalid();return s}
const micros=(s:string)=>BigInt(Date.parse(s.slice(0,19)+'Z'))*1000n+BigInt(s.slice(20,26));
const nativeInstant=(v:unknown)=>{const s=instant(v);if(s.slice(23,26)!=='000')throw invalid();return s};
function enumValue<T extends string>(v:unknown,values:readonly T[]):T{if(typeof v!=='string'||!values.includes(v as T))throw invalid();return v as T}
const eq=(a:unknown,b:unknown)=>JSON.stringify(a)===JSON.stringify(b);
function parseCounts(v:unknown):Counts{
 const o=obj(v,countKeys),declaredPairCount=int(o.declaredPairCount,1,50),conditionalPairCount=int(o.conditionalPairCount,0,25),lowercasePairCount=int(o.lowercasePairCount,0,25),retainedPairCount=int(o.retainedPairCount,0,50),unavailablePairCount=int(o.unavailablePairCount,0,50),conditional304Count=int(o.conditional304Count,0,25),conditional200Count=int(o.conditional200Count,0,25),lowercase301Count=int(o.lowercase301Count,0,25),lowercaseBoth200Count=int(o.lowercaseBoth200Count,0,25);
 if(declaredPairCount!==conditionalPairCount+lowercasePairCount||declaredPairCount!==retainedPairCount+unavailablePairCount||retainedPairCount!==conditional304Count+conditional200Count+lowercase301Count+lowercaseBoth200Count||conditional304Count+conditional200Count>conditionalPairCount||lowercase301Count+lowercaseBoth200Count>lowercasePairCount)throw invalid();
 return {declaredPairCount,conditionalPairCount,lowercasePairCount,retainedPairCount,unavailablePairCount,conditional304Count,conditional200Count,lowercase301Count,lowercaseBoth200Count};
}
function parseMeta(o:Record<string,unknown>):Meta{
 const nativeEntriesCount=int(o.nativeEntriesCount,2,2000),counts=parseCounts(o.counts);if(counts.conditionalPairCount*2>nativeEntriesCount||counts.lowercasePairCount*2>nativeEntriesCount)throw invalid();
 return {nativeHarVersion:exact(o.nativeHarVersion,'1.2'),nativeFileSha256:nonemptySha(o.nativeFileSha256),nativeFileBytes:int(o.nativeFileBytes,1,8388608),adapterRevision:exact(o.adapterRevision,ADAPTER),creatorProduct:exact(o.creatorProduct,'WEBINSPECTOR_WEBKIT_537_36'),manifestFileSha256:nonemptySha(o.manifestFileSha256),manifestFileBytes:int(o.manifestFileBytes,1,8192),nativeEntriesCount,counts};
}
function parseCommon(o:Record<string,unknown>,firstStatus:200|301,secondStatus:200|304){
 const firstStartedAt=nativeInstant(o.firstStartedAt),secondStartedAt=nativeInstant(o.secondStartedAt),delta=micros(secondStartedAt)-micros(firstStartedAt),firstUrlSha256=nonemptySha(o.firstUrlSha256),secondUrlSha256=nonemptySha(o.secondUrlSha256);
 if(delta<=0n||delta>600000000n||o.firstStatus!==firstStatus||o.secondStatus!==secondStatus)throw invalid();
 const accept=enumValue(o.accept,relations),acceptLanguage=enumValue(o.acceptLanguage,relations),acceptEncoding=enumValue(o.acceptEncoding,relations),acceptCharset=enumValue(o.acceptCharset,relations),varyNames=arr(o.varyNames,0,4,x=>enumValue(x,varyOptions)),relation={accept,acceptLanguage,acceptEncoding,acceptCharset};
 if(varyNames.some((x,i)=>relation[varyFields[x]]!=='SINGLE_LITERAL_MATCH'||i>0&&varyNames[i-1]!>=x))throw invalid();
 return {firstStartedAt,secondStartedAt,firstUrlSha256,secondUrlSha256,firstStatus,secondStatus,accept,acceptLanguage,acceptEncoding,acceptCharset,varyNames};
}
function parsePair(v:unknown,m:Meta):Pair{
 const p=obj(v,pairKeys),family=enumValue(p.family,families),firstNativeOrdinal=int(p.firstNativeOrdinal,1,m.nativeEntriesCount),secondNativeOrdinal=int(p.secondNativeOrdinal,1,m.nativeEntriesCount);
 if(firstNativeOrdinal>=secondNativeOrdinal)throw invalid();
 const base={family,firstNativeOrdinal,secondNativeOrdinal},outcome=enumValue(p.outcome,[...unavailable,...retained]);
 if((unavailable as readonly string[]).includes(outcome)){
  if(p.observation!==null||family==='LOWERCASE_REDIRECT'&&outcome==='UNAVAILABLE_BODY')throw invalid();
  return {...base,outcome,observation:null} as Pair; // family-specific unavailable exclusion checked above
 }
 if(family==='CONDITIONAL_GET'){
  if(outcome!=='CONDITIONAL_304_REPORTED'&&outcome!=='CONDITIONAL_200_REPORTED')throw invalid();
  const o=obj(p.observation,[...commonKeys,...conditionalKeys]),common=parseCommon(o,200,outcome==='CONDITIONAL_304_REPORTED'?304:200);
  if(common.firstUrlSha256!==common.secondUrlSha256)throw invalid();
  const firstStatus=200 as const,baselineEtag=exact(o.baselineEtag,'SINGLE_VALID_STRONG'),baselineLastModified=exact(o.baselineLastModified,'SINGLE_VALID_IMF_FIXDATE'),repeatIfNoneMatch=exact(o.repeatIfNoneMatch,'SINGLE_LITERAL_MATCH'),repeatIfModifiedSince=exact(o.repeatIfModifiedSince,'SINGLE_LITERAL_MATCH');
  const shared={...common,firstStatus,baselineEtag,baselineLastModified,repeatIfNoneMatch,repeatIfModifiedSince};
  if(outcome==='CONDITIONAL_304_REPORTED')return {...base,family,outcome,observation:{...shared,secondStatus:304,repeatEtag:enumValue(o.repeatEtag,['ABSENT','SINGLE_LITERAL_MATCH']),repeatLastModified:enumValue(o.repeatLastModified,['ABSENT','SINGLE_LITERAL_MATCH']),repeatBodySize:exact(o.repeatBodySize,'WRITER_REPORTED_ZERO_304')}};
  return {...base,family,outcome,observation:{...shared,secondStatus:200,repeatEtag:exact(o.repeatEtag,'SINGLE_LITERAL_MATCH'),repeatLastModified:exact(o.repeatLastModified,'SINGLE_LITERAL_MATCH'),repeatBodySize:exact(o.repeatBodySize,'WRITER_REPORTED_POSITIVE_200')}};
 }
 if(outcome!=='LOWERCASE_301_REPORTED'&&outcome!=='LOWERCASE_BOTH_200_REPORTED')throw invalid();
 const o=obj(p.observation,[...commonKeys,...lowerKeys]),common=parseCommon(o,outcome==='LOWERCASE_301_REPORTED'?301:200,200),lowerDerivedUrlSha256=nonemptySha(o.lowerDerivedUrlSha256);
 if(common.firstUrlSha256===common.secondUrlSha256||lowerDerivedUrlSha256!==common.secondUrlSha256)throw invalid();
 const shared={...common,secondStatus:200 as const,lowerDerivedUrlSha256};
 if(outcome==='LOWERCASE_301_REPORTED'){
  const firstResolvedLocationSha256=nonemptySha(o.firstResolvedLocationSha256);
  if(firstResolvedLocationSha256!==common.secondUrlSha256)throw invalid();
  return {...base,family,outcome,observation:{...shared,firstStatus:301,firstLocationState:exact(o.firstLocationState,'SINGLE_LITERAL_RESOLVED_TO_SECOND'),firstResolvedLocationSha256}};
 }
 if(o.firstResolvedLocationSha256!==null)throw invalid();
 return {...base,family,outcome,observation:{...shared,firstStatus:200,firstLocationState:exact(o.firstLocationState,'ABSENT'),firstResolvedLocationSha256:null}};
}
export function manifestProjection(pairs:Pair[]){return {schema:MANIFEST_SCHEMA,pairs:pairs.map(({family,firstNativeOrdinal,secondNativeOrdinal})=>({family,firstNativeOrdinal,secondNativeOrdinal}))}}
const encoder=new TextEncoder();
function manifestBytes(pairs:Pair[]){return encoder.encode(JSON.stringify(manifestProjection(pairs)))}
function parsePairs(v:unknown,m:Meta):Pair[]{
 const pairs=arr(v,m.counts.declaredPairCount,m.counts.declaredPairCount,x=>parsePair(x,m)),seen:Record<Family,Set<number>>={CONDITIONAL_GET:new Set(),LOWERCASE_REDIRECT:new Set()},observed=new Map<number,{family:Family;first:boolean;tuple:string}>();
 const c:Counts={declaredPairCount:pairs.length,conditionalPairCount:0,lowercasePairCount:0,retainedPairCount:0,unavailablePairCount:0,conditional304Count:0,conditional200Count:0,lowercase301Count:0,lowercaseBoth200Count:0};
 for(const pair of pairs){
  const f=pair.family; c[f==='CONDITIONAL_GET'?'conditionalPairCount':'lowercasePairCount']++;
  const o=pair.observation;
  for(const first of [true,false]){
   const ordinal=first?pair.firstNativeOrdinal:pair.secondNativeOrdinal;
   if(seen[f].has(ordinal))throw invalid();seen[f].add(ordinal);
   if(o!==null){
    const tuple=JSON.stringify([first?o.firstUrlSha256:o.secondUrlSha256,first?o.firstStartedAt:o.secondStartedAt,first?o.firstStatus:o.secondStatus,o.accept,o.acceptLanguage,o.acceptEncoding,o.acceptCharset,o.varyNames]),old=observed.get(ordinal);
    if(old&&(old.family===f||old.tuple!==tuple||!(f==='CONDITIONAL_GET'?first:old.first)))throw invalid();
    observed.set(ordinal,{family:f,first,tuple});
   }
  }
  if(o===null)c.unavailablePairCount++;else{c.retainedPairCount++;switch(pair.outcome){case 'CONDITIONAL_304_REPORTED':c.conditional304Count++;break;case 'CONDITIONAL_200_REPORTED':c.conditional200Count++;break;case 'LOWERCASE_301_REPORTED':c.lowercase301Count++;break;case 'LOWERCASE_BOTH_200_REPORTED':c.lowercaseBoth200Count++;break;}}
 }
 if(!eq(c,m.counts))throw invalid();
 const mb=manifestBytes(pairs);try{if(mb.byteLength!==m.manifestFileBytes||mb.byteLength>8192)throw invalid()}finally{mb.fill(0)}
 return pairs;
}
export function parseMaskedFile(v:unknown):MaskedFile{
 const o=obj(v,fileKeys),m=parseMeta(o),pairs=parsePairs(o.pairs,m);
 return {schema:exact(o.schema,SCHEMA),adapterRevision:m.adapterRevision,nativeFileSha256:m.nativeFileSha256,nativeFileBytes:m.nativeFileBytes,nativeHarVersion:m.nativeHarVersion,creatorProduct:m.creatorProduct,expectedOriginSha256:nonemptySha(o.expectedOriginSha256),manifestFileSha256:m.manifestFileSha256,manifestFileBytes:m.manifestFileBytes,nativeEntriesCount:m.nativeEntriesCount,counts:m.counts,pairs};
}
export function parseCanonicalFile(bytes:ArrayBuffer):MaskedFile{
 if(bytes.byteLength<1||bytes.byteLength>MAX_FILE)throw invalid();let raw='';try{raw=new TextDecoder('utf-8',{fatal:true,ignoreBOM:true}).decode(bytes)}catch{throw invalid()}if(!/^[!-~]+$/.test(raw)||raw.includes('\\'))throw invalid();
 let i=0,tokens=0;const stack:string[]=[];while(i<raw.length){const c=raw[i]!;if(c===':'||c===','){i++;continue}if(++tokens>4000)throw invalid();if(c==='{'||c==='['){stack.push(c);if(stack.length>6)throw invalid();i++;continue}if(c==='}'||c===']'){if(stack.pop()!==(c==='}'?'{':'['))throw invalid();i++;continue}if(c==='"'){const end=raw.indexOf('"',i+1);if(end<0||end-i-1>(raw[end+1]===':'?64:128))throw invalid();i=end+1;continue}const m=/^(?:0|[1-9]\d{0,11}|true|false|null)/.exec(raw.slice(i,i+12));if(!m)throw invalid();i+=m[0].length}
 if(stack.length)throw invalid();let parsed:MaskedFile;try{parsed=parseMaskedFile(JSON.parse(raw))}catch{throw invalid()}if(JSON.stringify(parsed)!==raw)throw invalid();return parsed;
}
function parseSummary(v:unknown,w:string,p:string,full:boolean):ReceiptSummary{
 const o=obj(v,full?receiptKeys:receiptKeys.filter(k=>k!=='pairs')),m=parseMeta(o);if(o.workspaceId!==uuid(w)||o.projectId!==uuid(p))throw invalid();
 return {receiptId:uuid(o.receiptId),workspaceId:w,projectId:p,configVersionId:uuid(o.configVersionId),catalogVersionId:exact(o.catalogVersionId,CATALOG),expectedOriginSha256:nonemptySha(o.expectedOriginSha256),source:exact(o.source,SOURCE),sourceVersion:exact(o.sourceVersion,SOURCE_VERSION),normalizerRevision:exact(o.normalizerRevision,REVISION),bindingRevision:exact(o.bindingRevision,BINDING),sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),authorizesMetricPass:exact(o.authorizesMetricPass,false),populationCoverageKnown:exact(o.populationCoverageKnown,false),parsedAt:instant(o.parsedAt),fileSha256:nonemptySha(o.fileSha256),fileBytes:int(o.fileBytes,1,MAX_FILE),bindingSha256:sha(o.bindingSha256),declarationSha256:sha(o.declarationSha256),normalizedSha256:sha(o.normalizedSha256),...m};
}
export function parseReceiptSummary(v:unknown,w:string,p:string){return parseSummary(v,w,p,false)}
export function parseReceipt(v:unknown,w:string,p:string):Receipt{
 const r=parseSummary(v,w,p,true),pairs=parsePairs((v as Record<string,unknown>).pairs,r),full={...r,pairs},projected=encoder.encode(JSON.stringify(fileProjection(full)));
 try{parseCanonicalFile(projected.buffer as ArrayBuffer);if(projected.byteLength!==r.fileBytes)throw invalid()}finally{projected.fill(0)}return full;
}
type Token=string|number|boolean|null;
export async function hashTokens(tokens:Token[]){let text='';for(const t of tokens){if(t===null){text+='N';continue}const v=typeof t==='boolean'?(t?'1':'0'):String(t);text+='V'+encoder.encode(v).length+':'+v}const b=encoder.encode(text);try{return await digest(b)}finally{b.fill(0);text=''}}
function tokens(v:unknown):Token[]{if(v===null||typeof v==='string'||typeof v==='boolean'||typeof v==='number')return [v];if(Array.isArray(v))return [v.length,...v.flatMap(tokens)];if(v&&typeof v==='object')return ['1',...Object.values(v).flatMap(tokens)];throw invalid()}
export function bindingSha(r:ReceiptSummary){return hashTokens([BINDING,r.workspaceId,r.projectId,r.configVersionId,r.catalogVersionId,r.expectedOriginSha256,r.source,r.sourceVersion,r.normalizerRevision,r.bindingRevision,r.adapterRevision])}
export function declarationSha(r:ReceiptSummary){return hashTokens(['har-http-comparison-declaration-v1',true,true,true,true,r.nativeHarVersion,r.nativeFileSha256,r.nativeFileBytes,r.adapterRevision,r.creatorProduct,r.manifestFileSha256,r.manifestFileBytes,r.nativeEntriesCount])}
export function normalizedSha(r:Receipt){return hashTokens(['har-http-comparison-receipt-v1',...receiptKeys.filter(k=>k!=='normalizedSha256').flatMap(k=>tokens(r[k]))])}
export async function verifyReceiptSummary(r:ReceiptSummary){if(await bindingSha(r)!==r.bindingSha256||await declarationSha(r)!==r.declarationSha256)throw invalid()}
export async function verifyManifest(f:Pick<MaskedFile,'pairs'|'manifestFileBytes'|'manifestFileSha256'>){const bytes=manifestBytes(f.pairs);try{if(bytes.byteLength!==f.manifestFileBytes||await digest(bytes)!==f.manifestFileSha256)throw invalid()}finally{bytes.fill(0)}}
export async function verifiedReceipt(r:Receipt){
 await verifyReceiptSummary(r);await verifyManifest(r);if(await normalizedSha(r)!==r.normalizedSha256)throw invalid();const bytes=encoder.encode(JSON.stringify(fileProjection(r)));try{if(bytes.byteLength!==r.fileBytes||await digest(bytes)!==r.fileSha256)throw invalid()}finally{bytes.fill(0)}return r;
}
function checkFile(f:Blob){if(f.size<1||f.size>MAX_FILE)throw invalid()}
function base64(bytes:ArrayBuffer){const a=new Uint8Array(bytes),chunks:string[]=[];for(let i=0;i<a.length;i+=8192)chunks.push(String.fromCharCode(...a.subarray(i,i+8192)));return btoa(chunks.join(''))}
export function projectOrigin(siteUrl:string){try{return browserOrigin(siteUrl)}catch{throw invalid()}}
export function originSha(origin:string){return digest(encoder.encode(origin))}
export async function inspectFile(f:Blob,origin?:string):Promise<FileDescriptor>{
 checkFile(f);const bytes=await f.arrayBuffer();try{if(bytes.byteLength!==f.size)throw invalid();const file=parseCanonicalFile(bytes);if(origin!==undefined&&(projectOrigin(origin)!==origin||file.expectedOriginSha256!==await originSha(origin)))throw invalid();await verifyManifest(file);return {sha256:await digest(bytes),bytes:bytes.byteLength}}finally{new Uint8Array(bytes).fill(0)}
}

// Reject duplicate wire response keys and noncanonical numeric tokens before JSON.parse hides them.
export function parseStrictResponse(raw:string):unknown{
 if(raw.length>1048576||raw.charCodeAt(0)===0xfeff)throw invalid();
 let i=0,nodes=0;
 function white(){while(i<raw.length&&' \t\r\n'.includes(raw[i]!))i++}
 function string(){const start=i;if(raw[i++]!=='"')throw invalid();while(i<raw.length){const c=raw[i++]!;if(c==='"'){const value:unknown=JSON.parse(raw.slice(start,i));if(typeof value!=='string'||value.length>128||/[\u0000-\u001f]/.test(value)||/[\ud800-\udfff]/u.test(value))throw invalid();return value}if(c==='\\'){if(i>=raw.length)throw invalid();i++}else if(c.charCodeAt(0)<32)throw invalid()}throw invalid()}
 function value(depth:number){white();if(depth>12||++nodes>30000)throw invalid();const c=raw[i];if(c==='{'){i++;white();const keys=new Set<string>();if(raw[i]==='}'){i++;return}for(;;){white();const k=string();if(k.length>64||keys.has(k))throw invalid();keys.add(k);white();if(raw[i++]!==':')throw invalid();value(depth+1);white();const sep=raw[i++];if(sep==='}')return;if(sep!==',')throw invalid()}}else if(c==='['){i++;white();if(raw[i]===']'){i++;return}for(;;){value(depth+1);white();const sep=raw[i++];if(sep===']')return;if(sep!==',')throw invalid()}}else if(c==='"'){string()}else{const token=/^(?:0|[1-9]\d{0,11}|true|false|null)/.exec(raw.slice(i,i+12));if(!token)throw invalid();i+=token[0].length}}
 try{value(0);white();if(i!==raw.length)throw invalid();return JSON.parse(raw)}catch{throw invalid()}
}

function nativeBefore(r:Receipt,at:string){return r.pairs.every(p=>p.observation===null||p.observation.firstStartedAt<=at&&p.observation.secondStartedAt<=at)}
const errors:Record<number,{title:string;detail:string;codes:string[]}>={
400:{title:'Bad Request',detail:'HAR HTTP comparison import request rejected',codes:['INVALID_HAR_HTTP_COMPARISON_REPORT','INVALID_HAR_HTTP_COMPARISON_SCOPE','INVALID_HAR_HTTP_COMPARISON_FORMAT','INVALID_HAR_HTTP_COMPARISON_CONFIRMATION','INVALID_HAR_HTTP_COMPARISON_HEADERS']},
404:{title:'Not Found',detail:'HAR HTTP comparison import resource not found',codes:['PROJECT_NOT_FOUND','HAR_HTTP_COMPARISON_PREVIEW_NOT_FOUND','HAR_HTTP_COMPARISON_IMPORT_NOT_FOUND']},
409:{title:'Conflict',detail:'HAR HTTP comparison import conflict',codes:['HAR_HTTP_COMPARISON_CONFIG_STALE','HAR_HTTP_COMPARISON_PREVIEW_EXPIRED','HAR_HTTP_COMPARISON_PREVIEW_MISMATCH','HAR_HTTP_COMPARISON_PREVIEW_USED','HAR_HTTP_COMPARISON_DUPLICATE_REPORT','HAR_HTTP_COMPARISON_PREVIEW_LIMIT','HAR_HTTP_COMPARISON_IMPORT_LIMIT','IDEMPOTENCY_CONFLICT']},
413:{title:'Payload Too Large',detail:'HAR HTTP comparison file size limit exceeded',codes:['HAR_HTTP_COMPARISON_FILE_LIMIT']},
415:{title:'Unsupported Media Type',detail:'HAR HTTP comparison import media unsupported',codes:['HAR_HTTP_COMPARISON_MEDIA_UNSUPPORTED']},
429:{title:'Too Many Requests',detail:'HAR HTTP comparison preview rate limit exceeded',codes:['HAR_HTTP_COMPARISON_PREVIEW_RATE_LIMIT']},
500:{title:'Internal Server Error',detail:'HAR HTTP comparison import integrity error',codes:['INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE']},
503:{title:'Service Unavailable',detail:'HAR HTTP comparison import temporarily unavailable',codes:['SERVICE_UNAVAILABLE']}
};
export function validProblem(v:unknown,status:number){try{const o=obj(v,['type','title','status','detail','code','ordinal']),e=errors[status];if(!e||o.type!=='about:blank'||o.title!==e.title||o.detail!==e.detail||o.status!==status||typeof o.code!=='string'||!e.codes.includes(o.code))return false;const ordinal=o.ordinal===null?null:int(o.ordinal,1,50);return ordinal===null||status===400&&['INVALID_HAR_HTTP_COMPARISON_REPORT','INVALID_HAR_HTTP_COMPARISON_FORMAT'].includes(o.code)}catch{return false}}
const policy=(expectedStatus:number):JsonResponsePolicy=>({expectedStatus,problem:validProblem,parseBody:parseStrictResponse});
const prefix=(p:string)=>'/api/v1/projects/'+uuid(p),previews=(p:string)=>prefix(p)+'/har-http-comparison-import-previews',imports=(p:string)=>prefix(p)+'/har-http-comparison-imports';
export async function parsePreview(v:unknown,w:string,p:string,actor:string):Promise<Preview>{const o=obj(v,previewKeys),createdAt=instant(o.createdAt),expiresAt=instant(o.expiresAt),receipt=await verifiedReceipt(parseReceipt(o.receipt,w,p)),previewHash=sha(o.previewHash),previewId=uuid(o.previewId),configVersionId=uuid(o.configVersionId);if(o.projectId!==p||configVersionId!==receipt.configVersionId||previewId!==receipt.receiptId||!nativeBefore(receipt,createdAt)||micros(expiresAt)-micros(createdAt)!==900000000n||micros(receipt.parsedAt)>micros(createdAt))throw invalid();if(await hashTokens(['har-http-comparison-preview-v1',w,p,configVersionId,receipt.catalogVersionId,actor,previewId,createdAt,expiresAt,receipt.normalizedSha256])!==previewHash)throw invalid();return {previewId,previewHash,projectId:p,configVersionId,createdAt,expiresAt,receipt}}
function parseImportEnvelope(v:unknown,w:string,p:string,full:boolean):ImportSummary{const o=obj(v,importKeys),receipt=parseSummary(o.receipt,w,p,full),importId=uuid(o.importId),previewId=uuid(o.previewId),previewHash=sha(o.previewHash),configVersionId=uuid(o.configVersionId),createdAt=instant(o.createdAt);if(o.projectId!==p||o.status!=='COMMITTED'||configVersionId!==receipt.configVersionId||previewId!==receipt.receiptId||importId===previewId||micros(receipt.parsedAt)>micros(createdAt))throw invalid();return {importId,previewId,previewHash,projectId:p,configVersionId,createdAt,status:'COMMITTED',receipt}}
export function importSummaryOf(run:ImportRun):ImportSummary{const {pairs:_,...receipt}=run.receipt;return {...run,receipt}}
export async function parseImport(v:unknown,w:string,p:string,pending?:Pending,preview?:Preview):Promise<ImportRun>{const s=parseImportEnvelope(v,w,p,true),receipt=await verifiedReceipt(parseReceipt((v as Record<string,unknown>).receipt,w,p));if(!nativeBefore(receipt,s.createdAt)||pending&&(s.previewId!==pending.previewId||s.previewHash!==pending.previewHash)||preview&&(s.previewId!==preview.previewId||s.previewHash!==preview.previewHash||s.configVersionId!==preview.configVersionId||s.createdAt<preview.createdAt||s.createdAt>=preview.expiresAt||!eq(receipt,preview.receipt)))throw invalid();return {...s,receipt}}
function fileProjection(r:Receipt):MaskedFile{const o:Record<string,unknown>={schema:SCHEMA};for(const k of fileKeys)if(k!=='schema')o[k]=r[k];return parseMaskedFile(o)}
export async function createPreview(w:string,p:string,config:string,actor:string,origin:string,f:Blob,expected:FileDescriptor,consent:Consent,signal:AbortSignal){
 const c=obj(consent,consentKeys);consentKeys.forEach(k=>exact(c[k],true));if(projectOrigin(origin)!==origin)throw invalid();const originHash=await originSha(origin);checkFile(f);const bytes=await f.arrayBuffer();let encoded='',file:MaskedFile;
 try{file=parseCanonicalFile(bytes);await verifyManifest(file);if(file.expectedOriginSha256!==originHash||bytes.byteLength!==f.size||bytes.byteLength!==expected.bytes||await digest(bytes)!==expected.sha256||signal.aborted)throw invalid();encoded=base64(bytes)}finally{new Uint8Array(bytes).fill(0)}
 const body={configVersionId:uuid(config),catalogVersionId:CATALOG,fileBase64:encoded,alreadyHeldNativeReport:true,authorizedProjectScope:true,noPersonalSecretsOrRestrictedData:true,acknowledgeUnverifiedAndNoCoverage:true};
 try{if(encoded.length<4||encoded.length>87384||JSON.stringify(body).length>100000||signal.aborted)throw invalid();const preview=await parsePreview(await postJson(previews(p),body,signal,undefined,uuid(w),policy(201)),w,p,actor),r=preview.receipt;if(preview.configVersionId!==config||r.expectedOriginSha256!==originHash||r.fileSha256!==expected.sha256||r.fileBytes!==expected.bytes||!eq(file,fileProjection(r)))throw invalid();return preview}finally{encoded='';body.fileBase64=''}
}
export async function getPreview(w:string,p:string,id:string,actor:string,signal:AbortSignal){const r=await parsePreview(await fetchJson(previews(p)+'/'+uuid(id),signal,uuid(w),policy(200)),w,p,actor);if(r.previewId!==id)throw invalid();return r}
export async function commitImport(w:string,p:string,pending:Pending,signal:AbortSignal,preview:Preview){if(preview.previewId!==pending.previewId||preview.previewHash!==pending.previewHash||preview.receipt.workspaceId!==w||preview.projectId!==p)throw invalid();return parseImport(await postJson(imports(p),{previewId:uuid(pending.previewId),previewHash:sha(pending.previewHash),confirmImport:true},signal,idem(pending.key),uuid(w),policy(201)),w,p,pending,preview)}
export async function getImportById(w:string,p:string,id:string,signal:AbortSignal){const r=await parseImport(await fetchJson(imports(p)+'/'+uuid(id),signal,uuid(w),policy(200)),w,p);if(r.importId!==id)throw invalid();return r}
export async function getImport(w:string,p:string,expected:ImportSummary,signal:AbortSignal){const r=await getImportById(w,p,expected.importId,signal);if(!eq(importSummaryOf(r),expected))throw invalid();return r}
export async function parseImports(v:unknown,w:string,p:string){const o=obj(v,['items','total']),total=int(o.total,0,100),items=arr(o.items,total,total,x=>parseImportEnvelope(x,w,p,false));for(const key of [(i:ImportSummary)=>i.importId,(i:ImportSummary)=>i.previewId,(i:ImportSummary)=>[i.configVersionId,i.receipt.catalogVersionId,i.receipt.fileSha256].join(':'),(i:ImportSummary)=>[i.configVersionId,i.receipt.catalogVersionId,i.receipt.nativeFileSha256].join(':')])if(new Set(items.map(key)).size!==items.length)throw invalid();for(let i=0;i<items.length;i++){const a=items[i]!,b=items[i-1];await verifyReceiptSummary(a.receipt);if(b&&(b.createdAt<a.createdAt||b.createdAt===a.createdAt&&b.importId>=a.importId))throw invalid()}return {items,total}}
export async function listImports(w:string,p:string,signal:AbortSignal){return parseImports(await fetchJson(imports(p),signal,uuid(w),policy(200)),w,p)}
const storageKey=(w:string,p:string,actor:string)=>'adops:har-http-comparison-v1:'+encodeURIComponent(actor)+':'+uuid(w)+':'+uuid(p);
function idem(v:unknown){const s=str(v);if(s!==s.trim()||!/^[A-Za-z0-9._:-]{16,128}$/.test(s))throw invalid();return s}
export function readPending(storage:Storage,w:string,p:string,actor:string):Pending|null{const raw=storage.getItem(storageKey(w,p,actor));if(raw===null)return null;const o=obj(parseStrictResponse(raw),['previewId','previewHash','key']);return {previewId:uuid(o.previewId),previewHash:sha(o.previewHash),key:idem(o.key)}}
export function savePending(storage:Storage,w:string,p:string,actor:string,preview:Preview,requestKey:string):Pending{if(preview.receipt.workspaceId!==w||preview.projectId!==p)throw invalid();const old=readPending(storage,w,p,actor);if(old){if(old.previewId!==preview.previewId||old.previewHash!==preview.previewHash)throw invalid();return old}const v={previewId:uuid(preview.previewId),previewHash:sha(preview.previewHash),key:idem(requestKey)};storage.setItem(storageKey(w,p,actor),JSON.stringify(v));if(!eq(readPending(storage,w,p,actor),v))throw invalid();return v}
export function clearPending(storage:Storage,w:string,p:string,actor:string,exact:Pending){const stored=readPending(storage,w,p,actor);if(!stored||!eq(stored,exact))throw invalid();storage.removeItem(storageKey(w,p,actor));if(readPending(storage,w,p,actor)!==null)throw invalid()}
export function definiteNoImport(e:unknown,p:string){return e instanceof ApiError&&e.request?.method==='POST'&&e.request.path===imports(p)&&e.problemStatusMatches&&e.status===409&&['HAR_HTTP_COMPARISON_CONFIG_STALE','HAR_HTTP_COMPARISON_PREVIEW_EXPIRED','HAR_HTTP_COMPARISON_PREVIEW_MISMATCH','HAR_HTTP_COMPARISON_PREVIEW_USED','HAR_HTTP_COMPARISON_DUPLICATE_REPORT','HAR_HTTP_COMPARISON_IMPORT_LIMIT','IDEMPOTENCY_CONFLICT'].includes(e.problemCode??'')}
