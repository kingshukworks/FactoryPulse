"""Smoke test for 0008 production_items RLS. Run with:
  rork env run -- python3 scripts/smoke_items.py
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
        except Exception: return e.code, raw[:120]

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

s, d = req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Owner", "p_factory_name": "SmokeFac", "p_role": "owner"}, o_tok)
fac = d if isinstance(d, str) else d[0]
s, d = req("GET", f"/rest/v1/factories?id=eq.{fac}&select=code", ANON, token=o_tok)
code = d[0]["code"]

for tok in (s1_tok, s2_tok):
    req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Sup", "p_factory_code": code, "p_role": "supervisor"}, tok)

# departments: hot press (sup1 assigned) + other
s, d = req("POST", "/rest/v1/departments", ANON, [{"name": "Hot Press", "factory_id": fac, "section": "hot_press"}], o_tok, "return=representation")
hp = d[0]["id"]
s, d = req("POST", "/rest/v1/departments", ANON, [{"name": "Packing", "factory_id": fac}], o_tok, "return=representation")
other = d[0]["id"]
req("PATCH", f"/rest/v1/profiles?id=eq.{s1_uid}", ANON, {"department_id": hp}, o_tok)

# owner opens an entry on the hot press department
s, _ = req("POST", "/rest/v1/production_entries", ANON,
           {"department_id": hp, "factory_id": fac, "entry_date": "2026-12-24", "target_qty": 10,
            "client_id": "i1"+suffix, "status": "open", "created_by": o_uid}, o_tok)
check("owner creates hot press entry", s in (200,201), s)

item = {"factory_id": fac, "entry_id": None, "size_length": 8.0, "size_width": 4.0, "thickness_mm": 6,
        "pcs": 100, "glue_line": "phenolic", "na_value": "2.5", "product_name": "MR Grade",
        "client_id": "it1"+suffix, "created_by": s1_uid}
s, d = req("GET", f"/rest/v1/production_entries?client_id=eq.i1{suffix}&select=id", ANON, token=o_tok)
item["entry_id"] = d[0]["id"]

s, d = req("POST", "/rest/v1/production_items", ANON, [item], s1_tok, "return=representation")
check("assigned supervisor inserts item", s in (200,201) and isinstance(d, list) and len(d) == 1, f"{s} {str(d)[:100]}")

# unassigned supervisors may write anywhere in the factory (same as lots);
# a DEPT-BOUND supervisor may not touch another department's entry
s, _ = req("POST", "/rest/v1/production_entries", ANON,
           {"department_id": other, "factory_id": fac, "entry_date": "2026-12-24", "target_qty": 5,
            "client_id": "i2"+suffix, "status": "open", "created_by": o_uid}, o_tok)
s, d = req("GET", f"/rest/v1/production_entries?client_id=eq.i2{suffix}&select=id", ANON, token=o_tok)
other_entry = d[0]["id"]
item2 = dict(item, client_id="it2"+suffix, created_by=s1_uid, entry_id=other_entry)
s, d = req("POST", "/rest/v1/production_items", ANON, [item2], s1_tok)
check("dept-bound supervisor other dept insert blocked", s in (400,401,403), f"{s} {str(d)[:80]}")

# read is factory-wide
s, d = req("GET", "/rest/v1/production_items?select=*", ANON, token=s2_tok)
check("read items factory-wide", s == 200 and len(d) == 1, f"{s} count={len(d) if isinstance(d, list) else d}")

# finalized entry blocks edits
s, _ = req("PATCH", f"/rest/v1/production_entries?client_id=eq.i1{suffix}", ANON, {"status": "finalized"}, o_tok)
item3 = dict(item, client_id="it3"+suffix, created_by=s1_uid)
s, d = req("POST", "/rest/v1/production_items", ANON, [item3], s1_tok)
check("insert into finalized entry blocked", s in (400,401,403), f"{s} {str(d)[:80]}")
s, _ = req("PATCH", f"/rest/v1/production_entries?client_id=eq.i1{suffix}", ANON, {"status": "open"}, o_tok)

# updates and deletes
s, d = req("PATCH", "/rest/v1/production_items?client_id=eq.it1"+suffix, ANON, {"pcs": 120}, s1_tok, "return=representation")
check("creator updates item", s in (200,204) and d and d[0]["pcs"] == 120, f"{s}")
s, d = req("PATCH", "/rest/v1/production_items?client_id=eq.it1"+suffix, ANON, {"pcs": 999}, s2_tok, "return=representation")
check("other supervisor update blocked", s in (200,204) and d == [], f"{s}")
s, d = req("GET", "/rest/v1/production_items?client_id=eq.it1"+suffix, ANON, token=o_tok)
check("update did not apply", d[0]["pcs"] == 120, str(d))
s, _ = req("DELETE", "/rest/v1/production_items?client_id=eq.it1"+suffix, ANON, token=o_tok)
s, d = req("GET", "/rest/v1/production_items?client_id=eq.it1"+suffix, ANON, token=o_tok)
check("owner deletes item", s == 200 and d == [], f"rows after: {len(d) if isinstance(d, list) else d}")

# cleanup: factory first (cascades entries/items so user deletes succeed)
s, _ = req("DELETE", f"/rest/v1/factories?id=eq.{fac}", SVC)
if s not in (200, 204): print("cleanup factory failed", s)
for uid in (s1_uid, s2_uid, o_uid):
    s, _ = req("DELETE", f"/auth/v1/admin/users/{uid}", SVC)
    if s not in (200, 204): print("cleanup user failed", uid, s)
# purge any leaked users from earlier runs of this test
s, d = req("GET", "/auth/v1/admin/users?per_page=200", SVC)
if s == 200 and d:
    for u in d.get("users", []):
        em = u.get("email") or ""
        if "@gmail.com" in em and any(x in em for x in ("owner.", "sup1.", "sup2.")):
            e = em.split("@")[1].split(".")[0]
            if len(e) == 8 and e.isalnum():
                req("DELETE", f"/auth/v1/admin/users/{u['id']}", SVC)

fails = [r for r in results if not r[1]]
print(f"\n{len(results)-len(fails)}/{len(results)} passed")
exit(0 if not fails else 1)
