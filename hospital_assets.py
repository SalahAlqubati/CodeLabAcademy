# سجل أصول تجريبي - لا تستخدم بيانات مرضى أو بيانات حقيقية
assets = [
    {"asset_id": "PC-001", "department": "Laboratory", "status": "Working"},
    {"asset_id": "PR-002", "department": "Reception", "status": "Maintenance"},
    {"asset_id": "SW-003", "department": "ICU", "status": "Working"},
]

for asset in assets:
    print(asset["asset_id"], asset["department"], asset["status"])

maintenance = [a for a in assets if a["status"] == "Maintenance"]
print("Maintenance count:", len(maintenance))
