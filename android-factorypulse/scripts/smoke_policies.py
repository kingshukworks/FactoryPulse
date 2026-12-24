"""Smoke test for the 0003 RLS policies: department-scoped supervisors,
entry delete rules, and team management. Run with:
  rork env run -- python3 scripts/smoke_policies.py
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

def rpc(token, fn, args):
    return req("POST", f"/rest/v1/rpc/{fn}", ANON, args, token)

results = []
def check(name, ok, extra=""):
    results.append((name, ok, extra))
    print(("PASS" if ok else "FAIL"), name, extra)

suffix = ''.join(random.choices(string.ascii_lowercase+string.digits, k=8))
o_tok, o_uid = signup(f"owner.{suffix}@gmail.com")
s1_tok, s1_uid = signup(f"sup1.{suffix}@gmail.com")
s2_tok, s2_uid = signup(f"sup2.{suffix}@gmail.com")

s, d = rpc(o_tok, "signup_profile", {"p_full_name": "Owner", "p_factory_name": "SmokeFac", "p_role": "owner"})
check("owner signup_profile", s == 200 and d, str(d)[:100])
fac = d if isinstance(d, str) else (d[0] if isinstance(d, list) else d["factory_id"])
fac = fac[0] if isinstance(fac, list) else fac
s, d = req("GET", f"/rest/v1/factories?id=eq.{fac}&select=code", ANON, token=o_tok)
code = d[0]["code"] if isinstance(d, list) else d["code"]
check("fetch factory code", s == 200 and code, str(d)[:80])

for tok in (s1_tok, s2_tok):
    s, d = rpc(tok, "signup_profile", {"p_full_name": "Sup", "p_factory_code": code, "p_role": "supervisor"})
    check("supervisor join", s == 200, str(d)[:80])

def first_id(d):
    if isinstance(d, list): return d[0]["id"]
    if isinstance(d, dict) and "id" in d: return d["id"]
    raise SystemExit(f"unexpected dept response: {d}")

s, d = req("POST", "/rest/v1/departments", ANON, [{"name": "Assembly", "factory_id": fac}], o_tok, "return=representation")
check("create dept", s in (200,201), f"{s} {str(d)[:120]}")
dept1 = first_id(d)
s, d = req("POST", "/rest/v1/departments", ANON, [{"name": "Packing", "factory_id": fac}], o_tok, "return=representation")
dept2 = first_id(d)

s, d = req("PATCH", f"/rest/v1/profiles?id=eq.{s1_uid}", ANON, {"department_id": dept1}, o_tok, "return=representation")
check("owner sets supervisor department", s == 200 and d and d[0]["department_id"] == dept1, s)

own = {"department_id": dept1, "factory_id": fac, "entry_date": "2026-12-24", "target_qty": 10, "client_id": "e1"+suffix, "status": "open", "created_by": s1_uid}
s, _ = req("POST", "/rest/v1/production_entries", ANON, own, s1_tok)
check("supervisor insert own dept", s in (200,201), s)
other = dict(own, department_id=dept2, client_id="e2"+suffix)
s, d = req("POST", "/rest/v1/production_entries", ANON, other, s1_tok)
check("supervisor insert other dept blocked", s in (400,401,403), f"{s} {str(d)[:60]}")

s, d = req("PATCH", "/rest/v1/production_entries?client_id=eq.e1"+suffix, ANON, {"notes": "hack"}, s2_tok, "return=representation")
check("unassigned supervisor cannot edit others entry", s in (200,204) and d == [], f"{s} {str(d)[:60]}")

s, _ = req("DELETE", "/rest/v1/production_entries?client_id=eq.e1"+suffix, ANON, token=s1_tok)
check("supervisor deletes own open entry", s in (200,204), s)
s, _ = req("POST", "/rest/v1/production_entries", ANON, own, s1_tok)
check("re-insert own", s in (200,201), s)
s, _ = req("DELETE", "/rest/v1/production_entries?client_id=eq.e1"+suffix, ANON, token=s2_tok)
s, d = req("GET", "/rest/v1/production_entries?client_id=eq.e1"+suffix, ANON, token=o_tok)
check("other supervisor delete blocked", s == 200 and len(d) == 1, f"rows after: {len(d) if isinstance(d, list) else d}")
s, _ = req("DELETE", "/rest/v1/production_entries?client_id=eq.e1"+suffix, ANON, token=o_tok)
s, d = req("GET", "/rest/v1/production_entries?client_id=eq.e1"+suffix, ANON, token=o_tok)
check("owner deletes any entry", s == 200 and d == [], f"rows after: {len(d) if isinstance(d, list) else d}")

s, d = req("PATCH", f"/rest/v1/profiles?id=eq.{s2_uid}", ANON, {"role": "admin"}, o_tok, "return=representation")
check("owner promotes admin", s == 200 and d and d[0]["role"] == "admin", s)
s, d = req("PATCH", f"/rest/v1/profiles?id=eq.{s1_uid}", ANON, {"department_id": dept2}, s2_tok, "return=representation")
check("admin can manage supervisor dept", s == 200 and d and d[0]["department_id"] == dept2, f"{s} {str(d)[:80]}")
s, d = req("PATCH", f"/rest/v1/profiles?id=eq.{s2_uid}", ANON, {"role": "supervisor"}, s1_tok, "return=representation")
check("supervisor cannot change roles", s in (200,204) and d == [], f"{s} {str(d)[:60]}")

# supervisors cannot backdate entries; owner can
yesterday = "2026-12-23"
back = dict(own, entry_date=yesterday, client_id="e9"+suffix)
s, d = req("POST", "/rest/v1/production_entries", ANON, back, s1_tok)
check("supervisor backdated insert blocked", s in (400,401,403) and "BACKDATED" in str(d), f"{s} {str(d)[:80]}")
s, d = req("POST", "/rest/v1/production_entries", ANON, dict(back, client_id="e8"+suffix, created_by=o_uid), o_tok)
check("owner backdated insert allowed", s in (200,201), f"{s}")

# employees directory: read by all, write by managers only
s, d = req("POST", "/rest/v1/employees", ANON, [{"full_name": "Ramesh", "factory_id": fac}], s1_tok)
check("supervisor cannot add employee", s in (400,401,403), f"{s}")
s, d = req("POST", "/rest/v1/employees", ANON, [{"full_name": "Ramesh", "factory_id": fac, "department_id": dept1, "phone": "98765"}], o_tok, "return=representation")
check("owner adds employee", s in (200,201) and d and d[0]["full_name"] == "Ramesh", f"{s}")
emp_id = d[0]["id"] if isinstance(d, list) and d else None
s, d = req("GET", "/rest/v1/employees?select=*&factory_id=eq."+fac, ANON, token=s2_tok)
check("supervisor can read employees", s == 200 and isinstance(d, list) and len(d) == 1, f"{s}")
if emp_id:
    s, _ = req("DELETE", f"/rest/v1/employees?id=eq.{emp_id}", ANON, token=s1_tok)
    s, d = req("GET", "/rest/v1/employees?select=*&factory_id=eq."+fac, ANON, token=o_tok)
    check("supervisor cannot remove employee", s == 200 and len(d) == 1, f"rows after: {len(d) if isinstance(d, list) else d}")
    s, _ = req("DELETE", f"/rest/v1/employees?id=eq.{emp_id}", ANON, token=o_tok)
    check("owner removes employee", s in (200,204), f"{s}")

# cleanup: users first, then the factory cascade
for uid in (s1_uid, s2_uid, o_uid):
    s, _ = req("DELETE", f"/auth/v1/admin/users/{uid}", SVC)
    if s not in (200, 204): print("cleanup user failed", uid, s)
s, _ = req("DELETE", f"/rest/v1/factories?id=eq.{fac}", SVC)
if s not in (200, 204): print("cleanup factory failed", s)

fails = [r for r in results if not r[1]]
print(f"\n{len(results)-len(fails)}/{len(results)} passed")
raise SystemExit(1 if fails else 0)
