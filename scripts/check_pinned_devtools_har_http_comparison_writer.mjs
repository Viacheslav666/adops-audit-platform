// Reproducible, offline synthetic mock Writer fixture; no browser, network, or user HAR acquisition.
// Run: node --experimental-vm-modules scripts/check_pinned_devtools_har_http_comparison_writer.mjs
// Exact upstream source files and license are retained alongside the fixture.
import * as vm from 'node:vm';
import {stripTypeScriptTypes} from 'node:module';
import {createHash} from 'node:crypto';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const injection=globalThis.__DEVTOOLS_HTTP_COMPARISON_FIXTURE_INPUTS; // in-memory only, same exact validation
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
 const doc=request("/fixture",200,0);
 const primary=[
   doc,
   request("/fixture-cache",200,10,{res:validators()}),
   request("/fixture-cache",304,20,{req:conditional(),res:validators()}),
   request("/FiXture-Case",301,30,{res:[h("Location","/fixture-case")]}),
   request("/fixture-case",200,40)
 ];
 const extended=[
   ...primary,
   // Additional descriptive observations: same exact validators on 200, and two case-route 200s.
   request("/fixture-cache-ok",200,50,{res:validators()}),
   request("/fixture-cache-ok",200,60,{req:conditional(),res:validators(),reportedBody:256}),
   request("/Fixture-Case-Ok",200,70),
   request("/fixture-case-ok",200,80),
   // Literal mismatch, duplicate response validator and one-validator-only baseline.
   request("/fixture-cache-mismatch",200,90,{res:validators()}),
   request("/fixture-cache-mismatch",304,100,{req:[h("If-None-Match",'"synthetic-v2"'),h("If-Modified-Since",lm)]}),
   request("/fixture-cache-duplicate",200,110,{res:[...validators(),h("eTAG",etag)]}),
   request("/fixture-cache-duplicate",304,120,{req:conditional()}),
   request("/fixture-cache-single",200,130,{res:[h("ETag",etag)]}),
   request("/fixture-cache-single",304,140,{req:[h("If-None-Match",etag)]}),
   // Location and redirectURL agree but redirect does not resolve to lower request.
   request("/Fixture-Case-Wrong",301,150,{res:[h("Location","/fixture-other")]}),
   request("/fixture-case-wrong",200,160),
   // Protocol-relative Location is deliberately not a safe root-relative path.
   request("/Fixture-Case-Unsafe",301,170,{res:[h("Location","//example.com/fixture-case-unsafe")]}),
   request("/fixture-case-unsafe",200,180),
   // Actual pinned Writer emits _fromCache memory and bodySize=0 for cached entry.
   request("/fixture-cache-memory",200,190,{res:validators()}),
   request("/fixture-cache-memory",304,200,{req:conditional(),cached:true})
 ];
 const pageLoad=new page.namespace.PageLoad(doc);
 pageLoad.loadTime=doc.startTime+0.5;
 pageLoad.contentLoadTime=doc.startTime+0.4;
 for(const req of extended)pageLoad.bindRequest(req);
 const progress=()=>new common.namespace.Progress.CompositeProgress();
 const produce=async(requests)=>Buffer.from(await writer.namespace.Writer.harStringForRequests(requests.slice().reverse(),{sanitize:true},progress()));
 const native=await produce(primary),negative=await produce(extended);
 assert.deepEqual(await produce(primary),native,"repeat exact native writer");
 assert.deepEqual(await produce(extended),negative,"repeat exact extended writer");
 const pairs=[
  ["CONDITIONAL_GET",2,3],["LOWERCASE_REDIRECT",4,5],
  ["CONDITIONAL_GET",6,7],["LOWERCASE_REDIRECT",8,9],
  ["CONDITIONAL_GET",10,11],["CONDITIONAL_GET",12,13],["CONDITIONAL_GET",14,15],
  ["LOWERCASE_REDIRECT",16,17],["LOWERCASE_REDIRECT",18,19],["CONDITIONAL_GET",20,21]
 ].map(([family,firstNativeOrdinal,secondNativeOrdinal])=>({family,firstNativeOrdinal,secondNativeOrdinal}));
 const manifest=p=>Buffer.from(JSON.stringify({schema:"har-http-comparison-pairs-v1",pairs:p}));
 const parse=(b,n)=>{
  const log=JSON.parse(b).log,e=log.entries;
  assert.equal(log.version,"1.2");assert.deepEqual(log.creator,{name:"WebInspector",version:"537.36"});
  assert.equal(e.length,n);assert.equal(log.pages.length,1);assert.equal(log.pages[0].title,origin+"/fixture");
  for(let i=0;i<e.length;i++){
    const x=e[i];assert.equal(x._resourceType,"document");assert.equal(x.pageref,log.pages[0].id);
    assert.ok(x.request.url.startsWith(origin+"/"));assert.equal(x.request.method,"GET");
    assert.equal(x.request.cookies.length,0);assert.equal(x.response.cookies.length,0);assert.equal(x.serverIPAddress,"");
    assert.equal(x.request.bodySize,0);assert.equal(Object.hasOwn(x.request,"postData"),false);assert.equal(Object.hasOwn(x.response.content,"text"),false);
    assert.equal(x.response._error,null);assert.equal(x.response._fetchedViaServiceWorker,false);
    assert.equal(x.request.queryString.length,0);
    assert.equal(Object.hasOwn(x,"_fromCache"),i===20); // only extended last entry
    assert.ok(![...x.request.headers,...x.response.headers].some(v=>/^(?:authorization|proxy-authorization|cookie|set-cookie)$/i.test(v.name)));
    if(i>0)assert.ok(Date.parse(x.startedDateTime)>Date.parse(e[i-1].startedDateTime));
  }
  return e;
 };
 const e=parse(native,5),n=parse(negative,21);
 assert.deepEqual(e,n.slice(0,5),"extended first five entries unchanged");
 assert.deepEqual(e.map(x=>x.response.status),[200,200,304,301,200]);
 assert.deepEqual(e[1].response.headers,validators());assert.deepEqual(e[2].request.headers,conditional());
 assert.equal(e[1].request.url,e[2].request.url);assert.equal(e[2].response.bodySize,0);assert.deepEqual(e[2].response.headers,validators());
 assert.equal(e[3].request.url,origin+"/FiXture-Case");assert.equal(e[4].request.url,origin+"/fixture-case");
 assert.deepEqual(e[3].response.headers,[h("Location","/fixture-case")]);assert.equal(e[3].response.redirectURL,"/fixture-case");
 assert.equal(e[4].response.redirectURL,"");assert.equal(n[6].response.status,200);assert.equal(n[6].response.bodySize,256);
 assert.deepEqual(n[6].response.headers,validators());assert.deepEqual(n[6].request.headers,conditional());
 assert.deepEqual(n.slice(7,9).map(x=>x.response.status),[200,200]);
 assert.equal(n[10].request.headers[0].value,'"synthetic-v2"');assert.equal(n[11].response.headers.filter(x=>x.name.toLowerCase()==="etag").length,2);
 assert.deepEqual(n[13].response.headers,[h("ETag",etag)]);assert.equal(n[15].response.redirectURL,"/fixture-other");
 assert.equal(n[17].response.redirectURL,"//example.com/fixture-case-unsafe");assert.equal(n[20]._fromCache,"memory");
 const fixtures={
  "synthetic-http-comparison-writer-output.har.json":native,
  "synthetic-http-comparison-pairs.json":manifest(pairs.slice(0,2)),
  "synthetic-http-comparison-extended-writer-output.har.json":negative,
  "synthetic-http-comparison-extended-pairs.json":manifest(pairs)
 };
 for(const [name,bytes] of Object.entries(fixtures)){
  if(injection?.generate!==true)assert.deepEqual(bytes,read(name),"exact sealed fixture "+name);
  console.log(JSON.stringify({name,bytes:bytes.length,sha256:sha256(bytes),gitBlob:gitBlobHash(bytes)}));
 }
 if(injection?.generate===true)console.log("FIXTURES:"+JSON.stringify(Object.fromEntries(Object.entries(fixtures).map(([name,b])=>[name,b.toString("utf8")]))));
 console.log("Pinned Writer: 5 primary entries (2 explicit pairs), 21 extended entries (10 explicit pairs); conditional GET 200/304 and 200/200, lower-case 301/200 and 200/200, six unavailable scenarios; exact deterministic repeat PASS; no network.");
})().catch(err=>{console.error(err);process.exitCode=1})
