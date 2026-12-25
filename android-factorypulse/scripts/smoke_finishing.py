"""Smoke test for 0010: fixed departments, Hot Press finalize gate, finishing_batches RLS.
Run with:  rork env run -- python3 scripts/smoke_finishing.py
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
s2_tok, s2_uid = signup(f"sup2.{suffix}@gmail.com")

s, d = req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Owner", "p_factory_name": "SmokeFin", "p_role": "owner"}, o_tok)
fac = d if isinstance(d, str) else d[0]
s, d = req("GET", f"/rest/v1/factories?id=eq.{fac}&select=code", ANON, token=o_tok)
code = d[0]["code"]

for tok in (s1_tok, s2_tok):
    req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Sup", "p_factory_code": code, "p_role": "supervisor"}, tok)

# fixed departments for this factory
s, d = req("POST", "/rest/v1/departments", ANON, [
    {"name": "Hot Press", "factory_id": fac, "section": "hot_press"},
    {"name": "Finishing", "factory_id": fac, "section": "finishing"},
    {"name": "Dispatch", "factory_id": fac, "section": "dispatch"},
], o_tok, "return=representation")
hp, fin = d[0]["id"], d[1]["id"]
req("PATCH", f"/rest/v1/profiles?id=eq.{s1_uid}", ANON, {"department_id": hp}, o_tok)

def entry(client, dept_id, created=o_uid, tok=None):
    s, _ = req("POST", "/rest/v1/production_entries", ANON,
               {"department_id": dept_id, "factory_id": fac, "entry_date": "2026-12-25", "target_qty": 10,
                "client_id": client, "status": "open", "created_by": created}, tok or o_tok)
    s, d = req("GET", f"/rest/v1/production_entries?client_id=eq.{client}&select=id", ANON, token=o_tok)
    return d[0]["id"]

hp_entry = entry("e1"+suffix, hp, created=s1_uid, tok=s1_tok)
fin_entry = entry("e2"+suffix, fin)

# --- 1. finalize gate (entry stays open for the batch tests below) ---
s, d = req("PATCH", f"/rest/v1/production_entries?id=eq.{hp_entry}", ANON, {"status": "finalized"}, o_tok)
s, d = req("GET", f"/rest/v1/production_entries?id=eq.{hp_entry}&select=status", ANON, token=o_tok)
check("finalize blocked without EOD items", d and d[0]["status"] == "open", str(d))

# --- 2. finishing_batches RLS (entry still open) ---
def batch(client, e, created_by, qty=10, **kw):
    return dict({"factory_id": fac, "entry_id": e, "product_name": "MR Grade", "thickness_mm": 6,
                 "size_length": 8.0, "size_width": 4.0, "production_date": "2026-12-25",
                 "qty_pulled": qty, "client_id": client, "created_by": created_by}, **kw)

s, d = req("POST", "/rest/v1/finishing_batches", ANON, [batch("b1"+suffix, hp_entry, s1_uid)], s1_tok, "return=representation")
check("dept-bound sup inserts batch on own dept entry", s in (200,201) and isinstance(d, list) and len(d) == 1, f"{s} {str(d)[:120]}")
b1 = d[0]["id"] if isinstance(d, list) and d else None

s, d = req("POST", "/rest/v1/finishing_batches", ANON, [batch("b2"+suffix, fin_entry, s1_uid)], s1_tok)
check("dept-bound sup batch on other dept blocked", s in (400,401,403), f"{s} {str(d)[:120]}")

s, d = req("POST", "/rest/v1/finishing_batches", ANON, [batch("b3"+suffix, hp_entry, s2_uid)], s2_tok, "return=representation")
check("unassigned sup inserts batch", s in (200,201) and isinstance(d, list) and len(d) == 1, f"{s} {str(d)[:120]}")
b3 = d[0]["id"] if isinstance(d, list) and d else None

s, d = req("POST", "/rest/v1/finishing_batches", ANON, [batch("b4"+suffix, hp_entry, s1_uid, qty=0)], s1_tok)
check("qty_pulled=0 rejected by check", s in (400,401,403), f"{s}")


s, d = req("PATCH", f"/rest/v1/finishing_batches?client_id=eq.b1{suffix}", ANON, {"ready_dispatch": 8}, s1_tok)
s, d = req("GET", f"/rest/v1/finishing_batches?client_id=eq.b1{suffix}&select=ready_dispatch", ANON, token=s1_tok)
check("creator updates batch", d and d[0]["ready_dispatch"] == 8, str(d))

s, d = req("PATCH", f"/rest/v1/finishing_batches?id=eq.{b3}", ANON, {"ready_dispatch": 5}, s1_tok)
s, d = req("GET", f"/rest/v1/finishing_batches?id=eq.{b3}&select=ready_dispatch", ANON, token=s2_tok)
check("other supervisor cannot update someone else's batch", isinstance(d, list) and len(d) == 1 and d[0]["ready_dispatch"] == None, str(d))

s, d = req("PATCH", f"/rest/v1/finishing_batches?id=eq.{b3}", ANON, {"ready_dispatch": 5}, o_tok)
s, d = req("GET", f"/rest/v1/finishing_batches?id=eq.{b3}&select=ready_dispatch", ANON, token=s2_tok)
check("owner (manager) can update any batch", d and d[0]["ready_dispatch"] == 5, str(d))

s, d = req("DELETE", f"/rest/v1/finishing_batches?id=eq.{b3}", ANON, token=s1_tok)
s, d = req("GET", f"/rest/v1/finishing_batches?id=eq.{b3}&select=id", ANON, token=o_tok)
check("other supervisor delete blocked (row survives)", d and len(d) == 1, str(d))

# --- 3. finalize with items, then entries lock their batches ---
s, d = req("POST", "/rest/v1/production_items", ANON, [{
    "factory_id": fac, "entry_id": hp_entry, "size_length": 8.0, "size_width": 4.0, "thickness_mm": 6,
    "pcs": 100, "glue_line": "phenolic", "na_value": "2.5", "product_name": "MR Grade",
    "rejected_pcs": 2, "client_id": "it1"+suffix, "created_by": s1_uid}], s1_tok, "return=representation")
check("supervisor inserts EOD item", s in (200,201) and isinstance(d, list) and len(d) == 1, f"{s} {str(d)[:100]}")

s, d = req("PATCH", f"/rest/v1/production_entries?id=eq.{hp_entry}", ANON, {"status": "finalized"}, s1_tok)
s, d = req("GET", f"/rest/v1/production_entries?id=eq.{hp_entry}&select=status", ANON, token=o_tok)
check("finalize allowed with EOD items", d and d[0]["status"] == "finalized", str(d))

s, d = req("POST", "/rest/v1/finishing_batches", ANON, [batch("b5"+suffix, hp_entry, s1_uid)], s1_tok)
check("batch insert on finalized entry blocked", s in (400,401,403), f"{s} {str(d)[:120]}")

# --- cleanup: factory first, then auth users ---
s, d = req("DELETE", f"/rest/v1/factories?id=eq.{fac}", SVC, token=SVC)
check("cleanup factory", s in (200,204), s)
for uid in (o_uid, s1_uid, s2_uid):
    s, _ = req("DELETE", f"/auth/v1/admin/users/{uid}", SVC, token=SVC)

fails = [r for r in results if not r[1]]
print(f"\n{len(results)-len(fails)}/{len(results)} passed")
raise SystemExit(1 if fails else 0)
