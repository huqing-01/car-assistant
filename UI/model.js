/* Local prototype data. Field names follow doc/表设计/汽车配置.sql. */
(function (root) {
  'use strict';
  const levels = ['brand', 'series', 'year', 'version', 'color'];
  const meta = {
    brand: { title: '品牌', name: 'brand_name', parent: 'parent_id', parentLevel: 'brand', parentLabel: '父品牌', max: 30 },
    series: { title: '车系', name: 'series_name', parent: 'brand_id', parentLevel: 'brand', parentLabel: '所属品牌', max: 30 },
    year: { title: '年款', name: 'year', parent: 'series_id', parentLevel: 'series', parentLabel: '所属车系' },
    version: { title: '版本', name: 'version_name', parent: 'year_id', parentLevel: 'year', parentLabel: '所属年款', max: 30 },
    color: { title: '颜色', name: 'color_name', parent: 'version_id', parentLevel: 'version', parentLabel: '所属版本', max: 20 }
  };
  const energies = { BEV: '纯电', PHEV: '插电混动', EREV: '增程', ICE: '燃油' };
  const active = (db, level) => db[level].filter(row => !row.is_deleted);
  const find = (db, level, id) => db[level].find(row => row.id === Number(id) && !row.is_deleted);
  const label = (level, row) => row ? `${row[meta[level].name]}${level === 'year' ? ' 款' : ''}` : '';
  function path(db, level, row, seen = new Set()) {
    if (!row || seen.has(`${level}:${row.id}`)) return '';
    seen.add(`${level}:${row.id}`);
    const m = meta[level];
    const parent = find(db, m.parentLevel, row[m.parent]);
    const prefix = parent ? path(db, m.parentLevel, parent, seen) : '';
    return [prefix, label(level, row)].filter(Boolean).join(' / ');
  }
  function descendants(db, id) {
    const ids = new Set([Number(id)]);
    let changed = true;
    while (changed) {
      changed = false;
      active(db, 'brand').forEach(row => {
        if (ids.has(row.parent_id) && !ids.has(row.id)) { ids.add(row.id); changed = true; }
      });
    }
    return ids;
  }
  function parentOptions(db, level, editingId) {
    const m = meta[level];
    const excluded = level === 'brand' && editingId ? descendants(db, editingId) : new Set();
    return active(db, m.parentLevel).filter(row => !excluded.has(row.id));
  }
  function normalizeColor(value) {
    const v = String(value || '').trim().toUpperCase();
    if (/^#[0-9A-F]{3}$/.test(v)) return '#' + v.slice(1).split('').map(c => c + c).join('');
    return /^#(?:[0-9A-F]{6}|[0-9A-F]{8})$/.test(v) ? v : null;
  }
  function validate(db, level, value, editingId) {
    const errors = {}, m = meta[level];
    const name = String(value[m.name] ?? '').trim();
    if (level === 'year') {
      if (!/^\d{4}$/.test(name)) errors.year = '请输入四位年款，例如 2027';
    } else if (!name) errors[m.name] = `请输入${m.title}名称`;
    else if ([...name].length > m.max) errors[m.name] = `最多填写 ${m.max} 个字`;
    const parentId = Number(value[m.parent]);
    if (!(level === 'brand' && parentId === 0) && !parentOptions(db, level, editingId).some(row => row.id === parentId)) {
      errors[m.parent] = level === 'brand' ? '请选择父品牌，或选择「无」创建为一级品牌' : `请选择有效的${m.parentLabel}`;
    }
    if (active(db, level).some(row => row.id !== editingId && row[m.parent] === parentId && String(row[m.name]).toLowerCase() === name.toLowerCase())) {
      errors[m.name] = `相同归属下已存在该${m.title}`;
    }
    if (level === 'version') {
      if (!Object.hasOwn(energies, value.energy_type)) errors.energy_type = '请选择能源类型';
      const battery = String(value.battery_capacity ?? '');
      if (!/^\d+(\.\d{1,2})?$/.test(battery) || Number(battery) > 99999999.99) errors.battery_capacity = '请输入非负数，最多两位小数';
      const range = String(value.total_range ?? '');
      if (!/^\d+$/.test(range) || Number(range) > 2147483647) errors.total_range = '请输入有效的非负整数';
    }
    if (level === 'color' && !normalizeColor(value.color_code)) errors.color_code = '请输入十六进制颜色，例如 #2E64C5';
    return errors;
  }
  function auditNow() { return new Date().toLocaleString('sv-SE'); }
  function save(db, level, value, editingId) {
    const errors = validate(db, level, value, editingId);
    if (Object.keys(errors).length) return { errors };
    const m = meta[level], existing = find(db, level, editingId);
    if (editingId && !existing) return { errors: { [m.name]: '该记录已不存在，请关闭后重试' } };
    const fields = { [m.name]: level === 'year' ? Number(value.year) : String(value[m.name]).trim(), [m.parent]: Number(value[m.parent]), status: value.status ? 1 : 0 };
    if (level === 'version') Object.assign(fields, { energy_type: value.energy_type, battery_capacity: Number(value.battery_capacity), total_range: Number(value.total_range) });
    if (level === 'color') fields.color_code = normalizeColor(value.color_code);
    let row = existing;
    if (!row) {
      row = { id: Math.max(0, ...db[level].map(r => r.id)) + 1, is_deleted: 0, create_by: 1, create_time: auditNow() };
      db[level].push(row);
    }
    Object.assign(row, fields, { update_by: 1, update_time: auditNow() });
    return { row };
  }
  function children(db, level, row) {
    const index = levels.indexOf(level), next = levels[index + 1];
    const list = next ? active(db, next).filter(child => child[meta[next].parent] === row.id).map(child => ({ level: next, row: child })) : [];
    if (level === 'brand') list.push(...active(db, 'brand').filter(child => child.parent_id === row.id).map(child => ({ level: 'brand', row: child })));
    return list;
  }
  function deletionBlockers(db, level, ids) {
    const selected = new Set(ids);
    return active(db, level).filter(row => selected.has(row.id)).flatMap(row => {
      const remaining = children(db, level, row).filter(child => child.level !== level || !selected.has(child.row.id));
      return remaining.length ? [{ row, children: remaining }] : [];
    });
  }
  function remove(db, level, ids) {
    const blockers = deletionBlockers(db, level, ids);
    if (blockers.length) return { blockers, removed: [] };
    const removed = active(db, level).filter(row => ids.includes(row.id));
    removed.forEach(row => Object.assign(row, { is_deleted: 1, update_by: 1, update_time: auditNow() }));
    return { blockers: [], removed };
  }
  function seed() {
    const db = Object.fromEntries(levels.map(level => [level, []]));
    const base = (id, fields) => ({ id, status: 1, is_deleted: 0, create_by: 1, update_by: 1, create_time: '2026-09-29 10:00:00', update_time: '2026-09-30 09:00:00', ...fields });
    const brands = [[1, '吉利', 0], [2, '极氪', 1], [3, '领克', 1], [4, '比亚迪', 0], [5, '腾势', 4], [6, '仰望', 4], [7, '方程豹', 4], [8, '特斯拉', 0], [9, '理想', 0], [10, '小鹏', 0], [11, '蔚来', 0], [12, '小米汽车', 0], [13, '宝马', 0], [14, '奔驰', 0], [15, '奥迪', 0], [16, '丰田', 0], [17, '本田', 0], [18, '大众', 0], [19, '沃尔沃', 0], [20, '广汽埃安', 0], [21, '问界', 0], [22, '智己', 0], [23, '阿维塔', 0]];
    db.brand = brands.map(([id, brand_name, parent_id]) => base(id, { brand_name, parent_id, status: id === 17 ? 0 : 1 }));
    const series = [[2, ['001', '007', '009', 'MIX', 'X', '007 GT']], [1, ['银河 E5', '星越 L']], [4, ['汉', '唐', '宋 PLUS', '秦 PLUS', '海豹']], [5, ['D9', 'N7']], [6, ['U8', 'U9']], [7, ['豹 5']], [8, ['Model 3', 'Model Y']], [9, ['L6', 'L7', 'L8', 'L9']], [12, ['SU7', 'YU7']]];
    const versionNames = ['标准版', '长续航版', '四驱版', '智驾版', '旗舰版', 'Pro', 'Max', '性能版', '尊享版', 'ME 版', 'WE 版', 'YOU 版'];
    const colors = [['极境蓝', '#2E64C5'], ['星河灰', '#89939F'], ['晴空绿', '#87BCA9'], ['曜石黑', '#20242B'], ['晨雾白', '#E5E7EA'], ['烈焰红', '#B64249']];
    series.forEach(([brand_id, names]) => names.forEach(series_name => {
      const s = base(db.series.length + 1, { brand_id, series_name }); db.series.push(s);
      [2027, 2026, 2025].forEach(year => {
        const y = base(db.year.length + 1, { series_id: s.id, year }); db.year.push(y);
        versionNames.slice(0, s.id === 1 && year === 2027 ? 12 : 3).forEach((version_name, i) => {
          const v = base(db.version.length + 1, { year_id: y.id, version_name, energy_type: brand_id === 9 ? 'EREV' : brand_id === 4 ? 'PHEV' : 'BEV', battery_capacity: 75 + i * 2.5, total_range: 560 + i * 30, status: i === 2 ? 0 : 1 }); db.version.push(v);
          colors.forEach(([color_name, color_code], k) => db.color.push(base(db.color.length + 1, { version_id: v.id, color_name, color_code, status: k === 3 ? 0 : 1 })));
        });
      });
    }));
    return db;
  }
  const api = { levels, meta, energies, active, find, label, path, descendants, parentOptions, normalizeColor, validate, save, children, deletionBlockers, remove, auditNow, seed };
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  else root.CarConfigModel = api;
})(typeof window === 'undefined' ? globalThis : window);
