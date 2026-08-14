"use client";
import { Check, X } from "lucide-react";

export type PasswordRule = { key: string; label: string; valid: boolean };

export function passwordRules(password: string): PasswordRule[] {
  const characters = Array.from(password);
  const isLetter = (character: string) => character.toLocaleLowerCase("tr-TR") !== character.toLocaleUpperCase("tr-TR");
  const isNumber = (character: string) => character.trim() !== "" && Number.isInteger(Number(character));
  return [
    { key: "length", label: "8-128 karakter", valid: password.length >= 8 && password.length <= 128 },
    { key: "uppercase", label: "En az bir büyük harf", valid: characters.some(c => isLetter(c) && c === c.toLocaleUpperCase("tr-TR")) },
    { key: "lowercase", label: "En az bir küçük harf", valid: characters.some(c => isLetter(c) && c === c.toLocaleLowerCase("tr-TR")) },
    { key: "number", label: "En az bir sayı", valid: characters.some(isNumber) },
    { key: "special", label: "En az bir özel karakter", valid: characters.some(c => c.trim() !== "" && !isLetter(c) && !isNumber(c)) },
    { key: "space", label: "Boşluk içermez", valid: !characters.some(c => c.trim() === "") },
  ];
}

export function isStrongPassword(password: string) { return passwordRules(password).every(rule => rule.valid); }

export function PasswordRequirements({ password }: { password: string }) {
  return <div className="grid grid-cols-2 gap-x-3 gap-y-1 rounded-lg bg-slate-50 p-3">{passwordRules(password).map(rule => <span key={rule.key} className={`flex items-center gap-1.5 text-xs ${rule.valid ? "text-emerald-700" : "text-slate-500"}`}>{rule.valid ? <Check size={13}/> : <X size={13}/>} {rule.label}</span>)}</div>;
}
