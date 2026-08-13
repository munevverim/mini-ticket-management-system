"use client";
import Link from "next/link"; import { useRouter } from "next/navigation"; import { LockKeyhole,Mail } from "lucide-react";
import { useForm } from "react-hook-form"; import { zodResolver } from "@hookform/resolvers/zod"; import { useMutation } from "@tanstack/react-query"; import axios from "axios";
import { login } from "@/features/auth/auth-api"; import { loginSchema } from "@/features/auth/schemas"; import type { LoginInput } from "@/features/auth/types"; import { Field,SubmitButton } from "@/features/auth/form-ui";

export default function LoginPage(){const router=useRouter(); const form=useForm<LoginInput>({resolver:zodResolver(loginSchema),defaultValues:{email:"",password:"",rememberMe:false}});
 const mutation=useMutation({mutationFn:login,onSuccess:()=>router.replace("/dashboard")}); const apiError=axios.isAxiosError(mutation.error)?mutation.error.response?.data?.message:null;
 return <div className="w-full max-w-md"><h1 className="text-3xl font-bold">Giriş Yap</h1><p className="mt-2 text-slate-500">Hesabınıza giriş yaparak devam edin</p>
  <form className="mt-9 space-y-5" onSubmit={form.handleSubmit(v=>mutation.mutate(v))}><Field label="E-posta" type="email" placeholder="E-posta adresinizi girin" icon={<Mail size={17}/>} error={form.formState.errors.email?.message} {...form.register("email")}/><Field label="Şifre" type="password" placeholder="Şifrenizi girin" icon={<LockKeyhole size={17}/>} error={form.formState.errors.password?.message} {...form.register("password")}/>
   <div className="flex items-center justify-between text-sm"><label className="flex items-center gap-2"><input type="checkbox" {...form.register("rememberMe")}/>Beni hatırla</label><span className="text-emerald-700">Şifremi unuttum?</span></div>{apiError&&<p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{apiError}</p>}<SubmitButton loading={mutation.isPending}>Giriş Yap</SubmitButton></form>
  <p className="mt-8 text-center text-sm text-slate-600">Hesabınız yok mu? <Link className="font-semibold text-emerald-700" href="/register">Kayıt olun</Link></p></div>}
