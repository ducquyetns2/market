import Input from "@/components/common/Input";
import LinkButton from "@/components/common/LinkButton";
import { Link } from "react-router-dom";
import { FaSearch } from "react-icons/fa";

function Header() {
  return (
    <header className="bg-slate-200 px-6 py-3 shadow-md md:px-10">
      <Link to="/" className="mb-4 block text-center text-xl sm:hidden">
        <span className="text-slate-500">Sahand</span>
        <span>Estate</span>
      </Link>
      <div className="flex items-center justify-between text-xl">
        <Link to="/" className="hidden sm:block">
          <span className="text-slate-500">Sahand</span>
          <span>Estate</span>
        </Link>
        <form className="flex min-w-0 items-center rounded-lg bg-slate-100">
          <Input type="text" placeholder="Search..." className="min-w-0" />
          <FaSearch className="mr-3 w-[18px] text-slate-600 hover:cursor-pointer hover:text-red-600" />
        </form>
        <div className="flex gap-2 md:gap-4">
          <Link to="/" className="hidden md:inline-block">
            <LinkButton>Home</LinkButton>
          </Link>
          <Link to="/about" className="hidden md:inline-block">
            <LinkButton>About</LinkButton>
          </Link>
          <Link to="sign-in" className="ml-5 shrink-0">
            <LinkButton>Sign in</LinkButton>
          </Link>
        </div>
      </div>
    </header>
  );
}

export default Header;
