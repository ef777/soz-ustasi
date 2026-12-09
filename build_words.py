import gzip, json, re, sys, random, collections
gz, freq, out = sys.argv[1], sys.argv[2], sys.argv[3]
random.seed(7)
rank = {}
for i, line in enumerate(open(freq, encoding='utf-8')):
    w = line.split(' ')[0]
    rank.setdefault(w, i + 1)

def up(s):
    s = s.replace('i', 'İ').replace('ı', 'I').upper()
    return s.replace('Â', 'A').replace('Î', 'İ').replace('Û', 'U')
def low(s):
    return s.replace('İ', 'i').replace('I', 'ı').lower()
OK = re.compile(r'^[a-zçğıöşüâîû]+$')
BAD_TAGS = {'argo', 'kaba konuşmada', 'hakaret', 'alay yollu', 'şaka yollu'}
TECH = {'bitki bilimi', 'hayvan bilimi', 'kimya', 'tıp', 'dil bilgisi', 'fizik', 'matematik', 'jeoloji', 'anatomi',
        'biyoloji', 'denizcilik', 'teknik', 'mimarlık', 'ekonomi', 'felsefe', 'gök bilimi', 'mineraloji', 'ruh bilimi',
        'hukuk', 'bilişim', 'askerlik', 'sinema', 'spor', 'müzik', 'edebiyat', 'tiyatro', 'coğrafya', 'kimya, biyoloji',
        'eczacılık', 'mantık', 'meteoroloji', 'toplum bilimi', 'din b. ve inanç', 'yerel', 'halk ağzında', 'eskimiş',
        'tarih', 'sanat', 'tasavvuf', 'ticaret', 'veteriner hekimliği', 'mitoloji', 'televizyon', 'elektrik', 'metal'}
LATIN = re.compile(r'\s*\((?=[^)]*[A-Z][a-z]+ [a-z]+)[^)]*\)')
seen = {}
n = 0
with gzip.open(gz, 'rb') as f:
    text = f.read().decode('utf-16')
for line in text.splitlines():
    line = line.strip()
    if not line.startswith('{'): continue
    try: d = json.loads(line)
    except Exception: continue
    n += 1
    m = (d.get('madde') or '').strip()
    if not OK.match(m) or d.get('ozel_mi') == '1': continue
    W = up(m); L = len(W)
    if L < 4 or L > 10 or W in seen: continue
    al = d.get('anlamlarListe') or []
    if not al: continue
    a = sorted(al, key=lambda x: int(x.get('anlam_sira') or 0))[0]
    tags = {t.get('tam_adi', '') for t in (a.get('ozellikler_liste') or a.get('ozelliklerListe') or [])}
    if tags & BAD_TAGS: continue
    clue = (a.get('anlam') or '').strip()
    clue = LATIN.sub('', clue).strip().rstrip('.').strip()
    clue = re.sub(r'\s+', ' ', clue)
    if len(clue) < 4 or len(clue) > 150 or '►' in clue or 'bkz' in clue.lower() or '|' in clue: continue
    stem = low(W)[:max(3, min(5, L - 2))]
    cl = low(clue)
    if stem in cl.replace('â', 'a').replace('î', 'i').replace('û', 'u'): continue
    if re.search(r'\b(seks|cinsel|fahişe|orospu|kahpe|ibne|penis|vajina|tecavüz)', cl): continue
    clue = clue[0].upper() + clue[1:]
    r = rank.get(low(m)) or rank.get(m)
    tech = bool(tags & TECH)
    verb = d.get('fiil') == '1' or a.get('fiil') == '1' or re.search(r'(mek|mak)$', m)
    seen[W] = dict(w=W, c=clue, r=r, tech=tech, verb=bool(verb), L=L)

kolay, normal, zor, uzman = [], [], [], []
for e in seen.values():
    r = e['r']
    if r and r <= 7000: kolay.append(e)
    elif r and r <= 30000: normal.append(e)
    elif (r and not e['tech']) or (not r and not e['tech'] and not e['verb']): zor.append(e)
    else: uzman.append(e)
def cap(lst, perlen):
    by = collections.defaultdict(list)
    for e in lst: by[e['L']].append(e)
    res = []
    for L in range(4, 11):
        b = by[L]; random.shuffle(b); res += b[:perlen]
    return res
pools = {'kolay': kolay, 'normal': normal, 'zor': cap(zor, 1600), 'uzman': cap(uzman, 1200)}
js = {}
for k, lst in pools.items():
    cnt = collections.Counter(e['L'] for e in lst)
    print(k, len(lst), dict(sorted(cnt.items())))
    js[k] = '\n'.join(f"{e['w']}|{e['c']}" for e in sorted(lst, key=lambda e: e['L']))
print('entries read', n, 'kept', len(seen))
with open(out, 'w', encoding='utf-8') as f:
    f.write('// Kaynak: TDK Güncel Türkçe Sözlük verisi (github.com/Kabraxist/guncel-turkce-sozluk-stardict) + FrequencyWords sıklık listesi\n')
    f.write('window.WORDS=' + json.dumps(js, ensure_ascii=False) + ';\n')
for k in pools:
    print('--', k); [print('  ', e['w'], '|', e['c']) for e in random.sample(pools[k], 6)]
