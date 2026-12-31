// Reproducible, offline synthetic mock Writer fixture; no browser, network, or user HAR acquisition.
// Run: node --experimental-vm-modules scripts/check_pinned_devtools_har_http_comparison_dense_writer.mjs
// Exact upstream source files and license are retained alongside the fixture.
import * as vm from 'node:vm';
import {stripTypeScriptTypes} from 'node:module';
import {createHash} from 'node:crypto';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const injection=globalThis.__DEVTOOLS_HTTP_COMPARISON_DENSE_FIXTURE_INPUTS; // in-memory only, same exact validation
const fixtureRoot=injection?null:new URL('../adops-api/src/test/resources/har/devtools-ea72e560/',import.meta.url);
const read=name=>Buffer.from(injection?.files?.[name]??readFileSync(new URL(name,fixtureRoot)));
const pins={Writer:'00e3d3e32c0afd5ebb3ce293ffb421d989c24bf4',Log:'939b5af18070e2a477e53436fa4f6eaca0dc0ac1',ResourceType:'90883e7291531255da802cd19342186d578bfffa',PageLoad:'76b8fd66aa4fe120d185f528d25c1cafa65c0b1e'};
const gitBlobHash=bytes=>createHash('sha1').update(`blob ${bytes.length}\0`).update(bytes).digest('hex');
const sources={};
for(const [name,sha] of Object.entries(pins)){
 const bytes=read('upstream/'+name+'.ts');assert.equal(gitBlobHash(bytes),sha,'pinned source exact: '+name);sources[name]=bytes.toString('utf8');
}
assert.equal(gitBlobHash(read('upstream/LICENSE')),'513e8a6a0a1d9a42818b02fd46b31fe88c653400');
const sha256=bytes=>createHash('sha256').update(bytes).digest('hex');
// The four upstream modules are transpiled verbatim and isolated. Only these
// transitive interfaces are mocked: localization, progress, ParsedURL.split
// (same one-line string.split behavior), HostRuntime UA, empty content adapter,
// SDK namespace exposing actual upstream PageLoad; NetworkRequest inputs below
// are deliberately synthetic objects. No fetch, browser, DNS or filesystem
// capability is exposed to the evaluated upstream source modules.
const ctx=vm.createContext({TextEncoder});
const compile=(name)=>new vm.SourceTextModule(stripTypeScriptTypes(sources[name],{mode:'transform'}),{context:ctx,identifier:name});
const synth=(identifier,exports)=>new vm.SyntheticModule(Object.keys(exports),function(){for(const [k,v] of Object.entries(exports))this.setExport(k,v)},{context:ctx,identifier});
const i18n=synth("mock-i18n",{i18n:{registerUIStrings:(_p,x)=>x,getLocalizedString:(_s,x)=>x,getLazilyComputedLocalizedString:(_s,x)=>()=>x,lockedLazyString:x=>()=>x}});
const split={split:(s,sep,lim)=>s.split(sep,lim)};
const parsed=synth("mock-ParsedURL",{ParsedURL:split});
const page=compile("PageLoad"),rt=compile("ResourceType");
await (async()=>{
 await page.link(()=>{throw Error("unexpected import PageLoad")}); await page.evaluate();
 await rt.link(spec=>{if(spec.endsWith("i18n.js"))return i18n;if(spec.endsWith("ParsedURL.js"))return parsed;throw Error("unexpected ResourceType import "+spec)});await rt.evaluate();
 const types=rt.namespace.resourceTypes;assert.equal(types.Image.name(),"image");assert.equal(types.Document.name(),"document");
 const sdk=synth("mock-sdk",{PageLoad:page.namespace});
 const platform=synth("mock-platform",{HostRuntime:{HOST_RUNTIME:{getUserAgent:()=>"Mozilla/5.0 AppleWebKit/537.36 SyntheticFixture"}},StringUtilities:{toBase64:s=>Buffer.from(s).toString("base64")}});
 const common=synth("mock-common",{ResourceType:rt.namespace,ParsedURL:{ParsedURL:split},Progress:{CompositeProgress:class{createSubProgress(){return {worked:0,canceled:false}}}}});
 const text=synth("mock-text",{ContentData:{ContentData:{asDeferredContent:x=>x}}});
 const log=compile("Log"),writer=compile("Writer");
 const link=spec=>{if(spec.endsWith("common.js"))return common;if(spec.endsWith("i18n.js"))return i18n;if(spec.endsWith("platform.js"))return platform;if(spec.endsWith("sdk.js"))return sdk;if(spec.endsWith("text_utils.js"))return text;if(spec==="./Log.js")return log;throw Error("unexpected import "+spec)};
 await writer.link(link);await writer.evaluate();
 const base=Date.parse("2026-01-01T00:00:00.000Z")/1000;

 const origin="https://example.com";
 const lm="Thu, 01 Jan 2026 00:00:00 GMT";
 const etag='"synthetic-v1"';
 const h=(name,value)=>({name,value});
 const validators=()=>[h("ETag",etag),h("Last-Modified",lm)];
 const conditional=()=>[h("If-None-Match",etag),h("If-Modified-Since",lm)];
 const statusText={200:"OK",301:"Moved Permanently",304:"Not Modified"};
 function request(path,status,ms,flags={}){
  const u=origin+path,issue=base+ms/1000,start=issue+0.001;
  const reqHeaders=flags.req??[],resHeaders=flags.res??[];
  // Synthetic NetworkRequest inputs only; responseHeaderValue follows the actual
  // pinned SDK computeHeaderValue case-insensitive lookup/join (only Location used).
  const resHeaderValue=k=>{
    const values=resHeaders.filter(v=>v.name.toLowerCase()===k.toLowerCase()).map(v=>v.value);
    return values.length?values.join(k.toLowerCase()==="set-cookie"?"\n":", "):undefined;
  };
  const headerText="HTTP/1.1 "+status+" "+statusText[status]+"\r\n"+resHeaders.map(v=>v.name+": "+v.value+"\r\n").join("")+"\r\n";
  const reportedBody=flags.reportedBody??(status===200?128:0);
  return {url:()=>u,requestMethod:"GET",issueTime:()=>issue,startTime:start,pseudoWallTime:t=>t,remoteAddress:()=>"",timing:null,responseReceivedTime:start+.02,endTime:start+.03,initiator:()=>null,priority:()=>null,resourceType:()=>types.Document,
   requestHeadersText:()=>"",requestHttpVersion:()=>"HTTP/1.1",requestHeaders:()=>reqHeaders,queryParameters:[],includedRequestCookies:()=>[],requestFormData:async()=>null,
   responseHeadersText:headerText,statusCode:status,statusText:statusText[status],responseHttpVersion:()=>"HTTP/1.1",responseHeaders:resHeaders,responseCookies:[],responseHeaderValue:resHeaderValue,resourceSize:reportedBody,mimeType:"text/html",transferSize:headerText.length+reportedBody,localizedFailDescription:null,fetchedViaServiceWorker:false,getResponseCacheStorageCacheName:()=>undefined,serviceWorkerResponseSource:()=>undefined,cached:()=>flags.cached??false,cachedInMemory:()=>flags.cached??false,connectionId:"0",eventSourceMessages:()=>[],requestContentData:async()=>({content:null,isEncoded:false})};
 }

 // Separate H50 stress fixture; original V081 writer checks and output bytes remain unchanged.
 // Each declared pair uses disjoint native entries. These are explicit synthetic owner selections.
 const acceptHeaders=()=>[h("Accept","text/html"),h("Accept-Charset","utf-8"),h("Accept-Encoding","gzip"),h("Accept-Language","en")];
 const vary=()=>h("Vary","Accept, Accept-Charset, Accept-Encoding, Accept-Language");
 const commonResponse=()=>[vary()];
 const doc=request("/fixture-dense",200,0);
 const inputs=[doc],pairs=[];
 let tick=10;
 function append(family,path1,status1,flags1,path2,status2,flags2){
   const firstNativeOrdinal=inputs.length+1,secondNativeOrdinal=firstNativeOrdinal+1;
   inputs.push(request(path1,status1,tick,flags1),request(path2,status2,tick+10,flags2));
   tick+=20;
   pairs.push({family,firstNativeOrdinal,secondNativeOrdinal});
 }
 for(let i=0;i<25;i++){
   const suffix=String(i+1).padStart(2,"0"),cache="/fixture-dense-cache-"+suffix,mixed="/Fixture-Dense-Case-"+suffix,lower=mixed.toLowerCase();
   const repeat=i%2===0?304:200,first=i%2===0?301:200;
   append("CONDITIONAL_GET",cache,200,{req:acceptHeaders(),res:[...commonResponse(),...validators()]},cache,repeat,{req:[...acceptHeaders(),...conditional()],res:[...commonResponse(),...validators()],reportedBody:repeat===200?256:0});
   append("LOWERCASE_REDIRECT",mixed,first,{req:acceptHeaders(),res:[...commonResponse(),...(first===301?[h("Location",lower)]:[])]},lower,200,{req:acceptHeaders(),res:commonResponse()});
 }
 const pageLoad=new page.namespace.PageLoad(doc);
 pageLoad.loadTime=doc.startTime+0.5;
 pageLoad.contentLoadTime=doc.startTime+0.4;
 for(const req of inputs)pageLoad.bindRequest(req);
 const progress=()=>new common.namespace.Progress.CompositeProgress();
 const produce=async()=>Buffer.from(await writer.namespace.Writer.harStringForRequests(inputs.slice().reverse(),{sanitize:true},progress()));
 const native=await produce();
 assert.deepEqual(await produce(),native,"repeat exact native writer");
 const manifest=Buffer.from(JSON.stringify({schema:"har-http-comparison-pairs-v1",pairs}));
 const parsedOut=JSON.parse(native).log,e=parsedOut.entries;
 assert.equal(parsedOut.version,"1.2");assert.deepEqual(parsedOut.creator,{name:"WebInspector",version:"537.36"});
 assert.equal(parsedOut.pages.length,1);assert.equal(e.length,101);assert.equal(pairs.length,50);
 assert.equal(new Set(pairs.flatMap(p=>[p.firstNativeOrdinal,p.secondNativeOrdinal])).size,100);
 assert.equal(pairs.filter(p=>p.family==="CONDITIONAL_GET").length,25);
 assert.equal(pairs.filter(p=>p.family==="LOWERCASE_REDIRECT").length,25);
 assert.equal(e[0].request.url,origin+"/fixture-dense");
 for(let i=0;i<e.length;i++){
   const x=e[i];
   assert.equal(x._resourceType,"document");assert.equal(x.pageref,parsedOut.pages[0].id);
   assert.ok(x.request.url.startsWith(origin+"/fixture-dense")||x.request.url.startsWith(origin+"/Fixture-Dense"));
   assert.equal(x.request.method,"GET");assert.equal(x.request.cookies.length,0);assert.equal(x.response.cookies.length,0);
   assert.equal(x.serverIPAddress,"");assert.equal(x.request.bodySize,0);assert.equal(Object.hasOwn(x.request,"postData"),false);
   assert.equal(Object.hasOwn(x.response.content,"text"),false);
   assert.equal(x.request.queryString.length,0);assert.equal(x.response._error,null);assert.equal(x.response._fetchedViaServiceWorker,false);
   assert.equal(Object.hasOwn(x,"_fromCache"),false);
   assert.ok(![...x.request.headers,...x.response.headers].some(v=>/^(?:authorization|proxy-authorization|cookie|set-cookie)$/i.test(v.name)));
   if(i>0)assert.equal(Date.parse(x.startedDateTime)-Date.parse(e[i-1].startedDateTime),10);
 }
 for(let i=0;i<25;i++){
   const conditionalPair=pairs[2*i],lowerPair=pairs[2*i+1];
   const a=e[conditionalPair.firstNativeOrdinal-1],b=e[conditionalPair.secondNativeOrdinal-1];
   const c=e[lowerPair.firstNativeOrdinal-1],d=e[lowerPair.secondNativeOrdinal-1];
   assert.equal(a.request.url,b.request.url);assert.equal(a.response.status,200);assert.equal(b.response.status,i%2===0?304:200);
   assert.deepEqual(a.request.headers,acceptHeaders());assert.deepEqual(b.request.headers,[...acceptHeaders(),...conditional()]);
   assert.deepEqual(a.response.headers,[...commonResponse(),...validators()]);assert.deepEqual(b.response.headers,a.response.headers);
   assert.equal(a.response.redirectURL,"");assert.equal(b.response.redirectURL,"");assert.equal(b.response.bodySize,i%2===0?0:256);
   assert.notEqual(c.request.url,d.request.url);assert.equal(c.request.url.toLowerCase(),d.request.url);
   assert.deepEqual(c.request.headers,acceptHeaders());assert.deepEqual(d.request.headers,acceptHeaders());
   assert.equal(c.response.status,i%2===0?301:200);assert.equal(d.response.status,200);
   assert.deepEqual(c.response.headers,[...commonResponse(),...(i%2===0?[h("Location",d.request.url.slice(origin.length))]:[])]);
   assert.deepEqual(d.response.headers,commonResponse());assert.equal(c.response.redirectURL,i%2===0?d.request.url.slice(origin.length):"");assert.equal(d.response.redirectURL,"");
 }
 const fixtures={
  "synthetic-http-comparison-dense-writer-output.har.json":native,
  "synthetic-http-comparison-dense-pairs.json":manifest
 };
 for(const [name,bytes] of Object.entries(fixtures)){
  if(injection?.generate!==true)assert.deepEqual(bytes,read(name),"exact sealed fixture "+name);
  console.log(JSON.stringify({name,bytes:bytes.length,sha256:sha256(bytes),gitBlob:gitBlobHash(bytes)}));
 }
 // Generation transport for read-only independent test environments; never operates on user files.
 if(injection?.generate===true&&injection.fixture!==undefined){
    const bytes=fixtures[injection.fixture];assert.ok(bytes,"synthetic fixture name");
    const start=injection.offset??0,end=injection.limit===undefined?bytes.length:start+injection.limit;
    assert.ok(Number.isInteger(start)&&Number.isInteger(end)&&start>=0&&end>=start&&start<=bytes.length);
    console.log("FIXTURE_SLICE:"+JSON.stringify(bytes.subarray(start,end).toString("utf8")));
 }
 console.log("Pinned Writer H50: 101 native entries, 50 disjoint interleaved pairs, 25 conditional and 25 lower, 13/12 finite outcomes each, 4 Accept fields and Vary names per pair; exact deterministic replay PASS, no network.");
})().catch(err=>{console.error(err);process.exitCode=1})
