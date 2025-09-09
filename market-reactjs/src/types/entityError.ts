export type EntityError = {
  status: number;
  data: {
    businessDescription: string;
    message: string;
    errors: string[];
  };
};
