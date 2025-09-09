import LinkButton from "@/components/common/LinkButton";
import { Swiper, SwiperSlide } from "swiper/react";
import bg_image_1 from "@/assets/bg_image1.jpg";
import bg_image_2 from "@/assets/bg_image2.jpg";
import bg_image_3 from "@/assets/bg_image3.jpg";
import bg_image_4 from "@/assets/bg_image4.jpg";
import bg_image_5 from "@/assets/bg_image5.jpg";
import { Autoplay, Navigation } from "swiper/modules";
import Image from "@/components/common/Image";
import Card from "@/components/Card";
import { Link } from "react-router-dom";

function Home() {
  return (
    // container
    <div>
      {/* Top statements */}
      <div className="px-6 pt-12 md:px-10">
        <b className="text-3xl font-semibold">
          Find your next <span className="text-slate-400">perfect</span> place
          with ease
        </b>
        <pre className="mt-1 text-slate-500">
          Sahand Estate will help you find your home fast, easy and comfortable.
          Our expert support are always available.
        </pre>
        <LinkButton className="text-blue-700">Let's start now ...</LinkButton>
      </div>
      {/* top carousel */}
      <Swiper
        modules={[Autoplay, Navigation]}
        autoplay={true}
        navigation={true}
        slidesPerView={1}
        className="mt-3 h-[350px] w-full md:h-[500px]"
      >
        <SwiperSlide>
          <Image src={bg_image_1} className="h-full w-full" />
        </SwiperSlide>
        <SwiperSlide>
          <Image src={bg_image_2} className="h-full w-full" />
        </SwiperSlide>
        <SwiperSlide>
          <Image src={bg_image_3} className="h-full w-full" />
        </SwiperSlide>
        <SwiperSlide>
          <Image src={bg_image_4} className="h-full w-full" />
        </SwiperSlide>
        <SwiperSlide>
          <Image src={bg_image_5} className="h-full w-full" />
        </SwiperSlide>
      </Swiper>
      {/* Content carousel */}
      <div className="flex flex-col gap-8 px-6 pt-12 md:px-10">
        {/* Content offers */}
        <div>
          <p className="text-2xl text-slate-700">Recent offers</p>
          <LinkButton className="text-blue-600">Show more offers</LinkButton>
          <div className="mt-3 inline-grid grid-cols-2 gap-4 lg:grid-cols-3 lg:gap-6">
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
          </div>
        </div>
        {/* Content rent  */}
        <div>
          <p className="text-2xl text-slate-700">Recent places for rent </p>
          <LinkButton className="text-blue-600">
            Show more places for rent{" "}
          </LinkButton>
          <div className="mt-3 inline-grid grid-cols-2 gap-4 lg:grid-cols-3 lg:gap-6">
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
          </div>
        </div>
        {/* Content sale  */}
        <div>
          <p className="text-2xl text-slate-700">Recent places for sale </p>
          <LinkButton className="text-blue-600">
            Show more places for sale
          </LinkButton>
          <div className="mt-3 inline-grid grid-cols-2 gap-4 lg:gap-6 xl:grid-cols-3">
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
            <Link to="card-detail">
              <Card />
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Home;
