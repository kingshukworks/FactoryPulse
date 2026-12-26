"""Smoke test for 0013: dispatches table + RLS, lot_no/notes columns.
Run with:  rork env run -- python3 scripts/smoke_dispatch.py
Cleans up its own test users and factory with the service-role key."""
import json, os, urllib.request, urllib.error, random, string

URL = os.environ["EXPO_PUBLIC_SUPABASE_URL"]
ANON = os.environ["EXPO_PUBLIC_SUPABASE_ANON_KEY"]
SVC = os.environ["SUPABASE_SERVICE_ROLE_KEY"]

def req(method, path, key, body=None, token=None, prefer=None):
    r = urllib.request.Request(URL + path, method=method)
    r.add_header("apikey", key); r.add_header("Authorization", f"Bearer {token or key}")
    r.add_header("Content-Type", "application/json")
    if prefer: r.add_header("Prefer", prefer)
    data = json.dumps(body).encode() if body is not None else None
    try:
        with urllib.request.urlopen(r, data) as resp:
            raw = resp.read().decode()
            return resp.status, json.loads(raw) if raw else None
    except urllib.error.HTTPError as e:
        raw = e.read().decode()
        try: return e.code, json.loads(raw) if raw else None
        except Exception: return e.code, raw[:200]

def signup(email):
    pw = "Xk9#" + ''.join(random.choices(string.ascii_letters+string.digits, k=14))
    s, d = req("POST", "/auth/v1/signup", ANON, {"email": email, "password": pw})
    assert s in (200, 201), (s, d)
    return d["access_token"], d["user"]["id"]

results = []
def check(name, ok, extra=""):
    results.append((name, ok, extra))
    print(("PASS" if ok else "FAIL"), name, extra)

suffix = ''.join(random.choices(string.ascii_lowercase+string.digits, k=8))
o_tok, o_uid = signup(f"owner.{suffix}@gmail.com")
s1_tok, s1_uid = signup(f"sup1.{suffix}@gmail.com")

s, d = req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Owner", "p_factory_name": "SmokeDispatch", "p_role": "owner"}, o_tok)
fac = d if isinstance(d, str) else d[0]
s, d = req("GET", f"/rest/v1/factories?id=eq.{fac}&select=code", ANON, token=o_tok)
code = d[0]["code"]

s, d = req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Sup", "p_factory_code": code, "p_role": "supervisor"}, s1_tok)
s, d = req("POST", "/rest/v1/departments", ANON, [
    {"name": "Hot Press", "factory_id": fac, "section": "hot_press"},
    {"name": "Finishing", "factory_id": fac, "section": "finishing"},
    {"name": "Dispatch", "factory_id": fac, "section": "dispatch"},
], o_tok, "return=representation")
hp, fin, dis = d[0]["id"], d[1]["id"], d[2]["id"]
s, d = req("PATCH", f"/rest/v1/profiles?id=eq.{s1_uid}", ANON, {"department_id": dis}, o_tok)

def entry(client, dept_id, created=o_uid, tok=None):
    s, _ = req("POST", "/rest/v1/production_entries", ANON,
               {"department_id": dept_id, "factory_id": fac, "entry_date": "2026-12-26", "target_qty": 10,
                "client_id": client, "status": "open", "created_by": created}, tok or o_tok)
    s, d = req("GET", f"/rest/v1/production_entries?client_id=eq.{client}&select=id", ANON, token=o_tok)
    return d[0]["id"]

fin_entry = entry("e1"+suffix, fin)
dis_entry = entry("e2"+suffix, dis)

# --- 1. finishing_batches gains lot_no / notes ---
s, d = req("POST", "/rest/v1/finishing_batches", ANON, [{
    "factory_id": fac, "entry_id": fin_entry, "product_name": "MR Grade", "thickness_mm": 6,
    "size_length": 8.0, "size_width": 4.0, "production_date": "2026-12-24", "qty_pulled": 100,
    "lot_no": "L-101", "notes": "RF batch", "client_id": "b1"+suffix, "created_by": o_uid,
}], o_tok, "return=representation")
check("batch insert with lot_no + notes", s in (200,201) and isinstance(d, list) and len(d) == 1 and d[0]["lot_no"] == "L-101" and d[0]["notes"] == "RF batch", f"{s} {str(d)[:120]}")
bid = d[0]["id"] if isinstance(d, list) and d else None
s, d = req("PATCH", f"/rest/v1/finishing_batches?id=eq.{bid}", ANON, {"ready_dispatch": 50}, o_tok)
check("ready_dispatch set", s in (200,204), s)

