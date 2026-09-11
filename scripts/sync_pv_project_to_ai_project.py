#!/usr/bin/env python3
"""将 wh_pv.public.pv_project_info（关联 main/geographic）同步到 wh_sx_ai.public.ai_project。

用于本地/测试环境准备场区多边形交叉检测数据。按 project_code 去重，已存在则跳过。
"""

import json
import re
from datetime import datetime

import psycopg2
from psycopg2.extras import RealDictCursor

PV = dict(host="172.16.14.71", port=5432, dbname="wh_pv", user="gaussdb", password="Wuhuan-=4321")
AI = dict(host="124.193.179.242", port=25432, dbname="wh_sx_ai", user="gaussdb", password="Wuhuan-=4321")


def trunc_bytes(value, max_bytes: int) -> str | None:
    """按 UTF-8 字节截断字符串（兼容 GaussDB varchar 按字节计长）。

    Args:
        value: 原始字符串，可为 None。
        max_bytes (int): 最大字节数。

    Returns:
        str | None: 截断后的字符串；入参为 None 时返回 None。
    """
    if value is None:
        return None
    text = str(value)
    raw = text.encode("utf-8")
    if len(raw) <= max_bytes:
        return text
    while len(raw) > max_bytes:
        text = text[:-1]
        raw = text.encode("utf-8")
    return text


def to_float(value) -> float | None:
    """将值转为 float。

    Args:
        value: 任意可转换数值。

    Returns:
        float | None: 转换结果；失败返回 None。
    """
    if value is None:
        return None
    try:
        return float(value)
    except Exception:
        return None


def parse_center(lat_lng_center: str | None) -> tuple[float | None, float | None]:
    """解析 PV 中心点（格式 lat,lng）为 (lng, lat)。

    Args:
        lat_lng_center (str | None): 中心点字符串。

    Returns:
        tuple[float | None, float | None]: (经度, 纬度)。
    """
    if not lat_lng_center:
        return None, None
    parts = [p.strip() for p in str(lat_lng_center).split(",")]
    if len(parts) != 2:
        return None, None
    return to_float(parts[1]), to_float(parts[0])


def convert_access_points(raw) -> str | None:
    """将接入站坐标转为 ai_project 的 JSON 格式。

    Args:
        raw: PV 原始 access_substation_points。

    Returns:
        str | None: JSON 字符串；无法转换时返回 None。
    """
    if not raw:
        return None
    text = str(raw).strip()
    if not text or text in ("null", "[]", "None"):
        return None
    try:
        data = json.loads(text)
    except Exception:
        return None
    if isinstance(data, list) and data and isinstance(data[0], dict):
        return json.dumps(data, ensure_ascii=False)
    if isinstance(data, list) and len(data) >= 2 and not isinstance(data[0], (list, dict)):
        lng, lat = to_float(data[0]), to_float(data[1])
        if lng is None or lat is None:
            return None
        return json.dumps([{"lng": lng, "lat": lat}], ensure_ascii=False)
    return None


def normalize_coordinate(raw) -> str | None:
    """规范化场区坐标 JSON。

    Args:
        raw: PV coordinate 原文。

    Returns:
        str | None: 至少 3 个有效点的 JSON；否则 None。
    """
    if not raw:
        return None
    text = str(raw).strip()
    if not text or text in ("null", "[]"):
        return None
    try:
        data = json.loads(text)
    except Exception:
        return None
    if not isinstance(data, list) or len(data) < 3:
        return None
    points = []
    for point in data:
        if not isinstance(point, dict):
            continue
        lng, lat = point.get("longitude"), point.get("latitude")
        if lng is None or lat is None:
            continue
        region = point.get("regionCode", 1)
        points.append({
            "regionCode": region if region is not None else 1,
            "longitude": str(lng),
            "latitude": str(lat),
        })
    return json.dumps(points, ensure_ascii=False) if len(points) >= 3 else None


def normalize_booster(raw) -> str | None:
    """规范化升压站 JSON。

    Args:
        raw: PV booster_station_locations 原文。

    Returns:
        str | None: JSON 字符串；无有效点时返回 None。
    """
    if not raw:
        return None
    text = str(raw).strip()
    if not text or text in ("null", "[]"):
        return None
    try:
        data = json.loads(text)
    except Exception:
        return None
    if not isinstance(data, list) or not data:
        return None
    points = []
    for point in data:
        if not isinstance(point, dict):
            continue
        lng, lat = to_float(point.get("lng")), to_float(point.get("lat"))
        if lng is None or lat is None:
            continue
        is_best = point.get("isBest", 0)
        if isinstance(is_best, bool):
            is_best = 1 if is_best else 0
        points.append({"lng": lng, "lat": lat, "isBest": is_best})
    return json.dumps(points, ensure_ascii=False) if points else None


def guess_names(address_detail: str | None) -> tuple[str | None, str | None, str | None]:
    """从详细地址猜测省市区名称。

    Args:
        address_detail (str | None): 详细地址。

    Returns:
        tuple[str | None, str | None, str | None]: (省, 市, 区县)。
    """
    if not address_detail:
        return None, None, None
    matched = re.match(
        r"^(.*?省|.*?自治区|北京市|天津市|上海市|重庆市)(.*?市|.*?州|.*?地区|.*?盟)?(.*?区|.*?县|.*?市|.*?旗)?",
        address_detail,
    )
    if not matched:
        return None, None, None
    return matched.group(1) or None, matched.group(2) or None, matched.group(3) or None


