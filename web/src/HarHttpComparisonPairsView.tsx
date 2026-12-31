import {httpComparisonTitles,httpComparisonDescriptions,httpComparisonLabels,isHttpComparisonRule,type HarHttpComparisonPair} from './storedHarHttpComparison';
import type {Counts} from './harHttpComparison';
import type {StoredRule} from './storedImport';

export function HarHttpComparisonCountsView({counts:c,observationAt,freshness}:{counts:Counts;observationAt?:string|null;freshness?:string}){
 return <div className="notice" aria-label="Метаданные сохранённых пар HTTP (HAR)"><p>Сохранённые данные владельца, подлинность не подтверждена.</p><p>Заявлено пар: {c.declaredPairCount}; сохранено: {c.retainedPairCount}; недоступно: {c.unavailablePairCount}. Условные GET: {c.conditional304Count+c.conditional200Count} сохранено из {c.conditionalPairCount}; варианты регистра: {c.lowercase301Count+c.lowercaseBoth200Count} из {c.lowercasePairCount}. Это количества наблюдений и деклараций, не доля охвата.</p>{observationAt!==undefined&&<p>{observationAt===null?'Нет сохранённого начала пары; свежесть неизвестна':'Самое раннее начало сохранённой пары (UTC; не дата захвата или текущее состояние): '+observationAt}. {freshness==='STALE'?'Самая ранняя сохранённая пара вышла за срок свежести. Даже пара другого типа может сделать источник устаревшим целиком.':''}</p>}</div>
}
export function HarHttpComparisonPairsView({rule:r}:{rule:Pick<StoredRule,'ruleId'|'verdict'|'matchedEvidenceCount'|'reasonCodes'>}){
 if(!isHttpComparisonRule(r.ruleId))return null;
 return <div className="notice" aria-label={httpComparisonTitles[r.ruleId]}><strong>{httpComparisonTitles[r.ruleId]}</strong><p>{httpComparisonDescriptions[r.ruleId]}</p><p>Сохранённые данные владельца, подлинность не подтверждена. Ссылок на сохранённые пары: {r.matchedEvidenceCount}. {r.verdict==='NO_DATA'?'Недостаточно данных; это не подтверждает отсутствие проблем.':''} {r.reasonCodes.map(c=>httpComparisonLabels[c]??c).join(', ')}</p></div>
}
export function HarHttpComparisonEvidenceView({pair:p}:{pair:HarHttpComparisonPair}){
 const o=p.observation,conditional=p.family==='CONDITIONAL_GET';
 return <div aria-label="Сохранённая пара HTTP (HAR)"><p>Пара №{p.pairOrdinal} · исходные строки №{p.firstNativeOrdinal} и №{p.secondNativeOrdinal} · UTC {o.firstStartedAt} — {o.secondStartedAt} · HTTP {o.firstStatus} / {o.secondStatus}.</p>
 <p>{p.outcome==='CONDITIONAL_304_REPORTED'?'После отправки обоих валидаторов в сохранённой паре записан HTTP 304':p.outcome==='CONDITIONAL_200_REPORTED'?'Записан HTTP 200 и положительный размер тела по отчёту':p.outcome==='LOWERCASE_301_REPORTED'?'В записи варианта регистра — HTTP 301, записанный Location соответствует нижнему варианту, второй записанный ответ 200':'В обеих записях HTTP 200; это не доказывает дубль или нарушение canonical'}.</p>
 {conditional&&'baselineEtag' in o&&<p>Отчёт указывает по одному допустимому ETag и Last-Modified; отправленные значения совпадают буквально. Возвращённые ETag: {o.repeatEtag}; Last-Modified: {o.repeatLastModified}. Метка размера тела: {o.repeatBodySize}.</p>}
 <p>Accept: {o.accept}; Accept-Language: {o.acceptLanguage}; Accept-Encoding: {o.acceptEncoding}; Accept-Charset: {o.acceptCharset}; Vary: {o.varyNames.join(', ')||'оба отсутствуют'}.</p><p>{httpComparisonDescriptions[conditional?'M-24':'M-X3']}</p><p>Сохранённые данные владельца, подлинность не подтверждена.</p></div>
}
