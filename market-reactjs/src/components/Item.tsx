import nature from "@/assets/nature.jpg";
import Button from "./common/Button";
import Image from "./common/Image";
type Props = {};

function Item({}: Props) {
  return (
    <div className="border border-green-500 p-3">
      <div className="flex gap-3">
        <Image src={nature} className="h-[50px] w-[50px] rounded-sm" />
        <div>
          <p className="mt-[-6px] font-semibold">Enchange after some problem</p>
          <span className="font-light">
            If you need some help please contact me for more information.
          </span>
        </div>
      </div>
      <div className="mt-3 flex justify-between">
        <Button className="bg-green-500">edit</Button>
        <Button className="bg-red-500">delete</Button>
      </div>
    </div>
  );
}

export default Item;
