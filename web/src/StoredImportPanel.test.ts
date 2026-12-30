import {describe,it,expect} from 'vitest';
import {ApiError} from './api';
import {definiteNoStoredPanelFailure,StoredEvidenceFooter} from './StoredImportPanel';
import {createElement} from 'react';
import {renderToStaticMarkup} from 'react-dom/server';
import {evaluatorV1,evaluatorV17,evaluatorV18,evaluatorV19,evaluatorV20,evaluatorV21,evaluatorV22,evaluatorV23,evaluatorV24,evaluatorV25,evaluatorV26,evaluatorV27,evaluatorV28,evaluatorV29,evaluatorV30,evaluatorV31,evaluatorV32,evaluatorV33,evaluatorV34} from './storedImport';
const p='20000000-0000-0000-0000-000000000001',path='/api/v1/projects/'+p+'/stored-import-runs';
describe('strict V18 lost launch response preserves reference-only pending attempt',()=>{
 it('only exact validated POST rejection to this project clears the pending reference',()=>{
 const exact=new ApiError(409,'STORED_PLAN_STALE',{method:'POST',path},true);
 for(const rev of [evaluatorV17,evaluatorV18,evaluatorV19,evaluatorV20,evaluatorV21,evaluatorV22,evaluatorV23,evaluatorV24,evaluatorV25,evaluatorV26,evaluatorV27,evaluatorV28,evaluatorV29,evaluatorV30,evaluatorV31,evaluatorV32,evaluatorV33,evaluatorV34]){
 expect(definiteNoStoredPanelFailure(exact,rev,p)).toBe(true);
 for(const error of [new ApiError(409,'STORED_PLAN_STALE',{method:'POST',path},false),new ApiError(409,'STORED_PLAN_STALE',{method:'GET',path},true),new ApiError(409,'STORED_PLAN_STALE',{method:'POST',path:path+'/alias'},true),new ApiError(409,'STORED_PLAN_STALE',{method:'POST',path:path.replace(p,'30000000-0000-0000-0000-000000000001')},true),new ApiError(409,'STORED_PLAN_STALE'),new ApiError(409,'IDEMPOTENCY_CONFLICT',{method:'POST',path},true),new ApiError(503,'STORED_PLAN_STALE',{method:'POST',path},true),Error('lost response')])expect(definiteNoStoredPanelFailure(error,rev,p)).toBe(false)
 }
 expect(definiteNoStoredPanelFailure(new ApiError(409,'STORED_PLAN_STALE'),evaluatorV1,p)).toBe(true)
 })
});

describe('N04 evidence human-facing footer exposes only identity, not a new digest',()=>{
 it('masks only the new feature footer; legacy SERP_ROW and other source footer remain identical',async()=>{
  const {featureFixture}=await import('./storedSerpFeatureBlock.testFixtures'),f=await featureFixture(),e=f.evidence[0]!;
  const html=renderToStaticMarkup(createElement(StoredEvidenceFooter,{e}));
  expect(html).toContain('ID '+e.evidenceId+'; импорт '+e.importId+'.');
  expect(html).not.toContain('SHA-256');expect(html).not.toContain(e.normalizedSha256.slice(0,12));
  const legacy=renderToStaticMarkup(createElement(StoredEvidenceFooter,{e:{...e,kind:'SERP_ROW'}}));
  expect(legacy).toContain('ID '+e.evidenceId+'; импорт '+e.importId+'; SHA-256 закреплённого результата '+e.normalizedSha256.slice(0,12)+'….');
  const unrelated=renderToStaticMarkup(createElement(StoredEvidenceFooter,{e:{...e,source:'ELMO',kind:'SUMMARY'}}));
  expect(unrelated).toContain('ID '+e.evidenceId+'; импорт '+e.importId+'; SHA-256 закреплённого результата '+e.normalizedSha256+'.');
 })
});

it('V076 AI PAGE evidence footer hides its digest only',()=>{const normalizedSha256='a'.repeat(64),evidenceId='10000000-0000-0000-0000-000000000001',importId='10000000-0000-0000-0000-000000000002',base={evidenceId,importId,normalizedSha256,source:'GSC_PAGE_CSV' as const};const newRow=renderToStaticMarkup(createElement(StoredEvidenceFooter,{e:{...base,kind:'GSC_AI_PAGE_ROW'}})),oldRow=renderToStaticMarkup(createElement(StoredEvidenceFooter,{e:{...base,kind:'PAGE'}}));expect(newRow).not.toContain(normalizedSha256);expect(newRow).not.toContain('SHA-256');expect(newRow).toContain(importId);expect(oldRow).toContain(normalizedSha256)});
