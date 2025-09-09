import axios from "axios";
import { baseURL } from "@/constants/APIConstants.ts";

const request = axios.create({
  baseURL: baseURL,
});
request.interceptors.response.use((response) => response.data);

export default request;
