import {fetchJson} from './api';
import {parseEvaluationPaths,pathBadge,type EvaluationPaths} from './evaluationPaths';
import type {Catalog} from './model';
export type EvaluationPathsV2=EvaluationPaths&{
 contractRevision:'evaluation-paths-v2';
 storedGeoSample:{revision:'elmo-local-observed-sample-v1';ruleIds:['M-V1'];requiresStoredEvidence:true;authorizesMetricPass:false};
};
const invalid=()=>new Error('Несовместимые сведения о путях оценки v2');
function object(value:unknown,keys:readonly string[]){if(!value||typeof value!=='object'||Array.isArray(value))throw invalid();const o=value as Record<string,unknown>;if(Object.keys(o).length!==keys.length||keys.some(k=>!Object.prototype.hasOwnProperty.call(o,k)))throw invalid();return o}
const baseKeys=['catalogVersionId','totalRules','supportedEvaluationPaths','supportedEvaluationPathCount','liveHttp','storedImport','fullRuleCompletionAssumed'] as const;
export function parseEvaluationPathsV2(value:unknown,catalog:Catalog):EvaluationPathsV2{
 const o=object(value,[...baseKeys,'contractRevision','storedGeoSample']);
 if(o.contractRevision!=='evaluation-paths-v2')throw invalid();
 const geo=object(o.storedGeoSample,['revision','ruleIds','requiresStoredEvidence','authorizesMetricPass']);
 if(geo.revision!=='elmo-local-observed-sample-v1'||geo.requiresStoredEvidence!==true||geo.authorizesMetricPass!==false||!Array.isArray(geo.ruleIds)||geo.ruleIds.length!==1||geo.ruleIds[0]!=='M-V1'||!catalog.rules.some(r=>r.id==='M-V1'))throw invalid();
 // Exact v2 union, then validate the unchanged v1 sub-contract. No fallback
 // to v1 when current capability is missing: unknown is not a smaller count.
 const all=o.supportedEvaluationPaths;
 if(!Array.isArray(all)||all.some((id,i)=>typeof id!=='string'||i>0&&all[i-1]>=id)||!all.includes('M-V1')||o.supportedEvaluationPathCount!==all.length)throw invalid();
 const legacy=all.filter(id=>id!=='M-V1');
 const base=parseEvaluationPaths({catalogVersionId:o.catalogVersionId,totalRules:o.totalRules,supportedEvaluationPaths:legacy,supportedEvaluationPathCount:legacy.length,liveHttp:o.liveHttp,storedImport:o.storedImport,fullRuleCompletionAssumed:o.fullRuleCompletionAssumed},catalog);
 if(base.supportedEvaluationPaths.includes('M-V1')||all.length!==base.supportedEvaluationPathCount+1)throw invalid();
 return {...base,contractRevision:'evaluation-paths-v2',supportedEvaluationPaths:all as string[],supportedEvaluationPathCount:all.length,storedGeoSample:{revision:'elmo-local-observed-sample-v1',ruleIds:['M-V1'],requiresStoredEvidence:true,authorizesMetricPass:false}};
}
export async function getEvaluationPathsV2(catalog:Catalog,signal:AbortSignal){return parseEvaluationPathsV2(await fetchJson('/api/v1/catalog/versions/current/evaluation-paths/v2',signal),catalog)}
export function pathBadgeV2(paths:EvaluationPathsV2|null,id:string){return paths?.storedGeoSample.ruleIds.some(rule=>rule===id)?'Путь оценки локальной GEO-выборки':pathBadge(paths,id)}