# --- 2. lots gains notes ---
s, d = req("POST", "/rest/v1/lots", ANON, [{
    "factory_id": fac, "entry_id": fin_entry, "lot_number": "LOT-1", "total_qty": 10, "good_qty": 9,
    "rejected_qty": 1, "notes": "Reface face", "client_id": "l1"+suffix, "created_by": o_uid,
}], o_tok, "return=representation")
check("lot insert with notes", s in (200,201) and isinstance(d, list) and len(d) == 1 and d[0]["notes"] == "Reface face", f"{s} {str(d)[:120]}")

# --- 3. dispatches RLS ---
def dis_row(client, e, created_by, qty=10, **kw):
    return dict({"factory_id": fac, "entry_id": e, "lot_no": "L-101", "product_name": "MR Grade",
                 "thickness_mm": 6, "qty": qty, "consignee": "Sharma Traders", "vehicle_no": "WB23A1234",
                 "client_id": client, "created_by": created_by}, **kw)

s, d = req("POST", "/rest/v1/dispatches", ANON, [dis_row("d0"+suffix, fin_entry, o_uid)], o_tok, "return=representation")
check("owner inserts dispatch", s in (200,201) and isinstance(d, list) and len(d) == 1, f"{s} {str(d)[:120]}")

s, d = req("POST", "/rest/v1/dispatches", ANON, [dis_row("d1"+suffix, dis_entry, s1_uid, qty=20)], s1_tok, "return=representation")
check("dispatch-dept sup inserts dispatch on own dept entry", s in (200,201) and isinstance(d, list) and len(d) == 1, f"{s} {str(d)[:120]}")
d1 = d[0]["id"] if isinstance(d, list) and d else None

s, d = req("POST", "/rest/v1/dispatches", ANON, [dis_row("d2"+suffix, fin_entry, s1_uid)], s1_tok)
check("dispatch-dept sup blocked on other dept entry", s in (400,401,403), f"{s} {str(d)[:120]}")

s, d = req("POST", "/rest/v1/dispatches", ANON, [dis_row("d3"+suffix, dis_entry, s1_uid, qty=0)], s1_tok)
check("qty=0 rejected by check", s in (400,401,403), f"{s}")

s, d = req("GET", "/rest/v1/dispatches?select=id,lot_no,qty", ANON, token=s1_tok)
check("dispatch-dept sup reads factory dispatches", s == 200 and isinstance(d, list) and len(d) == 2, f"{s} {str(d)[:120]}")

s, d = req("PATCH", f"/rest/v1/dispatches?id=eq.{d1}", ANON, {"consignee": "Updated Traders"}, s1_tok)
s, d = req("GET", f"/rest/v1/dispatches?id=eq.{d1}&select=consignee", ANON, token=s1_tok)
check("creator updates dispatch", d and d[0]["consignee"] == "Updated Traders", str(d))

s, d = req("DELETE", f"/rest/v1/dispatches?id=eq.{d1}", ANON, token=s1_tok)
s, d = req("GET", f"/rest/v1/dispatches?id=eq.{d1}&select=id", ANON, token=o_tok)
check("creator deletes own dispatch", s in (200,204) and isinstance(d, list) and len(d) == 0, f"{s} {str(d)}")

# dispatches survive a finalized dispatch entry (no open-entry lock)
s, d = req("PATCH", f"/rest/v1/production_entries?id=eq.{dis_entry}", ANON, {"status": "finalized"}, o_tok)
s, d = req("GET", f"/rest/v1/production_entries?id=eq.{dis_entry}&select=status", ANON, token=o_tok)
check("dispatch entry finalizes", d and d[0]["status"] == "finalized", str(d))
s, d = req("POST", "/rest/v1/dispatches", ANON, [dis_row("d4"+suffix, dis_entry, o_uid)], o_tok, "return=representation")
check("dispatch insert allowed on finalized entry", s in (200,201) and isinstance(d, list) and len(d) == 1, f"{s} {str(d)[:120]}")

# --- cleanup: factory first, then auth users ---
s, d = req("DELETE", f"/rest/v1/factories?id=eq.{fac}", SVC, token=SVC)
check("cleanup factory", s in (200,204), s)
for uid in (o_uid, s1_uid):
    s, _ = req("DELETE", f"/auth/v1/admin/users/{uid}", SVC, token=SVC)

fails = [r for r in results if not r[1]]
print(f"\n{len(results)-len(fails)}/{len(results)} passed")
raise SystemExit(1 if fails else 0)
