import {serpSource,serpMicros,type SerpSourceSnapshot} from './storedSerpAdvanced';
import {verifyReceiptSummary,type ImportSummary} from './serpAdvanced';

export const featureRuleId='N-04' as const,featureKind='SERP_FEATURE_BLOCK' as const;
export const isFeatureRule=(id:string)=>id===featureRuleId;
export const featureAbsent='OWNER_SELECTED_SERP_REPORT_REQUIRED',featureStale='FRESH_COMPATIBLE_SERP_REPORT_REQUIRED',featureCorrection='SERP_QUERY_CORRECTION_REPORTED',featureEmpty='NO_RETAINED_SERP_FEATURE_BLOCK',featurePositive='RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS';
export const featureReasons=[featureAbsent,featureStale,featureCorrection,featureEmpty,featurePositive] as const;
const base=['APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE','CONTENT_TYPE_CLASSIFICATION','INDEPENDENT_NATIVE_SERP_VERIFICATION','LOCAL_PACK_OBSERVATIONS','MANUAL_AMBIGUOUS_INTENT_REVIEW','REPRESENTATIVE_SERP_COVERAGE','TARGET_PAGE_CONTENT_EVIDENCE','VERIFIED_QUERY_INTENT_MATCH'];
export const featureMissingFor=(reason:string)=>[...base,...(reason===featureAbsent?['OWNER_SELECTED_SERP_REPORT']:reason===featureStale?['FRESH_COMPATIBLE_SERP_REPORT']:reason===featureCorrection?['UNCORRECTED_REPORTED_QUERY_CONTEXT']:reason===featureEmpty?['RETAINED_SERP_FEATURE_BLOCKS']:[])].sort();

export type SerpFeatureBlock={itemOrdinal:number;blockType:'FEATURED_SNIPPET'|'PEOPLE_ALSO_ASK';observedAt:string};
type FeatureEvidence={evidenceId:string;source:typeof serpSource;importId:string;normalizedSha256:string;kind:typeof featureKind;ordinal:number;sourceTrust:'OWNER_UPLOADED_UNVERIFIED';serpFeatureBlock:SerpFeatureBlock};
const invalid=()=>new Error('Ответ сохранённых блоков выдачи не соответствует контракту');
const uuid=/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;
const sha=/^[a-f0-9]{64}$/;
function exactObject(v:unknown,keys:string[]){if(!v||typeof v!=='object'||Array.isArray(v))throw invalid();const o=v as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
function integer(v:unknown,min:number,max:number){if(typeof v!=='number'||!Number.isSafeInteger(v)||Object.is(v,-0)||v<min||v>max)throw invalid();return v}
function exact<T extends string>(v:unknown,expected:T):T{if(v!==expected)throw invalid();return expected}
function nativeTime(v:unknown,source:SerpSourceSnapshot){if(typeof v!=='string'||!/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\dZ$/.test(v)||v!==source.receipt.observedAt||serpMicros(v)!==serpMicros(source.observationAt))throw invalid();return v}
function parseBlock(v:unknown,source:SerpSourceSnapshot):SerpFeatureBlock{const o=exactObject(v,['itemOrdinal','blockType','observedAt']),itemOrdinal=integer(o.itemOrdinal,1,Math.min(500,source.receipt.nativeItemsCount)),blockType=o.blockType;if(blockType!=='FEATURED_SNIPPET'&&blockType!=='PEOPLE_ALSO_ASK')throw invalid();return {itemOrdinal,blockType,observedAt:nativeTime(o.observedAt,source)}}
export function featureOutcome(source:SerpSourceSnapshot|undefined){
 if(!source)return {reason:featureAbsent,count:0,featured:0,paa:0};
 if(source.freshness==='STALE')return {reason:featureStale,count:0,featured:0,paa:0};
 if(source.freshness!=='FRESH')throw invalid();
 if(source.receipt.spellState==='CORRECTION_REPORTED')return {reason:featureCorrection,count:0,featured:0,paa:0};
 if(source.receipt.spellState!=='NONE_REPORTED')throw invalid();
 const featured=integer(source.receipt.counts.featuredSnippetItems,0,100),paa=integer(source.receipt.counts.paaItems,0,100-featured),count=featured+paa;
 if(count>source.receipt.nativeItemsCount)throw invalid();
 return {reason:count?featurePositive:featureEmpty,count,featured,paa};
}
export function parseFeatureEvidence(v:unknown,source:SerpSourceSnapshot):FeatureEvidence{
 const o=exactObject(v,['evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust','serpFeatureBlock']),ordinal=integer(o.ordinal,1,Math.min(500,source.receipt.nativeItemsCount)),serpFeatureBlock=parseBlock(o.serpFeatureBlock,source);
 if(featureOutcome(source).reason!==featurePositive||ordinal!==serpFeatureBlock.itemOrdinal||typeof o.evidenceId!=='string'||!uuid.test(o.evidenceId)||o.importId!==source.importId||!uuid.test(source.importId)||o.normalizedSha256!==source.normalizedSha256||!sha.test(source.normalizedSha256))throw invalid();
 return {evidenceId:o.evidenceId,source:exact(o.source,serpSource),importId:source.importId,normalizedSha256:source.normalizedSha256,kind:exact(o.kind,featureKind),ordinal,sourceTrust:exact(o.sourceTrust,'OWNER_UPLOADED_UNVERIFIED'),serpFeatureBlock}
}
/** Counts and ordinals are a masked consistency check, not an independent proof
 * of original item membership. The server verifies that exact original set. */
export function validateFeaturePartition(source:SerpSourceSnapshot|undefined,blocks:SerpFeatureBlock[]){
 const expected=featureOutcome(source);
 if(blocks.length!==expected.count)throw invalid();
 if(!source)return;
 const checked=blocks.map(b=>parseBlock(b,source));
 if(checked.some((b,i)=>i>0&&checked[i-1]!.itemOrdinal>=b.itemOrdinal)||checked.filter(b=>b.blockType==='FEATURED_SNIPPET').length!==expected.featured||checked.filter(b=>b.blockType==='PEOPLE_ALSO_ASK').length!==expected.paa)throw invalid();
}
const ordered=(v:unknown)=>JSON.stringify(v,(_key,x:unknown)=>x&&typeof x==='object'&&!Array.isArray(x)?Object.fromEntries(Object.entries(x).sort(([a],[b])=>a<b?-1:a>b?1:0)):x);
/** Verify the frozen summary and selected list entry, without retrieving native
 * item detail for N-04. The existing N44/N45/N46/S12 detail verification stays separate. */
export async function verifyFeatureSummary(source:SerpSourceSnapshot,w:string,p:string,selected?:ImportSummary,scope?:{originHash:string;hostHash:string}){
 const r=source.receipt;
 if(r.workspaceId!==w||r.projectId!==p||r.configVersionId!==source.configVersionId||source.normalizedSha256!==r.normalizedSha256||scope&&(r.expectedOriginSha256!==scope.originHash||source.declaredProjectHostSha256!==scope.hostHash))throw invalid();
 await verifyReceiptSummary(r);
 if(selected&&(selected.status!=='COMMITTED'||selected.importId!==source.importId||selected.previewId!==r.receiptId||selected.projectId!==p||selected.configVersionId!==source.configVersionId||selected.catalogVersionId!==r.catalogVersionId||selected.createdAt!==source.importedAt||ordered(selected.receipt)!==ordered(r)))throw invalid();
}
