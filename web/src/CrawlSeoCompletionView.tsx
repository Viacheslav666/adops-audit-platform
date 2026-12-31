import {crawlCompletionDescription,crawlCompletionTitle,type CrawlSeoCompletion} from './storedCrawlSeoCompletion';
export function CrawlSeoCompletionView({row}:{row:CrawlSeoCompletion}){
 return <div aria-label={crawlCompletionTitle}><strong>{crawlCompletionTitle}</strong><p>{crawlCompletionDescription}.</p><p>Начало обхода (UTC): {row.crawlStartedAt}</p><p>Завершение обхода (UTC): {row.crawlFinishedAt}</p><p>Длительность (секунд): {row.durationSeconds}</p><p>Страниц по данным CrawlSEO: {row.pagesFound}</p></div>
}
