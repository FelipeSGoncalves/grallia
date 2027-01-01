import dayjs from "dayjs";

export const MINIMUM_AGE = 18;

export const isAdult = (d: dayjs.Dayjs) => !d.add(MINIMUM_AGE, "year").isAfter(dayjs(), "day");

export const isValidBirthDate = (d: dayjs.Dayjs | null) => {
  if (!d || !d.isValid()) return false;
  if (d > dayjs()) return false;
  if (d < dayjs("1900-01-01")) return false;
  return true;
};

export const passwordMatch = (p: string, c: string) => p === c;
