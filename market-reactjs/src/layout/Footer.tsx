import { FaFacebook, FaInstagram, FaTwitter, FaYoutube } from "react-icons/fa";

function Footer() {
  return (
    // <!-- Remove the container if you want to extend the Footer to full width. -->
    <div className="mt-24">
      <footer className="bg-slate-500 text-center">
        <div className="flex justify-center gap-4 py-5 text-red-500">
          <div className="flex h-[30px] w-[30px] items-center justify-center rounded-full bg-blue-800 hover:cursor-pointer">
            <FaFacebook />
          </div>
          <div className="flex h-[30px] w-[30px] items-center justify-center rounded-full bg-blue-800 hover:cursor-pointer">
            <FaYoutube />
          </div>
          <div className="flex h-[30px] w-[30px] items-center justify-center rounded-full bg-blue-800 hover:cursor-pointer">
            <FaInstagram />
          </div>
          <div className="flex h-[30px] w-[30px] items-center justify-center rounded-full bg-blue-800 hover:cursor-pointer">
            <FaTwitter />
          </div>
        </div>

        {/* <!-- Copyright --> */}
        <div className="p-3 pt-0 text-center text-white">
          © 2025 Copyright:
        </div>
        {/* <!-- Copyright --> */}
      </footer>
    </div>
    // <!-- End of .container -->
  );
}

export default Footer;
