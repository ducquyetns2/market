type Props = {
  image: string;
  title: string;
  location: string;
  description: string;
  price: number;
  bedNumber: number;
  bathNumber: number;
};

import thumbnail from "@/assets/nature.jpg";
import Image from "@/components/common/Image";
import { CurrencyDollarIcon, MapPinIcon } from "@heroicons/react/16/solid";

function Card() {
  //     {
  //   image,
  //   title,
  //   location,
  //   description,
  //   price,
  //   bedNumber,
  //   bathNumber,
  // }: Props
  return (
    <div className="overflow-hidden rounded-md shadow-xl hover:cursor-pointer">
      <div className="transition-transform duration-300 hover:scale-105">
        <Image src={thumbnail} className="h-[100px] w-[200px]" />
      </div>
      <div className="p-3 pt-1">
        <p className="text-xl text-slate-500">Tranquil Lakeside Retreat</p>
        <div className="flex">
          <MapPinIcon className="mr-1 size-6 text-green-500" />
          <p>789 Serenity Drive, Lakeview Haven, FAKE789</p>
        </div>
        <p className="text-sm text-slate-700">
          Escape the hustle and bustle of city life in this 4-bedroms, 2-badroms
          lakkeside home,Fish off your
        </p>
        <div className="flex items-center gap-1 text-xl text-slate-400">
          <CurrencyDollarIcon className="mt-1 size-5" />
          <span className="text-base">733,000</span>
        </div>
        <b className="mr-3">2 Beds</b>
        <b>4 Baths</b>
      </div>
    </div>
  );
}

export default Card;
