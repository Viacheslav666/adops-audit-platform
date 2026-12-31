import {lighthouseMetaDescription,lighthouseMetaTitle,type LighthouseReportMeta} from './storedLighthouseMeta';
const audits={JS_UNUSED:'Неиспользуемый JavaScript',CSS_UNUSED:'Неиспользуемый CSS',IMAGE_RESPONSIVE:'Размеры адаптивных изображений'} as const;
const states={MEASURED:'Измерено',MISSING:'Нет в отчёте',UNAVAILABLE:'Недоступно'} as const;
export function LighthouseReportMetaView({row}:{row:LighthouseReportMeta}){
 const {width,height,dprMilli}=row.configuredViewport,dpr=Math.floor(dprMilli/1000)+'.'+String(dprMilli%1000).padStart(3,'0');
 return <div aria-label={lighthouseMetaTitle}><strong>{lighthouseMetaTitle}</strong><p>{lighthouseMetaDescription}.</p><p>Владелец указал: {row.declaredOrigin==='PSI_NATIVE_LHR_EXPORT'?'PSI':'OpenSEO'}</p><p>Версия Lighthouse: {row.lighthouseVersion}</p><p>Наблюдение (UTC): {row.observedAt}</p><p>Настроенный профиль: {row.formFactor==='mobile'?'мобильный':'настольный'} · {width} × {height} · DPR {dpr}</p><ul>{row.auditStates.map(a=><li key={a.auditKind}>{audits[a.auditKind]}: {states[a.state]}</li>)}</ul><p>Измеренная диагностика может содержать ноль записей. Это не подтверждение отсутствия ошибок.</p></div>
}
