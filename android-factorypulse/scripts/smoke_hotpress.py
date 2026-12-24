"""Smoke test for v1.4 Hot Press columns: section flag, lot press fields, consumables."""
import json, os, random, string, sys, urllib.request
import uuid

URL = os.environ["EXPO_PUBLIC_SUPABASE_URL"].rstrip("/")
KEYS = {"apikey": os.environ["SUPABASE_SERVICE_ROLE_KEY"], "Authorization": "Bearer " + os.environ["SUPABASE_SERVICE_ROLE_KEY"],
        "Content-Type": "application/json", "Prefer": "return=representation"}
results = []
def check(name, ok, detail=""):
    results.append((name, ok))
    print(("PASS " if ok else "FAIL ") + name, str(detail)[:100])

def call(method, path, body=None, extra=None):
    data = json.dumps(body).encode() if body is not None else None
    r = urllib.request.Request(URL + path, data=data, method=method)
    for k, v in KEYS.items(): r.add_header(k, v)
    for k, v in (extra or {}).items(): r.add_header(k, v)
    try:
        with urllib.request.urlopen(r) as resp:
            raw = resp.read().decode()
            return resp.status, json.loads(raw) if raw else None
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode() or "null")

suffix = "".join(random.choices(string.ascii_lowercase + string.digits, k=6))
email = f"hp_{suffix}@gmail.com"
pw = "Hp-" + "".join(random.choices(string.ascii_letters + string.digits, k=12)) + "!7"
s, d = call("POST", "/auth/v1/signup", {"email": email, "password": pw})
uid = d["user"]["id"]; tok = d["access_token"]
def rpc(tok, fn, args):
    return call("POST", "/rest/v1/rpc/" + fn, args, extra={"Authorization": "Bearer " + tok, "apikey": KEYS["apikey"]})
s, d = rpc(tok, "signup_profile", {"p_full_name": "HP Owner", "p_factory_name": f"HP Test {suffix}", "p_role": "owner"})
fac = d if isinstance(d, str) else (d[0] if isinstance(d, list) else d["factory_id"])
fac = fac[0] if isinstance(fac, list) else fac
try:
    s, d = call("POST", "/rest/v1/departments", {"factory_id": fac, "name": "Hot Press 12", "section": "hot_press"}, extra={"Authorization": "Bearer " + tok, "apikey": KEYS["apikey"], "Prefer": "return=representation"})
    check("hot press dept created with section", s in (200, 201) and d[0]["section"] == "hot_press", d)
    dept = d[0]["id"]
    s, d = call("POST", "/rest/v1/production_entries", {"factory_id": fac, "created_by": uid, "department_id": dept, "entry_date": "2026-12-24", "client_id": "hp" + suffix}, extra={"Authorization": "Bearer " + tok, "apikey": KEYS["apikey"], "Prefer": "return=representation"})
    check("entry created", s in (200, 201), d)
    entry_id = d[0]["id"]
    lot = {"id": str(uuid.uuid4()), "factory_id": fac, "entry_id": entry_id, "lot_number": "LOT-2412-1", "total_qty": 12, "good_qty": 12, "rejected_qty": 0,
           "size_length": 8, "size_width": 4, "thickness_mm": 6, "ply": "9", "pressure": "140", "temperature": "115",
           "in_time": "09:15", "out_time": "10:05", "product_name": "MR Grade", "client_id": "hplot"+suffix}
    s, d = call("POST", "/rest/v1/lots", lot, extra={"Authorization": "Bearer " + tok, "apikey": KEYS["apikey"], "Prefer": "return=representation"})
    check("lot with press fields saved", s in (200, 201) and d[0]["size_length"] == 8 and d[0]["ply"] == "9", d)
    s, d = call("PATCH", "/rest/v1/production_entries?id=eq." + entry_id, {"consumables": {"resin": "12 kg", "maida": "3 kg", "fevicol": "1.5 L"}}, extra={"Authorization": "Bearer " + tok, "apikey": KEYS["apikey"], "Prefer": "return=representation"})
    s, d = call("GET", "/rest/v1/production_entries?select=consumables&id=eq." + entry_id, extra={"Authorization": "Bearer " + tok, "apikey": KEYS["apikey"]})
    check("consumables chart saved", s == 200 and d[0]["consumables"].get("resin") == "12 kg" and len(d[0]["consumables"]) == 3, d)
finally:
    call("DELETE", "/auth/v1/admin/users/" + uid)
    s, _ = call("DELETE", "/rest/v1/factories?id=eq." + fac)
    print("cleanup factory:", s)
passed = sum(1 for _, ok in results if ok)
print(f"{passed}/{len(results)} passed")
sys.exit(0 if passed == len(results) else 1)
