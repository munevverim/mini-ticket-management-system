"use client";
import { useState,type ReactNode } from "react"; import { Sidebar } from "./sidebar"; import { Topbar } from "./topbar";
export function AppShell({children}:{children:ReactNode}){const [open,setOpen]=useState(false);return <div className="min-h-screen bg-[#f5f7fb] lg:grid lg:grid-cols-[288px_1fr]"><Sidebar open={open} onClose={()=>setOpen(false)}/><div className="min-w-0"><Topbar onMenu={()=>setOpen(true)}/><main className="p-4 md:p-7">{children}</main></div></div>}
