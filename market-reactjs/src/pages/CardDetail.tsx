type Props = {};
import background from "@/assets/bg_image1.jpg";
import Button from "@/components/common/Button";
import { FaBath, FaBed, FaChair, FaParking, FaShare } from "react-icons/fa";
import { IoLocation } from "react-icons/io5";
import About from "./About";

function CardDetail({}: Props) {
  return (
    <div className="">
      {/* background */}
      <div
        className="relative h-[250px] md:h-[550px]"
        style={{ background: `url(${background}) no-repeat center/cover` }}
      >
        <div className="fixed right-5 top-32 z-10 flex h-[45px] w-[45px] items-center justify-center rounded-full bg-slate-100 shadow-md hover:cursor-pointer hover:bg-slate-200">
          <FaShare className="text-xl text-slate-500" />
        </div>
      </div>
      {/* Content part */}
      <div className="mx-10 mt-10">
        <h2 className="text-2xl font-semibold">
          Tranquil Lakeside Retreat - $ 733,000
        </h2>
        <div>
          <IoLocation className="inline-block" />
          <span className="text-slate-600">
            789 Serenity Drive, Lakeview Haven, FAKE789
          </span>
          <p className="mt-3"></p>
          <div className="flex flex-col gap-4 sm:flex-row">
            <Button className="bg-red-700 px-10 text-white">For Sale</Button>
            <Button className="bg-green-700 px-10 text-white">
              $ 3000 discount
            </Button>
          </div>
          <p className="mt-2">
            <b className="font-semibold">Description</b> - Escape the hustle and
            bustle of city life in this 4-bedroom, 2-bathroom lakeside home.
            Fish off your own private dock, take in breathtaking sunsets from
            the screened porch, and unwind in the spacious master suite. Perfect
            for nature enthusiasts.
          </p>
          <div className="mt-2 grid grid-cols-2 gap-2 text-green-800 sm:grid-cols-4 md:gap-6">
            <div className="flex items-center gap-2">
              <FaBed />
              2Beds
            </div>
            <div className="flex items-center gap-2">
              <FaBath />4 Baths
            </div>
            <div className="flex items-center gap-2">
              <FaParking />
              No parking
            </div>
            <div className="flex items-center gap-2">
              <FaChair />
              Furnished
            </div>
          </div>
        </div>
        {/* Button contact */}
        <Button className="mt-6 w-full bg-green-500 text-white">
          CONTACT LANDLORD
        </Button>
      </div>
    </div>
  );
}

export default CardDetail;
