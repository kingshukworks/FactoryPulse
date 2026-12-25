"""Smoke test for 0011 phone login. Run with:
  rork env run -- python3 scripts/smoke_phone.py"""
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

def signup(email, pw):
    s, d = req("POST", "/auth/v1/signup", ANON, {"email": email, "password": pw})
    assert s in (200, 201), (s, d)
    return d["access_token"], d["user"]["id"]

results = []
def check(name, ok, extra=""):
    results.append((name, ok, extra))
    print(("PASS" if ok else "FAIL"), name, extra)

suffix = ''.join(random.choices(string.ascii_lowercase+string.digits, k=8))
PHONE = "9" + ''.join(random.choices(string.digits, k=9))  # fake 10-digit
o_tok, o_uid = signup(f"owner.{suffix}@gmail.com", "Owner#1Pass")
m_tok, m_uid = signup(f"{PHONE}@phone.factorypulse.app", "Worker#1Pass")

s, d = req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Owner", "p_factory_name": "SmokePhone", "p_role": "owner"}, o_tok)
fac = d if isinstance(d, str) else d[0]

# member via the 5-arg rpc with phone
s, d = req("GET", f"/rest/v1/factories?id=eq.{fac}&select=code", ANON, token=o_tok)
code = d[0]["code"]
s, d = req("POST", "/rest/v1/rpc/signup_profile", ANON,
           {"p_full_name": "Worker", "p_role": "supervisor", "p_factory_code": code, "p_phone": PHONE}, m_tok)
check("signup_profile with p_phone", s == 200, f"{s} {str(d)[:120]}")
s, d = req("GET", f"/rest/v1/profiles?id=eq.{m_uid}&select=phone", ANON, token=m_tok)
check("profile stores phone", d and d[0]["phone"] == PHONE, str(d))

# duplicate phone on another member is rejected
other_tok, other_uid = signup(f"other.{suffix}@gmail.com", "Worker#1Pass")
s, d = req("POST", "/rest/v1/rpc/signup_profile", ANON, {"p_full_name": "Dup", "p_role": "supervisor", "p_factory_code": code, "p_phone": PHONE}, other_tok)
check("duplicate phone rejected", s in (400,401,403,409) and "23505" in str(d), f"{s} {str(d)[:80]}")

# owner resets member's password; member signs in with the new one
s, d = req("POST", "/rest/v1/rpc/set_member_password", ANON, {"target": m_uid, "new_password": "NewPass#9"}, o_tok)
check("owner resets member password", s in (200,204), f"{s} {str(d)[:120]}")
s, d = req("POST", "/auth/v1/token?grant_type=password", ANON, {"email": f"{PHONE}@phone.factorypulse.app", "password": "NewPass#9"})
check("member signs in with new password", s == 200 and "access_token" in (d or {}), f"{s} {str(d)[:80]}")

# weak password rejected
s, d = req("POST", "/rest/v1/rpc/set_member_password", ANON, {"target": m_uid, "new_password": "abc"}, o_tok)
check("weak password rejected", s in (400,401,403), f"{s} {str(d)[:100]}")

# a non-owner member cannot reset someone else's password
s, d = req("POST", "/rest/v1/rpc/set_member_password", ANON, {"target": other_uid, "new_password": "Hacked#1"}, m_tok)
check("member cannot reset others", s in (400,401,403), f"{s} {str(d)[:100]}")

# cleanup: factory first, then auth users
s, _ = req("DELETE", f"/rest/v1/factories?id=eq.{fac}", SVC, token=SVC)
check("cleanup factory", s in (200,204), s)
for uid in (o_uid, m_uid, other_uid):
    req("DELETE", f"/auth/v1/admin/users/{uid}", SVC, token=SVC)

fails = [r for r in results if not r[1]]
print(f"\n{len(results)-len(fails)}/{len(results)} passed")
raise SystemExit(1 if fails else 0)
