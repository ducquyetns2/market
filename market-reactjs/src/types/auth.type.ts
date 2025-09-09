import { CodeResponse } from "@react-oauth/google";

export type LoginResponse = {
  jwt: string;
};
export type LoginRequest = {
  email: string;
  password: string;
};
export type RegisterRequest = {
  email: string;
  password: string;
  avatar: File;
};
export type OAuth2Token = {
  token: string;
};
export type GoogleSuccessResponse = Omit<
  CodeResponse,
  "error" | "error_description" | "error_uri"
>;
export type GoogleErrorResponse = Pick<
  CodeResponse,
  "error" | "error_description" | "error_uri"
>;
