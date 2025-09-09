import Button from "@/components/common/Button";
import Input from "@/components/common/Input";
import LinkButton from "@/components/common/LinkButton";
import { Link } from "react-router-dom";
import profile from "@/assets/profile.jpg";
import Item from "@/components/Item";
import { Swiper, SwiperSlide } from "swiper/react";
import { FreeMode, Scrollbar } from "swiper/modules";
import Image from "@/components/common/Image";

function Profile() {
  return (
    <div className="mx-auto mt-7 w-2/3 max-w-screen-sm">
      <div className="flex flex-col gap-4">
        <h3 className="text-center text-2xl font-bold">Profile</h3>
        <div className="flex w-full justify-center">
          <Image src={profile} className="h-24 w-24 rounded-full" />
        </div>
        <Input type="text" placeholder="Username" className="border" />
        <Input type="text" placeholder="Email" className="border" />
        <Input type="text" placeholder="Password" className="border" />
        <Button className="bg-slate-700 text-white">UPDATE</Button>
        <Button className="bg-green-700 text-white">CREATE LISTING</Button>
        <div className="flex justify-between gap-2">
          <LinkButton className="text-red-500">Delete Account</LinkButton>
          <Link to="/sign-out">
            <LinkButton className="text-red-500">Sign out</LinkButton>
          </Link>
        </div>
        <LinkButton className="text-green-500">Show listings</LinkButton>
      </div>
      {/* List items */}
      <Swiper
        modules={[Scrollbar, FreeMode]}
        className="mt-5 flex h-[450px] border-[3px] border-green-500 p-2"
        spaceBetween={10}
        slidesPerView={3}
        scrollbar={{
          draggable: true,
        }}
        freeMode={{
          enabled: true,
          momentumBounce: true,
        }}
        direction="vertical"
      >
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
        <SwiperSlide>
          <Item />
        </SwiperSlide>
      </Swiper>
    </div>
  );
}

export default Profile;
