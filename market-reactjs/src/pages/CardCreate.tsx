import Button from "@/components/common/Button";
import Input from "@/components/common/Input";

function CardCreate() {
  return (
    <div className="mt-10">
      <h2 className="text-center text-xl font-semibold uppercase">
        Create a card
      </h2>
      <div className="mx-10 mt-4 flex flex-wrap gap-6 bg-slate-100 p-4 md:mx-20 md:p-6">
        {/* left content */}
        <div className="w-full lg:w-[50%]">
          {/* input text */}
          <div className="flex flex-col gap-4">
            <div className="rounded-md bg-white">
              <Input placeholder="Name" className="bg-white" />
            </div>
            <div className="rounded-md bg-white">
              <textarea
                placeholder="Description"
                className="w-full rounded-md px-4 py-2 outline-none"
              />
            </div>
            <div className="rounded-md bg-white">
              <Input placeholder="Address" />
            </div>
          </div>
          {/* checkbox */}
          <div className="mt-3 grid grid-cols-2 gap-3 sm:grid-cols-3">
            <div className="flex items-center">
              <input type="checkbox" className="mr-2 h-[20px] w-[20px]" />
              <label>Sell</label>
            </div>
            <div className="flex items-center">
              <input type="checkbox" className="mr-2 h-[20px] w-[20px]" />
              <label>Rent</label>
            </div>
            <div className="flex items-center">
              <input type="checkbox" className="mr-2 h-[20px] w-[20px]" />
              <label>Parking spot</label>
            </div>
            <div className="flex items-center">
              <input type="checkbox" className="mr-2 h-[20px] w-[20px]" />
              <label>Furnished</label>
            </div>
            <div className="mb-2 flex basis-1/3 items-center">
              <input type="checkbox" className="mr-2 h-[20px] w-[20px]" />
              <label>Offer</label>
            </div>
          </div>
          {/* selector */}
          <div className="mt-2 grid grid-cols-2 gap-3">
            <div className="">
              <input
                type="number"
                min="1"
                max="10"
                value="1"
                className="rounded-md px-3 py-1"
              />
              <label className="ml-3">Beds</label>
            </div>
            <div className="">
              <input
                type="number"
                min="1"
                max="10"
                value="1"
                className="rounded-md px-3 py-1"
              />
              <label className="ml-3">Baths</label>
            </div>
            <div className="flex items-center">
              <input
                type="number"
                min="1"
                max="10"
                value="1"
                className="h-[32px] rounded-md px-3 py-1"
              />
              <label className="ml-3">
                <p>Regular price</p>
                <span className="text-sm text-slate-500">($ / Month)</span>
              </label>
            </div>
          </div>
        </div>
        {/* right content */}
        <div className="flex-1">
          <p className="text-slate-600">
            <span className="font-bold">Images: </span>
            The first image will be the cover (max 6)
          </p>
          <div className="my-4 overflow-hidden">
            <Input type="file" />
            <Button className="border border-green-500 text-green-500 hover:bg-green-500 hover:text-white">
              UPLOAD
            </Button>
          </div>
          <Button className="w-full bg-slate-700 text-white">
            CREATE CARD
          </Button>
        </div>
      </div>
    </div>
  );
}

export default CardCreate;
