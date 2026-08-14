import { z } from "zod";
import type { LoginInput, RegisterInput } from "./types";
import { isStrongPassword } from "./password-policy";
export const loginSchema: z.ZodType<LoginInput> = z.object({ email: z.string().email("Geçerli bir e-posta adresi girin."), password: z.string().min(8,"Şifre en az 8 karakter olmalıdır."), rememberMe: z.boolean() });
export const registerSchema: z.ZodType<RegisterInput> = z.object({
  name:z.string().trim().min(1,"Ad zorunludur.").max(100), surname:z.string().trim().min(1,"Soyad zorunludur.").max(100),
  email:z.string().email("Geçerli bir e-posta adresi girin."), password:z.string().refine(isStrongPassword,"Şifre tüm güvenlik kurallarını karşılamalıdır."),
  passwordConfirm:z.string(), terms:z.literal(true,{message:"Devam etmek için koşulları kabul edin."}),
}).refine((d)=>d.password===d.passwordConfirm,{path:["passwordConfirm"],message:"Şifreler eşleşmiyor."});
