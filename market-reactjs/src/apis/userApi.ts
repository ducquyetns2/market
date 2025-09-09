import { BASE_URL } from "@/constants/APIConstants";
import { User } from "@/types/user.type";
import { createApi, fetchBaseQuery } from "@reduxjs/toolkit/query/react";
import { RootState } from "@/redux/store";

const userApi = createApi({
  reducerPath: "userApi",
  baseQuery: fetchBaseQuery({
    baseUrl: BASE_URL + "/users",
    prepareHeaders(headers, { getState }) {
      const state = getState() as RootState;
      const token = state.auth.token;
      headers.set("Authorization", `Bearer ${token}`);
      return headers;
    },
  }),
  endpoints: (build) => ({
    getMe: build.query<User, void>({
      query: () => "/me",
    }),
  }),
});
export default userApi;
export const { useGetMeQuery, useLazyGetMeQuery } = userApi;