def main() -> None:
    """执行同步并打印统计结果。

    Returns:
        None: 无返回值。
    """
    pv_conn = psycopg2.connect(**PV)
    ai_conn = psycopg2.connect(**AI)
    pv_cur = pv_conn.cursor(cursor_factory=RealDictCursor)
    ai_cur = ai_conn.cursor()

    pv_cur.execute(
        """
        SELECT m.id AS project_id, m.project_code, m.project_name, m.create_time, m.update_time, m.creator, m.updater,
               i.coordinate, i.current_project_capacity, i.booster_station_locations, i.access_substation_name,
               i.access_substation_points, i.cable_laying_method, i.internal_rate_return_after_tax,
               g.province_code, g.city_code, g.district_code, g.address_detail, g.lat_lng_center
        FROM public.pv_project_main m
        JOIN public.pv_project_info i ON i.project_id = m.id
        LEFT JOIN public.pv_project_geographic_info g
          ON g.project_id = m.id AND (g.deleted = 0 OR g.deleted IS NULL)
        WHERE (m.deleted = 0 OR m.deleted IS NULL)
          AND (i.deleted = 0 OR i.deleted IS NULL)
          AND i.coordinate IS NOT NULL
          AND length(i.coordinate) > 10
        ORDER BY m.id
        """
    )
    rows = pv_cur.fetchall()
    ai_cur.execute("SELECT project_code FROM public.ai_project")
    existing = {row[0] for row in ai_cur.fetchall()}

    insert_sql = """
        INSERT INTO public.ai_project (
          project_code, item_type, project_name,
          province, city, district, province_name, city_name, district_name, address,
          current_project_capacity, capital_financial_rate, project_stage, approval_status,
          longitude, latitude, coordinate, wind_turbine_points, booster_station_locations,
          access_substation_name, access_substation_points, send_out_type,
          is_assigned, is_reserved, is_verified, is_established, create_from, is_return_project, is_user_show,
          deleted, creator, create_time, updater, update_time, notes
        ) VALUES (
          %s,%s,%s, %s,%s,%s,%s,%s,%s,%s, %s,%s,%s,%s, %s,%s,%s,%s,%s, %s,%s,%s,
          %s,%s,%s,%s,%s,%s,%s, %s,%s,%s,%s,%s,%s
        )
    """

    inserted = skipped_dup = skipped_bad = 0
    errors: list[tuple[str, str]] = []
    for row in rows:
        code = trunc_bytes(row["project_code"] or f"PV-SYNC-{row['project_id']}", 100)
        if code in existing:
            skipped_dup += 1
            continue
        coordinate = normalize_coordinate(row["coordinate"])
        if not coordinate:
            skipped_bad += 1
            continue

        lng, lat = parse_center(row.get("lat_lng_center"))
        if lng is None or lat is None:
            points = json.loads(coordinate)
            lng = sum(float(p["longitude"]) for p in points) / len(points)
            lat = sum(float(p["latitude"]) for p in points) / len(points)

        province_name, city_name, district_name = guess_names(row.get("address_detail"))
        values = (
            code,
            "GF",
            trunc_bytes(row["project_name"] or code, 50),
            trunc_bytes(str(row["province_code"]) if row.get("province_code") is not None else None, 50),
            trunc_bytes(str(row["city_code"]) if row.get("city_code") is not None else None, 50),
            trunc_bytes(str(row["district_code"]) if row.get("district_code") is not None else None, 50),
            trunc_bytes(province_name, 50),
            trunc_bytes(city_name, 50),
            trunc_bytes(district_name, 50),
            trunc_bytes(row.get("address_detail"), 50),
            row.get("current_project_capacity"),
            row.get("internal_rate_return_after_tax"),
            "PROJECT_RESERVE",
            "NO_APPROVAL",
            lng,
            lat,
            coordinate,
            None,
            normalize_booster(row.get("booster_station_locations")),
            trunc_bytes(row.get("access_substation_name"), 100),
            convert_access_points(row.get("access_substation_points")),
            2 if row.get("cable_laying_method") == 2 else 1,
            0, 0, 0, 0, 1, 0, 1, 0,
            row.get("creator") or "pv_sync",
            row.get("create_time") or datetime.now(),
            row.get("updater") or "pv_sync",
            row.get("update_time") or datetime.now(),
            f"synced from wh_pv.pv_project_info project_id={row['project_id']}",
        )

        ai_cur.execute("SAVEPOINT sp_ins")
        try:
            ai_cur.execute(insert_sql, values)
            ai_cur.execute("RELEASE SAVEPOINT sp_ins")
            existing.add(code)
            inserted += 1
        except Exception as exc:
            ai_cur.execute("ROLLBACK TO SAVEPOINT sp_ins")
            errors.append((code, str(exc).split("\n")[0]))

    ai_conn.commit()
    print(
        f"candidates={len(rows)} inserted={inserted} skipped_dup={skipped_dup} "
        f"skipped_bad={skipped_bad} errors={len(errors)}"
    )
    if errors:
        print("errors sample:", errors[:10])

    ai_cur.execute("SELECT count(*) FROM public.ai_project WHERE notes LIKE 'synced from wh_pv%'")
    print("synced total:", ai_cur.fetchone()[0])
    ai_cur.execute("SELECT count(*) FROM public.ai_project")
    print("ai_project total:", ai_cur.fetchone()[0])

    pv_conn.close()
    ai_conn.close()


if __name__ == "__main__":
    main()
