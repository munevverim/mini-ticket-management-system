"use client";

import { Plus, X } from "lucide-react";
import { inputClass } from "@/features/tickets/components/ticket-ui";
import type { TicketUser } from "@/features/tickets/types";
import type { Role } from "@/features/roles/roles-api";
import type { ActionSpec, ActionType } from "./automation-api";
import { actionTypeLabels, statusOptions } from "./automation-labels";

const defaultType: ActionType = "SEND_NOTIFICATION";

function ActionRow({ action, onChange, onRemove, users, roles }: {
  action: ActionSpec; onChange: (next: ActionSpec) => void; onRemove: () => void;
  users: TicketUser[]; roles: Role[];
}) {
  const setParam = (key: string, value: string) => onChange({ ...action, params: { ...action.params, [key]: value } });
  const setType = (type: ActionType) => onChange({ type, params: {} });

  return <div className="rounded-lg border border-slate-200 p-3">
    <div className="flex items-center gap-2">
      <select value={action.type} onChange={event => setType(event.target.value as ActionType)} className={`${inputClass} w-auto flex-1`}>
        {Object.entries(actionTypeLabels).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
      </select>
      <button type="button" onClick={onRemove} className="rounded-lg p-2 text-slate-400 hover:bg-red-50 hover:text-red-600" aria-label="Eylemi kaldır"><X size={16} /></button>
    </div>
    <div className="mt-2 grid gap-2 sm:grid-cols-2">
      {action.type === "ASSIGN_USER" && <select value={action.params.userId ?? ""} onChange={event => setParam("userId", event.target.value)} className={inputClass}>
        <option value="">Kullanıcı seçin</option>
        {users.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}
      </select>}
      {action.type === "ASSIGN_BY_ROLE" && <select value={action.params.roleId ?? ""} onChange={event => setParam("roleId", event.target.value)} className={inputClass}>
        <option value="">Rol seçin</option>
        {roles.map(role => <option key={role.id} value={role.id}>{role.name}</option>)}
      </select>}
      {action.type === "CHANGE_STATUS" && <select value={action.params.status ?? ""} onChange={event => setParam("status", event.target.value)} className={inputClass}>
        <option value="">Durum seçin</option>
        {statusOptions.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}
      </select>}
      {action.type === "ADD_COMMENT" && <textarea value={action.params.message ?? ""} onChange={event => setParam("message", event.target.value)}
        placeholder="Otomatik eklenecek yorum metni" className={`${inputClass} h-20 py-2 sm:col-span-2`} />}
      {action.type === "SEND_NOTIFICATION" && <>
        <input value={action.params.title ?? ""} onChange={event => setParam("title", event.target.value)} placeholder="Bildirim başlığı" className={inputClass} />
        <select value={action.params.roleId ?? ""} onChange={event => setParam("roleId", event.target.value)} className={inputClass}>
          <option value="">Atanan kişiler + talebi açan</option>
          {roles.map(role => <option key={role.id} value={role.id}>{role.name} rolündeki herkes</option>)}
        </select>
        <textarea value={action.params.message ?? ""} onChange={event => setParam("message", event.target.value)}
          placeholder="Bildirim mesajı" className={`${inputClass} h-20 py-2 sm:col-span-2`} />
      </>}
    </div>
  </div>;
}

export function ActionBuilder({ actions, onChange, users, roles }: {
  actions: ActionSpec[]; onChange: (actions: ActionSpec[]) => void;
  users: TicketUser[]; roles: Role[];
}) {
  const update = (index: number, next: ActionSpec) => onChange(actions.map((action, i) => (i === index ? next : action)));
  const remove = (index: number) => onChange(actions.filter((_, i) => i !== index));
  const add = () => onChange([...actions, { type: defaultType, params: {} }]);

  return <div className="space-y-2">
    {actions.map((action, index) => (
      <ActionRow key={index} action={action} onChange={next => update(index, next)} onRemove={() => remove(index)} users={users} roles={roles} />
    ))}
    <button type="button" onClick={add} className="inline-flex items-center gap-1.5 text-sm font-semibold text-blue-600 hover:text-blue-700"><Plus size={16} /> Eylem ekle</button>
    {!actions.length && <p className="text-xs text-amber-700">Kural en az bir eylem içermelidir.</p>}
  </div>;
}
