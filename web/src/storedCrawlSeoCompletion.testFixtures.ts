import {crawlCompletionKind,crawlCompletionMissing,crawlCompletionPositive} from './storedCrawlSeoCompletion';
import {evaluatorV36,type ProviderSourceSnapshot,type StoredEvidence,type StoredPlan,type StoredRule} from './storedImport';
import {fc,fh} from './storedSerpFeatureBlock.testFixtures';
import {uid,plan as oldPlan} from './storedGscAiPage.testFixtures';
export const crawl:ProviderSourceSnapshot={source:'CRAWLSEO',importId:uid(80),configVersionId:fc,sourceVersion:'v0.4.0',normalizerRevision:'crawlseo-issues-v1',bindingRevision:fh,normalizedSha256:'c'.repeat(64),importedAt:'2026-12-23T12:20:00.000000Z',observationAt:'2026-12-22T12:00:00.123400Z',ageBasis:'CRAWL_FINISHED',freshness:'FRESH'};
export const plan=(s=crawl):StoredPlan=>({...oldPlan(),evaluatorRevision:evaluatorV36,ruleIds:['S-17'],supportedRuleIds:['S-17'],sources:[s]});
export const evidence=(s=crawl):StoredEvidence=>({evidenceId:uid(81),source:'CRAWLSEO',kind:crawlCompletionKind,importId:s.importId,normalizedSha256:s.normalizedSha256,ordinal:null,crawlSeoCompletion:{crawlStartedAt:'2026-12-22T12:00:00.123399Z',crawlFinishedAt:'2026-12-22T12:00:00.123400Z',durationSeconds:'0.000001',pagesFound:0}});
export function rule(reason=crawlCompletionPositive,refs:StoredEvidence[]=[evidence()]):StoredRule{return {ruleId:'S-17',status:'COMPLETED',verdict:reason===crawlCompletionPositive?'PARTIAL':'NO_DATA',complete:false,reasonCodes:[reason],missingSources:crawlCompletionMissing(reason),evidenceIds:refs.map(e=>e.evidenceId),matchedEvidenceCount:refs.length,omittedEvidenceCount:0}}
