"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { History, Plus, Trash2, Workflow, X } from "lucide-react";
import { useEffect, useState, type FormEvent } from "react";
import { EmptyState, Field, inputClass } from "@/features/tickets/components/ticket-ui";
import { getUsers } from "@/features/tickets/ticket-api";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { getRoles } from "@/features/roles/roles-api";
import { getErrorMessage } from "@/lib/api-client";
import { ActionBuilder } from "./action-builder";
import type { ActionSpec, AutomationRule, AutomationTriggerType, SaveAutomationRulePayload } from "./automation-api";
import { createAutomationRule, deleteAutomationRule, getAutomationRuleLogs, getAutomationRules, setAutomationRuleEnabled, updateAutomationRule } from "./automation-api";
import { executionStatusClass, executionStatusLabels, triggerLabels } from "./automation-labels";
import { ConditionBuilder, conditionsToRows, rowsToConditions, type ConditionRow } from "./condition-builder";

const primaryButton = "inline-flex h-10 items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 text-sm font-semibold text-white shadow-sm hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50";
const secondaryButton = "inline-flex h-10 items-center justify-center gap-2 rounded-lg border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50";

function useRuleFormData() {
  const users = useQuery({ queryKey: ["users", "for-automation"], queryFn: getUsers });
  const roles = useQuery({ queryKey: ["roles"], queryFn: getRoles });
  return { users: users.data?.content ?? [], roles: roles.data ?? [] };
}

