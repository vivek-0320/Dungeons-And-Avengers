"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

export default function Navlink({
  href,
  context,
}: {
  href: string;
  context: string;
}) {
  const pathname = usePathname();
  const isActive = pathname === href;

  return (
    <Link
      href={href}
      className={`font-mono text-sm uppercase tracking-widest transition-all duration-300 ${
        isActive
          ? "text-red-500 font-bold border-b-2 border-red-500 pb-1"
          : "text-slate-400 hover:text-red-400 hover:border-b-2 hover:border-red-500/50 pb-1"
      }`}
    >
      {context}
    </Link>
  );
}
