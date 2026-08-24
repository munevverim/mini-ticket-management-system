"use client";

import { Plus, X } from "lucide-react";
import { inputClass } from "@/features/tickets/components/ticket-ui";
import type { ConditionNode, ConditionOperator } from "./automation-api";
import { conditionFields, operatorLabels } from "./automation-labels";

export type ConditionRow = { field: string; op: ConditionOperator; value: string };

const defaultField = conditionFields[0].value;

export function conditionsToRows(node: ConditionNode): ConditionRow[] {
  const leaves = node.all ?? (node.field ? [node] : []);
  return leaves
    .filter((leaf): leaf is ConditionNode & { field: string } => !!leaf.field)
    .map(leaf => ({ field: leaf.field, op: leaf.op ?? "EQUALS", value: leaf.value ?? "" }));
}

export function rowsToConditions(rows: ConditionRow[]): ConditionNode {
  if (!rows.length) return {};
  return { all: rows.map(row => ({ field: row.field, op: row.op, value: row.value })) };
}

export function ConditionBuilder({ rows, onChange }: { rows: ConditionRow[]; onChange: (rows: ConditionRow[]) => void }) {
  const update = (index: number, patch: Partial<ConditionRow>) =>
    onChange(rows.map((row, i) => (i === index ? { ...row, ...patch } : row)));
  const remove = (index: number) => onChange(rows.filter((_, i) => i !== index));
  const add = () => onChange([...rows, { field: defaultField, op: "EQUALS", value: "" }]);

  return <div className="space-y-2">
    {rows.length > 1 && <p className="text-xs font-semibold text-slate-500">Tüm koşullar aynı anda sağlanmalıdır (VE).</p>}
    {rows.map((row, index) => {
      const fieldDef = conditionFields.find(f => f.value === row.field);
      return <div key={index} className="flex flex-wrap items-center gap-2 rounded-lg border border-slate-200 p-2.5">
        <select value={row.field} onChange={event => update(index, { field: event.target.value, value: "" })} className={`${inputClass} w-auto min-w-40`}>
          {conditionFields.map(f => <option key={f.value} value={f.value}>{f.label}</option>)}
        </select>
        <select value={row.op} onChange={event => update(index, { op: event.target.value as ConditionOperator })} className={`${inputClass} w-auto min-w-36`}>
          {Object.entries(operatorLabels).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
        </select>
        {fieldDef?.options
          ? <select value={row.value} onChange={event => update(index, { value: event.target.value })} className={`${inputClass} w-auto min-w-36`}>
              <option value="">Değer seçin</option>
              {fieldDef.options.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}
            </select>
          : <input value={row.value} onChange={event => update(index, { value: event.target.value })} placeholder="Değer" className={`${inputClass} w-auto min-w-36 flex-1`} />}
        <button type="button" onClick={() => remove(index)} className="ml-auto rounded-lg p-2 text-slate-400 hover:bg-red-50 hover:text-red-600" aria-label="Koşulu kaldır"><X size={16} /></button>
      </div>;
    })}
    <button type="button" onClick={add} className="inline-flex items-center gap-1.5 text-sm font-semibold text-blue-600 hover:text-blue-700"><Plus size={16} /> Koşul ekle</button>
    {!rows.length && <p className="text-xs text-slate-500">Koşul eklenmezse kural, tetikleyici her gerçekleştiğinde çalışır.</p>}
  </div>;
}
