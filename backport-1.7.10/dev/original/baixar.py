"""Baixa da Mojang as bibliotecas do 1.21.1, para o cliente original servir de referência. Nada disso vai para o jar."""
import json,os,urllib.request,hashlib,concurrent.futures as c
def get(u,p,sha=None):
    if os.path.exists(p) and (not sha or hashlib.sha1(open(p,'rb').read()).hexdigest()==sha): return
    os.makedirs(os.path.dirname(p) or '.',exist_ok=True)
    d=urllib.request.urlopen(u,timeout=60).read()
    assert not sha or hashlib.sha1(d).hexdigest()==sha,u
    open(p,'wb').write(d)
os.chdir(os.path.expanduser('~/create-dev/ref121'))
get('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json','manifest.json')
v=[x for x in json.load(open('manifest.json'))['versions'] if x['id']=='1.21.1'][0]
get(v['url'],'1.21.1.json',v['sha1']); j=json.load(open('1.21.1.json'))
libs=[]
for l in j['libraries']:
    ok=True
    if 'rules' in l: ok=any(r['action']=='allow' and r.get('os',{}).get('name','linux')=='linux' for r in l['rules'])
    if ok: a=l['downloads']['artifact']; libs.append((a['url'],'libs/'+a['path'],a['sha1']))
with c.ThreadPoolExecutor(8) as e: list(e.map(lambda x:get(*x),libs))
a=j['assetIndex']; get(a['url'],'assets/indexes/'+a['id']+'.json',a['sha1'])
open('cp.txt','w').write(':'.join(os.path.abspath(p) for _,p,_ in libs))
get(j['downloads']['client']['url'],'client.jar',j['downloads']['client']['sha1'])
