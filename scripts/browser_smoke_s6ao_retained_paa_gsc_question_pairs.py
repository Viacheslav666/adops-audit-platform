"""V080 actual local UI/API with original V034 CSV and V045 native owner import.
No external provider/target navigation or acquisition. Viewer role is UI-only mock.
"""
import base64, hashlib, csv, io, json, os, re, subprocess, time, uuid
from datetime import datetime, timedelta, timezone, time as wall_time
from pathlib import Path
from urllib.parse import urlparse
from zoneinfo import ZoneInfo
from playwright.sync_api import sync_playwright, expect
from synthetic_paa_gsc_question_pairs_fixture import normalized_fixture, question_title, QUERY_PREFIX

if os.environ.get('ADOPS_SMOKE')!='fixture' or os.environ.get('ADOPS_PAA_GSC_QUESTION_PAIRS_UI_SMOKE')!='fixture' or os.environ.get('ADOPS_DEV_USERNAME')!='fixture-owner':
    raise SystemExit('Explicit isolated fixture opt-in required')
base=os.environ.get('ADOPS_SMOKE_WEB_URL','http://127.0.0.1:13000').rstrip('/')
origin=urlparse(base)
if not(origin.scheme=='http' and origin.hostname=='127.0.0.1' and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit('Loopback fixture only')
workspace='d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b';catalog='2026-12-23-v1'
project_name='V080 Synthetic Fixture '+str(time.time_ns());qid='v080-browser';private_page='https://example.com/synthetic-v080-private-page'
seed_text=QUERY_PREFIX+qid;one=question_title(qid,1);two=question_title(qid,2)
private=(seed_text,one,two,private_page);J='GSC_QUERY_PAGE_DAY_CSV';S='SERP_ADVANCED_OWNER';rev='stored-import-evaluator-v38'
kinds={'N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q'}
missing=['BUDGETED_PAA_EXPANSION_SELECTION','EDITORIAL_ANSWER_ACCURACY_REVIEW','INDEPENDENT_GSC_SOURCE_VERIFICATION','INDEPENDENT_SERP_SOURCE_VERIFICATION','PAGE_ANSWER_CONTENT_INSPECTION','REPRESENTATIVE_TOPIC_QUESTION_INVENTORY','SEMANTIC_QUESTION_DEDUPLICATION','VERIFIED_QUERY_MARKET_LANGUAGE_CONTEXT']
pos='RETAINED_N09_LITERAL_PAA_GSC_QUERY_PAIRS'
label='Сохранённые совпадения вопросов PAA и запросов GSC'
policy={'seedRowOrdinal':1,'country':'USA','locationCode':2840,'device':'DESKTOP','ownerDeclaredMarketPair':True}
H=lambda x:hashlib.sha256(x.encode('utf-8')).hexdigest()
pt=ZoneInfo('America/Los_Angeles');day=datetime.now(pt).date()-timedelta(days=1)
obs=datetime.combine(day,wall_time(12),pt).astimezone(timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')
date=day.isoformat();start=(day-timedelta(days=55)).isoformat()

with sync_playwright() as pw:
    executable=os.environ.get('ADOPS_CHROMIUM');browser=pw.chromium.launch(**({'executable_path':executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={'width':1440,'height':900},service_workers='block',accept_downloads=True)
        blocked,leaks,ui_posts,details=[],[],[],[]
        project=plan_path=run_path=jp=jc=sp=sc=config_path=None
        viewer=False;allow_ui=None
        def local_only(route):
            req=route.request;u=urlparse(req.url)
            if (u.scheme,u.hostname,u.port)!=(origin.scheme,origin.hostname,origin.port):
                blocked.append('external origin');route.abort();return
            if viewer and req.method=='GET' and u.path=='/api/v1/workspaces':
                response=route.fetch(max_redirects=0);assert response.status==200;body=response.json()
                for item in body['items']:
                    if item['id']==workspace:item['role']='VIEWER'
                route.fulfill(response=response,json=body);return
            if req.method=='GET':
                if any(x and u.path.startswith(x+'/') for x in (jc,sc)):
                    details.append(u.path)
                route.continue_();return
            if req.method=='POST' and u.path in (plan_path,run_path):
                if viewer or u.path!=allow_ui or u.query:
                    blocked.append('unexpected stored mutation');route.abort();return
                assert req.headers.get('x-workspace-id')==workspace
                ui_posts.append((u.path,req.headers.get('idempotency-key'),req.post_data_json));route.continue_();return
            if req.method=='POST' and u.path in ('/login','/api/v1/projects',config_path):route.continue_();return
            blocked.append('unexpected mutation');route.abort()
        context.route('**/*',local_only);page=context.new_page()
        def guard(text):
            if any(x in text for x in private):leaks.append('raw fixture in browser log')
        page.on('console',lambda m:guard(m.text));page.on('pageerror',lambda e:guard(str(e)))
        page.goto(base+'/',wait_until='domcontentloaded');page.get_by_role('link',name='Войти',exact=True).click()
        page.locator('input[name=username]').fill('fixture-owner');page.locator('input[name=password]').fill(os.environ['ADOPS_DEV_PASSWORD']);page.locator('button[type=submit]').click()
        expect(page.get_by_text('Версия каталога: '+catalog,exact=True)).to_be_visible(timeout=20000)
        page.get_by_role('combobox',name='Рабочая область',exact=True).select_option(value=workspace)
        page.get_by_label('Название',exact=True).fill(project_name);page.get_by_label('Адрес сайта',exact=True).fill('https://example.com/')
        page.get_by_role('button',name='Создать проект',exact=True).click();expect(page.get_by_role('heading',name=project_name,exact=True)).to_be_visible(timeout=20000)
        selector=page.get_by_role('combobox',name='Проект',exact=True);option=selector.locator('option').filter(has_text=re.compile(rf'^{re.escape(project_name)} · версия 1$'))
        expect(option).to_have_count(1);p=option.get_attribute('value');assert p and re.fullmatch(r'[a-f0-9-]{36}',p)
        project='/api/v1/projects/'+p;plan_path=project+'/stored-import-plans';run_path=project+'/stored-import-runs';config_path=project+'/config-versions'
        jp=project+'/gsc-query-page-day-import-previews';jc=project+'/gsc-query-page-day-imports';sp=project+'/serp-advanced-import-previews';sc=project+'/serp-advanced-imports'
        headers={'Accept':'application/json','X-Workspace-Id':workspace}
        def read(endpoint):
            assert endpoint.startswith('/api/v1/');response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200, f'Expected successful local GET, got {response.status}'
            return response.json()
        def post(endpoint,body,key=None,status=201):
            assert endpoint in (jp,jc,sp,sc,plan_path,run_path)
            csrf=read('/api/v1/csrf');h={**headers,csrf['headerName']:csrf['token'],'Content-Type':'application/json'}
            if key:h['Idempotency-Key']=key
            response=page.request.post(base+endpoint,headers=h,data=body,max_redirects=0,timeout=30000);got=response.json()
            if response.status!=status:
                code=got.get('code') if isinstance(got,dict) else None
                if not isinstance(code,str) or not re.fullmatch(r'[A-Z0-9_]{1,80}',code):code='UNAVAILABLE'
                raise AssertionError(f'Local V080 expected HTTP {status}, got {response.status} {code}')
            return got
        cfg=read(project)['configVersionId'];assert read(jc)==read(sc)==read(run_path)=={'items':[],'total':0}
        def joint_import():
            buf=io.StringIO(newline='');w=csv.writer(buf,lineterminator='\n');w.writerow(['date','query','page','country','device','clicks','impressions','ctr','position'])
            w.writerow([date,seed_text,private_page,'USA','DESKTOP',1,7,'0.1',2]);w.writerow([date,one,private_page,'USA','DESKTOP',1,4,'0.2',3])
            w.writerow([date,two,private_page,'USA','DESKTOP',1,3,'0.1',4]);w.writerow([date,one,private_page+'-other','USA','DESKTOP',1,8,'0.1',3])
            w.writerow([(day-timedelta(days=1)).isoformat(),one,private_page,'USA','DESKTOP',1,5,'0.1',3])
            raw=buf.getvalue().encode('utf-8');pv=post(jp,{'configVersionId':cfg,'propertyType':'DOMAIN','siteProperty':'sc-domain:example.com','expectedDomain':'example.com','dateStart':start,'dateEnd':date,'searchType':'WEB','scope':'OVERALL','dataStateDeclared':'FINAL','country':'USA','device':'DESKTOP','sourceTimeZone':'America/Los_Angeles','grain':'QUERY_PAGE_DAY_COUNTRY_DEVICE','confirmOnlyDeclaredFilters':True,'fileBase64':base64.b64encode(raw).decode('ascii')})
            row=post(jc,{'previewId':pv['previewId'],'previewHash':pv['previewHash'],'confirmOwnerUpload':True},str(uuid.uuid4()));d=read(jc+'/'+row['importId']);r=d['receipt']
            assert r['rowCount']==5 and r['rows'][0]['querySha256']==H(seed_text) and r['rows'][0]['urlSha256']==H(private_page) and r['rows'][0]['impressions']==7
            return row
        def serp_import(variant):
            raw=normalized_fixture(variant,qid,obs);masked=json.loads(raw);pv=post(sp,{'configVersionId':cfg,'catalogVersionId':catalog,'fileBase64':base64.b64encode(raw).decode('ascii'),'alreadyHeldNativeReport':True,'authorizedProjectScope':True,'noPersonalSecretsOrRestrictedData':True,'acknowledgeUnverifiedAndNoCoverage':True})
            row=post(sc,{'previewId':pv['previewId'],'previewHash':pv['previewHash'],'confirmImport':True},str(uuid.uuid4()))
            assert row['receipt']==pv['receipt'] and row['receipt']['items']==masked['items'] and row['receipt']['observedAt']==obs
            return row
        j=joint_import();s=serp_import('seed');corrected=serp_import('corrected');empty=serp_import('empty')
        jref={'source':J,'importId':j['importId']};sref={'source':S,'importId':s['importId']};ref=lambda row:{'source':S,'importId':row['importId']}
        # Derive original dense ordinal from actual retained item rows (BLOCK majors, QUESTION children) in seed fixture, not PAA-only row number.
        original=s['receipt']['items'];assert original[0]['itemOrdinal']==1
        flats=[];flat=0;seen=set();row_ord={H(seed_text):1,H(one):2,H(two):3}
        for item in original:
            flat+=1
            if item['type']=='PEOPLE_ALSO_ASK':
                for q in item['details']['questions']:
                    flat+=1;h=q['questionSha256']
                    if h not in seen:seen.add(h);flats.append((row_ord[h],flat,item['itemOrdinal'],q['questionOrdinal']))
            elif item['type']=='AI_OVERVIEW':
                # In this original seed fixture AIO is after both PAA blocks; actual ordinal of PAA unaffected.
                assert len(flats)==3
        assert [x[0] for x in flats]==[1,2,3]
        want_seed={'seedRowOrdinal':1,'reportDate':date,'impressions':7,'country':'USA','device':'DESKTOP','locationCode':2840,'serpObservedAt':obs}
        stored=page.get_by_role('region',name='Локальная оценка сохранённых импортов',exact=True);opener=stored.get_by_role('button',name='Открыть локальную оценку',exact=True)
        prepare=stored.get_by_role('button',name='Подготовить неизменяемый локальный план',exact=True);launch=stored.get_by_role('button',name='Выполнить локальную оценку сохранённых импортов',exact=True)
        result=stored.get_by_role('region',name='Результаты локальной оценки',exact=True);jc_ui=stored.get_by_role('combobox',name='Подтверждённый совместный импорт GSC',exact=True);sc_ui=stored.get_by_role('combobox',name='Подтверждённый локальный импорт SERP',exact=True)
        def reselect():
            page.reload(wait_until='domcontentloaded');expect(page.get_by_text('Версия каталога: '+catalog,exact=True)).to_be_visible(timeout=20000)
            page.get_by_role('combobox',name='Рабочая область',exact=True).select_option(value=workspace);selector.select_option(value=p)
            expect(page.get_by_role('heading',name=project_name,exact=True)).to_be_visible(timeout=20000)
        def open_stored():
            if opener.is_visible():opener.click()
        def open_rules():
            section=stored.locator('details').filter(has=page.get_by_text('Выбор правил каталога',exact=True));expect(section).to_have_count(1)
            if section.get_attribute('open') is None:section.locator('summary').click()
        def request(rules,sources,pol=None):
            return {'configVersionId':cfg,'catalogVersionId':catalog,'ruleIds':rules,'sourceImports':sources,'maxAgeDays':30,'importantUrlSha256':[],**({'n09Policy':pol} if pol is not None else {})}
        def scenario(rules,sources,pol=None,legacy=None):
            plan=post(plan_path,{**request(rules,sources,pol),**({'jointPolicies':legacy} if legacy is not None else {})});key=str(uuid.uuid4());run=post(run_path,{'planId':plan['planId'],'planHash':plan['planHash']},key);return plan,run,key
        def parts(runid):
            rr=read(run_path+'/'+runid+'/rules')['items'];ev=read(run_path+'/'+runid+'/evidence')['items'];return rr,ev,{e['evidenceId']:e for e in ev}
        def check(plan,run,reason=pos,extras=()):
            assert plan['evaluatorRevision']==run['evaluatorRevision']==rev and run['verdictCounts']['PASS']==0 and run['quality'] is None
            rr,ev,ids=parts(run['runId']);r=next(x for x in rr if x['ruleId']=='N-09')
            assert set(r)=={'ruleId','status','verdict','complete','reasonCodes','missingSources','evidenceIds','matchedEvidenceCount','omittedEvidenceCount'} and r['reasonCodes']==[reason]
            assert r['status']=='COMPLETED' and r['complete'] is False and r['omittedEvidenceCount']==0 and r['missingSources']==sorted(missing+list(extras))
            ordered=[ids[i] for i in r['evidenceIds']]
            assert set(r['evidenceIds'])=={e['evidenceId'] for e in ev if e['kind'] in kinds} and all(set(r['evidenceIds']).isdisjoint(x['evidenceIds']) for x in rr if x['ruleId']!='N-09')
            if reason==pos:
                assert r['verdict']=='PARTIAL' and r['matchedEvidenceCount']==len(ordered)==7 and plan['n09Policy']==policy
                snapshots={x['source']:x for x in plan['sources']};assert all(snapshots[x]['freshness']=='FRESH' for x in (J,S))
                def exact(e,kind,field,typed,source,ordinal):
                    assert set(e)=={'evidenceId','source','importId','normalizedSha256','kind','ordinal','sourceTrust',field}
                    assert e['source']==source and e['importId']==snapshots[source]['importId'] and e['normalizedSha256']==snapshots[source]['normalizedSha256'] and e['sourceTrust']=='OWNER_UPLOADED_UNVERIFIED' and e['ordinal']==ordinal and e['kind']==kind and e[field]==typed
                exact(ordered[0],'N09_GSC_SEED','n09GscSeed',want_seed,J,1)
                for i,(gor,ser,item,q) in enumerate(flats):
                    rel={'seedRowOrdinal':1,'gscRowOrdinal':gor,'serpFlatOrdinal':ser,'itemOrdinal':item,'questionOrdinal':q,'reportDate':date,'device':'DESKTOP'}
                    exact(ordered[2*i+1],'N09_GSC_QUERY','n09GscQuery',{**rel,'impressions':{1:7,2:4,3:3}[gor],'country':'USA'},J,gor)
                    exact(ordered[2*i+2],'N09_SERP_Q','n09SerpQuestion',{**rel,'locationCode':2840,'observedAt':obs},S,ser)
            else:assert r['verdict']=='NO_DATA' and r['matchedEvidenceCount']==0 and not ordered
            return rr,ev
        def visible(plan,run,initial_ev,container=result):
            expect(container.get_by_label(label,exact=True)).to_have_count(1,timeout=20000)
            expect(container.get_by_label(label,exact=True).get_by_text('Совпавших пар: 3; сохранено пар: 3; не включено пар по лимиту: 0.',exact=False)).to_be_visible(timeout=20000)
            expect(container.get_by_text('Исходная строка GSC для привязки',exact=True)).to_have_count(1)
            expect(container.get_by_text('Совпавшая строка GSC',exact=True)).to_have_count(3)
            expect(container.get_by_text('Совпавший сохранённый вопрос PAA',exact=True)).to_have_count(3)
            expect(container.get_by_text('Исходная строка также входит в совпавшую пару.',exact=True)).to_have_count(1)
            for e in initial_ev:
                typed=next(k for k in ('n09GscSeed','n09GscQuery','n09SerpQuestion') if k in e)
                # Both local and dashboard cards must hide all raw hashes/text; exact evidence API equality separately asserted.
                locator=container.get_by_text({'n09GscSeed':'Исходная строка GSC для привязки','n09GscQuery':'Совпавшая строка GSC','n09SerpQuestion':'Совпавший сохранённый вопрос PAA'}[typed],exact=True)
                for card in locator.all():
                    expect(card).to_be_visible(timeout=20000)
                    txt=card.locator('xpath=ancestor::li[1]').inner_text();assert e['normalizedSha256'][:12] not in txt
                    assert all(x not in txt for x in private)
        # Browser actual explicit chooser and seed attestation; do not programmatically auto-select from equality.
        reselect();open_stored();open_rules();stored.get_by_role('checkbox',name=re.compile(r'^N-09 ·')).check()
        expect(jc_ui).to_have_value('');expect(sc_ui).to_have_value('');expect(prepare).to_be_disabled()
        expect(jc_ui.locator(f'option[value="{j["importId"]}"]')).to_have_count(1,timeout=20000)
        expect(sc_ui.locator(f'option[value="{s["importId"]}"]')).to_have_count(1,timeout=20000)
        sc_ui.select_option(s['importId']);with_detail=jc+'/'+j['importId']
        with page.expect_response(lambda r:r.url==base+with_detail and r.request.method=='GET',timeout=20000) as detail_response:jc_ui.select_option(j['importId'])
        assert detail_response.value.status==200
        seed=stored.get_by_role('combobox',name='Исходная строка GSC для N-09',exact=True);attest=stored.get_by_role('checkbox',name='Подтверждаю заявленное сопоставление рынка N-09',exact=True)
        expect(seed).to_have_value('');expect(seed.locator('option[value="1"]')).to_have_count(1,timeout=20000)
        seed.select_option('1');expect(attest).not_to_be_checked();attest.check();expect(prepare).to_be_enabled(timeout=20000)
        assert details==[with_detail] and not ui_posts
        stored.get_by_label('Максимальный возраст источника (дней)',exact=True).fill('30')
        allow_ui=plan_path
        with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=='POST',timeout=30000) as response:prepare.click()
        allow_ui=None;assert response.value.status==201;frozen=response.value.json();assert frozen['n09Policy']==policy and frozen['supportedRuleIds']==['N-09'] and frozen['unsupportedRuleIds']==[]
        assert ui_posts[0][2]['n09Policy']==policy and {x['importId'] for x in ui_posts[0][2]['sourceImports']}=={j['importId'],s['importId']}
        expect(launch).to_be_disabled();stored.get_by_role('checkbox',name=re.compile(r'^Подтверждаю локальную оценку')).check();allow_ui=run_path
        with page.expect_response(lambda r:r.url==base+run_path and r.request.method=='POST',timeout=30000) as response:launch.click()
        allow_ui=None;assert response.value.status==201;run=response.value.json();key=ui_posts[1][1];assert key and re.fullmatch(r'[A-Za-z0-9._:-]{16,128}',key)
        rid=run['runId'];first_rr,first_ev=check(frozen,run);visible(frozen,run,first_ev)
        assert details==[with_detail] and len(ui_posts)==2
        absent_plan,absent_run,_=scenario(['N-09'],[jref,sref]);assert 'n09Policy' not in absent_plan;check(absent_plan,absent_run,'N09_OWNER_MARKET_SEED_POLICY_REQUIRED',['OWNER_DECLARED_N09_MARKET_SEED_POLICY'])
        cplan,crun,_=scenario(['N-09'],[jref,ref(corrected)],policy);check(cplan,crun,'N09_SERP_CORRECTION_REPORTED',['SERP_WITHOUT_REPORTED_CORRECTION'])
        eplan,erun,_=scenario(['N-09'],[jref,ref(empty)],policy);check(eplan,erun,'NO_RETAINED_N09_QUESTION_PAIR',['RETAINED_N09_LITERAL_QUESTION_PAIRS'])
        miss_plan,miss_run,_=scenario(['N-09','N-04'],[sref]);rr,_=check(miss_plan,miss_run,'OWNER_SELECTED_N09_SOURCES_REQUIRED',['OWNER_SELECTED_GSC_JOINT_REPORT']);assert next(x for x in rr if x['ruleId']=='N-04')['verdict']=='PARTIAL'
        old_plan,old_run,old_key=scenario(['N-04'],[sref]);old_rr,old_ev,old_ids=parts(old_run['runId'])
        mp,mr,_=scenario(['N-09','N-04'],[jref,sref],policy);rr,ev=check(mp,mr);new_ids={x['evidenceId']:x for x in ev}
        def comparable(r,ids):return ({k:v for k,v in r.items() if k!='evidenceIds'},[{k:v for k,v in ids[x].items() if k!='evidenceId'} for x in r['evidenceIds']])
        assert comparable(old_rr[0],old_ids)==comparable(next(x for x in rr if x['ruleId']=='N-04'),new_ids)
        a,b=sorted([H(private_page),H(private_page+'-other')])
        legacy=[{'ruleId':'N-05','mappings':[{'querySha256':H(one),'country':'USA','device':'DESKTOP','expectedUrlSha256':H(private_page+'-other'),'allowedAlternativeUrlSha256':[]}]},
                {'ruleId':'F-08','pairs':[{'querySha256':H(one),'country':'USA','device':'DESKTOP','urlASha256':a,'urlBSha256':b}]}]
        lj,lr,_=scenario(['N-05','F-08'],[jref],legacy=legacy);ljr,lje,ljid=parts(lr['runId']);assert lj['evaluatorRevision']=='stored-import-evaluator-v7'
        mj,mjr,_=scenario(['N-09','N-05','F-08'],[jref,sref],policy,legacy);rr,ev=check(mj,mjr);mjids={e['evidenceId']:e for e in ev}
        for old in ljr:assert comparable(old,ljid)==comparable(next(x for x in rr if x['ruleId']==old['ruleId']),mjids)
        miss_s,miss_s_run,_=scenario(['N-09','N-05','F-08'],[jref],legacy=legacy);check(miss_s,miss_s_run,'OWNER_SELECTED_N09_SOURCES_REQUIRED',['OWNER_SELECTED_STANDALONE_SERP_REPORT'])
        for bad in (None,{**policy,'country':'GBR'},{**policy,'locationCode':2826},{**policy,'ownerDeclaredMarketPair':False}):
            invalid=post(plan_path,{**request(['N-09'],[jref,sref]),'n09Policy':bad},status=400);assert invalid['code']=='INVALID_N09_POLICY'
        for badref,other in (({'source':J,'importId':str(uuid.uuid4())},sref),({'source':S,'importId':str(uuid.uuid4())},jref)):
            invalid=post(plan_path,request(['N-09'],[badref,other],policy),status=409);assert invalid['code']=='SOURCE_IMPORT_UNAVAILABLE'
        actor=read('/api/v1/me')['username'];assert actor=='fixture-owner'
        def corrupt_fixture(mode):
            helper=Path(__file__).parent/'fixtures'/'v080_paa_serp_corruption.sql';cmd=['docker','compose','exec','-T','db','psql','-qAt','-U',os.environ.get('POSTGRES_USER','adops_dev'),'-d',os.environ.get('POSTGRES_DB','adops'),'-v','workspace='+workspace,'-v','project='+p,'-v','config='+cfg,'-v','owner='+actor,'-v','import_id='+s['importId'],'-v','fixture_token=V080_LOCAL_SYNTHETIC_ONLY','-v','fixture_mode='+mode,'-f','/dev/stdin']
            completed=subprocess.run(cmd,input=helper.read_bytes(),capture_output=True,timeout=60);assert completed.returncode==0,'Local guarded V080 fixture failed'
        before=read(run_path)
        try:
            corrupt_fixture('corrupt');bad=post(plan_path,request(['N-09','N-04'],[jref,sref],policy),status=500);assert bad['code']=='INVALID_STORED_SOURCE' and all(x not in json.dumps(bad) for x in private)
            failure=page.request.get(base+run_path+'/'+rid+'/evidence',headers=headers,max_redirects=0,timeout=20000);assert failure.status==500 and failure.json()['code']=='INVALID_STORED_SOURCE' and all(x not in failure.text() for x in private)
        finally:corrupt_fixture('restore')
        assert read(run_path)==before and check(frozen,run)==(first_rr,first_ev)
        expected_details=details.copy();reselect();open_stored();assert read(run_path)==before
        stored.get_by_role('button',name=re.compile(re.escape(rid)+r'$')).click();visible(frozen,run,first_ev)
        assert details==expected_details and len(ui_posts)==2
        page.get_by_role('button',name='Создать новую версию настроек',exact=True).click();pages=page.get_by_label('Лимит страниц',exact=True);pages.fill('123' if pages.input_value()!='123' else '124')
        page.get_by_role('button',name='Сохранить новую версию',exact=True).click();expect(page.get_by_text(re.compile(r'^Версия настроек №2 ·'))).to_be_visible(timeout=20000)
        assert read(project)['configVersionId']!=cfg
        assert post(run_path,{'planId':frozen['planId'],'planHash':frozen['planHash']},key)==run
        assert post(run_path,{'planId':old_plan['planId'],'planHash':old_plan['planHash']},old_key)==old_run
        assert read(plan_path+'/'+frozen['planId'])==frozen and check(frozen,run)==(first_rr,first_ev) and read(run_path)==before
        dash=page.get_by_role('region',name='Сводный аудит',exact=True);dash.get_by_role('button',name='Открыть сводный аудит',exact=True).click();sel=dash.locator('#summary-stored')
        expect(sel.locator(f'option[value="{rid}"]')).to_have_count(1,timeout=20000);sel.select_option(rid);dash.get_by_role('button',name='Собрать сводку из выбранных данных',exact=True).click()
        expect(dash.get_by_role('region',name='Собранная сводка аудита',exact=True)).to_be_visible(timeout=30000)
        related=dash.get_by_text('Связанные доказательства (7)',exact=True);expect(related).to_have_count(1);related.click();visible(frozen,run,first_ev,dash)
        with page.expect_download(timeout=20000) as downloaded:dash.get_by_role('button',name='Скачать JSON-снимок сводного аудита',exact=True).click()
        raw=downloaded.value.path().read_text();snap=json.loads(raw);index=snap['stored'];assert snap['schemaVersion']=='adops-dashboard-v8' and index['run']['quality'] is None
        assert index['plan']['n09Policy']==policy and index['rules'][0]['evidenceIds']==first_rr[0]['evidenceIds']
        expected={e['evidenceId']:{k:v for k,v in e.items() if k!='normalizedSha256'} for e in first_ev}
        assert {e['evidenceId']:e for e in index['evidence']}==expected and all(x not in raw for x in private)
        for source in (J,S):assert next(x for x in index['plan']['sources'] if x['source']==source)['normalizedSha256']==next(e for e in first_ev if e['source']==source)['normalizedSha256']
        viewer=True;reselect();open_stored();expect(stored.get_by_text('Режим чтения: локальные планы и запуски создаёт только владелец.',exact=True)).to_be_visible(timeout=20000)
        expect(jc_ui).to_have_count(0);expect(sc_ui).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role('button',name=re.compile(re.escape(rid)+r'$')).click();visible(frozen,run,first_ev)
        wrong={'Accept':'application/json','X-Workspace-Id':str(uuid.uuid4())}
        for endpoint in (jc+'/'+j['importId'],sc+'/'+s['importId'],run_path+'/'+rid,run_path+'/'+rid+'/rules',run_path+'/'+rid+'/evidence'):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        assert not blocked and not leaks and len(ui_posts)==2 and details==expected_details
        assert read('/api/v1/catalog/versions/current/evaluation-paths/v2')['supportedEvaluationPathCount']==115 and read('/api/v1/catalog/versions/current/evaluation-paths')['supportedEvaluationPathCount']==62
        print('Browser S6ao native V034 + V045 actual explicit N09 seed and policy, three deduplicated literal pairs, absent/corrected/empty/mixed N04/N05/F08, strict400/409/500 restored, F5/replay/masked dashboard+export/mock viewer PASS; no provider/target navigation.')
    finally:browser.close()
