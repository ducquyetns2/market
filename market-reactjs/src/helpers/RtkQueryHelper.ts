import { EntityError } from "@/types/entityError";
import { SerializedError } from "@reduxjs/toolkit";
import { FetchBaseQueryError } from "@reduxjs/toolkit/query";

export function isFetchBaseQuery(error: unknown): error is FetchBaseQueryError {
  return (
    error !== null &&
    typeof error === "object" &&
    "status" in error &&
    "data" in error
  );
}
export function isSerializedError(error: unknown): error is SerializedError {
  return (
    error !== null &&
    typeof error === "object" &&
    "code" in error &&
    "message" in error
  );
}
export function isEntityError(error: unknown): error is EntityError {
  return (
    isFetchBaseQuery(error) &&
    error.data !== null &&
    typeof error.data === "object" &&
    "message" in error.data &&
    "businessDescription" in error.data
  );
}