function RuleForm({ initial, submitLabel, pending, error, onSubmit }: {
  initial?: AutomationRule;
  submitLabel: string; pending: boolean; error: string | null;
  onSubmit: (payload: SaveAutomationRulePayload) => void;
}) {
  const { users, roles } = useRuleFormData();
  const [name, setName] = useState(initial?.name ?? "");
  const [description, setDescription] = useState(initial?.description ?? "");
  const [triggerType, setTriggerType] = useState<AutomationTriggerType>(initial?.triggerType ?? "TICKET_CREATED");
  const [priority, setPriority] = useState(initial?.priority ?? 0);
  const [rows, setRows] = useState<ConditionRow[]>(initial ? conditionsToRows(initial.conditions) : []);
  const [actions, setActions] = useState<ActionSpec[]>(initial?.actions ?? []);

  const submit = (event: FormEvent) => {
    event.preventDefault();
    if (!name.trim() || !actions.length) return;
    onSubmit({ name: name.trim(), description: description.trim(), triggerType, priority, conditions: rowsToConditions(rows), actions });
  };

  return <form onSubmit={submit} className="space-y-6">
    <div className="grid gap-4 sm:grid-cols-2">
      <Field label="Kural adı" required><input autoFocus value={name} onChange={event => setName(event.target.value)} maxLength={150} className={inputClass} /></Field>
      <Field label="Açıklama"><input value={description} onChange={event => setDescription(event.target.value)} maxLength={500} className={inputClass} /></Field>
    </div>
    <div className="grid gap-4 sm:grid-cols-2">
      <Field label="Tetikleyici" required>
        <select value={triggerType} onChange={event => setTriggerType(event.target.value as AutomationTriggerType)} className={inputClass}>
          {Object.entries(triggerLabels).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
        </select>
      </Field>
      <Field label="Öncelik (aynı tetikleyicide çalışma sırası)">
        <input type="number" value={priority} onChange={event => setPriority(Number(event.target.value) || 0)} className={inputClass} />
      </Field>
    </div>
    <div><h3 className="mb-2 font-bold text-slate-900">Koşullar</h3><ConditionBuilder rows={rows} onChange={setRows} /></div>
    <div><h3 className="mb-2 font-bold text-slate-900">Eylemler</h3><ActionBuilder actions={actions} onChange={setActions} users={users} roles={roles} /></div>
    {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>}
    <button disabled={pending || !name.trim() || !actions.length} className={primaryButton}>{pending ? "Kaydediliyor..." : submitLabel}</button>
  </form>;
}

function ExecutionLogPanel({ ruleId }: { ruleId: number }) {
  const { data: logs = [], isLoading, refetch, isFetching } = useQuery({ queryKey: ["automation-rules", ruleId, "logs"], queryFn: () => getAutomationRuleLogs(ruleId) });
  return <div>
    <div className="mb-3 flex items-center justify-between">
      <h3 className="font-bold text-slate-900">Son çalışma kayıtları</h3>
      <button type="button" onClick={() => refetch()} disabled={isFetching} className="text-sm font-semibold text-blue-600 hover:text-blue-700 disabled:opacity-50">{isFetching ? "Yenileniyor..." : "Yenile"}</button>
    </div>
    {isLoading ? <p className="text-sm text-slate-500">Yükleniyor...</p>
      : logs.length ? <div className="space-y-1.5">{logs.map(log => <div key={log.id} className="flex flex-wrap items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-sm">
          <span className={`rounded-md px-2 py-0.5 text-xs font-bold ${executionStatusClass[log.status]}`}>{executionStatusLabels[log.status]}</span>
          <span className="text-slate-500">{new Date(log.executedAt).toLocaleString("tr-TR")}</span>
          {log.errorMessage && <span className="w-full text-xs text-red-600">{log.errorMessage}</span>}
        </div>)}</div>
      : <p className="text-sm text-slate-500">Bu kural henüz hiç çalışmadı.</p>}
  </div>;
}

function DeleteRuleDialog({ rule, pending, error, onCancel, onConfirm }: { rule: AutomationRule; pending: boolean; error: string | null; onCancel: () => void; onConfirm: () => void }) {
  return <div className="fixed inset-0 z-50 grid place-items-center bg-slate-950/45 p-4 backdrop-blur-sm" role="presentation" onMouseDown={onCancel}>
    <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-2xl" role="alertdialog" aria-modal="true" onMouseDown={event => event.stopPropagation()}>
      <span className="grid size-11 place-items-center rounded-full bg-red-50 text-red-600"><Trash2 size={20} /></span>
      <h3 className="mt-4 text-lg font-bold text-slate-900">Kural silinsin mi?</h3>
      <p className="mt-2 text-sm leading-6 text-slate-600"><strong>{rule.name}</strong> kalıcı olarak silinecek. Bu işlem geri alınamaz.</p>
      {error && <p className="mt-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>}
      <div className="mt-6 flex justify-end gap-2">
        <button type="button" onClick={onCancel} disabled={pending} className={secondaryButton}>İptal</button>
        <button type="button" onClick={onConfirm} disabled={pending} className="inline-flex h-10 items-center rounded-lg bg-red-600 px-4 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-50">{pending ? "Siliniyor..." : "Kuralı sil"}</button>
      </div>
    </div>
  </div>;
}

function RuleList({ rules, selectedId, onSelect }: { rules: AutomationRule[]; selectedId: number | null; onSelect: (id: number) => void }) {
  return <aside className="rounded-2xl border border-slate-200 bg-white p-3 shadow-sm lg:sticky lg:top-24 lg:self-start">
    <div className="px-2 pb-3 pt-1"><p className="text-xs font-bold uppercase tracking-wider text-slate-400">Tanımlı kurallar</p><p className="mt-1 text-sm text-slate-500">{rules.length} kural bulunuyor</p></div>
    <div className="space-y-1.5">{rules.map(rule => {
      const active = rule.id === selectedId;
      return <button key={rule.id} type="button" onClick={() => onSelect(rule.id)} className={`w-full rounded-xl border px-3.5 py-3 text-left ${active ? "border-blue-200 bg-blue-50 shadow-sm" : "border-transparent hover:border-slate-200 hover:bg-slate-50"}`}>
        <div className="flex items-center justify-between gap-2"><span className={`truncate text-sm font-bold ${active ? "text-blue-800" : "text-slate-800"}`}>{rule.name}</span>
          <span className={`shrink-0 rounded-full px-2 py-0.5 text-[11px] font-semibold ${rule.enabled ? "bg-emerald-50 text-emerald-700" : "bg-slate-100 text-slate-500"}`}>{rule.enabled ? "Etkin" : "Kapalı"}</span>
        </div>
        <p className="mt-1 line-clamp-1 text-xs text-slate-500">{triggerLabels[rule.triggerType]}</p>
      </button>;
    })}</div>
  </aside>;
}

function RuleEditor({ rule, onDeleted }: { rule: AutomationRule; onDeleted: () => void }) {
  const queryClient = useQueryClient();
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [showLogs, setShowLogs] = useState(false);
  const invalidate = () => queryClient.invalidateQueries({ queryKey: ["automation-rules"] });

  const update = useMutation({
    mutationFn: (payload: SaveAutomationRulePayload) => updateAutomationRule(rule.id, payload),
    onSuccess: invalidate,
  });
  const toggleEnabled = useMutation({
    mutationFn: (enabled: boolean) => setAutomationRuleEnabled(rule.id, enabled),
    onSuccess: invalidate,
  });
  const remove = useMutation({
    mutationFn: () => deleteAutomationRule(rule.id),
    onSuccess: async () => { setConfirmDelete(false); onDeleted(); await invalidate(); },
  });

  return <article className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
    <div className="border-b border-slate-100 px-5 py-5 sm:px-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-start">
        <div className="flex items-start gap-3">
          <span className="grid size-11 shrink-0 place-items-center rounded-xl bg-blue-50 text-blue-700"><Workflow size={21} /></span>
          <div>
            <div className="flex flex-wrap items-center gap-2"><h2 className="text-lg font-bold text-slate-900">{rule.name}</h2></div>
            <p className="mt-1 text-sm text-slate-500">{rule.createdByName} tarafından oluşturuldu · {new Date(rule.createdAt).toLocaleDateString("tr-TR")}</p>
          </div>
        </div>
        <div className="flex shrink-0 items-center gap-2">
          <button type="button" onClick={() => toggleEnabled.mutate(!rule.enabled)} disabled={toggleEnabled.isPending}
            className={`inline-flex h-9 items-center gap-2 rounded-lg px-3 text-sm font-semibold ${rule.enabled ? "bg-emerald-50 text-emerald-700 hover:bg-emerald-100" : "bg-slate-100 text-slate-600 hover:bg-slate-200"}`}>
            {rule.enabled ? "Etkin" : "Kapalı"}
          </button>
          <button type="button" onClick={() => setShowLogs(value => !value)} className="inline-flex h-9 items-center gap-2 rounded-lg px-3 text-sm font-semibold text-slate-500 hover:bg-slate-100"><History size={17} /> Loglar</button>
          <button type="button" onClick={() => setConfirmDelete(true)} className="inline-flex h-9 items-center gap-2 rounded-lg px-3 text-sm font-semibold text-slate-500 hover:bg-red-50 hover:text-red-600"><Trash2 size={17} /> Sil</button>
        </div>
      </div>
    </div>
    <div className="space-y-6 p-5 sm:p-6">
      {showLogs && <div className="rounded-xl border border-slate-200 bg-slate-50/60 p-4"><ExecutionLogPanel ruleId={rule.id} /></div>}
      <RuleForm key={rule.id} initial={rule} submitLabel="Kuralı kaydet" pending={update.isPending}
        error={update.isError ? getErrorMessage(update.error, "Kural güncellenemedi.") : null}
        onSubmit={payload => update.mutate(payload)} />
      {update.isSuccess && <p className="text-sm font-medium text-emerald-600">Kural güncellendi.</p>}
    </div>
    {confirmDelete && <DeleteRuleDialog rule={rule} pending={remove.isPending} error={remove.isError ? getErrorMessage(remove.error, "Kural silinemedi.") : null} onCancel={() => !remove.isPending && setConfirmDelete(false)} onConfirm={() => remove.mutate()} />}
  </article>;
}

function CreateRuleDrawer({ open, onClose, onCreated }: { open: boolean; onClose: () => void; onCreated: (rule: AutomationRule) => void }) {
  const queryClient = useQueryClient();
  const create = useMutation({
    mutationFn: (payload: SaveAutomationRulePayload) => createAutomationRule(payload),
    onSuccess: async rule => { await queryClient.invalidateQueries({ queryKey: ["automation-rules"] }); onClose(); onCreated(rule); },
  });
  useEffect(() => {
    if (!open) return;
    const handleEscape = (event: KeyboardEvent) => { if (event.key === "Escape") onClose(); };
    document.addEventListener("keydown", handleEscape);
    return () => document.removeEventListener("keydown", handleEscape);
  }, [open, onClose]);
  if (!open) return null;

  return <div className="fixed inset-0 z-50 bg-slate-950/35 backdrop-blur-sm" role="presentation" onMouseDown={onClose}>
    <aside role="dialog" aria-modal="true" aria-label="Yeni otomasyon kuralı oluştur" className="ml-auto flex h-full w-full max-w-2xl flex-col bg-slate-50 shadow-2xl" onMouseDown={event => event.stopPropagation()}>
      <div className="flex items-center justify-between border-b border-slate-200 bg-white px-5 py-4 sm:px-6">
        <div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-xl bg-blue-50 text-blue-700"><Workflow size={20} /></span><div><h2 className="font-bold text-slate-900">Yeni otomasyon kuralı</h2><p className="text-sm text-slate-500">Tetikleyici, koşul ve eylemleri tanımlayın.</p></div></div>
        <button type="button" onClick={onClose} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-slate-700" aria-label="Kapat"><X size={20} /></button>
      </div>
      <div className="flex-1 overflow-y-auto p-5 sm:p-6">
        <RuleForm submitLabel="Kuralı oluştur" pending={create.isPending} error={create.isError ? getErrorMessage(create.error, "Kural oluşturulamadı.") : null} onSubmit={payload => create.mutate(payload)} />
      </div>
    </aside>
  </div>;
}

export function AutomationRuleManagement() {
  const { data: currentUser, isLoading: userLoading } = useCurrentUser();
  const allowed = hasPermission(currentUser, "AUTOMATION_RULE_MANAGE");
  const { data: rules = [], isLoading } = useQuery({ queryKey: ["automation-rules"], queryFn: getAutomationRules, enabled: allowed });
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [drawerOpen, setDrawerOpen] = useState(false);

  if (userLoading) return <EmptyState>Kullanıcı bilgileri yükleniyor...</EmptyState>;
  if (!allowed) return <EmptyState>Bu alanı görüntüleme yetkiniz bulunmuyor.</EmptyState>;
  if (isLoading) return <EmptyState>Kurallar yükleniyor...</EmptyState>;
  const selectedRule = rules.find(rule => rule.id === selectedId) ?? rules[0] ?? null;

  return <>
    <div className="mb-5 flex justify-end"><button type="button" onClick={() => setDrawerOpen(true)} className={primaryButton}><Plus size={18} /> Yeni kural oluştur</button></div>
    {rules.length
      ? <div className="grid items-start gap-5 lg:grid-cols-[280px_minmax(0,1fr)]"><RuleList rules={rules} selectedId={selectedRule?.id ?? null} onSelect={setSelectedId} />{selectedRule && <RuleEditor key={selectedRule.id} rule={selectedRule} onDeleted={() => setSelectedId(null)} />}</div>
      : <EmptyState><div><Workflow className="mx-auto mb-3 text-slate-400" /><p>Henüz bir otomasyon kuralı oluşturulmamış.</p></div></EmptyState>}
    <CreateRuleDrawer open={drawerOpen} onClose={() => setDrawerOpen(false)} onCreated={rule => setSelectedId(rule.id)} />
  </>;
}
