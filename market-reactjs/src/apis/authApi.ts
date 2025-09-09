import { BASE_URL } from "@/constants/APIConstants";
import { LoginRequest, LoginResponse, OAuth2Token } from "@/types/auth.type";
import { createApi, fetchBaseQuery } from "@reduxjs/toolkit/query/react";

const authApi = createApi({
  reducerPath: "authApi",
  baseQuery: fetchBaseQuery({
    baseUrl: BASE_URL + "/auth",
    prepareHeaders: (headers) => {
      headers.set("Content-Type", "application/json");
    },
  }),
  endpoints: (build) => ({
    login: build.mutation<LoginResponse, LoginRequest>({
      query: (credentails) => ({
        url: "/login",
        method: "POST",
        body: credentails,
      }),
    }),
    loginWithGoogle: build.mutation<LoginResponse, OAuth2Token>({
      query: (oAuth2) => ({
        url: "/login/google",
        method: "POST",
        body: oAuth2,
      }),
    }),
  }),
});
export default authApi;
export const { useLoginMutation, useLoginWithGoogleMutation } = authApi;
