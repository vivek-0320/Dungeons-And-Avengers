import Link from "next/link";
import Navlink from "./Navlink";
import { Shield } from "lucide-react";

const Navbar = () => {
  return (
    <nav className="w-full sticky top-0 z-50 bg-slate-950/80 backdrop-blur-md border-b border-slate-800">
      <div className="max-w-7xl mx-auto flex flex-row justify-between items-center p-4">
        {/* Logo Section */}
        <div>
          <Link href="/" className="flex items-center gap-3 group">
            <Shield className="w-8 h-8 text-red-600 group-hover:text-red-500 transition-colors" />
            <h1 className="text-2xl font-black text-white uppercase tracking-wider group-hover:text-slate-200 transition-colors">
              Dungeons <span className="text-red-600">&</span> Avengers
            </h1>
          </Link>
        </div>

        {/* Links Section */}
        <div className="flex flex-row space-x-8 items-center mr-2">
          <Navlink href="/" context="Home" />
          <Navlink href="/about" context="About" />
          <Navlink href="/review" context="Review Us" />
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
